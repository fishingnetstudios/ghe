package io.github.fishingnetstudios.ghe.config.model;

import io.github.fishingnetstudios.ghe.config.ValidationContext;
import io.github.fishingnetstudios.ghe.config.internal.ModelChecks;
import io.papermc.paper.datacomponent.DataComponentType;
import io.papermc.paper.registry.RegistryKey;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.StringJoiner;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

/** Uses the running server's component codecs without linking version-specific value classes. */
final class ItemComponents {
    private ItemComponents() {
    }

    // Keep each YAML entry confined to one assignment. The server parses the actual value.
    static boolean singleValue(String input) {
        if (input.isBlank()) {
            return false;
        }
        ArrayDeque<Character> closing = new ArrayDeque<>();
        char quote = 0;
        for (int index = 0; index < input.length(); index++) {
            char token = input.charAt(index);
            if (quote != 0) {
                if (token == '\\') {
                    index++;
                } else if (token == quote) {
                    quote = 0;
                }
            } else if (token == '"' || token == '\'') {
                quote = token;
            } else if (token == '{' || token == '[' || token == '(') {
                closing.push(switch (token) {
                    case '{' -> '}';
                    case '[' -> ']';
                    default -> ')';
                });
            } else if (token == '}' || token == ']' || token == ')') {
                if (closing.isEmpty() || closing.pop() != token) {
                    return false;
                }
            } else if (token == ',' && closing.isEmpty()) {
                return false;
            }
        }
        return quote == 0 && closing.isEmpty();
    }

    static void apply(ItemStack target, NamespacedKey material, Map<NamespacedKey, String> components,
                      @Nullable ValidationContext context) {
        if (components.isEmpty()) {
            return;
        }
        Set<DataComponentType> assigned = new HashSet<>();
        StringJoiner patch = new StringJoiner(",", material.asString() + "[", "]");
        boolean hasPatch = false;
        for (Map.Entry<NamespacedKey, String> entry : components.entrySet()) {
            NamespacedKey key = entry.getKey();
            DataComponentType type = ModelChecks.lookup(RegistryKey.DATA_COMPONENT_TYPE, key);
            if (type == null) {
                throw failure(context, key, "unknown component on this server", null);
            }
            switch (entry.getValue()) {
                case "@reset" -> {
                    target.resetData(type);
                    continue;
                }
                case "@remove" -> {
                    target.unsetData(type);
                    patch.add("!" + key);
                }
                default -> {
                    // The value is already SNBT. Quoting it again would turn numbers and compounds into strings.
                    patch.add(key + "=" + entry.getValue());
                    assigned.add(type);
                }
            }
            hasPatch = true;
        }
        if (!hasPatch) {
            return;
        }
        // Parse together so dependent values (e.g. max_stack_size and max_damage) validate together.
        ItemStack parsed;
        try {
            parsed = Bukkit.getItemFactory().createItemStack(patch.toString());
        } catch (RuntimeException invalid) {
            if (components.size() == 1) {
                throw failure(context, components.keySet().iterator().next(), "invalid component value", invalid);
            }
            // Paper can report the entire command on failure, including every valid key.
            // Probe individual values only for diagnostics, never retry a mutation.
            for (Map.Entry<NamespacedKey, String> entry : components.entrySet()) {
                String value = entry.getValue();
                if (!value.equals("@reset") && !value.equals("@remove")) {
                    try {
                        Bukkit.getItemFactory().createItemStack(material + "[" + entry.getKey() + "=" + value + "]");
                    } catch (IllegalArgumentException badValue) {
                        throw failure(context, entry.getKey(), "invalid component value for " + material, badValue);
                    }
                }
            }
            if (context == null) {
                throw invalid;
            }
            throw context.error("components", "ghe.config.item.patch", Map.of("material", material.asString()),
                    "incompatible component combination for " + material, invalid);
        }
        target.copyDataFrom(parsed, assigned::contains);
    }

    private static RuntimeException failure(@Nullable ValidationContext context, NamespacedKey key,
                                            String reason, @Nullable Throwable cause) {
        if (context == null) {
            return new IllegalStateException(key + ": " + reason, cause);
        }
        return context.entryError("components", key.asString(), "ghe.config.item.component",
                Map.of("component", key.asString(), "reason", reason), reason, cause);
    }
}
