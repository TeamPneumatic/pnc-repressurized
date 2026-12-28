---
navigation:
  title: "Guard Drone"
  icon: "pneumaticcraft:guard_drone"
  parent: pneumaticcraft:tools.md
item_ids:
  - pneumaticcraft:guard_drone
---

# Guard Drone

<GameScene zoom={4}>
  <Entity id="pneumaticcraft:guard_drone" y={-0.3} />
</GameScene>

A *Guard Drone* is a specialized non-programmable type of [Drone](./drone.md) which should be deployed against any inventory block. It will import one item to use as a weapon and attack any in-range mobs with it.

## Automatic Charging

As with all types of Drone, these drones require [pressure](../base_concepts/pressure.md) to operate, and will automatically seek out [a Charging Station with a Dispenser Upgrade](./drone.md#automatic-charging) if low on air.

## Range

The Guard Drone will target any hostile mobs (using a hardcoded `@mob` [Entity Filter](../base_concepts/entity_filter.md)) within 16 blocks horizontally of its deployment position, 8 blocks up, and 5 blocks down.

The reason for the smaller vertical range is to minimize detection of mobs in caves deep below and teleporting to them, which would waste air and leave you wondering what's happened to your Drone...

## Weapon

The Guard Drone does not care what is in its own inventory, so take care that you a put a useful melee weapon in there. If & when the weapon breaks and there are no replacements in the weapon inventory that you placed, the drone will continue to fight unarmed, which is very ineffective.

## Ranged Combat

The drone may alternatively be equipped with a [Minigun Upgrade](../base_concepts/upgrades.md#minigun-upgrade) <ItemImage id="pneumaticcraft:minigun_upgrade" />, in which case you should instead add [Minigun Ammo](./minigun_ammo.md) to the inventory. The drone will also fire [Micromissiles](../tools/micromissiles.md) if it is carrying them.

## Crafting

<Recipe id="pneumaticcraft:guard_drone" />

