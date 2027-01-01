package io.github.fishingnetstudios.ghe.config.model.dialog;

import static io.github.fishingnetstudios.ghe.config.model.dialog.DialogSupport.preserve;
import static io.github.fishingnetstudios.ghe.config.model.dialog.DialogSupport.require;

import io.github.fishingnetstudios.config.context.Context;
import io.github.fishingnetstudios.config.meta.Denormalizer;
import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Discriminator;
import io.github.fishingnetstudios.config.meta.Normalizer;
import io.github.fishingnetstudios.config.meta.Optional;
import io.github.fishingnetstudios.config.meta.Validate;
import io.github.fishingnetstudios.ghe.config.ValidationContext;
import io.github.fishingnetstudios.ghe.config.internal.GheShape;
import io.github.fishingnetstudios.ghe.config.model.dialog.body.DialogBodyConfig;
import io.github.fishingnetstudios.ghe.config.model.dialog.input.DialogInputConfig;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.AfterAction;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Builder;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Type;
import io.github.fishingnetstudios.ghe.text.TextTemplate;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.jetbrains.annotations.Nullable;

/**
 * A dialog layout selected by the type setting. Register shapes before loading.
 * {@snippet :
 * GheAdapters.registerShapes(factory);
 * DialogDefinition screen = new ConfigLoader(factory).load(file, DialogConfig.class).render();
 * }
 *
 * @since 0.1.1
 */
public sealed class DialogConfig implements GheShape
    permits NoticeDialogConfig,
        ConfirmationDialogConfig,
        MultiActionDialogConfig,
        DialogListConfig,
        ServerLinksDialogConfig {
  @Discriminator
  @Describe("notice, confirmation, multi_action, dialog_list or server_links.")
  String type;

  DialogConfig() {}

  @Denormalizer("type")
  final String readType(String value) {
    return GheShape.token(value);
  }

  @Describe("MiniMessage heading.")
  TextTemplate title;

  @Optional
  @Describe("Label when opened from a dialog list.")
  @Nullable TextTemplate externalTitle;

  @Optional
  @Describe("Allow Escape. Defaults to true.")
  boolean canCloseWithEscape = true;

  @Optional
  @Describe("Pause local play. Incompatible with none.")
  boolean pause = true;

  @Optional
  @Describe("close, none or wait_for_response.")
  AfterAction afterAction = AfterAction.CLOSE;

  @Optional
  @Describe("Ordered messages and item previews.")
  List<DialogBodyConfig> body = List.of();

  @Optional
  @Describe("Named inputs.")
  List<DialogInputConfig> inputs = List.of();

  @Optional
  @Validate("range=1|")
  @Describe("Duration in ticks. Omit for no timeout.")
  @Nullable Long timeoutTicks;

  @Normalizer(value = "canCloseWithEscape", strategy = Normalizer.Strategy.BEFORE)
  final Object writeCanCloseWithEscape(Context context) {
    return preserve(context, canCloseWithEscape);
  }

  @Normalizer(value = "pause", strategy = Normalizer.Strategy.BEFORE)
  final Object writePause(Context context) {
    return preserve(context, pause);
  }

  @Override
  public void validate(ValidationContext c) {
    require(c, "afterAction", !pause || afterAction != AfterAction.NONE, "disable pause for none.");
    Set<String> keys = new HashSet<>();
    for (int n = 0; n < inputs.size(); n++) {
      String key = inputs.get(n).key();
      if (!keys.add(key))
        throw c.elementError(
            "inputs", n, "ghe.dialog.duplicate", Map.of("key", key), "duplicate dialog key.");
    }
  }

  /** Renders a validated layout. Bind the result on the host owner. @since 0.1.1 */
  public final DialogDefinition render(TagResolver... placeholders) {
    TagResolver tags = TagResolver.resolver(placeholders);
    Builder builder =
        DialogDefinition.builder(
                Type.valueOf(type.toUpperCase(java.util.Locale.ROOT)), title.render(tags))
            .escape(canCloseWithEscape)
            .pause(pause)
            .afterAction(afterAction);
    if (externalTitle != null) builder.externalTitle(externalTitle.render(tags));
    if (timeoutTicks != null) builder.timeout(timeoutTicks);
    body.forEach(part -> builder.body(part.render(tags)));
    inputs.forEach(input -> builder.input(input.render(tags)));
    layout(builder, tags);
    return builder.build();
  }

  void layout(Builder builder, TagResolver tags) {
    throw new IllegalStateException("Unresolved dialog type: " + type);
  }
}
