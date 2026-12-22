package io.github.fishingnetstudios.ghe.concurrent;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Supplier;

import static com.google.common.base.Preconditions.checkNotNull;

/**
 * A detached candidate paired with the checks required before publication.
 * Callers supply the execution contexts and decide when to publish the validated value.
 * {@snippet :
 * CompletableFuture<List<Destination>> pending = Prepared.loadAsync(worker, owner,
 *     () -> {
 *         List<Destination> destinations = List.copyOf(readDestinations());
 *         Prepared.Builder candidate = new Prepared.Builder();
 *         candidate.checkOnOwner(() -> validateWorlds(destinations));
 *         return candidate.build(destinations);
 *     });
 * }
 *
 * @since 0.1.0
 */
public final class Prepared<T> {
    private final T value;
    private final List<Runnable> checks;

    private Prepared(T value, List<Runnable> checks) {
        this.value = checkNotNull(value, "value");
        this.checks = List.copyOf(checks);
    }

    /**
     * Runs all deferred checks on the current owner before returning the value.
     *
     * @since 0.1.0
     */
    public T validate() {
        checks.forEach(Runnable::run);
        return value;
    }

    /**
     * Prepares on the worker and completes only after checks run on the owner.
     * Dispatch failures complete the future exceptionally. Cancellation skips queued work
     * when observed before it starts and leaves already running work to the supplied executors.
     *
     * @since 0.1.0
     */
    public static <T> CompletableFuture<T> loadAsync(
            Executor worker, Executor owner, Supplier<Prepared<T>> prepare) {
        checkNotNull(worker, "worker");
        checkNotNull(owner, "owner");
        checkNotNull(prepare, "prepare");
        CompletableFuture<T> result = new CompletableFuture<>();
        dispatch(worker, result, () -> {
            Prepared<T> candidate = checkNotNull(prepare.get(), "candidate");
            dispatch(owner, result, () -> result.complete(candidate.validate()));
        });
        return result;
    }

    private static void dispatch(Executor executor, CompletableFuture<?> result, Runnable work) {
        if (result.isDone()) {
            return;
        }
        try {
            executor.execute(() -> {
                if (!result.isDone()) {
                    try {
                        work.run();
                    } catch (Throwable failure) {
                        result.completeExceptionally(failure);
                    }
                }
            });
        } catch (RuntimeException failure) {
            result.completeExceptionally(failure);
        }
    }

    /**
     * Collects detached values and deferred checks on the preparing thread.
     *
     * @since 0.1.0
     */
    public static final class Builder {
        private final List<Runnable> checks = new ArrayList<>();

        /**
         * Adds all checks and returns the detached value for candidate assembly.
         *
         * @since 0.1.0
         */
        public <T> T include(Prepared<T> candidate) {
            checks.addAll(checkNotNull(candidate, "candidate").checks);
            return candidate.value;
        }

        /**
         * Adds a read-only check to run on the chosen owner.
         *
         * @since 0.1.0
         */
        public void checkOnOwner(Runnable check) {
            checks.add(checkNotNull(check, "check"));
        }

        /**
         * Copies the checks into a candidate and retains the supplied value by reference.
         *
         * @since 0.1.0
         */
        public <T> Prepared<T> build(T value) {
            return new Prepared<>(value, checks);
        }
    }
}
