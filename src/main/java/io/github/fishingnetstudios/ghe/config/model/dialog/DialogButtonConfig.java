package io.github.fishingnetstudios.ghe.config.model.dialog;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Optional;
import io.github.fishingnetstudios.config.meta.Validate;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import io.github.fishingnetstudios.ghe.config.model.dialog.action.DialogActionConfig;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Button;
import io.github.fishingnetstudios.ghe.text.TextTemplate;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.jetbrains.annotations.Nullable;

/**
 * A dialog button with an optional tooltip and action.
 *
 * @since 0.1.1
 */
public final class DialogButtonConfig implements GheModel {
  @Describe("Button text.")
  private TextTemplate label;

  @Optional
  @Describe("Hover text.")
  private @Nullable TextTemplate tooltip;

  @Optional
  @Validate("range=1|1024")
  @Describe("Button width in pixels. Defaults to 150.")
  private int width = 150;

  @Optional
  @Describe("Action on press. Omit to apply just the screen after-action.")
  private @Nullable DialogActionConfig action;

  Button render(TagResolver tags) {
    return new Button(
        label.render(tags),
        tooltip == null ? null : tooltip.render(tags),
        width,
        action == null ? null : action.build());
  }

  private DialogButtonConfig() {}
}
