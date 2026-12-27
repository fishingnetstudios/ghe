package io.github.fishingnetstudios.ghe.interaction;

import java.util.function.Function;
import static com.google.common.base.Preconditions.checkNotNull;

/**
 * A built-in decision executed by the service on the main thread. A child outcome
 * reaches the suspended caller, whose decision queues separately from the child.
 * {@snippet :
 * return Transition.push(rename, name, true, result -> Transition.resume());
 * }
 * @since 0.1.0
 */
public sealed interface Transition<O> permits Resume, Finish, Replace, Push {

    static <O> Transition<O> resume() {
        return new Resume<>();
    }

    static <O> Transition<O> complete(O value) {
        return new Finish<>(new InvocationResult.Success<>(value));
    }

    static <O> Transition<O> cancel() {
        return new Finish<>(new InvocationResult.Cancelled<>());
    }

    /** Finish this invocation with the supplied reason and notify its caller. @since 0.1.0 */
    static <O> Transition<O> interrupt(InterruptionReason reason) {
        return new Finish<>(new InvocationResult.Interrupted<>(reason));
    }

    static <O> Transition<O> replace(Session<O> next) {
        checkNotNull(next, "next");
        return new Replace<>(next);
    }

    /**
     * Start a child and let the continuation decide how the parent proceeds.
     * At capacity, the continuation receives {@link InterruptionReason#STACK_LIMIT_REACHED}
     * on the next tick without starting the child or suspending the parent.
     * @since 0.1.0
     */
    static <I, T, O> Transition<O> push(Flow<I, T> flow, I input, boolean retain,
                                       Function<InvocationResult<T>, Transition<O>> continuation) {
        checkNotNull(flow, "flow");
        checkNotNull(continuation, "continuation");
        return new Push<>(flow, input, retain, continuation);
    }
}

record Resume<O>() implements Transition<O> {}
record Finish<O>(InvocationResult<O> result) implements Transition<O> {}
record Replace<O>(Session<O> next) implements Transition<O> {}
record Push<I, T, O>(Flow<I, T> flow, I input, boolean retain,
                     Function<InvocationResult<T>, Transition<O>> continuation) implements Transition<O> {}
