package io.github.fishingnetstudios.ghe.interaction.dialog;

import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import io.github.fishingnetstudios.ghe.interaction.InterruptionReason;
import io.github.fishingnetstudios.ghe.interaction.Session;
import io.github.fishingnetstudios.ghe.interaction.Transition;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletionStage;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

/** Internal, owner-confined session for one form or host-provided screen. @since 0.1.1 */
@ApiStatus.Internal
public final class DialogSession<O> extends Session<O> {
  private final Dialogs owner;
  private final @Nullable DialogForm<O> form;
  private final @Nullable Function<Dialogs.Reply<O>, ?> factory;
  private final long timeout;
  private Map<String, Object> draft;
  private @Nullable Component feedback;
  private boolean claimed;
  private Runnable cleanup = () -> {};

  DialogSession(DialogForm<O> form, Map<String, Object> draft) {
    this.form = form;
    this.owner = form.owner;
    this.factory = null;
    this.timeout = form.definition.timeoutTicks();
    this.draft = draft;
  }

  DialogSession(Dialogs owner, Function<Dialogs.Reply<O>, ?> factory, long timeout) {
    this.owner = owner;
    this.factory = factory;
    this.timeout = timeout;
    this.form = null;
    this.draft = Map.of();
  }

  @Override
  protected void open() {
    checkState(service().dialogs() == owner, "Dialog belongs to a different host");
    claimed = false;
    long count = openCount();
    if (timeout > 0) scheduleTimeout(timeout);
    if (form != null) {
      owner.present(this, form.definition, draft, feedback);
    } else {
      Dialogs.Reply<O> reply =
          new Dialogs.Reply<>() {
            public void complete(Player responder, O value) {
              resolve(responder, Transition.complete(checkNotNull(value, "value")));
            }

            public void cancel(Player responder) {
              resolve(responder, Transition.cancel());
            }

            public void onClose(Runnable task) {
              owner.checkOwner();
              checkState(active(count), "Opening is no longer active");
              Runnable old = cleanup;
              checkNotNull(task, "task");
              cleanup =
                  () -> {
                    try {
                      task.run();
                    } finally {
                      old.run();
                    }
                  };
            }

            private void resolve(Player responder, Transition<O> decision) {
              owner.checkOwner();
              if (checkNotNull(responder, "responder") == player()
                  && active(count)
                  && responder.isOnline()
                  && !claimed) {
                claimed = true;
                submit(count, decision);
              }
            }
          };
      Object dialog = checkNotNull(factory.apply(reply), "host dialog");
      if (active(count)) owner.send(player(), dialog);
    }
  }

  void receive(DialogDefinition.Action action, @Nullable Object view) {
    if (!active() || claimed) return;
    claimed = true;
    owner.remove(this);
    if (action instanceof DialogDefinition.Cancel) {
      submit(Transition.cancel());
      return;
    }
    DialogResponse response;
    try {
      List<DialogInput> inputs = form.definition.inputs();
      Map<String, Object> values = owner.values(view, inputs);
      for (DialogInput input : inputs) {
        if (input instanceof DialogInput.Text text
            && values.get(input.key()) instanceof String value
            && value.length() > text.maxLength()) {
          submit(Transition.interrupt(InterruptionReason.INPUT_TOO_LONG));
          return;
        }
      }
      response = new DialogResponse(((DialogDefinition.Submit) action).id(), inputs, values);
    } catch (IllegalArgumentException invalid) {
      submit(Transition.interrupt(InterruptionReason.INVALID_DIALOG_RESPONSE));
      return;
    }
    draft = response.values();
    feedback = null;
    new Choice().run(response, form.handler);
  }

  @Override
  protected void suspend(boolean retain) {
    owner.remove(this);
    Runnable release = cleanup;
    cleanup = () -> {};
    release.run();
  }

  @Override
  protected void close() {
    suspend(false);
  }

  private final class Choice implements DialogForm.Decision<O> {
    private final long count = openCount();
    private boolean done;

    private boolean reserve() {
      owner.checkOwner();
      if (!active(count)) return false;
      checkState(!done, "Already resolved this submission");
      done = true;
      return true;
    }

    <T> void run(T value, BiConsumer<T, DialogForm.Decision<O>> handler) {
      handler.accept(value, this);
      checkState(done || !active(count), "Dialog handler must submit, retry or await");
    }

    public void submit(Transition<O> next) {
      checkNotNull(next, "transition");
      if (reserve()) DialogSession.this.submit(count, next);
    }

    public void retry(Component message) {
      checkNotNull(message, "message");
      if (!reserve()) return;
      feedback = message;
      DialogSession.this.submit(count, Transition.resume());
    }

    public <T> void await(
        CompletionStage<T> work, BiConsumer<T, DialogForm.Decision<O>> continuation) {
      checkNotNull(work, "work");
      checkNotNull(continuation, "continuation");
      if (!reserve()) return;
      work.whenComplete((result, error) -> {
        try {
          if (!dispatch(
              count,
              () -> {
                if (error != null)
                  throw new IllegalStateException("Dialog validation failed", error);
                new Choice().run(result, continuation);
              })) owner.rejected(DialogSession.this, count, null);
        } catch (RuntimeException failure) {
          owner.rejected(DialogSession.this, count, failure);
        }
      });
    }
  }
}
