package io.github.fishingnetstudios.ghe.config.model.item;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Validate;
import io.github.fishingnetstudios.ghe.config.ValidationContext;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import io.github.fishingnetstudios.ghe.config.internal.ModelChecks;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.meta.ArmorMeta;
import org.bukkit.inventory.meta.trim.ArmorTrim;

/**
 * Smithing trim on a trimmable piece of armor.
 *
 * @since 0.1.0
 */
public final class ArmorTrimConfig implements GheModel {
    @Describe({"Trim material, for example minecraft:gold.", "Requires Paper 1.21.4 or later."})
    @Validate("not-null")
    private NamespacedKey material;

    @Describe({"Trim pattern, for example minecraft:coast.", "Requires Paper 1.21.4 or later."})
    @Validate("not-null")
    private NamespacedKey pattern;

    private ArmorTrimConfig() {
    }

    @Override
    public void validate(ValidationContext context) {
        context.checkOnOwner(() -> {
            ModelChecks.registered(context, "material", RegistryKey.TRIM_MATERIAL, material);
            ModelChecks.registered(context, "pattern", RegistryKey.TRIM_PATTERN, pattern);
        });
    }

    void apply(ArmorMeta target) {
        target.setTrim(new ArmorTrim(ModelChecks.resolve(RegistryKey.TRIM_MATERIAL, material),
                ModelChecks.resolve(RegistryKey.TRIM_PATTERN, pattern)));
    }
}
