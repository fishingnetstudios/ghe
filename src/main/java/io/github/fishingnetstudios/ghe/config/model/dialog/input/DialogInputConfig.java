package io.github.fishingnetstudios.ghe.config.model.dialog.input;

import static io.github.fishingnetstudios.ghe.config.model.dialog.DialogSupport.require;

import io.github.fishingnetstudios.config.meta.Denormalizer;
import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Discriminator;
import io.github.fishingnetstudios.config.meta.Validate;
import io.github.fishingnetstudios.ghe.config.ValidationContext;
import io.github.fishingnetstudios.ghe.config.internal.GheShape;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogInput;
import io.github.fishingnetstudios.ghe.text.TextTemplate;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

/**
 * Shared properties of a dialog input. Register shapes with
 * {@link io.github.fishingnetstudios.ghe.config.adapter.GheAdapters#registerShapes} before loading.
 *
 * @since 0.1.1
 */
public sealed class DialogInputConfig implements GheShape
    permits TextInputConfig, BooleanInputConfig, SingleOptionInputConfig, NumberRangeInputConfig {
  // Config inherits fields using Java visibility rules.
  @Discriminator
  @Describe("text, boolean, single_option or number_range.")
  String type;

  @Validate("not-empty")
  @Describe("Unique input variable containing only letters, digits and underscores.")
  String key;

  @Describe("Display label.")
  TextTemplate label;

  // Config instantiates the base to read the discriminator before selecting a shape.
  DialogInputConfig() {}

  @Denormalizer("type")
  final String readType(String value) {
    return GheShape.token(value);
  }

  /** Returns the input identifier. @since 0.1.1 */
  public final String key() {
    return key;
  }

  final Component label(TagResolver tags) {
    return label.render(tags);
  }

  @Override
  public void validate(ValidationContext c) {
    require(
        c,
        "type",
        getClass() != DialogInputConfig.class,
        "expected a registered dialog input type.");
    require(
        c,
        "key",
        key.chars().allMatch(ch -> Character.isLetterOrDigit((char) ch) || ch == '_'),
        "expected only letters, digits and underscores.");
  }

  /** Renders a validated input with the given placeholders. @since 0.1.1 */
  public DialogInput render(TagResolver tags) {
    throw new IllegalStateException("Unresolved dialog input type: " + type);
  }
}
