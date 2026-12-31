---
section: autocrafting
order: 149
icon: jsc:crafting_computer
---
# Asking for a craft

Once the network knows a recipe, you ask for the item, and it does the rest. You can ask from any computer of the network, in the window or the terminal you use for everything else: in the Network window ([](jsc:network_interactor)), in MC-NET's terminal, or in IQL, the network's query language, with CRAFT 512 piston ([](jsc:iql)).

The network plans the craft from the bottom up: what it has, what it must make first, in which order and on which machines. Then it runs the steps. Bench steps run on the Crafting Computer, as many stages at once as its threads allow. Machine steps run on the Crafting Interfaces, each on its own machine ([](jsc:crafting_computers)). When the craft is done, the item is in the network's storage, and you request it as any other.

To see the whole plan before you ask, with every step and what is missing, use the Craft Planner ([](jsc:craft_planner)).

## In the Network window

1. Open the Network window on your computer's desktop, and go to its Crafting tab. It lists what the network's patterns can make.
2. Double-click the item, or select it and press Craft in its details, or press [[Ctrl+Shift+C]]. The Craft dialog opens, and asks for the plan at once.
3. Type the quantity, or step it with the buttons, from 1 item to 99,999 items.
4. Look at the plan: an ingredient in red is one the network has too little of, and a line under the plan says what makes up for it.
5. Press Craft for the whole amount, or Partial for as much as the network can make now.
6. Follow it on the Operations tab, where the craft shows as it runs.

Table: The keys of the Craft dialog

| Key | What it does |
| --- | --- |
| `Enter` | Asks for the whole craft, as the Craft button does. |
| `Backspace` | Deletes the last digit of the quantity. |
| `Escape` | Closes the dialog. |
| `Left` | Chooses another recipe, when the item has more than one. |
| `Right` | Chooses another recipe, when the item has more than one. |

When several patterns make the same item, up to three recipes show side by side, with a line that says how the one you chose differs from the other. The computer remembers your choice for each item, so you choose once.

Table: The texts of the Craft dialog

| The text | What it tells you |
| --- | --- |
| RECIPE | How many patterns make the item, when it has more than one. |
| PLAN - with, then a recipe | The plan, with the recipe you chose. |
| PLAN - raw ingredients | The plan, when the item has no recipe to choose. |
| planning | The plan is being worked out. |
| max, then a number | The largest amount the network can make now, when it is less than you ask for. |
| EST, then seconds | The estimated time of the craft, in seconds. |
| EST followed by two hyphens | There is no estimate yet. |
| Prio, then a level | The craft's priority, changed with the priority button: LOW, MED-, MED, MED+ or HIGH, with MED as the default ([](jsc:priorities)). |

## In the terminal

The Craft tab of the terminal ([](jsc:mc_net)) lists what is RUNNING and what is JUST MADE. It reads "nothing being made" when the network is idle. Choose an item there to open its craft popup, which has the buttons CRAFT, PARTIAL and CLOSE. CRAFT makes the whole craft. PARTIAL makes what the network can make now, and the popup shows that largest amount as "max now". A pattern must be loaded before the terminal can craft: without one, the terminal reads "no patterns loaded" and asks you to load one from a medium under Patterns.

Table: The words of a finished craft

| Word | What it means |
| --- | --- |
| done | The craft made all that it asked for. |
| partial | The craft made part of what it asked for. |
| locked | Another operation held what the craft needed, so the craft timed out waiting. |
| failed | The craft could not be made. |
| dropped | The craft was discarded, as one you cancel is. |

## Pausing and cancelling a craft

Open the craft on the Operations tab of the Network window. Pause holds it: no step begins and no machine is fed, what the machines already hold is finished and counted, and Resume carries it on. Cancel stops it for good: what it had gathered goes back to the network, and what is already inside a machine stays there. You can also cancel it in the Network Manager, on the Mainframe ([](jsc:network_manager)).

## If something goes wrong

> [!PROBLEM] The item is not on the Crafting tab.
> No pattern on the network makes it, or the Crafting Computer that keeps the pattern is off ([](jsc:how_autocrafting_works)).

> [!PROBLEM] A many-step craft fails at one stage.
> That stage ran out of time: its machine has no power, is full, or never gave its output to the Receiving Bus. The craft names the stage ([](jsc:when_a_craft_goes_wrong)).

> [!PROBLEM] The craft shows "locked".
> Another operation held what it needed. Ask again once that operation has settled.

> [!SEE] jsc:iql, jsc:craft_planner, jsc:crafting_manager, jsc:network_manager, jsc:when_a_craft_goes_wrong, jsc:priorities, jsc:operation_states
