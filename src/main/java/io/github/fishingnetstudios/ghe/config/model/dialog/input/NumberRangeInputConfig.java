package io.github.fishingnetstudios.ghe.config.model.dialog.input;

import static io.github.fishingnetstudios.ghe.config.model.dialog.DialogSupport.preserve;
import static io.github.fishingnetstudios.ghe.config.model.dialog.DialogSupport.require;

import io.github.fishingnetstudios.config.context.Context;
import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Normalizer;
import io.github.fishingnetstudios.config.meta.Optional;
import io.github.fishingnetstudios.config.meta.Shape;
import io.github.fishingnetstudios.config.meta.Validate;
import io.github.fishingnetstudios.ghe.config.ValidationContext;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogInput;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.jetbrains.annotations.Nullable;

/**
 * A numeric slider with ascending or descending bounds.
 *
 * @since 0.1.1
 */
@Shape(discriminator = "type", value = "number_range")
public final class NumberRangeInputConfig extends DialogInputConfig {
  @Optional
  @Validate("range=1|1024")
  @Describe("Control width in pixels. Defaults to 200.")
  private int width = 200;

  @Describe("Slider start.")
  private float start;

  @Describe("Slider end.")
  private float end;

  @Optional
  @Describe("Initial value. Defaults to the midpoint.")
  private @Nullable Float initial;

  @Optional
  @Describe("Positive step relative to initial value or midpoint.")
  private @Nullable Float step;

  @Optional
  @Describe("Slider label translation key.")
  private String labelFormat = "options.generic_value";

  private NumberRangeInputConfig() {}

  @Normalizer(value = "initial", strategy = Normalizer.Strategy.BEFORE)
  private Object writeInitial(Context context) {
    return preserve(context, initial);
  }

  @Normalizer(value = "start", strategy = Normalizer.Strategy.BEFORE)
  private Object writeStart(Context context) {
    return preserve(context, start);
  }

  @Normalizer(value = "end", strategy = Normalizer.Strategy.BEFORE)
  private Object writeEnd(Context context) {
    return preserve(context, end);
  }

  @Normalizer(value = "step", strategy = Normalizer.Strategy.BEFORE)
  private Object writeStep(Context context) {
    return preserve(context, step);
  }

  @Override
  public void validate(ValidationContext c) {
    super.validate(c);
    require(
        c,
        "step",
        step == null || step > 0 && Float.isFinite(step),
        "expected a positive range step.");
    require(
        c,
        "end",
        DialogInput.Range.validBounds(start, end, initial == null),
        "expected finite bounds, span and default midpoint.");
    require(
        c,
        "initial",
        initial == null || DialogInput.Range.inBounds(initial, start, end),
        "initial value must lie between start and end.");
  }

  @Override
  public DialogInput render(TagResolver tags) {
    return new DialogInput.Range(key(), label(tags), width, labelFormat, start, end, initial, step);
  }
}
