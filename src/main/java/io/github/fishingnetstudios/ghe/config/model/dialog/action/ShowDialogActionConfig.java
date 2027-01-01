package io.github.fishingnetstudios.ghe.config.model.dialog.action;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Shape;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Action;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Show;
import net.kyori.adventure.key.Key;

/**
 * Registered dialog ID, for example example:settings.
 *
 * @since 0.1.1
 */
@Shape(discriminator = "type", value = "show_dialog")
public final class ShowDialogActionConfig extends DialogActionConfig {
  @Describe("Registered dialog ID, for example example:settings.")
  private Key dialog;

  @Override
  public Action build() {
    return new Show(dialog);
  }

  private ShowDialogActionConfig() {}
}
