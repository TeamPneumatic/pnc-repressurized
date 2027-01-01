---
navigation:
  title: "Assembly Programs"
  icon: "pneumaticcraft:assembly_program_laser"
  parent: pneumaticcraft:manufacturing.md
---

# Assembly Programs

<Row>
<ItemImage id="pneumaticcraft:assembly_program_drill" />
<ItemImage id="pneumaticcraft:assembly_program_laser" />
<ItemImage id="pneumaticcraft:assembly_program_drill_laser" />
</Row>

*Assembly Programs* must be inserted into the [Assembly Controller](./assembly_system.md) to tell it what kind of operation needs to be carried out.

They cannot be crafted, but must instead be traded for; either from [Mechanic Villagers](../base_concepts/villagers.md), or via the [Amadron Tablet](../tools/amadron_tablet.md).

<Recipe id="pneumaticcraft:amadron/assembly_program_drill" />
<Recipe id="pneumaticcraft:amadron/assembly_program_laser" />
<Recipe id="pneumaticcraft:amadron/assembly_program_drill_laser" />

## Drill & Laser

<ItemImage id="pneumaticcraft:assembly_program_drill_laser" />

The *Assembly Program: Drill & Laser* is a little special. It doesn't handle both drill and laser recipes; instead, it provides a single-program method for two-step recipes which involve drilling *and* lasering steps, e.g. [Advanced Pressure Tubes](../tubes.md#crafting-advanced-pressure-tubes).

