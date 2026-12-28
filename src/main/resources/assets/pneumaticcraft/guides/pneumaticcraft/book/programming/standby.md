---
navigation:
  title: "Standby Widget"
  parent: pneumaticcraft:widget_flow.md
---

# Standby Widget

![](standby_piece.png)
*Sleeping Beauty*

When this widget is executed, the [Drone](../tools/drone.md) will turn off its propellers, and fall from the sky. This widget can be used to save [air](../base_concepts/pressure.md), as the Drone doesn't use any air in standby mode. Note that Drones take falling damage, so it's advisable to first send the Drone to a safe place using the [Go to Location
](goto.md) widget or similar.

The Drone will continue executing other widgets, though; as soon as it executes any widget which makes it need to move somewhere, the Drone will turn on its propellers again.
