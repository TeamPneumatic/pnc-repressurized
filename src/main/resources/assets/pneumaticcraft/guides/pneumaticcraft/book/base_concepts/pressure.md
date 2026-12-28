---
navigation:
  title: "Pressure"
  icon: "pneumaticcraft:pressure_tube"
  parent: pneumaticcraft:base_concepts.md
---

# Pressure

Compressed air is the <Color id="pneumaticcraft:title">PneumaticCraft: Repressurized</Color> *power system*, based on real-world pressure mechanics.
- Compressed air is *produced* by a class of machines called [Compressors](../compressors.md), of which there are several types.
- All pressurizable machines and tools have a *volume* (measured in mL), which is the amount of air they can store at standard atmospheric pressure, or 0 bar.
  - This mod uses 0 bar to represent standard atmospheric pressure, also known as [Gauge Pressure](pressure_tiers.md#gauge-pressure)
- The *pressure P* of a machine or tool can be calculated as:

  <Color id="green">P = (A / V) - 1</Color>

where <Color id="green">V</Color> is the *volume* and <Color id="green">A</Color> is the *air* currently in the machine. E.g a machine with 5000mL *volume* storing 20000mL *air* has a pressure of *3 bar*.
- The volume of most machines can be increased with [Volume Upgrades](./upgrades.md#volume-upgrade), which mean smaller pressure drops when air is used (but of course machines also take longer to pressurize).
- Air moves from higher pressure blocks to lower pressure blocks. 
  - Leaving [tubes](../tubes.md) or machines unconnected will cause a giant *air leak*, which means pressure loss!
  - Air leaks are audible as a hissing sound, and visible as a stream of particles leaving the block.
- Pressure tries to balance. Connecting a small machine to a big air capacity (like a [Pressure Chamber](../manufacturing/pressure_chamber.md)) will result in a pressure build-up in the machine.
- Pressure applies force on the inner walls of a machine or [pressure tube](../tubes.md). 
  - Applying too much pressure results in an *Uncontrolled Rapid Air Release Event*, also known as an *explosion*. 
  - The pressure at which machines can explode is shown as the red area in the pressure gauge in any machine's GUI, but the exact point at which a machine will explode isn't predictable. 
 
It's important to understand that while many machines require a *minimum pressure* to operate, the operations that a machine carries out consume *air*, not *pressure*; pressure is just a function of stored air and volume.

