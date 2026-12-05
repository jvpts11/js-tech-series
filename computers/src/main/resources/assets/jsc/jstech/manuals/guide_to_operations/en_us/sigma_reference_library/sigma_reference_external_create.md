---
section: sigma_reference_library
order: 197
---
# External.Create

Every type of External.Create and each of its calls, as you call them: Create's blocks, from Sigma# with `using External.Create.*;` and from Sigma with `use create;`. Costs is what a call adds to the instruction that makes it, and Since is the version of the language it came in.

The namespace is External.Create. A file that uses it starts with `using External.Create.*;`. `Create.Present` says whether Create is installed in this world: ask it first, because a call into a mod that is not there stops the program. Its types, Rotation, Scanner, Train and Uplink, used to be in System and moved here, so a program written before that needs the `using` line added.

```table
source: jsc:sigma_library_external_create
caption: The calls of External.Create
heads: Call | Gives | Costs | Since
```
