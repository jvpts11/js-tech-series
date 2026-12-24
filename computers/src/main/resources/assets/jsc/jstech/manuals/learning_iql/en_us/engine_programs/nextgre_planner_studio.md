---
section: engine_programs
order: 408
---
# Nextgre Planner Studio

The Nextgre Planner Studio draws how NextgreIQL plans a craft, and how long each step of the plan takes. Use it when a craft takes longer than you expect, or when you want to tune the planner.

> [!DEFINE] Planner
> The part of NextgreIQL that picks how a craft is made, by weighing the recipes it knows.

## What it needs

1. A computer on the network, with a system with windows, such as Frames XP or newer ([](jsc:the_systems)). It has to be of the Legacy era or newer, with 96 MB of memory for the studio.
2. NextgreIQL running on the network's Mainframe ([](jsc:nextgre_iql)). Any version of it will do.
3. The program itself. It is made by Nextgre and comes on a DVD: look in the chests of abandoned buildings of the Standard era ([](jsc:abandoned_buildings)), or buy it from a Programmer ([](jsc:computer_villagers)). Install it like any program ([](jsc:programs)).

It works when you open it and the bar at the bottom names the engine and your network. The window has four tabs.

Table: The four tabs

| Tab | What it shows |
| --- | --- |
| Explain | The plan of a statement, box by box. |
| Statistics | What the planner has measured on this network. |
| Rules | The planner's rules, which you can switch on and off, and the hints. |
| History | The last plans the planner made. |

## Explain

1. Type a CRAFT or a SELECT, such as CRAFT 64 iron_ingot. You need not write EXPLAIN before it: the studio does.
2. Press [[F7]], or the Explain button, to plan the statement without running it.
3. Read the tree from the top: the first box is what you asked for, and the boxes under it are the steps it needs.
4. Press [[Shift]]+[[F7]], or Explain Analyze, to run it for real. The boxes fill in as the craft goes.

Each box is one step, with its name and its time. Before the craft runs, a box reads "est <n> s", the estimate in seconds (20 ticks make one second). When a model of yours made the estimate, it reads "est <n> s, learned": that is the Plan Coach ([](jsc:ai_forecasts)). After Explain Analyze, it reads "est <n> s, actual <n> s", and while a step runs, the actual time reads "<n> s so far". Two bars in the box draw the two times, so a step that took much longer than planned stands out.

{{table}} shows the text on a box.

Table: The text on a box

| Text | What the step does |
| --- | --- |
| `Craft <item> x<quantity>` | Makes the item from a recipe. |
| `Process <item> x<quantity>` | Makes the item in a machine. |
| `Pull <item> x<quantity>` | Takes the raw items from storage. |
| `Missing <item> x<quantity>` | Nothing on the network holds the item, or makes it. |
| `Index Seek <item> x<quantity>` | Reads the item through the index. |

Under the name, a box says where its step runs: "at a bench, <n> runs" or "on a machine, <n> runs", where a run is the recipe made once. It also says "from <server>" for the server that gives the items, and "<n> steps, <n> at once" when steps run side by side. The hints of the statement are marked on the boxes they changed.

The bar at the bottom shows how long the planning took, as "Planning <n> ms", and the craft, as "Execution <n> s". Beside the tree, PLANS WEIGHED lists each plan the planner weighed, with its cost in ticks. The chosen plan reads "chosen". A plan that a hint ruled out reads "set aside by", and the hint.

A partial plan reads "makes <n> of the <n> asked for". A plan that cannot be made reads "cannot be made: <n> <item> missing".

You can also explain a QUERY with FROM. In place of the tree, it lists the steps of the reading, with what each one read and where ([](jsc:near_data)). A CREATE EXTENSION typed here runs as you typed it.

## Statistics

The Statistics tab shows what the planner has measured on this network. Press Gather Statistics to measure again. The reply reads "statistics gathered: <n> item types on <n> servers, <n> recipes timed".

{{table}} shows the statistics.

Table: The statistics

| Line | What it counts |
| --- | --- |
| Item types indexed | The item types the index knows. |
| Servers | The storage servers the planner knows. |
| Recipes timed | The recipes that have a measured time. |
| Crafts measured | The crafts the planner has measured. |
| Last ANALYZE | "never", or how many minutes ago ANALYZE last ran. |
| <recipe> at a bench, <recipe> on a machine | The measured time of one recipe, as "<n> ticks a run, <n> crafts". |

## Rules

A rule is a choice the planner makes when it weighs plans. Click a rule to switch it on or off for this Mainframe. Rules that other mods add are listed under RULES FROM OTHER MODS.

Table: The planner's own rules

| Rule | What it does |
| --- | --- |
| Weigh machines against benches | Also plans the craft with machine recipes before bench recipes, and keeps the cheaper. |
| Weigh every recipe of the result | Plans the craft once with each bench recipe that makes what was asked for, and keeps the cheapest. |
| Use measured times | Reckons each recipe at the time it was measured to take on this network, rather than at a guess. |
| Count steps that run at once | Reckons steps that do not wait on each other as running side by side. |
| Weigh the fastest servers | Also plans taking the raw materials from the servers that hand them over fastest. |

## Hints

A hint goes after a CRAFT and changes its plan. The Rules tab lists them under the rules, the engine's own and those of other mods. They are explained in full in [the NextgreIQL hints](jsc:nextgre_hints).

{{table}} shows the built-in hints.

Table: The built-in hints

| Hint | Takes a value | What it does |
| --- | --- | --- |
| `PREFER SOURCE <server>` | Yes, a server name | Takes the raw materials from the named server first. |
| `AVOID SOURCE <server>` | Yes, a server name | Takes nothing from the named server while another one has it. |
| `MAX PARALLEL <n>` | Yes, a whole number above 0 | Runs at most that many stages of the craft at once. |
| `PREFER MACHINE` | No | Makes on a machine whatever both a machine and a bench make. |
| `PREFER BENCH` | No | Makes at a bench whatever both a machine and a bench make. |

## History

The Mainframe keeps the last 16 plans NextgreIQL made. Click a plan to show it on the Explain tab. The State column reads "planned", "running", "done" or "fell short", and beside it stand the time the plan was reckoned to cost and the time it took. Until a craft is planned, the History tab says "No plans yet. Every craft NextgreIQL plans is kept here."

## If something goes wrong

> [!PROBLEM] The studio says "No compatible NextgreIQL was found on this network."
> Run NextgreIQL on the Mainframe ([](jsc:engine_services)), and check that the Mainframe is on.

> [!PROBLEM] The studio says "EXPLAIN needs a statement to explain".
> Write a CRAFT or a SELECT in the box first.

> [!PROBLEM] The studio says "EXPLAIN shows the plans of CRAFT, SELECT and a QUERY with FROM".
> Explain one of those three. Other statements have no plan to show, and neither has a short QUERY, with no FROM.

> [!PROBLEM] The studio says "hints change the plan of a CRAFT".
> Put the hint after a CRAFT, not after another statement.

> [!PROBLEM] The studio says "MAX PARALLEL takes a whole number above nought".
> Write a whole number above 0 after MAX PARALLEL.

> [!PROBLEM] The studio says "no server on the network is called <name>".
> Check how the network writes the server's name, with QUERY servers ([](jsc:query_and_select)).

> [!PROBLEM] The studio says "no item is called <name>".
> Check the spelling of the item's name.

> [!PROBLEM] The studio says "nothing on the network knows how to make <name>".
> Teach the network a recipe of that item ([](jsc:pattern_encoders)), or choose another.

> [!PROBLEM] The studio says "every plan for <name> was set aside".
> Look at PLANS WEIGHED to see why each plan was set aside, and take out the hint that did it.

> [!PROBLEM] The studio says "the network could not start the craft of <name>".
> Check that a Crafting Computer of the network is on, and that nothing else holds the items ([](jsc:when_a_craft_goes_wrong)).

> [!PROBLEM] A plan reads "cannot be made: <n> <item> missing".
> The network does not hold enough of that item. Bring the missing items, then explain again.

> [!SEE] jsc:nextgre_iql, jsc:nextgre_hints, jsc:craft_planner
