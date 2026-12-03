---
description: Mobs can't stand your smell and run away.
---

# ![](../assets/textures/effect/stench.png){ .mc-icon } Curse of the Stench

<div class="infobox">
  <div class="infobox-title">Curse of the Stench</div>
  <div class="infobox-image"><img src="../../assets/textures/item/enchanted_book.png" alt="Enchanted Book"></div>
  <div class="mc-tooltip">
    Enchanted Book<br>
    <span class="curse">Curse of the Stench</span><br>
    <span class="desc">Mobs can't stand your smell and run away.</span>
  </div>
  <table class="infobox-table">
    <tr><th>Max level</th><td>I</td></tr>
    <tr><th>Goes on</th><td>Any armor piece</td></tr>
    <tr><th>Found in</th><td>Structure loot chests, fishing treasure</td></tr>
    <tr><th>Potion</th><td><img class="mc-item" src="../../assets/textures/potion/potion_stench.png" alt=""> <a href="#potion">Potion of the Stench</a></td></tr>
    <tr><th>Can't combine with</th><td><a href="../allure/">Curse of Allure</a></td></tr>
    <tr><th>ID</th><td><code>curiouscurses:curse_of_the_stench</code></td></tr>
  </table>
</div>

Phew! You smell so bad that mobs run away from you.

## What it does

- :material-run-fast: Mobs within 10 blocks run away from you.
- :material-skull: Hostile mobs ignore the smell by default. Turn on `hostileMobsFlee` in the config to make them flee too, and leave you alone.

## Potion

The Potion of the Stench gives you the same curse for a while. Drink milk to get rid of it early.

<div class="brew" data-input="awkward" data-ingredient="rotten_flesh" data-output="stench"></div>

## Settings

Everything about this curse can be changed in the `curseOfTheStench` section of the [config file](../config.md), including turning the enchantment or the potion off.
