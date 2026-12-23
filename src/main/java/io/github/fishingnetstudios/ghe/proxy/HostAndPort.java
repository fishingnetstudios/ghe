package io.github.fishingnetstudios.ghe.proxy;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

/**
 * A host string and port reported by the proxy.
 *
 * @param host host as supplied by the proxy, with no DNS resolution
 * @param port port, or zero when the proxy has no TCP port to report
 * @since 0.1.0
 */
public record HostAndPort(String host, int port) {
    public HostAndPort {
        checkArgument(!checkNotNull(host, "host").isBlank(), "Host must not be blank");
        checkArgument(port >= 0 && port <= 65535, "Port must be between 0 and 65535: %s", port);
    }
}
