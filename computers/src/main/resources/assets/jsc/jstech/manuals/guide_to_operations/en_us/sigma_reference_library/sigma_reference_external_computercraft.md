---
section: sigma_reference_library
order: 198
---
# External.ComputerCraft

External.ComputerCraft is ComputerCraft's computers, from your program: through a Gateway ([](jsc:network_gateway)) it lists them and their peripherals, calls their methods, switches them on and off and sends them messages. The Book of Sigma teaches it ([](jsc:gateway_library)).

A Sigma# file that uses it starts with `using External.ComputerCraft.*;`, and a Sigma one with `use cc;`. `ComputerCraft.Present` says whether ComputerCraft is installed in this world. Ask it first, because a call into a mod that is not there stops the program. Its types, the Gateway and its records, used to be in System and moved here, so a program written before that needs the `using` line added.

In the table, Gives is what a call hands back to you. Costs is what it adds, in credits, to the instruction that makes it ([](jsc:call_costs)). Since is the version of the language it came in.

```table
source: jsc:sigma_library_external_computercraft
caption: The calls of External.ComputerCraft
heads: Call | Gives | Costs | Since
```
