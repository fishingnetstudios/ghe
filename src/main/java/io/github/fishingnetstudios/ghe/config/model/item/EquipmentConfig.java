package io.github.fishingnetstudios.ghe.config.model.item;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Optional;
import io.github.fishingnetstudios.ghe.config.ValidationContext;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import io.github.fishingnetstudios.ghe.config.internal.ItemCapabilities;
import io.github.fishingnetstudios.ghe.config.internal.ModelChecks;
import io.papermc.paper.registry.RegistryKey;
import java.util.List;
import java.util.Map;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.components.EquippableComponent;
import org.jetbrains.annotations.Nullable;

/**
 * Equipment slot, assets and interactions.
 *
 * @since 0.1.0
 */
public final class EquipmentConfig implements GheModel {
    @Describe({"Equipment slot, for example head.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable EquipmentSlot slot;

    @Describe({"Equipment asset, for example minecraft:iron.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable NamespacedKey model;

    @Describe({"Overlay texture, for example minecraft:misc/pumpkinblur.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable NamespacedKey cameraOverlay;

    @Describe({"Allow equipping from dispensers.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable Boolean dispensable;

    @Describe({"Allow replacing the equipped item.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable Boolean swappable;

    @Describe({"Lose durability when the wearer takes damage.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable Boolean damageOnHurt;

    @Describe({"Allow removal with shears.", "Requires Paper 26.1.1 or later."})
    @Optional
    private @Nullable Boolean shearable;

    @Describe({
            "Sound registry key played on equip, for example minecraft:item.armor.equip_iron.",
            "Requires Paper 1.21.4 or later."
    })
    @Optional
    private @Nullable NamespacedKey equipSound;

    @Describe({
            "Entity types allowed to wear the item, for example [minecraft:player].",
            "Requires Paper 1.21.4 or later."
    })
    @Optional
    private @Nullable List<NamespacedKey> allowedEntities;

    @Describe({"Equip by interacting with the target.", "Requires Paper 1.21.5 or later."})
    @Optional
    private @Nullable Boolean equipOnInteract;

    @Describe({"Registered sound played when shearing equipment.", "Requires Paper 26.1.1 or later."})
    @Optional
    private @Nullable NamespacedKey shearingSound;

    private EquipmentConfig() {
    }

    @Override
    public void validate(ValidationContext context) {
        if (equipOnInteract != null && !ItemCapabilities.supportsInteract()) {
            throw context.error("equipOnInteract", "ghe.config.item.interact", Map.of(),
                    "this server does not support equipping by interaction.");
        }
        if (shearingSound != null && !ItemCapabilities.supportsShearingSound()) {
            throw context.error("shearingSound", "ghe.config.item.shearing_sound", Map.of(),
                    "this server does not support a shearing sound.");
        }
        if (allowedEntities != null || equipSound != null || shearingSound != null) {
            context.checkOnOwner(() -> {
                if (allowedEntities != null) {
                    allowedEntities.forEach(key -> ModelChecks.registered(context, "allowedEntities",
                            RegistryKey.ENTITY_TYPE, key));
                }
                if (equipSound != null) {
                    ModelChecks.registered(context, "equipSound", RegistryKey.SOUND_EVENT, equipSound);
                }
                if (shearingSound != null) {
                    ModelChecks.registered(context, "shearingSound", RegistryKey.SOUND_EVENT, shearingSound);
                }
            });
        }
        if (shearable != null && !ItemCapabilities.supportsShearing()) {
            throw context.error("shearable", "ghe.config.item.shearable", Map.of(),
                    "this server does not support shearing equipment. Omit this setting.");
        }
    }

    void apply(ItemMeta target) {
        EquippableComponent value = target.getEquippable();
        if (slot != null) {
            value.setSlot(slot);
        }
        if (model != null) {
            value.setModel(model);
        }
        if (cameraOverlay != null) {
            value.setCameraOverlay(cameraOverlay);
        }
        if (dispensable != null) {
            value.setDispensable(dispensable);
        }
        if (swappable != null) {
            value.setSwappable(swappable);
        }
        if (damageOnHurt != null) {
            value.setDamageOnHurt(damageOnHurt);
        }
        if (shearable != null) {
            ItemCapabilities.setShearable(value, shearable);
        }
        if (allowedEntities != null) {
            value.setAllowedEntities(allowedEntities.stream()
                    .map(key -> ModelChecks.resolve(RegistryKey.ENTITY_TYPE, key)).toList());
        }
        if (equipSound != null) {
            value.setEquipSound(ModelChecks.resolve(RegistryKey.SOUND_EVENT, equipSound));
        }
        if (equipOnInteract != null) {
            ItemCapabilities.setInteract(value, equipOnInteract);
        }
        if (shearingSound != null) {
            ItemCapabilities.setShearingSound(value, ModelChecks.resolve(RegistryKey.SOUND_EVENT, shearingSound));
        }
        target.setEquippable(value);
    }
}
