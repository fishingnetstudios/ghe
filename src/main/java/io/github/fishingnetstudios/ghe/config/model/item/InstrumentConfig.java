package io.github.fishingnetstudios.ghe.config.model.item;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Validate;
import io.github.fishingnetstudios.ghe.config.ValidationContext;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import io.github.fishingnetstudios.ghe.config.internal.ModelChecks;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.meta.MusicInstrumentMeta;

/**
 * Instrument played by a goat horn.
 *
 * @since 0.1.0
 */
public final class InstrumentConfig implements GheModel {
    @Describe({"Instrument key, for example minecraft:ponder_goat_horn.", "Requires Paper 1.21.4 or later."})
    @Validate("not-null")
    private NamespacedKey key;

    private InstrumentConfig() {
    }

    @Override
    public void validate(ValidationContext context) {
        context.checkOnOwner(() -> ModelChecks.registered(context, "key", RegistryKey.INSTRUMENT, key));
    }

    void apply(MusicInstrumentMeta target) {
        target.setInstrument(ModelChecks.resolve(RegistryKey.INSTRUMENT, key));
    }
}
