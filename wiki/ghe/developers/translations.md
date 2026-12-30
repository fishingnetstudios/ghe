# Translate messages and render templates

Choose `Translations<Messages>` for a fixed set of fields and `Translations<Map<String, Object>>` for dynamic labels. Keep gameplay messages separate from Ghe diagnostics.

## Overlay a locale

Start with a complete default file. For a two-field model, `messages.yml` could contain these templates.

```yaml
arrived: '<green>Arrived at <warp>.</green>'
failed: '<red>Travel failed.</red>'
```

In `messages-vi.yml` supply just the translation that changes.

```yaml
arrived: '<green>Đã đến <warp>.</green>'
```

During preparation, associate locale keys with paths explicitly. This synchronous example assumes detached messages. Use `loadAsync` or `prepare` in the [reload workflow](lifecycle.md).

```java
Map<Locale, Path> overrides = Map.of(
        Locale.forLanguageTag("vi"), folder.resolve("messages-vi.yml"),
        Locale.forLanguageTag("vi-VN"), folder.resolve("messages-vi-VN.yml"));
Translations<Messages> catalog = Translations.load(
        loader, Messages.class, folder.resolve("messages.yml"), overrides);
```

For `vi-VN`, start with the default, overlay `vi`, then `vi-VN`. Nested maps merge recursively. Lists replace whole lists. Empty values that pass validation remain empty. Never write inherited values into partial files.

For dynamic labels, use `Translations.dictionary(defaultPath, overrides)` with the label files' own override map. Dictionary keys retain their spelling. Typed catalogs use the factory's naming policy. Check required dynamic keys before publication.

## Render for the recipient

Expose `arrived()` as a `TextTemplate` on your model. Select the catalog on the player's owner and inject untrusted words literally.

```java
TextTemplate message = catalog.select(player.locale()).arrived();
player.sendMessage(message.render(Placeholder.unparsed("warp", warpName)));
```

Use `message.plain(...)` for plain text. Test with `vi-VN` and no regional file. The example should show Vietnamese arrival text and the English failure message. Reject a malformed override with its source path and keep the previous catalog.
