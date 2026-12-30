# Fireworks, horns and discs

Choose a recipe and indent the whole example beneath your plugin's item key. Follow the plugin's [naming and reload instructions](../items.md). If the item appears only as a menu icon, you can check its appearance there. To test what it does, you'll need a copy the player can use.

## Firework star

The star stores a single red ball effect under `effect`. If you're configuring a rocket with several bursts, use the `effects` list in the next recipe.

```yaml
material: minecraft:firework_star
meta:
  firework-star:
    effect:
      shape: ball
      colors: ['#FF0000']
```

[Field reference](https://fishingnetstudios.github.io/ghe/schemas/firework-star-config/) · [Shapes](https://jd.papermc.io/paper/1.21.4/org/bukkit/FireworkEffect.Type.html)

## Firework rocket

Launch a green burst that fades to white. Add another entry under `effects` for a second burst.

```yaml
material: minecraft:firework_rocket
meta:
  firework:
    power: 2
    effects:
      - shape: burst
        colors: ['#00FF00']
        fade-colors: ['#FFFFFF']
        trail: true
```

[Field reference](https://fishingnetstudios.github.io/ghe/schemas/firework-effect-config/) · [Shapes](https://jd.papermc.io/paper/1.21.4/org/bukkit/FireworkEffect.Type.html)

## Goat horn

This horn plays the Sing instrument. To change its call, choose a key from the instrument list below. A sound event ID won't work in this field.

```yaml
material: minecraft:goat_horn
meta:
  instrument:
    key: minecraft:sing_goat_horn
```

[Field reference](https://fishingnetstudios.github.io/ghe/schemas/instrument-config/) · [Instruments](https://jd.papermc.io/paper/1.21.4/org/bukkit/MusicInstrument.html)

## Music disc

This example uses the Cat disc as the item, but a jukebox plays Blocks when the player inserts it. The `song` field selects the track, and `show-in-tooltip: false` hides the song title when the player hovers over the disc.

```yaml
material: minecraft:music_disc_cat
meta:
  jukebox-playable:
    song: minecraft:blocks
    show-in-tooltip: false
```

[Field reference](https://fishingnetstudios.github.io/ghe/schemas/jukebox-playable-config/) · [Jukebox songs](https://jd.papermc.io/paper/1.21.4/org/bukkit/JukeboxSong.html)

[All item recipes](../items.md) · [Troubleshoot an edit](../troubleshooting.md)
