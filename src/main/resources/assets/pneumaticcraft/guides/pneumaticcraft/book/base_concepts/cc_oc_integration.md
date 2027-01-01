---
navigation:
  title: "Computer Integration"
  icon: "minecraft:book"
  parent: pneumaticcraft:base_concepts.md
---

# Computer Integration

When *ComputerCraft* or *Open Computers* is installed, you'll be able to interact with almost every <Color id="pneumaticcraft:title">PneumaticCraft: Repressurized</Color> machine, and [Drones](../machines/drone_interface.md).

Any of the machines listed here can be interacted with as CC/OC peripherals.

## ComputerCraft

In Lua, you can run `m = peripheral.wrap(side)`, where `side` is the side of the computer the peripheral is connected to (top, bottom, left, right, back, front). Then you can use any of the following functions with `m.functionName(...)`.

Anywhere in the following functions where a 'side' appears as one of the arguments, 'up', 'down', 'north', 'south', 'east', 'west' are valid.

## Open Computers

You will need to use an *Adapter* to connect your computer to <Color id="pneumaticcraft:title">PneumaticCraft: Repressurized</Color> machines; they will then appear as OC components, which show up if you run *=components.list()* in an OC Lua environment. Then any of the following functions can be used, e.g. `p = components.air_compressor.getPressure()` will retrieve the current pressure of an attached *Air Compressor*.

## Common Methods

The following methods are common to *all* <Color id="pneumaticcraft:title">PneumaticCraft: Repressurized</Color> machines:
- `getPressure()`, `getPressure(side)`: gets the machine's pressure. side is optional, only useful for the [Vacuum Pump](../machines/vacuum_pump.md), which has side-specific pressures.
- `getDangerPressure()`: get the pressure at which the machine is at risk of explosion
- `getCriticalPressure()`: get the hard maximum pressure at which the machine will certainly explode

## Heat-Related Methods

The following methods are common to *all* <Color id="pneumaticcraft:title">PneumaticCraft: Repressurized</Color> machines which support the concept of [Heat](./heat.md):
- `getTemperature(), getTemperature(side)`: gets the machine's temperature. side is optional, only useful for the [Vortex Tube](../machines/vortex_tube.md), which has different temperatures depending on the side.

## Air Cannon
<a name="air_cannon"></a>

- `setExternalControl(true|false)`: When true, this will prevent the cannon being rotated with normal methods (GPS Tool insertion, change in Range Upgrades...)
- `setTargetLocation(x,y,z)`: Point the cannon at the given target location instead of that stored in a GPS Tool.
- `setRotationAngle(angle)`: Rotate the cannon yaw to the angle specified.
- `setHeightAngle(angle)`: Rotate the cannon pitch to the angle specified.
- `isDoneRotating()`: Returns true when the cannon is done turning.
- `getMinWorkingPressure()`: Returns the minimal pressure needed to fire the cannon (the yellow to green threshold in the GUI).
- `fire()`: Fires the cannon, provided that there's enough pressure, and when there are items inserted. Returns true if successful.

## Elevator
<a name="elevator"></a>

- `setExternalControl(true/false)`: When true, set the Elevator's <Color id="red">redstone mode</Color> to 'Elevator Caller' mode, which is also applicable for computer control. You don't have to set it prior to calling `setTargetHeight()`; that method will change the Elevator to external control automatically.
- `getMinWorkingPressure()`: Get the minimal pressure needed to extend the Elevator. Making the Elevator descend is free.
- `setTargetHeight(height)`: Sets the Elevator's target height to the height parsed (in meters/blocks, floating point).
- `getTargetHeight()`: Get the Elevator's target height (in meters/blocks, floating point).
- `getCurrentHeight()`: Get the Elevator's current height (in meters/blocks, floating point).
- `getVelocity()`: Gets the elevator's current velocity, in blocks per tick (where there are 20 ticks in a second). Negative values indicate that the elevator is descending.

## Universal Sensor
<a name="universal_sensor"></a>

- `getSensorNames()`: Returns a table of all known sensor names.
- `getSensor()`: Returns the name of the currently-selected sensor.
- `setSensor(sensorName), setSensor(index), setSensor()`: Sets the current selected sensor. *sensorName* is one of the names returned by `getSensorNames()`. *index* is an index on the returned table from `getSensorNames()`. When using the no-arg `setSensor()`, no sensor will be selected (the machine goes idle and uses no air). Returns true if the sensor is possible with the currently inserted upgrades. 
- `setTextField(text)`: Some sensors use a text field to specify additional options (e.g. the 'Entities in range' sensor accepts an [entity filter string](./entity_filter.md)). You can specify the desired text in here.
- `isSensorEventBased()`: There are two categories of sensors: event-based, and polling sensors. Event based sensors wait for something to happen (player attacks, item pickups). Polling sensors check the state of the sensor periodically (entities in range, world time, rain sensor). This function returns true if the current selected sensor is event-based.
- `getSensorValue()`: If the current sensor is a polling sensor, return the (non-inverted) redstone signal it would output. Note that setting the sensor and immediately getting the output is unreliable, as many polling sensors poll infrequently for performance reasons. Thus, this method causes a pull-event to be triggered; get the output in response to that. If no polling sensor is selected, an exception will be thrown.
- `getMinWorkingPressure()`: Returns the minimal pressure needed to make the Universal Sensor work (the yellow to green threshold in the GUI).
- `setGPSToolCoordinate(slotIndex,x,y,z)`: Sets the location stored in the GPS Tool located in the given slot (starting with 1) to the provided location. This is useful for sensors that use a location.

For event based sensors (e.g. the player right click sensor), getting the sensor value is event-based. You get the event by doing a `arguments = os.pullEvent("universalSensor")`. Usually the *arguments* consist of (eventName, redstoneStrength). The player right click sensor is an exception, as (eventName, redstoneStrength, interactedX, interactedY, interactedZ) is returned. This allows for some interesting uses...

