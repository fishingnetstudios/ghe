package io.github.fishingnetstudios.ghe.config.model.dialog.input;

import static io.github.fishingnetstudios.ghe.config.model.dialog.DialogSupport.preserve;

import io.github.fishingnetstudios.config.context.Context;
import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Normalizer;
import io.github.fishingnetstudios.config.meta.Optional;
import io.github.fishingnetstudios.config.meta.Shape;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogInput;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.jetbrains.annotations.Nullable;

/**
 * A toggle with text substitutions for its two states.
 *
 * @since 0.1.1
 */
@Shape(discriminator = "type", value = "boolean")
public final class BooleanInputConfig extends DialogInputConfig {
  @Optional
  @Describe("Initially checked. Defaults to false.")
  private @Nullable Boolean initial;

  @Optional
  @Describe("Checked substitution.")
  private String onTrue = "true";

  @Optional
  @Describe("Unchecked substitution.")
  private String onFalse = "false";

  private BooleanInputConfig() {}

  @Normalizer(value = "initial", strategy = Normalizer.Strategy.BEFORE)
  private Object writeInitial(Context context) {
    return preserve(context, initial);
  }

  @Override
  public DialogInput render(TagResolver tags) {
    return new DialogInput.Toggle(
        key(), label(tags), Boolean.TRUE.equals(initial), onTrue, onFalse);
  }
}
