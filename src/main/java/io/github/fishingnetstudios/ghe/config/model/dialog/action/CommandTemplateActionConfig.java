package io.github.fishingnetstudios.ghe.config.model.dialog.action;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Shape;
import io.github.fishingnetstudios.config.meta.Validate;
import io.github.fishingnetstudios.ghe.config.ValidationContext;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Action;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Command;
import java.util.Map;

/**
 * Command with input references such as $(name).
 *
 * @since 0.1.1
 */
@Shape(discriminator = "type", value = "command_template")
public final class CommandTemplateActionConfig extends DialogActionConfig {
  @Validate("not-blank")
  @Describe("Command with input references such as $(name).")
  private String template;

  @Override
  public void validate(ValidationContext c) {
    try {
      build();
    } catch (IllegalArgumentException failure) {
      throw c.error(
          "template", "ghe.dialog.action", Map.of(), "invalid command_template action.", failure);
    }
  }

  @Override
  public Action build() {
    return new Command(template);
  }

  private CommandTemplateActionConfig() {}
}
