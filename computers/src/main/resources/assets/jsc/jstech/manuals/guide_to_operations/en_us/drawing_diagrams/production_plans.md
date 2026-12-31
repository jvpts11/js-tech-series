---
section: drawing_diagrams
order: 701
---
# Plans of production

A plan of production answers a question every factory asks: how many machines do I need? You say what you want and how fast, and Visual Paradox ([](jsc:visual_paradox)) counts the machines, what has to be brought to them and what they leave over. Then it can load the recipes into your machines by itself.

> [!DEFINE] Goal
> A thing you want made, and how many of it a minute.

> [!DEFINE] Step
> One kind of machine with one recipe, or a bench.

> [!DEFINE] Store
> Where a thing comes from, or where what is left over goes. The program draws the stores a plan needs by itself.

```drawing jsc:desktop 97 A plan for 256 rails a minute: eight blast furnaces, and one bench for the rest.
{"system":"jsc:frames_11","windows":[{"program":"jsc:visual_paradox","x":4,"y":3,"w":504,"h":311,"example":"railway,have"}]}
```

## A first plan

1. On the first page, press Production.
2. Press Goal, type the name of the thing and press [[Enter]]. The step that makes it is drawn beside it.
3. Pick the goal, and type in the panel how many you want a minute.
4. Pick a store, and press a recipe under Make it here to make that thing too. Do this until only what you mine or grow comes from a store.
5. Pick nothing, and read the panel: what the plan makes, what it takes, and the machines.

It works when the foot of the window says that everything adds up. The machines you have are beside the ones you need, in red where they are too few.

With JEI or EMI installed there is another way to add a step: leave the plan in front, open a recipe and press its plus button ([](jsc:jei_and_emi)). The Craft Planner can also hand a craft over as a plan, with its Diagram button ([](jsc:craft_planner)).

## How long a step takes

A step goes by the time its recipe tells. You can pick another in the panel, and {{table}} compares them.

Table: The three times of a step

| Time | Where it comes from |
| --- | --- |
| Its recipe | What the recipe says. A recipe of another mod that says nothing counts as 10 seconds. |
| Measured | What the last 40 runs took on your machines, with your upgrades and your pipes. |
| My own | What you type. |

Time it now asks the network for one run and measures it. Use it for machines of other mods, where nobody else can tell.

## What no recipe tells

Free step is for what a player does, such as breaking ore or trading with a villager, and for anything no recipe explains. You say what goes in, what comes out, how long it takes and how often it works.

A whole plan can be a step of another one: Plan, then Another plan as a step. The larger plan asks the smaller one for what it needs.

A goal can also read its number from a table of your database. Pick the goal, choose From a table, and say in how many minutes it has to be ready. When the orders in the table change, the plan changes too.

## Several ways to make it

Ways puts up to three plans side by side: with everything built, with the scarce thing brought from a federated network or made by another recipe, and with only the machines you have. Choose what matters most, and press Use this one.

## Sending it to work

Send puts the plan in your network. The machines need a Crafting Interface ([](jsc:crafting_interfaces)).

1. Press Send. Each recipe has a row, with the machines found and the Crafting Computer that drives them.
2. Leave Load new machines as they appear marked, and a machine you add later gets its recipe as soon as it has an interface.
3. Set when each job starts and stops. It crafts below the first number, until the second.
4. Choose to start with what you have, or to wait for the machines that are missing.
5. Press Send.

No recipe you already have is taken out. As .craft files writes the recipes on the computer's disk instead, to carry on a pen drive ([](jsc:crafting_manager)).

## Building what is missing

Build lists every block of the machines you lack, what the network has of each and what the rest comes down to in raw materials. Craft it all has the network craft them and brings them to the computer. If you mark it, the program also draws where they go, for the Structure Projector.

## Seeing it work

Live compares the plan with what your machines made in the last ten minutes. The step that holds the others back is in red, with what would help: how many more machines, or how much to fetch.

```drawing jsc:desktop 97 The same plan at work. Three blast furnaces cannot keep up with what was asked of eight.
{"system":"jsc:frames_11","windows":[{"program":"jsc:visual_paradox","x":4,"y":3,"w":504,"h":311,"example":"railway,live"}]}
```

## If something goes wrong

> [!PROBLEM] The foot says it eats more than it makes.
> Two steps feed each other and lose something each time round. Bring part of it from a store.

> [!PROBLEM] Send finds no machine.
> The machine has no Crafting Interface against it, or its cable reaches no Crafting Computer ([](jsc:crafting_interfaces)).

> [!PROBLEM] A step says it lacks a router for an input.
> The interface cannot reach the face that input goes in at. Add a Crafting Input Router there ([](jsc:input_routers_and_receiving_buses)).

> [!PROBLEM] Live shows nothing.
> Nothing was made in the last ten minutes, or the plan was not sent. Send it, or ask for a craft.

> [!SEE] jsc:visual_paradox, jsc:craft_planner, jsc:patterns, jsc:autodeckcad
