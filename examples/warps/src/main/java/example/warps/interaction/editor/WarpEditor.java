package example.warps.interaction.editor;

import static com.google.common.base.Preconditions.*;
import static example.warps.interaction.menu.Controls.*;

import example.warps.WarpsPlugin;
import example.warps.interaction.picker.Pickers;
import example.warps.interaction.picker.Pickers.Choice;
import example.warps.interaction.picker.Pickers.Kind;
import example.warps.interaction.prompt.InputSelector;
import example.warps.storage.Change;
import io.github.fishingnetstudios.ghe.interaction.Flow;
import io.github.fishingnetstudios.ghe.interaction.InvocationResult;
import io.github.fishingnetstudios.ghe.interaction.Session;
import io.github.fishingnetstudios.ghe.interaction.Transition;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogForm;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogInput;
import io.github.fishingnetstudios.ghe.interaction.menu.Menu;
import java.util.Map;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public final class WarpEditor implements Flow<String, Change> {
  private final WarpsPlugin host;
  private final Pickers pickers;
  private final InputSelector inputs;

  public WarpEditor(WarpsPlugin host, Pickers pickers, InputSelector inputs) {
    this.host = host;
    this.pickers = pickers;
    this.inputs = inputs;
  }

  @Override
  public Session<Change> start(Player player, String original) {
    Edit edit =
        new Edit(player, new Draft(player, host.snapshot(), original.isEmpty() ? null : original));
    return original.isEmpty()
        ? Session.of(session -> session.submit(edit.name(true)))
        : edit.review();
  }

  private final class Edit {
    private final Player player;
    private final Draft draft;

    Edit(Player player, Draft draft) {
      this.player = player;
      this.draft = draft;
    }

    String text(String key) {
      return host.snapshot().label(player, key);
    }

    Transition<Change> name(boolean guided) {
      player.sendMessage(Component.text(text("name")));
      return Transition.push(
          inputs,
          draft.name,
          true,
          result -> {
            if (result instanceof InvocationResult.Success<String>(String value)) {
              if (!Change.valid(value)
                  || (!value.equals(draft.original)
                      && host.snapshot().warps().containsKey(value))) {
                player.sendMessage(Component.text(text("invalid-name")));
                return name(guided);
              }
              draft.name = value;
              return guided ? pick(Kind.ICON, true) : Transition.replace(review());
            }
            return guided ? Transition.cancel() : Transition.resume();
          });
    }

    Transition<Change> pick(Kind kind, boolean guided) {
      return Transition.push(
          pickers.flow(kind),
          guided && kind != Kind.ICON,
          true,
          result -> {
            if (result instanceof InvocationResult.Success<Choice>(Choice value)) {
              draft.choose(kind, value);
              if (!guided) return Transition.replace(review());
              return switch (kind) {
                case ICON -> pick(Kind.SOUND, true);
                case SOUND -> pick(Kind.PARTICLE, true);
                case PARTICLE -> Transition.replace(review());
              };
            }
            if (!guided) return Transition.resume();
            if (result instanceof InvocationResult.Interrupted<Choice>) return Transition.cancel();
            return switch (kind) {
              case ICON -> name(true);
              case SOUND -> pick(Kind.ICON, true);
              case PARTICLE -> pick(Kind.SOUND, true);
            };
          });
    }

    Transition<Change> cooldown() {
      player.sendMessage(Component.text(text("cooldown")));
      return Transition.push(
          inputs,
          draft.fields.getOrDefault("cooldown-seconds", 10).toString(),
          true,
          result -> {
            if (result instanceof InvocationResult.Success<String>(String value)) {
              try {
                int seconds = Integer.parseInt(value.strip());
                if (seconds >= 0) {
                  draft.fields.put("cooldown-seconds", seconds);
                  return Transition.replace(review());
                }
              } catch (NumberFormatException invalid) {
                /* retry below */
              }
              player.sendMessage(Component.text(text("retry")));
              return cooldown();
            }
            return Transition.resume();
          });
    }

    Transition<Change> finish(boolean save) {
      return Transition.push(
          confirm(host.snapshot()),
          text(save ? "save" : "discard") + " · " + draft.name,
          true,
          result -> {
            if (!(result instanceof InvocationResult.Success<Boolean>)) return Transition.resume();
            return save ? Transition.complete(draft.change()) : Transition.cancel();
          });
    }

    private record Details(String name, int seconds) {}

    Transition<Change> details() {
      DialogDefinition screen =
          DialogDefinition.builder(
                  DialogDefinition.Type.MULTI_ACTION, Component.text(text("editor")))
              .input(
                  new DialogInput.Text(
                      "name", Component.text(text("name")), 200, true, draft.name, 32, null))
              .input(
                  new DialogInput.Text(
                      "seconds",
                      Component.text(text("cooldown")),
                      200,
                      true,
                      draft.fields.getOrDefault("cooldown-seconds", 10).toString(),
                      10,
                      null))
              .button(DialogDefinition.Button.submit(Component.text(text("confirm")), "apply"))
              .exit(DialogDefinition.Button.cancel(Component.text(text("back"))))
              .build();
      DialogForm<Details> form =
          inputs
              .dialogs()
              .bind(screen)
              .onSubmit((reply, decision) -> {
                String name = reply.text("name");
                if (!Change.valid(name)
                    || !name.equals(draft.original) && host.snapshot().warps().containsKey(name)) {
                  decision.retry(Component.text(text("invalid-name")));
                  return;
                }
                try {
                  int seconds = Integer.parseInt(reply.text("seconds").strip());
                  if (seconds >= 0) {
                    decision.submit(Transition.complete(new Details(name, seconds)));
                    return;
                  }
                } catch (NumberFormatException invalid) {
                  /* retry with both fields preserved */
                }
                decision.retry(Component.text(text("retry")));
              });
      Flow<String, Details> flow = (viewer, initial) -> form.session();
      return Transition.push(
          flow,
          draft.name,
          true,
          result -> {
            if (result instanceof InvocationResult.Success<Details>(Details values)) {
              draft.name = values.name();
              draft.fields.put("cooldown-seconds", values.seconds());
              return Transition.replace(review());
            }
            return Transition.resume();
          });
    }

    Session<Change> review() {
      Menu.Builder<Change> menu =
          Menu.<Change>builder(
                  Component.text(text("editor") + " · " + draft.name),
                  ".N.I.S.P.",
                  inputs.hasDialog() ? "..D.F.T.." : "..D...T..",
                  "..X...Y..")
              .button('N', item(Material.NAME_TAG, text("name"), draft.name), "warps:name")
              .button(
                  'I',
                  item(Material.matchMaterial(draft.icon), text("icon"), draft.icon),
                  "warps:icon")
              .button(
                  'S',
                  item(
                      Material.NOTE_BLOCK,
                      text("sound"),
                      String.valueOf(((Map<?, ?>) draft.fields.get("arrival")).get("sound"))),
                  "warps:sound")
              .button(
                  'P',
                  item(
                      Material.BLAZE_POWDER,
                      text("particle"),
                      draft.fields.getOrDefault("particle", "—").toString()),
                  "warps:particle")
              .button('D', item(Material.COMPASS, text("here"), draft.destination()), "warps:here")
              .button(
                  'T',
                  item(
                      Material.CLOCK,
                      text("cooldown"),
                      draft.fields.getOrDefault("cooldown-seconds", 10) + "s"),
                  "warps:cooldown")
              .button('X', item(Material.RED_DYE, text("discard")), "warps:discard")
              .button('Y', item(Material.LIME_DYE, text("save")), "warps:save")
              .action("warps:name", c -> go(name(false)))
              .action("warps:icon", c -> go(pick(Kind.ICON, false)))
              .action("warps:sound", c -> go(pick(Kind.SOUND, false)))
              .action("warps:particle", c -> go(pick(Kind.PARTICLE, false)))
              .action(
                  "warps:here",
                  c -> {
                    draft.here(player);
                    c.session()
                        .background(
                            c.address(), item(Material.COMPASS, text("here"), draft.destination()));
                    return Menu.Decision.stay();
                  })
              .action("warps:cooldown", c -> go(cooldown()))
              .action("warps:discard", c -> go(finish(false)))
              .action("warps:save", c -> go(finish(true)));
      if (inputs.hasDialog())
        menu.button(
                'F',
                item(Material.WRITABLE_BOOK, text("dialog"), text("name"), text("cooldown")),
                "warps:form")
            .action("warps:form", click -> go(details()));
      return menu.build().session();
    }
  }
}
