package io.github.fishingnetstudios.ghe.interaction;

import io.papermc.paper.threadedregions.scheduler.EntityScheduler;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

/**
 * One invocation of a medium, owned by a single player and service. Resuming reuses
 * the session and increments its counter. Only dispatch may be called from a worker.
 * {@snippet :
 * Session<String> step = Session.of(session -> {
 *     long count = session.openCount();
 *     lookup.thenAccept(value -> session.dispatch(count, () -> session.submit(Transition.complete(value))));
 * });
 * }
 * @since 0.1.0
 */
public abstract class Session<O> {
    private InteractionService service;
    private Player viewer;
    private EntityScheduler scheduler;
    Consumer<InvocationResult<O>> completion;
    private final List<ScheduledTask> tasks = new ArrayList<>();
    private long openCount;
    enum State { NEW, ACTIVE, PENDING, SUSPENDED, CLOSED }
    State state = State.NEW;

    /** Create a session with no additional suspension or cleanup work. @since 0.1.0 */
    public static <T> Session<T> of(Consumer<Session<T>> onOpen) {
        checkNotNull(onOpen, "onOpen");
        return new Session<>() {
            @Override
            protected void open() {
                onOpen.accept(this);
            }
        };
    }

    /** Present the medium on first use and each resume. @since 0.1.0 */
    protected abstract void open();

    /** Release temporary resources before a child takes over. @since 0.1.0 */
    protected void suspend(boolean retain) {}

    /** Release all resources, including after a partial open. @since 0.1.0 */
    protected void close() {}

    final void attach(InteractionService owner, Player player, Consumer<InvocationResult<O>> callback) {
        checkState(service == null, "A flow must create a fresh session for each invocation");
        service = owner;
        viewer = player;
        scheduler = player.getScheduler();
        completion = callback;
    }

    final void activate() {
        state = State.ACTIVE;
        openCount++;
        open();
    }

    /** Zero before first use, one on first open, incremented before every resume. @since 0.1.0 */
    public final long openCount() {
        return openCount;
    }

    public final Player player() {
        checkState(viewer != null, "Session has not started");
        return viewer;
    }

    public final Plugin plugin() {
        return service().plugin;
    }

    public final InteractionService service() {
        checkState(service != null, "Session has not started");
        return service;
    }

    /** True while the session can accept a decision. Call on the owner. @since 0.1.0 */
    public final boolean active() {
        return state == State.ACTIVE && service.current(viewer) == this;
    }

    /** Reject stale callbacks even when this same session is active again. @since 0.1.0 */
    public final boolean active(long expectedCount) {
        return openCount == expectedCount && active();
    }

    /** Reserve this opening immediately. Ghe executes the decision no earlier than the next tick. @since 0.1.0 */
    public final void submit(Transition<O> next) {
        submit(openCount, next);
    }

    /** Submit a delayed decision on the owner using the count captured before starting work. @since 0.1.0 */
    public final void submit(long expectedCount, Transition<O> next) {
        checkNotNull(next, "next");
        checkState(plugin().getServer().isPrimaryThread(), "Submit on main thread");
        if (!active(expectedCount)) return;
        state = State.PENDING;
        service.submit(this, expectedCount, next);
    }

    /** Schedule on the viewer without reserving a decision. Stale work is skipped. False means scheduling was rejected. @since 0.1.0 */
    public final boolean dispatch(long expectedCount, Runnable task) {
        checkNotNull(task, "task");
        checkState(scheduler != null, "Session has not started");
        return scheduler.execute(plugin(), () -> {
            if (active(expectedCount)) service.guard(this, task);
        }, null, 1);
    }

    /** Interrupt only the current use of this session after the supplied ticks. @since 0.1.0 */
    public final void scheduleTimeout(long ticks) {
        checkArgument(ticks > 0, "Expected positive timeout");
        checkState(plugin().getServer().isPrimaryThread() && active(), "Expected active session on main thread");
        long count = openCount;
        ScheduledTask task = scheduler.runDelayed(plugin(), ignored ->
                submit(count, Transition.interrupt(InterruptionReason.TIMEOUT)), null, ticks);
        checkState(task != null, "Viewer retired while scheduling timeout");
        tasks.add(task);
    }

    final void stopTasks() {
        tasks.forEach(ScheduledTask::cancel);
        tasks.clear();
    }
}
