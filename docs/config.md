---
description: Every setting in Curious Curses, and how to change them.
---

# Configuration

Almost everything in Curious Curses can be changed: how big giants get, how high birds flap, how long mermaids can stay on land, and more.

## Where to change it

|                               | Where               | How                                                                                                                                                           |
| ----------------------------- | ------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| :material-file-document-edit: | **The config file** | `config/curiouscurses.json5` in your Minecraft folder, or in the server's folder. Every setting has a comment explaining what it does.                        |
| :material-monitor:            | **In-game**         | With [Mod Menu](https://modrinth.com/mod/modmenu) and [Cloth Config](https://modrinth.com/mod/cloth-config) installed: **Mods → Curious Curses → Configure**. |

After editing the file, run `/curiouscurses reload` (operators only) to apply the changes without restarting.

## Servers and LAN worlds

Only the config of whoever runs the world counts: the server, the LAN host, or you in singleplayer.

A few settings only change what **you** see, so every player picks those in their own config, also on a server:

| Setting            | Curse | What it changes on your screen                                           |
| ------------------ | ----- | ------------------------------------------------------------------------ |
| `parrotSkin`       | Avian | Whether parrot players are made from their skin, or normal parrot colors |
| `parrotFace`       | Avian | Parrot eyes and a beak, or the player's own stretched face               |
| `swimAnimation`    | Deep  | Whether players with a tail swim with a mermaid animation                |
| `firstPersonLeash` | Pet   | Whether you see your own leash in first person                           |

When you open the in-game config on someone else's world, it only shows these. Everything else has to be changed in the server's config file, or by the LAN host.

## Turning curses off

Each curse's enchantment and potion can be turned off separately. Set its `"enchantment"` or `"potion"` option to `false`, then restart the world.

- **Turning off an enchantment** removes it from the game, and from any gear that already has it.
- **Turning off a potion** removes its brewing recipes, and makes potions players already have do nothing. They still exist, and still show up in the creative inventory.

## Changing potion recipes

Each potion's `"recipes"` option lists how it's brewed, as `"base potion + ingredient"`:

```json5
"recipes": ["minecraft:awkward + minecraft:bone_meal"]
```

- **More ways to brew it:** add more lines, like `["minecraft:awkward + minecraft:bone_meal", "minecraft:thick + minecraft:bone_meal"]`.
- **Potions and items use their IDs.** Vanilla ones start with `minecraft:`, which you can also leave out. Curious Curses potions start with `curiouscurses:`, like `curiouscurses:giantism`. Press F3+H in-game to see item IDs in tooltips.
- **Redstone and glowstone** recipes for the longer and level II versions are added automatically.
- **Brewed from another curse potion,** like Diminution from Giantism? Then the longer and level II versions turn into each other too. If that other potion is turned off, it's brewed from an Awkward Potion instead.

Restart the world after changing recipes. A recipe with a typo is skipped, and the log says why.

On a server, players automatically get the server's recipes when they join, so the brewing stand works the same for everyone.

## Levels

Settings in square brackets, like `"scale": [0.33, 0.66]`, have one value per level. The first value is for level I, the second for level II. Higher levels use the last value.

## The full config file

This is the file the mod creates the first time it starts. [:material-download: Download it](assets/curiouscurses.json5){ download="curiouscurses.json5" }

```json5
--8<-- "assets/curiouscurses.json5"
```
