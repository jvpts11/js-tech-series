---
section: engine_choice
order: 399
icon: jsc:mainframe
---
# The Prophet Database: keeping a level

The Prophet Database is the engine that keeps a level for you. Instead of asking for a craft each time, you write KEEP steel_ingot >= 10000 once. The engine then works out what it must make to keep that many steel ingots on the network, and asks for it.

> [!DEFINE] State
> A level the engine is told to keep, written as one KEEP statement.

> [!DEFINE] Band
> The range between a lower and an upper level, which a state keeps.

> [!DEFINE] Watch
> A statement that waits for a condition, then runs one action when the condition comes true.

You install it on the Mainframe from its floppy ([](jsc:engine_services)), and it runs in every era. It is the heaviest engine on a Mainframe's memory, with 96 MB, four times what the Midsoft IQL Server holds. To keep a level, the network must also be able to craft the item ([](jsc:how_autocrafting_works)).

{{table}} shows the version for each era.

Table: Prophet Database versions by era

| Era of the Mainframe | Prophet Database version |
| --- | --- |
| Vintage | 7 |
| Legacy | 9i |
| Transition | 11g |
| Standard | 12c |
| Advanced | 23ai |
| Exa | 26ai |

Its tools are the Prophet Reactive Console ([](jsc:prophet_console)) and Prophet IQL Developer ([](jsc:prophet_developer)). It also keeps views and procedures. It says what it did in a sentence, as "Table created." or "3 rows updated.", and numbers its refusals ORA. Its other features, each from the version it came in, are in [](jsc:prophet_features).

## The statements

Table: The statements of the Prophet Database for states

| Statement | What it does |
| --- | --- |
| `KEEP item >= n` | Keeps at least n of the item. |
| `KEEP item BETWEEN a AND b` | Keeps the item within a band, from a to b. |
| `WATCH` | Runs an action once when a condition comes true ([](jsc:prophet_watch)). |
| `FORGET item` | Stops keeping the item. |
| `FORGET WATCH n` | Removes the watch with that number. |
| `SHOW STATES` | Lists the kept states and the watches in a table. |

Any other statement goes to the core language unchanged.

Type these in the prompt of the Prophet Reactive Console, on a desktop computer of the network. At an ordinary prompt, iql knows only SHOW STATES of them. A Sigma program can send them all ([](jsc:iql_library)), so a network with no desktop can still have its levels kept.

## Keeping a level

1. Open the Prophet Reactive Console.
2. Type KEEP, the item, >= and a number, and press Check to have it read without changing anything.
3. Press Apply. The answer names the item and its level.
4. Look at the States tab. Within a second or so the state is Holding or Working.

```iql keep_steel.iql
KEEP steel_ingot >= 10000
KEEP Tin Ingot >= 128
```

{{table}} shows the ways to name the item.

Table: The ways to name the item

| You write | Example | Means |
| --- | --- | --- |
| Its full id | `jscore:tin_ingot` | That item exactly. |
| Its short name | `tin_ingot` | The item of that name, whichever mod it comes from. |
| The name the game shows | `Tin Ingot` or `"Tin Ingot"` | The item shown with that name, in any capitals. |

A name of several words needs no quotes. The game shows names in the server's language, which is English on a server of its own, and yours in a world you play alone.

Two mods can have an item of the same name, such as the Steel Ingot of the series and the one of Mekanism. Then the engine takes the one the network can make, and next the one it holds. When that still leaves several, the answer names their full ids, and you write the one you mean.

The >= must stand as a word of its own, with spaces around it. With BETWEEN, the upper number must not be below the lower number.

Numbers are whole numbers written in digits, with no minus sign. The answer says that the item is "kept at" a level "or more", or "kept between" two levels.

Keeping the same item again replaces its band.

## The band and Over

KEEP BETWEEN makes the engine craft when the level falls below its band. The upper number only shows where the level stops being right. Nothing is thrown away to bring a level down, so going over the band is never corrected by removing items.

## How the engine keeps a level

Each time it looks, the engine counts what the network holds and what is already on its way. Work on its way is an Operation that has started and not yet finished.

When the level is below its band, the engine asks the network to craft what is missing. It asks for at most one batch per craft, and the batch size is a setting. The request goes through the network's crafting door, under the name Prophet Database.

If nothing on the network can make the item, or the craft fails, the state shows Cannot hold. The engine tries again after 30 seconds, and waits twice as long each time it fails again, up to 8 minutes.

## The settings

The Prophet Reactive Console sets three things for this engine ({{table}}).

Table: The settings of the Prophet Database

| Setting | Choices | Default |
| --- | --- | --- |
| How often it looks | Every 1, 2, 5 or 10 seconds | 1 second |
| Largest batch per craft | 64, 256, 1,024 or 4,096 items | 1,024 items |
| Reacting | On or paused | On |

The engine reacts only while it runs, so a stopped or replaced engine stops reacting.

The states and the watches are saved with the Mainframe. The engine keeps 48 level samples for each state's graph, the 32 latest reactions, and up to 4 Operations for each state in the console.

## If something goes wrong

> [!PROBLEM] The answer is "syntax: unknown verb: KEEP".
> You typed it after iql at a prompt, or the network runs another engine. Type it in the Prophet Reactive Console, on a network that runs the Prophet Database.

> [!PROBLEM] The answer is "syntax: KEEP item >= n, or KEEP item BETWEEN a AND b".
> Write KEEP with >= and a number, or with BETWEEN and its two numbers.

> [!PROBLEM] The answer is "no item is called" and the name you typed.
> Check the spelling of the name. Hover over the item to see the name the game shows.

> [!PROBLEM] The answer says the name is the name of several things, and lists their ids.
> Write KEEP again with the full id of the one you mean.

> [!PROBLEM] A state shows Cannot hold.
> Read what the engine did last in its row. Teach the network a recipe for the item, or give the craft the materials it lacks, then wait for the next try.

> [!PROBLEM] A state shows Over.
> Nothing is wrong. The engine does not remove items to bring a level down.

> [!SEE] jsc:prophet_watch, jsc:prophet_console
