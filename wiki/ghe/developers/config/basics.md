# Load typed YAML

Suppose a server owner wants to change a menu icon and the delay between uses. The following `settings.yml` gives them both settings in one place. Config maps the YAML values to Java fields, and Ghe supplies the loader and the Paper model for the compass.

```yaml
cooldown-seconds: 10
icon:
  material: minecraft:compass
  name: '<gold>Home</gold>'
```

## Define the model

The `icon` field is required. The cooldown uses Config's `meta.Optional` annotation, so leaving it out keeps the initial value of 10 seconds. A server owner who wants to disable the delay can explicitly set it to `0`.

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

The factory determines how Config matches YAML keys to Java fields. Here we register Ghe’s Paper adapters and choose kebab-case so `cooldown-seconds` maps to `cooldownSeconds`. Reuse this factory setup when you [generate ConfigDoc](../../configdoc/export.md) so the reference shows the same keys as the plugin.

Import `ConfigFactory` and `NamingPolicy` from `io.github.fishingnetstudios.config`, `ConfigLoader` from `io.github.fishingnetstudios.ghe.config`, `GheAdapters` from `io.github.fishingnetstudios.ghe.config.adapter` and `Map` from `java.util`.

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

If the plugin bundles a default file, call `ConfigLoader.copyDefault(file, () -> plugin.getResource("settings.yml"))` during preparation. This gives a new installation a starting point while preserving an existing file.

For a running server, follow the [asynchronous loading workflow](../lifecycle.md) to keep file reads off the tick thread. Use `loader.load(file, Settings.class)` only when the calling thread can safely perform both the file read and every validation check.

## Check the result

Load the file three times to check how the default and the validator work together.

| Value in `settings.yml` | Expected result |
| --- | --- |
| Omit `cooldown-seconds` | The initializer supplies a 10-second delay. |
| `cooldown-seconds: 0` | The delay is disabled. |
| `cooldown-seconds: -1` | Loading fails with a diagnostic at `cooldown-seconds`. |

The validator refers to the Java field `cooldownSeconds`. Ghe uses the factory's naming policy to report the key the server owner sees. For checks that need a live registry, use `ctx.checkOnOwner`.

Read [schema rules](schemas.md) for mapping options and [Paper recipes](paper.md) for rendering.
