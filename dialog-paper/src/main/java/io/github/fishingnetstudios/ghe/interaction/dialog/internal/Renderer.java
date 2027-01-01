package io.github.fishingnetstudios.ghe.interaction.dialog.internal;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Action;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Body;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Button;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Cancel;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Command;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Custom;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Item;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Message;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Native;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Show;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Static;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Submit;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Type;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogInput.Choice;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogInput.Range;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogInput.Text;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogInput.Toggle;
import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.body.PlainMessageDialogBody;
import io.papermc.paper.registry.data.dialog.input.DialogInput;
import io.papermc.paper.registry.data.dialog.input.SingleOptionDialogInput;
import io.papermc.paper.registry.data.dialog.input.TextDialogInput;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import io.papermc.paper.registry.set.RegistrySet;
import io.papermc.paper.registry.tag.TagKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import org.bukkit.Registry;
import org.jetbrains.annotations.Nullable;

/** Resolved against public factory signatures common to 1.21.7 and 26.3. */
final class Renderer {
  private Registry<Dialog> registry() {
    return RegistryAccess.registryAccess().getRegistry(RegistryKey.DIALOG);
  }

  private RegistrySet<Dialog> targets(DialogDefinition screen) {
    RegistryKey<Dialog> key = RegistryKey.DIALOG;
    if (screen.tag() != null) return registry().getTag(TagKey.create(key, screen.tag()));
    return RegistrySet.keySet(
        key, screen.dialogs().stream().map(id -> TypedKey.create(key, id)).toList());
  }

  void validate(DialogDefinition screen) {
    if (screen.type() == Type.DIALOG_LIST) {
      for (Key id : screen.dialogs()) registry().getOrThrow(id);
      if (screen.tag() != null) targets(screen);
    }
    for (Button control : screen.actions()) validate(control);
    if (screen.exitAction() != null) validate(screen.exitAction());
  }

  private void validate(Button control) {
    if (control.action() instanceof Show target) registry().getOrThrow(target.dialog());
    if (control.action() instanceof Native nativeAction)
      checkArgument(nativeAction.action() instanceof DialogAction, "Expected Paper DialogAction");
  }

  Dialog render(
      DialogDefinition screen,
      Map<String, Object> draft,
      @Nullable Component feedback,
      Function<Action, Key> route) {
    List<DialogBody> bodies = new ArrayList<>();
    if (feedback != null) bodies.add(DialogBody.plainMessage(feedback, 200));
    for (Body part : screen.body())
      bodies.add(
          switch (part) {
            case Message m -> message(m);
            case Item i ->
                DialogBody.item(
                    checkNotNull(i.item().get(), "dialog item").clone(),
                    message(i.description()),
                    i.decorations(),
                    i.tooltip(),
                    i.width(),
                    i.height());
          });
    List<DialogInput> controls =
        screen.inputs().stream().map(f -> input(f, draft.get(f.key()))).toList();
    DialogBase common =
        DialogBase.create(
            screen.title(),
            screen.externalTitle(),
            screen.canCloseWithEscape(),
            screen.pause(),
            DialogBase.DialogAfterAction.valueOf(screen.afterAction().name()),
            bodies,
            controls);
    List<ActionButton> buttons = screen.actions().stream().map(b -> button(b, route)).toList();
    ActionButton exit = button(screen.exitAction(), route);
    DialogType layout =
        switch (screen.type()) {
          case NOTICE ->
              buttons.isEmpty() ? DialogType.notice() : DialogType.notice(buttons.getFirst());
          case CONFIRMATION -> DialogType.confirmation(buttons.getFirst(), buttons.getLast());
          case MULTI_ACTION -> DialogType.multiAction(buttons, exit, screen.columns());
          case DIALOG_LIST ->
              DialogType.dialogList(targets(screen), exit, screen.columns(), screen.buttonWidth());
          case SERVER_LINKS -> DialogType.serverLinks(exit, screen.columns(), screen.buttonWidth());
        };
    return Dialog.create(factory -> factory.empty().base(common).type(layout));
  }

  private @Nullable PlainMessageDialogBody message(@Nullable Message m) {
    return m == null ? null : DialogBody.plainMessage(m.contents(), m.width());
  }

  private @Nullable ActionButton button(@Nullable Button b, Function<Action, Key> route) {
    if (b == null) return null;
    DialogAction value =
        switch (b.action()) {
          case null -> null;
          case Submit s -> DialogAction.customClick(route.apply(s), null);
          case Cancel c -> DialogAction.customClick(route.apply(c), null);
          case Static s -> DialogAction.staticAction(s.value());
          case Command c -> DialogAction.commandTemplate(c.template());
          case Custom c -> DialogAction.customClick(c.key(), c.additions());
          case Show s ->
              DialogAction.staticAction(ClickEvent.showDialog(registry().getOrThrow(s.dialog())));
          case Native n -> (DialogAction) n.action();
        };
    return ActionButton.create(b.label(), b.tooltip(), b.width(), value);
  }

  private DialogInput input(
      io.github.fishingnetstudios.ghe.interaction.dialog.DialogInput field,
      @Nullable Object value) {
    return switch (field) {
      case Text t ->
          DialogInput.text(
              t.key(),
              t.width(),
              t.label(),
              t.labelVisible(),
              value == null ? t.initial() : (String) value,
              t.maxLength(),
              t.multiline() == null
                  ? null
                  : TextDialogInput.MultilineOptions.create(
                      t.multiline().maxLines(), t.multiline().height()));
      case Toggle t ->
          DialogInput.bool(
              t.key(),
              t.label(),
              value == null ? t.initial() : (Boolean) value,
              t.onTrue(),
              t.onFalse());
      case Choice c ->
          DialogInput.singleOption(
              c.key(),
              c.width(),
              c.options().stream()
                  .map(o ->
                      SingleOptionDialogInput.OptionEntry.create(
                          o.id(), o.display(), value == null ? o.initial() : o.id().equals(value)))
                  .toList(),
              c.label(),
              c.labelVisible());
      case Range r ->
          DialogInput.numberRange(
              r.key(),
              r.width(),
              r.label(),
              r.labelFormat(),
              r.start(),
              r.end(),
              value == null ? r.initial() : (Float) value,
              r.step());
    };
  }
}
