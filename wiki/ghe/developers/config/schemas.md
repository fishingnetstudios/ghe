# Design schemas and validation

A server owner might add any number of destinations, each with a name you cannot predict. Use a map for those names and a class for the settings each destination needs. In `Map<String, Warp> warps`, each key names a destination and each `Warp` follows the same schema.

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

When you need the YAML name of a field, inspect `factory.getSchema(Settings.class)`. Two factories can use different naming policies, so keep any cached schema with the factory that created it. Check that inherited fields and aliases do not resolve to the same external name.

Keep the type arguments in declarations such as `List<Warp>` and `Map<String, List<Warp>>`. They tell Config which Java type to create for each nested entry.

## Keep bad input visible

Record which keys the author supplied before converting values. If a converter returns null for malformed input, Config may skip the assignment to an optional or primitive field. The initializer can then hide the mistake. Reject the invalid value during conversion and preserve valid choices such as `0`, `false` and an empty list.

Validate each child model, including its defaults, before checking rules that depend on several children. When reporting a problem, use the spelling from the file and include the failing list index so the author can find the entry.

For multiple files, resolve references before [publication](../lifecycle.md). Test a reload after removing an override to ensure a fresh model restores its default.

## Select a subtype

When several versions of a record share a base class, one field can tell Config which class to create. That field is called the **discriminator**. In this example, `version: 1` selects `RouteV1`. Both annotations come from Config's `meta` package.

```java
class Route {
    @Discriminator public int version;
}

@Shape(discriminator = "version", value = "1")
class RouteV1 extends Route {
    public String destination;
}
```

Register the subtype with `factory.getShapeRegistry().register(RouteV1.class)` before mapping a `Route`. The discriminator refers to the Java field name even if the YAML key is different. If the base class can be used on its own, explicitly reject unsupported versions so a typo cannot silently load as a base `Route`. Register the same shapes when exporting the schema.

See [conversion and extensions](conversion.md) for dynamic keys and custom types.
