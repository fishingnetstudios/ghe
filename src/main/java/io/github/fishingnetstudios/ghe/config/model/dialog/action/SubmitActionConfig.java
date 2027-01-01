package io.github.fishingnetstudios.ghe.config.model.dialog.action;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Shape;
import io.github.fishingnetstudios.config.meta.Validate;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Action;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Submit;

/**
 * Managed submission identifier.
 *
 * @since 0.1.1
 */
@Shape(discriminator = "type", value = "submit")
public final class SubmitActionConfig extends DialogActionConfig {
  @Validate("not-blank")
  @Describe("Managed submission identifier.")
  private String id;

  @Override
  public Action build() {
    return new Submit(id);
  }

  private SubmitActionConfig() {}
}
