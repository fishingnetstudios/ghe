# Load typed YAML

Config maps values into Java models. Ghe supplies the YAML loader, Paper adapters, reusable models and diagnostics. Start with a small file that controls one menu icon.

```yaml
cooldown-seconds: 10
icon:
  material: minecraft:compass
  name: '<gold>Home</gold>'
```

## Define the model

This class uses Config's `meta.Optional` annotation. Its initializer applies when the field is omitted. Zero is an explicit value.

```java
import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Optional;
import io.github.fishingnetstudios.ghe.config.model.ItemStackConfig;

public final class Settings {
    @Optional
    @Describe({"Delay in seconds. Defaults to 10. Use 0 to disable."})
    public int cooldownSeconds = 10;

    @Describe({"Menu icon. Example material: minecraft:compass"})
    public ItemStackConfig icon;
}
```

## Create a factory per host

Use `ConfigFactory` and `NamingPolicy` from `io.github.fishingnetstudios.config`, `ConfigLoader` from `io.github.fishingnetstudios.ghe.config` and `GheAdapters` from its `adapter` package. Keep the factory construction available to [ConfigDoc](../../configdoc/export.md).

```java
ConfigFactory factory = GheAdapters.register(new ConfigFactory.Builder())
        .useNamingPolicy(NamingPolicy.KEBAB_CASE)
        .build();
ConfigLoader loader = new ConfigLoader(factory)
        .withValidator(Settings.class, (settings, ctx) -> {
            if (settings.cooldownSeconds < 0) {
                throw ctx.error("cooldownSeconds", "host.cooldown.negative",
                        Map.of(), "Expected zero or more seconds.");
            }
        });
```

Import `java.util.Map`. During preparation, call `ConfigLoader.copyDefault(file, () -> plugin.getResource("settings.yml"))` for a bundled default. Use [asynchronous loading](../lifecycle.md) for file I/O and live checks. `loader.load(file, Settings.class)` runs synchronously where all checks can run safely.

## Check the result

Try omitting `cooldown-seconds`, setting it to `0`, then setting it to `-1`. Expect 10, zero and a diagnostic at `cooldown-seconds`. Keep Java field names in validators. For checks that require a registry, schedule the check through `ctx.checkOnOwner`.

Read [schema rules](schemas.md) for mapping options and [Paper recipes](paper.md) for rendering.
