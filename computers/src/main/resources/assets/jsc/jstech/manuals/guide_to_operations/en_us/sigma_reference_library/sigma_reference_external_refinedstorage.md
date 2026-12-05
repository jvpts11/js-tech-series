---
section: sigma_reference_library
order: 200
---
# External.RefinedStorage

Every type of External.RefinedStorage and each of its calls, as you call them: Refined Storage's networks through a Network Bridge, from Sigma# with `using External.RefinedStorage.*;` and from Sigma with `use refined;`. Costs is what a call adds to the instruction that makes it, and Since is the version of the language it came in.

The namespace is External.RefinedStorage. A file that uses it starts with `using External.RefinedStorage.*;`. `RsNetwork.Present` says whether Refined Storage is installed in this world: ask it first, because a call into a mod that is not there stops the program. `RsNetwork.Nearest()` finds the network through the Network Bridge nearest the machine, the Refined Computational Interface.

```table
source: jsc:sigma_library_external_refinedstorage
caption: The calls of External.RefinedStorage
heads: Call | Gives | Costs | Since
```
