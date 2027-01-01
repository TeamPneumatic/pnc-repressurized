---
navigation:
  title: "Drone"
  icon: "pneumaticcraft:drone"
  parent: pneumaticcraft:tools.md
item_ids:
  - pneumaticcraft:drone
---

# Drone

<GameScene zoom={4}>
  <Entity id="pneumaticcraft:drone" y={-0.3} />
</GameScene>

Drones are powerful programmable flying robots, which can be used for all sorts of automation. They need programming before they'll do anything; for this you'll also need a [Programmer](../programming/programmer.md) and some [Puzzle Pieces](../programming/puzzle_pieces.md).

When you place down a programmed and [pressurized](../base_concepts/pressure.md) Drone, it'll perform its programmed tasks.

## Automatic Charging

Drones are smart: when they're low on air, they'll stop their main program and search for a [Charging Station](../machines/charging_station.md) that has a [Dispenser Upgrade](../base_concepts/upgrades.md#dispenser-upgrade) and at least 1 bar of pressure, closer than 80 blocks away (this distance can be changed: see 'max_drone_charging_station_search_range' in mod config).

When found, the Drone will go to this Charging Station and will sit charging until the station can't supply any more air. After that, the Drone will resume its main program.

On a multiplayer server you might want to only allow your Drones to charge on your Charging Station(s). You can make your Charging Station private by covering it by a [Security Station](../machines/security_station.md).  Now only the Drones placed by players who are whitelisted in your Security Station will be allowed to charge.

When the Drone's air runs out, its propellers will stop, and it will fall straight to the ground. Beware: drones can take fall damage! A destroyed Drone will drop itself in item form.

You can dye a Drone by crafting it with a piece of dye. You can also dye a Drone in-world, by *right-clicking* it with a piece of dye. This coloring is just cosmetic but can help to distinguish drones at a glance.

## Debugging

Hmm, why does that Drone act like it does? Why doesn't it do anything at all? You can debug your program by using a [Pneumatic Helmet](../armor/pneumatic_helmet.md), with [Dispenser](../base_concepts/upgrades.md#dispenser-upgrade) and [Entity Tracker](../base_concepts/upgrades.md#entity-tracker-upgrade) Upgrades installed. With the Drone targeted and the Entity Tracker active, press the **[<KeyBind id="key.pneumaticcraft.helmet.debugging.drone" />]** key. Then, opening the *Drone Debugger* page in the Pneumatic Armor GUI will show that drone's program, including the current widget and any errors.

There are a couple of other little tricks to be aware of:
- Right-clicking a Drone with a [GPS Tool](./gps_tool.md) makes it go to the GPS Tool's stored block position, which could be useful to test Drone pathing.
- Hacking a Drone (using the [Security Upgrade](../base_concepts/upgrades.md#security-upgrade) in the Pneumatic Helmet) makes it suspend its program and come to you, which could be useful if its program has left it in a hard-to-reach spot. 
  - Hacking it again will resume the program.

## Changing Dimensions

By default, drones cannot change dimension, e.g. by going through a Nether portal. This is because drone programs use block coordinates which would not normally make sense in a different dimension. However, by including a [Condition: Dimension](../programming/condition_dimension.md) widget in your program, drones gain the ability to switch dimension.

It's important to note that you still need to write your program to support multiple dimensions, i.e. sections of your program which branch off the dimension widget must be aware of the dimension they run in, and use the right coordinate space.

## Crafting

<Recipe id="pneumaticcraft:drone" />

