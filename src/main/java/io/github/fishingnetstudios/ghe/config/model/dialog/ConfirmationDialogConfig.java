package io.github.fishingnetstudios.ghe.config.model.dialog;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Shape;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Builder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

/**
 * A pair of buttons with distinct confirmation and dismissal roles.
 *
 * @since 0.1.1
 */
@Shape(discriminator = "type", value = "confirmation")
public final class ConfirmationDialogConfig extends DialogConfig {
  @Describe("Affirmative button.")
  private DialogButtonConfig yes;

  @Describe("Negative button. Escape invokes it when enabled.")
  private DialogButtonConfig no;

  @Override
  void layout(Builder builder, TagResolver tags) {
    builder.button(yes.render(tags)).button(no.render(tags));
  }

  private ConfirmationDialogConfig() {}
}
