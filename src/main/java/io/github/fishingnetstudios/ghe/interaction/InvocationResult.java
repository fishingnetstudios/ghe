package io.github.fishingnetstudios.ghe.interaction;

import static com.google.common.base.Preconditions.checkNotNull;

/**
 * The outcome delivered to a child invocation's continuation or a root completion handler.
 * A rejected push can report an interruption before a child session exists.
 * Replacing a session keeps the invocation running and produces no result.
 * A negative answer is a successful value distinct from cancellation.
 * @since 0.1.0
 */
public sealed interface InvocationResult<T> {
    record Success<T>(T value) implements InvocationResult<T> {}
    record Cancelled<T>() implements InvocationResult<T> {}
    record Interrupted<T>(InterruptionReason reason) implements InvocationResult<T> {
        public Interrupted {
            checkNotNull(reason, "reason");
        }
    }
}
