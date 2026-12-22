package io.github.fishingnetstudios.ghe.config.internal;

import io.github.fishingnetstudios.ghe.config.ValidationContext;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import java.util.Map;
import org.bukkit.Keyed;
import org.bukkit.NamespacedKey;
import org.jetbrains.annotations.ApiStatus;

import static com.google.common.base.Preconditions.checkState;

/** Registry checks shared by the detached model packages. */
@ApiStatus.Internal
public final class ModelChecks {
    private ModelChecks() {
    }

    public static <T extends Keyed> T lookup(RegistryKey<T> registry, NamespacedKey key) {
        return RegistryAccess.registryAccess().getRegistry(registry).get(key);
    }

    public static <T extends Keyed> T resolve(RegistryKey<T> registry, NamespacedKey key) {
        T value = lookup(registry, key);
        checkState(value != null, "Unknown %s key %s", registry.key(), key);
        return value;
    }

    public static <T extends Keyed> void registered(
            ValidationContext context, String field, RegistryKey<T> registry, NamespacedKey key) {
        if (lookup(registry, key) == null) {
            throw context.error(field, "ghe.config.registry_key", Map.of("registry", registry.key().asString(),
                    "key", key.asString()), "unknown " + registry.key().asString() + " entry " + key + ".");
        }
    }
}
