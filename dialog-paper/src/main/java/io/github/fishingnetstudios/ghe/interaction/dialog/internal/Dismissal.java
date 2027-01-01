package io.github.fishingnetstudios.ghe.interaction.dialog.internal;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import net.kyori.adventure.audience.Audience;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

/** Only explicit dismissal may use this fallback. No implicit clear on session cleanup. */
interface Dismissal {
  MethodHandles.Lookup LOOKUP = MethodHandles.publicLookup();

  boolean clear(Player player);

  private static Class<?> type(String name) throws ClassNotFoundException {
    return Class.forName(name, false, Dismissal.class.getClassLoader());
  }

  private static MethodHandle method(Class<?> owner, String name, Class<?> result, Class<?>... args)
      throws ReflectiveOperationException {
    return LOOKUP.findVirtual(owner, name, MethodType.methodType(result, args));
  }

  private static Object call(MethodHandle handle, Object... args) {
    try {
      return handle.invokeWithArguments(args);
    } catch (RuntimeException | Error failure) {
      throw failure;
    } catch (Throwable failure) {
      throw new IllegalStateException("Dialog dismissal failed: " + handle, failure);
    }
  }

  interface Resolver {
    Dismissal resolve() throws ReflectiveOperationException;
  }

  private static @Nullable Dismissal optional(String operation, Resolver resolver) {
    try {
      return resolver.resolve();
    } catch (ClassNotFoundException | NoSuchMethodException | NoSuchFieldException absent) {
      return null;
    } catch (ReflectiveOperationException failure) {
      throw new IllegalStateException("Cannot access " + operation, failure);
    }
  }

  static @Nullable Dismissal resolve() {
    Dismissal direct =
        optional(
            "Adventure dialog dismissal",
            () -> {
              MethodHandle close = method(Audience.class, "closeDialog", void.class);
              return player -> {
                call(close, player);
                return true;
              };
            });
    if (direct != null) return direct;
    return optional(
        "Paper 1.21.7 clear packet",
        () -> {
          Class<?> craft = type("org.bukkit.craftbukkit.entity.CraftPlayer");
          Class<?> serverPlayer = type("net.minecraft.server.level.ServerPlayer");
          Class<?> game = type("net.minecraft.server.network.ServerGamePacketListenerImpl");
          Class<?> common = type("net.minecraft.server.network.ServerCommonPacketListenerImpl");
          Class<?> packet = type("net.minecraft.network.protocol.Packet");
          Class<?> clear =
              type("net.minecraft.network.protocol.common.ClientboundClearDialogPacket");
          MethodHandle handle = method(craft, "getHandle", serverPlayer);
          MethodHandle connection = LOOKUP.findGetter(serverPlayer, "connection", game);
          MethodHandle instance = LOOKUP.findStaticGetter(clear, "INSTANCE", clear);
          MethodHandle send = method(common, "send", void.class, packet);
          return player -> {
            Object target = call(connection, call(handle, player));
            if (target == null) return false;
            call(send, target, call(instance));
            return true;
          };
        });
  }
}
