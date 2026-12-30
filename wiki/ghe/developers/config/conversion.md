# Convert values and extend Config

Use a dictionary when keys come from the user. Use a schema when you know the fields. You can combine both, as the [Warps example plugin](../../examples/warps.md) does with a map of teleport destinations.

## Map without a file

Config Core separates parsing from mapping. A parser supplies simple values, arrays and dictionaries. **Denormalization** builds Java objects from those values. **Normalization** returns a representation a writer can serialize.

```java
class Label {
    public String title;
}
```

Use `SchemalessDictionary` from `io.github.fishingnetstudios.config` with the [host factory](basics.md).

```java
SchemalessDictionary input = SchemalessDictionary.create()
        .put("title", "Lobby").build();
Label label = (Label) factory.getDenormalizer().denormalize(input, Label.class);
Object output = factory.getNormalizer().normalize(label);
```

Check that `label.title` equals `Lobby`. A schemaless dictionary carries arbitrary entries. A constrained dictionary restricts entries through its schema. Keep generic declarations on fields so nested values retain their target types. When converting between formats, check that the target writer supports the normalized values.

## Control the round trip

Use `enableNormalizerSetting` and `enableDenormalizerSetting` on the factory builder with the corresponding `SettingFlag` enum. Choose flags before sharing the factory.

- `DEEP_CLONE` copies simple containers in either direction. It cannot detach a live Paper object.
- On output, `IGNORE_DEFAULT_VALUES`, `IGNORE_EMPTY_ARRAY` and `IGNORE_EMPTY_DICTIONARY` can shorten generated files. Avoid these when an explicit empty value overrides an inherited one.
- On input, `STRICT_NUMBER_PARSING` changes numeric conversion. Test the actual YAML scalars your host accepts. Keep validation enabled for server files.

For instance, normalize an entry with an empty label list, write it through your chosen format writer, parse it again and check that the list is still empty. A defaulted list and a deliberately cleared list can mean different things.

## Choose the extension point

| Problem | Approach |
| --- | --- |
| A Java type has one external representation everywhere | Register a `TypeAdapter<T>` with `builder.adaptType(T.class, adapter)` using the concrete class. |
| One property needs a custom conversion | Add a `@Normalizer` or `@Denormalizer` processor to the model. |
| Input supplies the object's ID as its map key | Supply an injectable context with an entry key injector. |
| A type needs special construction | Configure `useInstanceAssembler` on the builder. |
| A field only belongs on output, input or neither | Use `@Constant` for output only, `@Transient` for input only, or `@Exclude` for neither. |

An adapter's `simplify` returns a simple value. Its `complexify` receives the target `Type`. For a duration stored in seconds, write whole seconds and reject fractions or out-of-range input if the model requires whole seconds. Test the round trip, including zero. Register adapters before building the factory and reuse it for nested schemas.

## Process one property

A processor names Java fields. Choose `BEFORE` or `AFTER` to work on one side of the standard conversion, or `REPLACE` to take it over. For example, this model fragment trims the converted title on input.

```java
public String title;

@Denormalizer(value = "title", strategy = Denormalizer.Strategy.AFTER)
private void acceptTitle(String value) {
    this.title = value.strip();
}
```

Keep validation separate from formatting. Use a factory validation registry for shared rules and a Ghe model validator for relationships between settings.

## Inject a map key

For input `spawn: {name: Lobby}`, a root `@Fallback Map<String, Entry> entries` can collect the entry. Give `Entry` fields `String id` and `String name`. To populate `id` from `spawn`, configure the builder before `build()`.

```java
builder.provideContext(new ContextProvider() {
    @Override
    public Context provideDenormalizationContext(ConfigFactory factory) {
        return new InjectableContext(factory).inject(new EntryKeyInjector());
    }
});
```

The context types live in Config's `context` package and `EntryKeyInjector` in `context.injector`. Verify that `entries.get("spawn").id` equals `"spawn"`. Use an ordinary map alone if the child never needs its key.
