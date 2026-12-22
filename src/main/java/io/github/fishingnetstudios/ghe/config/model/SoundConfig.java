package io.github.fishingnetstudios.ghe.config.model;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Optional;
import io.github.fishingnetstudios.config.meta.Validate;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import io.github.fishingnetstudios.ghe.config.ValidationContext;
import java.util.Map;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;

/**
 * An Adventure sound definition. The host chooses the audience.
 *
 * @since 0.1.0
 */
public final class SoundConfig implements GheModel {
    @Describe("Sound key, for example minecraft:entity.enderman.teleport.")
    @Validate("not-null")
    private Key sound;

    @Describe("Mixer source (default master).")
    @Optional
    private Sound.Source source = Sound.Source.MASTER;

    @Describe("Nonnegative volume (default 1).")
    @Optional
    private float volume = 1;

    @Describe("Nonnegative pitch (default 1).")
    @Optional
    private float pitch = 1;

    private SoundConfig() {
    }

    @Override
    public void validate(ValidationContext context) {
        checkNonnegative(context, "volume", volume);
        checkNonnegative(context, "pitch", pitch);
    }

    private static void checkNonnegative(ValidationContext context, String field, float value) {
        if (value < 0) {
            throw context.error(field, "ghe.config.nonnegative", Map.of("actual", Float.toString(value)),
                    "expected a nonnegative value.");
        }
    }

    /**
     * Creates a sound without playing it.
     *
     * @since 0.1.0
     */
    public Sound create() {
        return Sound.sound(sound, source, volume, pitch);
    }
}
