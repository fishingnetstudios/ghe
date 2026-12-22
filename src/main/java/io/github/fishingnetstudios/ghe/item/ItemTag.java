package io.github.fishingnetstudios.ghe.item;

import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.Nullable;

import static com.google.common.base.Preconditions.checkNotNull;

/**
 * A host-owned persistent key paired with its item data type.
 * {@snippet :
 * ItemTag<String, String> action = new ItemTag<>(
 *     new NamespacedKey(plugin, "action"), PersistentDataType.STRING);
 * action.set(stack, "spawn");
 * }
 * Use the item owner's thread. Custom data types control the ownership of their
 * complex values. Primitive byte, int and long arrays are copied at the boundary.
 *
 * @since 0.1.0
 */
public record ItemTag<P, C>(NamespacedKey key, PersistentDataType<P, C> type) {
    public ItemTag {
        checkNotNull(key, "key");
        checkNotNull(type, "type");
    }

    /**
     * Reads a tag, returning null for a missing or differently typed entry.
     *
     * @since 0.1.0
     */
    public @Nullable C get(ItemStack item) {
        checkNotNull(item, "item");
        return item.getPersistentDataContainer().has(key, type)
                ? copy(item.getPersistentDataContainer().get(key, type)) : null;
    }

    /**
     * Writes the tag through the item's editing callback and returns whether the edit ran.
     *
     * @since 0.1.0
     */
    public boolean set(ItemStack item, C value) {
        checkNotNull(item, "item");
        C data = copy(checkNotNull(value, "value"));
        return item.editPersistentDataContainer(container -> container.set(key, type, data));
    }

    /**
     * Removes the tag and returns whether the edit ran.
     *
     * @since 0.1.0
     */
    public boolean remove(ItemStack item) {
        checkNotNull(item, "item");
        return item.editPersistentDataContainer(container -> container.remove(key));
    }

    private C copy(C value) {
        Object copied = switch (value) {
            case byte[] bytes -> bytes.clone();
            case int[] integers -> integers.clone();
            case long[] longs -> longs.clone();
            case null, default -> value;
        };
        return type.getComplexType().cast(copied);
    }
}
