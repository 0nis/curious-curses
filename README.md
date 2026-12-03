# Curious Curses

A Minecraft fabric mod that adds a collection of curious curses. Become a giant, a bird, a creature of the sea and more.

## Enchantments

The curses can be found in naturally generated structures or as treasure (for example, through fishing). A list:

| Curse               | Max Level | Applies To  | Effect                                                                                    |
|---------------------|-----------|-------------|-------------------------------------------------------------------------------------------|
| Curse of Giantism   | II        | Any armor   | Makes you bigger with longer reach. Level II is almost three blocks tall.                 |
| Curse of Diminution | II        | Any armor   | Makes you smaller with slightly shorter reach. Level II fits through one block gaps.      |
| Curse of the Deep   | I         | Any armor   | A creature of the sea: swim, mine and see well underwater, but crawl and dry out on land. |
| Curse of the Avian  | I         | Any armor   | Become a small bird. Jump in the air to flap, sneak to perch and heal.                    |
| Curse of Pacifism   | I         | Any armor   | Mobs never attack you, but you can't hurt anything either.                                |
| Curse of the Mount  | I         | Any armor   | Other players can ride you like a horse.                                                  |
| Curse of the Pet    | I         | Any armor   | Other players can put you on a leash, and even tie you to a fence.                        |
| Curse of Allure     | I         | Any armor   | Mobs can't resist you: they come over and stay close, staring at you.                     |
| Curse of the Stench | I         | Any armor   | Mobs can't stand your smell and run away from you.                                        |

## Potions
Every curse also comes as a potion: drinkable, splash, lingering, and as tipped arrows. Milk cures them. Here's how to brew them:

| Potion               | Ingredient           | Base               |
|----------------------|----------------------|--------------------|
| Potion of Giantism   | Bone Meal            | Awkward Potion     |
| Potion of Diminution | Fermented Spider Eye | Potion of Giantism |
| Potion of the Avian  | Feather              | Awkward Potion     |
| Potion of the Deep   | Nautilus Shell       | Awkward Potion     |
| Potion of Pacifism   | Poppy                | Awkward Potion     |
| Potion of the Mount  | Hay Bale             | Awkward Potion     |
| Potion of the Pet    | Lead                 | Awkward Potion     |
| Potion of Allure     | Honey Bottle         | Awkward Potion     |
| Potion of the Stench | Rotten Flesh         | Awkward Potion     |

## Configuration

The server config is at `config/curiouscurses.json5`. With [Mod Menu](https://modrinth.com/mod/modmenu) and [Cloth Config](https://modrinth.com/mod/cloth-config) installed, you can also change these in-game!

Run `/curiouscurses reload` (operators only) to apply changes without restarting. 

Each curse's enchantment and potion can be turned off separately in the config file. Set its `"enchantment"` or `"potion"` option to `false`, then restart the world to apply the change.

> Turning off an enchantment removes it from any gear that already has it.

> Turning off a potion stops it from being brewed, and makes any potions players already have do nothing. They still exist, and still show up in the creative inventory.

<details>

<summary>Configuration file <em>(click to show)</em></summary>

```json5
// Curious Curses config. Lines starting with // are comments.
// Only the server's config is used. In singleplayer, that's this file!
// Apply changes in-game with /curiouscurses reload (operators only).
{
  // DO NOT CHANGE THIS!
  "configVersion": 1,
  // How long (in ticks) the effects that curses keep refreshing last. 20 ticks = 1 second.
  "effectDurationTicks": 40,

  "curseOfAllure": {
    // Set to false to remove this enchantment from the game.
    // Restart the world after changing this.
    "enchantment": true,
    // Set to false to remove this potion's brewing recipes and make it do nothing.
    // Restart the world after changing this.
    "potion": true,
    // How far away (in blocks) mobs notice you and come over.
    "range": 16.0,
    // How fast mobs walk to you. 1.0 = their normal walking speed.
    "speed": 1.0,
    // How close (in blocks) mobs come before they stop and stare at you.
    "stopDistance": 2.5
  },

  "curseOfTheAvian": {
    // Set to false to remove this enchantment from the game.
    // Restart the world after changing this.
    "enchantment": true,
    // Set to false to remove this potion's brewing recipes and make it do nothing.
    // Restart the world after changing this.
    "potion": true,
    // Whether you turn into a parrot. Everyone sees it, also with the potion.
    "parrotForm": true,
    // Whether parrot players are made from their own skin. If false, they're normal parrots in a random color.
    // This only changes what you see. Other players see what they picked in their own config.
    "parrotSkin": true,
    // What the faces of parrot players look like. Only used when parrotSkin is true.
    // "parrot": parrot eyes and a beak. "skin": the player's own face, stretched to fit.
    // This only changes what you see. Other players see what they picked in their own config.
    "parrotFace": "parrot",
    // How much bigger (+) or smaller (-) you get. 0.33 = 33% bigger, -0.35 = 35% smaller.
    // One value per level (the first is level I). The last value counts for any higher level.
    "scale": [-0.6],
    // Change to how far you can reach blocks, in blocks. Normal reach is 4.5.
    // One value per level (the first is level I). The last value counts for any higher level.
    "blockReach": [-1.5],
    // Change to how far you can reach and hit mobs and players, in blocks. Normal reach is 3.
    // One value per level (the first is level I). The last value counts for any higher level.
    "entityReach": [-0.75],
    // Change to your max health. 2 = one heart. Normal health is 20.
    // One value per level (the first is level I). The last value counts for any higher level.
    "maxHealth": [-8.0],
    // Change to gravity, which makes you fall more slowly. Normal gravity is 0.08.
    // One value per level (the first is level I). The last value counts for any higher level.
    "gravity": [-0.03],
    // Change to walking speed. -0.5 = half as fast.
    // One value per level (the first is level I). The last value counts for any higher level.
    "movementSpeed": [-0.5],
    // Change to how high you can step up without jumping. Normal is 0.6 blocks.
    // One value per level (the first is level I). The last value counts for any higher level.
    "stepHeight": [-0.1],
    // How strongly flapping (jumping in mid-air) pushes you up.
    "flapVerticalStrength": 0.4,
    // How strongly flapping pushes you in the direction you're looking.
    "flapHorizontalStrength": 0.4,
    // Minimum ticks between flaps. 20 ticks = 1 second.
    "flapCooldownTicks": 15,
    // How high you hop when walking on the ground.
    "hopVerticalStrength": 0.15,
    // How far you hop when walking on the ground.
    "hopHorizontalStrength": 0.08,
    // How strongly water pushes you up to the surface.
    "waterLiftVelocity": 0.2,
    // Level of the Weakness you get in water. 0 = Weakness I.
    "waterWeaknessAmplifier": 1,
    // How strongly powder snow pushes you up.
    "powderSnowLiftVelocity": 0.1,
    // What sneaking on the ground does.
    // "perch": stand completely still and heal. "walk": normal slow sneaking, without hopping.
    "sneakMode": "perch",
    // Whether perching gives Regeneration. Only used when sneakMode is "perch".
    "perchRegeneration": true,
    // Level of the Regeneration from perching. 0 = Regeneration I.
    "perchRegenerationAmplifier": 0,
    // Whether you take no fall damage.
    "preventFallDamage": true
  },

  "curseOfTheDeep": {
    // Set to false to remove this enchantment from the game.
    // Restart the world after changing this.
    "enchantment": true,
    // Set to false to remove this potion's brewing recipes and make it do nothing.
    // Restart the world after changing this.
    "potion": true,
    // Whether you get a mermaid tail instead of legs. Everyone sees it, also with the potion.
    "tail": true,
    // The tail's color, as a hex code like "#2A9D8F".
    "tailColor": "#2A9D8F",
    // Whether players with a tail swim with a mermaid animation: arms forward, body moving with the tail.
    // This only changes what you see. Other players see what they picked in their own config.
    "swimAnimation": true,
    // Level of the Slowness you get on land. 0 = Slowness I.
    "slownessAmplifier": 1,
    // Ticks between drying-out damage once you've run out of breath on land. 20 ticks = 1 second.
    // Your breath lasts 15 seconds on land, and refills in water or rain. 0 turns the damage off.
    "dryOutDamageIntervalTicks": 40,
    // Damage from each round of drying out. 1.0 = half a heart.
    "dryOutDamage": 1.0,
    // Whether you get Night Vision underwater.
    "nightVisionUnderwater": true,
    // Trident damage multiplier while you're in water. 1.0 = no bonus.
    "tridentDamageMultiplier": 1.5,
    // Extra luck, like a built-in Luck of the Sea (1 per level). 0 turns it off.
    "fishingLuck": 2.0,
    // Whether drowned leave you alone, unless you attack them.
    "drownedIgnorePlayers": true,
    // Whether an active conduit stops you drying out on land within its range.
    "conduitProtection": true
  },

  "curseOfDiminution": {
    // Set to false to remove this enchantment from the game.
    // Restart the world after changing this.
    "enchantment": true,
    // Set to false to remove this potion's brewing recipes and make it do nothing.
    // Restart the world after changing this.
    "potion": true,
    // How much bigger (+) or smaller (-) you get. 0.33 = 33% bigger, -0.35 = 35% smaller.
    // One value per level (the first is level I). The last value counts for any higher level.
    "scale": [-0.35, -0.45],
    // Change to how far you can reach blocks, in blocks. Normal reach is 4.5.
    // One value per level (the first is level I). The last value counts for any higher level.
    "blockReach": [-1.0, -1.5],
    // Change to how far you can reach and hit mobs and players, in blocks. Normal reach is 3.
    // One value per level (the first is level I). The last value counts for any higher level.
    "entityReach": [-0.5, -0.75]
  },

  "curseOfGiantism": {
    // Set to false to remove this enchantment from the game.
    // Restart the world after changing this.
    "enchantment": true,
    // Set to false to remove this potion's brewing recipes and make it do nothing.
    // Restart the world after changing this.
    "potion": true,
    // How much bigger (+) or smaller (-) you get. 0.33 = 33% bigger, -0.35 = 35% smaller.
    // One value per level (the first is level I). The last value counts for any higher level.
    "scale": [0.33, 0.66],
    // Change to how far you can reach blocks, in blocks. Normal reach is 4.5.
    // One value per level (the first is level I). The last value counts for any higher level.
    "blockReach": [1.5, 3.0],
    // Change to how far you can reach and hit mobs and players, in blocks. Normal reach is 3.
    // One value per level (the first is level I). The last value counts for any higher level.
    "entityReach": [1.0, 2.0]
  },

  "curseOfTheMount": {
    // Set to false to remove this enchantment from the game.
    // Restart the world after changing this.
    "enchantment": true,
    // Set to false to remove this potion's brewing recipes and make it do nothing.
    // Restart the world after changing this.
    "potion": true,
    // Whether your rider steers you with their movement keys. If false, they just sit on you.
    "riderCanSteer": true,
    // Whether you can still move yourself while your rider steers. Your keys and theirs are added together,
    // so you can fight over where to go. If false, only the rider decides.
    "mountCanMove": false,
    // What you press to throw your rider off: "sneak", "jump", "punch" (attack), or "none".
    // Riders can always get off by sneaking themselves.
    "throwOffWith": "sneak",
    // How high a thrown-off rider is launched. 0 = they just drop off.
    "throwOffStrength": 0.5
  },

  "curseOfPacifism": {
    // Set to false to remove this enchantment from the game.
    // Restart the world after changing this.
    "enchantment": true,
    // Set to false to remove this potion's brewing recipes and make it do nothing.
    // Restart the world after changing this.
    "potion": true
  },

  "curseOfThePet": {
    // Set to false to remove this enchantment from the game.
    // Restart the world after changing this.
    "enchantment": true,
    // Set to false to remove this potion's brewing recipes and make it do nothing.
    // Restart the world after changing this.
    "potion": true,
    // Whether you see your own leash in first person, coming up from below your view.
    // This only changes what you see. Other players see what they picked in their own config.
    "firstPersonLeash": true
  },

  "curseOfTheStench": {
    // Set to false to remove this enchantment from the game.
    // Restart the world after changing this.
    "enchantment": true,
    // Set to false to remove this potion's brewing recipes and make it do nothing.
    // Restart the world after changing this.
    "potion": true,
    // How far away (in blocks) mobs smell you and run.
    "range": 10.0,
    // How fast mobs run away. 1.0 = their normal walking speed.
    "fleeSpeed": 1.3,
    // Whether hostile mobs also flee (and won't attack you).
    "hostileMobsFlee": false
  }
}
```

</details>

Note that on multiplayer servers, only the server's config is used!

## Dependencies

- Minecraft 1.21.1 using [Fabric Loader](https://fabricmc.net/)
- [Fabric API](https://modrinth.com/mod/fabric-api)
- [Optional] [Enchantment Descriptions](https://modrinth.com/mod/enchantment-descriptions)
- [Optional] [Mod Menu](https://modrinth.com/mod/modmenu)
- [Optional] [Cloth Config](https://modrinth.com/mod/cloth-config)

> When playing on a multiplayer server, this mod must be installed on both the client and the server.

## Credits

The mermaid tail of Curse of the Deep is based on [Mermod](https://github.com/ThatPreston/Mermod) by ThatPreston. Go check [Mermod](https://github.com/ThatPreston/Mermod) out, I highly recommend it! 

See [CREDITS.md](CREDITS.md) for details.
