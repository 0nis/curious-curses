---
description: Shrink down, but your arms get shorter too.
---

# ![](../assets/textures/effect/diminution.png){ .mc-icon } Curse of Diminution

<div class="infobox">
  <div class="infobox-title">Curse of Diminution</div>
  <div class="infobox-image"><img src="../../assets/textures/item/enchanted_book.png" alt="Enchanted Book"></div>
  <div class="mc-tooltip">
    Enchanted Book<br>
    <span class="curse">Curse of Diminution II</span><br>
    <span class="desc">Shrink down, but your arms get shorter too.</span>
  </div>
  <table class="infobox-table">
    <tr><th>Max level</th><td>II</td></tr>
    <tr><th>Goes on</th><td>Any armor piece</td></tr>
    <tr><th>Found in</th><td>Structure loot chests, fishing treasure</td></tr>
    <tr><th>Potion</th><td><img class="mc-item" src="../../assets/textures/potion/potion_diminution.png" alt=""> <a href="#potion">Potion of Diminution</a></td></tr>
    <tr><th>Can't combine with</th><td><a href="../giantism/">Curse of Giantism</a><br><a href="../avian/">Curse of the Avian</a></td></tr>
    <tr><th>ID</th><td><code>curiouscurses:curse_of_diminution</code></td></tr>
  </table>
</div>

Shrink down to a tiny size. You can squeeze into places nobody else fits, but your arms get shorter too.

## What it does

| Level  | Your height    | Block reach    | Mob reach       |
| ------ | -------------- | -------------- | --------------- |
| Normal | 1.8 blocks     | 4.5 blocks     | 3 blocks        |
| I      | **1.2 blocks** | **3.5 blocks** | **2.5 blocks**  |
| II     | **1 block**    | **3 blocks**   | **2.25 blocks** |

- At level II you fit through one block gaps.

## Potion

The Potion of Diminution gives you the same curse for a while. Drink milk to get rid of it early.

<div class="brew" data-input="giantism" data-ingredient="fermented_spider_eye" data-output="diminution" data-strong></div>

!!! tip "Brewing it"
The Potion of Diminution is the Potion of Giantism turned around, just like Slowness comes from Swiftness. If Giantism is turned off in the config, brew it from an Awkward Potion instead.

## Settings

Everything about this curse can be changed in the `curseOfDiminution` section of the [config file](../config.md), including turning the enchantment or the potion off.
