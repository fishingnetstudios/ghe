# Page through a region

A region is a group of menu slots that displays a collection. Players can browse a large pet catalog while the rest of the menu stays in place. Each region has its own page and controls.

## Give the catalog seven slots

In this `MenuConfig`, the seven occurrences of `C` set the page capacity. The arrows sit outside the region. Give every navigation button an explicit target when a menu has several regions.

```yaml
title: "Pet catalog"
layout: ["PCCCCCCCN"]
components:
  P:
    action: ghe:previous-page
    target: pets:catalog
    item: {material: minecraft:arrow, name: "Previous"}
  C:
    region: pets:catalog
  N:
    action: ghe:next-page
    target: pets:catalog
    item: {material: minecraft:arrow, name: "Next"}
```

Bind the region before building the menu. Here `catalogSettings` is the loaded configuration and your `catalogEntries(Player)` method returns a `List<Region.Entry>`. Each entry supplies a key, an icon renderer and metadata.

```java
Menu<String> catalog = catalogSettings.<String>builder()
    .region("pets:catalog", Region.eager(true, this::catalogEntries))
    .build();
```

This gives you a browser. To make the pets selectable, add an action to `C` and [bind its click handler](menus.md). Test with eight entries. Page two should show one pet, and the six unused positions should accept no deposits.

## Choose how to identify entries

A physical slot can show a different pet after a page turn. Use `click.slot()` for layout decisions and `click.address()` for a particular entry. The following records belong to `MenuSession.Address`.

| Address | What stays the same |
| --- | --- |
| `new Address.Fixed(2)` | Slot 2 outside any region, counting from zero. |
| `new Address.Keyed("pets:catalog", "buddy")` | The exact key as entries move or change order. |
| `new Address.Positional("pets:catalog", 12)` | The absolute index before filtering or paging. |

Choose `true` for the first provider argument if a deposit should follow a pet when the list is sorted. Give every pet a unique, nonblank key and keep that key stable. Choose `false` if the item should stay at the same absolute position instead.

Filtering a pet out of view leaves its [deposit](deposits.md) in the menu. If you permanently remove a pet, report the removal before you reuse its key so the next entry cannot inherit the previous pet's item.

## Load entries as needed

**Eager providers** return the complete collection. Use `session.edit` to change it and `session.filter` to change what players see.

**Lazy providers** fetch one page at a time. With `Region.lazy(true, 200, provider)`, each request tells your provider who is browsing (the viewer UUID), which page to load (starting at zero) and how many entries fit. The provider has 200 ticks to deliver the page.

Return a `CompletionStage<Region.Page>` promptly so the server can keep running while you fetch the data. The page contains the entries and a `hasNext` flag that tells the menu whether another page is available. Do blocking work on a worker using data that is independent of live server objects. Create the items in the main-thread renderer and avoid changing the menu from inside that renderer.

While loading, only that region and its controls freeze. Other regions remain usable. Use `session.refresh(id)` to retry a page or `session.refreshFromStart(id)` when a search changes. A new search clears the old mapping and starts at page zero. Older replies cannot overwrite newer results.

For example, if the search controls are outside the loading region, the player can change the query before the first page arrives.

```mermaid
sequenceDiagram
    participant P as Player
    participant M as Menu
    participant S as Page provider
    P->>M: Search for dogs
    M->>S: Request dogs, page 0
    P->>M: Change search to cats
    M->>S: Request cats, page 0
    S-->>M: Cat results arrive
    M-->>P: Display cats
    S-->>M: Dog results arrive late
    M->>M: Ignore the older response
```

If a request fails or times out, `onFailure` receives the error. An ordinary page turn restores the previous page. An initial load or a new search has no previous results to restore.

For a permanent lazy removal, call `session.removeEntry(address)` on the active session. You can also pass the region ID and an integer index or exact string key. Removal and recovery take effect even if reloading the page fails. See the [Warps pickers](https://github.com/fishingnetstudios/ghe/blob/main/examples/warps/src/main/java/example/warps/interaction/picker/Pickers.java) for both provider styles.
