package io.github.fishingnetstudios.ghe.interaction.text;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import io.github.fishingnetstudios.ghe.interaction.Flow;
import io.github.fishingnetstudios.ghe.interaction.Medium;
import io.github.fishingnetstudios.ghe.interaction.Transition;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Builder;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Button;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Type;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogForm;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogInput;
import io.github.fishingnetstudios.ghe.interaction.dialog.Dialogs;
import java.util.Map;
import net.kyori.adventure.text.Component;

/** Single text field. A timeout of zero leaves the dialog untimed. @since 0.1.1 */
public record DialogPrompt(
    Component title,
    Component label,
    Component submit,
    Component cancel,
    int maxLength,
    long timeoutTicks)
    implements TextPrompt {
  public DialogPrompt {
    checkNotNull(title, "title");
    checkNotNull(label, "label");
    checkNotNull(submit, "submit");
    checkNotNull(cancel, "cancel");
    checkArgument(
        maxLength > 0 && timeoutTicks >= 0, "Expected positive length and nonnegative timeout");
  }

  public Medium medium() {
    return Medium.DIALOG;
  }

  public Flow<String, String> bind(Dialogs dialogs) {
    Builder screen =
        DialogDefinition.builder(Type.MULTI_ACTION, title)
            .input(new DialogInput.Text("value", label, 200, true, "", maxLength, null))
            .button(Button.submit(submit, "submit"))
            .exit(Button.cancel(cancel));
    if (timeoutTicks > 0) screen.timeout(timeoutTicks);
    DialogForm<String> form =
        dialogs
            .bind(screen.build())
            .onSubmit((response, decision) -> {
              String value = response.text("value");
              decision.submit(value.isBlank() ? Transition.cancel() : Transition.complete(value));
            });
    return (player, initial) -> form.session(Map.of("value", initial));
  }
}
