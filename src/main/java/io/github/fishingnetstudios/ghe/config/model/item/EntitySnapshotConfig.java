package io.github.fishingnetstudios.ghe.config.model.item;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Optional;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import java.util.StringJoiner;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.EntitySnapshot;
import org.jetbrains.annotations.Nullable;

/**
 * Detached entity flags for a spawn egg. No entity is spawned while loading.
 *
 * @since 0.1.0
 */
public final class EntitySnapshotConfig implements GheModel {
    @Describe({"Prevent damage, for example true.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable Boolean invulnerable;

    @Describe({"Disable gravity, for example false.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable Boolean noGravity;

    @Describe({"Suppress entity sounds, for example true.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable Boolean silent;

    @Describe({"Highlight the entity, for example true.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable Boolean glowing;

    @Describe({"Disable mob AI, for example true.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable Boolean noAi;

    @Describe({"Prevent natural mob despawning, for example true.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable Boolean persistenceRequired;

    private EntitySnapshotConfig() {
    }

    EntitySnapshot create(NamespacedKey type) {
        StringJoiner snapshot = new StringJoiner(",", "{", "}");
        snapshot.add("id:\"" + type.asString() + "\"");
        flag(snapshot, "Invulnerable", invulnerable);
        flag(snapshot, "NoGravity", noGravity);
        flag(snapshot, "Silent", silent);
        flag(snapshot, "Glowing", glowing);
        flag(snapshot, "NoAI", noAi);
        flag(snapshot, "PersistenceRequired", persistenceRequired);
        return Bukkit.getEntityFactory().createEntitySnapshot(snapshot.toString());
    }

    private static void flag(StringJoiner output, String key, @Nullable Boolean value) {
        if (value != null) {
            output.add(key + (value ? ":1b" : ":0b"));
        }
    }
}
