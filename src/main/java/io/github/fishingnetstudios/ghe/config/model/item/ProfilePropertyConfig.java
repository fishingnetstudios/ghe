package io.github.fishingnetstudios.ghe.config.model.item;

import com.destroystokyo.paper.profile.ProfileProperty;
import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Optional;
import io.github.fishingnetstudios.config.meta.Validate;
import io.github.fishingnetstudios.ghe.config.ValidationContext;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

/**
 * An additional named property on a player profile.
 *
 * @since 0.1.0
 */
public final class ProfilePropertyConfig implements GheModel {
    @Describe({
            "Property name, for example badge. Use the dedicated textures field for skins.",
            "Requires Paper 1.21.4 or later."
    })
    @Validate("not-null")
    private String name;

    @Describe({"Property payload, for example explorer.", "Requires Paper 1.21.4 or later."})
    @Validate("not-null")
    private String value;

    @Describe({
            "Optional signature supplied with the property. Omit for an unsigned badge.",
            "Requires Paper 1.21.4 or later."
    })
    @Optional
    private @Nullable String signature;

    private ProfilePropertyConfig() {
    }

    @Override
    public void validate(ValidationContext context) {
        if (name.isBlank() || name.length() > 64 || name.equals("textures")) {
            throw context.error("name", "ghe.config.item.property_name", Map.of(),
                    "expected a property name of 1–64 characters other than textures.");
        }
        if (value.length() > Short.MAX_VALUE) {
            throw context.error("value", "ghe.config.item.property_value", Map.of(),
                    "expected at most 32767 characters.");
        }
        if (signature != null && (signature.isBlank() || signature.length() > 1024)) {
            throw context.error("signature", "ghe.config.item.property_signature", Map.of(),
                    "expected a nonblank signature of at most 1024 characters.");
        }
    }

    ProfileProperty create() {
        return new ProfileProperty(name, value, signature);
    }
}
