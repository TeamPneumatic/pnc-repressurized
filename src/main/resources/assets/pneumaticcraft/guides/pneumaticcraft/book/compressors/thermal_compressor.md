---
navigation:
  title: "Thermal Compressor"
  icon: "pneumaticcraft:thermal_compressor"
  parent: pneumaticcraft:compressors.md
item_ids:
  - pneumaticcraft:thermal_compressor
---

# Thermal Compressor

<ItemImage id="pneumaticcraft:thermal_compressor" scale="4"/>

The *Thermal Compressor* is a simple compressor which uses the [temperature](../base_concepts/heat.md) differential on opposite (horizontal) sides to produce [compressed air](../base_concepts/pressure.md). The greater the temperature gradient, the more air that is produced.

**Note**: trying to run this compressor purely from a [Vortex Tube](../machines/vortex_tube.md) won't work; you will get a net pressure loss.

![](thermal_compressor.png)
*A Thermal Compressor using Lava and Packed Ice to provide a temperature gradient*

TODO: gamescene

The Thermal Compressor's North-South and East-West faces are thermally connected to another, but there's no cross-connection between N-S or E-W, so you can have two independent temperature gradients on one compressor.  Heat will equalize across the connections, so some effort will be required to maintain a useful temperature differential.

## Applications

While this may seem like a niche compressor, there are a few situations where the Thermal Compressor may be of use:

* To utilize waste heat (or cold!) from *one* side of a [Vortex Tube](../machines/vortex_tube.md)
  * Normally you will only be using the hot or cold side of a Vortex Tube, and venting the other side via a [Heat Sink](../machines/heat_sink.md). 
  * However, the Thermal Compressor offers the opportunity to reclaim some of this waste heat or cold as air pressure.
* To utilize the waste heat from advanced compressors such as the [Advanced Air Compressor](./advanced_air_compressor.md).
  * Normally you would dump this heat into the atmosphere using one or more [Heat Sinks](../machines/heat_sink.md), but with the Thermal Compressor, it's also possible to reclaim some of this waste heat as pressure.
* If you have the means to obtain large quantities of naturally hot or cold substances, e.g. [lava, or blocks from other mods](../base_concepts/heat_sources.md), you may be able to use them to generate some pressure.
  * You will likely also need to be able to automate the placement and removal of heat sources and spent sources
  * [Drones](../tools/drone.md) can do this, as can many other modded solutions.
* It is the only early (pre [Printed Circuit Boards](../components/pcb.md)) way of getting pressures above 5 bar, which is desirable for charging items up to 10 bar

## Redstone Control

This compressor can be controlled by a <Color id="red">redstone signal</Color>; if disabled, pressure generation stops, and the thermal resistance between the North-South and East-West faces greatly increases (a tiny amount of heat will still leak across, but far less than when the compressor is running). This can be useful to store up energy as a heat differential when pressure is not needed, e.g. when your tube network is fully pressurized.

## Crafting

<Recipe id="pneumaticcraft:thermal_compressor" />

