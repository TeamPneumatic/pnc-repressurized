---
navigation:
  title: "Rename Widget"
  parent: pneumaticcraft:widget_other.md
---

# Rename Widget

![](rename_piece.png)
*Who are you again?*

This widget renames the [Drone](../tools/drone.md), as if you had *right-clicked* it with a Name Tag <ItemImage id="minecraft:name_tag" />. The name is entered in the attached [Text](./text.md) widget.

## Variables

You can also insert the value of a [variable](./variables.md), by including *${var_name}* in the text, e.g.

  <Color id="green">Counter: ${counter}</Color>

would expand to `Counter: 1, 2, 3` if the *counter* variable was set to the coordinate *x=1,y=2,z=3*. [Special](./variables.md#special) and [Global variables](./variables.md#global) can also be used here.

To get just one field out of a variable:

  <Color id="green">Counter: ${counter.x}</Color>

would expand to `Counter: 1`
