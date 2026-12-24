---
section: iql_verbs
order: 369
---
# CRAFT

CRAFT asks the network to make items from its recipes. You do not make the items by hand. The network uses the patterns it has learned ([](jsc:patterns)) and the machines that carry them out.

```iql torches.iql
CRAFT 64 torch
```

CRAFT needs an engine running on the Mainframe, because an engine works out how to make the craft. Without one, the network refuses the statement. What an [engine](jsc:iql_engines_overview) is, and how you start one, is explained there. It also needs a Crafting Computer with the pattern of what you ask for ([](jsc:how_autocrafting_works)).

1. Type CRAFT, a quantity and the item, such as CRAFT 64 torch.
2. Press [[Enter]], then read the reply.
3. Follow the craft with QUERY operations, or in the Operations tab of the Network program ([](jsc:network_interactor)).
4. Take the result with SELECT 64 torch: it is made into the network's storage, not into your hands.

{{table}} shows the replies of CRAFT.

Table: The replies of CRAFT

| Reply | What it means |
| --- | --- |
| `CRAFT queued: <quantity> <item>` | The craft has started. |
| `Network Operations Service unavailable` | No engine runs on the Mainframe. |
| `the network has no running Mainframe` | The network has no Mainframe running. |
| `no pattern crafts <item>` | No recipe on the network makes the item. |
| `unknown item: <name>` | The name is not an item. |

With no quantity, the network makes as many as its stock allows, and the reply shows "all" in place of the number. When it lacks something for the quantity you typed, it makes what it can, and the Operation ends partial or failed and tells you what was missing ([](jsc:when_a_craft_goes_wrong)).

PRIORITY and IF work on a CRAFT as they do on the other actions, so CRAFT 64 torch IF qty < 64 makes more only when you run low ([](jsc:clauses_priority_if_with)). FROM and TO are read, but CRAFT does not use them.

## Crafting by pattern name

Some items have more than one kind under one id, such as a server that is empty, one that is built, or one given its firmware. CRAFT with an item id cannot say which you want, so name the pattern, in quotes, after the quantity.

`CRAFT n PATTERN 'name'` orders what the network's pattern of that name makes. The name matches whatever its case. The statement is refused, saying so, when no pattern has that name, or when patterns of that name make different things. It works in procedures and on every network engine.

## Other ways to ask

You can see what a craft would use before you ask for it, and have the network bring in what is missing, with CHECK CRAFT and FETCH CRAFT ([](jsc:composed_operations)). CRAFT ... ON NETWORK has another network make it ([](jsc:send_receive)).

## If something goes wrong

> [!PROBLEM] Network Operations Service unavailable
> Start an engine on the Mainframe ([](jsc:iql_engines_overview)).

> [!PROBLEM] no pattern crafts <item>
> Teach the network a recipe with a Pattern Encoder ([](jsc:pattern_encoders)), then craft again.

> [!PROBLEM] unknown item: <name>
> Check the spelling, and use the item's id, such as iron_ingot.

> [!PROBLEM] no pattern of the network is named <name>
> Check the pattern's name in the Crafting Manager ([](jsc:crafting_manager)).

> [!SEE] jsc:asking_for_a_craft, jsc:crafting_interfaces
