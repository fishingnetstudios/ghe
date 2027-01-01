package io.github.fishingnetstudios.ghe.interaction.dialog;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import io.github.fishingnetstudios.ghe.interaction.Session;
import io.github.fishingnetstudios.ghe.interaction.Transition;
import java.util.Map;
import java.util.concurrent.CompletionStage;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.kyori.adventure.text.Component;

/**
 * Reusable binding. Each session is fresh. Only managed submissions invoke the handler.
 * {@snippet :
 * DialogForm<String> form = service.dialogs().bind(screen).map(reply -> reply.text("name"));
 * Session<String> step = form.session(Map.of("name", "spawn"));
 * }
 * @since 0.1.1
 */
public final class DialogForm<O> {
  final Dialogs owner;
  final DialogDefinition definition;
  final BiConsumer<DialogResponse, Decision<O>> handler;

  DialogForm(
      Dialogs owner, DialogDefinition definition, BiConsumer<DialogResponse, Decision<O>> handler) {
    this.owner = owner;
    this.definition = definition;
    this.handler = checkNotNull(handler, "handler");
  }

  public <T> DialogForm<T> map(Function<DialogResponse, T> mapper) {
    checkNotNull(mapper, "mapper");
    return onSubmit((response, decision) ->
        decision.submit(
            Transition.complete(checkNotNull(mapper.apply(response), "mapped result"))));
  }

  public <T> DialogForm<T> onSubmit(BiConsumer<DialogResponse, Decision<T>> handler) {
    return new DialogForm<>(owner, definition, handler);
  }

  public Session<O> session() {
    return session(Map.of());
  }

  public Session<O> session(Map<String, ?> initial) {
    Map<String, Object> copy = Map.copyOf(checkNotNull(initial, "initial"));
    copy.forEach((key, value) ->
        checkArgument(
            definition.inputs().stream().anyMatch(f -> f.key().equals(key) && f.accepts(value)),
            "Invalid initial value for %s",
            key));
    return new DialogSession<>(this, copy);
  }

  /**
   * Resolve once on the owner before the handler returns, or register detached work.
   * Retry reopens with preserved inputs and a fresh opening ID.
   * {@snippet :
   * decision.await(lookup, (taken, next) -> {
   *     if (taken) next.retry(Component.text("Name already taken"));
   *     else next.submit(Transition.complete(name));
   * });
   * }
   * @since 0.1.1
   */
  public interface Decision<O> {
    void submit(Transition<O> transition);

    void retry(Component message);

    <T> void await(CompletionStage<T> work, BiConsumer<T, Decision<O>> continuation);
  }
}
