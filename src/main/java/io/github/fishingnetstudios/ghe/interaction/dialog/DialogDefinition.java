package io.github.fishingnetstudios.ghe.interaction.dialog;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.nbt.api.BinaryTagHolder;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * A screen independent of a player or opening. Bind with Dialogs on the host owner.
 * {@snippet :
 * DialogDefinition screen = DialogDefinition.builder(Type.NOTICE, Component.text("Welcome"))
 *     .button(Button.submit(Component.text("OK"), "ok")).build();
 * }
 * @since 0.1.1
 */
public record DialogDefinition(
    Type type,
    Component title,
    @Nullable Component externalTitle,
    boolean canCloseWithEscape,
    boolean pause,
    AfterAction afterAction,
    List<Body> body,
    List<DialogInput> inputs,
    List<Button> actions,
    @Nullable Button exitAction,
    int columns,
    int buttonWidth,
    List<Key> dialogs,
    @Nullable Key tag,
    long timeoutTicks) {
  public enum Type {
    NOTICE,
    CONFIRMATION,
    MULTI_ACTION,
    DIALOG_LIST,
    SERVER_LINKS
  }

  public enum AfterAction {
    CLOSE,
    NONE,
    WAIT_FOR_RESPONSE
  }

  public sealed interface Body permits Message, Item {}

  public record Message(Component contents, int width) implements Body {
    public Message {
      checkNotNull(contents, "contents");
      size(width, 1024);
    }
  }

  /** Supplies an item on the owner for each rendering. Ghe clones the result. @since 0.1.1 */
  public record Item(
      Supplier<ItemStack> item,
      @Nullable Message description,
      boolean decorations,
      boolean tooltip,
      int width,
      int height)
      implements Body {
    public Item {
      checkNotNull(item, "item");
      size(width, 256);
      size(height, 256);
    }
  }

  public sealed interface Action permits Submit, Cancel, Static, Command, Custom, Show, Native {}

  public record Submit(String id) implements Action {
    public Submit {
      checkArgument(!checkNotNull(id, "action ID").isBlank(), "Expected a nonblank action ID");
    }
  }

  public record Cancel() implements Action {}

  public record Static(ClickEvent value) implements Action {
    public Static {
      checkNotNull(value, "click");
      // Adventure 5 changed Action from an enum to a hierarchy of action classes.
      checkArgument(value.action().readable(), "Click action cannot be sent to the client");
    }
  }

  public record Command(String template) implements Action {
    public Command {
      checkArgument(!checkNotNull(template, "command").isBlank(), "Expected command template");
      for (int offset = template.indexOf("$(");
          offset >= 0;
          offset = template.indexOf("$(", offset + 2)) {
        int end = template.indexOf(')', offset + 2);
        checkArgument(
            end > offset + 2
                && template
                    .substring(offset + 2, end)
                    .chars()
                    .allMatch(c -> c == '_' || Character.isLetterOrDigit((char) c)),
            "Invalid command variable at %s",
            offset);
      }
    }
  }

  public record Custom(Key key, @Nullable BinaryTagHolder additions) implements Action {
    public Custom {
      checkNotNull(key, "custom key");
    }
  }

  public record Show(Key dialog) implements Action {
    public Show {
      checkNotNull(dialog, "dialog");
    }
  }

  /** Host-supplied Paper DialogAction, including a callback with its own lifetime. @since 0.1.1 */
  public record Native(Object action) implements Action {
    public Native {
      checkNotNull(action, "Paper action");
    }
  }

  public record Button(
      Component label, @Nullable Component tooltip, int width, @Nullable Action action) {
    public Button {
      checkNotNull(label, "label");
      size(width, 1024);
    }

    public static Button submit(Component label, String id) {
      return new Button(label, null, 150, new Submit(id));
    }

    public static Button cancel(Component label) {
      return new Button(label, null, 150, new Cancel());
    }
  }

  private static void size(int value, int max) {
    checkArgument(value >= 1 && value <= max, "Expected dimension 1..%s", max);
  }

  public DialogDefinition {
    checkNotNull(type, "type");
    checkNotNull(title, "title");
    checkNotNull(afterAction, "afterAction");
    checkArgument(!pause || afterAction != AfterAction.NONE, "Cannot pause with NONE");
    checkArgument(timeoutTicks >= 0, "Negative timeout");
    checkArgument(columns > 0, "Expected positive columns");
    size(buttonWidth, 1024);
    body = List.copyOf(body);
    inputs = List.copyOf(inputs);
    actions = List.copyOf(actions);
    dialogs = List.copyOf(dialogs);
    checkArgument(
        inputs.stream().map(DialogInput::key).distinct().count() == inputs.size(),
        "Duplicate input key");
    for (Button control : actions) checkAdditions(control, inputs);
    if (exitAction != null) checkAdditions(exitAction, inputs);
    checkArgument(
        type == Type.DIALOG_LIST
            ? (tag != null) ^ (!dialogs.isEmpty())
            : tag == null && dialogs.isEmpty(),
        "Expected dialog references or a tag only for dialog lists");
    checkArgument(
        switch (type) {
          case NOTICE -> actions.size() <= 1 && exitAction == null;
          case CONFIRMATION -> actions.size() == 2 && exitAction == null;
          case MULTI_ACTION -> !actions.isEmpty();
          case DIALOG_LIST, SERVER_LINKS -> actions.isEmpty();
        },
        "Invalid buttons for %s",
        type);
  }

  public static Builder builder(Type type, Component title) {
    return new Builder(type, title);
  }

  /**
   * Returns whether a main or exit button can submit or cancel a managed session.
   * Native actions and client navigation do not report completion to Ghe.
   *
   * @since 0.1.1
   */
  public boolean hasManagedAction() {
    return actions.stream().anyMatch(DialogDefinition::managed)
        || exitAction != null && managed(exitAction);
  }

  private static boolean managed(Button button) {
    return button.action() instanceof Submit || button.action() instanceof Cancel;
  }

  private static void checkAdditions(Button control, List<DialogInput> fields) {
    if (control.action() instanceof Custom custom && custom.additions() != null) {
      String tag = custom.additions().string().strip();
      checkArgument(tag.startsWith("{") && tag.endsWith("}"), "Expected a custom compound");
      for (DialogInput field : fields) {
        String name = field.key();
        checkArgument(
            !java.util.regex.Pattern.compile(
                    "(?:^\\{|,)\\s*(?:" + name + "|'" + name + "'|\\\"" + name + "\\\")\\s*:")
                .matcher(tag)
                .find(),
            "Custom data shadows input %s",
            name);
      }
    }
  }

  /** Mutable builder. Built definitions copy the supplied lists. @since 0.1.1 */
  public static final class Builder {
    private final Type type;
    private final Component title;
    private Component external;
    private boolean escape = true, pause = true;
    private AfterAction after = AfterAction.CLOSE;
    private final List<Body> bodies = new ArrayList<>();
    private final List<DialogInput> inputs = new ArrayList<>();
    private final List<Button> actions = new ArrayList<>();
    private Button exit;
    private int columns = 2, width = 150;
    private List<Key> dialogs = List.of();
    private Key tag;
    private long timeout;

    private Builder(Type type, Component title) {
      this.type = checkNotNull(type, "type");
      this.title = checkNotNull(title, "title");
    }

    public Builder externalTitle(Component value) {
      external = checkNotNull(value, "externalTitle");
      return this;
    }

    public Builder escape(boolean value) {
      escape = value;
      return this;
    }

    public Builder pause(boolean value) {
      pause = value;
      return this;
    }

    public Builder afterAction(AfterAction value) {
      after = checkNotNull(value, "afterAction");
      return this;
    }

    public Builder body(Body value) {
      bodies.add(checkNotNull(value, "body"));
      return this;
    }

    public Builder input(DialogInput value) {
      inputs.add(checkNotNull(value, "input"));
      return this;
    }

    public Builder button(Button value) {
      actions.add(checkNotNull(value, "button"));
      return this;
    }

    public Builder exit(Button value) {
      exit = checkNotNull(value, "exit");
      return this;
    }

    public Builder columns(int value) {
      checkArgument(value > 0, "Expected positive columns");
      columns = value;
      return this;
    }

    public Builder buttonWidth(int value) {
      size(value, 1024);
      width = value;
      return this;
    }

    public Builder dialogs(List<Key> values) {
      dialogs = List.copyOf(values);
      return this;
    }

    public Builder tag(Key value) {
      tag = checkNotNull(value, "tag");
      return this;
    }

    public Builder timeout(long ticks) {
      checkArgument(ticks > 0, "Expected positive timeout");
      timeout = ticks;
      return this;
    }

    public DialogDefinition build() {
      return new DialogDefinition(
          type, title, external, escape, pause, after, bodies, inputs, actions, exit, columns,
          width, dialogs, tag, timeout);
    }
  }
}
