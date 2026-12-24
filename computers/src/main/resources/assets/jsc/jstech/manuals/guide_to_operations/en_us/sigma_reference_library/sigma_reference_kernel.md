---
section: sigma_reference_library
order: 201
---
# Kernel

Kernel is the bare hardware of the machine, for the parts of a system you write yourself: its one type, Hardware, reaches the ports, what the machine has of memory, disk and network, the programs it runs, and the calls into its kernel. An ordinary program has no need of it. The Book of Sigma teaches it ([](jsc:player_os_parts)).

A Sigma# file that uses it starts with `using Kernel.*;`, and a Sigma one with `use kernel;`.

In the table, Gives is what a call hands back to you. Costs is what it adds, in credits, to the instruction that makes it ([](jsc:call_costs)). Since is the version of the language it came in.

```table
source: jsc:sigma_library_kernel
caption: The calls of Kernel
heads: Call | Gives | Costs | Since
```
