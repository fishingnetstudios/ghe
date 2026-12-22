package io.github.fishingnetstudios.ghe.config.model.item;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Optional;
import io.github.fishingnetstudios.config.meta.Validate;
import io.github.fishingnetstudios.ghe.config.ValidationContext;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import io.github.fishingnetstudios.ghe.config.internal.ItemComponentAccess;
import io.github.fishingnetstudios.ghe.config.internal.ModelChecks;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.components.JukeboxPlayableComponent;
import org.jetbrains.annotations.Nullable;

/**
 * Play a registered song when inserted into a jukebox.
 *
 * @since 0.1.0
 */
public final class JukeboxPlayableConfig implements GheModel {
    @Describe({"Jukebox song key, for example minecraft:cat.", "Requires Paper 1.21.4 or later."})
    @Validate("not-null")
    private NamespacedKey song;

    @Describe({
            "Show the song in the tooltip, for example false. Omit to inherit.",
            "Requires Paper 1.21.4 or later."
    })
    @Optional
    private @Nullable Boolean showInTooltip;

    private JukeboxPlayableConfig() {
    }

    @Override
    public void validate(ValidationContext context) {
        context.checkOnOwner(() -> ModelChecks.registered(context, "song", RegistryKey.JUKEBOX_SONG, song));
    }

    @Nullable Boolean show() {
        return showInTooltip;
    }

    void apply(ItemMeta target) {
        JukeboxPlayableComponent player = target.getJukeboxPlayable();
        player.setSong(ModelChecks.resolve(RegistryKey.JUKEBOX_SONG, song));
        if (showInTooltip != null && !ItemComponentAccess.supportsTooltip()) {
            player.setShowInTooltip(showInTooltip);
        }
        target.setJukeboxPlayable(player);
    }
}
