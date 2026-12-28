---
navigation:
  title: "Pneumatic Armor"
  icon: "pneumaticcraft:pneumatic_helmet"
  position: 9
---

# Pneumatic Armor

What if you mix <Color id="pneumaticcraft:title">PneumaticCraft: Repressurized</Color> with the HUD from Iron Man? You get *Pneumatic Armor*!

Although this armor was inspired by Tony Stark's toy, it doesn't mean it's invincible in any way: by default, the armor has only slightly better protection and durability than the equivalent Iron Armor piece.

![](armor/pneumatic_armor.png)
*Compressed Iron Man*

However, this armor is highly upgradable. To use upgrades (and to pressurize the armor), put the armor in a [Charging Station](machines/charging_station.md).

Upgrades common to all pieces are described below. Piece-specific upgrades are described separately in the pages for each armor piece.

When you equip an armor piece, it will boot up within a few seconds. You can press **[<KeyBind id="pneumaticcraft.armor.options" />]** to open a GUI, which allows you to configure installed upgrades and adjust the armor HUD. With more upgrades installed, more options will appear in the GUI.

Note that all upgrades can be toggled on/off via the GUI checkboxes, and you can even bind a key to each checkbox to quickly toggle features when outside the GUI.

<SubPages />

## Repairing

<ItemImage id="minecraft:anvil" />

There are a few ways to keep your valuable armor in good condition:
- It can be repaired in an *Anvil* with Compressed Iron Ingots
- Add [Item Life Upgrades](base_concepts/upgrades.md#item-life-upgrade) to each piece to have it repair itself
- Apply the *Mending* enchantment to each piece

## Coloring

Every armor piece is dynamically re-colorable from the default grey texture; each piece has a *primary* and *secondary* color which can be adjusted independently, and the Helmet *eyepiece* can also have its own color.

To adjust colors, just use the **Colors...** screen from the main armor GUI screen. No special upgrades are needed for this; it's builtin functionality!

## Upgrades

<ItemImage id="pneumaticcraft:speed_upgrade" /> [Speed Upgrades](base_concepts/upgrades.md#speed-upgrade) reduce the startup time of each armor piece. In addition, they reduce the [Helmet](armor/pneumatic_helmet.md) lock-on time for [Entity Tracker](base_concepts/upgrades.md#entity-tracker-upgrade) and [Block Tracker](base_concepts/upgrades.md#block-tracker-upgrade), and increase the [Leggings](armor/pneumatic_leggings.md) run speed, but at an [air cost](base_concepts/pressure.md).

<ItemImage id="pneumaticcraft:volume_upgrade" /> [Volume Upgrades](base_concepts/upgrades.md#volume-upgrade) increase the [air storage capacity](base_concepts/pressure.md) of each armor piece, making them take longer to charge, but slower to lose pressure when in use. Volume Upgrades are limited to 25, and there are diminishing returns as you add more and more upgrades.

<ItemImage id="pneumaticcraft:armor_upgrade" /> [Armor Upgrades](base_concepts/upgrades.md) increase the protection and toughness of each armor piece. With 2 upgrades installed, each piece is as good as the corresponding *Diamond Armor* piece.  With the maximum 4 upgrades, the protection is thus superior to *Diamond Armor*.

<ItemImage id="pneumaticcraft:item_life_upgrade" /> [Item Life Upgrades](base_concepts/upgrades.md#item-life-upgrade) slowly repair the armor piece, at a cost of [air](base_concepts/pressure.md). Up to 5 upgrades can be installed in each piece, providing incrementally faster (but less air-efficient) repair.

<ItemImage id="pneumaticcraft:gilded_upgrade" /> A [Gilded Upgrade](base_concepts/upgrades.md#gilded-upgrade) can be installed in any armor piece, and fools *Piglins* into believing that you're actually wearing *Gold Armor*. Silly Piglins.

<OptionalSection modId="mekanism">
## Mekanism Radiation

<ItemImage id="pneumaticcraft:radiation_shielding_upgrade" /> The [Radiation Shielding Upgrade](base_concepts/upgrades.md#radiation-shielding-upgrade) provides protection against the harmful effects of Mekanism radiation, same as Mekanism's own [Radiation Shielding Unit](https://wiki.aidancbrady.com/wiki/Radiation_Shielding_Unit). Note that you must have a Shielding Upgrade in every armor piece to receive full protection.

</OptionalSection>

<OptionalSection modId="thaumcraft">
## Thaumcraft

[Thaumcraft Upgrades](base_concepts/upgrades.md#thaumcraft-upgrade) provide the armor piece with the equivalent vis discount of the corresponding *Thaumaturge's armor*.  In addition, a Thaumcraft Upgrade installed in the [Helmet](armor/pneumatic_helmet.md) acts as a *Goggles of Revealing*, showing *aura nodes* and displaying *aspect* amounts in containers.

</OptionalSection>
