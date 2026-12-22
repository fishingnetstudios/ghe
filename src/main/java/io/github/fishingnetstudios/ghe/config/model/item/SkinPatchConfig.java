package io.github.fishingnetstudios.ghe.config.model.item;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Optional;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import io.github.fishingnetstudios.ghe.config.internal.ItemComponentAccess;
import io.papermc.paper.datacomponent.item.ResolvableProfile;
import net.kyori.adventure.key.Key;
import org.bukkit.profile.PlayerTextures;
import org.jetbrains.annotations.Nullable;

/**
 * Client texture overrides for a player head.
 *
 * @since 0.1.0
 */
public final class SkinPatchConfig implements GheModel {
    @Describe({"Body texture asset, for example warps:skins/guide.", "Requires Paper 1.21.9 or later."})
    @Optional
    private @Nullable Key body;

    @Describe({"Cape asset, for example warps:capes/guide.", "Requires Paper 1.21.9 or later."})
    @Optional
    private @Nullable Key cape;

    @Describe({"Elytra asset, for example warps:wings/guide.", "Requires Paper 1.21.9 or later."})
    @Optional
    private @Nullable Key elytra;

    @Describe({"Skin geometry, for example slim or classic.", "Requires Paper 1.21.9 or later."})
    @Optional
    private @Nullable PlayerTextures.SkinModel model;

    private SkinPatchConfig() {
    }

    void apply(ResolvableProfile.Builder builder) {
        ItemComponentAccess.skin(builder, body, cape, elytra, model);
    }
}
