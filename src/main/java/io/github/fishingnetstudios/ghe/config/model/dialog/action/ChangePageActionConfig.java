package io.github.fishingnetstudios.ghe.config.model.dialog.action;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Shape;
import io.github.fishingnetstudios.config.meta.Validate;
import io.github.fishingnetstudios.ghe.config.ValidationContext;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Action;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Static;
import java.util.Map;
import net.kyori.adventure.text.event.ClickEvent;

/**
 * Book page, starting at 1.
 *
 * @since 0.1.1
 */
@Shape(discriminator = "type", value = "change_page")
public final class ChangePageActionConfig extends DialogActionConfig {
  @Validate("range=1|")
  @Describe("Book page, starting at 1.")
  private int page;

  @Override
  public void validate(ValidationContext c) {
    try {
      build();
    } catch (IllegalArgumentException failure) {
      throw c.error("page", "ghe.dialog.action", Map.of(), "invalid change_page action.", failure);
    }
  }

  @Override
  public Action build() {
    return new Static(ClickEvent.changePage(page));
  }

  private ChangePageActionConfig() {}
}
