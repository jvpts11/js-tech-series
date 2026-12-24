---
section: sigma_reference_library
order: 188
---
# System.Text

System.Text is for work on text: StringBuilder puts long text together, Regex finds a pattern in it, Json and Csv read and write data, and Hash, Base64 and Uri turn text into other forms of it. The Book of Sigma teaches it ([](jsc:text_tools_library), [](jsc:data_library)).

A Sigma# file that uses it starts with `using System.Text.*;`. Sigma reaches a part of the library, with `use standard;` ([](jsc:library_overview)).

In the table, Gives is what a call hands back to you. Costs is what it adds, in credits, to the instruction that makes it ([](jsc:call_costs)). Since is the version of the language it came in.

```table
source: jsc:sigma_library_system_text
caption: The calls of System.Text
heads: Call | Gives | Costs | Since
```
