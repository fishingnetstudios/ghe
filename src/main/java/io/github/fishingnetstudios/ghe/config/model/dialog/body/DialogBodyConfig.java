package io.github.fishingnetstudios.ghe.config.model.dialog.body;

import io.github.fishingnetstudios.config.meta.Denormalizer;
import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Discriminator;
import io.github.fishingnetstudios.ghe.config.internal.GheShape;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Body;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

/**
 * A message or item preview in a dialog.
 *
 * @since 0.1.1
 */
public sealed class DialogBodyConfig implements GheShape
    permits PlainMessageBodyConfig, ItemBodyConfig {
  @Discriminator
  @Describe("plain_message or item.")
  String type;

  DialogBodyConfig() {}

  @Denormalizer("type")
  final String readType(String value) {
    return GheShape.token(value);
  }

  /** Renders this body element with the provided placeholders. @since 0.1.1 */
  public Body render(TagResolver tags) {
    throw new IllegalStateException("Unresolved dialog body: " + type);
  }
}
