---
navigation:
  title: "Pressure Chamber"
  icon: "pneumaticcraft:pressure_chamber_wall"
  parent: pneumaticcraft:manufacturing.md
item_ids:
  - pneumaticcraft:pressure_chamber_wall
  - pneumaticcraft:pressure_chamber_glass
  - pneumaticcraft:pressure_chamber_interface
  - pneumaticcraft:pressure_chamber_valve
  - pneumaticcraft:unassembled_reinforced_pressure_chamber_valve
---

# Pressure Chamber

The *Pressure Chamber* is a multi-block structure used to compress various materials into other materials. Due to its large air storage capacity, it can also serve as a useful "battery".

The following rules for multiblock construction apply:
- The overall multiblock must be a hollow 3x3x3, 4x4x4 or 5x5x5 structure.
- The *edges* and *corners* must be either [Pressure Chamber Walls or Pressure Chamber Glass](pressure_chamber.md#wall-and-glass).
- The *faces* must be either *Pressure Chamber Walls*, *Pressure Chamber Glass*, *Pressure Chamber Valves* or [Pressure Chamber Interfaces](pressure_chamber.md#interfaces).
- At least one *Pressure Chamber Valve* is required.
- At least two *Pressure Chamber Interfaces* are recommended (one should face in, one should face out).

## Examples

A possible 3x3x3 pressure chamber with 1 *valve* and 2 *interfaces*:

<GameScene zoom="2" interactive={true} >
  <ImportStructure src="pressure_chamber_3x3.nbt" />
</GameScene>

A possible 4x4x4 pressure chamber with 1 *valve* and 2 *interfaces*:

<GameScene zoom="2" interactive={true} >
<ImportStructure src="pressure_chamber_4x4.nbt" />
</GameScene>

A possible 5x5x5 pressure chamber with 2 *valves* and 2 *interfaces*:

<GameScene zoom="2" interactive={true} >
<ImportStructure src="pressure_chamber_5x5.nbt" />
</GameScene>

## Tips

- When compressing Iron, compress Block of Iron, since it will use only 1/9th of the air to move items in & out of the chamber.
- If you need to pressurize a large chamber quickly, extra valves can be helpful (assuming you have sufficient compressors to produce the necessary air).

## Wall and Glass

Pressure Chamber Walls and Glass comprise the general structure of the Pressure Chamber. They can be used anywhere in the structure.

<Recipe id="pneumaticcraft:pressure_chamber_wall" />
<Recipe id="pneumaticcraft:pressure_chamber_glass" />

## Interfaces

The *Pressure Chamber Interface* is used to automate the insertion and extraction of items to the *Pressure Chamber*. Items *must* be piped in via Hoppers or other mod piping systems, including this mod's [Logistics](../logistics.md) system. You need at least two interfaces: 
* one with the <Color id="blue">blue side</Color> facing out (the *input interface*)
* one with the <Color id="gold">orange side</Color> facing out (the *output interface*)

Interfaces must be placed on a *face* of the Pressure Chamber, not an *edge* or *corner*.

Input-mode Interfaces only accept items which are ingredients for a Pressure Chamber recipe.  Output-mode Interfaces will (by default) only export crafted items, but there is a button in the GUI to allow export of *all* items if you need to.

*Note that this behavior has changed since 1.12.2 days and is much more user-friendly now.*

Output mode Interfaces will auto-eject items into an adjacent inventory; this may or may not include other mods' pipes, depending on whether they look like an inventory to the interface.

It costs 1000mL of [air](../base_concepts/pressure.md) per item transferred. This means, to transfer a full stack, the *Interface* needs 64000mL (4 bar for a basic 3x3x3 chamber). If the Interface seems to get 'stuck', it's just waiting for more pressure to build up.

<Recipe id="pneumaticcraft:pressure_chamber_interface" />

## Valves

The Pressure Chamber Valve is responsible for supplying pressure to the entire structure. Its external face must be connected to a pressure network, or it will leak air! A Pressure Chamber can have multiple valves, which may be useful more pressurizing the chamber more quickly. When multiple valves are present, the valve with the largest X/Y/Z block coordinates is considered the *master valve* (this block entity stores the air, and handles crafting logic).

Valves must be placed on a *face* of the Pressure Chamber, not an *edge* or *corner*.

<Recipe id="pneumaticcraft:pressure_chamber_valve_x1" />
<Recipe id="pneumaticcraft:pressure_chamber_valve_x4" />
<Recipe id="pneumaticcraft:pressure_chamber_valve" />

## Reinforced Pressure Chamber Valve

The *Reinforced Pressure Chamber Valve* is an advanced block which can be used to upgrade the maximum air pressure in the Pressure Chamber from the default 5 bar to 20 bar. This allows the Pressure Chamber to store 4 times the air, and possibly unlocks new recipes (by default all Pressure Chamber recipes require a max of 5 bar, but modpacks may change this).

Note that you don't need to upgrade any interfaces, walls, or glass; you just need to replace all the valves in your Pressure Chamber.

<Recipe id="pneumaticcraft:unassembled_reinforced_pressure_chamber_valve" />
<Recipe id="pneumaticcraft:assembly/reinforced_pressure_chamber_valve" />