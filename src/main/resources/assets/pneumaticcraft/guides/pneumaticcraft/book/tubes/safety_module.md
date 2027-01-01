---
navigation:
  title: "Safety Module"
  icon: "pneumaticcraft:safety_tube_module"
  parent: pneumaticcraft:tubes/tube_modules.md
item_ids:
  - pneumaticcraft:safety_tube_module
---

# Safety Module

<ItemImage id="pneumaticcraft:safety_tube_module" scale="4" />

This tube module is used to limit the [pressure](../base_concepts/pressure.md) in a tube to a certain value, preventing *explosions*; any excess pressure will be dispersed into the atmosphere, which means *energy loss*. Therefore, this module is best used in conjunction with the [Pressure Gauge Module](./pressure_gauge_module.md), which can emit redstone to turn compressors off.

The default threshold level of the Safety Module is 0.1 bar below the tube's danger level:
- 4.9 bar for basic Pressure Tubes
- 19.9 bar for Advanced Pressure Tubes


When you apply a <ItemImage id="pneumaticcraft:module_expansion_card" /> [Module Expansion Card](./module_expansion_card.md) to the Safety Module, the module gains a GUI (right-click) providing far more control over the threshold level. You can set a precise threshold in the GUI, or with the **Advanced Config** checkbox, configure interpolated threshold levels based on the signal. This functions very much like the [Pressure Gauge GUI](./pressure_gauge_module.md), but in reverse.

## Crafting

<Recipe id="pneumaticcraft:safety_tube_module" />

