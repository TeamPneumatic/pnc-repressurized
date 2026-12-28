---
navigation:
  title: "Basic Materials"
  icon: "pneumaticcraft:ingot_iron_compressed"
  parent: pneumaticcraft:base_concepts.md
item_ids:
  - pneumaticcraft:compressed_iron_block
---

# Basic Materials

<Color id="pneumaticcraft:title">PneumaticCraft: Repressurized</Color> does not generate any extra ores in the ground. To get started, you just need
<ItemImage id="minecraft:iron_ingot" /> Iron Ingots, which you will convert into <ItemImage id="pneumaticcraft:ingot_iron_compressed" /> Compressed Iron Ingots, used in many recipes throughout the mod.

To do this, throw your Iron Ingots on the ground, and cause a nearby explosion. TNT will do the trick, but any other explosion works too.

<GameScene zoom="4" interactive={true}>
  <ImportStructure src="explosion_crafting.nbt" />
    <Entity x="4" z="1" id="minecraft:item" data="{Item: { id: 'minecraft:iron_ingot' } }" rotationY="135" />
</GameScene>

*Step back*

Warning: as a side effect of the explosion you will lose around 20% of your ingots. To avoid this, you can also craft Compressed Iron Ingots in a [Pressure Chamber](../manufacturing/pressure_chamber.md). However, to be able to craft the Pressure Chamber itself you'll need some Compressed Iron Ingots, so a little initial loss is unavoidable.

<Recipe id="pneumaticcraft:pressure_chamber/compressed_iron_ingot" />

<a name="compressed_iron_block"></a>
The <ItemImage id="pneumaticcraft:compressed_iron_block" />Block of Compressed Iron is an excellent [Heat Conductor](./heat.md) and can be used to provide more faces to attach [Heat Sinks](../machines/heat_sink.md) to heat-producing machines. However, see also [Heat Pipes](../machines/heat_pipe.md).

<Recipe id="pneumaticcraft:compressed_iron_block_from_ingot" />

<Recipe id="pneumaticcraft:pressure_chamber/compressed_iron_block" />

```

