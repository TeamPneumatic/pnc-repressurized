---
navigation:
  title: "Suicide Widget"
  parent: pneumaticcraft:widget_flow.md
---

# Suicide Widget

![](suicide_piece.png)
*That's all, folks*

The [Drone](../tools/drone.md) will immediately turn into its item form, dropping as an item entity on the ground. Program execution is, of course, instantly terminated.

It can be useful to move the drone to above a Hopper before doing this, in the case where you want to collect the Drone item into an inventory.

When executed by a [Programmable Controller](programmable_controller.md), this piece causes the Drone (or Network API) item to be ejected from the Programmable Controller's drone slot, and dropped as an item in-world.
