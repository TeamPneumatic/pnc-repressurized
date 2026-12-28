---
navigation:
  title: "For Each Coordinate Widget"
  parent: pneumaticcraft:widget_flow.md
---

# For Each Coordinate Widget

![](for_each_coordinate_piece.png)

This advanced widget will loop through every single coordinate in the specified [Area](./area.md). For each coordinate, it will set the specified variable to that coordinate (right-click the widget to define the variable), and jump to the [Label](./label.md) which matches the connected [Text](./text.md) widget. When that routine is done executing (when it reaches the end of a program where it would usually jump back to [Start](./start.md)), it will return to this widget and repeat for the next coordinate.

## Breaking

You can break out of the loop by setting the coordinate variable used by the *For Each Coordinate* to any blockpos outside the current world's build height. Next time, when the program jumps back to the For Each Coordinate, it will notice this and cancel further traversal of coordinates.

*This behaviour has changed in MC 1.18+ due to new world height functionality; (0,0,0) used to be considered invalid, which was always dubious (void worlds), but even more so now that negative Y coordinates are common.*
