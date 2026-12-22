package io.github.fishingnetstudios.ghe.config.model.item;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Validate;
import io.github.fishingnetstudios.ghe.config.ValidationContext;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import java.util.List;
import java.util.Map;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.meta.KnowledgeBookMeta;

/**
 * Recipes unlocked by a knowledge book.
 *
 * @since 0.1.0
 */
public final class KnowledgeBookConfig implements GheModel {
    @Describe({"Registered recipe keys, for example [minecraft:stick].", "Requires Paper 1.21.4 or later."})
    @Validate("not-null")
    private List<NamespacedKey> recipes;

    private KnowledgeBookConfig() {
    }

    @Override
    public void validate(ValidationContext context) {
        context.checkOnOwner(() -> {
            for (NamespacedKey recipe : recipes) {
                if (Bukkit.getRecipe(recipe) == null) {
                    throw context.error("recipes", "ghe.config.item.recipe", Map.of("key", recipe.asString()),
                            "unknown recipe " + recipe + ".");
                }
            }
        });
    }

    void apply(KnowledgeBookMeta target) {
        target.setRecipes(recipes);
    }
}
