---
navigation:
  title: "Network Components"
  icon: "pneumaticcraft:network_api"
  parent: pneumaticcraft:components.md
item_ids:
  - pneumaticcraft:diagnostic_subroutine
  - pneumaticcraft:network_io_port
  - pneumaticcraft:network_registry
  - pneumaticcraft:network_node
  - pneumaticcraft:network_api
  - pneumaticcraft:network_data_storage
---

# Network Components

These components are used primarily to set up a [Security Station](../machines/security_station.md), but some are also used as crafting components, and the *Network Storage* and *Network API* can be used to store [Drone](../tools/drone.md) programs.

## Components

The *Diagnostic Subroutine* is a required component in a [Security Station](../machines/security_station.md).
It is responsible for tracing [hack attempts](../machines/security_station.md#hacking) back to the hacker.  If all Diagnostic Subroutines are hacked, your Security Station has been compromised.

<Recipe id="pneumaticcraft:diagnostic_subroutine" />

The *Network IO Port* is a required component in a [Security Station](../machines/security_station.md).
This is the entry point for hack attempts on your Security Station.

<Recipe id="pneumaticcraft:network_io_port" />

The *Network Registry* is a required component in a [Security Station](../machines/security_station.md).
This is a target for hackers; if *all* Registries are hacked, your Security Station has been compromised.

<Recipe id="pneumaticcraft:network_registry" />

The *Network Node* is a generic component in a [Security Station](../machines/security_station.md), used to form pathways between the required components.

<Recipe id="pneumaticcraft:network_node" />

The *Network API* can be used to store [Drone](../tools/drone.md) programs. It requires [Puzzle Pieces](../programming/puzzle_pieces.md) to program, and can be used to run programs in the [Programmable Controller](../programming/programmable_controller.md) or by the [External Program](../programming/external_program.md) widget.

<Recipe id="pneumaticcraft:network_api" />

The *Network Data Storage* can be used to store [Drone](../tools/drone.md) programs. It does *not* require [Puzzle Pieces](../programming/puzzle_pieces.md) to program, so cannot be used to run programs; however it is useful if you wish to store a library of programs, or to trade programs with other players.

<Recipe id="pneumaticcraft:network_data_storage" />

