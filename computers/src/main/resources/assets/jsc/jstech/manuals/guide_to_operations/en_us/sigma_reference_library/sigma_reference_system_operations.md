---
section: sigma_reference_library
order: 193
---
# System.Operations

System.Operations is how your program gives the network work: Operations moves items, crafts and cancels, OperationInfo says how one of them stands, and AskResult is the network's answer to what you asked. The Book of Sigma teaches it ([](jsc:operations_library)).

A Sigma# file that uses it starts with `using System.Operations.*;`. Sigma reaches a part of the library, with `use standard;` ([](jsc:library_overview)).

In the table, Gives is what a call hands back to you. Costs is what it adds, in credits, to the instruction that makes it ([](jsc:call_costs)). Since is the version of the language it came in.

```table
source: jsc:sigma_library_system_operations
caption: The calls of System.Operations
heads: Call | Gives | Costs | Since
```
