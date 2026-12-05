---
section: sigma_reference_library
order: 199
---
# External.AE2

Every type of External.AE2 and each of its calls, as you call them: Applied Energistics 2's networks through a Network Bridge, from Sigma# with `using External.AE2.*;` and from Sigma with `use ae2;`. Costs is what a call adds to the instruction that makes it, and Since is the version of the language it came in.

The namespace is External.AE2. A file that uses it starts with `using External.AE2.*;`. `MeNetwork.Present` says whether Applied Energistics 2 is installed in this world: ask it first, because a call into a mod that is not there stops the program. `MeNetwork.Nearest()` finds the ME system through the Network Bridge nearest the machine, the ME Computational Interface.

```table
source: jsc:sigma_library_external_ae2
caption: The calls of External.AE2
heads: Call | Gives | Costs | Since
```
