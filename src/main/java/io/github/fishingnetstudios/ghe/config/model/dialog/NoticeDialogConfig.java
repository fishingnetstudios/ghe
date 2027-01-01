package io.github.fishingnetstudios.ghe.config.model.dialog;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Optional;
import io.github.fishingnetstudios.config.meta.Shape;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Builder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.jetbrains.annotations.Nullable;

/**
 * A notice with an optional acknowledgement button.
 *
 * @since 0.1.1
 */
@Shape(discriminator = "type", value = "notice")
public final class NoticeDialogConfig extends DialogConfig {
  @Optional
  @Describe("Acknowledgement button. Omit to use the client default.")
  private @Nullable DialogButtonConfig button;

  @Override
  void layout(Builder builder, TagResolver tags) {
    if (button != null) builder.button(button.render(tags));
  }

  private NoticeDialogConfig() {}
}
