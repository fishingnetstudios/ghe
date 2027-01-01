package io.github.fishingnetstudios.ghe.config.model.dialog.body;

import static io.github.fishingnetstudios.ghe.config.model.dialog.DialogSupport.preserve;

import io.github.fishingnetstudios.config.context.Context;
import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Normalizer;
import io.github.fishingnetstudios.config.meta.Optional;
import io.github.fishingnetstudios.config.meta.Shape;
import io.github.fishingnetstudios.config.meta.Validate;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import io.github.fishingnetstudios.ghe.config.model.ItemStackConfig;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Item;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Message;
import io.github.fishingnetstudios.ghe.text.TextTemplate;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.jetbrains.annotations.Nullable;

/**
 * A preview of an item and its optional message.
 *
 * @since 0.1.1
 */
@Shape(discriminator = "type", value = "item")
public final class ItemBodyConfig extends DialogBodyConfig {
  @Describe("Item for preview.")
  private ItemStackConfig item;

  @Optional
  @Describe("Optional message displayed with the item.")
  private @Nullable Description description;

  @Optional
  @Validate("range=1|256")
  @Describe("Item width in pixels. Defaults to 16.")
  private int width = 16;

  @Optional
  @Validate("range=1|256")
  @Describe("Item height in pixels. Defaults to 16.")
  private int height = 16;

  @Optional
  @Describe("Include item decorations.")
  private boolean showDecorations = true;

  @Optional
  @Describe("Include item tooltip.")
  private boolean showTooltip = true;

  @Normalizer(value = "showDecorations", strategy = Normalizer.Strategy.BEFORE)
  private Object writeShowDecorations(Context context) {
    return preserve(context, showDecorations);
  }

  @Normalizer(value = "showTooltip", strategy = Normalizer.Strategy.BEFORE)
  private Object writeShowTooltip(Context context) {
    return preserve(context, showTooltip);
  }

  @Override
  public Item render(TagResolver tags) {
    return new Item(
        () -> item.render(tags),
        description == null ? null : description.render(tags),
        showDecorations,
        showTooltip,
        width,
        height);
  }

  private ItemBodyConfig() {}

  /**
   * The text and width of an item description.
   *
   * @since 0.1.1
   */
  public static final class Description implements GheModel {
    @Describe("MiniMessage text.")
    private TextTemplate contents;

    @Optional
    @Validate("range=1|1024")
    @Describe("Message width in pixels. Defaults to 200.")
    private int width = 200;

    private Description() {}

    private Message render(TagResolver tags) {
      return new Message(contents.render(tags), width);
    }
  }
}
