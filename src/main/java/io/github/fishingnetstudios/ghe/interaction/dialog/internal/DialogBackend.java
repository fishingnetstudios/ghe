package io.github.fishingnetstudios.ghe.interaction.dialog.internal;

import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Action;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogInput;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

/** Boundary between host-owned sessions and version-specific Paper calls. @since 0.1.1 */
@ApiStatus.Internal
public interface DialogBackend {
  boolean managed();

  void show(Player player, Object value);

  boolean dismiss(Player player);

  void validate(DialogDefinition definition);

  Object render(
      DialogDefinition definition,
      Map<String, Object> draft,
      @Nullable Component feedback,
      Function<Action, Key> route);

  @Nullable Class<? extends Event> event();

  Key key(Event event);

  @Nullable Player player(Event event);

  @Nullable Object view(Event event);

  Map<String, Object> values(@Nullable Object view, List<DialogInput> inputs);
}
