---
navigation:
  title: "Pressure Gauge Module"
  icon: "pneumaticcraft:pressure_gauge_module"
  parent: pneumaticcraft:tubes/tube_modules.md
item_ids:
  - pneumaticcraft:pressure_gauge_module
---

# Pressure Gauge Module

<ItemImage id="pneumaticcraft:pressure_gauge_module" scale="4" />

This tube module shows the [pressure](../base_concepts/pressure.md) currently in the tube it's attached to. It also emits a (directional) <Color id="red">redstone signal</Color> of which the strength equals:

<Color id="green">  strength = 2 x pressure</Color>

E.g. a pressure of 3.5 bar results in a redstone signal level of 7.

Applying a <ItemImage id="pneumaticcraft:module_expansion_card" /> [Module Expansion Card](./module_expansion_card.md) to the Pressure Gauge Module unlocks a GUI (right-click) to provide much more control over <Color id="red">redstone signal</Color> emission. By default, you can provide a threshold level: the signal will be off below that level and fully on above it (or vice versa). If you select the **Advanced Config** toggle in the GUI, you gain even more control (see over).

![](pressure_gauge_gui.png)
&lt;10 bar = 0 redstone, &gt;20 bar = 15 redstone, 10-20 bar = interpolate (e.g. 12 bar = 3 redstone)

## Crafting

<Recipe id="pneumaticcraft:pressure_gauge_module" />

