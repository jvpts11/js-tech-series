---
section: sigma_reference_library
order: 199
---
# External.AE2

External.AE2 is Applied Energistics 2's networks, from your program: MeNetwork says what an ME system holds, moves items between it and yours, and asks it to craft. It reaches one through a Network Bridge, which here is the ME Computational Interface ([](jsc:ae2_and_refined_storage)). The Book of Sigma teaches it ([](jsc:storage_mods_library)).

A Sigma# file that uses it starts with `using External.AE2.*;`, and a Sigma one with `use ae2;`. `MeNetwork.Present` says whether Applied Energistics 2 is installed in this world. Ask it first, because a call into a mod that is not there stops the program. `MeNetwork.Nearest()` finds the ME system through the Network Bridge nearest the machine.

In the table, Gives is what a call hands back to you. Costs is what it adds, in credits, to the instruction that makes it ([](jsc:call_costs)). Since is the version of the language it came in.

```table
source: jsc:sigma_library_external_ae2
caption: The calls of External.AE2
heads: Call | Gives | Costs | Since
```
