package io.github.fishingnetstudios.ghe.config.model.dialog;

import static io.github.fishingnetstudios.ghe.config.model.dialog.DialogSupport.require;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Optional;
import io.github.fishingnetstudios.config.meta.Shape;
import io.github.fishingnetstudios.config.meta.Validate;
import io.github.fishingnetstudios.ghe.config.ValidationContext;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Builder;
import java.util.List;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.jetbrains.annotations.Nullable;

/**
 * A grid of links to registered dialogs.
 *
 * @since 0.1.1
 */
@Shape(discriminator = "type", value = "dialog_list")
public final class DialogListConfig extends DialogConfig {
  @Optional
  @Validate("not-empty")
  @Describe("Registered dialog IDs for dialog_list.")
  private @Nullable List<Key> dialogs;

  @Optional
  @Describe("Registered dialog tag instead of individual IDs.")
  private @Nullable Key tag;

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
  public void validate(ValidationContext c) {
    super.validate(c);
    require(
        c,
        tag == null ? "dialogs" : "tag",
        (tag == null) != (dialogs == null),
        "supply either dialog IDs or one tag.");
  }

  @Override
  void layout(Builder builder, TagResolver tags) {
    builder.columns(columns).buttonWidth(buttonWidth);
    if (tag != null) builder.tag(tag);
    else builder.dialogs(dialogs);
    if (exitAction != null) builder.exit(exitAction.render(tags));
  }

  private DialogListConfig() {}
}
