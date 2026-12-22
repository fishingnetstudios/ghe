package io.github.fishingnetstudios.ghe.config.internal;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import org.bukkit.Sound;
import org.bukkit.inventory.meta.components.EquippableComponent;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

import static com.google.common.base.Preconditions.checkState;

/** Optional item operations shared by the host's embedded copy of Ghe. */
@ApiStatus.Internal
public final class ItemCapabilities {
    private static final @Nullable MethodHandle SHEARABLE = find("setCanBeSheared", boolean.class);
    private static final @Nullable MethodHandle INTERACT = find("setEquipOnInteract", boolean.class);
    private static final @Nullable MethodHandle SOUND = find("setShearingSound", Sound.class);

    private ItemCapabilities() {
    }

    private static @Nullable MethodHandle find(String name, Class<?> parameter) {
        try {
            return MethodHandles.publicLookup().findVirtual(EquippableComponent.class,
                    name, MethodType.methodType(void.class, parameter));
        } catch (NoSuchMethodException absent) {
            return null;
        } catch (IllegalAccessException | LinkageError failure) {
            throw new IllegalStateException("Cannot access EquippableComponent." + name, failure);
        }
    }

    public static boolean supportsShearing() {
        return SHEARABLE != null;
    }

    public static void setShearable(EquippableComponent component, boolean value) {
        checkState(SHEARABLE != null, "Equipment shearing is unavailable");
        try {
            SHEARABLE.invokeExact(component, value);
        } catch (Throwable failure) {
            throw new IllegalStateException("Cannot apply EquippableComponent.setCanBeSheared", failure);
        }
    }

    public static boolean supportsInteract() {
        return INTERACT != null;
    }

    public static boolean supportsShearingSound() {
        return SOUND != null;
    }

    public static void setInteract(EquippableComponent component, boolean value) {
        checkState(INTERACT != null, "Equipment interaction is unavailable");
        try {
            INTERACT.invokeExact(component, value);
        } catch (Throwable failure) {
            throw new IllegalStateException("Cannot apply EquippableComponent.setEquipOnInteract", failure);
        }
    }

    public static void setShearingSound(EquippableComponent component, Sound value) {
        checkState(SOUND != null, "Equipment shearing sound is unavailable");
        try {
            SOUND.invokeExact(component, value);
        } catch (Throwable failure) {
            throw new IllegalStateException("Cannot apply EquippableComponent.setShearingSound", failure);
        }
    }
}
