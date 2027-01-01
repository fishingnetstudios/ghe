package io.github.fishingnetstudios.ghe.config.model.dialog;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Optional;
import io.github.fishingnetstudios.config.meta.Shape;
import io.github.fishingnetstudios.config.meta.Validate;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Builder;
import java.util.List;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.jetbrains.annotations.Nullable;

/**
 * An ordered grid of buttons.
 *
 * @since 0.1.1
 */
@Shape(discriminator = "type", value = "multi_action")
public final class MultiActionDialogConfig extends DialogConfig {
  @Validate("not-empty")
  @Describe("One or more buttons in display order.")
  private List<DialogButtonConfig> actions;

  @Optional
  @Validate("range=1|")
  @Describe("Column count. Defaults to 2.")
  private int columns = 2;

  @Optional
  @Describe("Separate exit button. Escape invokes it when enabled.")
  private @Nullable DialogButtonConfig exitAction;

  @Override
  void layout(Builder builder, TagResolver tags) {
    builder.columns(columns);
    actions.forEach(action -> builder.button(action.render(tags)));
    if (exitAction != null) builder.exit(exitAction.render(tags));
  }

  private MultiActionDialogConfig() {}
}
