---
navigation:
  title: "Assembly System"
  icon: "pneumaticcraft:assembly_controller"
  parent: pneumaticcraft:manufacturing.md
item_ids:
  - pneumaticcraft:assembly_controller
  - pneumaticcraft:assembly_platform
  - pneumaticcraft:assembly_io_unit_import
  - pneumaticcraft:assembly_io_unit_export
  - pneumaticcraft:assembly_drill
  - pneumaticcraft:assembly_laser
---

# Assembly System

To be able to craft higher tier materials, you'll need an *Assembly System*; a multiblock collection of Assembly Machines. These machines communicate with each other when they're horizontally adjacent. Only one machine of each type can exist in an Assembly System (except the *Assembly IO Unit*, see below). The assembly line runs on [compressed air](../base_concepts/pressure.md), but you only need to supply air to the Assembly Controller to power the whole system.

## Example Layout

The below layout is just one of many possible valid layouts that you can use:

<GameScene zoom="4" interactive={true} >
  <ImportStructure src="assembly_system.nbt" />
  <DiamondAnnotation pos="5.5 0.5 2.5" color="#0080ff">
  Ingredients are imported from here by the Assembly IO Import Unit
  </DiamondAnnotation>
  <DiamondAnnotation pos="1.5 0.5 2.5" color="#ff8000">
  Resulting items are exported to here by the Assembly IO Export Unit
  </DiamondAnnotation>
  <BlockAnnotation x="3" y="0" z="3">
  Supply compressed air to the Assembly System Controller here
  </BlockAnnotation>
  <BlockAnnotation x="3" y="-1" z="2">
  You can also supply compressed air here
  </BlockAnnotation>
</GameScene>

## Assembly Controller

<ItemImage id="pneumaticcraft:assembly_controller" scale="3" float="left" /> The brain of the Assembly System. It accepts [programs](./assembly_programs.md) which tell it how to control the other Assembly Machines. It requires a minimum of 3.5 bar of pressure to operate.

The Controller's display shows diagnostics information about its status. Open the GUI to see what's happening.
<br clear="all" />

## Assembly IO Units

<ItemImage id="pneumaticcraft:assembly_io_unit_import" scale="3" float="left" /> The *IO Unit* is the connection between inventories and the Assembly Platform. This robot arm can reach diagonally.

The IO Unit can either export finished items, or import items to be used in crafting. Any inventory can be used: vanilla chests or modded inventory blocks.

An Assembly System must include *two* IO Units - one import unit, and one export unit: 
* <Color id="gold">orange</Color> means it's an export unit
* <Color id="blue">blue</Color> means it's an import unit

For an IO Unit to work it needs to be able to reach the Assembly Platform, as well as an inventory to extract or store items, depending on its mode.
<br clear="all" />

## Assembly Platform

<ItemImage id="pneumaticcraft:assembly_platform" scale="3" float="left" /> The Assembly Platform is a worktable for the other Assembly Machines. It is used to hold items in place when drilling/lasering.

The Assembly Platform is best positioned centrally, as all other machines need to access it.
<br clear="all" />

## Assembly Drill

<ItemImage id="pneumaticcraft:assembly_drill" scale="3" float="left" /> The Assembly Drill is one of the Assembly Machines which do the actual work. Its diamond drillhead is able to drill through the toughest materials.

The Assembly Drill can *not* reach diagonally, so it must be located directly adjacent to an Assembly Platform.
<br clear="all" />

## Assembly Laser

<ItemImage id="pneumaticcraft:assembly_laser" scale="3" float="left" /> The Assembly Laser is able to cut through materials, used to slice an item up, or to cut off edges.

Like the Assembly Drill, this machine can *not* reach diagonally.
<br clear="all" />

## Using

To craft items with the Assembly System, put an [Assembly Program](./assembly_programs.md) in the Assembly Controller, and put the required items in the input inventory.

Any items which match a recipe known to the controller and inserted program will be automatically processed.

The Assembly System is rather slow by default, so [Speed Upgrades](../base_concepts/upgrades.md#speed-upgrade) are recommended. Since Speed Upgrades will also increase the air consumption rate, [Volume Upgrades](../base_concepts/upgrades.md#volume-upgrade) may also be a good idea.

## Crafting

<Recipe id="pneumaticcraft:assembly_controller" />

<Recipe id="pneumaticcraft:assembly_platform" />

<Recipe id="pneumaticcraft:assembly_io_unit_import" />

<Recipe id="pneumaticcraft:assembly_io_unit_export" />

<Recipe id="pneumaticcraft:assembly_io_unit_import_from_export" />

<Recipe id="pneumaticcraft:assembly_io_unit_export_from_import" />

<Recipe id="pneumaticcraft:assembly_drill" />

<Recipe id="pneumaticcraft:assembly_laser" />

