package io.github.fishingnetstudios.ghe.interaction;

import java.util.ArrayDeque;
import java.util.UUID;
import org.bukkit.entity.Player;

/** Main-thread state for one viewer. Queued work can outlive the last stack entry. */
final class PlayerQueue {
    private record Operation(int submittedAt, boolean nextTick, Runnable action) {}

    final Player player;
    final UUID id;
    final ArrayDeque<Session<?>> stack = new ArrayDeque<>();
    private final ArrayDeque<Operation> pending = new ArrayDeque<>();
    private final InteractionService service;
    private boolean running;
    private boolean scheduled;
    boolean ending;

    PlayerQueue(InteractionService service, Player player) {
        this.service = service;
        this.player = player;
        this.id = player.getUniqueId();
    }

    void enqueue(boolean nextTick, Runnable action) {
        pending.addLast(new Operation(tick(), nextTick, action));
        drain();
    }

    private int tick() {
        return service.plugin.getServer().getCurrentTick();
    }

    void end() {
        pending.clear();
        ending = true;
        drain();
    }

    // A callback may request cleanup, but its stack must stay intact until it returns.
    void callback(boolean inventoryClick, Runnable action) {
        boolean outer = running;
        running = true;
        try {
            action.run();
        } finally {
            // Inventory clicks must return to Paper before we close or open a view.
            if (inventoryClick && !outer && !scheduled && (ending || !pending.isEmpty())) schedule();
            running = outer;
            if (!outer && !scheduled) drain();
        }
    }

    private void drain() {
        if (running) return;
        running = true;
        try {
            while (true) {
                if (ending) {
                    service.clear(this);
                    ending = false;
                }
                Operation head = pending.peekFirst();
                if (head == null || scheduled) return;
                int now = tick();
                if ((head.nextTick && head.submittedAt == now) || !service.reserve(id, now)) {
                    schedule();
                    return;
                }
                pending.removeFirst();
                try {
                    head.action.run();
                } catch (RuntimeException failure) {
                    service.failed(this, failure);
                }
            }
        } finally {
            running = false;
            if (pending.isEmpty() && stack.isEmpty()) service.release(this);
        }
    }

    private void schedule() {
        scheduled = true;
        try {
            if (player.getScheduler().execute(service.plugin, () -> {
                scheduled = false;
                drain();
            }, null, 1)) return;
        } catch (RuntimeException failure) {
            service.plugin.getLogger().log(java.util.logging.Level.WARNING,
                    "Cannot schedule interaction for " + id, failure);
        }
        scheduled = false;
        pending.clear();
        ending = true;
        service.clear(this);
        pending.clear();
        ending = false;
    }
}
