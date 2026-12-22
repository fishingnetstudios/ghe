package io.github.fishingnetstudios.ghe.config.model.item;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Optional;
import io.github.fishingnetstudios.config.meta.Validate;
import io.github.fishingnetstudios.ghe.config.ValidationContext;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import io.github.fishingnetstudios.ghe.config.internal.ItemComponentAccess;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ResolvableProfile;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Detached skull profile shared by the Bukkit and Paper profile APIs.
 *
 * @since 0.1.0
 */
public final class PlayerProfileConfig implements GheModel {
    @Describe({"Player UUID, for example 123e4567-e89b-12d3-a456-426614174000.", "Requires Paper 1.21.4 or later."})
    @Validate("not-null")
    private UUID uuid;

    @Describe({"Optional 1–16 character Minecraft name.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable String name;

    @Describe({
            "Base64 textures property from a profile. Ghe never fetches skins.",
            "Requires Paper 1.21.4 or later."
    })
    @Optional
    private @Nullable String textures;

    @Describe({"Optional signature accompanying the textures property.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable String signature;

    @Describe({
            "Optional texture overrides, for example {model: slim, body: warps:skins/guide}.",
            "Requires Paper 1.21.9 or later."
    })
    @Optional
    private @Nullable SkinPatchConfig skinPatch;

    boolean hasSkinPatch() {
        return skinPatch != null;
    }

    void applySkin(ItemStack stack) {
        if (skinPatch != null) {
            ResolvableProfile.Builder builder = ResolvableProfile.resolvableProfile().uuid(uuid).name(name);
            if (textures != null) {
                builder.addProperty(new ProfileProperty("textures", textures, signature));
            }
            if (properties != null) {
                properties.forEach(property -> builder.addProperty(property.create()));
            }
            skinPatch.apply(builder);
            stack.setData(DataComponentTypes.PROFILE, builder.build());
        }
    }

    @Describe({
            "Additional profile properties, for example [{name: badge, value: explorer}].",
            "Requires Paper 1.21.4 or later."
    })
    @Optional
    private @Nullable List<ProfilePropertyConfig> properties;

    private PlayerProfileConfig() {
    }

    @Override
    public void validate(ValidationContext context) {
        if (skinPatch != null && !ItemComponentAccess.supportsSkin()) {
            throw context.error("skinPatch", "ghe.config.item.skin_patch", Map.of(),
                    "this server does not support skin patches.");
        }
        if (name != null && !name.matches("[A-Za-z0-9_]{1,16}")) {
            throw context.error("name", "ghe.config.item.profile_name", Map.of(), "expected a Minecraft name.");
        }
        if (signature != null && (textures == null || signature.isBlank() || signature.length() > 1024)) {
            throw context.error("signature", "ghe.config.item.signature", Map.of(), "a signature requires textures.");
        }
        if (textures != null) {
            try {
                if (textures.length() > Short.MAX_VALUE || Base64.getDecoder().decode(textures).length == 0) {
                    throw new IllegalArgumentException("empty textures");
                }
            } catch (IllegalArgumentException invalid) {
                throw context.error("textures", "ghe.config.item.textures", Map.of(),
                        "expected a Base64 textures property.", invalid);
            }
        }
    }

    /**
     * Creates a fresh Paper profile, also usable as a Bukkit profile, on the server owner.
     * Does not call update or complete. The caller owns the returned profile.
     * {@snippet :
     * org.bukkit.profile.PlayerProfile profile = definition.create();
     * }
     *
     * @since 0.1.0
     */
    public PlayerProfile create() {
        PlayerProfile profile = Bukkit.createProfileExact(uuid, name);
        if (textures != null) {
            profile.setProperty(new ProfileProperty("textures", textures, signature));
        }
        if (properties != null) {
            properties.forEach(property -> profile.setProperty(property.create()));
        }
        return profile;
    }

    /**
     * Returns the identifier for host-side player lookup. The player may be offline or unknown.
     *
     * @since 0.1.0
     */
    public UUID uuid() {
        return uuid;
    }
}
