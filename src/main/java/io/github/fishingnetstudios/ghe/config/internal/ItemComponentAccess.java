package io.github.fishingnetstudios.ghe.config.internal;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import io.papermc.paper.datacomponent.DataComponentType;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.DamageResistant;
import io.papermc.paper.datacomponent.item.ItemAttributeModifiers;
import io.papermc.paper.datacomponent.item.ResolvableProfile;
import io.papermc.paper.datacomponent.item.Tool;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.set.RegistryKeySet;
import io.papermc.paper.registry.set.RegistrySet;
import io.papermc.paper.registry.tag.TagKey;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.ComponentLike;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.damage.DamageType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.profile.PlayerTextures;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

import static com.google.common.base.Preconditions.checkState;

/** Optional component signatures resolved once for the embedding host. */
@ApiStatus.Internal
public final class ItemComponentAccess {
    private static final MethodHandles.Lookup LOOKUP = MethodHandles.publicLookup();
    private static final MethodHandle DAMAGE = damageFactory();
    private static final @Nullable MethodHandle CREATIVE = creativeSetter();
    private static final @Nullable Tooltip TOOLTIP = Tooltip.resolve();
    private static final @Nullable Display DISPLAY = Display.resolve();
    private static final @Nullable Skin SKIN = Skin.resolve();

    private ItemComponentAccess() {
    }

    public static void initialize() {
        // Calling this method at adapter registration initializes the capability table.
    }

    private static Class<?> type(String name) throws ClassNotFoundException {
        return Class.forName("io.papermc.paper.datacomponent.item." + name, false,
                ItemComponentAccess.class.getClassLoader());
    }

    private static MethodHandle setter(Class<?> builder, String name, Class<?> argument)
            throws ReflectiveOperationException {
        return LOOKUP.findVirtual(builder, name, MethodType.methodType(builder, argument));
    }

    private static MethodHandle damageFactory() {
        try {
            try {
                return LOOKUP.findStatic(DamageResistant.class, "damageResistant",
                        MethodType.methodType(DamageResistant.class, RegistryKeySet.class));
            } catch (NoSuchMethodException older) {
                return LOOKUP.findStatic(DamageResistant.class, "damageResistant",
                        MethodType.methodType(DamageResistant.class, TagKey.class));
            }
        } catch (ReflectiveOperationException | LinkageError failure) {
            throw new IllegalStateException("Cannot resolve DamageResistant.damageResistant", failure);
        }
    }

    public static boolean supportsDamageTypes() {
        return DAMAGE.type().parameterType(0) == RegistryKeySet.class;
    }

    public static void damage(ItemStack stack, @Nullable NamespacedKey tag, @Nullable List<NamespacedKey> types) {
        DamageResistant value;
        try {
            if (supportsDamageTypes()) {
                RegistryKeySet<DamageType> keys = tag == null
                        ? RegistrySet.keySetFromValues(RegistryKey.DAMAGE_TYPE,
                                types.stream().map(key -> ModelChecks.resolve(RegistryKey.DAMAGE_TYPE, key)).toList())
                        : RegistryAccess.registryAccess().getRegistry(RegistryKey.DAMAGE_TYPE)
                                .getTag(TagKey.create(RegistryKey.DAMAGE_TYPE, tag));
                value = (DamageResistant) DAMAGE.invokeExact(keys);
            } else {
                TagKey<DamageType> key = TagKey.create(RegistryKey.DAMAGE_TYPE, tag);
                value = (DamageResistant) DAMAGE.invokeExact(key);
            }
        } catch (Throwable failure) {
            throw new IllegalStateException("Cannot create damage resistance", failure);
        }
        stack.setData(DataComponentTypes.DAMAGE_RESISTANT, value);
    }

    private static @Nullable MethodHandle creativeSetter() {
        try {
            return setter(Tool.Builder.class, "canDestroyBlocksInCreative", boolean.class);
        } catch (NoSuchMethodException absent) {
            return null;
        } catch (ReflectiveOperationException | LinkageError failure) {
            throw new IllegalStateException("Cannot resolve Tool.Builder.canDestroyBlocksInCreative", failure);
        }
    }

    public static boolean supportsCreative() {
        return CREATIVE != null;
    }

    public static void creative(ItemStack stack, boolean enabled) {
        Tool current = stack.getData(DataComponentTypes.TOOL);
        checkState(current != null && CREATIVE != null, "Creative block breaking requires a supported tool");
        Tool.Builder builder = Tool.tool().defaultMiningSpeed(current.defaultMiningSpeed())
                .damagePerBlock(current.damagePerBlock()).addRules(current.rules());
        try {
            builder = (Tool.Builder) CREATIVE.invokeExact(builder, enabled);
        } catch (Throwable failure) {
            throw new IllegalStateException("Cannot set creative block breaking", failure);
        }
        stack.setData(DataComponentTypes.TOOL, builder.build());
    }

    private record Tooltip(MethodHandle create, MethodHandle hidden, MethodHandle hide,
                           MethodHandle setHidden, MethodHandle setHide) {
        static @Nullable Tooltip resolve() {
            try {
                Class<?> display = type("TooltipDisplay");
                Class<?> builder = type("TooltipDisplay$Builder");
                return new Tooltip(LOOKUP.findStatic(display, "tooltipDisplay", MethodType.methodType(builder)),
                        LOOKUP.findVirtual(display, "hiddenComponents", MethodType.methodType(Set.class)),
                        LOOKUP.findVirtual(display, "hideTooltip", MethodType.methodType(boolean.class)),
                        setter(builder, "hiddenComponents", Set.class), setter(builder, "hideTooltip", boolean.class));
            } catch (ClassNotFoundException | NoSuchMethodException absent) {
                return null;
            } catch (ReflectiveOperationException | LinkageError failure) {
                throw new IllegalStateException("Cannot access TooltipDisplay", failure);
            }
        }
    }

    public static boolean supportsTooltip() {
        return TOOLTIP != null;
    }

    @SuppressWarnings("unchecked")
    public static void tooltip(ItemStack stack, @Nullable List<NamespacedKey> hidden, @Nullable Boolean showSong) {
        checkState(TOOLTIP != null, "Tooltip display is unavailable");
        DataComponentType.Valued<Object> type = (DataComponentType.Valued<Object>) ModelChecks.resolve(
                RegistryKey.DATA_COMPONENT_TYPE, NamespacedKey.minecraft("tooltip_display"));
        Object current = stack.getData(type);
        Set<DataComponentType> keys = new HashSet<>();
        Object value;
        try {
            Object builder = TOOLTIP.create.invoke();
            if (current != null) {
                keys.addAll((Set<DataComponentType>) TOOLTIP.hidden.invoke(current));
                TOOLTIP.setHide.invoke(builder, (boolean) TOOLTIP.hide.invoke(current));
            }
            if (hidden != null) {
                hidden.forEach(key -> keys.add(ModelChecks.resolve(RegistryKey.DATA_COMPONENT_TYPE, key)));
            }
            if (showSong != null) {
                if (showSong) {
                    keys.remove(DataComponentTypes.JUKEBOX_PLAYABLE);
                } else {
                    keys.add(DataComponentTypes.JUKEBOX_PLAYABLE);
                }
            }
            TOOLTIP.setHidden.invoke(builder, keys);
            value = ((DataComponentBuilder<?>) builder).build();
        } catch (Throwable failure) {
            throw new IllegalStateException("Cannot apply tooltip display", failure);
        }
        stack.setData(type, value);
    }

    private record Display(MethodHandle hidden, MethodHandle reset, MethodHandle override, MethodHandle add) {
        static @Nullable Display resolve() {
            String name = "attribute.AttributeModifierDisplay";
            try {
                Class<?> display = type(name);
                return new Display(
                        LOOKUP.findStatic(display, "hidden", MethodType.methodType(type(name + "$Hidden"))),
                        LOOKUP.findStatic(display, "reset", MethodType.methodType(type(name + "$Default"))),
                        LOOKUP.findStatic(display, "override",
                                MethodType.methodType(type(name + "$OverrideText"), ComponentLike.class)),
                        LOOKUP.findVirtual(ItemAttributeModifiers.Builder.class, "addModifier",
                                MethodType.methodType(ItemAttributeModifiers.Builder.class,
                                        Attribute.class, AttributeModifier.class, display)));
            } catch (ClassNotFoundException | NoSuchMethodException absent) {
                return null;
            } catch (ReflectiveOperationException | LinkageError failure) {
                throw new IllegalStateException("Cannot access attribute modifier display", failure);
            }
        }
    }

    public static boolean supportsAttributeDisplay() {
        return DISPLAY != null;
    }

    public static void modifier(ItemAttributeModifiers.Builder builder, Attribute attribute,
                                AttributeModifier modifier, boolean hidden, @Nullable ComponentLike text) {
        checkState(DISPLAY != null, "Modifier display is unavailable");
        try {
            Object display = text != null ? DISPLAY.override.invoke(text)
                    : hidden ? DISPLAY.hidden.invoke() : DISPLAY.reset.invoke();
            DISPLAY.add.invoke(builder, attribute, modifier, display);
        } catch (Throwable failure) {
            throw new IllegalStateException("Cannot apply attribute modifier display", failure);
        }
    }

    private record Skin(MethodHandle create, MethodHandle body, MethodHandle cape, MethodHandle elytra,
                        MethodHandle model, MethodHandle attach) {
        static @Nullable Skin resolve() {
            try {
                Class<?> patch = type("ResolvableProfile$SkinPatch");
                Class<?> builder = type("ResolvableProfile$SkinPatchBuilder");
                return new Skin(LOOKUP.findStatic(patch, "skinPatch", MethodType.methodType(builder)),
                        setter(builder, "body", Key.class), setter(builder, "cape", Key.class),
                        setter(builder, "elytra", Key.class), setter(builder, "model", PlayerTextures.SkinModel.class),
                        setter(ResolvableProfile.Builder.class, "skinPatch", patch));
            } catch (ClassNotFoundException | NoSuchMethodException absent) {
                return null;
            } catch (ReflectiveOperationException | LinkageError failure) {
                throw new IllegalStateException("Cannot access profile skin patch", failure);
            }
        }
    }

    public static boolean supportsSkin() {
        return SKIN != null;
    }

    public static void skin(ResolvableProfile.Builder profile, @Nullable Key body, @Nullable Key cape,
                            @Nullable Key elytra, @Nullable PlayerTextures.SkinModel model) {
        checkState(SKIN != null, "Skin patches are unavailable");
        try {
            Object builder = SKIN.create.invoke();
            if (body != null) {
                SKIN.body.invoke(builder, body);
            }
            if (cape != null) {
                SKIN.cape.invoke(builder, cape);
            }
            if (elytra != null) {
                SKIN.elytra.invoke(builder, elytra);
            }
            if (model != null) {
                SKIN.model.invoke(builder, model);
            }
            SKIN.attach.invoke(profile, ((DataComponentBuilder<?>) builder).build());
        } catch (Throwable failure) {
            throw new IllegalStateException("Cannot apply profile skin patch", failure);
        }
    }
}
