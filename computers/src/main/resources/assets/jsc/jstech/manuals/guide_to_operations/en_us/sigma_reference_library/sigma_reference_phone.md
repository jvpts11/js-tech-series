---
section: sigma_reference_library
order: 202
---
# Phone

Phone is what you make an app for a portable with ([](jsc:phone_apps_made)). Its pages, its screens and its canvas are written in Sigma# over the widgets of System.UI, and [Phone apps](jsc:sigma_phone_apps) lists them: start there.

The table has the part of it the portable itself answers, which those are built on. Handset is the device, with its place, its camera and its alerts, and you seldom write its calls yourself ([](jsc:sigma_handset)). PhotoInfo is a picture it took, and VeinInfo a vein it found.

A Sigma# file that uses it starts with `using Phone.*;`, which brings both parts. Apps are written in Sigma# only.

In the table, Gives is what a call hands back to you. Costs is what it adds, in credits, to the instruction that makes it ([](jsc:call_costs)). Since is the version of the language it came in.

```table
source: jsc:sigma_library_phone
caption: The calls of Phone
heads: Call | Gives | Costs | Since
```
