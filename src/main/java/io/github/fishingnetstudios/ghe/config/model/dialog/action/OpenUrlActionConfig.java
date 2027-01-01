package io.github.fishingnetstudios.ghe.config.model.dialog.action;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Shape;
import io.github.fishingnetstudios.ghe.config.ValidationContext;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Action;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Static;
import java.util.Map;
import net.kyori.adventure.text.event.ClickEvent;

/**
 * Website URL.
 *
 * @since 0.1.1
 */
@Shape(discriminator = "type", value = "open_url")
public final class OpenUrlActionConfig extends DialogActionConfig {
  @Describe("Website URL.")
  private String url;

  @Override
  public void validate(ValidationContext c) {
    try {
      build();
    } catch (IllegalArgumentException failure) {
      throw c.error("url", "ghe.dialog.action", Map.of(), "invalid open_url action.", failure);
    }
  }

  @Override
  public Action build() {
    return new Static(ClickEvent.openUrl(url));
  }

  private OpenUrlActionConfig() {}
}
