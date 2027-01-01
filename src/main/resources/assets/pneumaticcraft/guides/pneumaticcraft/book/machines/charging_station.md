---
navigation:
  title: "Charging Station"
  icon: "pneumaticcraft:charging_station"
  parent: pneumaticcraft:machines.md
item_ids:
  - pneumaticcraft:charging_station
---

# Charging Station

<ItemImage id="pneumaticcraft:charging_station" scale="4"/>

The *Charging Station* is a machine in which [pneumatic items](../base_concepts/pressure.md) can be charged (or discharged). The interaction between the *Charging Station* and pneumatic items is the same as for the interaction between tubes/machines: differences in pressures will be equalized. This means that you'll need a well-pressurized *Charging Station* to charge items fully.

Most charged items have a maximum pressure of 10 bar. Don't worry about explosions though; items will not explode due to overcharging, but simply stop charging beyond 10 bar.

The Charging Station can be camouflaged with a [Camouflage Applicator](../tools/camo_applicator.md).

## Charge Pad

You can turn the *Charging Station* into a *Charge Pad* by inserting a [Dispenser Upgrade](../base_concepts/upgrades.md#dispenser). This will (de)pressurize:
- items lying on the ground on top of the Charging Station
- items carried by players standing on the Charging Station
- all types of [Drone](../tools/drone.md) which are directly above the Charging Station

## Upgrade Management

The *Charging Station* also functions as a management system for items which accept [upgrades](../base_concepts/upgrades.md). To upgrade an item, put it in the *Charging Station* as usual, and click the *up-arrow* button just above the item slot. This opens a new GUI where upgrades can be inserted; every applicable upgrade for the item in question is documented in a GUI side tab.

## Chargeable Items

- [Air Canister](../components/air_canister.md)
- [Pneumatic Wrench](../tools/pneumatic_wrench.md)
- [Logistics Configurator](../logistics/logistics_configurator.md)
- [Camo Applicator](../tools/camo_applicator.md)
- [Vortex Cannon](../tools/vortex_cannon.md)
- [Minigun](../tools/minigun.md)
- [Manometer](../tools/manometer.md)
- [Pneumatic Helmet](../armor/pneumatic_helmet.md)
- [Pneumatic Chestplate](../armor/pneumatic_chestplate.md)
- [Pneumatic Leggings](../armor/pneumatic_leggings.md)
- [Pneumatic Boots](../armor/pneumatic_boots.md)
- [Drones](../tools/drone.md)
- [Collector Drones](../tools/collector_drone.md)
- [Guard Drones](../tools/guard_drone.md)
- [Harvesting Drones](../tools/harvesting_drone.md)
- [Logistics Drones](../logistics/logistics_drone.md)

## Crafting

<Recipe id="pneumaticcraft:charging_station" />
