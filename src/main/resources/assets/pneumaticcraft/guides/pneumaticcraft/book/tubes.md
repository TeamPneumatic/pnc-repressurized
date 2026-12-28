---
navigation:
  title: "Tubes & Modules"
  icon: "pneumaticcraft:pressure_tube"
  position: 2
  max_depth: 2
---

# Pressure Tubes

Pressure Tubes are the primary device in <Color id="pneumaticcraft:title">PneumaticCraft: Repressurized</Color> for transporting compressed air between compressors and machines.

Unconnected tubes will leak air! However, the sides of a tube can be toggled open or shut by right-clicking with a [Pneumatic Wrench](tools/pneumatic_wrench.md). Wrenches from other mods may also work.

Pressure Tubes can be fitted with [Tube Modules](tubes/tube_modules.md), attachable components which add various types of functionality to the tube. See the individual pages for each module for more information.

Pressure Tubes can be concealed with a [Camouflage Applicator](tools/camo_applicator.md).

There are three [tiers](base_concepts/pressure_tiers.md) of tube:

|   | Tier | Max Pressure | Capacity |
| ------------- | ----- |------------- | --------|
| <ItemImage id="pneumaticcraft:pressure_tube" /> Basic| 1 | 5 bar  | 1000mL         |
| <ItemImage id="pneumaticcraft:reinforced_pressure_tube" /> Reinforced | 1.5 | 10 bar  | 1000mL         |
| <ItemImage id="pneumaticcraft:advanced_pressure_tube" /> Advanced| 2 | 20 bar| 4000mL|

## Example
Pressure tubes connecting an [Air Compressor](compressors/air_compressor.md) and a [Charging Station](machines/charging_station.md), with a [Pressure Gauge Module](tubes/pressure_gauge_module.md) attached:
<GameScene zoom="4" interactive={true}>
<ImportStructure src="tubes/tubes.nbt" />
</GameScene>

## Crafting

<Recipe id="pneumaticcraft:pressure_tube" />

<Recipe id="pneumaticcraft:thermo_plant/reinforced_pressure_tube" />

### Crafting Advanced Pressure Tubes

Note that the following two recipes can be chained: if you use a <ItemImage id="pneumaticcraft:assembly_program_drill_laser" /> `Assembly Program: Drill & Laser` program in the Assembly Controller, you can craft a Compressed Iron Block directly into an Advanced Pressure Tube.

<Recipe id="pneumaticcraft:assembly/pressure_chamber_valve" />
<Recipe id="pneumaticcraft:assembly/advanced_pressure_tube" />
