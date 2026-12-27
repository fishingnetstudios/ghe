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
import io.github.fishingnetstudios.ghe.interaction.menu.Menu;
import io.github.fishingnetstudios.ghe.interaction.menu.Metadata;
import io.github.fishingnetstudios.ghe.interaction.text.TextPrompt;
import io.github.fishingnetstudios.ghe.interaction.text.TextPromptSelector;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public final class InputSelector implements Flow<String, String> {
  private final Snapshot config;
  private final Map<Medium, Flow<String, String>> flows = new EnumMap<>(Medium.class);

  public InputSelector(Snapshot config, InteractionService service) {
    this.config = config;
    List<TextPrompt> prompts = config.screens().input().render().prompts();
    checkArgument(
        prompts.size() == 4 && prompts.stream().map(TextPrompt::medium).distinct().count() == 4,
        "Expected sign, book, chat (ordinary) and command in menus/warps.yml");
    for (TextPrompt prompt : prompts) {
      try {
        flows.put(
            prompt.medium(), new TextPromptSelector(List.of(prompt)).bind(service, "/warps reply"));
      } catch (IllegalArgumentException unsupported) {
        if (prompt.medium() != Medium.SIGN) throw unsupported;
      }
    }
  }

  @Override
  public Session<String> start(Player player, String initial) {
    Menu.Builder<String> menu =
        Menu.builder(Component.text(config.label(player, "input")), ".S.B.C.R.", "....X....");
    add(menu, player, initial, Medium.SIGN, 'S', Material.OAK_SIGN);
    add(menu, player, initial, Medium.BOOK, 'B', Material.WRITABLE_BOOK);
    add(menu, player, initial, Medium.CHAT, 'C', Material.PAPER);
    add(menu, player, initial, Medium.COMMAND, 'R', Material.COMMAND_BLOCK);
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
