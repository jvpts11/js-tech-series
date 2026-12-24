---
section: sigma_reference_library
order: 197
---
# External.Create

External.Create is Create's machines, from your program: Rotation drives or reads a shaft through a Rotational Interface, Scanner reads a kinetic network through a Rotational Scanner, Train holds and sends a train a Station Monitor watches, and Uplink works a Logistics Uplink ([](jsc:create)). The Book of Sigma teaches it ([](jsc:create_library)).

A Sigma# file that uses it starts with `using External.Create.*;`, and a Sigma one with `use create;`. `Create.Present` says whether Create is installed in this world. Ask it first, because a call into a mod that is not there stops the program. Its types, Rotation, Scanner, Train and Uplink, used to be in System and moved here, so a program written before that needs the `using` line added.

In the table, Gives is what a call hands back to you. Costs is what it adds, in credits, to the instruction that makes it ([](jsc:call_costs)). Since is the version of the language it came in.

```table
source: jsc:sigma_library_external_create
caption: The calls of External.Create
heads: Call | Gives | Costs | Since
```
