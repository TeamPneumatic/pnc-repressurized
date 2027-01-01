---
navigation:
  title: "Minigun Ammo"
  icon: "pneumaticcraft:gun_ammo"
  parent: pneumaticcraft:tools.md
item_ids:
  - pneumaticcraft:gun_ammo
  - pneumaticcraft:gun_ammo_incendiary
  - pneumaticcraft:gun_ammo_weighted
  - pneumaticcraft:gun_ammo_ap
  - pneumaticcraft:gun_ammo_explosive
  - pneumaticcraft:gun_ammo_freezing
---

# Minigun Ammo

<ItemImage id="pneumaticcraft:gun_ammo" scale="4" />

Gun Ammo is used by the [Minigun](./minigun.md).

One ammo cartridge holds up to 2000 minigun rounds, depending on the ammo type. Ammo is steadily consumed while the *Minigun* is firing, and ammo levels can be seen in the ammo item's tooltip, its durability bar, and (when the minigun is equipped) on the HUD, next to the minigun sight in the centre of the screen.

<a name="magazine"></a>
Ammo must be inserted into the *Minigun's* magazine to be used; it will not be consumed from the player's inventory. *Sneak+right-click* the *Minigun* to load ammo into it.

Ammo is consumed from the numbered slots 1-4 in order, but you can *middle-click* a slot to lock it, forcing the *Minigun* to consume ammo from that slot only; useful if you have multiple ammo types loaded. *Middle-click* a locked slot to unlock it again.

<Recipe id="pneumaticcraft:gun_ammo" />

Plain *Minigun Ammo* has no special capabilities on its own, but has a large cartridge of 2000 rounds.

In addition, it is the only ammo type which can be crafted with [Potions](minigun_ammo.md#potion-tipped-ammo) to gain their effect.

<Recipe id="pneumaticcraft:gun_ammo_incendiary" />

*Incendiary Minigun Ammo* has a cartridge size of 1000, and will set fire to entities it hits.

It also has a chance to set fire to blocks, so caution is advised!

<Recipe id="pneumaticcraft:gun_ammo_weighted" />

*Weighted Minigun Ammo* has a cartridge size of 500, and does very high damage, but due to its weight has only 20% of the range of normal ammo.

<Recipe id="pneumaticcraft:gun_ammo_ap" />

*Armor-piercing Minigun Ammo* has a cartridge size of 500, and is somewhat expensive to craft, but does slightly more damage than regular ammo, and can bypass the armor of targets.

<Recipe id="pneumaticcraft:gun_ammo_explosive" />

*Explosive Minigun Ammo* has a cartridge size of 250. It has a chance to create a small but highly effective explosion when it hits; beware, this explosion can also injure you. Explosions will not damage terrain <Color id="yellow">$(t:See 'B:explosiveAmmoTerrainDamage' in config)by default$(/t:See 'B:explosiveAmmoTerrainDamage' in config)</Color>.

<Recipe id="pneumaticcraft:gun_ammo_freezing" />

*Freezing Minigun Ammo* has a cartridge size of 1000. It slows targets that it hits, and has a chance to encase them in a damaging freezing cloud; beware, this cloud can also injure you.

It does extra damage against fire-resistant targets, so is an excellent choice for fighting in the <Color id="dark_red">Nether</Color>.

## Potion-Tipped Ammo

You can craft standard minigun ammo with any *Potion*, and that ammo no longer does physical damage, but has a chance to apply that potion effect to your target.

*Splash* and *Lingering* potions can also be used; they have the expected area effect, but ammo is consumed 3 times as quickly when tipped with splash potions, and 6 times as quickly with lingering potions!

<Recipe id="pneumaticcraft:gun_ammo_potion_crafting" />

