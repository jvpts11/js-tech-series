# Machines

How to build a machine that turns some things into others on J's Core: a macerator, a press, a chemical
reactor. The Core gives you the machine's whole working (slots, tanks, energy, progress, upgrades), a recipe
format players and data packs can add to, and the pages of JEI and EMI that show those recipes. What you write
is what is particular to your machine.

J's Industrial's Macerator, Compressor and Electric Furnace are built exactly this way, and are the examples
below. [J's Example](../../example/README.md)'s generator, battery and crusher are three more, built on the Core's
API alone, with the crusher's recipes as files of data (`example/src/main/java/dev/jstech/example/machine`).

## The words

- A **processing machine** takes **inputs** (items, fluids), works on them for a number of **ticks** (the game
  runs 20 ticks a second), spending **energy** every tick, and puts out **outputs**.
- A **recipe** says one such transformation: what goes in, what comes out, how long it takes and what it costs.
- A **recipe kind** is a family of recipes worked by the same kind of machine: every macerating recipe is
  worked by a macerator. Each kind has its own recipe files, its own page in JEI and EMI, and its own name.
- **FE** (Forge Energy) is the energy unit every NeoForge mod shares. A machine takes it from a cable or a
  generator beside it.
- An **upgrade** is an item put in a machine's upgrade slot that changes how fast it works and what it spends.

## Declaring a recipe kind

*Added 2026-10-05.*

```java
public static final ProcessingKind PRESSING = CONTENT.processing("pressing", "Pressing", () -> MyContent.PRESS);
```

That one line registers a recipe type and its serializer named `mymod:pressing`, gives the kind the English
title "Pressing" (written to your language file as `mymod.recipe_kind.pressing`), and names the press as the
machine that works it. Another machine can work the same kind too: `PRESSING.alsoWorkedBy(() -> BIG_PRESS)`.

*Added 2026-10-24:* a kind whose machines run on an energy other than FE says so, so its recipes show the power they
draw in that energy, `"4 kW"` and not FE a tick, in the manuals and the recipe viewers:

```java
public static final ProcessingKind PRESSING = CONTENT.processing("pressing", "Pressing", () -> MyContent.PRESS)
        .runsOn(MyEnergy.ENERGY);
```

*Added 2026-11-10:* a kind can ask that its recipes be made only from exactly what they take. With
`.exactInputs()`, a machine holding anything a recipe does not take, in a slot or a tank, makes nothing of it, so a
recipe is never made from part of another's inputs; `exact()` says whether a kind is so. Use it where two recipes
share ingredients and differ by one more, as a bench's parts often do:

```java
public static final ProcessingKind ASSEMBLY = CONTENT.processing("assembly", "Assembly", () -> MyContent.BENCH)
        .exactInputs();
```

Without it, a recipe takes what it needs from among whatever the machine holds.

## The machine

*Added 2026-10-05.*

A processing machine is a block entity extending `ProcessingMachineBlockEntity`. It says how its slots are laid
out, how much energy it holds and takes, what it spends a tick when a recipe does not say, and how it finds the
recipe for what is in it:

```java
public class PressBlockEntity extends ProcessingMachineBlockEntity {

    public static final Layout LAYOUT = Layout.items(2, 2).withUpgrades(1).withTanks(1, 1, 4_000);

    public PressBlockEntity(final BlockPos pos, final BlockState state) {
        super(MyContent.PRESS_BE.get(), pos, state, LAYOUT,
                16_000,     // the energy it holds, in FE
                1_000,      // the most it takes in a tick
                40);        // what it spends a tick when a recipe names no energy of its own
    }

    @Override
    protected Optional<Processing> process(final Level level, final ProcessingInput input) {
        return byKind(level, MyContent.PRESSING, input);
    }
}
```

- `Layout.items(inputs, outputs)` gives that many input and output slots; `withUpgrades(n)` adds upgrade slots;
  `withTanks(in, out, capacity)` adds fluid tanks, each holding `capacity` millibuckets (1000 is a bucket).
- `process` answers what the machine would do with its current inputs. `byKind` looks the recipes of a kind up
  and picks the one that fits. A machine that works some other recipe can answer for itself instead: the
  Electric Furnace answers from the game's own smelting recipes with `Processing.single(slot, output, ticks)`.
- Tick it with `ProcessingMachineBlockEntity::serverTick` (through a `Device`, see [Content](CONTENT.md#devices-a-block-that-runs-its-block-entity-and-opens-a-menu)).

What it does each tick, and why:

- **Nothing to work, or no room for every output at once:** its progress goes back to zero. A recipe is only
  started when all of what it makes can be put out, so a machine never ends a recipe it cannot finish.
- **No energy for this tick:** it waits, keeping its progress, and carries on when energy comes.
- **Otherwise:** it spends the tick's energy and moves one tick on. When the recipe's ticks are done it takes
  the inputs, puts out the outputs and starts again.
- Pipes and cables put into its inputs and upgrade slots and take from anywhere; its output slots only take
  what the machine makes. Its inventory falls out when it is broken.
- It answers what tools like Jade show about it: "Working: 45%" or "Idle" ([Overlays](OVERLAYS.md)).

## What every machine shares

*Added 2026-10-15.*

Every machine built on `MachineBlockEntity`, a processing machine included, has the same things a player meets on
every machine of every mod. Tick it with `MachineBlockEntity::serverTick` (`ProcessingMachineBlockEntity::serverTick`
names the same ticker), and the kit runs them; a machine that ticks itself keeps its own ways.

### Its state, always in view

Each tick the machine says what it is doing, a `MachineStatus`, which its screen and tools like Jade show
("State: Output full"), and which lights one of the three lamps every machine's face has:

| State | Lamp | When |
| --- | --- | --- |
| `WORKING` | RUN | It works. |
| `NOT_FORMED` | FAULT | A multiblock's controller whose structure is not built whole ([Multiblocks](MULTIBLOCKS.md)). |
| `WAITING` | WAIT | Nothing in it makes anything. |
| `OUTPUT_FULL` | WAIT | Its outputs have no room for everything the recipe makes. |
| `NO_ENERGY` | FAULT | It has no energy for the tick. |
| `UNDERVOLTAGE` | FAULT | A line of a class below its port's meets it: it does not start. |
| `OVERVOLTAGE` | FAULT | A line of a class above its port's meets it and it refuses the line rather than burn: it does not start, and starts again once the line is gone. |
| `FUSE_BLOWN` | FAULT | Its fuse blew on overvoltage: it is shut down, unharmed, until a good fuse is put in. |
| `TOO_SLOW` | FAULT | Driven by a shaft that turns slower than the least it works at. |
| `OVERHEATED` | FAULT | It is past the hottest it stands: it stopped to cool, and loses health while it stays past it. |
| `DAMAGED` | FAULT | It is damaged: it works slower, or not at all with no health left or a burnt port. |
| `OFF_BY_REDSTONE` | WAIT | Its redstone mode keeps it off. |
| `SWITCHED_OFF` | WAIT | Its ON/OFF switch is off. |

Beside its state a machine can say one line more, its note, as a machine that will not work what it was given says
why ("No place in the case for a second graphics card"): set it with `note(Text)` from the server, where the machine
works out its work, and clear it with `note(Text.EMPTY)`. `note()` gives it back on both sides; the standard screen
shows it in its lamp's tooltip, a terminal's face under the state's word, and tools that describe the machine with
its state.

In the world a working machine shows it: a puff as it starts, smoke as it works and as it stops, and the sounds its
mod declares (`MachineSounds`: one as it starts, a loop while it works, one as it stops; a machine that declares none
is silent). Override `sounds()` and `animate(...)` to change them.

### Energy of a class

A machine runs on FE, as above, or on a mod's own energy ([Energy and resources](ENERGY_AND_RESOURCES.md)) through a
port of one class:

```java
super(MyContent.REACTOR_BE.get(), pos, state, LAYOUT,
        MachineEnergy.of(MyEnergies.VOLTS, MyEnergies.LOW, 100_000, 2_000),    // holds, takes a tick
        40);                                                                   // spends a tick, by default
```

Its port is offered by `EnergyPorts.PORT` on every side (and to FE cables as well, where the energy speaks FE), with
nothing to register. It has the **fuse** and the **battery** of its Protection tab (`power().protection()`): a line a
class too high blows the fuse and shuts the machine down unharmed; with no fuse, it burns the port and damages the
machine. `power()` is the machine's energy at work, whichever it runs on: what it holds, what it spends, its faults.

### Tanks of matter

Gases, supercritical fluids, slurries, plasmas and exotic matter go in tanks of their own
([Energy and resources](ENERGY_AND_RESOURCES.md)), as liquids go in fluid tanks:

```java
Layout.items(1, 1).withMatter(MatterState.GAS, 1, 1, 1_000, 10)   // a gas tank in and one out, 1000 mB at 10 times
```

Each state's lines find them through its capability (`MatterCapabilities.GAS`...): they fill the inputs and take
from the outputs. `matter()` holds them. What a machine's faces and its structure's ports offer of a state is what
its `matterHandler(state)` says, for any machine: one that keeps a tank beside its recipes' (J's Industrial's air
port) overrides it and adds the state to its `resources()`, so its Sides tab shows it.

### Heat

*Added 2026-10-15.*

A machine that makes heat says so once, from its constructor: its casing, a body that holds heat
([Heat](HEAT.md)), what its work gives off while it runs, and the hottest it stands.

```java
holdsHeat(MachineHeat.of(Thermal.of(steel, false), 0.5, 2_000, 600));   // half a cubic metre, 2 kW, up to 600 K
```

Its casing is then its **heat port**: saved, sent to the players who see it, warmed by its work (times its upgrades'
`heat`), cooled by the place around it and offered through every face its Sides tab opens to heat, so a heat pipe, a
radiator or a cooler beside it takes its heat away. Past its limit it stops (`OVERHEATED`) and loses health a second,
more the hotter it is, unless the server turned that off; it starts again once ten kelvin cooler. Its recipes'
temperature conditions read its casing's temperature, and a sensor reads it as its `temperature` value, from 0 °C to
its limit. *Added 2026-10-16:* a casing past 798 K glows in the colour of its heat, and thermal goggles see its
temperature ([Heat](HEAT.md)).

### A shaft: motors and dynamos

*Added 2026-10-15.*

A machine joins a network of mechanical power ([Mechanical power](MECHANICAL_POWER.md)) by declaring its shaft on
one of its faces, once, from its constructor, and running it from its `work`:

```java
turnsWith(MachineShaft.motor(TorqueCurve.of(50, 5_000, 1_500), 0.9, RelativeFace.BACK));
...
protected MachineStatus work(ServerLevel level) {
    return shaft().run();
}
```

A motor spends from the machine's energy the power its torque gives at its speed, over its efficiency; a dynamo
brakes the network and makes energy of what it takes, while the machine has room (`MachineShaft.dynamo`). A stopped
machine (switched off, off by redstone, its fuse blown, overheated, wrecked) neither drives nor takes. *Added
2026-10-16:* how fast its shaft turns (`shaft().rpm()`) is sent to the players who see it, for its renderer to turn
its model's shaft by.

A machine **driven** by its shaft (`MachineShaft.driven(torque, leastRpm, ratedRpm, face)`) asks its torque while it
has work and works as fast as its shaft turns against its rated speed; below its least speed it stops, `TOO_SLOW`. A
processing machine of the kit does this with no code of its own.

### The switch and redstone

`control()` holds the machine's ON/OFF switch, which turns it off whatever redstone says, and how it answers
redstone (`RedstoneMode`): `IGNORE` (it always runs), `HIGH` (only with a signal), `LOW` (only without one), or
`PULSE` (one recipe for each pulse). It also holds what a **comparator** reads of it, as the player picks
(`ComparatorReads`): its progress, how full its inputs or its outputs are, or its energy. The machine's block, a
`DeviceBlock`, gives that to a comparator, and anything that reads sensors reads it too (`Signals.OUTPUT`).

### Damage and repair

A machine does not wear. It is damaged only by overvoltage (a port burnt by a line too high), an explosion (which
damages it instead of breaking it), sabotage or overheating (`damage(points)`). A damaged machine shows cracks (a
multiblock across every block of its structure, and over its formed model), and works slower: at full speed when
whole, half speed just before it stops, and not at all with no health left (`MachineHealth.workShare()`).

A **repair kit** mends it, as Factorio's repair packs do: used on the machine and held, it gives back its rate a second,
spending itself as it goes, until the machine is whole. `RepairKitItem` is one ready to register; any item may be one
by implementing `IRepairKit`.

```java
public static final ItemEntry<RepairKitItem> REPAIR_KIT = CONTENT.item("repair_kit",
        properties -> new RepairKitItem(properties, 200, 20)).register();   // 200 health in all, 20 a second
```

*Added 2026-10-24:* what damage does is the machine's rule, `damageRule()`, an `IMachineDamage`: the Core's
`IMachineDamage.GRADUAL` above, or `IMachineDamage.flat(speed, energy)`, by which a machine damaged at all works at
`speed` of whole, draws `energy` times as much a tick and leaves its upgrades idle until it is whole again:

```java
@Override
protected IMachineDamage damageRule() {
    return IMachineDamage.flat(0.5, 1.25);   // half speed, a quarter more energy, upgrades idle
}
```

### Failing safe

*Added 2026-10-23.*

Some machines are built to be forgotten: a fusion reactor, the sources past it. A machine like that says once, from
its constructor, that it fails safe, and a fault of its own then only stops it:

```java
public FusionReactorBlockEntity(final BlockPos pos, final BlockState state) {
    super(MyContent.FUSION_BE.get(), pos, state, 0, MachineEnergy.of(MyEnergies.VOLTS, MyEnergies.HIGH,
            1_000_000, 50_000));
    holdsHeat(MachineHeat.of(Thermal.of(steel, false), 4.0, 2_000_000, 900));
    failsSafe();
}
```

A line however high only keeps it from starting (`OVERVOLTAGE`), as if its energy let every machine refuse a line too
high, and it never burns or flashes over; heat past its limit stops it to cool (`OVERHEATED`) without taking its
health. What strikes it from outside, an explosion or sabotage, still damages it.

### Values read and set from outside

A machine says which of its values the outside may read and set (`IMachineParameters`, offered on every side): how
J's Industrial's Industrial Controller Computer and J's Computers' network command any machine, and what the
network's tables show. Every machine declares `on` (set), `progress`, `input`, `output`, `energy` and `health`, one
that makes heat `temperature`, and a machine adds its own:

```java
@Override
protected void declareParameters(final List<MachineParameter> declared) {
    declared.add(MachineParameter.set("pressure", PRESSURE, BAR, 1, 10, () -> pressure, value -> pressure = value));
}
```

A value set from outside is held to its span, and a value only read is never set.

*Added 2026-10-25.* A machine on a port of the series' energy also declares `fuse` (1 while its fuse holds, 0 once it
blew) and `battery` (how charged the battery in its UPS is, from 0 to 1). Beside its values, `IMachineParameters`
gives what a controller reads of any machine: `statusNow()`, the state its lamp shows; `redstoneMode()` and
`setRedstoneMode(mode)`, what it does with a signal; and `powerDrawn()`, what it drew in the last tick, its energy and
its port's class (`PowerDrawn`, with `perSecond()` and `text()`, "182 kW"). A block that is no machine can offer the
same capability: the Core's valves do (`open`, which a valve opened by hand lets the outside set, and `flow`; a relief
valve's `set_pressure`), and so do J's Industrial's tanks (`amount`, and a gas tank's `pressure`).

### Sides

*Added 2026-10-15.*

Each face of a machine does, with each of its resources, what its Sides tab sets (`sides()`, a `MachineSides`): takes
in, gives out, both, or nothing (`FaceMode`). The resources are items, fluids, each state of matter it has tanks of,
energy and heat (`MachineResource`); a face is named from the machine's own point of view (front, back, left,
right, top, bottom), so turning the machine keeps what each face does. Every face does both until it is set. What a
pipe, a cable or a hopper finds on a face is cut to it: nothing on a closed face, only putting in on a face that takes
in, only taking out on one that gives out.

A machine also moves things by itself, through its faces (`MachineSides.Automation`): it **pushes** what it makes
into the block beside each face that gives out, and **pulls** what it works from the block beside each face that takes
in, each resource at most its rate a second and only what its filter lets pass (`ItemFilter`, the cable ends' filter):

```java
machine.sides().set(MachineResource.ITEMS, RelativeFace.BACK, FaceMode.OUT);
machine.sides().setAutomation(MachineResource.ITEMS, Automation.NONE.pushing(true, 64));   // 64 a second
```

A machine of your own says which slots and tanks it pushes from and pulls into by overriding `itemsIn()`,
`itemsOut()`, `fluidsIn()`, `fluidsOut()`, `matterIn(state)` and `matterOut(state)`; a processing machine already does.

### Owner

Whoever places a machine owns it; who else may use it is its access ([Ownership](OWNERSHIP.md)).

### It works only when it has something to do

A machine with nothing to do (nothing to work, its output full, no energy, switched or redstoned off) rests: its tick
returns at once until something it waits on changes. Anything saved that changes wakes it (an item put in or taken
out, energy arriving, a setting, its health), and so do its neighbours' changes; at the latest it looks again every
`SLEEP_AT_MOST` ticks. A large factory of idle machines weighs nothing on the server.

### The time of its place

*Added 2026-10-17.*

A machine stands in its place's time: where a law of its own makes time run twice as fast ([Laws of their
own](WORLD.md#laws-of-their-own)), it works two ticks for every one of the game's and makes twice as much, spending
its energy as fast; where time runs at half speed, it works every other tick; where time stands still, it stops.

## Never jammed

*Added 2026-10-15.*

- **A slot locked to an item** (`locks().lock(slot, stack)`) takes only that item, so automation never fills it with
  the wrong thing; the screen shows the item as a ghost while the slot is empty.
- **The player picks the recipe** when the inputs make several (`chooseRecipe(id)`); `byKind` works the one picked,
  or the first that fits when none is.
- **Factories of several lanes** (`Layout.items(1, 1).withLanes(3)`): each lane has its own inputs and outputs and
  works on its own, side by side, as Mekanism's factories do; what is put into the inputs is sorted among the lanes by
  itself, as even as it goes. The tanks serve every lane. `laneInput(lane, i)` and `laneOutput(lane, i)` say which slot
  is which.

## The screen

*Added 2026-10-15.*

Every machine opens the same screen, in the game's own look: five tabs along the top of a window that holds the
machine's steel face, and the player's inventory below in a window of its own. On every tab the face carries the
machine's name on an aluminium plate, its class (or FE) on a yellow one, and its three lamps, RUN, WAIT and FAULT,
lit by its state. A machine opens it by giving its device the Core's menu:

```java
Device.of(() -> MY_MACHINE.get()).ticks(MachineBlockEntity::serverTick).opensMenu(MachineMenu::new)
```

- **Main** shows the machine's own face. Unless its mod gives it one, that is the standard face: a panel meter of
  the energy it draws (its scale ranges itself to the most it has drawn, each mark worth what is engraved beneath),
  an LCD of what it made the last minute and how far through its work it is, or what keeps it waiting, the process
  window with its slots and each lane's arrow lit as far as its work has gone, its ON/OFF rocker, and a sight glass
  of its first tank (or of its stored energy, for a machine with none). Ctrl and a click on an input slot locks it to
  what it holds, or unlocks it; a locked empty slot shows its item faded. A click on a lane's arrow (or on the bar
  under the window, when the lanes do not fit) opens the recipes the machine works in JEI, EMI or REI, whichever is
  installed (*added 2026-10-24*). A click on the LCD turns it to its page of
  statistics and back: how much of the last minute the machine worked, and a chart of its last ten minutes, what it
  made a minute as green columns and what it drew as amber dots, a reading every twelve seconds. Its tooltip tells it
  in full: what it makes a minute and the most it made, what it draws now and on the whole, how many seconds of the
  last minute it worked, and the last thing that jammed it and how long ago (a stop by its switch or by redstone is
  its player's, not a jam).
- **Sides** shows the machine as two cubes, from the front and from the back, each face tinted and named by what it
  does with the resource picked on the buttons at the left (blue in, amber out, green both, grey neither). A click
  picks a face, a right-click turns it; the knob on the right turns the face picked. Below, the switches of what it
  pushes and pulls by itself, the thumbwheels of how much a second (items one by one, fluids and energy in hundreds;
  a click on a drum's top turns it up, on its bottom down, and so does the mouse wheel), and the filter: a click
  holding a thing lets only that pass, with an empty hand everything. A machine with more than five resources keeps
  its states of matter behind one button, which steps through them.
- **Redstone**: the knob of how it answers redstone (ignore, run with a signal, without one, one recipe a pulse), the
  knob of what a comparator reads (progress, input, output, energy), fifteen lamps of the signal coming in, and the
  meter of what a comparator beside it reads.
- **Upgrades**: its upgrade bays, each lamp lit while it holds one, what they make of its speed and energy, and a bank
  of bars, one an effect, the middle mark the machine as it was built.
- **Protection**: its port's class and an LCD of the line meeting it, a lamp flashing while a line too high has struck;
  the fuse holder, its fuse's rating and what it did; the battery bay, its charge, the share left and how long it lasts
  at what the machine draws; and the key switch of who may use the machine besides its owner, whose name is on the
  plate beneath. Only the owner turns the key; only whoever may set the machine up changes the rest.

Every control is a button of the menu, which the server answers (`MachineMenu.SWITCH`, `sideButton(...)`,
`automationButton(...)`, and so on), so a test or a mod presses them the way the screen does.

*Added 2026-10-22:* the statistics are counted on the server as the machine ticks, never saved (they start again when
the machine is loaded), and carried only to a player with the screen open. A face of your own shows them from the
menu, drawn as the standard face does:

```java
MachineHistory history = menu.history();      // machine.history() on the server
MachineArt.lcdChart(g, font, x, y, 56, 22,
        GameText.resolve(MachineScreenTexts.LCD_EFFICIENCY.with(history.efficiency())),
        GameText.resolve(MachineScreenTexts.LCD_SPAN.with(10)), history.made(), history.power());
history.stop().ifPresent(jam -> ...);         // what last jammed it, history.stoppedSecondsAgo() ago
```

A machine of your own with a face of its own registers it on the player's side and puts its slots where its face
draws them, overriding `mainSlots()`; the face draws with `MachineArt`, so its parts match every other machine's:

```java
MachineFaces.register(MY_CRUSHER.get(), machine -> new CrusherFace());   // from your client setup

@Override
public List<FaceSlot> mainSlots() {
    return List.of(new FaceSlot(0, 60, 54, false), new FaceSlot(1, 60, 124, true));
}
```

*Added 2027-01-01, experimental:* a face can be a picture of the machine, read from files: `FacePicture` says where its
slots, its tanks' feeds, its meter, LCD, switch and lamps stand, and is read by the server too, so the menu places the
slots from it; `FaceArt` is the picture at rest and the sheet of what moves, frame by frame for each stage of the work;
and `PictureFace` draws both by the machine's one clock ([Models](MODELS.md#a-machine-that-starts-works-and-stops)):

```java
new PictureFace(art, picture, (machine, written) -> translated(written), machine -> work(machine).face());
```

A machine whose tanks each have an outlet of their own says `liquidsApart()`: each liquid its work makes then goes into
the tank of its place in the recipe and into no other. One that sorts what it makes says `sortsOutputs()`, and each item
goes into the slot of its place in the same way. A face names an empty slot under the mouse with a `PictureFace.Ghost`,
and may show faintly what goes there.

*Added 2026-10-17:* a machine whose screen is unlike every other's (the Space Persistor's map, say) opens a screen of
its own on the same menu, so its buttons, its tabs and its Protection tab stay every machine's:

```java
MachineScreens.register(machine -> machine instanceof MyLoaderBlockEntity, MyLoaderScreen::new);  // client setup
```

The screen is a `CoreContainerScreen<MachineMenu>`; `MachineChrome` draws the tabs, the plates and the lamps as the
standard screen does, and `ProtectionTab` is the tab itself. These hooks of the machine go with it:

- `inventoryOn(tab)` false leaves the player's inventory off that tab, neither drawn nor clicked, for a tab that
  takes no items (`MachineMenu.MAIN` for a machine that holds none); it shows on the tabs that take items.
- `screenWidth()` gives a screen wider than every machine's (`MachineScreenLayout.WIDTH`): the menu centres the
  player's inventory under it, and the standard tabs' slots with their face, `MachineScreenLayout.kitShift(width)`
  to the right, where the screen draws that face.
- `ownTabs()` gives the screen tabs of its own after the five every machine has: tab `MachineScreenLayout.TABS` is
  the first of them, and `MachineMenu.showTab` and the tab buttons take them as the others.
- `screenData()` gives what the screen shows that only the server knows, a `MachineScreenData` of a record, its
  codec, what it is until the first word, and how the server works it out; the menu carries it while the screen is
  open and only when it changed, and the screen reads it with `menu.screenData(MyReadings.class)`.
- `takesEnergy()` false offers no port and no FE, for a machine whose energy a setting turns off: it runs free,
  spending nothing on its work (*changed 2026-11-09*; it used to wait for energy it could not take).
- `settled(level, status)` runs after every tick's work, with what it came to: what the machine does when it stops
  (lets go of what it held, say) goes there.

## Recipes

*Added 2026-10-05.*

A recipe is a JSON file in a data pack, at `data/<namespace>/recipe/<path>.json`. Your mod ships its own the
same way (generated, below), and players and pack makers add, change or remove recipes with their own data
packs, with no code.

```json
{
  "type": "mymod:pressing",
  "inputs": [ { "tag": "c:ingots/iron", "count": 2 } ],
  "outputs": [ { "id": "jscore:iron_plate", "count": 1 } ],
  "ticks": 120,
  "energy_per_tick": 30
}
```

| Field | What it says | Default |
| --- | --- | --- |
| `type` | The recipe kind: which machine works it. | required |
| `inputs` | Items taken, each `{"item": id}` or `{"tag": tag}` with a `count`. Each input needs a slot of its own. | none |
| `fluid_inputs` | Fluids taken, each a fluid or a fluid tag with an `amount` in millibuckets. | none |
| `outputs` | Items made, each `{"id": id, "count": n}`. | none |
| `fluid_outputs` | Fluids made, each `{"id": id, "amount": mb}`. | none |
| `ticks` | How long it takes, at least 1. | 200 |
| `energy_per_tick` | FE spent each tick; 0 means the machine's own default. | 0 |
| `catalysts` | Items that must be in the machine, each in a slot of its own, and are not used up; one that can be damaged wears a use each time (below). | none |
| `matter_inputs` | Matter taken from the machine's tanks of gas and the other states, each `{"material": id, "amount": mB}`, at the open air's pressure. | none |
| `matter_outputs` | Matter made into those tanks, the same way. | none |
| `byproducts` | Items made besides, each `{"item": {"id": id, "count": n}}` with either a `"chance": 0.1`, which comes by luck, or a `"share": 0.25`, which the machine counts (below); the machine starts only with room for all of them. | none |
| `conditions` | The temperature and pressure inside the machine it runs between: `min_temperature`, `max_temperature` (kelvin), `min_pressure`, `max_pressure` (kilopascals). A machine is at its dimension's air unless it says otherwise (`temperature()`, `pressure()`). | any |

JEI and EMI show every part: the catalysts beside the inputs ("Not used up"), the byproducts beside the outputs with
their chance or their counted share, and the matter and the conditions as lines under the recipe.

### Counted byproducts

*Added 2026-10-23.*

A byproduct with a `share` never comes by chance: each lane of the machine keeps a count of it (`Tally`), adds its share
each time the recipe runs, and puts out the whole ones as they complete. A quarter is one every fourth recipe, exactly;
a share above one is more than one each time, `1.5` one and two in turn. The count is kept with the machine, so a
byproduct due after a reload comes when it is due. Two recipes that give the same item count it together. An upgrade
that raises byproducts multiplies the share.

```java
builder.countedByproduct(new ItemStack(MaterialUses.item(SULFUR, Forms.DUST).get()), 0.25F);
```

### Catalysts that wear

*Added 2026-10-23.*

A catalyst that can be damaged (an item with a durability) loses a use each time its recipe runs, as a real catalyst
slowly loses its activity, and once worn out becomes its spent form, or is gone. The data map `jscore:spent_catalysts`
of items names the spent form (`data/<namespace>/data_maps/item/spent_catalysts.json`); a catalyst that cannot be
damaged, a die or a blaze rod, never wears. Without its catalyst a recipe does not run.

```json
{ "values": { "mymod:iron_catalyst": "mymod:spent_iron_catalyst" } }
```

A recipe takes at least one input (item or fluid) and makes at least one output, or it is refused with a line
in the log when the data loads. Asking for a tag (`c:ingots/iron`) rather than an item lets the recipe take the
iron of every mod.

From code, in the data generation, a recipe is written with `ProcessingRecipeBuilder`:

```java
ProcessingRecipeBuilder.of(MyContent.PRESSING)
        .input(Ingredient.of(Tags.Items.INGOTS_IRON), 2)
        .output(MaterialUses.item(SeriesMaterials.IRON, Forms.PLATE).get(), 1)
        .ticks(120)
        .energyPerTick(30)
        .save(output, ResourceLocation.fromNamespaceAndPath(MyMod.MODID, "pressing/iron_plate"));
```

Add the provider that does this to your data generation (`data.server(new MyRecipeProvider(...))`, see
[Getting started](GETTING_STARTED.md#writing-the-files-data-generation)).

## Upgrades

*Added 2026-10-05.*

An item becomes an upgrade by implementing `IUpgrade`, saying what one of it does:

```java
public final class SpeedUpgrade extends Item implements IUpgrade {

    private static final UpgradeEffect EFFECT = new UpgradeEffect(2.0, 1.5);

    public SpeedUpgrade(final Properties properties) {
        super(properties);
    }

    @Override
    public UpgradeEffect effect(final ItemStack stack) {
        return EFFECT;
    }
}
```

`new UpgradeEffect(speed, energy)`: `speed` is how many times as fast the machine works (2.0 halves a recipe's
ticks), `energy` how many times the energy a tick it spends (1.5 spends half as much again). Every item in the
upgrade slots counts, and their effects multiply: two upgrades of 1.5 speed make a machine 2.25 times as fast.
A recipe never takes less than one tick, and the energy a tick is rounded up.

*Added 2026-10-15, the liquids, the gases and the room on 2026-11-23:* an upgrade has eleven effects, each a factor of
the machine as it was built (1 for no change) but `parallel`, which adds recipes at once:

| Effect | What it does |
| --- | --- |
| `speed` | How many times as fast it works |
| `energy` | How many times the energy a tick it spends |
| `parallel` | How many recipes it works at once besides the first, as its inputs hold sets and its outputs have room; each spends its own energy |
| `yield` | How many times the items it makes; the part past a whole comes by chance (1.5 makes one, or two half the time) |
| `byproducts` | How many times as likely its byproducts come, at most always |
| `liquids` | How many times the fluids and the liquid matter a recipe spends, rounded up |
| `gases` | How many times the gases a recipe spends, rounded up |
| `heat` | How many times the heat it gives off as it works |
| `sound` | How loud it is; 0 silences it |
| `buffer` | How many times the energy it stores; taken out, what is past the old size is lost |
| `room` | How many times what each input and output slot and tank holds; taken out, what is past the old size stays until it is used and nothing more goes in |

An upgrade also says how many of it fit in one machine (`most`), across all its upgrade slots: a bay takes no more,
and only that many count. With few slots and limits, a machine is fast or thrifty, hardly both. The Core's
`UpgradeItem` is an upgrade declared by its effect and its limit, with a tooltip saying both, so an upgrade needs no
class of its own:

```java
CONTENT.item("speed_upgrade", properties -> new UpgradeItem(properties,
        UpgradeEffect.NONE.withSpeed(1.5).withEnergy(1.3), 4)).named("Speed Upgrade").register();
```

What the upgrades do together is worked out again only when an upgrade slot changes; the Upgrades tab shows each
effect as a bar.

*Added 2026-10-24:* how the upgrades come together is the machine's to say, `combineUpgrades`. The Core's way,
`UpgradeEffect.combine`, multiplies every effect; `UpgradeEffect.addGains` adds what each gains and multiplies what
each saves, so two upgrades of 1.5 speed make a machine twice as fast, not 2.25 times, while two of 0.8 energy still
leave it 0.64:

```java
@Override
protected UpgradeEffect combineUpgrades(final List<UpgradeEffect.Counted> each) {
    return UpgradeEffect.addGains(each);
}
```

## Setting up fast

*Added 2026-10-15.*

- **A wrench**, any mod's, every item of the common tag `c:tools/wrench`: used on a face of a machine, it goes round
  what that face does with the resource it shows (in, out, both, neither). While it is in the player's hand, each
  face of the machine looked at shows in its colour, and the resource is named under the crosshair; sneaking and
  turning the mouse wheel shows another of the machine's resources (`MachineWrench.RESOURCE`, kept on the wrench).
  Sneaking, it takes the machine away whole: its contents, upgrades, fuse, battery, settings and the work under way go
  into its item, and come back as it is placed again. A pickaxe breaks it instead, and everything it held falls out,
  fuse and battery too.
- **The Configuration Card**, the series' shared tool: sneaking, it copies a machine's setup; used on another
  machine, it pastes it whole into one of the same block, and into another what fits (the sides of the resources both
  have, the redstone mode, what the comparator reads; the input locks and the recipe picked only into the same kind).
  Used on two blocks that are not machines, it pastes it into every machine of the box between them, at most
  `MachineSetup.AREA_MOST` blocks. A machine of your own adds to its setup with `writeSetup` and `readSetup`.

Only whoever may set a machine up changes it, and only whoever may break it takes it away.

## Growing in place

*Added 2026-10-15.*

The variants of one machine, by era or by tier, are one **family**, declared once, lowest first; all its blocks make
the same block entity, which reads from its block which tier it is:

```java
public static final MachineFamily CRUSHERS = MachineFamily.of(id("crusher"),
        List.of(BASIC_CRUSHER, ADVANCED_CRUSHER));
public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CrusherBlockEntity>> CRUSHER =
        CONTENT.blockEntity("crusher", CrusherBlockEntity::new, BASIC_CRUSHER, ADVANCED_CRUSHER);
```

A machine grows into the next tier without being broken (`MachineGrowth.grow`), as an installer item does it:
`MachineInstallerItem`, used on the tier just below its own, is used up and the machine becomes its tier, its energy,
tanks, settings, owner and work under way kept, its items moved into the slots of the same use (each lane's inputs
and outputs, the upgrade bays), and what the new tier has no room for given to the player.

```java
CONTENT.item("advanced_installer", properties -> new MachineInstallerItem(properties, () -> CRUSHERS, 1))
        .named("Advanced Installer").register();
```

## JEI, EMI and REI

*Added 2026-10-05; REI on 2026-10-21.*

JEI, EMI and REI are mods that show players every recipe in the game. When any is installed, every recipe kind
declared on the Core gets a page of its own, with no code of yours: the inputs, an arrow with the time and the
energy, the outputs, and the machines that work it (so looking up "how is this used" on a machine lists its
recipes). The Core's integration only loads when the viewer is there, so none is a dependency of your mod. Kinds of
recipe that are not a machine's are shown the same way ([Recipe viewers](RECIPE_VIEWERS.md)).

With a machine's screen open, JEI's "+" (and EMI's fill button, and REI's "+") on a recipe the machine works moves it
in: the
recipe's inputs from the player's inventory into the machine's first lane, each in the slot of its place in the
recipe and its catalysts after them, once or (with Shift) as many as a stack holds; whatever the slots held that the
recipe does not take goes back to the player, and the recipe is picked among those its inputs make. The button is
greyed out, saying why, on a recipe of another kind, one with more ingredients than the machine has inputs, or one the
player does not hold a set of.

Screens can keep the viewers' item lists from covering them: a screen that implements `IKeepsViewersClear`
returns the rectangles (in screen pixels) that must stay clear, and every viewer keeps off them.

## What can go wrong

- **The machine never starts.** No recipe of its kind matches what is in it: check the recipe's `type`, and
  that each input has a slot of its own (two inputs need two input slots).
- **It starts and drops back to 0% again and again.** Its outputs have no room for everything the recipe makes.
  Empty the output slots.
- **It stops partway and waits.** It has no energy. A generator or an energy cable must reach it, and it takes
  no more a tick than its most-in-a-tick, so a large cost needs a machine that takes enough.
- **It says "Off by redstone".** Its redstone mode wants a signal it does not have, or one it has not to have; in
  one-recipe-a-pulse, it waits for the next pulse.
- **It says "Fuse blown".** A line of a class too high met it. Put a fuse that works in its Protection tab.
- **It works slower and shows cracks.** It is damaged: use a repair kit on it.
- **A recipe file does nothing.** It failed to load: the log says why (no input, no output, an unknown item). A
  data pack's recipe with the same path as one of yours replaces yours.
- **The kind has no machine beside its page.** Its machine has no item, and a viewer needs one to show what works
  the kind.
