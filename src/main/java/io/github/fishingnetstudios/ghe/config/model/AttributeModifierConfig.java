package io.github.fishingnetstudios.ghe.config.model;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Optional;
import io.github.fishingnetstudios.config.meta.Validate;
import io.github.fishingnetstudios.ghe.config.ValidationContext;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import io.github.fishingnetstudios.ghe.config.internal.ItemComponentAccess;
import io.github.fishingnetstudios.ghe.text.TextTemplate;
import io.papermc.paper.datacomponent.item.ItemAttributeModifiers;
import java.util.Map;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

/**
 * A keyed modifier. The enclosing schema chooses the attribute.
 *
 * @since 0.1.0
 */
public final class AttributeModifierConfig implements GheModel {
    @Describe({"Stable modifier key, for example warps:travel_speed.", "Requires Paper 1.21.4 or later."})
    @Validate("not-null")
    private NamespacedKey key;

    @Describe({"Finite modifier amount, for example 0.1.", "Requires Paper 1.21.4 or later."})
    private double amount;

    @Describe({"Operation, for example add_number.", "Requires Paper 1.21.4 or later."})
    @Validate("not-null")
    private AttributeModifier.Operation operation;

    @Describe({
            "Equipment slot group (default any). Also accepts hand, mainhand, offhand, armor, head, chest, legs, feet, body and newer server groups such as saddle.",
            "Requires Paper 1.21.4 or later."
    })
    @Optional
    private EquipmentSlotGroup slotGroup = EquipmentSlotGroup.ANY;

    @Describe({"Hide this modifier in the tooltip, for example true.", "Requires Paper 1.21.6 or later."})
    @Optional
    private @Nullable Boolean hidden;

    @Describe({"Custom modifier tooltip, for example <gold>Lucky</gold>.", "Requires Paper 1.21.6 or later."})
    @Optional
    private @Nullable TextTemplate display;

    private AttributeModifierConfig() {
    }

    @Override
    public void validate(ValidationContext context) {
        if (display != null && hidden != null) {
            throw context.error("display", "ghe.config.item.modifier_display", Map.of(),
                    "choose hidden or display for a modifier.");
        }
        if ((hidden != null || display != null) && !ItemComponentAccess.supportsAttributeDisplay()) {
            throw context.error(display != null ? "display" : "hidden", "ghe.config.item.modifier_support", Map.of(),
                    "this server does not support per-modifier tooltip displays.");
        }
    }

    @ApiStatus.Internal
    public boolean customDisplay() {
        return display != null || hidden != null;
    }

    @ApiStatus.Internal
    public void addTo(ItemAttributeModifiers.Builder builder, Attribute attribute, TagResolver[] placeholders) {
        if (customDisplay()) {
            ItemComponentAccess.modifier(builder, attribute, resolve(), Boolean.TRUE.equals(hidden),
                    display == null ? null : display.render(placeholders));
        } else {
            builder.addModifier(attribute, resolve());
        }
    }

    /**
     * Creates a modifier on the server owner using the configured slot group.
     *
     * @since 0.1.0
     */
    public AttributeModifier resolve() {
        return new AttributeModifier(key, amount, operation, slotGroup);
    }
}
