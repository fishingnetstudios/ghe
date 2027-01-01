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
import io.github.fishingnetstudios.ghe.text.TextTemplate;
import java.util.List;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.jetbrains.annotations.Nullable;

/**
 * A choice from an ordered list of options.
 *
 * @since 0.1.1
 */
@Shape(discriminator = "type", value = "single_option")
public final class SingleOptionInputConfig extends DialogInputConfig {
  @Optional
  @Validate("range=1|1024")
  @Describe("Control width in pixels. Defaults to 200.")
  private int width = 200;

  @Optional
  @Describe("Show text or option label.")
  private boolean labelVisible = true;

  @Validate("not-empty")
  @Describe("Single-choice entries.")
  private List<Entry> options;

  private SingleOptionInputConfig() {}

  @Normalizer(value = "labelVisible", strategy = Normalizer.Strategy.BEFORE)
  private Object writeLabelVisible(Context context) {
    return preserve(context, labelVisible);
  }

  @Override
  public void validate(ValidationContext c) {
    super.validate(c);
    require(
        c,
        "options",
        options.stream().map(entry -> entry.id).distinct().count() == options.size()
            && options.stream().filter(entry -> entry.initial).count() <= 1,
        "expected unique choices and at most one initial option.");
  }

  @Override
  public DialogInput render(TagResolver tags) {
    return new DialogInput.Choice(
        key(),
        label(tags),
        width,
        labelVisible,
        options.stream().map(o -> o.render(tags)).toList());
  }

  /**
   * One choice in a single-option dialog input.
   *
   * @since 0.1.1
   */
  public static final class Entry implements GheModel {
    @Describe("Stable response ID.")
    private String id;

    @Optional
    @Describe("Option text. Defaults to its ID.")
    private @Nullable TextTemplate display;

    @Optional
    @Describe("Select this option initially.")
    private boolean initial = false;

    private Entry() {}

    private DialogInput.Option render(TagResolver tags) {
      return new DialogInput.Option(id, display == null ? null : display.render(tags), initial);
    }
  }
}
