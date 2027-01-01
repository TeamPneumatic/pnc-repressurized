---
navigation:
  title: "Entity Filters"
  icon: "minecraft:player_head"
  parent: pneumaticcraft:base_concepts.md
---

# Entity Filters

*Entity Filters* are used in several places in <Color id="pneumaticcraft:title">PneumaticCraft: Repressurized</Color>, where there is a need to specify which *Entities* a machine or tool should affect in some way.

In most places where a filter can be entered, pop-up help can be shown by pressing & holding the *F1* key.

To match entities by their entity type, just specify the type name (e.g. <Color id="entity_filter">creeper</Color> matches *minecraft:creeper*. To match an entity with a custom name (including players), quote the entity name, e.g. <Color id="entity_filter">'Minemaarten'</Color> or <Color id="entity_filter">'desht'</Color>.

When you want to specify a certain entity *type* (e.g., animals, aggressive mobs, players in general), put a '@' in front. A full list of examples, including accepted *@ Specifiers*, follows.

## Examples
- <Color id="entity_filter">@player</Color> matches all players
- <Color id="entity_filter">@mob</Color> matches all aggressive creatures
- <Color id="entity_filter">@animal</Color> matches all passive creatures (animals)
- <Color id="entity_filter">@animal(age=adult)</Color> matches all adult animals
- <Color id="entity_filter">@animal(age=baby)</Color> matches all baby animals
- <Color id="entity_filter">@animal(breedable=yes)</Color> matches all animals that can breed right now
- <Color id="entity_filter">sheep(shearable=yes)</Color> matches all sheep which can be sheared
- <Color id="entity_filter">sheep(shearable=yes,color=black)</Color> matches all black sheep which can be sheared
- <Color id="entity_filter">wolf(color=blue)</Color> matches all wolves/dogs with a blue collar. 
- <Color id="entity_filter">cat(color=white)</Color> matches all cats with a white collar.
- <Color id="entity_filter">@minecart</Color> matches Minecarts
- <Color id="entity_filter">@boat</Color> matches Boats
- <Color id="entity_filter">@living</Color> matches all living entities
- <Color id="entity_filter">@item</Color> matches item entities
- <Color id="entity_filter">@orb</Color> matches experience orbs- <Color id="entity_filter">@drone</Color> matches [Drones](../tools/drone.md)
- <Color id="entity_filter">@mob(mod=minecraft)</Color> matches mobs, but only from the *minecraft* namespace
- <Color id="entity_filter">@nothing</Color> matches nothing at all (typically used in [Air Grates](../tubes/air_grate_module.md))
- <Color id="entity_filter">Creeper</Color> matches creepers
- <Color id="entity_filter">'MineMaarten'</Color> (or <Color id="entity_filter">"Minemaarten"</Color>) matches an entity named 'MineMaarten'
- <Color id="entity_filter">c*</Color> matches any entity starting with the letter 'c' (like Creepers, or Cows). 
- <Color id="entity_filter">*pig*</Color> matches any entity that includes 'pig' in the name (like a Pig or Zombie Pigman).
- <Color id="entity_filter">@player(team=team1)</Color> matches players on vanilla scoreboard team "team1"
- <Color id="entity_filter">@player(holding=stick)</Color> matches players who are holding a stick right now
- <Color id="entity_filter">@player(holding=#minecraft:planks)</Color> matches players holding any item in the *minecraft:planks* item tag

All matches are case-insensitive, e.g. both <Color id="entity_filter">zombie</Color> and <Color id="entity_filter">Zombie</Color> will match zombies.

You can specify a *sequence* of filters with the ';' (semicolon) separator - this is a *match any* function:
- <Color id="entity_filter">creeper;zombie</Color> matches both Creepers *and* Zombies.

You can prefix a filter with '!' to negate the filter:
- <Color id="entity_filter">!@player</Color> matches anything that is *not* a player
- <Color id="entity_filter">!Creeper;Zombie</Color> matches anything that is neither a Creeper *nor* a Zombie
- <Color id="entity_filter">Creeper;!Zombie</Color> is <Color id="red">invalid</Color>: '!' can only go right at the start of a filter

**Note:** for [Drone](../tools/drone.md) entity filters using the [Text](../programming/text.md) programming widget, '!' is not supported; connect the Text widget on the left, as normal.

<OptionalSection modId="ftbteams">
## FTB Teams Integration

<Color id="entity_filter">@player(ftbteam=uuid_or_shortname)</Color> matches players who are members of an [FTB Teams](https://www.curseforge.com/minecraft/mc-mods/ftb-teams-forge) team with either the given UUID or short name.
You can also use the player modifiers <Color id="entity_filter">ftbteam_officer</Color>, <Color id="entity_filter">ftbteam_owner</Color> & <Color id="entity_filter">ftbteam_ally</Color> to match players who are (at least) officers, owner or allies of the team, and <Color id="entity_filter">ftbteam_enemy</Color> to match players who are specifically marked as enemies of the team.

</OptionalSection>

## Related Chapters

Machines & tools which use entity filtering:

- [Micromissiles](../tools/micromissiles.md)
- [Air Grate Module](../tubes/air_grate_module.md)
- [Pneumatic Helmet](../armor/pneumatic_helmet.md)
- [Sentry Turret](../machines/sentry_turret.md)
- [Universal Sensor](../machines/universal_sensor.md)
- [Text Widget](../programming/text.md)


