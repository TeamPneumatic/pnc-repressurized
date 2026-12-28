---
navigation:
  title: "Condition: Dimension Widget"
  parent: pneumaticcraft:widget_cond.md
---

# Condition: Dimension Widget

![](condition_dimension_piece.png)
*It's a whole new world*

This is a [Condition](./conditions.md) widget.

The *Condition: Dimension* widget allows you to check the drone's current dimension. Presence of this widget in your drone program is *required* to allow programmable drones to change dimensions, e.g. by going through a Nether portal.

You can filter the dimension to be checked for with a [Text](./text.md) widget containing the dimension ID to check for, e.g. *minecraft:overworld* or *minecraft:the_nether*. Text widgets on the right act as a whitelist, text widgets on the left act as a blacklist.

