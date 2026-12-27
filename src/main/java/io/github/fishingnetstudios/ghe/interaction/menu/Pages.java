package io.github.fishingnetstudios.ghe.interaction.menu;

import io.github.fishingnetstudios.ghe.interaction.menu.MenuSession.Address;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import static com.google.common.base.Preconditions.*;

/** Per-viewer page mapping. An absent lazy entry conveys no ownership information. */
final class Pages {
    record Position(Address address, Region.Entry entry) {}
    private final MenuSession<?> owner;
    private final String id;
    private final Region source;
    private final List<Integer> slots = new ArrayList<>();
    private final Map<Integer, Address> known = new HashMap<>();
    private List<Region.Entry> all = List.of();
    private List<Position> visible = List.of();
    private Predicate<Region.Entry> filter = entry -> true;
    private int page;
    private boolean next;
    private boolean ready;
    private long revision;
    private ScheduledTask animation;
    private ScheduledTask timeout;
    private int frame;

    Pages(MenuSession<?> owner, String id, Region source) {
        this.owner = owner;
        this.id = id;
        this.source = source;
        for (int slot = 0; slot < owner.menu.layout.length(); slot++) {
            Menu.Cell cell = owner.cell(slot);
            if (cell != null && id.equals(cell.region())) slots.add(slot);
        }
    }

    Position at(int slot) {
        int index = slots.indexOf(slot);
        return index < 0 || index >= visible.size() ? null : visible.get(index);
    }

    boolean frozen() { return animation != null; }
    int index() { return page; }
    boolean enabled(boolean forward) { return ready && !frozen() && (forward ? next : page > 0); }

    void open() {
        if (!ready) refresh();
    }

    void refresh() {
        if (source.lazy != null) {
            checkState(owner.active(), "Expected active menu for lazy refresh");
            load(page);
        } else {
            replace(source.eager.apply(owner.player()));
        }
    }

    private Address identity(Region.Entry entry, int index) {
        return source.keyed ? new Address.Keyed(id, entry.key()) : new Address.Positional(id, index);
    }

    void replace(List<Region.Entry> entries) {
        update(entries, filter, true);
    }

    void filter(Predicate<Region.Entry> predicate) {
        update(all, checkNotNull(predicate), false);
    }

    void edit(ConsumerChange change) {
        List<Region.Entry> candidate = new ArrayList<>(all);
        change.apply(candidate);
        replace(candidate);
    }

    interface ConsumerChange { void apply(List<Region.Entry> entries); }

    private void update(List<Region.Entry> entries, Predicate<Region.Entry> predicate, boolean authoritative) {
        checkState(source.eager != null, "Lazy regions use refresh and explicit removal");
        List<Region.Entry> candidate = List.copyOf(entries);
        Set<Address> addresses = new HashSet<>();
        List<Position> matches = new ArrayList<>();
        for (int i = 0; i < candidate.size(); i++) {
            Region.Entry entry = candidate.get(i);
            Address address = identity(entry, i);
            checkArgument(addresses.add(address), "Duplicate region key %s", entry.key());
            if (predicate.test(entry)) matches.add(new Position(address, entry));
        }
        int capacity = slots.size();
        int selected = Math.min(page, Math.max(0, matches.size() - 1) / capacity);
        int start = selected * capacity;
        int end = Math.min(matches.size(), start + capacity);
        all = candidate;
        filter = predicate;
        visible = List.copyOf(matches.subList(start, end));
        page = selected;
        next = end < matches.size();
        ready = true;
        if (authoritative) owner.removeMissing(id, addresses);
        owner.render();
    }

    void remove(Address address) {
        checkArgument(source.keyed == (address instanceof Address.Keyed),
                "Region %s requires %s", id, source.keyed ? "a string key" : "an absolute index");
        checkState(source.lazy != null, "Use edit for eager content");
        checkState(owner.active(), "Expected active menu for lazy removal");
        stop();
        known.clear();
        visible = List.of();
        ready = false;
        owner.remove(address);
        load(page);
    }

    void turn(boolean forward) {
        if (!enabled(forward)) return;
        int requested = page + (forward ? 1 : -1);
        if (source.lazy != null) load(requested);
        else {
            page = requested;
            update(all, filter, false);
        }
    }

    void stop() {
        revision++;
        if (animation != null) animation.cancel();
        if (timeout != null) timeout.cancel();
        animation = timeout = null;
    }

    private void load(int requested) {
        stop();
        long request = revision;
        long count = owner.openCount();
        frame = 0;
        try {
            animation = owner.player().getScheduler().runAtFixedRate(owner.plugin(), task -> {
                if (owner.active(count) && revision == request) {
                    try {
                        owner.controls(id, source.loading.apply(++frame));
                    } catch (RuntimeException failure) {
                        fail(request, failure);
                    }
                }
            }, null, 5, 5);
            checkState(animation != null, "Viewer retired");
            timeout = owner.player().getScheduler().runDelayed(owner.plugin(),
                    task -> {
                        if (owner.active(count)) fail(request, new java.util.concurrent.TimeoutException(id));
                    }, null, source.timeout);
            checkState(timeout != null, "Viewer retired");
            owner.controls(id, source.loading.apply(frame));
            Region.Request query = new Region.Request(owner.player().getUniqueId(), requested, slots.size());
            source.lazy.apply(query).whenComplete((result, failure) -> owner.dispatch(count, () -> {
                if (revision != request) return;
                if (failure != null) {
                    fail(request, failure);
                    return;
                }
                try {
                    accept(requested, checkNotNull(result, "page"));
                } catch (RuntimeException invalid) {
                    if (revision == request) fail(request, invalid);
                    else throw invalid;
                }
            }));
        } catch (RuntimeException failure) {
            fail(request, failure);
        }
    }

    private void accept(int requested, Region.Page result) {
        int capacity = slots.size();
        checkArgument(result.entries().size() <= capacity, "Too many entries for %s", id);
        int start = Math.multiplyExact(requested, capacity);
        Map<Integer, Address> updated = new HashMap<>(known);
        for (int i = 0; i < capacity; i++) updated.remove(start + i);
        Set<Address> addresses = new HashSet<>(updated.values());
        List<Position> entries = new ArrayList<>();
        for (Region.Entry entry : result.entries()) {
            int index = Math.addExact(start, entries.size());
            Address address = identity(entry, index);
            checkArgument(addresses.add(address), "Duplicate key %s in %s", entry.key(), id);
            updated.put(index, address);
            entries.add(new Position(address, entry));
        }
        stop();
        known.clear();
        known.putAll(updated);
        page = requested;
        visible = List.copyOf(entries);
        next = result.hasNext();
        ready = true;
        owner.render();
    }

    private void fail(long request, Throwable failure) {
        if (revision != request) return;
        stop();
        owner.render();
        owner.menu.failure.accept(failure);
    }
}
