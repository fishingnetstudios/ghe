# Fireworks, horns and discs

Copy one block under your plugin's item key. Keep the indentation shown and match your plugin's [naming and reload instructions](../items.md). Menu icons may only show the item's appearance.

## Firework star

Make a star with a red ball effect. A star takes a single `effect`.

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

Choose the Sing instrument for this horn. Use an instrument ID rather than a sound event.

```yaml
material: minecraft:goat_horn
meta:
  instrument:
    key: minecraft:sing_goat_horn
```

[Field reference](https://fishingnetstudios.github.io/ghe/schemas/instrument-config/) · [Instruments](https://jd.papermc.io/paper/1.21.4/org/bukkit/MusicInstrument.html)

## Music disc

Choose the Blocks jukebox entry and hide its tooltip line. This field takes a song ID.

```yaml
material: minecraft:music_disc_cat
meta:
  jukebox-playable:
    song: minecraft:blocks
    show-in-tooltip: false
```

[Field reference](https://fishingnetstudios.github.io/ghe/schemas/jukebox-playable-config/) · [Jukebox songs](https://jd.papermc.io/paper/1.21.4/org/bukkit/JukeboxSong.html)

[All item recipes](../items.md) · [Troubleshoot an edit](../troubleshooting.md)
