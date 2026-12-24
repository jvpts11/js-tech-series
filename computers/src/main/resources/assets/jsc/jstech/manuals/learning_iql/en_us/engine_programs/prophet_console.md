---
section: engine_programs
order: 409
---
# Prophet Reactive Console

The Prophet Reactive Console is where you tell the Prophet Database which stock to keep, and watch it do so. You write each item and its level once. When a level falls, the engine asks the network for what is missing, on its own, whether the console is open or not.

> [!DEFINE] Level
> What the network counts for an item: the amount held, plus the amount on its way.

## What it needs

1. A computer on the network, with a system with windows, such as Frames XP or newer ([](jsc:the_systems)). It has to be of the Legacy era or newer, with 64 MB of memory for the console.
2. The Prophet Database running on the network's Mainframe, in any version ([](jsc:prophet_database)).
3. The program itself. It is made by Prophet and comes on a DVD: look in the chests of abandoned buildings of the Standard era ([](jsc:abandoned_buildings)), or buy it from a Programmer ([](jsc:computer_villagers)). Install it like any program ([](jsc:programs)).

For the engine to make anything, the network has to know how to craft it: it needs a Crafting Computer and a recipe of the item ([](jsc:how_autocrafting_works)).

## The prompt

Type a statement of the Prophet Database at the prompt, then press Check or Apply. Check reads the statement without changing anything, and answers "The statement reads well." when it is right. Apply runs the statement, and so does [[Enter]].

1. Type KEEP torch >= 256 at the prompt.
2. Press Check, and read the answer at the bottom of the window.
3. Press Apply. The answer is "Torch kept at 256 or more".
4. Look at the States tab. In about a second, the new line reads Working, or Holding if the network has 256 torches already.

A statement of any other kind goes on to the normal IQL engine, explained in [the engines](jsc:iql_engines_overview).

## The tabs

Table: The four tabs

| Tab | What it shows |
| --- | --- |
| States | The states the network is held to, one line each. |
| Subscriptions | The watches, each with its number and status. |
| Reactions | What the engine did lately. |
| Settings | How often the engine looks, how much it asks for at once, and whether it reacts. |

## The statements

{{table}} shows what you can type at the prompt.

Table: The statements of the Prophet Database

| Statement | Form | What it does |
| --- | --- | --- |
| KEEP | `KEEP <item> >= <n>` | Keeps at least <n> of the item, counting what is on its way. |
| KEEP with a band | `KEEP <item> BETWEEN <a> AND <b>` | Keeps the level between <a> and <b>. |
| WATCH | `WATCH <item> < <n> DO <statement>` | Runs the statement once, when what the network holds crosses the line. The comparisons are <, <=, > and >=. |
| WATCH with CRAFT | `WATCH <item> < <n> DO CRAFT <item> TO <n>` | Makes the item up to level <n>, when the watch fires. |
| FORGET | `FORGET <item>` | Stops keeping the item. |
| FORGET WATCH | `FORGET WATCH <n>` | Removes watch number <n>. |
| SHOW STATES | `SHOW STATES` | Lists the states and the watches. |

A number is a whole number, zero or more. An upper end in a band only says where the level stops being where it should be: nothing is thrown away to bring it down. The recipe [keep a stock of an item](jsc:recipe_keep_stock) shows a KEEP line at work.

## The States tab

The States tab lists each state, with where it stands and what is being done for it. Click one, and the graph under the list shows how its level went, with the Operations set going for it at the side.

{{table}} shows the columns of the States tab:

Table: The columns of the States tab

| Column | What it shows |
| --- | --- |
| DESIRED STATE | The band, or the minimum, that you asked for. |
| STATE | Where the state stands, as one of the words in the next table. |
| NOW | How much the network holds, and a bar with its place against the band. |
| WORK | How many of the item are on their way, as "<n> on the way", or a dash when none are. |
| LAST REACTION | The last thing done for the state. |

The status of each state is one of these:

Table: The states

| Status | Meaning |
| --- | --- |
| New | Not looked at yet. |
| Holding | In its band, with nothing on its way. |
| Working | Work is on its way to bring it into its band, or to keep it there. |
| Cannot hold | Below its band, and nothing could be set going. |
| Over | Above its band. Nothing is thrown away to bring it down. |
| Armed | A watch, waiting for its condition. |
| Fired | A watch that fired, and waits for its condition to stop. |

When the level is below its band, the engine asks the network for the difference as a craft. If nothing could be set going, the state reads Cannot hold. The engine tries again after 600 ticks (30 seconds), and waits twice as long each time it fails again, up to 8 minutes.

A state above its band, with nothing on its way, reads Over. With work on its way, it reads Working.

## The Subscriptions tab

The Subscriptions tab lists the watches ([](jsc:prophet_watch)). Each watch shows its number, its status, Armed or Fired, and how many times it fired, as "fired <n> times". Press Forget to remove a watch. The number is the one that FORGET WATCH uses.

## The Reactions tab

The Reactions tab lists what the engine did lately, with how long ago, as "<n> s ago" or "<n> min ago". It keeps at most 32 reactions.

{{table}} shows the reactions.

Table: The reactions

| Reaction | What happened |
| --- | --- |
| asked for <n> <item>, Operation <id> | The engine asked the network for a craft, which is now an Operation. |
| nothing on the network makes <item> | The engine wanted an item that no recipe on the network makes. |
| watch <n> fired: <answer> | A watch fired, and its statement ran. |
| watch <n> fired, and was refused: <reason> | A watch fired, but its statement was refused. |
| watch <n> fired with nothing to make | A watch fired, and there was nothing to make. |

## The Settings tab

The Settings tab sets how often the engine looks at the network, how much it asks for at once, and whether it reacts at all.

Table: The settings

| Setting | Choices | Default |
| --- | --- | --- |
| Look at the network every <n> s | 1, 2, 5 or 10 seconds | 1 second (20 ticks) |
| Ask for at most, in one craft | 64, 256, 1,024 or 4,096 items | 1,024 items |
| React to changes | On or Paused | On |

When React to changes is Paused, the engine makes no reactions at all. The states are still shown.

## If something goes wrong

> [!PROBLEM] The console says "No compatible Prophet Database was found on this network."
> Run the Prophet Database on the Mainframe ([](jsc:engine_services)), and check that the Mainframe is on.

> [!PROBLEM] The statement is refused: "syntax: KEEP item >= n, or KEEP item BETWEEN a AND b".
> Write a KEEP line in one of these two forms.

> [!PROBLEM] The statement is refused: "syntax: WATCH item < n DO statement (the comparison one of <, <=, >, >=)".
> Write one of the four comparisons, with a space on each side, and put DO before the statement.

> [!PROBLEM] The statement is refused: "syntax: FORGET item, or FORGET WATCH n".
> Write FORGET with an item, or FORGET WATCH with a number.

> [!PROBLEM] The statement is refused: "no item is called <name>".
> Check the spelling of the item's name. You can write the name the game shows, such as Tin Ingot, or its id.

> [!PROBLEM] The answer is "<name> is the name of several things: <ids>; write the id of the one you mean".
> Two mods have an item of that name. Copy one of the ids listed, and write the statement again with it.

> [!PROBLEM] FORGET is refused: "<name> is not kept".
> Forget only an item that a KEEP line keeps. SHOW STATES lists them.

> [!PROBLEM] FORGET WATCH is refused: "no watch is numbered <n>".
> Write SHOW STATES to see the number of each watch.

> [!PROBLEM] The Reactions tab says "watch <n> fired, and was refused: <reason>".
> Forget that watch with FORGET WATCH, then set it again with a statement that works.

> [!PROBLEM] A state reads Cannot hold.
> Read its last reaction. Teach the network a recipe of the item, or store the items the craft needs, then wait for the next try.

> [!PROBLEM] The Reactions tab stays empty, and no state reacts.
> Open the Settings tab and set "React to changes" to On.

> [!SEE] jsc:prophet_youriql, jsc:prophet_watch, jsc:recipe_keep_stock
