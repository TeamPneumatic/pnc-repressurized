---
navigation:
  title: "Thermostat Module"
  icon: "pneumaticcraft:thermostat_module"
  parent: pneumaticcraft:tubes/tube_modules.md
item_ids:
  - pneumaticcraft:thermostat_module
---

# Thermostat Module

<ItemImage id="pneumaticcraft:thermostat_module" scale="4" />

This tube module measures the temperature of the block it's facing and provides a redstone signal on the configured channel (use a [Redstone Module](./redstone_module.md) in output mode to emit the signal) if the temperature is higher than the set threshold.

Applying a <ItemImage id="pneumaticcraft:module_expansion_card" /> [Module Expansion Card](./module_expansion_card.md) to the Thermostat Module unlocks the advanced GUI to provide much more control over <Color id="red">redstone signal</Color> emission. By default, you can provide a threshold level: the signal will be off below that level and fully on above it (or vice versa). If you select the **Advanced Config** toggle in the GUI, you gain even more control (see below).

<FloatingImage src="thermostat_gui.png" align="left" />
In this GUI, the module has been configured to emit 0 redstone if the temperature is 0°C or below, 15 redstone if the temperature is 1000°C or above, and to interpolate the redstone level for temperatures between those extremes.

<br clear="all" />

## Crafting

<Recipe id="pneumaticcraft:thermostat_module" />

