package io.github.fishingnetstudios.ghe.config.model.dialog.action;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Shape;
import io.github.fishingnetstudios.ghe.config.ValidationContext;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Action;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Static;
import java.util.Map;
import net.kyori.adventure.text.event.ClickEvent;

/**
 * Command suggestion.
 *
 * @since 0.1.1
 */
@Shape(discriminator = "type", value = "suggest_command")
public final class SuggestCommandActionConfig extends DialogActionConfig {
  @Describe("Command suggestion.")
  private String command;

  @Override
  public void validate(ValidationContext c) {
    try {
      build();
    } catch (IllegalArgumentException failure) {
      throw c.error(
          "command", "ghe.dialog.action", Map.of(), "invalid suggest_command action.", failure);
    }
  }

  @Override
  public Action build() {
    return new Static(ClickEvent.suggestCommand(command));
  }

  private SuggestCommandActionConfig() {}
}
