package io.github.fishingnetstudios.ghe.proxy;

/**
 * A registration for one forwarded message handler.
 *
 * @since 0.1.0
 */
public interface Subscription extends AutoCloseable {
    /**
     * Removes the handler idempotently. An invocation already in progress may finish.
     *
     * @since 0.1.0
     */
    @Override
    void close();
}
