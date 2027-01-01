package io.github.fishingnetstudios.ghe.config.model.dialog.action;

import io.github.fishingnetstudios.config.meta.Denormalizer;
import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Discriminator;
import io.github.fishingnetstudios.ghe.config.internal.GheShape;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Action;

/**
 * A native or managed button action.
 *
 * @since 0.1.1
 */
public sealed class DialogActionConfig implements GheShape
    permits SubmitActionConfig,
        CancelActionConfig,
        OpenUrlActionConfig,
        RunCommandActionConfig,
        SuggestCommandActionConfig,
        CopyToClipboardActionConfig,
        ChangePageActionConfig,
        ShowDialogActionConfig,
        CommandTemplateActionConfig,
        CustomActionConfig {
  @Discriminator
  @Describe("Managed submit or cancel, or a native button action.")
  String type;

  DialogActionConfig() {}

  @Denormalizer("type")
  final String readType(String value) {
    return GheShape.token(value);
  }

  /** Creates the action for a validated button. @since 0.1.1 */
  public Action build() {
    throw new IllegalStateException("Unresolved button action: " + type);
  }
}
