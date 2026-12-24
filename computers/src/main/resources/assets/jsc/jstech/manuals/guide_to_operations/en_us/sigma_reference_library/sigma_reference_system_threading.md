---
section: sigma_reference_library
order: 187
---
# System.Threading

System.Threading lets your program do two things at once: its one type, Thread, starts a thread, waits for it and makes it sleep. The Book of Sigma teaches it, with the lock that keeps two threads apart ([](jsc:threads_and_locks)).

A Sigma# file that uses it starts with `using System.Threading.*;`. Sigma reaches a part of the library, with `use standard;` ([](jsc:library_overview)).

In the table, Gives is what a call hands back to you. Costs is what it adds, in credits, to the instruction that makes it ([](jsc:call_costs)). Since is the version of the language it came in.

```table
source: jsc:sigma_library_system_threading
caption: The calls of System.Threading
heads: Call | Gives | Costs | Since
```
