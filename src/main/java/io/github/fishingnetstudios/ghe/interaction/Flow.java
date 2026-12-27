package io.github.fishingnetstudios.ghe.interaction;

import org.bukkit.entity.Player;

/**
 * Stateless step factory. Create a fresh session per invocation on the player owner.
 * {@snippet :
 * Flow<String, String> rename = prompt.bind(service, "/warpspet reply");
 * }
 * @since 0.1.0
 */
@FunctionalInterface
public interface Flow<I, O> {
    Session<O> start(Player player, I input);
}
