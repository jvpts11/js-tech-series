---
section: engine_programs
order: 408
---
# Nextgre Planner Studio

The Nextgre Planner Studio is NextgreIQL's own tool. You write queries in it and read their rows, you see everything your databases hold in a tree, and above all it draws how the engine plans a craft and how long each step of the plan takes. Use it when a craft takes longer than you expect, or when you want to tune the planner.

> [!DEFINE] Planner
> The part of NextgreIQL that picks how a craft is made, by weighing the recipes it knows.

## What it needs

1. A computer on the network, with a system with windows, such as Frames XP or newer ([](jsc:the_systems)). It has to be of the Legacy era or newer, with 96 MB of memory for the studio.
2. NextgreIQL running on the network's Mainframe ([](jsc:nextgre_iql)). Any version of it will do.
3. The program itself. It is made by Nextgre and comes on a DVD: look in the chests of abandoned buildings of the Standard era ([](jsc:abandoned_buildings)), or buy it from a Programmer ([](jsc:computer_villagers)). Install it like any program ([](jsc:programs)).

It works when the bar at the bottom says Connected to, the engine's version and your network.

## The window

At the left is the tree of everything the engine keeps: the databases with their tables, columns, views, procedures and backups, the system tables, the jobs, who has a session and the extensions. Right-click anything in it for what you can do with it: read its rows, use its database, write the statement that makes it or drops it, or explain it.

Under the tree are the snippets: statements you use often, ready to put in a query with a click. New from file.. adds one of your own from a .iql file, and the studio keeps it for this computer.

The rest of the window is tabs. Dashboard shows the network's counts and who is connected. Each query is a tab of its own, and so is each plan.

## Writing a query

1. Press New query, or [[Ctrl]]+[[N]].
2. Type your statements. A script may have as many as you like, each ended with a semicolon.
3. Press [[F5]] to run them. With some of it selected, only that runs.
4. Read what came of it below: Data Output has the rows, Messages what the engine answered, and Notices what it wanted you to know.

The limit beside the buttons cuts a long reading short. A column of numbers can be drawn as bars beside the rows. Save the rows... writes them to a .csv file, which Exceed opens ([](jsc:calculator_paint_exceed)). Save keeps the query in a .iql file, and opening a .iql file from the desktop brings it back here.

## Seeing a plan

1. Type a CRAFT, a SELECT or a QUERY, such as CRAFT 64 iron_ingot. You need not write EXPLAIN before it: the studio does.
2. Press [[F7]], or Explain, to plan the statement without running it.
3. Read the drawing from the top: the first box is what you asked for, and the boxes under it are the steps it needs.
4. Press [[Shift]]+[[F7]], or Explain Analyze, to run it for real. The boxes fill in as the craft goes.

A plan opens in a tab of its own with these pages:

Table: The pages of a plan

| Page | What it shows |
| --- | --- |
| Drawing | The plan, box by box. |
| Steps | The same steps as a list, with the time each was reckoned to take, the time it took and how long it waited for its turn. |
| Two plans | This plan beside another one, and which was sooner. |
| Statistics | What the planner has measured on this network. |
| Rules | The planner's rules, which you can switch on and off, and the hints. |
| History | The last plans the planner made. |

Each box is one step, with its name and its time. Before the craft runs, it shows the estimate in seconds (20 ticks make one second). When a model of yours made the estimate, the box says it was learned: that is the Plan Coach ([](jsc:ai_forecasts)). After Explain Analyze it shows the time it took as well. Two bars in the box draw the two times, so a step that took much longer than planned stands out.

{{table}} shows what the box of a step can say.

Table: The kinds of step

| Box | What the step does |
| --- | --- |
| `Craft` | Makes the item from a recipe, at a computer. |
| `Process` | Makes the item in a machine. |
| `Pull` | Takes the raw items from storage. |
| `Missing` | Nothing on the network holds the item, or makes it. |
| `Index Seek` | Reads the item through the index. |

A line under the drawing says what held the craft up: the step that took longest over its plan, how long it waited for its turn, and what a second machine would gain you. The hints of the statement are marked on the boxes they changed.

Plans weighed lists each plan the planner compared, with its cost in ticks and which one it chose. A plan that a hint ruled out is marked set aside. A partial plan makes part of what you asked for, and one that cannot be made names what is missing.

A QUERY has a plan too. In place of the drawing, it lists the steps of the reading, with what each one read and where ([](jsc:near_data)).

## Statistics

Press Gather Statistics to measure the network again. The planner reckons with these numbers, so do it after you add servers, machines or recipes.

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

A rule is a choice the planner makes when it weighs plans. Click a rule to switch it on or off for this Mainframe. Rules that other mods add are listed below the planner's own.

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

The Mainframe keeps the last 16 plans NextgreIQL made. Click a plan to draw it. The State column reads "planned", "running", "done" or "fell short", and a pair of bars shows the time the plan was reckoned to cost and the time it took. Until a craft is planned, it says "No plans yet. Every craft NextgreIQL plans is kept here."

## If something goes wrong

> [!PROBLEM] The bar at the bottom says "Not connected".
> Run NextgreIQL on the Mainframe ([](jsc:engine_services)), and check that the Mainframe is on.

> [!PROBLEM] The studio says "EXPLAIN needs a statement to explain".
> Write a CRAFT, a SELECT or a QUERY first.

> [!PROBLEM] The studio says "EXPLAIN shows the plans of CRAFT, SELECT and QUERY".
> Explain one of those three. Other statements have no plan to show. A short QUERY, such as QUERY prices WHERE price > 1, is explained as the QUERY * FROM it stands for.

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
> Look at Plans weighed to see why each plan was set aside, and take out the hint that did it.

> [!PROBLEM] The studio says "the network could not start the craft of <name>".
> Check that a Crafting Computer of the network is on, and that nothing else holds the items ([](jsc:when_a_craft_goes_wrong)).

> [!PROBLEM] A plan reads "cannot be made: <n> <item> missing".
> The network does not hold enough of that item. Bring the missing items, then explain again.

> [!SEE] jsc:nextgre_iql, jsc:nextgre_hints, jsc:craft_planner, jsc:databases_tables
