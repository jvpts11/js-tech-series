---
section: sigma_reference_library
order: 186
---
# System.Execution

System.Execution is the programs themselves: Program is the one you are writing, and starts others, Process is one that runs, and ProcessMessage a line one program sent another. The Book of Sigma teaches it ([](jsc:programs_and_processes)).

A Sigma# file that uses it starts with `using System.Execution.*;`. Sigma reaches a part of the library, with `use standard;` ([](jsc:library_overview)).

In the table, Gives is what a call hands back to you. Costs is what it adds, in credits, to the instruction that makes it ([](jsc:call_costs)). Since is the version of the language it came in.

```table
source: jsc:sigma_library_system_execution
caption: The calls of System.Execution
heads: Call | Gives | Costs | Since
```
