package io.github.fishingnetstudios.ghe.interaction.dialog.internal;

import static com.google.common.base.Preconditions.checkArgument;

import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogInput;
import io.papermc.paper.connection.PlayerGameConnection;
import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.dialog.DialogResponseView;
import io.papermc.paper.event.player.PlayerCustomClickEvent;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

/** Typed adapter loaded by core only after the Minecraft version check. @since 0.1.1 */
@ApiStatus.Internal
public final class PaperDialogs implements DialogBackend {
  private final Renderer renderer = new Renderer();
  private final @Nullable Dismissal dismissal = Dismissal.resolve();

  public boolean managed() {
    return true;
  }

  public void show(Player player, Object value) {
    checkArgument(value instanceof Dialog, "Expected a Paper Dialog");
    player.showDialog((Dialog) value);
  }

  public boolean dismiss(Player player) {
    return dismissal != null && dismissal.clear(player);
  }

  public void validate(DialogDefinition screen) {
    renderer.validate(screen);
  }

  public Dialog render(
      DialogDefinition screen,
      Map<String, Object> draft,
      @Nullable Component feedback,
      Function<DialogDefinition.Action, Key> route) {
    return renderer.render(screen, draft, feedback, route);
  }

  public Class<? extends Event> event() {
    return PlayerCustomClickEvent.class;
  }

  public Key key(Event event) {
    return ((PlayerCustomClickEvent) event).getIdentifier();
  }

  public @Nullable Player player(Event event) {
    return ((PlayerCustomClickEvent) event).getCommonConnection()
            instanceof PlayerGameConnection game
        ? game.getPlayer()
        : null;
  }

  public @Nullable DialogResponseView view(Event event) {
    return ((PlayerCustomClickEvent) event).getDialogResponseView();
  }

  public Map<String, Object> values(@Nullable Object view, List<DialogInput> inputs) {
    if (view == null) {
      checkArgument(inputs.isEmpty(), "Missing response");
      return Map.of();
    }
    DialogResponseView response = (DialogResponseView) view;
    ResponseShape.validate(response.payload().string(), inputs);
    Map<String, Object> data = new HashMap<>();
    for (DialogInput input : inputs) {
      String key = input.key();
      Object value =
          switch (input) {
            case DialogInput.Toggle ignored -> response.getBoolean(key);
            case DialogInput.Range ignored -> response.getFloat(key);
            default -> response.getText(key);
          };
      data.put(key, value);
    }
    return data;
  }
}
