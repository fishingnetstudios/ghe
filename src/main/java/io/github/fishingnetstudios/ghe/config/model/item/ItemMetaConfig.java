package io.github.fishingnetstudios.ghe.config.model.item;

import com.destroystokyo.paper.inventory.meta.ArmorStandMeta;
import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Optional;
import io.github.fishingnetstudios.ghe.config.ConfigException;
import io.github.fishingnetstudios.ghe.config.ValidationContext;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import io.github.fishingnetstudios.ghe.config.internal.ItemComponentAccess;
import io.github.fishingnetstudios.ghe.config.internal.ModelChecks;
import io.github.fishingnetstudios.ghe.config.model.AttributeModifierConfig;
import io.github.fishingnetstudios.ghe.config.model.ItemStackConfig;
import io.github.fishingnetstudios.ghe.text.TextTemplate;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ItemAdventurePredicate;
import io.papermc.paper.datacomponent.item.ItemAttributeModifiers;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.tag.TagKey;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemRarity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ArmorMeta;
import org.bukkit.inventory.meta.AxolotlBucketMeta;
import org.bukkit.inventory.meta.BannerMeta;
import org.bukkit.inventory.meta.BlockDataMeta;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.bukkit.inventory.meta.BundleMeta;
import org.bukkit.inventory.meta.CompassMeta;
import org.bukkit.inventory.meta.CrossbowMeta;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.FireworkEffectMeta;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.KnowledgeBookMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.inventory.meta.MapMeta;
import org.bukkit.inventory.meta.MusicInstrumentMeta;
import org.bukkit.inventory.meta.OminousBottleMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.inventory.meta.Repairable;
import org.bukkit.inventory.meta.ShieldMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.inventory.meta.SpawnEggMeta;
import org.bukkit.inventory.meta.SuspiciousStewMeta;
import org.bukkit.inventory.meta.TropicalFishBucketMeta;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

import static com.google.common.base.Preconditions.checkState;

/**
 * Typed edits to the material's metadata. Omitted settings preserve the original values.
 *
 * @since 0.1.0
 */
public final class ItemMetaConfig implements GheModel {
    @Describe({
            "MiniMessage base name, for example <gold>Compass</gold>. An anvil can override this with a custom name.",
            "Requires Paper 1.21.4 or later."
    })
    @Optional
    private @Nullable TextTemplate itemName;

    @Describe({"Resource pack model, for example warps:compass.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable NamespacedKey itemModel;

    @Describe({"Tooltip sprite style, for example warps:gold.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable NamespacedKey tooltipStyle;

    @Describe({"Name color tier, for example rare.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable ItemRarity rarity;

    @Describe({
            "Force the enchantment shimmer on or off. Omit for automatic glint.",
            "Requires Paper 1.21.4 or later."
    })
    @Optional
    private @Nullable Boolean glint;

    @Describe({"Enable gliding while equipped.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable Boolean glider;

    @Describe({"Prevent durability loss.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable Boolean unbreakable;

    @Describe({"Stack limit from 1 to 99. Damageable items require 1.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable Integer maxStackSize;

    @Describe({"Durability points used, starting at 0.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable Integer damage;

    @Describe({"Positive durability limit, for example 250.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable Integer maxDamage;

    @Describe({"Nonnegative prior work penalty for anvil repairs.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable Integer repairCost;

    @Describe({
            "Resource pack model selectors. Omitted lists retain their values.",
            "Requires Paper 1.21.4 or later."
    })
    @Optional
    private @Nullable CustomModelDataConfig customModelData;

    @Describe({
            "Hunger and saturation values. To eat a non-food item, also supply minecraft:consumable.",
            "Requires Paper 1.21.4 or later."
    })
    @Optional
    private @Nullable FoodConfig food;

    @Describe({"Equipment behavior, for example {slot: head, swappable: false}.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable EquipmentConfig equippable;

    @Describe({"Enchantments stored in an enchanted book.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable StoredEnchantmentsConfig storedEnchantments;

    @Describe({"Smithing trim on a trimmable piece of armor.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable ArmorTrimConfig armorTrim;

    @Describe({"Dye for leather and colorable armor, including horse armor.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable LeatherArmorConfig leatherArmor;

    @Describe({
            "Armor stand display options. Omitted flags preserve the defaults.",
            "Requires Paper 1.21.4 or later."
    })
    @Optional
    private @Nullable ArmorStandConfig armorStand;

    @Describe({"Banner layers, in drawing order. Also applies to shields.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable BannerConfig banner;

    @Describe({"Shield base dye. Use the banner section for pattern layers.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable ShieldConfig shield;

    @Describe({"Block properties checked against the item material.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable BlockDataConfig blockData;

    @Describe({"Edit the detached block state of a container, sign or spawner.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable BlockStateConfig blockState;

    @Describe({"Unsigned book and quill with plain text pages.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable WritableBookConfig writableBook;

    @Describe({"Signed book with viewer-specific MiniMessage pages.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable WrittenBookConfig writtenBook;

    @Describe({"Recipes unlocked by a knowledge book.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable KnowledgeBookConfig knowledgeBook;

    @Describe({"Items stored inside a bundle, in display order.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable BundleConfig bundle;

    @Describe({"A loaded crossbow with arrows or rockets.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable CrossbowConfig crossbow;

    @Describe({"Lodestone compass target and tracking behavior.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable CompassConfig compass;

    @Describe({
            "Filled map settings. References an existing map without allocating one.",
            "Requires Paper 1.21.4 or later."
    })
    @Optional
    private @Nullable MapConfig map;

    @Describe({"Explosion pattern on a firework star.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable FireworkStarConfig fireworkStar;

    @Describe({"Rocket flight and explosions.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable FireworkConfig firework;

    @Describe({"Potion, tipped arrow or splash potion contents.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable PotionConfig potion;

    @Describe({"Effects applied when the stew is eaten.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable SuspiciousStewConfig suspiciousStew;

    @Describe({"Bad Omen strength on an ominous bottle.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable OminousBottleConfig ominousBottle;

    @Describe({"Axolotl variant stored in a bucket.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable AxolotlBucketConfig axolotlBucket;

    @Describe({"Tropical fish species and dyes.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable TropicalFishBucketConfig tropicalFishBucket;

    @Describe({"Override the entity produced by a spawn egg.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable SpawnEggConfig spawnEgg;

    @Describe({"Player head appearance and sound.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable SkullConfig skull;

    @Describe({"Instrument played by a goat horn.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable InstrumentConfig instrument;

    @Describe({"Play a registered song when inserted into a jukebox.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable JukeboxPlayableConfig jukeboxPlayable;

    @Describe({"Delay reuse of an item or a group of items.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable UseCooldownConfig useCooldown;

    @Describe({"Mining speed, wear and ordered tool rules.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable ToolConfig tool;

    @Describe({
            "Damage already taken and the maximum durability of a single item.",
            "Requires Paper 1.21.4 or later."
    })
    @Optional
    private @Nullable DurabilityConfig durability;

    @Describe({"Anvil prior work penalty.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable RepairConfig repair;

    @Describe({
            "Positive enchanting value, for example 15 for an enchantable item.",
            "Requires Paper 1.21.4 or later."
    })
    @Optional
    private @Nullable Integer enchantable;

    @Describe({"Hide the whole item tooltip, for example true.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable Boolean hideTooltip;

    @Describe({
            "Bukkit tooltip flags, for example [hide_enchants, hide_attributes].",
            "Requires Paper 1.21.4 or later."
    })
    @Optional
    private @Nullable List<ItemFlag> itemFlags;

    @Describe({"Extra tooltip components to hide, for example [minecraft:food].", "Requires Paper 1.21.5 or later."})
    @Optional
    private @Nullable List<NamespacedKey> hiddenComponents;

    @Describe({
            "Item left after use, for example {material: minecraft:glass_bottle}.",
            "Requires Paper 1.21.4 or later."
    })
    @Optional
    private @Nullable ItemStackConfig useRemainder;

    @Describe({
            "Adventure mode mining predicates, for example [{tag: minecraft:logs}].",
            "Requires Paper 1.21.4 or later."
    })
    @Optional
    private @Nullable List<BlockPredicateConfig> canBreak;

    @Describe({
            "Adventure mode placement predicates, for example [{blocks: [minecraft:stone]}].",
            "Requires Paper 1.21.4 or later."
    })
    @Optional
    private @Nullable List<BlockPredicateConfig> canPlaceOn;

    @Describe({"Damage type tag without #, for example minecraft:is_fire.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable NamespacedKey damageResistant;

    @Describe({"Individual damage types, for example [minecraft:lava].", "Requires Paper 26.1.1 or later."})
    @Optional
    private @Nullable List<NamespacedKey> damageResistantTypes;

    @Describe({
            "Attribute keys and modifiers, for example {minecraft:luck: [{key: warps:bonus, amount: 2, operation: add_number}]}.",
            "Requires Paper 1.21.4 or later."
    })
    @Optional
    private @Nullable Map<NamespacedKey, List<AttributeModifierConfig>> attributeModifiers;

    @Describe({
            "Plugin data keyed by ID, for example {warps:destination: {string: spawn}}.",
            "Requires Paper 1.21.4 or later."
    })
    @Optional
    private @Nullable Map<NamespacedKey, PersistentValueConfig> persistentData;

    private ItemMetaConfig() {
    }

    /** Checks for conflicting native component assignments. */
    @ApiStatus.Internal
    public boolean writes(String component) {
        return switch (component) {
            case "minecraft:item_name" -> itemName != null;
            case "minecraft:item_model" -> itemModel != null;
            case "minecraft:tooltip_style" -> tooltipStyle != null;
            case "minecraft:rarity" -> rarity != null;
            case "minecraft:enchantment_glint_override" -> glint != null;
            case "minecraft:glider" -> glider != null;
            case "minecraft:unbreakable" -> unbreakable != null;
            case "minecraft:max_stack_size" -> maxStackSize != null;
            case "minecraft:damage" -> damage != null || durability != null;
            case "minecraft:max_damage" -> maxDamage != null || durability != null;
            case "minecraft:repair_cost" -> repairCost != null || repair != null;
            case "minecraft:custom_model_data" -> customModelData != null;
            case "minecraft:food" -> food != null;
            case "minecraft:equippable" -> equippable != null;
            case "minecraft:stored_enchantments" -> storedEnchantments != null;
            case "minecraft:trim" -> armorTrim != null;
            case "minecraft:dyed_color" -> leatherArmor != null;
            case "minecraft:entity_data" -> armorStand != null || spawnEgg != null;
            case "minecraft:banner_patterns" -> banner != null;
            case "minecraft:base_color" -> shield != null;
            case "minecraft:block_state" -> blockData != null;
            case "minecraft:block_entity_data" -> blockState != null;
            case "minecraft:container" -> blockState != null;
            case "minecraft:waxed", "minecraft:sign_text_front" -> blockState != null;
            case "minecraft:sign_text_back" -> blockState != null;
            case "minecraft:writable_book_content" -> writableBook != null;
            case "minecraft:written_book_content" -> writtenBook != null;
            case "minecraft:recipes" -> knowledgeBook != null;
            case "minecraft:bundle_contents" -> bundle != null;
            case "minecraft:charged_projectiles" -> crossbow != null;
            case "minecraft:lodestone_tracker" -> compass != null;
            case "minecraft:map_id" -> map != null;
            case "minecraft:map_color" -> map != null;
            case "minecraft:map_post_processing" -> map != null;
            case "minecraft:firework_explosion" -> fireworkStar != null;
            case "minecraft:fireworks" -> firework != null;
            case "minecraft:potion_contents" -> potion != null;
            case "minecraft:suspicious_stew_effects" -> suspiciousStew != null;
            case "minecraft:ominous_bottle_amplifier" -> ominousBottle != null;
            case "minecraft:bucket_entity_data" -> axolotlBucket != null || tropicalFishBucket != null;
            case "minecraft:axolotl/variant" -> axolotlBucket != null;
            case "minecraft:tropical_fish/pattern" -> tropicalFishBucket != null;
            case "minecraft:tropical_fish/base_color" -> tropicalFishBucket != null;
            case "minecraft:tropical_fish/pattern_color" -> tropicalFishBucket != null;
            case "minecraft:profile" -> skull != null;
            case "minecraft:note_block_sound" -> skull != null;
            case "minecraft:instrument" -> instrument != null;
            case "minecraft:jukebox_playable" -> jukeboxPlayable != null;
            case "minecraft:use_cooldown" -> useCooldown != null;
            case "minecraft:tool" -> tool != null;
            case "minecraft:custom_data" -> persistentData != null;
            case "minecraft:enchantable" -> enchantable != null;
            case "minecraft:hide_tooltip", "minecraft:tooltip_display" -> hideTooltip != null
                    || itemFlags != null || hiddenComponents != null || jukeboxPlayable != null && jukeboxPlayable.show() != null;
            case "minecraft:use_remainder" -> useRemainder != null;
            case "minecraft:can_break" -> canBreak != null;
            case "minecraft:can_place_on" -> canPlaceOn != null;
            case "minecraft:damage_resistant" -> damageResistant != null || damageResistantTypes != null;
            case "minecraft:attribute_modifiers" -> attributeModifiers != null;
            case "minecraft:map_decorations" -> map != null;
            default -> false;
        };
    }

    @Override
    public void validate(ValidationContext context) {
        if (enchantable != null && enchantable <= 0) {
            throw context.error("enchantable", "ghe.config.item.enchantable", Map.of(), "expected a positive value.");
        }
        if (damageResistant != null && damageResistantTypes != null) {
            throw context.error("damageResistantTypes", "ghe.config.item.damage_sources", Map.of(),
                    "choose one damage tag or a list of damage types.");
        }
        if (damageResistantTypes != null && !ItemComponentAccess.supportsDamageTypes()) {
            throw context.error("damageResistantTypes", "ghe.config.item.damage_types", Map.of(),
                    "this server supports only a damage resistance tag.");
        }
        if (hiddenComponents != null && !ItemComponentAccess.supportsTooltip()) {
            throw context.error("hiddenComponents", "ghe.config.item.hidden_components", Map.of(),
                    "this server does not support per-component tooltip settings.");
        }
        if (damageResistant != null || damageResistantTypes != null || hiddenComponents != null || attributeModifiers != null) {
            context.checkOnOwner(() -> validateKeys(context));
        }
        if (durability != null && (damage != null || maxDamage != null)) {
            throw context.error("durability", "ghe.config.item.durability_duplicate", Map.of(),
                    "configure durability in one section only.");
        }
        if (repair != null && repairCost != null) {
            throw context.error("repair", "ghe.config.item.repair_duplicate", Map.of(),
                    "configure the repair penalty once.");
        }
        if (maxStackSize != null && (maxStackSize < 1 || maxStackSize > 99)) {
            throw context.error("maxStackSize", "ghe.config.item.stack_limit", Map.of(), "expected 1–99 items.");
        }
        if (damage != null && damage < 0) {
            throw context.error("damage", "ghe.config.item.damage", Map.of(), "expected nonnegative damage.");
        }
        if (maxDamage != null && maxDamage <= 0) {
            throw context.error("maxDamage", "ghe.config.item.max_damage", Map.of(), "expected positive durability.");
        }
        if (maxDamage != null && maxStackSize != null && maxStackSize > 1) {
            throw context.error("maxStackSize", "ghe.config.item.stack_damage", Map.of(),
                    "damageable items cannot stack.");
        }
        if (repairCost != null && repairCost < 0) {
            throw context.error("repairCost", "ghe.config.item.repair_cost", Map.of(), "expected a nonnegative cost.");
        }
    }

    /** Edits the stack's uncommitted metadata snapshot on the server owner. */
    @ApiStatus.Internal
    public void apply(ItemStack stack, ItemMeta target, TagResolver[] placeholders,
                      @Nullable ValidationContext context) {
        if (persistentData != null) {
            persistentData.forEach((key, value) -> value.write(target.getPersistentDataContainer(), key));
        }
        if (enchantable != null) {
            target.setEnchantable(enchantable);
        }
        if (hideTooltip != null) {
            target.setHideTooltip(hideTooltip);
        }
        if (useRemainder != null) {
            applySection(context, "useRemainder", () -> target.setUseRemainder(useRemainder.render(placeholders)));
        }
        if (itemName != null) {
            target.itemName(itemName.render(placeholders));
        }
        if (itemModel != null) {
            target.setItemModel(itemModel);
        }
        if (tooltipStyle != null) {
            target.setTooltipStyle(tooltipStyle);
        }
        if (rarity != null) {
            target.setRarity(rarity);
        }
        if (glint != null) {
            target.setEnchantmentGlintOverride(glint);
        }
        if (glider != null) {
            target.setGlider(glider);
        }
        if (unbreakable != null) {
            target.setUnbreakable(unbreakable);
        }
        if (maxStackSize != null) {
            target.setMaxStackSize(maxStackSize);
        }
        if (maxDamage != null || damage != null) {
            checkState(target instanceof Damageable, "This item does not support damage");
            Damageable durability = (Damageable) target;
            if (maxDamage != null) {
                durability.setMaxDamage(maxDamage);
            }
            if (damage != null) {
                durability.setDamage(damage);
            }
        }
        if (repairCost != null) {
            checkState(target instanceof Repairable, "This item does not support repairs");
            ((Repairable) target).setRepairCost(repairCost);
        }
        if (customModelData != null) {
            customModelData.apply(target);
        }
        if (food != null) {
            food.apply(target);
        }
        if (equippable != null) {
            equippable.apply(target);
        }
        if (storedEnchantments != null) {
            applySection(context, "storedEnchantments", () ->
                    storedEnchantments.apply(EnchantmentStorageMeta.class.cast(target)));
        }
        if (armorTrim != null) {
            applySection(context, "armorTrim", () ->
                    armorTrim.apply(ArmorMeta.class.cast(target)));
        }
        if (leatherArmor != null) {
            applySection(context, "leatherArmor", () ->
                    leatherArmor.apply(LeatherArmorMeta.class.cast(target)));
        }
        if (armorStand != null) {
            applySection(context, "armorStand", () ->
                    armorStand.apply(ArmorStandMeta.class.cast(target)));
        }
        if (banner != null) {
            applySection(context, "banner", () ->
                    banner.apply(BannerMeta.class.cast(target)));
        }
        if (shield != null) {
            applySection(context, "shield", () ->
                    shield.apply(ShieldMeta.class.cast(target)));
        }
        if (blockData != null) {
            applySection(context, "blockData", () ->
                    blockData.apply(BlockDataMeta.class.cast(target), stack));
        }
        if (blockState != null) {
            applySection(context, "blockState", () ->
                    blockState.apply(BlockStateMeta.class.cast(target), placeholders));
        }


        if (knowledgeBook != null) {
            applySection(context, "knowledgeBook", () ->
                    knowledgeBook.apply(KnowledgeBookMeta.class.cast(target)));
        }
        if (bundle != null) {
            applySection(context, "bundle", () ->
                    bundle.apply(BundleMeta.class.cast(target), placeholders));
        }
        if (crossbow != null) {
            applySection(context, "crossbow", () ->
                    crossbow.apply(CrossbowMeta.class.cast(target), placeholders));
        }
        if (compass != null) {
            applySection(context, "compass", () ->
                    compass.apply(CompassMeta.class.cast(target)));
        }
        if (map != null) {
            applySection(context, "map", () ->
                    map.apply(MapMeta.class.cast(target)));
        }
        if (fireworkStar != null) {
            applySection(context, "fireworkStar", () ->
                    fireworkStar.apply(FireworkEffectMeta.class.cast(target)));
        }
        if (firework != null) {
            applySection(context, "firework", () ->
                    firework.apply(FireworkMeta.class.cast(target)));
        }
        if (potion != null) {
            applySection(context, "potion", () ->
                    potion.apply(PotionMeta.class.cast(target)));
        }
        if (suspiciousStew != null) {
            applySection(context, "suspiciousStew", () ->
                    suspiciousStew.apply(SuspiciousStewMeta.class.cast(target)));
        }
        if (ominousBottle != null) {
            applySection(context, "ominousBottle", () ->
                    ominousBottle.apply(OminousBottleMeta.class.cast(target)));
        }
        if (axolotlBucket != null) {
            applySection(context, "axolotlBucket", () ->
                    axolotlBucket.apply(AxolotlBucketMeta.class.cast(target)));
        }
        if (tropicalFishBucket != null) {
            applySection(context, "tropicalFishBucket", () ->
                    tropicalFishBucket.apply(TropicalFishBucketMeta.class.cast(target)));
        }
        if (spawnEgg != null) {
            applySection(context, "spawnEgg", () ->
                    spawnEgg.apply(SpawnEggMeta.class.cast(target)));
        }
        if (skull != null) {
            applySection(context, "skull", () ->
                    skull.apply(SkullMeta.class.cast(target)));
        }
        if (instrument != null) {
            applySection(context, "instrument", () ->
                    instrument.apply(MusicInstrumentMeta.class.cast(target)));
        }
        if (jukeboxPlayable != null) {
            applySection(context, "jukeboxPlayable", () ->
                    jukeboxPlayable.apply(target));
        }
        if (useCooldown != null) {
            applySection(context, "useCooldown", () ->
                    useCooldown.apply(target));
        }
        if (tool != null) {
            applySection(context, "tool", () ->
                    tool.apply(target));
        }
        if (durability != null) {
            applySection(context, "durability", () ->
                    durability.apply(Damageable.class.cast(target)));
        }
        if (attributeModifiers != null && !customModifierDisplay()) {
            applySection(context, "attributeModifiers", () -> {
                target.setAttributeModifiers(null);
                attributeModifiers.forEach((key, modifiers) -> {
                    Attribute attribute = ModelChecks.resolve(RegistryKey.ATTRIBUTE, key);
                    for (AttributeModifierConfig modifier : modifiers) {
                        target.addAttributeModifier(attribute, modifier.resolve());
                    }
                });
            });
        }
        if (itemFlags != null) {
            target.addItemFlags(itemFlags.toArray(ItemFlag[]::new));
        }
        if (repair != null) {
            applySection(context, "repair", () ->
                    repair.apply(Repairable.class.cast(target)));
        }
    }

    private boolean customModifierDisplay() {
        return attributeModifiers != null && attributeModifiers.values().stream()
                .flatMap(List::stream).anyMatch(AttributeModifierConfig::customDisplay);
    }

    private void validateKeys(ValidationContext context) {
        if (damageResistant != null && !RegistryAccess.registryAccess().getRegistry(RegistryKey.DAMAGE_TYPE)
                .hasTag(TagKey.create(RegistryKey.DAMAGE_TYPE, damageResistant))) {
            throw context.error("damageResistant", "ghe.config.item.damage_tag", Map.of("key", damageResistant.asString()),
                    "unknown damage type tag " + damageResistant + ".");
        }
        if (damageResistantTypes != null) {
            damageResistantTypes.forEach(key -> ModelChecks.registered(context, "damageResistantTypes",
                    RegistryKey.DAMAGE_TYPE, key));
        }
        if (hiddenComponents != null) {
            hiddenComponents.forEach(key -> ModelChecks.registered(context, "hiddenComponents",
                    RegistryKey.DATA_COMPONENT_TYPE, key));
        }
        if (attributeModifiers != null) {
            attributeModifiers.forEach((key, modifiers) -> {
                Set<NamespacedKey> ids = new HashSet<>();
                if (ModelChecks.lookup(RegistryKey.ATTRIBUTE, key) == null
                        || modifiers.stream().anyMatch(modifier -> !ids.add(modifier.resolve().getKey()))) {
                    throw context.entryError("attributeModifiers", key.asString(), "ghe.config.item.attribute",
                            Map.of("key", key.asString()), "expected a registered attribute and unique modifier keys.");
                }
            });
        }
    }

    /** Applies typed stack edits after committing the metadata snapshot. */
    @ApiStatus.Internal
    public void applyComponents(ItemStack stack, TagResolver[] placeholders, @Nullable ValidationContext context) {
        if (customModifierDisplay()) {
            applySection(context, "attributeModifiers", () -> {
                ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.itemAttributes();
                attributeModifiers.forEach((key, modifiers) -> {
                    Attribute attribute = ModelChecks.resolve(RegistryKey.ATTRIBUTE, key);
                    modifiers.forEach(modifier -> modifier.addTo(builder, attribute, placeholders));
                });
                stack.setData(DataComponentTypes.ATTRIBUTE_MODIFIERS, builder.build());
            });
        }
        if (canBreak != null) {
            stack.setData(DataComponentTypes.CAN_BREAK, ItemAdventurePredicate.itemAdventurePredicate(
                    canBreak.stream().map(BlockPredicateConfig::create).toList()));
        }
        if (canPlaceOn != null) {
            stack.setData(DataComponentTypes.CAN_PLACE_ON, ItemAdventurePredicate.itemAdventurePredicate(
                    canPlaceOn.stream().map(BlockPredicateConfig::create).toList()));
        }
        if (damageResistant != null || damageResistantTypes != null) {
            applySection(context, damageResistant == null ? "damageResistantTypes" : "damageResistant",
                    () -> ItemComponentAccess.damage(stack, damageResistant, damageResistantTypes));
        }
        if (tool != null) {
            applySection(context, "tool", () -> tool.applyCreative(stack));
        }
        if (map != null) {
            applySection(context, "map", () -> map.applyDecorations(stack));
        }
        if (writtenBook != null) {
            applySection(context, "writtenBook", () -> writtenBook.write(stack, placeholders));
        }
        if (writableBook != null) {
            applySection(context, "writableBook", () -> writableBook.write(stack));
        }
        if (skull != null) {
            applySection(context, "skull", () -> skull.applySkin(stack));
        }
        Boolean showSong = jukeboxPlayable == null ? null : jukeboxPlayable.show();
        if (hiddenComponents != null || showSong != null && ItemComponentAccess.supportsTooltip()) {
            ItemComponentAccess.tooltip(stack, hiddenComponents, showSong);
        }
    }

    private static void applySection(@Nullable ValidationContext context, String field, Runnable edit) {
        try {
            edit.run();
        } catch (ConfigException invalid) {
            throw invalid;
        } catch (RuntimeException invalid) {
            if (context == null) {
                throw new IllegalStateException("Cannot render item section " + field, invalid);
            }
            String reason = invalid instanceof ClassCastException
                    ? "this material does not support the requested metadata."
                    : "cannot apply this item section: " + invalid.getMessage();
            throw context.error(field, "ghe.config.item.section", Map.of("reason", reason), reason, invalid);
        }
    }
}
