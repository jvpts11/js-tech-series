---
section: sigma_reference_library
order: 190
---
# System.Network

System.Network is the network your computer is on. Network says what it holds and tells you when that changes, Iql asks it questions, Mainframe and RemoteComputer reach its machines, and Bus, CraftInterface and CraftRouter its devices. EventLog, Channel, Port, Http and HttpServer speak to other programs, and Supercomputers reads the TOP500 list. The Book of Sigma teaches each part ([](jsc:library_network), [](jsc:buses_library), [](jsc:crafting_library), [](jsc:messaging_library)).

A Sigma# file that uses it starts with `using System.Network.*;`. Sigma reaches a part of the library, with `use standard;` ([](jsc:library_overview)).

In the table, Gives is what a call hands back to you. Costs is what it adds, in credits, to the instruction that makes it ([](jsc:call_costs)). Since is the version of the language it came in.

```table
source: jsc:sigma_library_system_network
caption: The calls of System.Network
heads: Call | Gives | Costs | Since
```
