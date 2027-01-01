package io.github.fishingnetstudios.ghe.config.model.dialog;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Optional;
import io.github.fishingnetstudios.config.meta.Shape;
import io.github.fishingnetstudios.config.meta.Validate;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Builder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.jetbrains.annotations.Nullable;

/**
 * A grid of links supplied by the server.
 *
 * @since 0.1.1
 */
@Shape(discriminator = "type", value = "server_links")
public final class ServerLinksDialogConfig extends DialogConfig {
  @Optional
  @Validate("range=1|")
  @Describe("Column count. Defaults to 2.")
  private int columns = 2;

  @Optional
  @Validate("range=1|1024")
  @Describe("List button width in pixels. Defaults to 150.")
  private int buttonWidth = 150;

  @Optional
  @Describe("Separate exit button. Escape invokes it when enabled.")
  private @Nullable DialogButtonConfig exitAction;

  @Override
  void layout(Builder builder, TagResolver tags) {
    builder.columns(columns).buttonWidth(buttonWidth);
    if (exitAction != null) builder.exit(exitAction.render(tags));
  }

  private ServerLinksDialogConfig() {}
}
