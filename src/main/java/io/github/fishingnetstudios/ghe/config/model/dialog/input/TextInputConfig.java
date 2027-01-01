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
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogInput;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.jetbrains.annotations.Nullable;

/**
 * A text field with an optional multiline editor.
 *
 * @since 0.1.1
 */
@Shape(discriminator = "type", value = "text")
public final class TextInputConfig extends DialogInputConfig {
  @Optional
  @Validate("range=1|1024")
  @Describe("Control width in pixels. Defaults to 200.")
  private int width = 200;

  @Optional
  @Describe("Show text or option label.")
  private boolean labelVisible = true;

  @Optional
  @Describe("Initial text. Defaults to empty.")
  private @Nullable String initial;

  @Optional
  @Validate("range=1|")
  @Describe("Text limit in UTF-16 code units. Defaults to 32.")
  private int maxLength = 32;

  @Optional
  @Describe("Omit for single-line text. Use {} for multiline editing with client defaults.")
  private @Nullable Multiline multiline;

  private TextInputConfig() {}

  @Normalizer(value = "labelVisible", strategy = Normalizer.Strategy.BEFORE)
  private Object writeLabelVisible(Context context) {
    return preserve(context, labelVisible);
  }

  @Override
  public void validate(ValidationContext c) {
    super.validate(c);
    require(
        c,
        "initial",
        initial == null
            || DialogInput.Text.valid(
                initial, maxLength, multiline == null ? null : multiline.build()),
        "initial text exceeds the length or line limit.");
  }

  @Override
  public DialogInput render(TagResolver tags) {
    return new DialogInput.Text(
        key(),
        label(tags),
        width,
        labelVisible,
        initial == null ? "" : initial,
        maxLength,
        multiline == null ? null : multiline.build());
  }

  /**
   * Line and height limits for a multiline text input.
   *
   * @since 0.1.1
   */
  public static final class Multiline implements GheModel {
    @Optional
    @Validate("range=1|")
    @Describe("Maximum lines. Omit for no line limit. The character limit still applies.")
    private @Nullable Integer maxLines;

    @Optional
    @Validate("range=1|512")
    @Describe(
        "Height in pixels from 1 to 512. By default the client sizes the editor for the line limit"
            + " or four lines if unlimited.")
    private @Nullable Integer height;

    private Multiline() {}

    private DialogInput.Multiline build() {
      return new DialogInput.Multiline(maxLines, height);
    }
  }
}
