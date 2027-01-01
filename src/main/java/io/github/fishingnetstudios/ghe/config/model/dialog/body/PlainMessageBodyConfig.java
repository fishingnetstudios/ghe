package io.github.fishingnetstudios.ghe.config.model.dialog.body;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Optional;
import io.github.fishingnetstudios.config.meta.Shape;
import io.github.fishingnetstudios.config.meta.Validate;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Message;
import io.github.fishingnetstudios.ghe.text.TextTemplate;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

/**
 * A standalone text message.
 *
 * @since 0.1.1
 */
@Shape(discriminator = "type", value = "plain_message")
public final class PlainMessageBodyConfig extends DialogBodyConfig {
  @Describe("MiniMessage text.")
  private TextTemplate contents;

  @Optional
  @Validate("range=1|1024")
  @Describe("Message width in pixels. Defaults to 200.")
  private int width = 200;

  @Override
  public Message render(TagResolver tags) {
    return new Message(contents.render(tags), width);
  }

  private PlainMessageBodyConfig() {}
}
