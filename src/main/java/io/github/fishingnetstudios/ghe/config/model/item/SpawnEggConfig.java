package io.github.fishingnetstudios.ghe.config.model.item;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Optional;
import io.github.fishingnetstudios.config.meta.Validate;
import io.github.fishingnetstudios.ghe.config.ValidationContext;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import io.github.fishingnetstudios.ghe.config.internal.ModelChecks;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.meta.SpawnEggMeta;
import org.jetbrains.annotations.Nullable;

import static com.google.common.base.Preconditions.checkState;

/**
 * Override the entity produced by a spawn egg.
 *
 * @since 0.1.0
 */
public final class SpawnEggConfig implements GheModel {
    @Describe({"Spawnable entity type, for example minecraft:fox.", "Requires Paper 1.21.4 or later."})
    @Validate("not-null")
    private NamespacedKey entity;

    @Describe({
            "Detached entity options, for example {silent: true, glowing: true}.",
            "Requires Paper 1.21.4 or later."
    })
    @Optional
    private @Nullable EntitySnapshotConfig snapshot;

    private SpawnEggConfig() {
    }

    @Override
    public void validate(ValidationContext context) {
        context.checkOnOwner(() -> ModelChecks.registered(context, "entity", RegistryKey.ENTITY_TYPE, entity));
    }

    void apply(SpawnEggMeta target) {
        EntityType type = ModelChecks.resolve(RegistryKey.ENTITY_TYPE, entity);
        checkState(type.isSpawnable(), "Entity %s cannot be spawned", entity);
        if (snapshot == null) {
            target.setCustomSpawnedType(type);
        } else {
            target.setSpawnedEntity(snapshot.create(entity));
        }
    }
}
