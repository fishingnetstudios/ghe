package example.warps.config;

import static com.google.common.base.Preconditions.*;
import static io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.*;

import io.github.fishingnetstudios.ghe.concurrent.Prepared;
import io.github.fishingnetstudios.ghe.config.ConfigLoader;
import io.github.fishingnetstudios.ghe.config.model.dialog.DialogConfig;
import io.github.fishingnetstudios.ghe.i18n.Translations;
import io.github.fishingnetstudios.ghe.interaction.dialog.*;
import io.github.fishingnetstudios.ghe.text.TextTemplate;
import java.nio.file.Path;
import java.util.*;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.minimessage.tag.resolver.*;
import org.bukkit.entity.Player;

/** The editable screens and the action and input contracts used by Warp Adventure. */
public final class AdventureScreens {
  public enum Page {
    ADVENTURE(Type.MULTI_ACTION, "plan", "guide"),
    INSTRUCTIONS(Type.NOTICE, "next"),
    FILTERS(Type.MULTI_ACTION, "browse", "surprise"),
    PREFERENCES(Type.MULTI_ACTION, "preview", "review"),
    BOARDING_PASS(Type.CONFIRMATION, "depart", "back"),
    GUIDE(Type.DIALOG_LIST);

    final Type type;
    final List<String> ids;

    Page(Type type, String... ids) {
      this.type = type;
      this.ids = List.of(ids);
    }

    String file() {
      return "dialogs/" + name().toLowerCase(Locale.ROOT).replace('_', '-') + ".yml";
    }

    void validate(DialogDefinition screen) {
      checkArgument(screen.type() == type, "%s: expected type %s", file(), type);
      List<Action> actions = screen.actions().stream().map(Button::action).toList();
      List<Submit> expected = ids.stream().map(Submit::new).toList();
      checkArgument(
          actions.size() == expected.size()
              && actions.containsAll(expected)
              && (this != BOARDING_PASS || actions.equals(expected)),
          "%s: expected submit actions %s",
          file(),
          ids);
      Action exit = screen.exitAction() == null ? null : screen.exitAction().action();
      checkArgument(
          switch (this) {
            case ADVENTURE -> exit instanceof Cancel;
            case FILTERS, PREFERENCES -> new Submit("back").equals(exit);
            default -> exit == null;
          },
          "%s: invalid exit-action",
          file());
      checkArgument(
          screen.afterAction() == AfterAction.CLOSE, "%s: expected after-action close", file());
      if (this == GUIDE)
        checkArgument(
            screen.dialogs().contains(Key.key("minecraft:server_links")),
            "%s: dialogs must include minecraft:server_links",
            file());
      Map<String, DialogInput> inputs = new HashMap<>();
      screen.inputs().forEach(input -> inputs.put(input.key(), input));
      checkArgument(
          switch (this) {
            case FILTERS ->
                inputs.size() == 2
                    && inputs.get("query") instanceof DialogInput.Text
                    && inputs.get("local") instanceof DialogInput.Toggle;
            case PREFERENCES ->
                inputs.size() == 3
                    && inputs.get("sound") instanceof DialogInput.Toggle
                    && inputs.get("style") instanceof DialogInput.Choice choice
                    && choice.options().size() == 3
                    && List.of("default", "portal", "sparks").stream().allMatch(choice::accepts)
                    && inputs.get("intensity") instanceof DialogInput.Range range
                    && range.start() == 0
                    && range.end() == 100
                    && range.accepts(100f)
                    && range.accepts(0f);
            default -> inputs.isEmpty();
          },
          "%s: invalid inputs for %s",
          file(),
          this);
    }
  }

  private static final List<String> KEYS =
      List.of(
          "adventure",
          "welcome",
          "plan",
          "guide",
          "instructions",
          "return_hint",
          "local",
          "browse",
          "surprise",
          "empty",
          "reroll",
          "effects",
          "original",
          "portal",
          "sparks",
          "intensity",
          "test",
          "pass",
          "off");
  private final Map<Page, DialogConfig> pages;
  private final Translations<Map<String, Object>> labels;

  private AdventureScreens(
      Map<Page, DialogConfig> pages, Translations<Map<String, Object>> labels) {
    this.pages = Map.copyOf(pages);
    this.labels = labels;
  }

  static AdventureScreens load(
      Prepared.Builder builder, ConfigLoader loader, Path folder, Set<Locale> locales) {
    Map<Page, DialogConfig> pages = new EnumMap<>(Page.class);
    for (Page page : Page.values()) {
      Path file = folder.resolve(page.file());
      ConfigLoader.copyDefault(
          file, () -> AdventureScreens.class.getResourceAsStream("/" + page.file()));
      pages.put(page, builder.include(loader.prepare(file, DialogConfig.class)));
    }
    Path base = folder.resolve("dialogs/labels.yml");
    ConfigLoader.copyDefault(
        base, () -> AdventureScreens.class.getResourceAsStream("/dialogs/labels.yml"));
    Map<Locale, Path> overlays = WarpsConfig.locales(folder, "dialogs/labels");
    Translations<Map<String, Object>> labels = Translations.dictionary(base, overlays);
    for (Locale locale : locales)
      for (String key : KEYS)
        checkArgument(
            labels.select(locale).get(key) instanceof TextTemplate,
            "dialogs/labels.yml: expected text for %s (%s)",
            key,
            locale);
    return new AdventureScreens(pages, labels);
  }

  public void validate(Dialogs dialogs) {
    pages.forEach((page, config) -> {
      DialogDefinition screen = config.render();
      page.validate(screen);
      // Validate registry references before publication without opening the display-only guide.
      try {
        dialogs.bind(
            page == Page.GUIDE
                ? DialogDefinition.builder(Type.DIALOG_LIST, screen.title())
                    .dialogs(screen.dialogs())
                    .timeout(1)
                    .build()
                : screen);
      } catch (RuntimeException failure) {
        throw new IllegalArgumentException(page.file() + ": " + failure.getMessage(), failure);
      }
    });
  }

  public String label(Player player, String key) {
    return ((TextTemplate) labels.select(Snapshot.catalogLocale(player.locale())).get(key)).plain();
  }

  public DialogDefinition render(Page page, Snapshot config, Player player, TagResolver... values) {
    TagResolver.Builder tags = TagResolver.builder();
    for (String key : KEYS) tags.resolver(Placeholder.unparsed(key, label(player, key)));
    for (String key :
        List.of("back", "title", "close", "search", "sound", "particle", "travel", "cooldown"))
      tags.resolver(Placeholder.unparsed(key, config.label(player, key)));
    return pages.get(page).render(tags.resolvers(values).build());
  }
}
