# Translate messages and render templates

In the following example, we add a German translation for the message players see when they arrive at a warp. We keep English as the default so players still see a message if a German translation is missing.

## Overlay a locale

Our `Messages` model has two fields, `arrived` and `failed`, so we use `Translations<Messages>`. We write each message as a [MiniMessage](https://docs.papermc.io/adventure/minimessage/dynamic-replacements/) string in YAML. Tags such as `<green>` and `</green>` set the text color. By convention, we wrap placeholder names in angle brackets, as in `<warp>`. Keep the placeholder name unchanged when translating. You can move it to suit the sentence.

First, we define both messages in English in `messages.yml`.

```yaml
arrived: '<green>Arrived at <warp>.</green>'
failed: '<red>Travel failed.</red>'
```

Next, we add just the arrival message to `messages-de.yml`. Ghe uses the English version of `failed` from `messages.yml`.

```yaml
arrived: '<green>Du bist bei <warp> angekommen.</green>'
```

We use [BCP 47 language tags](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Locale.html) with `Locale.forLanguageTag`. In `de-DE`, a hyphen separates the language from the optional region.

- `de` is the lowercase **ISO 639-1** language code for German.
- `DE` is the uppercase **ISO 3166-1 alpha-2** country code for Germany.

We map `de` to the file shared by all German speakers and `de-DE` to an optional file for wording specific to Germany. The example loads synchronously because the templates need no live server data. In a running plugin, use `loadAsync` or `prepare` as part of the [reload workflow](lifecycle.md) to keep file reads off the tick thread.

```java
Map<Locale, Path> overrides = Map.of(
        Locale.forLanguageTag("de"), folder.resolve("messages-de.yml"),
        Locale.forLanguageTag("de-DE"), folder.resolve("messages-de-DE.yml"));
Translations<Messages> catalog = Translations.load(
        loader, Messages.class, folder.resolve("messages.yml"), overrides);
```

For a player using `de-DE`, Ghe starts with `messages.yml`, applies `messages-de.yml` and finally applies `messages-de-DE.yml` if it exists. Each file only needs to supply the values it changes. Leave inherited values out of the translation files so future edits to the defaults can reach them.

For nested maps, Ghe combines the entries at each level. A translated list replaces the whole default list. An empty value stays empty if the schema allows it.

If server owners can add their own label keys, load the label files with `Translations.dictionary(defaultPath, overrides)` and a separate map of paths. A dictionary keeps each key exactly as written, while a typed model uses the factory's naming policy. Check that the labels your menu requires are present before publishing it. Keep both kinds of gameplay text separate from Ghe's diagnostic messages.

## Render for the recipient

Expose `arrived()` as a `TextTemplate` on your model. On the thread that owns the player, select the translation for their locale. Pass the name `"warp"` without angle brackets to `Placeholder.unparsed` so MiniMessage inserts the warp name as literal text.

```java
TextTemplate message = catalog.select(player.locale()).arrived();
player.sendMessage(message.render(Placeholder.unparsed("warp", warpName)));
```

To check the fallback, select `de-DE` without creating a regional file. With `warpName` set to `spawn`, the player should see `Du bist bei spawn angekommen.` The `failed` template still reads `Travel failed.` because the German file only overrides `arrived`. Use `message.plain(...)` when you need the rendered words without formatting.

Then try a malformed override. The reload should identify the file and setting that failed and leave the previous catalog in use.

## Diagnostic language codes

Ghe bundles the following catalogs for diagnostic messages. The last column shows one example of a locale that selects each catalog. Your plugin can register its own message files independently.

### How to use other country codes

For a country or region missing from the examples, append its uppercase [ISO 3166-1 alpha-2 code](https://www.iso.org/iso-3166-country-codes.html) to the language code with a hyphen. For example, `de-AT` means German as used in Austria. Omit the country code when the wording applies to all speakers of the language.

Ghe uses the German diagnostic catalog (`de`) for both `de-AT` and `de-DE`. For your own messages, register `messages-de-AT.yml` under `de-AT` only if you need Austrian wording. Otherwise, the example above uses `messages-de.yml` and falls back to `messages.yml` for missing keys.

### Built-in diagnostic catalogs

For Chinese, `Hans` and `Hant` identify writing systems. An explicit script takes precedence over the region. When the script is omitted, Ghe selects Traditional Chinese for `TW`, `HK` and `MO`, and Simplified Chinese for all other regions and for `zh` alone. If no diagnostic catalog matches, Ghe uses English.

| Catalog code | Language | Example locale |
| --- | --- | --- |
| `cs` | Czech | `cs-CZ` |
| `de` | German | `de-DE` |
| `en` | English | `en-GB` |
| `es` | Spanish | `es-MX` |
| `fi` | Finnish | `fi-FI` |
| `fr` | French | `fr-CA` |
| `hi` | Hindi | `hi-IN` |
| `id` | Indonesian | `id-ID` |
| `it` | Italian | `it-IT` |
| `ja` | Japanese | `ja-JP` |
| `ko` | Korean | `ko-KR` |
| `ms` | Malay | `ms-MY` |
| `nl` | Dutch | `nl-NL` |
| `pl` | Polish | `pl-PL` |
| `pt` | Portuguese | `pt-BR` |
| `ru` | Russian | `ru-RU` |
| `sv` | Swedish | `sv-SE` |
| `ta` | Tamil | `ta-IN` |
| `tr` | Turkish | `tr-TR` |
| `vi` | Vietnamese | `vi-VN` |
| `zh-Hans` | Chinese (Simplified) | `zh-CN` |
| `zh-Hant` | Chinese (Traditional) | `zh-TW` |
