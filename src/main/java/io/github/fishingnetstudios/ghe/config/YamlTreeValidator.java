package io.github.fishingnetstudios.ghe.config;

import io.github.fishingnetstudios.config.ConfigFactory;
import io.github.fishingnetstudios.config.blueprint.ClassProperty;
import io.github.fishingnetstudios.config.blueprint.ClassSchema;
import io.github.fishingnetstudios.config.context.Context;
import io.github.fishingnetstudios.config.error.ContextException;
import io.github.fishingnetstudios.config.type.ComplexTypes;
import io.github.fishingnetstudios.config.type.TypeResolver;
import io.github.fishingnetstudios.ghe.concurrent.Prepared;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import io.github.fishingnetstudios.ghe.config.internal.GheShape;
import io.github.fishingnetstudios.ghe.config.internal.YamlNode;
import java.lang.reflect.Array;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Checks supplied YAML before mapping and completed models, children first, after mapping. */
final class YamlTreeValidator {
  private final ConfigFactory factory;
  private final Map<Class<?>, ModelValidator<?>> validators;

  YamlTreeValidator(ConfigFactory factory, Map<Class<?>, ModelValidator<?>> validators) {
    this.factory = factory;
    this.validators = Map.copyOf(validators);
  }

  <T> YamlTreeValidator withValidator(Class<T> type, ModelValidator<? super T> validator) {
    Map<Class<?>, ModelValidator<?>> updated = new LinkedHashMap<>(validators);
    updated.put(type, validator);
    return new YamlTreeValidator(factory, updated);
  }

  void validateInput(YamlNode node, Type type) {
    Class<?> raw = raw(type);
    if (raw == Object.class) {
      return;
    }
    if (raw.isArray() || Iterable.class.isAssignableFrom(raw)) {
      Type element = raw.isArray() ? raw.getComponentType() : argument(type, 0);
      node.list().forEach(child -> validateInput(child, element));
      return;
    }
    if (Map.class.isAssignableFrom(raw)) {
      Type key = argument(type, 0);
      Type value = argument(type, 1);
      node.section()
          .forEach((name, child) -> {
            validateInput(child.with(name), key);
            validateInput(child, value);
          });
      return;
    }
    if (GheShape.class.isAssignableFrom(raw)) {
      Class<?> shape = resolveShape(node, raw);
      inspectModel(node, shape, shape);
      return;
    }
    if (isModel(raw)) {
      inspectModel(node, type, raw);
      return;
    }
    inspectScalar(node, type, raw);
  }

  // Ask the factory's registry before inspecting the subtype's required and unknown fields.
  private Class<?> resolveShape(YamlNode node, Class<?> raw) {
    ClassProperty discriminator = factory.getSchema(raw).effectiveDiscriminators().getFirst();
    Class<?> base = discriminator.field().getDeclaringClass();
    YamlNode supplied = ValidationContext.supplied(node, discriminator);
    if (supplied == null) {
      throw node.child(discriminator.name()).expected("a required type", null);
    }
    if (!(supplied.value() instanceof String name)) {
      throw supplied.expected("a type name", null);
    }
    Context context = factory.getContextProvider().provideDenormalizationContext(factory);
    Class<?> shape;
    try {
      Object probe = factory.getInstanceFactory().newInstance(context, base);
      discriminator.field().set(probe, GheShape.token(name));
      shape = factory.getShapeRegistry().solve(context, probe);
    } catch (ReflectiveOperationException | RuntimeException failure) {
      throw supplied.expected("a resolvable " + base.getSimpleName() + " type", failure);
    }
    if (shape == null || !raw.isAssignableFrom(shape)) {
      throw supplied.expected(
          "a registered "
              + raw.getSimpleName()
              + " type (check the name and GheAdapters.registerShapes)",
          null);
    }
    return shape;
  }

  private void inspectModel(YamlNode node, Type type, Class<?> raw) {
    ClassSchema schema = factory.getSchema(raw);
    Set<ClassProperty> supplied = new HashSet<>();
    boolean closed = GheModel.class.isAssignableFrom(raw);
    for (Map.Entry<String, YamlNode> entry : node.section().entrySet()) {
      ClassProperty property = schema.property(entry.getKey());
      YamlNode child = entry.getValue();
      if (property == null || property.isFallback() || property.isConstant()) {
        if (closed) {
          throw child.expected("a supported " + raw.getSimpleName() + " property", null);
        }
        continue;
      }
      if (!supplied.add(property)) {
        throw child.expected("one spelling for " + property.name(), null);
      }
      if (property.denormalizer() == null) {
        validateInput(child, TypeResolver.of(type).resolve(property.type()));
      }
    }
    for (ClassProperty property : schema.properties()) {
      if (!property.isOptional()
          && !property.isConstant()
          && !property.isFallback()
          && property.denormalizer() == null
          && !supplied.contains(property)) {
        throw node.child(property.name()).expected("a required property", null);
      }
    }
  }

  private void inspectScalar(YamlNode node, Type type, Class<?> raw) {
    Class<?> boxed = ComplexTypes.wrapPrimitive(raw);
    Object input = node.value();
    if ((boxed == String.class && !(input instanceof String))
        || (boxed == Boolean.class && !(input instanceof Boolean))
        || (Number.class.isAssignableFrom(boxed) && !(input instanceof Number))) {
      throw node.expected(boxed.getSimpleName(), null);
    }
    try {
      // Config's integer adapters accept fractional Number inputs by truncating them.
      if (input instanceof Number number) {
        if (boxed == Double.class || boxed == Float.class) {
          double value = boxed == Float.class ? number.floatValue() : number.doubleValue();
          if (!Double.isFinite(value)) {
            throw node.expected("a finite " + boxed.getSimpleName(), null);
          }
        } else if (boxed == Integer.class
            || boxed == Long.class
            || boxed == Short.class
            || boxed == Byte.class
            || boxed == BigInteger.class) {
          BigDecimal decimal = new BigDecimal(number.toString());
          if (boxed == Integer.class) {
            decimal.intValueExact();
          } else if (boxed == Long.class) {
            decimal.longValueExact();
          } else if (boxed == Short.class) {
            decimal.shortValueExact();
          } else if (boxed == Byte.class) {
            decimal.byteValueExact();
          } else {
            decimal.toBigIntegerExact();
          }
        }
      }
      if (factory.getDenormalizer().denormalize(node.simple(), type) == null) {
        throw node.expected(boxed.getSimpleName(), null);
      }
    } catch (ConfigException failure) {
      throw failure;
    } catch (ContextException failure) {
      throw invalid(node, failure);
    } catch (RuntimeException failure) {
      throw node.expected(boxed.getSimpleName(), failure);
    }
  }

  void validateModel(YamlNode node, Object value, Type declaredType, Prepared.Builder candidate) {
    if (value == null) {
      return;
    }
    if (value instanceof Map<?, ?> values) {
      Type keyType = argument(declaredType, 0);
      Type valueType = argument(declaredType, 1);
      Map<Object, YamlNode> origins = new LinkedHashMap<>();
      if (node.isSection()) {
        node.section()
            .forEach((name, child) ->
                origins.put(factory.getDenormalizer().denormalize(name, keyType), child));
      }
      values.forEach((key, child) ->
          validateModel(
              origins.getOrDefault(key, node.child(String.valueOf(key))),
              child,
              valueType,
              candidate));
      return;
    }
    if (value instanceof List<?> list) {
      List<YamlNode> sources = node.value() instanceof List<?> ? node.list() : List.of();
      for (int index = 0; index < list.size(); index++) {
        YamlNode child = index < sources.size() ? sources.get(index) : node.element(index);
        validateModel(child, list.get(index), argument(declaredType, 0), candidate);
      }
      return;
    }
    if (value.getClass().isArray()) {
      List<YamlNode> sources = node.value() instanceof List<?> ? node.list() : List.of();
      for (int index = 0; index < Array.getLength(value); index++) {
        YamlNode child = index < sources.size() ? sources.get(index) : node.element(index);
        validateModel(
            child, Array.get(value, index), value.getClass().getComponentType(), candidate);
      }
      return;
    }
    Class<?> type = value.getClass();
    if (!isModel(type)) {
      return;
    }
    ClassSchema schema = factory.getSchema(type);
    for (ClassProperty property : schema.properties()) {
      if (!property.isConstant() && !property.isFallback()) {
        YamlNode supplied = ValidationContext.supplied(node, property);
        try {
          YamlNode propertyNode = supplied == null ? node.child(property.name()) : supplied;
          Object child = property.field().get(value);
          if (!property.validator().silent() && !property.validator().check(child)) {
            String reason = property.validator().message();
            throw new ConfigException(
                "ghe.config.invalid",
                Map.of("reason", reason),
                propertyNode.file(),
                propertyNode.path(),
                reason,
                null);
          }
          Type resolved = TypeResolver.of(declaredType).resolve(property.type());
          validateModel(propertyNode, child, resolved, candidate);
        } catch (IllegalAccessException failure) {
          throw new IllegalStateException(
              "Cannot read Config property " + property.name(), failure);
        }
      }
    }
    ValidationContext context = new ValidationContext(factory, node, schema, candidate);
    if (value instanceof GheModel ghe) {
      ghe.validate(context);
    }
    if (value instanceof GheShape && type.getSuperclass() != Object.class) {
      validateRegistered(type.getSuperclass(), value, context);
    }
    validateRegistered(type, value, context);
  }

  @SuppressWarnings("unchecked")
  private <T> void validateRegistered(Class<T> type, Object value, ValidationContext context) {
    ModelValidator<? super T> validator = (ModelValidator<? super T>) validators.get(type);
    if (validator != null) {
      validator.validate(type.cast(value), context);
    }
  }

  boolean isModel(Class<?> type) {
    return type != Object.class && !type.isArray() && factory.getTypeAdapter(type) == null;
  }

  static Class<?> raw(Type type) {
    try {
      return ComplexTypes.erasure(type);
    } catch (ClassNotFoundException failure) {
      throw new IllegalArgumentException("Unsupported Config type " + type, failure);
    }
  }

  static Type argument(Type type, int index) {
    Type argument = ComplexTypes.getActualTypeArgument(type, index);
    return argument == null ? Object.class : argument;
  }

  static ConfigException invalid(YamlNode source, ContextException failure) {
    String reason = failure.getMessage();
    return new ConfigException(
        "ghe.config.invalid",
        Map.of("reason", reason),
        source.file(),
        source.path(),
        reason,
        failure);
  }
}
