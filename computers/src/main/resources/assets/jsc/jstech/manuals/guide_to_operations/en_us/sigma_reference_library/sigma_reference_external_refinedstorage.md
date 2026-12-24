---
section: sigma_reference_library
order: 200
---
# External.RefinedStorage

External.RefinedStorage is Refined Storage's networks, from your program: RsNetwork says what one holds, moves items between it and yours, and asks it to craft. It reaches one through a Network Bridge, which here is the Refined Computational Interface ([](jsc:ae2_and_refined_storage)). The Book of Sigma teaches it ([](jsc:storage_mods_library)).

A Sigma# file that uses it starts with `using External.RefinedStorage.*;`, and a Sigma one with `use refined;`. `RsNetwork.Present` says whether Refined Storage is installed in this world. Ask it first, because a call into a mod that is not there stops the program. `RsNetwork.Nearest()` finds the network through the Network Bridge nearest the machine.

In the table, Gives is what a call hands back to you. Costs is what it adds, in credits, to the instruction that makes it ([](jsc:call_costs)). Since is the version of the language it came in.

```table
source: jsc:sigma_library_external_refinedstorage
caption: The calls of External.RefinedStorage
heads: Call | Gives | Costs | Since
```
