package io.github.fishingnetstudios.ghe.config.model.dialog.action;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Shape;
import io.github.fishingnetstudios.ghe.config.ValidationContext;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Action;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Static;
import java.util.Map;
import net.kyori.adventure.text.event.ClickEvent;

/**
 * Text to copy.
 *
 * @since 0.1.1
 */
@Shape(discriminator = "type", value = "copy_to_clipboard")
public final class CopyToClipboardActionConfig extends DialogActionConfig {
  @Describe("Text to copy.")
  private String value;

  @Override
  public void validate(ValidationContext c) {
    try {
      build();
    } catch (IllegalArgumentException failure) {
      throw c.error(
          "value", "ghe.dialog.action", Map.of(), "invalid copy_to_clipboard action.", failure);
    }
  }

  @Override
  public Action build() {
    return new Static(ClickEvent.copyToClipboard(value));
  }

  private CopyToClipboardActionConfig() {}
}
