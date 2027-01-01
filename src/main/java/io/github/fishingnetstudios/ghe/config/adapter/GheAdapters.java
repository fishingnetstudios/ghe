package io.github.fishingnetstudios.ghe.config.adapter;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import io.github.fishingnetstudios.config.ConfigFactory;
import io.github.fishingnetstudios.config.ShapeRegistry;
import io.github.fishingnetstudios.config.adapter.TypeAdapter;
import io.github.fishingnetstudios.config.context.Context;
import io.github.fishingnetstudios.config.error.InvalidValueException;
import io.github.fishingnetstudios.ghe.config.internal.ItemCapabilities;
import io.github.fishingnetstudios.ghe.config.internal.ItemComponentAccess;
import io.github.fishingnetstudios.ghe.config.model.dialog.DialogConfig;
import io.github.fishingnetstudios.ghe.config.model.dialog.action.DialogActionConfig;
import io.github.fishingnetstudios.ghe.config.model.dialog.body.DialogBodyConfig;
import io.github.fishingnetstudios.ghe.config.model.dialog.input.DialogInputConfig;
import io.github.fishingnetstudios.ghe.interaction.Medium;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition;
import io.github.fishingnetstudios.ghe.text.TextTemplate;
import io.papermc.paper.datapack.DatapackSource;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.regex.Pattern;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import org.bukkit.Color;
import org.bukkit.DyeColor;
import org.bukkit.FireworkEffect;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Axolotl;
import org.bukkit.entity.TropicalFish;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemRarity;
import org.bukkit.inventory.meta.BookMeta;
import org.bukkit.profile.PlayerTextures;

/**
 * Scalar adapters and dialog shapes for Ghe models.
 * {@snippet :
 * ConfigFactory factory = GheAdapters.register(new ConfigFactory.Builder())
 *     .useNamingPolicy(NamingPolicy.KEBAB_CASE).build();
 * GheAdapters.registerShapes(factory);
 * }
 *
 * @since 0.1.0
 */
public final class GheAdapters {
  private static final Pattern KEY = Pattern.compile("[a-z0-9_.-]+:[a-z0-9_./-]+");
  private static final Pattern COLOR = Pattern.compile("#(?:[0-9a-fA-F]{6}|[0-9a-fA-F]{8})");

  private GheAdapters() {}

  /**
   * Adds the dialog shapes to this factory's registry. Call after building the factory,
   * before sharing it, loading dialogs or generating ConfigDoc. Registration failures propagate
   * to the host.
   *
   * @since 0.1.1
   */
  public static void registerShapes(ConfigFactory factory) {
    ShapeRegistry shapes = checkNotNull(factory, "factory").getShapeRegistry();
    for (Class<?> family :
        List.of(
            DialogConfig.class,
            DialogBodyConfig.class,
            DialogInputConfig.class,
            DialogActionConfig.class)) {
      for (Class<?> shape : family.getPermittedSubclasses()) {
        shapes.register(shape);
      }
    }
  }

  /**
   * Registers the adapters on the supplied builder, preserving its naming policy.
   *
   * @since 0.1.0
   */
  public static ConfigFactory.Builder register(ConfigFactory.Builder builder) {
    checkNotNull(builder, "builder");
    builder.adaptType(
        NamespacedKey.class, scalar(NamespacedKey::toString, GheAdapters::namespacedKey));
    builder.adaptType(Key.class, scalar(Key::asString, value -> Key.key(identifier(value))));
    builder.adaptType(Color.class, scalar(GheAdapters::formatColor, GheAdapters::color));
    builder.adaptType(TextTemplate.class, scalar(TextTemplate::source, TextTemplate::new));
    enumType(builder, Medium.class);
    enumType(builder, DialogDefinition.Type.class);
    enumType(builder, DialogDefinition.AfterAction.class);
    enumType(builder, Sound.Source.class);
    enumType(builder, FireworkEffect.Type.class);
    enumType(builder, DyeColor.class);
    enumType(builder, AttributeModifier.Operation.class);
    enumType(builder, EquipmentSlot.class);
    registerConstants(builder, EquipmentSlotGroup.class);
    registerConstants(builder, DatapackSource.class);
    optionalConstants(builder, "io.papermc.paper.block.bed.BedRuleResult");
    optionalConstants(builder, "io.papermc.paper.world.damagesource.FallLocationType");
    enumType(builder, ItemRarity.class);
    enumType(builder, ItemFlag.class);
    enumType(builder, PlayerTextures.SkinModel.class);
    enumType(builder, BookMeta.Generation.class);
    enumType(builder, Axolotl.Variant.class);
    enumType(builder, TropicalFish.Pattern.class);
    ItemComponentAccess.initialize();
    ItemCapabilities.supportsShearing(); // Resolve optional operations once during host setup.
    registerLegacyNamespaced(builder);
    return builder;
  }

  private static NamespacedKey namespacedKey(String value) {
    int colon = identifier(value).indexOf(':');
    return new NamespacedKey(value.substring(0, colon), value.substring(colon + 1));
  }

  private static String identifier(String value) {
    checkArgument(KEY.matcher(value).matches(), "expected an explicit lowercase namespace:path");
    return value;
  }

  private static Color color(String value) {
    checkArgument(COLOR.matcher(value).matches(), "expected #RRGGBB or #AARRGGBB");
    int packed = (int) Long.parseLong(value.substring(1), 16);
    return value.length() == 7 ? Color.fromRGB(packed) : Color.fromARGB(packed);
  }

  private static String formatColor(Color color) {
    return color.getAlpha() == 255
        ? String.format(Locale.ROOT, "#%06X", color.asRGB())
        : String.format(Locale.ROOT, "#%08X", color.asARGB());
  }

  /**
   * Registers a closed set of public static final fields declared with their owner's type.
   * Call on the owner during setup, after the type is safe to initialize. Each field must
   * hold a distinct, non-null singleton suitable for sharing across loads. Reads ignore
   * case and surrounding whitespace. Writes use lowercase field names and reject other instances.
   * {@snippet :
   * GheAdapters.registerConstants(builder, TravelMode.class);
   * }
   *
   * @return the same builder
   * @throws IllegalArgumentException if there are no constants or their names or values are ambiguous
   * @throws IllegalStateException if a constant cannot be accessed
   * @since 0.1.0
   */
  public static <T> ConfigFactory.Builder registerConstants(
      ConfigFactory.Builder builder, Class<T> type) {
    checkNotNull(builder, "builder");
    checkNotNull(type, "type");
    Map<String, T> constants = new HashMap<>();
    for (Field field : type.getDeclaredFields()) {
      int modifiers = field.getModifiers();
      if (field.getType() == type
          && Modifier.isPublic(modifiers)
          && Modifier.isStatic(modifiers)
          && Modifier.isFinal(modifiers)) {
        try {
          Object value = MethodHandles.publicLookup().unreflectGetter(field).invoke();
          constants.put(field.getName(), type.cast(value));
        } catch (VirtualMachineError fatal) {
          throw fatal;
        } catch (Throwable failure) {
          throw new IllegalStateException("Cannot read constant " + field, failure);
        }
      }
    }
    checkArgument(!constants.isEmpty(), "No public constants declared by %s", type.getName());
    return tokens(builder, type, constants);
  }

  private static void optionalConstants(ConfigFactory.Builder builder, String name) {
    try {
      registerConstants(
          builder, Class.forName(name, false, EquipmentSlotGroup.class.getClassLoader()));
    } catch (ClassNotFoundException ignored) {
      // This Paper version does not provide the type.
    }
  }

  private static <E extends Enum<E>> void enumType(ConfigFactory.Builder builder, Class<E> type) {
    Map<String, E> constants = new HashMap<>();
    for (E constant : type.getEnumConstants()) {
      constants.put(constant.name(), constant);
    }
    tokens(builder, type, constants);
  }

  private static <T> ConfigFactory.Builder tokens(
      ConfigFactory.Builder builder, Class<T> type, Map<String, T> constants) {
    Map<String, T> values = new HashMap<>();
    Map<T, String> names = new IdentityHashMap<>();
    constants.forEach((name, value) -> {
      String token = name.toLowerCase(Locale.ROOT);
      checkArgument(value != null, "Null constant %s.%s", type.getName(), name);
      checkArgument(
          !values.containsKey(token) && !names.containsKey(value),
          "Ambiguous constant %s.%s",
          type.getName(),
          name);
      values.put(token, value);
      names.put(value, token);
    });
    return builder.adaptType(
        type,
        scalar(
            value -> {
              String token = names.get(value);
              checkArgument(token != null, "Expected a declared %s constant", type.getSimpleName());
              return token;
            },
            input -> {
              T value = values.get(input.strip().toLowerCase(Locale.ROOT));
              checkArgument(
                  value != null, "expected a token for %s, got '%s'", type.getSimpleName(), input);
              return value;
            }));
  }

  private static void registerLegacyNamespaced(ConfigFactory.Builder builder) {
    Class<?> legacy;
    try {
      legacy =
          Class.forName(
              "com.destroystokyo.paper.Namespaced", false, NamespacedKey.class.getClassLoader());
    } catch (ClassNotFoundException ignored) {
      return;
    }
    if (legacy.isAssignableFrom(NamespacedKey.class)) {
      legacyNamespaced(builder, legacy);
    }
  }

  private static <T> void legacyNamespaced(ConfigFactory.Builder builder, Class<T> type) {
    builder.adaptType(
        type,
        scalar(
            value -> {
              checkArgument(value instanceof NamespacedKey, "expected a single key");
              return value.toString();
            },
            value -> type.cast(namespacedKey(value))));
  }

  private static <T> TypeAdapter<T> scalar(Function<T, String> write, Function<String, T> read) {
    return new TypeAdapter<>() {
      @Override
      public Object simplify(Context context, Class<? extends T> sourceType, T value) {
        return write.apply(value);
      }

      @Override
      public T complexify(Context context, Object value, Type targetType) {
        if (!(value instanceof String string)) {
          throw new InvalidValueException(context, "expected a string");
        }
        try {
          return read.apply(string);
        } catch (IllegalArgumentException failure) {
          throw new InvalidValueException(context, failure.getMessage(), failure);
        }
      }
    };
  }
}
