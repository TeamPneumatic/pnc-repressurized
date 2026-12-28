---
navigation:
  title: "Entity Attack Widget"
  parent: pneumaticcraft:widget_interact.md
---

# Entity Attack Widget

![](attack_piece.png)
*I'll be back*

The [Drone](../tools/drone.md) will attack living entities within the area.

Keep in mind that any [Area](./area.md) widgets connected to this widget must have an area type of *Box*; this is the only supported shape. It's possible to create different shapes though, by using multiple Area widgets on either whitelist (right) or blacklist (left) side.

## Filtering Entities

You can specify which creatures may be attacked by using [Text](./text.md) widgets as an [Entity Filter](../base_concepts/entity_filter.md). E.g. if you want the Drone to attack all players, connect a Text widget to the *right* of the Entity Attack widget containing <Color id="dark_red">@player</Color>.

Conversely, if you want the Drone to attack everything *except* players, put that Text widget on the *left*. If you don't want to be attacked yourself, connect up a *Text* widget on the *left* containing your player name, in quotes.

## Melee Attacks

[Drones](../tools/drone.md) will automatically equip and use any melee weapon <ItemImage id="minecraft:diamond_sword" /> in their inventory to attack. If a Drone has multiple weapons in its inventory, it will equip the most damaging one.

You can use an [Inventory Import](./inventory_import.md) widget to provide the Drone with a weapon, which is strongly recommended - its unarmed melee attack is very weak.

## Ranged Attacks

<ItemImage id="pneumaticcraft:minigun_upgrade" scale="2"/>

Insert a [Minigun Upgrade](../base_concepts/upgrades.md#minigun) into the [Drone](../tools/drone.md) to give it a [Minigun](../tools/minigun.md). When provided with [Minigun Ammo](../tools/minigun_ammo.md) (again, using an [Inventory Import](./inventory_import.md) widget), the *Drone* will use this Minigun for ranged attacks.

The default range is 16 blocks, which can be upgraded by inserting up to 16 [Range Upgrades](../base_concepts/upgrades.md#range), for a maximum range of 32 blocks.

<ItemImage id="pneumaticcraft:micromissiles" scale="2"/>

Drones also know how to fire [Micromissiles](../tools/micromissiles.md): if the Drone is holding a Micromissile when this widget executes, it will fire a missile at its current target. Any connected [entity filter](../base_concepts/entity_filter.md) is copied into the Micromissile's own entity filter by the drone.
