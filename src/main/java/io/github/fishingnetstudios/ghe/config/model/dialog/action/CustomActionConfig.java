package io.github.fishingnetstudios.ghe.config.model.dialog.action;

import static io.github.fishingnetstudios.ghe.config.model.dialog.DialogSupport.require;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Optional;
import io.github.fishingnetstudios.config.meta.Shape;
import io.github.fishingnetstudios.ghe.config.ValidationContext;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Action;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Custom;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.nbt.api.BinaryTagHolder;
import org.jetbrains.annotations.Nullable;

/**
 * Namespaced custom action ID.
 *
 * @since 0.1.1
 */
@Shape(discriminator = "type", value = "custom")
public final class CustomActionConfig extends DialogActionConfig {
  @Describe("Namespaced custom action ID.")
  private Key id;

  @Optional
  @Describe("Optional SNBT compound with extra data.")
  private @Nullable String additions;

  @Override
  public void validate(ValidationContext c) {
    if (additions != null) {
      require(
          c,
          "additions",
          additions.strip().startsWith("{") && additions.strip().endsWith("}"),
          "expected a custom compound.");
    }
  }

  @Override
  public Action build() {
    return new Custom(id, additions == null ? null : BinaryTagHolder.binaryTagHolder(additions));
  }

  private CustomActionConfig() {}
}
