---
section: buses_and_eras
order: 125
---
# Buses by era

Each era of hardware has its own buses. A newer bus carries more and has more settings, so this page is the one to read before you make one. The bench of each era makes that era's buses ([](jsc:electronics_workbench)), and in creative each one is in the tab of its era.

{{table}} shows the bus items of each era.

Table: Bus items by era

| Era | Import Bus | Export Bus | External Storage Bus |
| --- | --- | --- | --- |
| Vintage | Vintage Import Bus | Vintage Export Bus | Vintage External Storage Bus |
| Legacy | Legacy Import Bus | Legacy Export Bus | Legacy External Storage Bus |
| Transition | Transition Import Bus | Transition Export Bus | Transition External Storage Bus |
| Standard | Import Bus | Export Bus | External Storage Bus |
| Advanced | Advanced Import Bus | Advanced Export Bus | Advanced External Storage Bus |
| Exa | Exa Import Bus | Exa Export Bus | Exa External Storage Bus |

The next table shows how fast the Import Bus and the Export Bus of each era move, in items a tick (it/t), and what their window can set. A tick is the game's beat, and 20 ticks make a second.

```table
{"caption": "Speed and features by era", "heads": ["Era", "Speed", "What the window can set"], "rows": [[{"words": "Vintage"}, {"amount": 1, "unit": "it/t"}, {"words": "No filter: an Export Bus sends the one item in its cell, and an Import Bus takes what it finds first."}], [{"words": "Legacy"}, {"amount": 8, "unit": "it/t"}, {"words": "A filter of up to 5 items, ONLY THESE or ALL BUT THESE, and one keep and one max for the whole bus."}], [{"words": "Transition"}, {"amount": 16, "unit": "it/t"}, {"words": "A filter of up to 5 items, each with its own keep and max."}], [{"words": "Standard"}, {"amount": 32, "unit": "it/t"}, {"words": "A filter, a keep and a max for the whole bus, a priority and conditions."}], [{"words": "Advanced"}, {"amount": 64, "unit": "it/t"}, {"words": "Everything Standard has, plus up to 4 tags and loose matching."}], [{"words": "Exa"}, {"amount": 128, "unit": "it/t"}, {"words": "Everything Advanced has."}]]}
```

> [!DEFINE] Filter
> The list of up to five items, fluids or chemicals that a bus is told to move.

> [!DEFINE] Tag
> A group of items with a shared name, such as c:ores. A bus can list a tag in place of single items.

> [!DEFINE] Keep
> How many of an item stay in the block the bus faces: an Import Bus leaves that many there, and an Export Bus fills the block up to that many.

> [!DEFINE] Max
> The most items one move takes. Zero means as many as the speed allows.

How each setting works is on the pages about filters ([](jsc:bus_filters_and_tags)), amounts and priority ([](jsc:bus_keep_max_and_priority)), and conditions ([](jsc:bus_conditions)).

## The cable counts too

A bus's speed is the lower of two numbers: what its era allows, and what its cable carries. A Standard Import Bus on a Standard access cable moves 32 items a tick. On a Legacy access cable it moves 16 items a tick, because that cable carries no more. On a cable of its own era, a bus always moves at its full speed.

```table
{"caption": "What a cable carries", "heads": ["Era", "Access line", "Backbone line"], "rows": [[{"words": "Vintage"}, {"amount": 4, "unit": "it/t"}, {"amount": 16, "unit": "it/t"}], [{"words": "Legacy"}, {"amount": 16, "unit": "it/t"}, {"amount": 64, "unit": "it/t"}], [{"words": "Transition"}, {"amount": 64, "unit": "it/t"}, {"amount": 256, "unit": "it/t"}], [{"words": "Standard"}, {"amount": 128, "unit": "it/t"}, {"amount": 512, "unit": "it/t"}], [{"words": "Advanced"}, {"amount": 256, "unit": "it/t"}, {"amount": 2048, "unit": "it/t"}], [{"words": "Exa"}, {"amount": 1024, "unit": "it/t"}, {"amount": 8192, "unit": "it/t"}]]}
```

A bus mounts only on these two lines, access and backbone, and only on a cable of its own era or an older one. The SPEED row of its window shows the speed it has where it is, and what the cable carries.

The External Storage Bus has no speed of its own, because it moves nothing itself. The network reaches its inventory at one tenth of what the cable carries, and at least 1 item a tick. Its settings are different too, and its own page explains them ([](jsc:external_storage_bus)).

## If something goes wrong

> [!PROBLEM] The bus moves fewer items than the table says.
> Look at the SPEED row of its window. If the cable carries less than the bus, lay a cable of the bus's own era ([](jsc:data_cables)). If the speed there is right, the Mainframe is what is slow: each move of a bus is an Operation, and it waits its turn with the others ([](jsc:states_and_queues)).

> [!PROBLEM] The window does not have a setting you read about.
> The bus is of an older era than that setting. Use a bus of the era that has it.

> [!SEE] jsc:buses, jsc:eras
