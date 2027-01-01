package io.github.fishingnetstudios.ghe.config.model.dialog.action;

import io.github.fishingnetstudios.config.meta.Shape;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Action;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Cancel;

/**
 * Cancel the current interaction.
 *
 * @since 0.1.1
 */
@Shape(discriminator = "type", value = "cancel")
public final class CancelActionConfig extends DialogActionConfig {
  @Override
  public Action build() {
    return new Cancel();
  }

  private CancelActionConfig() {}
}
