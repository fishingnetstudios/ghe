# Design schemas and validation

Use a class for known settings and a typed map for names chosen by server owners. For example, `Map<String, Warp> warps` lets each destination have the same required fields.

```yaml
warps:
  HomeBase:
    cooldown-seconds: 0
```

With `NamingPolicy.KEBAB_CASE`, `cooldownSeconds` maps to `cooldown-seconds`. The key `HomeBase` remains exactly as supplied. Without a naming policy, Config keeps Java names.

## Choose field behavior

| Need | Use |
| --- | --- |
| Document units, defaults and examples | `@Describe` on the field. Include defaults explicitly for ConfigDoc. |
| Accept omission | `@Optional` and an initializer on a fresh model. Use a nullable wrapper when absence matters. |
| Keep a permanent external spelling | `@Name("delay")`. For ordinary casing, use the factory policy. |
| Read an older spelling | `@Alias("delay")`. Write the primary name on output. |
| Check a field | `@Validate("notNull")` or a registered expression. Keep validation non-silent for user input. |
| Capture unmatched keys | One `@Fallback` map for intentional extensions. Otherwise report typos. |

Inspect `factory.getSchema(Settings.class)` when resolving external names. Scope cached schemas to that factory. Check inherited names and aliases for collisions. Preserve generic types such as `List<Warp>` and `Map<String, List<Warp>>` so nested entries can be converted.

## Keep bad input visible

Track which keys were supplied before conversion. Reject malformed supplied values in converters, since null assignments may be skipped for optional or primitive fields. Preserve valid empty lists, false and zero. Check complete child models before parent constraints, including default values. Use the spelling the author supplied and the failing list index in diagnostics.

For multiple files, resolve references before [publication](../lifecycle.md). Test a reload after removing an override to ensure a fresh model restores its default.

## Select a subtype

A discriminator selects a registered shape. For this model, input `version: 1` selects `RouteV1`. These declarations use Config's `meta` annotations.

```java
class Route {
    @Discriminator public int version;
}

@Shape(discriminator = "version", value = "1")
class RouteV1 extends Route {
    public String destination;
}
```

Register `factory.getShapeRegistry().register(RouteV1.class)` before mapping a `Route`. Use the Java discriminator field name even if its external name differs. Validate unknown versions explicitly when the base type is usable on its own. Register the same shapes for export.

See [conversion and extensions](conversion.md) for dynamic keys and custom types.
