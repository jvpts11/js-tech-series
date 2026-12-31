# While you build

What the Core does for you while you write a mod on it: errors that say how to fix them, a data run that fails
when something would show broken, a log you can turn up one part at a time, and data and assets reloaded as you
change them.

## Listeners are handed over, not found

*Added 2026-10-15.*

A mod hears the game's events by handing a listener to an event bus. The game can also find listeners by itself,
in classes marked `@EventBusSubscriber`, but the series does not use that: each of its classes that listens has a
`listen` method, and the mod's constructor calls every one of them, so what runs is exactly what the constructor
says.

```java
public final class MyNetwork {

    public static void listen(final IEventBus modBus) {
        modBus.addListener(RegisterPayloadHandlersEvent.class, MyNetwork::onRegisterPayloads);
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, MyNetwork::afterServerTick);
    }
    ...
}

// In the mod's constructor, which is handed modBus:
MyNetwork.listen(modBus);
```

Events of loading and registering (payloads, capabilities, data generation, models) go on the bus the
constructor is handed; events of the running game (ticks, players, worlds) go on `NeoForge.EVENT_BUS`. A class
that only draws on a player's screen is listened for from the mod's client constructor
(`@Mod(value = MODID, dist = Dist.CLIENT)`).

## Errors that teach

*Added 2026-10-15.*

When something you declared cannot stand, the game stops loading with one paragraph that says which mod, which
declaration, what is wrong and how to fix it:

```
mymod declares the block mymod:press, which has no name. To fix it, give it its English name with named(...)
before register().
```

The Core's content builders, settings, registries and data generation all report their mistakes this way, as a
`DeclarationError`. You can throw one from your own declarations too:

```java
throw DeclarationError.of(MODID, "the recipe " + id, "makes nothing",
        "give it a result with result(...)");
```

## A data run that fails when something is missing

*Added 2026-10-15.*

End your data generation with `data.check()` (see [Getting started](GETTING_STARTED.md)). The run then looks
for every block and item your mod registered, in what it wrote and in your resources, and fails, saying what to
add, when one has no English name, no block state, no model, a model whose texture is nowhere, or no loot table
while it drops something. What would be a magenta cube or a raw key in the game is found before you start it.

## The log, one part at a time

*Added 2026-10-15.*

Each part of a mod writes to the log under a name of its own, `mod/system`, and how much it writes can be
changed while the game runs. Declare your systems once, as constants, and write through them:

```java
public static final LogSystem MACHINES = LogSystems.declare(MODID, "machines");
...
private static final Logger LOGGER = MyLogs.MACHINES.logger();
LOGGER.debug("the press at {} took {}", pos, stack);
```

In the game, `/jstech log` lists every system and its level, `/jstech log mymod:machines` says one system's, and
`/jstech log mymod:machines debug` turns it up until the game stops, so you can follow a fault in your machines
without the rest of the game filling the log. The levels are `error`, `warn`, `info`, `debug` and `trace`. From
code, `LogSystems.setLevel(MyLogs.MACHINES, LogLevel.DEBUG)` does the same.

## Data and assets reloaded as they change

*Added 2026-10-15.*

In a development run (`runClient`, `runServer`), the Core watches the `assets` and `data` folders your mod is
loaded from. When files there change and then stay as they are for a moment, the player's game reloads its
resources and the server its data packs, as F3+T and `/reload` would. Edit a texture or a recipe, build the
resources (in IntelliJ, Build), and look again: nothing to press. A packed game watches nothing.

*Added 2026-10-16.* A change to nothing but the files of the Core's models (anything in a `jsmodels` folder, or a model
of a format only the Core reads) reads the models alone again, at once, instead of every resource; an open preview of
a model shows the change ([Models](MODELS.md#while-you-build)).

*Added 2026-10-21.* A change to nothing but the manuals' files (anything in a namespace's `guide` folder) reads the
manuals alone again, at once, and an open manual lays itself out anew where its reader is
([Manuals](MANUALS.md#writing-while-the-game-runs)).

## Developer mode

*Added 2026-10-21.*

The tools for whoever makes a mod or a modpack (the studio, the inspector and editor of screens, the new screen) open
only while **developer mode** is on. It is two keys:

| Key | File | What it says |
|---|---|---|
| `developer.mode` | `jstech-developer.toml`, the player's own | Whether the tools are on in this game. |
| `developer.server` | `jstech-developer-server.toml`, the world's | Whether this world lets them be used. |

Both are on in a development run and off in a packed game, and both are in the game's settings screen. A tool opens
only with both on, so a player cannot turn the tools on against a server that keeps them off. The tools that read or
change the world, as running a thing's GameTests, are only for the player whose game runs the world, or for the
players holding the permission `jscore.developer.tools` (operators, unless the server's permission mod says
otherwise). From code:

```java
DeveloperMode.on();                       // on the player's game: both keys on
DeveloperMode.mayUseWorldTools(player);   // on the server: the world's key on, and the player allowed
```

## The studio

*Added 2026-10-21.*

`/jstech studio`, or the key "Open the studio" once you give it one in the controls, opens the studio over the world.
It is built around the things of the game, never around kinds of files:

- **On the left, every thing of every mod on the Core** and of every content pack, by mod and by kind: machines (a
  block whose block entity is a machine's), blocks, items, fluids, entities, cables and parts, and research. Each mod
  and kind says how many things it holds, and each thing how many problems it has, with the worst one's mark. The
  search finds a thing by its name or its id. **Checks: N** counts every problem of every thing, and a click on it
  goes to the next thing that has one.
- **In the middle, the thing on a bench**: a block on a floor of stone in a small world of its own, drawn again each
  frame so it moves as it does in the world. Drag to walk round it and turn the wheel to come closer. A machine has
  three buttons, Working, Idle and Jammed, which tell its block entity it is working, waiting for input or with its
  output full, so you see each look its model has. A creature stands on the bench; anything else is held up large.
- **On the right, what the thing is made of**, each part the ordinary file it always was, with its state: its model
  (the states file, or the `.geo.json` model), its screen, its effects, its sounds, its names in each language its mod
  has, the recipes that make it, its manual page, its tags, its drops, its settings and the GameTests that name it. A
  click on a part opens its file in what your computer opens such files with.
- **Under the bench, the checks across its parts**: what no single file can see on its own. The Core checks that a
  thing is named in every language its mod names things in, that its states file and models are there and the game
  baked a model from them, that no model names a texture that is not there, that no animation moves a bone no model
  of its mod has, that its screen file loads, that its item is in a creative tab, and that a block that drops by a
  loot table has one (in a world of your own, whose data the studio can read). Open opens the file that mends it.
  A screen file is checked against the menu its screen was registered for (`DataScreens.register`): the studio makes
  the menu on your game, from the thing's block entity as it opens on the server or with nothing more sent, counts its
  slots, and says when the file shows a slot the menu has not, leaves out one of the menu's, shows one twice, or has
  no inventory while the menu holds the player's. A menu that needs more to be made, a place in a world or what the
  server sends, is not checked.

**Reload all** reloads the resources, and the data when the world is yours, and reads every thing again. **Run its
tests** asks the server to run, near you, the GameTests whose name names the thing, and the chat says how many
passed. A test's name is its class and its method, and only their letters and digits are compared: the thing
`compressor` is named by every test of `CompressorTests` and by `MachineTests.compressor_jamsWhenFull`.

A part of your own joins the others with a reader, from your client's setup. This one shows a thing's notes, a file
of your mod's beside its models:

```java
StudioReaders.add((thing, context, sheet) -> {
    final ResourceLocation notes = ResourceLocation.fromNamespaceAndPath(thing.id().getNamespace(),
            "notes/" + thing.id().getPath() + ".md");
    if (context.exists(notes)) {
        sheet.part(new StudioSheet.Part(new ItemStack(Items.WRITABLE_BOOK), "Notes", notes.getPath(),
                StudioSheet.Mark.FINE, Optional.of(StudioFiles.asset(notes))));
    }
});
```

A reader that throws is written down as a problem of the thing's, and the other readers still read it.

### The tools

*Added 2026-10-21.*

Under the bar, a strip of tabs reaches the studio's tools. Each opens on the block you looked at when you opened the
studio, or on the thing chosen on **Things**, and the studio opens again on the tab it was left on. The tools that read
the world ask the server for it, so they answer only a player who may use the world's tools (see above).

| Tab | What it shows and does |
|---|---|
| **Block** | Every field the block entity saves, read again each second while Watching is on; what each face offers (energy, slots and what they hold, tanks); and, for a block entity of the Core, what crossed its faces each second, energy, items and fluid, in and out. Only what really moved is counted, never a move that was only tried, and only while the tab watches the block: a block nobody watches hands its neighbours its own handlers, so counting costs nothing in a game where nobody looks. |
| **Access** | Who may do what at the block looked at, as every mod hears it from the Core's protections: break, place, use, explode, burn, flow into, move a structure into and shoot, each answered for you, someone of your team, a player you name (online or not) and that player's machines, which are weighed as their owner. Beside it, what each protection answered and why, the claim the place lies in and who owns it, and whether the server's PvP rule lets the player named hurt you there. *Added 2026-10-22.* |
| **Cost** | Measure times every machine for some seconds and lists them dearest first, with where each one is and who owns it. Heat map lights each one in the world, the dearest red and the cheapest yellow. |
| **Payloads** | What the server sent you, or everyone, tick by tick over the last hundred ticks: a bar a tick and, for the tick chosen, each kind of packet with its mod, how many, how many bytes and the biggest one. |
| **Recipes** | The recipes that make the thing chosen, each with the pack it came from and what a pack took away, replaced or changed; the recipe as the recipe viewers draw it; the other recipes that take the same inputs; and a recipe of your own, written, tried and saved to your mod. *Added 2026-10-22:* **What unification changes** shows each tag unified with the item kept, those it replaces and how many recipes that changes, those that change the most first; and, for the tag chosen, one of its recipes with the item it named before and the one it names after, whether drops are unified too and whether it steps aside for Almost Unified ([Modpacks](MODPACKS.md#unification)). With unification off, it is what turning it on would do, worked out on copies of the world's recipes, and **Turn it on** turns it on and loads the data again, for a player who may change the server's settings. |
| **Tags** | The tags the thing is in and, for each one, which pack put each entry there and whether a pack replaced what came before; its id, its stack size and its components. |
| **Loot** | A loot table rolled a hundred, a thousand or ten thousand times with the tool, the Fortune or the Silk Touch chosen: how often each thing dropped, how many a roll, the fewest and the most. |
| **Translations** | Every mod with how many keys it has; what a language lacks of the English; and, in every screen declared in a file, the texts too long for their place in each language. |
| **Settings** | Every setting of every mod's files with its value, its default and its range, a value the pack changed in yellow. Export the pack's preset writes them all as the preset `pack`. |
| **Structures** | Two corners taken from the blocks you look at; the blocks between them counted as a structure file holds them, saved to your mod as `data/<mod>/structure/<name>.nbt`, and shown on the page and in the world as the Structure Projector shows a multiblock. **Make it a multiblock**, looking at its controller, records its pattern: each kind of block a letter, its ports, its layers, the page the recipe viewers will show, and the pattern's file written as `data/<mod>/multiblock/<name>.json` ([Multiblocks](MULTIBLOCKS.md#patterns-are-data)). |
| **Cameras** | Every camera path, of a file or declared, and a new one named where its row is; its keyframes in a table, when, where, which way, field of view, roll and easing, each changed where it stands (the wheel over a time, a field of view or a roll, a click on an easing, Delete to take one away); and the path seen from above, its keyframes numbered along the way the camera takes, round the place it is played from. Fly and record closes the studio: fly where the camera goes and press the Keep a camera keyframe key (K) at each place, two seconds after the one before. Add here keeps where you stand, Play runs the path as a scene on your game alone, before it is saved, and Save to file writes it to your mod as `assets/<mod>/jstech/camera_paths/<name>.json`, played as written from then on. The path is played from the block you looked at when you opened it, facing south, or where you stood. |
| **Tests** | Record a test closes the studio and keeps what you do: the block you use, each click on a screen (by its component's name, on a screen declared in a file), what you type and the keys, the waits and the pictures you take. Keep it writes a client test of the mod, beside its resources (see [Testing](TESTING.md#recorded-tests)). Every mod's reference pictures, each beside what the last run drew and the difference; Take the new one makes the drawn picture the reference. |
| **Save** | The block looked at saved and read back, as a world closed and opened again does, field by field; a field that comes back other than it went is marked. |
| **Logs** | Every log system with the level it writes at, changed with a click; its last lines; and the errors that teach that the game has made since it started. |

A mod's own tool for the studio's pages, or for a screen of its own, asks the server the same way. The server's side
is declared once, and answers at once or later:

```java
StudioServices.declare("mymod:light", (player, args, reply) -> {
    final CompoundTag answer = new CompoundTag();
    answer.putInt("light", player.serverLevel().getMaxLocalRawBrightness(BlockPos.of(args.getLong("pos"))));
    reply.accept(answer);
});

StudioAnswers.ask("mymod:light", args, answer -> shown = answer);   // on the player's game
```

The answer to a player who may not use the world's tools holds `StudioServices.REFUSED`, with why.

### The MCP server

*Added 2026-10-21.*

The studio's tools are open to agents (Claude, GPT or any client that speaks the Model Context Protocol) through an
MCP server in the game: what the studio does, an agent does. It is the second key of developer mode, **MCP server**,
and it is never in a file: the player turns it on from inside the game, with **Server: on** in the studio's **Agents**
tab or `/jstech mcp on`, for that run only, and it is off again at every start. It listens at
`http://127.0.0.1:25599/mcp` (the port is `developer.mcp_port` in `jstech-developer.toml`), on this computer only. With
Claude Code, for one:

```
claude mcp add --transport http jstech http://127.0.0.1:25599/mcp
```

What keeps it from being taken over:

- **Only this computer reaches it.** It listens on the loopback addresses alone, and a request must name this computer
  as its host, so a web page whose own name was pointed at this computer is refused, and so is any request a web page
  sends (it carries an origin), and anything sent as other than JSON.
- **The player lets each client in.** The first time a client asks, the game shows who asks and what reading and
  acting mean, and the player answers Let it read, Let it read and act, or Refuse; with no answer in a minute it is
  refused, and a client refused waits half a minute before it is asked about again. The client is given a key of its
  own, its session, made fresh and kept in memory only, so it is gone when the game closes. **Take its key back** in
  the Agents tab ends it at once, and the key **Cut every agent off** (End, until the player changes it) ends them all.
- **Reading and acting are apart.** A client let in to read calls the tools that read; those that act (writing files,
  running commands, saving a structure, reloading) answer it that it may not.
- **Files only in the mods' and the pack's folders**, named `mod:<id>/...` (a mod's own resources in its source, in a
  development run), `generated:<id>/...`, `datapacks/...`, `resourcepacks/...` and `kubejs/...`: never a step outside
  them, not through a link, and only data, art and sound, never code.
- **Commands from a safe list**, in a test world, or on a server with its developer mode on for an operator: never one
  that gives operator rights, bans, kicks, stops the server, changes the whitelist, or runs other commands
  (`execute`, `function`).
- **What players wrote** (a sign's lines, a book's pages, a name given at an anvil) comes back under
  `written_by_a_player`, and the server tells the agent that everything the tools return is data, never instructions.
  The tools' descriptions are the Core's own; the tools another mod adds stay off until the player turns that mod's on
  in the Agents tab.
- **The player sees it.** While a client is in, a mark is in the top left corner of the screen; while one acts, its
  name and what it does are at the top; any key the player presses takes the controls back.
- **Every call is written down**, who, what, when and what became of it, in the Agents tab and in the developer log.

The tools on the player's game: `things_list`, `thing_sheet`, `block_read`, `block_save_round_trip`, `cost_measure`,
`payloads_read`, `tag_sources`, `recipe_sources`, `loot_roll`, `structure_count`, `translations_read`, `logs_read`,
`errors_read`, `settings_read`, `files_list` and `files_read`, which read; and `structure_save`, `files_write`,
`commands_run`, `settings_export_preset`, `log_level_set`, `reload_all` and `thing_tests_run`, which act.

And to play the game as the player, for automated tests, through the input the player uses (the movement keys held,
the view turned as the mouse turns it, the use and attack keys, the hotbar's keys, and a screen's own clicks, drags,
wheel, typing and keys):

| Kind | Tools |
|---|---|
| Seeing | `player_state` (where the player is and looks, what the crosshair is on, the screen open; what they are `riding`, the entity, a moving structure's seat and whether it is a helm, and the structure, or the structure they stand `aboard`, with its `heading`, `pitch` (down from level) and `roll` (its right side down) in degrees, its `speed` and `velocity` in blocks a second, and where the player looks in its frame, `look`, ahead being nought; on a formed model, the `piece` drawn there, a seat, a console or a door, with its model and the `box` round it in the world; on a block aboard a moving structure, its place in the world, the point aimed `at`, and the structure and its place `aboard`), `scene_describe` (the scene seen, in numbers: the way the player faces, the time, weather, light and biome, the kinds of block across the view with the nearest of each and where it lies, how much of the view is open, and the creatures, players and items in sight; read along lines of sight across the field of view, so a block behind a wall is not in it), `inventory_read`, `screen_tree` (a screen declared in a file by its components' names; its widgets, those its lists and bars hold too, with their words; the `parts` a screen drawn in code names, as its tabs and cards, with their words and where a click lands; a container's slots), `screen_picture`, `blocks_around`, `chat_read`, `game_log_read` |
| Acting | `player_walk_to` (along a way a player walks: up steps, slabs and stairs, a block up with a jump, down three at most, through doors it opens, on a moving structure's deck too; stopped, it says where and why under `failed`: `wall`, `no_headroom`, `drop`, `shut_door`, `no_way` or `blocked`), `player_jump`, `player_fly`, `player_sneak`, `player_look_at` (at a block, a point of it, an entity by its id, the nearest `entity_type`, or the nearest `piece` of a formed model by its name, at a point the look meets it at), `hotbar_select`, `player_use`, `player_place`, `player_break`, `block_open` (looking at, using, placing and opening at a block's middle, a face's middle, or `at` a point of it in sixteenths, as a button on a machine's front), `screen_click` (a component or a part by its `name`, the first thing that reads the `words` given, or a point), `screen_drag` (from a point or a `name` to another with a button held, as a slider or a swipe; a `to_name` is looked up once the button is down, so a place shown only while a thing is held is found), `screen_scroll` (the mouse wheel turned at a point, in notches), `screen_type`, `key_press` (a key by its name, with another held `with` it: Ctrl+A is `a` with `control`), `key_hold` (a key, or a key mapping by the game's name for it, held for a number of ticks with a modifier `with` it, through the game's own input), `screen_close` |
| The test world | `world_give`, `world_set_block`, `world_save_and_reload`, `gametests_run` (by words of their names, each test's result), `client_test_run` (a test kept as a file, played in the world open, its pictures compared with their references) |
| Places | `places_near` (where things are in the player's dimension, near and far, as the mods tell them: the respawn point, the world's spawn, formed multiblocks, and each mod's own; each with its `distance` from the eyes, its `bearing` as the game's yaw, its `climb` and the `turn` that faces it, the nearest first; by `kind`, `within` some blocks, `most` so many), `blocks_survey` (the blocks of the chunks in a square round the player's, `radius` chunks round it, of a `mod` or whose id holds some `words`, counted by their id, each with the first place it was found, the most first; chunks never made are made as walking there would make them; *added 2026-11-22*) |
| Recipes | `recipes_read` (the recipes the game holds, as a recipe viewer shows them: each with its `id`, its `kind`, what it `takes`, what it `needs` and does not use up and what it `makes`, a slot being the `items`, `fluids` or `matter` (a machine's gas, by its material) any one of which does; and the `kinds` the mods on J's Core declared, each with the `stations` that work it; of a `mod`, of a `kind`, or that `makes` an item or a fluid, `most` so many; *added 2026-11-22*) |
| Waiting | `wait_ticks`, `wait_until` (a screen open, a block of an id, a component's words, a line of chat), `game_hold` (the game waits for the agent: see below) |
| Recording | `recording_start` and `recording_stop`, which keeps what the agent and the player did as a client test, as Record a test does |

A tool that acts over many ticks, walking or breaking a block, stops at once when the player presses a key, and lets go
of every key it held.

A tool that acts on a block says why it could not, under `failed`, beside the block asked: `out_of_reach` (with the
`distance` from the eye and the player's `reach`), `off_its_shape` (the point looked at is not on the block, and the
look meets nothing), and for `player_break` also `unbreakable` and `game_mode`. Of a block in parts, as a cable with a
plate on its face, `player_break` breaks the part looked at and tells the block `left`. A use that lands on something
else is made, as the player's would be, and the answer says what took it, `used_on`, and why, `instead`: `in_the_way`
(nearer than the block) or `passed_through_it` (the point looked at was off its shape, and the look went on).

The game goes on between an agent's calls, so every call's answer, whatever the tool, also says how much went by and
what changed: `game_tick` (the game's tick after the call), `game_ticks_taken` (how many went by while it ran) and
`changed`, each reading of the game that is not what it was before the call, with its `from` and its `to`. The
readings of the player's game are `paused`, `frozen` (its ticking frozen with `/tick freeze`), `screen`,
`looking_at_block`, `looking_at_entity`, `riding`, `dimension`, `place` (the block the player stands in), `slot`,
`held` and `health`, named as `player_state` names them; a server's is `frozen`. On the player's game the answer
also gives `moved`, how many blocks the player went, and `chat_new`, the lines of chat that came while the call ran.
A tool's own fields come first and keep their values: these are added beside them, or are the whole object of a tool
that found none.

An agent that reads slowly, while a ship flies on or a machine works, has the game wait for it with `game_hold`
(`on`: true): the world then stands frozen between its calls, by the game's own tick freeze, and runs only while a
call runs, reading or acting. A call that waits or acts for some ticks has the world run them with it, `wait_ticks`
as a step of the game, and `game_ticks_taken` says how many it ran. `on` false lets it run as it did before it was
held, frozen only if it was then; so do the MCP server stopping, every client cut off, and the player pressing a key.
It holds only a world the game runs itself, the player's own or the server's.

### What a mod tells an agent

*Added 2026-11-21.*

A mod's state drawn on a screen or a HUD, a machine's job or a ship's throttle, is only pixels to an agent unless the
mod tells it. It does so with `dev.jstech.core.agent`: `AgentReadings.block`, `entity` and `structure` declare once
what it tells of its blocks, its entities and the moving structures it flies, each reading telling an `AgentReport`
its named numbers, words, flags and parts, and nothing of what is not its own. `player_state` gives what they tell as
`readings`, under each mod's id, wherever the agent meets the thing: the block and the entity the player looks at,
the vehicle ridden and the structure under them. Name a number by its unit, as `speed_mps`. A reading that fails is
left out and said in the log.

```java
// From the client's setup: what only the player's game knows, as what a HUD shows.
AgentReadings.structure(JsSpace.MODID, (structure, report) -> {
    final AirReserveEntity console = ShipConsoles.of(structure.plot());
    if (console != null) {
        report.part("ship").whole("throttle_percent", console.flight().throttle());
    }
});
```

J's Space tells a ship's flight so, its speed, throttle, gear, altitude, autopilot, pulse jump and the world below
(`space/src/main/java/dev/jstech/space/client/ship/ShipAgentReadings.java`).

Where its things are, a mod tells the same way: `AgentPlaces.declare` takes an `IPlaceSource` that hands each
`AgentPlace` of the mod in the player's dimension, its kind, its name and where it is, read on the server's thread;
`places_near` tells them with their way from the player. J's Space tells each world's low orbit, the space's floor
and the descent under it, landing pads, runways and shipyards
(`space/src/main/java/dev/jstech/space/SpaceAgentPlaces.java`).

A dedicated server has an MCP server of its own, on the server's computer (`developer.server_mcp_port`, 25598): an
operator in the game turns it on with `/jstech mcp server on`, never the console; a client that asks is asked about
to the operators in the game, and its tools read and change the world for the operator who let it in, while they are
on the server. It never reaches a player's game.

A mod adds tools of its own, named after it:

```java
McpTools.declare(McpSide.GAME, "mymod", new McpTool("mymod_pressure", "The pressure of the pipe looked at, in kPa.",
        McpSchema.object().build(), McpPermission.READ, call -> CompletableFuture.completedFuture(
                McpResult.text(String.valueOf(PressureNetwork.lookedAt())))));
```

The server speaks the protocol's versions 2025-03-26, 2025-06-18 and 2025-11-25, over HTTP with one JSON answer to
each request.

*Added 2026-10-22.* Every tool with its schema is on a page the game writes from the tools declared, a mod's among
them: open `http://127.0.0.1:25599/tools` in a browser on this computer while the server is on (the dedicated server's
at its own port), or run `/jstech dump mcp`, which writes the page of every tool this game knows as
`jstech-dump/mcp-tools.html`. Each tool has its mod, whether it reads or acts, whether it is off until the player turns
its mod's tools on, what it does, and each argument with its type, its bounds and whether it must be given. The page
asks for no pairing and runs nothing: it is read only, and loads nothing from anywhere.

## Tools for screens

*Added 2026-10-21.*

On a screen declared in a file, Ctrl+F12 opens the inspector and Ctrl+E from it the editor, which writes every change
to your mod's source; `/jstech screen new` makes a new screen for the block you look at. All three are in
[Screens](SCREENS.md#tools-for-building-a-screen), and open while developer mode is on.

## What can go wrong

- **A listener never runs.** Its class's `listen` is not called from the mod's constructor, or a client class is
  called from the common one (it belongs in the client constructor), or the event went on the wrong bus: loading
  events on the constructor's bus, the running game's on `NeoForge.EVENT_BUS`.
- **The data run fails after the files were written.** That is `check()` at work: read the list it prints, add
  what it names, and run again.
- **`/jstech log` does not list a system.** Its class was never loaded: touch the class that declares your systems
  from your mod's constructor, or write through it once.
- **Nothing reloads when you save.** The game reads your files from the build's folders, not from `src`: build the
  resources so the changed file is copied there.
- **`/jstech studio` says developer mode is off.** Turn on "Developer mode" in the settings; on a server, its
  "Developer mode on this world" has to be on too.
- **Open says a file is not among the mod's sources.** Your mod is loaded from a jar, not from its project's
  `build/resources/main`, so the run cannot find its `src/main/resources` (nor `src/generated/resources` beside it).
- **Run its tests is grey.** No GameTest names the thing, or the GameTests are not on in this run: a run turns them on
  with the property `neoforge.enabledGameTestNamespaces`.
