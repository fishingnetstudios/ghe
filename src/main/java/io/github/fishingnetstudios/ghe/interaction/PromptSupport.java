package io.github.fishingnetstudios.ghe.interaction;

import io.papermc.paper.math.BlockPosition;
import io.papermc.paper.math.Position;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.List;
import net.kyori.adventure.text.Component;
import org.bukkit.block.sign.Side;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.EventPriority;
import org.bukkit.plugin.EventExecutor;

/** Resolve optional public APIs once per service. No optional types in shared signatures. */
final class PromptSupport {
    private static final String PAPER = "io.papermc.paper.";
    final Signs signs;

    PromptSupport(InteractionService service) {
        signs = resolve(Signs::new);
        if (signs != null) register(service, signs.event, (listener, event) -> signs.receive(service, event));
    }

    private static void register(InteractionService service, Class<?> type, EventExecutor executor) {
        service.plugin.getServer().getPluginManager().registerEvent(type.asSubclass(Event.class), service,
                EventPriority.HIGH, executor, service.plugin, true);
    }

    private interface Lookup<T> {
        T resolve() throws ReflectiveOperationException;
    }

    private static <T> T resolve(Lookup<T> lookup) {
        try {
            return lookup.resolve();
        } catch (ClassNotFoundException | NoSuchMethodException absent) {
            return null;
        } catch (ReflectiveOperationException | LinkageError failure) {
            throw new IllegalStateException("Cannot access Paper prompt API", failure);
        }
    }

    private static Class<?> type(String name) throws ClassNotFoundException {
        return Class.forName(name, false, PromptSupport.class.getClassLoader());
    }

    private static MethodHandle method(Class<?> owner, String name, Class<?> result, Class<?>... args)
            throws ReflectiveOperationException {
        return MethodHandles.publicLookup().findVirtual(owner, name, MethodType.methodType(result, args));
    }

    private static Object call(MethodHandle handle, Object... args) {
        try {
            return handle.invokeWithArguments(args);
        } catch (Throwable failure) {
            throw new IllegalStateException("Paper prompt call failed: " + handle, failure);
        }
    }

    static final class Signs {
        final Class<?> event = type(PAPER + "event.packet.UncheckedSignChangeEvent");
        final MethodHandle open = method(Player.class, "openVirtualSign", void.class, Position.class, Side.class);
        final MethodHandle position = method(event, "getEditedBlockPosition", BlockPosition.class);
        final MethodHandle side = method(event, "getSide", Side.class);
        final MethodHandle lines = method(event, "lines", List.class);

        Signs() throws ReflectiveOperationException {}

        void show(Player player, BlockPosition pos) {
            call(open, player, pos, Side.FRONT);
        }

        void receive(InteractionService service, Event input) {
            Player player = ((org.bukkit.event.player.PlayerEvent) input).getPlayer();
            if (!(TextPromptSession.activeFor(service, player) instanceof SignPromptSession prompt)
                    || call(side, input) != Side.FRONT
                    || !prompt.matches((BlockPosition) call(position, input))) return;
            ((Cancellable) input).setCancelled(true);
            prompt.sign(((List<?>) call(lines, input)).stream().map(Component.class::cast).toList());
        }
    }
}
