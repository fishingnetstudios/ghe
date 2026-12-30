# Convert values and extend Config

Use a dictionary when keys come from the user. Use a schema when you know the fields. You can combine both, as the [Warps example plugin](../../examples/warps.md) does with a map of teleport destinations.

## Map without a file

You can use Config even when the data is already in memory. A file parser normally supplies simple values, arrays and dictionaries. Here we'll build the dictionary ourselves and turn it into a Java object. Config calls that step **denormalization**. Going in the other direction, **normalization** turns the object back into values a writer can serialize.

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

After conversion, `label.title` should equal `Lobby`. A `SchemalessDictionary` accepts arbitrary keys, which is convenient for building the input by hand. If you need to restrict the entries, use a dictionary constrained by a schema.

Keep the generic types on model fields so Config knows how to convert nested values. If you're moving data between file formats, also check that the destination writer can represent every value the normalizer produces.

## Control the round trip

Choose the conversion options while building the factory, before you share it with the rest of the plugin. Use `enableNormalizerSetting` for values you write and `enableDenormalizerSetting` for values you read. Each method takes a flag from its corresponding `SettingFlag` enum.

- `DEEP_CLONE` copies simple containers in either direction. It cannot detach a live Paper object.
- On output, `IGNORE_DEFAULT_VALUES`, `IGNORE_EMPTY_ARRAY` and `IGNORE_EMPTY_DICTIONARY` can shorten generated files. Avoid these when an explicit empty value overrides an inherited one.
- On input, `STRICT_NUMBER_PARSING` changes numeric conversion. Test the actual YAML scalars your host accepts. Keep validation enabled for server files.

For example, imagine a menu inherits a list of labels. The server owner writes `[]` to clear it. If the writer omits that empty list, the inherited labels can reappear on the next load. To test this, normalize the entry, write it, read it back and check that the list is still empty.

## Choose the extension point

| Problem | Approach |
| --- | --- |
| A Java type has one external representation everywhere | Register a `TypeAdapter<T>` with `builder.adaptType(T.class, adapter)` using the concrete class. |
| One property needs a custom conversion | Add a `@Normalizer` or `@Denormalizer` processor to the model. |
| Input supplies the object's ID as its map key | Supply an injectable context with an entry key injector. |
| A type needs special construction | Configure `useInstanceAssembler` on the builder. |
| A field only belongs on output, input or neither | Use `@Constant` for output only, `@Transient` for input only, or `@Exclude` for neither. |

Suppose your plugin stores a duration as a whole number of seconds. The adapter's `simplify` method writes that number. Its `complexify` method receives the target `Type` and converts the number back into a duration. Reject fractions and out-of-range inputs if your model only accepts whole seconds.

Register the adapter before building the factory and reuse that factory for nested schemas. Test that a duration survives a write and reload, including the case where it is zero.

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

In `spawn: {name: Lobby}`, the identifier `spawn` appears only as a map key. A root field declared as `@Fallback Map<String, Entry> entries` can collect the entry. If each `Entry` also needs to know its own ID, give it `String id` and `String name` fields. Configure the builder before `build()` to copy the key into `id`.

```java
builder.provideContext(new ContextProvider() {
    @Override
    public Context provideDenormalizationContext(ConfigFactory factory) {
        return new InjectableContext(factory).inject(new EntryKeyInjector());
    }
});
```

The context types live in Config's `context` package and `EntryKeyInjector` in `context.injector`. Verify that `entries.get("spawn").id` equals `"spawn"`. Use an ordinary map alone if the child never needs its key.
