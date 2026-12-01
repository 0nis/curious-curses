# Curious Curses

A Minecraft fabric mod that adds a collection of curious curses. Become a giant, a bird, a creature of the sea and more.

## Enchantments

The curses can be found in naturally generated structures or as treasure (for example, through fishing). A list:

| Curse               | Max Level | Applies To  | Effect                                                                                    |
|---------------------|-----------|-------------|-------------------------------------------------------------------------------------------|
| Curse of Giantism   | II        | Chestplates | Makes you bigger with longer reach. Level II is almost three blocks tall.                 |
| Curse of Diminution | II        | Chestplates | Makes you smaller with slightly shorter reach. Level II fits through one block gaps.      |
| Curse of the Deep   | I         | Any armor   | A creature of the sea: swim, mine and see well underwater, but crawl and dry out on land. |
| Curse of the Avian  | I         | Chestplates | Become a small bird. Jump in the air to flap, sneak to perch and heal.                    |
| Curse of Pacifism   | I         | Any armor   | Mobs never attack you, but you can't hurt anything either.                                |

## Potions
Every curse also comes as a potion: drinkable, splash, lingering, and as tipped arrows. Milk cures them. Here's how to brew them:

| Potion               | Ingredient           | Base               |
|----------------------|----------------------|--------------------|
| Potion of Giantism   | Bone Meal            | Awkward Potion     |
| Potion of Diminution | Fermented Spider Eye | Potion of Giantism |
| Potion of the Avian  | Feather              | Awkward Potion     |
| Potion of the Deep   | Nautilus Shell       | Awkward Potion     |
| Potion of Pacifism   | Poppy                | Awkward Potion     |


## Configuration

The server config is at `config/curiouscurses.json`. Run `/curiouscurses reload` (operators only) to apply changes without restarting. On multiplayer servers only the server's config is used.

Each curse's enchantment and potion can be turned off separately in the config file. Set its `"enchantment"` or `"potion"` option to `false`, then restart the world to apply the change.

> Turning off an enchantment removes it from any gear that already has it.

> Turning off a potion stops it from being brewed, and makes any potions players already have do nothing. They still exist, and still show up in the creative inventory.

<details>

<summary>Configuration file <em>(click to show)</em></summary>

```json
{
  "configVersion": 1,
  "effectDurationTicks": 40,
  "curseOfGiantism": {
    "enchantment": true,
    "potion": true
  },
  "curseOfDiminution": {
    "enchantment": true,
    "potion": true
  },
  "curseOfPacifism": {
    "enchantment": true,
    "potion": true
  },
  "curseOfTheAvian": {
    "enchantment": true,
    "potion": true,
    "flapVerticalStrength": 0.4,
    "flapHorizontalStrength": 0.4,
    "flapCooldownTicks": 15,
    "hopVerticalStrength": 0.15,
    "hopHorizontalStrength": 0.08,
    "waterLiftVelocity": 0.2,
    "waterWeaknessAmplifier": 1,
    "powderSnowLiftVelocity": 0.1,
    "sneakMode": "perch",
    "perchRegeneration": true,
    "perchRegenerationAmplifier": 0,
    "preventFallDamage": true
  },
  "curseOfTheDeep": {
    "enchantment": true,
    "potion": true,
    "slownessAmplifier": 1,
    "dryOutDamageIntervalTicks": 40,
    "dryOutDamage": 1.0,
    "nightVisionUnderwater": true,
    "tridentDamageMultiplier": 1.5,
    "fishingLuck": 2.0,
    "drownedIgnorePlayers": true,
    "conduitProtection": true
  }
}
```

</details>

## Compatibility

Supports [Enchantment Descriptions](https://modrinth.com/mod/enchantment-descriptions). If it's installed, every curse shows a short description in its tooltip.

## Requirements

- Minecraft 1.21.1 (Fabric)
- Fabric API
- Install on **both client and server**
