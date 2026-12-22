package io.github.fishingnetstudios.ghe.config.model.item;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Optional;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.jetbrains.annotations.Nullable;

/**
 * Player head appearance and sound.
 *
 * @since 0.1.0
 */
public final class SkullConfig implements GheModel {
    @Describe({
            "UUID, optional name and optional texture property. No online player required.",
            "Requires Paper 1.21.4 or later."
    })
    @Optional
    private @Nullable PlayerProfileConfig profile;

    @Describe({
            "Sound when placed on a note block, for example minecraft:entity.fox.ambient.",
            "Requires Paper 1.21.4 or later."
    })
    @Optional
    private @Nullable NamespacedKey noteBlockSound;

    private SkullConfig() {
    }

    void applySkin(ItemStack stack) {
        if (profile != null) {
            profile.applySkin(stack);
        }
    }

    void apply(SkullMeta target) {
        if (profile != null && !profile.hasSkinPatch()) {
            target.setPlayerProfile(profile.create());
        }
        if (noteBlockSound != null) {
            target.setNoteBlockSound(noteBlockSound);
        }
    }
}
