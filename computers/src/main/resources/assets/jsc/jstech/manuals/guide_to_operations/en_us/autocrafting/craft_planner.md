---
section: autocrafting
order: 148
---
# The Craft Planner

The Craft Planner is a program that shows you a craft before you make it. You pick an item from the network's craft catalogue, and it shows the whole plan: each step, each ingredient and how many stages it takes. It is the quickest way to learn why a craft would come up short, and what you still have to gather.

The network works out the catalogue and the plan, so they show what the network holds now, counting what the networks federated with yours keep for its orders. The Craft button sends the same request as the terminal and the Network window ([](jsc:asking_for_a_craft)).

The Craft Planner is Autodeck's, a program of the Standard era, and it does not come with any system. Its DVD turns up in the abandoned buildings of that era ([](jsc:abandoned_buildings)), and a Programmer may sell it from the fourth level on ([](jsc:computer_villagers)). If your network's Mirror holds it, you install it by name instead. It needs a system with windows: Frames XP or newer, one of Quince's, or a Linux, BSD or UNIX desktop ([](jsc:programs)). It runs on any kind of computer, and it plans with the network that computer is joined to.

## Planning a craft

1. Type part of the item's name in the search box.
2. Pick the item from the list.
3. Set how many you want with the minus and plus buttons, up to 100,000 items. They step faster as the number grows.
4. Read the plan: the stages, and the ingredients with what the network has.
5. Press Craft to start the craft, or Print to take the list with you.

{{table}} shows the texts of the Craft Planner.

Table: The texts of the Craft Planner

| The text | What it means |
| --- | --- |
| search item | The box where you type to find an item in the catalogue. |
| no match | The search finds no item of that name. |
| Pick an item to plan. | Nothing is chosen yet, so there is no plan. |
| planning | The plan is being worked out. |
| No pattern on the network makes this. | No recipe is known for the item, so there is no plan. |
| Craftable, in green | The network can make the item from what it holds now. |
| Partial | The plan cannot run whole, though no ingredient is missing. |
| Missing 1, in red | The network lacks 1 of the ingredients, named beside it. Craft stays grey until the network holds them all. |
| A name, then short | The ingredient the network lacks. When several are missing, the line reads the name and "and N more short": N more ingredients are missing too. |
| max, an amount, and a stage count | The largest amount the network can make now, and the number of stages it takes. |
| Steps and Tree | The button that switches between two views of the plan: the stages in order with the ingredients, and the craft tree. |
| STAGES | The steps of the plan, in the order they run. |
| INGREDIENTS | The raw ingredients, each with the amount needed and what the network has. |
| have 12 | The network holds 12 of that ingredient. |
| need 16, have 15, in red | The network holds 15 of the 16 the plan needs of that ingredient. |
| raw | In the tree, a raw material, with no recipe of its own. |
| machine x3, bench x2 | How many times a step runs on a machine, and how many times it runs on a bench. |
| Craft, then a number | The button that starts the craft, with how many it asks for. |
| Print | Prints the plan on the computer's printer. |
| Diagram | Opens the craft as a plan of production in Visual Paradox ([](jsc:production_plans)), on a computer that has it. |

"max" is the most the network can make at this moment. The planner works out plans of up to 64 steps deep, far deeper than any item of the game needs, and it cuts a recipe that depends on itself, so a plan never goes round in circles. The tree draws the first levels of that depth.

Print uses the printer linked to the computer ([](jsc:printers)). It sends the plan to that printer as a shopping list: the target, the stages, each ingredient with what you need and what the network holds, and what is missing, each missing line on a grey band, with the machine and the time it was printed.

## If something goes wrong

> [!PROBLEM] The list says "no recipes here".
> The computer is on no network, or its network has nothing that crafts. Join it to the network ([](jsc:first_network)).

> [!PROBLEM] The screen says "No pattern on the network makes this."
> Add a pattern for the item, as a bench, machine or multi-stage pattern ([](jsc:patterns)). If a pattern for it is loaded, the Mainframe's engine is stopped: start it again ([](jsc:engines)).

> [!PROBLEM] An ingredient shows what the plan needs and what the network has, in red.
> Stock more of that ingredient, and plan the craft again. If a machine could make it, give the network its pattern.

> [!SEE] jsc:asking_for_a_craft, jsc:patterns, jsc:when_a_craft_goes_wrong, jsc:crafting_manager
