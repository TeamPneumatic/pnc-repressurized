---
navigation:
  title: "Aphorism Tile"
  icon: "pneumaticcraft:aphorism_tile"
  parent: pneumaticcraft:machines.md
---

# Aphorism Tile

<ItemImage id="pneumaticcraft:aphorism_tile" scale="4"/>

*Aphorism Tiles* are like <ItemImage id="minecraft:oak_sign" /> Signs, but they can display arbitrary amounts of text. Any text is automatically scaled so that the full text fits on the tile.

When you place down an Aphorism Tile it defaults to a random splash text from the [Drama Generator](https://ftb.fandom.com/wiki/Minecraft_Drama_Generator). (This can be disabled in client config with the **dramaSplash** setting)

* Aphorism Tiles can be edited in-place by *right-clicking* with an empty hand.
* Markup can be added by using *Alt + 0-9/a-f/l/m/n/o/r* ([standard Minecraft codes](https://minecraft.wiki/Formatting_codes)).
* Holding **[F1]** will show some popup help for the editor keybindings. 
* Aphorism Tiles can be recolored by *right-clicking* with any dye item. 
  * The tile border and background can be colored independently by clicking the appropriate part of the Aphorism Tile.

## Item Display
* Aphorism Tiles can also display *items*, instead of or along with text. You can specify an item to display by putting (on its own line) text in the format *{item:mod_id:item_id}*, e.g. *{item:minecraft:diamond}*
* Alternatively, click the *Insert Item...* button on the left-hand GUI panel, and choose an item from the search popup. This will replace all the text on the current line. You can display multiple items on one tile.
* Tip: displayed items are scaled in size to match the height of text lines. If you're mixing text and items, keep text lines short to avoid tiny items.
* You can also use the slider on the left-hand GUI panel to set a *margin* for the tile's text, if you would like it to take up less space on the tile.

## Invisible Tiles
Finally, you can use the checkbox on the left-hand GUI panel to make the whole tile *invisible*, so that *only* the text (and/or items) is shown.
* Invisible Aphorism Tiles have no block shape at all unless you sneak, so they have potential uses as labels for chests, especially when displaying item(s). Since they have no collision box when invisible, any interactions get passed to the block behind - right-clicking a chest, for example. 
* Invisible tiles can be edited by sneak & right-clicking them (with an empty hand, as normal).

## Crafting

<Recipe id="pneumaticcraft:assembly/aphorism_tile" />

