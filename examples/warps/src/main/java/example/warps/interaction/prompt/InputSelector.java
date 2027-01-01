package example.warps.interaction.prompt;

import static com.google.common.base.Preconditions.*;
import static example.warps.interaction.menu.Controls.*;

import example.warps.config.Snapshot;
import io.github.fishingnetstudios.ghe.interaction.Flow;
import io.github.fishingnetstudios.ghe.interaction.InteractionService;
import io.github.fishingnetstudios.ghe.interaction.InvocationResult;
import io.github.fishingnetstudios.ghe.interaction.Medium;
import io.github.fishingnetstudios.ghe.interaction.Session;
import io.github.fishingnetstudios.ghe.interaction.Transition;
import io.github.fishingnetstudios.ghe.interaction.dialog.Dialogs;
import io.github.fishingnetstudios.ghe.interaction.menu.Menu;
import io.github.fishingnetstudios.ghe.interaction.menu.Metadata;
import io.github.fishingnetstudios.ghe.interaction.text.DialogPrompt;
import io.github.fishingnetstudios.ghe.interaction.text.TextPrompt;
import io.github.fishingnetstudios.ghe.interaction.text.TextPromptSelector;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public final class InputSelector implements Flow<String, String> {
  private final Snapshot config;
  private final Dialogs dialogs;
  private final Map<Medium, Flow<String, String>> flows = new LinkedHashMap<>();

  public InputSelector(Snapshot config, InteractionService service) {
    this.config = config;
    dialogs = service.dialogs();
    List<TextPrompt> prompts = config.screens().input().render().prompts();
    checkArgument(
        prompts.stream().map(TextPrompt::medium).distinct().count() == prompts.size(),
        "Expected unique input choices in menus/warps.yml");
    for (TextPrompt prompt : prompts) {
      if (prompt instanceof DialogPrompt dialog) {
        if (dialogs.supported()) {
          flows.put(
              Medium.DIALOG,
              (player, initial) ->
                  new DialogPrompt(
                          Component.text(config.label(player, "dialog")),
                          dialog.label(),
                          Component.text(config.label(player, "confirm")),
                          Component.text(config.label(player, "back")),
                          dialog.maxLength(),
                          dialog.timeoutTicks())
                      .bind(dialogs)
                      .start(player, initial));
        }
        continue;
      }
      try {
        flows.put(
            prompt.medium(), new TextPromptSelector(List.of(prompt)).bind(service, "/warps reply"));
      } catch (IllegalArgumentException unsupported) {
        if (prompt.medium() != Medium.SIGN) throw unsupported;
      }
    }
    checkArgument(!flows.isEmpty(), "No supported input choices in menus/warps.yml");
  }

  private static char symbol(Medium medium) {
    return medium == Medium.COMMAND ? 'R' : medium.name().charAt(0);
  }

  public boolean hasDialog() {
    return flows.containsKey(Medium.DIALOG);
  }

  public Dialogs dialogs() {
    return dialogs;
  }

  @Override
  public Session<String> start(Player player, String initial) {
    StringBuilder row = new StringBuilder(".........");
    int slot = 5 - flows.size();
    for (Medium medium : flows.keySet()) {
      row.setCharAt(slot, symbol(medium));
      slot += 2;
    }
    Menu.Builder<String> menu =
        Menu.builder(Component.text(config.label(player, "input")), row.toString(), "....X....");
    for (Medium medium : flows.keySet()) {
      Material material =
          switch (medium) {
            case DIALOG -> Material.PAPER;
            case SIGN -> Material.OAK_SIGN;
            case BOOK -> Material.WRITABLE_BOOK;
            case CHAT -> Material.FEATHER;
            case COMMAND -> Material.COMMAND_BLOCK;
            case MENU -> throw new IllegalStateException("Menu is not a text prompt");
          };
      add(menu, player, initial, medium, symbol(medium), material);
    }
    return menu.button('X', item(Material.ARROW, config.label(player, "back")), "ghe:close")
        .build()
        .session();
  }

  private boolean available(Player player, Medium medium) {
    if (!flows.containsKey(medium)) return false;
    if (medium != Medium.BOOK) return true;
    for (int i = 0; i < 9; i++) if (player.getInventory().getItem(i) == null) return true;
    return false;
  }

  private void add(
      Menu.Builder<String> menu,
      Player player,
      String initial,
      Medium medium,
      char symbol,
      Material material) {
    String label = medium.name().toLowerCase(Locale.ROOT);
    String action = "warps:" + label;
    menu.cell(
            symbol,
            new Menu.Cell(
                viewer ->
                    available(viewer, medium)
                        ? item(material, config.label(viewer, label))
                        : item(
                            Material.BARRIER,
                            config.label(viewer, label),
                            config.label(viewer, medium == Medium.BOOK ? "hotbar" : "no-sign")),
                action,
                Metadata.EMPTY,
                null,
                null,
                null))
        .action(
            action,
            click -> {
              if (!available(player, medium)) return Menu.Decision.stay();
              return go(
                  Transition.push(
                      flows.get(medium),
                      initial,
                      true,
                      result -> {
                        if (result instanceof InvocationResult.Success<String>(String text))
                          return Transition.complete(text);
                        if (result instanceof InvocationResult.Interrupted<String>)
                          player.sendMessage(Component.text(config.label(player, "retry")));
                        return Transition.resume();
                      }));
            });
  }
}
