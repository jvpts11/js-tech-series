# Building on J's Computers

For a programmer making an addon that adds to the computers: an instruction set, an operating system, a program,
a desktop, a network engine, a kind of window component, a program window written in Java, a command, a computer or a
device of its own; and for one that works with computers as they stand in the world: reading their files, typing at
their prompt, asking their network for things. It explains the mod's own ideas from zero, each with the code that adds
one; it does not teach Java or NeoForge.

What is promised and for how long (versions, the experimental mark, deprecation) is on the series' page,
[docs/API.md](../../docs/API.md). Everything here is part of that promise: the packages `dev.jstech.computers.api` and
those under it (`.ai`, `.client`, `.event`, `.machine`, `.network`, `.planner`, `.portable`, `.shell`, `.web`), and the
types this page names from elsewhere. `JsComputersApi.VERSION` is the number of its shape (34 today); what came after
version 23 is still marked `@ApiStatus.Experimental`.

J's Industrial's Industrial Controller Computer is made with this page alone, and a test keeps it that way: whatever it
does, your mod can. Your mod can keep itself to it the same way: the photo of the API travels in this mod's jar, and the
test kit's `ApiUse` reads it with `photoOf("computers")` ([Testing](../../core/docs/TESTING.md)).

## The way in

*Added 2026-09-17.*

Everything is added once, while the game loads, by listening for `ComputersRegisterEvent` on your mod's bus:

```java
@EventBusSubscriber(modid = MyAddon.MODID, bus = EventBusSubscriber.Bus.MOD)
public final class MyComputersContent {

    @SubscribeEvent
    public static void register(final ComputersRegisterEvent event) {
        event.kernel(MY_KERNEL);
        event.operatingSystem(MY_OS);
        event.program(MY_PROGRAM);
    }
}
```

The event is fired once, during common setup. Afterwards every registry is closed, so what a world knows does not
change under it while it is played. An id taken twice is refused with an exception, which stops the load while
somebody is there to read why; ids are `namespace:path`, in your mod's namespace, and never change once released
because worlds save them.

J's Computers adds its own systems, desktops and programs through the very same event.

## The ideas

A computer of the mod is built like a real one, and the API follows the same layers:

| Layer | What it is | Type |
| --- | --- | --- |
| Instruction set (ISA) | What a processor runs. A program is built for one. | `IsaSpec` |
| Kernel | The core of an operating system: how it shares time, keeps files and what its shell is like. | `KernelDef` |
| Operating system | What a computer starts into and installs from a medium: kernel, era, size, installer. | `OsDef` |
| Program | Anything installed on a system: an application, a service, a desktop, a network engine. | `ProgramSpec` |
| Desktop | The windows, panel and menu a system shows, and the programs it ships. | `DesktopEnvironmentDef` |
| Operating space | A full-screen program a system runs instead of a prompt (MC-NET's Interactor). | `OperatingSpaceDef` |
| Network engine | The program on a Mainframe that reads the network's language and plans its work. | `EngineDef` |
| Part | A processor, a card, memory, a disk, a board or a supply: an item and its sheet. | `CpuSpec` and kin |
| Computer | A block that is a computer, or an item that is a server, and what its case is. | `ComputerDef`, `OwnComputer` |
| Device | What hangs from a computer or sits in a rack: a printer, a scanner, a monitor, a rack unit. | `OwnDevices` |

Every kind of thing has an **era**, the generation of computing it belongs to (`HardwareEra`: Vintage, Legacy,
Transition, Standard, Advanced, Exa, Singularity, and the eras other mods add, J's Core's
[eras](../../core/docs/PROGRESSION.md#eras-as-a-registry)). A thing's **first era** is a gate: hardware older than it
refuses it.

In the examples, `rl("scanner")` stands for `ResourceLocation.fromNamespaceAndPath(MyAddon.MODID, "scanner")`.

## An instruction set

*Added 2026-09-17.*

```java
public static final IsaSpec ARM64 = new IsaSpec("myaddon:arm64", "ARM64", 64, Set.of("myaddon:arm64"));
// event.isa(ARM64);
```

`IsaSpec(id, name, bits, runs)`: `runs` is every instruction set this one can run, its own included (an x86-64
processor runs x86 and IA-16 programs). A program built for an instruction set runs on every processor whose
`runs` holds it. Bringing processors of your own needs no socket registration: a socket is an id in the
`namespace:path` form that a processor and a board both name.

*Added 2026-11-09, J's Computers' API at version 15.* A **translator** runs the programs built for one instruction
set on a processor of another, more slowly, on the systems that carry it, as Quince's Champollion does
(`computers/docs/design/quince.md`):

```java
public static final IsaTranslator BRIDGE = new IsaTranslator("myaddon:bridge", "Bridge", "jsc:x86_64",
        "myaddon:arm64", 70);           // runs x86-64 programs on ARM64 processors at 70% of their speed
// event.translator(BRIDGE);
```

It runs only the programs built for its first instruction set, not those that set itself runs. A system carries it
with `withTranslators(BRIDGE)` (below). A machine runs a program built for its own processor before any translated one,
and of two translators the faster.

## Parts

*Added 2026-10-25.*

An item of your mod is a part because the event says so, with the sheet of what it is. J's Computers' own parts,
some four hundred, are declared through the very same calls, and the tooltip of every part is written from its sheet,
whichever mod's item it is.

```java
public static final CpuSocketId Q1 = new CpuSocketId("myaddon:q1");

// in your listener for ComputersRegisterEvent:
event.processor(MyItems.Q_CPU.get(), new CpuSpec(QUANTUM, Isas.X86_64, Q1, 32, 6000, 95, false));
event.motherboard(MyItems.Q_BOARD.get(), new MotherboardSpec(FormFactor.ATX, QUANTUM, Q1, 1, Set.of(QRAM), 4,
        PcieGeneration.PCIE_6_0, 4, 2, null));
event.memory(MyItems.Q_RAM.get(), new RamSpec(QUANTUM, QRAM, 65_536L, 4));
event.disk(MyItems.Q_SSD.get(), new DiskSpec(StorageTier.NVME, QUANTUM, 8_192L, 5));
event.graphicsCard(MyItems.Q_GPU.get(), MY_GPU_SPEC);
event.powerSupply(MyItems.Q_PSU.get(), new PsuSpec(1200, 94, false), QUANTUM);
event.expansionCard(MyItems.Q_CARD.get(), new PlainCardSpec(MY_KIND, QUANTUM, PcieGeneration.PCIE_6_0, 15),
        QUANTUM);
```

- **Memory in the package** (added 2026-11-09, J's Computers' API at version 15): `new CpuSpec(...).withMemory(2048L)`
  is a processor carrying 2,048 items buffer of memory in its package, as Quince's own chips do; its machine has that
  memory with no module in a slot, and with graphics on the die the two share it. `withHeatSink(60)` is a module
  carrying its own heat sink, as the PowerQ G4's is: it takes away 60 W, and no cooler goes over the processor.
- **A power supply's life** (added 2026-11-08, J's Computers' API at version 10): `new PsuSpec(1200, 94, false, 150,
  1)` lasts 150 game days at full load and has one unit; two or more units make it redundant, each wearing on its
  own. The supply's wear is kept on its item (`PsuConditions.of(stack)`), and a supply declared without a life lasts
  as long as an MF PowerGold.
- **Cooling** (added 2026-11-08, J's Computers' API at version 11): `event.cooler(item, new CoolerSpec(QUANTUM,
  CoolerSpec.Kind.TOWER, 450))` makes a processor's cooler and `event.caseFan(item, new CaseFanSpec(QUANTUM, 140,
  80))` a case fan, each taking away the watts it is rated for. A computer you bring says how its case cools in its
  entry: `new ComputerDef(era, forms, machine, parts, new CaseCooling(250, 1, 1, 2))` takes 250 W away on its own and
  has one fan seat at the rear, one on the top and two at the front; one declared without it is cooled from outside,
  as a server is by its rack, and has no temperature of its own (`computers/docs/design/temperature.md`).
- **Making your parts on the chain** (added 2026-12-25, J's Computers' API at version 35, experimental): the moulds, the
  films and the chips are open too, and a mod brings as many as it likes. `event.mould(tool, part, family, era, name)`
  has the Injection Moulders cut `tool` on a Mould Blank and list it in the lithography program (`part` is what is
  shaped in it, or null for a board jig). `event.film(film, family, name)` has the printers print a Layout or a
  phototool. `event.chip(new ChipDef(id, family, era, name, mask, chip, wafers))` makes a chip: the Lithography Station of
  its era writes its mask, and its wafers, one item a step, say which machine each goes to. The recipes are your
  mod's data, of the kinds of the chain's machines (`jsc:injection_moulder`, `jsc:standard_lithography`,
  `jsc:plasma_etcher`, `jsc:ion_implanter`, `jsc:deposition_chamber`, `jsc:packaging_line`), written as this mod's are:

```java
event.mould(MyItems.FAN_MOULD.get(), MyItems.FAN_FRAME.get(), MouldFamily.FANS, QUANTUM,
        Text.literal("Quantum fan frame"));
event.chip(new ChipDef(id("q1"), MaskFamily.PROCESSORS, HardwareEra.EXA, Text.literal("Q1 processor"),
        MyItems.Q1_MASK.get(), MyItems.Q1_CHIP.get(), Map.of(
        WaferStep.EXPOSED, MyItems.Q1_EXPOSED.get(), WaferStep.ETCHED, MyItems.Q1_ETCHED.get(),
        WaferStep.DOPED, MyItems.Q1_DOPED.get(), WaferStep.FINISHED, MyItems.Q1_FINISHED.get())));
```

- What fits with what is the same for every part, in one place (`PartFitting`): a board goes in a case that takes its
  form factor, of the case's own era; a processor seats on a board of its socket and era; memory on a board of its era
  that takes its generation; a card in a slot of its bus's family; a disk in a machine of its era or a later one; a
  cooler or a case fan in a case of its era or a later one.
- **The kinds parts are made of are open too**, ids like sockets: generations of memory (`event.memoryGeneration`),
  of expansion slot (`slotGeneration`), form factors of board (`formFactor`) and kinds of card (`cardKind`). A card of
  a kind of your own is a `PlainCardSpec`, or a sheet of your own implementing `IExpansionCardSpec`, and your mod
  finds it in a build by its kind (`ComputerBuild.cardsOfKind`).
- **A kind made for its machine** (added 2026-10-25) says so where it is declared, with what a slot of another machine
  says of it: `new ExpansionCardKind("myaddon:fieldbus").onlyIn(MyTexts.FIELDBUS_ONLY, MY_CONTROLLER)`. Every
  computer's slots keep its cards out but that machine's, through the same fitting rule. J's Computers' cluster cards
  are made this way, for the Cluster Management Computer.
- **A card that reads machines** (added 2026-10-25) gives its computer ports on the industrial control cable: its sheet
  answers `controlPorts()`, how many machines it reaches. A computer with such ports keeps its links on that cable by
  itself, once a second, so the machines its cables reach are its own to read and command (J's Core's
  `ControlLinks`). Its `controlPlug()` (added 2026-10-27) names the connector the cable plugs into on the card, such as
  `profibus`: the computer is then a device whose port takes the cable's plug of that kind (`CableType.plug(kind)`),
  as a screen takes a video plug, and every other cable ends at it in its own plug.
- `HardwareRegistry` answers what a stack is: `cpu(stack)`, `board(stack)`, `card(stack)` and so on, null for anything
  that is no part. An item without an entry goes in no part slot.
- What the software of your era ships on (its systems', programs' and services' media) is `event.eraMedia(era,
  EraMedia)`; an era that says nothing ships on what the era before it does.

## A computer

*Added 2026-10-25.*

A block of your mod is a computer because the event says so, and its block entity reads from the entry what its case
is: the era, the form factors of the boards it takes, the machine it is, and how many parts of each kind it counts.

```java
public static final HostScope LAB = new HostScope("myaddon:lab", MyTexts.A_LAB, MyTexts.LAB_ONLY);

// in your mod's block register: one of the cases J's Computers ships, of your era
public static final DeferredBlock<SmallComputerBlock> LAB_COMPUTER = BLOCKS.register("lab_computer",
        () -> new SmallComputerBlock(BlockBehaviour.Properties.of().strength(2.0F).noOcclusion(), QUANTUM,
                CaseStyle.NEUTRAL));

// in your listener for ComputersRegisterEvent:
event.machine(LAB);
event.computer(LAB_COMPUTER.get(), new ComputerDef(QUANTUM, Set.of(FormFactor.ATX), LAB,
        new CaseParts(1, 2, 2, 1, 1, 0)));
```

- **The machine** (`HostScope`) is what a program is made for: a program whose host scope is your machine installs and
  shows a launcher only on a computer that is it, and the package manager refuses it elsewhere with your machine's
  `refusal` sentence. J's Computers' own are `ANY`, `PERSONAL_COMPUTER`, `CRAFTING_COMPUTER`,
  `CLUSTER_MANAGEMENT_COMPUTER`, `MAINFRAME` and `SERVER`.
- **A small computer** of yours is a `SmallComputerBlock`, drawn in the case of its era and style (an era after the
  Advanced draws the Advanced's) and assembled on the Personal Computer's screen, so its case counts no more parts than
  a Personal Computer's: one processor, four modules, four cards, two disks, two bays, and on a two-socket workstation
  board a second processor and four more modules. Its block entity is J's Computers' `SmallComputerBlockEntity`, one
  type every mod's small computers share.
- **A small computer broken** (added 2026-11-10) gives itself back whole: the block itself hands over one item of it
  with its parts in their seats and its name, and the media of its front drives come out on their own. Give its
  block no loot table that drops it (none, or an empty one), or a player gets it twice.
- **Memory by processor** (added 2026-11-08): a case whose memory goes by processor, as a workstation's does, says how
  many modules each processor on the board opens, the seventh number of `CaseParts`: `new CaseParts(2, 8, 4, 2, 2, 18,
  4)` counts one processor and four modules on a board of one socket, two and eight on a board of two. The six-number
  form counts its memory whatever the processors.
- **A machine drawn in your own files** (added 2026-10-25): a subclass of `SmallComputerBlock` answers `machineName()`
  (the last part of its models' names) and `modelsOf()` (your mod's id), and its cases are drawn from your files:
  `assets/<yourmod>/geo/computer_<case>_<machine>.geo.json` and
  `assets/<yourmod>/textures/model/computer/computer_<case>_<machine>.png`, one for each case it comes in, on the
  animations J's Computers' cases share. Without it, it is drawn as a Personal Computer. The atlases sit in
  `textures/model/`, not `textures/block/`, as every model the Core draws keeps them (since 0.7.0a): the game
  stitches every file of `textures/block/` into its block atlas, which large model atlases would swell for nothing.
- **A server** of yours is a `ServerItem` and a chassis: `event.server(item, RackChassis.of(look, heightU, drives,
  processors, cards, rackType, era))`, drawn in the rack as one of the faces J's Computers ships.

## Hardware from a modpack

*Added 2026-10-25.*

A modpack declares parts and kinds without a mod of its own, from KubeJS's startup scripts, each as an object of its
sheet's fields; see [MODPACKS.md](MODPACKS.md).

## A kernel and an operating system

*Added 2026-08-26.*

```java
public static final KernelDef MY_KERNEL = new KernelDef(rl("micro"),
        SchedulerKind.PREEMPTIVE,          // NONE, COOPERATIVE (programs yield) or PREEMPTIVE (the kernel shares time)
        FilesystemKind.HIERARCHICAL,       // NONE, FLAT (one folder) or HIERARCHICAL (folders in folders)
        ShellFamily.POSIX);                // DOS, POSIX or NET: how its command line behaves

public static final OsDef MY_OS = OsDef.terminalSystem(rl("micro_os"), rl("micro"), Platform.LINUX,
        HardwareEra.LEGACY,                // its first era
        512,                               // what it takes on disk, in MB
        "Micro OS",                        // its name
        ShellKind.SH, PackageManagerKind.NONE, InstallMode.GUIDED,
        new SoftwareHouse("Micro Labs", "Micro Labs Inc."))
        .withRam(16);                      // MB of memory it holds while it runs
```

- `OsDef.linuxDistro(...)` makes a Linux distribution (the `jsc:linux` kernel, first era Legacy) with its shell,
  package manager and install mode; `OsDef.mediaInstalled(...)` makes a system with its own desktop
  (`OsCapability.FULL_DESKTOP` and the desktop it bundles), a network terminal (`NETWORK_GUI`) or a prompt
  (`TERMINAL_ONLY`).
- `InstallMode`: `GUIDED` (pick a disk, confirm), `LIVE_MANUAL` (the player types the real steps), `SOURCE`
  (compiled first).
- `withInstaller(InstallerStyle...)` picks which existing installer it looks like; `withRank` orders systems of one
  family from oldest to newest, for programs that need a newer one.
- *Added 2026-11-09, version 15.* `withIsas(Isas.POWERPC, Isas.X86_64)` says which instruction sets the system is
  built for: a machine installs and starts it only when its processor runs one of them. A system that names none is
  built for the instruction set of its first era's own processors (IA-16 in the Vintage, x86 in the Legacy, x86-64
  after), which is what every system was before. `withTranslators(...)` gives it translators (above).
- A `SoftwareHouse` is who made it, as banners and About boxes print it. Bring your own.
- The system's install medium is made for it, in the format of its era, and shows in the era's creative tab.

## A program

*Added 2026-08-26.*

```java
public static final ProgramSpec SCANNER = ProgramSpec.of(rl("scanner"),
                "scanner",                 // its command at a prompt
                false,                     // preinstalled with every system?
                Set.of(Platform.FRAMES, Platform.LINUX),
                24,                        // MB on disk
                ProgramKind.APP,
                0,                         // the lowest system rank it runs on
                HostScope.ANY)             // which computers may run it
        .named("Scanner")
        .described("Finds what the network holds near you.")
        .withMinEra(HardwareEra.STANDARD)  // a gate: older hardware refuses it
        .withEra(HardwareEra.STANDARD)     // what it looks like and ships on; never a gate
        .withHouse(new SoftwareHouse("Micro Labs", "Micro Labs Inc."));
```

- `ProgramKind`: `APP`, `SERVICE` (runs with no window), `HYBRID`, `DESKTOP_ENVIRONMENT`, `OPERATING_SPACE`,
  `NETWORK_ENGINE`.
- `HostScope` limits which computers run it: `ANY`, `PERSONAL_COMPUTER`, `CRAFTING_COMPUTER`, `MAINFRAME`,
  `SERVER`, `CLUSTER_MANAGEMENT_COMPUTER`.
- `requiring(ProgramRequirement.engine(rl, "version"))` says the program needs a particular network engine at
  that version or newer; it is checked when the program is opened, not when it is installed.
- What `named` and `described` say is English. Other languages say them under `program.myaddon.scanner` and
  `program.myaddon.scanner.desc` in your mod's language files.
- `event.fileOpener("myaddon:scanner")` lets "Open with" offer it for files of any kind.
- A program gets an install medium of its era, like a system, and can be published on a network's Mirror.

A program registered this way exists, installs and runs. What its window looks like is the next section, or it is
a Σ# program (the mod's language, [Σ#](SIGMA.md)) that draws its window from components.

## A program window written in Java

*Added 2026-10-05.*

```java
// client setup
DesktopApps.register(rl("scanner"), false, (host, monitor, desktop) -> new ScannerWindow());

public final class ScannerWindow extends DesktopProgram {

    @Override
    public String title() {
        return "Scanner";
    }

    @Override
    public void draw(GuiGraphics graphics, Font font, ISkin skin, int x, int y, int w, int h,
                     int mouseX, int mouseY) {
        skin.panel(graphics, x + 4, y + 4, w - 8, h - 8);
        skin.button(graphics, font, x + 8, y + 8, 60, 14, "Scan", false, false, true);
    }
}
```

- The window runs on the client of the player who opened it. Other players at the same machine, and the monitor's
  face in the world, see a placeholder unless `worldSafe()` says what it draws can be shown to anyone. A window that
  came back with the machine's session (the player left the world and returned) waits for a click, and then runs for
  whoever clicked it.
- `ISkin` (from J's Core, `dev.jstech.core.api.client`) is the system's look: draw through it and your window looks
  like a Frames 95 window on Frames 95 and like Frames 11 on Frames 11.
- `width()` and `height()` are the room the window opens with. A program that paints a ground of its own returns true
  from `fillsWindow()`, and its room then goes up to the frame instead of standing a few pixels in; a system whose
  frame is wider than a line, as Frames 7's glass, keeps its frame.
- A window that draws a picture of its own (a game, a viewer) returns a `SurfaceRenderer` from `renderer()` and is
  registered with `surface` true: it then holds video memory on the machine, like a monitor.
  `SurfaceRenderer` asks for a `PixelSurface` (an array of colours) or a `GpuSurface` (drawn into with the game's
  rendering), is asked for frames no faster than its frame cap and only while it is seen, and is never asked again
  after it throws.

## A kind of component for Σ# windows

*Added 2026-10-05.*

Σ# programs build their windows from components (buttons, lists, tables). An addon adds a kind:

```java
// common setup: ComputersRegisterEvent, on both sides
event.componentKind(new ComponentKind(rl("dial")));

// client setup
ComponentRenderers.register(rl("dial"), new DialRenderer());
```

A program then makes one with `new GenericComponent("myaddon:dial")`, gives it a value to show, and hears through
`OnAction` what the player did. Your `IComponentRenderer` draws the value (handed as plain Java values: numbers,
text, lists, maps) through the system's skin, and reports what the player did with `IComponentActions.send(name,
value)`. An `IComponentValidator` can refuse values a program hands it and actions a screen reports. A game without
your mod shows a placeholder naming the kind. A kind marked `reachesOutside` (it fetches or shows something from
outside the game) is off unless the server allows it and each player allows it too.

## An operating space

*Added 2026-09-20.*

An operating space is what MC-NET runs instead of a prompt: the whole screen is one program. Register its name
with `event.operatingSpace(new OperatingSpaceDef(rl("console"), "Console", house))`, its program with kind
`OPERATING_SPACE`, and its screen on the client with `OperatingSpaceScreens.register(rl("console"), (space,
inventory, title) -> new ConsoleScreen(space.menu(), inventory, title))`. The screen is handed an
`IOperatingSpace`: the machine's menu (holding the player's inventory as real slots), and which machine, monitor,
space and era it is.

## A desktop

*Added 2026-08-26.*

```java
new DesktopEnvironmentDef(rl("lumen"), "Lumen", PanelStyle.GNOME, List.of(rl("scanner")), Map.of(), house)
```

The panel style is one of the existing ones (each Frames edition, KDE, GNOME, Cinnamon, CDE); the list is the
programs it ships; the map gives programs the names this desktop calls them (`this_pc` is "Computer" on some).
Linux and FreeBSD install a desktop as a package.

A seventh argument, a set of program ids, names the system tools its menus list with no icon on the wallpaper, as
the Frames keep their Disk Defragmenter under the Start menu (*added 2026-11-08*).

## A network engine

*Added 2026-10-04.*

```java
public static final EngineDef QUIRK = new EngineDef(rl("quirkiql"), "QuirkIQL",
        Map.of(HardwareEra.LEGACY, "1.0", HardwareEra.STANDARD, "2.0"),
        Set.of(EngineCapability.PROCEDURES_AND_VIEWS));
// event.engine(QUIRK); and register the program rl("quirkiql") with ProgramKind.NETWORK_ENGINE
```

An engine is the program on a Mainframe that reads the network's language (its dialect) and plans the work. It
names the version it ships in for each era of Mainframe, and the extras it offers (`EngineCapability`:
`PROCEDURES_AND_VIEWS`, `DECLARATIVE_STATE`, `SUBSCRIPTIONS`, `EXPLAIN`, `PLANNER_HINTS`, `EXTENSIONS`). Until it
brings a planner of its own, it plans the way the Midsoft IQL Server does.

### Extending the planner

*Added 2026-10-04.*

Engines that offer `EXTENSIONS` (NextgreIQL) take additions to how they plan a craft. A plan is a `PlanCandidate`
made of `PlanStep`s (an item, how many runs, how many made, on a machine or a crafting table, how long), with a
cost in ticks; the cheapest plan not set aside runs.

- `IPlannerRule` weighs every plan the planner considers: it adds to its cost or sets it aside, saying why. A player
  switches each rule on or off for their own Mainframe.
- `IPlannerOperator` is a hint a statement may end with, such as `PREFER COMPUTER 'Bench A'`, and changes every
  plan of that statement.
- `IPlannerStatistic` shows among the planner's statistics, and may say how long a step takes.
- `IExplainNode` adds notes under a plan's steps where the plan is explained.

Register each with `event.plannerRule`, `plannerOperator`, `plannerStatistic`, `explainNode`.

### An engine that plans its own way

*Added 2026-12-23, version 34.*

`event.engine(QUIRK, new QuirkPlanner())` gives your engine a planner of its own, an `IPlannerRule` that is asked about
every plan the craft could run on: the bench recipes first, the machines first, each other recipe of the result, the
fastest servers, one step at a time. Each comes with the ticks it is reckoned to take; your planner adds to that, takes
from it, or sets the plan aside, and the cheapest left is what runs and what the craft dialog, the Craft Planner and
the Network Interactor show.

## Reading a machine's heat

*Added 2026-11-08.*

```java
IThermalBudget heat = ThermalBudgets.at(level, pos, null);   // a computer, or any block of a Server Rack
if (heat != null && heat.temperature() > 363.15) {
    // over 90 °C: it runs at heat.performance() of its speed
}
```

Every computer that keeps a temperature, and a Server Rack from any of its blocks, answer J's Core's thermal budget
capability (`ThermalBudgets.BUDGET`, [Heat](../../core/docs/HEAT.md)): the heat of what is turned on (`loadWatts`),
what its case, its coolers and its fans take away, or a rack's cabinet, Cooling Units and Vent Panels
(`budgetWatts`), its temperature in kelvin (`temperature`), and the share of its clock its heat leaves it
(`performance`). A computer cooled from outside it, as a server is by its rack, keeps no temperature and answers
nothing. Nothing is registered to read it ([design](design/temperature.md)).

## A computer in the world

*Added 2026-12-23, version 34.*

A computer that stands somewhere is an `IComputer`, on the server. It is found by its address, or from its block entity:

```java
Optional<IComputer> found = Computers.at(level, IHostAddress.of(pos));   // never loads a chunk
found.filter(IComputer::ready).ifPresent(computer -> {
    computer.system();                     // the OsDef it runs
    computer.memory();                     // what it has of memory, and what is free
    computer.programs();                   // the ids of what is installed on it
    computer.install(rl("scanner"));       // starts to install; answers why not when it cannot
});
```

`running()` is a computer that is on; `ready()` is one whose system is up, past its start, which is when its files are
there to read and its prompt answers. Keep an address rather than an `IComputer` when the work goes on past a tick: a
computer whose block is gone answers as one that is off.

**Its files** are `computer.files()`, by the path a player writes on that system (`C:/notes/plan.txt`, `/home/steve/plan`):

```java
FileAnswer read = computer.files().read("C:/notes/plan.txt");
if (read.ok()) {
    computer.files().write("C:/notes/copy.txt", read.content());
}
```

`folder(ComputerFolder.DOCUMENTS)` says where the system keeps a person's folders (`HOME`, `DESKTOP`, `DOCUMENTS`,
`PICTURES`, `DOWNLOADS`), written with forward slashes on every system. A picture is a `PaintPicture`: 128 pixels a side
at most, in the palette the paint programs share, and `computer.hangWallpaper(path)` hangs one on its desktop.

`list`, `exists`, `append`, `makeFolder`, `move` and `delete` are beside them. Each goes through what a player's hands go
through: the disk has to have room, a system's own files stay as they are, and a file that changed is one for everybody
who has it open. An answer that is not `ok()` says why in `message()`, in words for the player.

**Its prompt** is `computer.prompt(MY_PROGRAM, player)`, a window of its own that keeps the folder it stands in:

```java
IPrompt prompt = computer.prompt(rl("scanner"), player);
CommandAnswer said = prompt.type("ls /etc");      // what the command printed, and whether it failed
if (said.busy()) {
    // a tool that takes its time (a download, a build): prompt.busy() says when it is over, prompt.terminal()
    // what the machine's terminal shows, prompt.interrupt() stops it, and prompt.type(...) answers what it asks
}
```

A program that takes the whole terminal (an editor, `top`) and a session on another machine need a player's own window,
and the answer says so rather than starting them.

**What happens to it** is heard on the game's event bus, `NeoForge.EVENT_BUS`: `ComputerEvent.TurnedOn`, `TurnedOff`,
`SystemStarted`, `ProgramInstalled`, `ProgramRemoved`, `ProgramOpened`, `ProgramClosed` (a window of it on the desktop)
and `FileChanged`, each with its `computer()`.

`computer.announce(from, title, body, opens)` raises a notice on the desktop of whoever is at it, as its system raises
its own; `players()` are who is.

## What your program does on the server

*Added 2026-12-23, version 34.*

```java
event.work(rl("scanner"), new IProgramWork() {

    @Override
    public void tick(final IComputer computer) {
        // once a tick, on every computer that has the program, while its system is up
    }

    @Override
    public int memoryMb(final IComputer computer) {
        return 12;                         // what it holds, which the task manager lists under the program's name
    }
});
```

**A window that talks to the server** sends a payload of yours with the address of its computer, and
`ComputerMessages.register` takes it only from a player who is at that computer's screen, which a payload registered on
its own would have to check by itself:

```java
// in RegisterPayloadHandlersEvent
ComputerMessages.register(registrar, Scan.TYPE, Scan.CODEC, Scan::host, (message, sender, computer) -> { });
```

**A site** is what your program answers at its computer's address on the network, for a browser, `curl` or another
program: `event.site(rl("scanner"), (computer, question) -> question.path().equals("/scan")
? Optional.of(WebAnswer.json("{}")) : Optional.empty())`.

**Asking a site** goes the other way: `computer.ask("GET", "http://" + name + ":7070/scan", List.of(), "", reply)` asks as
a browser on that computer would, and tells `reply` what the site answered or why nothing did. The name is the other
computer's `hostname()`, which is good from every network that reaches it. What stands between the two stands in the way
here as well: the firewalls, the gateways, and whether a far network lets this one call its computers.

## A command of the prompt

*Added 2026-12-23, version 34.*

```java
public final class ScanCommand implements IShellCommand {

    @Override
    public String name() {
        return "scan";
    }

    @Override
    public Text summary() {
        return MyTexts.SCAN_SUMMARY.text();
    }

    @Override
    public CommandScope scope() {
        return CommandScope.on(Platform.LINUX).fromPackage("myaddon:scanner");   // where it exists
    }

    @Override
    public void run(final IShellCall call) {
        call.out().line("scanning " + call.arg(0));                              // or error(...), which fails it
    }
}
// event.shellCommand(new ScanCommand());
```

`help` lists it, `man` prints its `manual()`, and it takes part in pipes: what was piped into it is `call.input()`.

**A program that takes the whole terminal** is drawn on the client as rows and columns of characters, a `TextScreen`:
register it with `TerminalPrograms.register(rl("scanner"), ScannerTerminal::new)`, a subclass of `TerminalProgram`, and
have a command open it with `call.openTerminal(rl("scanner"), "argument")`. It is handed the keys, the wheel and the
clicks, and draws itself again whenever it is asked to. `call.folder()` is the folder the prompt stands in, and a program
that says its piece and ends leaves it on the terminal with `terminal.close(lines)`. Among the styles of those lines,
`CliStyle.ADDED` and `REMOVED` stand on a ground of their own, as the lines of a change do, and `TAG` and `TAG_OK` are
labels.

## The network

*Added 2026-12-23, version 34.*

`Networks.of(computer)` is the network a computer is on, an `INetwork`:

```java
Networks.of(computer).ifPresent(network -> {
    network.stored(StorageKey.of(Items.IRON_INGOT));
    network.take(StorageKey.of(Items.IRON_INGOT), 64, (kind, amount, simulate) -> chest.add(kind, amount, simulate),
            "Scanner", (status, done) -> { });
});
```

`take`, `put` and `craft` are Operations, as everything a network does is: they take their time, wait for what others
hold, show in the Operations log under the name you give, and can be put before others or cancelled through the
`IAskedOperation` they answer with, which says `why()` when they could not do it all. `query` runs a statement in the
language of the network's engine, `log` writes into the network's event log, and `alert` reaches every phone and pocket
computer on it whose player takes the alerts of other systems. `federated()` lists the networks it reaches over a
long-distance line, a telephone or a link between dimensions, each by the name `SEND 64 iron_ingot TO NETWORK '...'`
knows it by, with whether it lets this one's computers call its own.

**A table of your own** in the network's language: declare it with J's Core's `StateTables` and say where its rows come
from with `event.table(MY_TABLE, network -> rows)`.

**A resource of your own** is what a network stores and moves that is no item and no fluid, such as another mod's mana:

```java
event.resource(new NetworkResourceDef(rl("mana"), MyTexts.MANA, "mB", rl("textures/gui/mana.png"),
        (level, pos, side) -> manaStoreAt(level, pos, side)));
```

The last argument finds what holds it at a block's side, so the buses import and export it. It is stored by the
thousand, as a fluid is, and is `StorageKey.resource(rl("mana"))` wherever a kind is asked for.

## A computer and devices of your own

*Added 2026-12-23, version 34.*

`OwnComputers.block` declares a computer whole, on J's Core's content kit: its block entity, its screens, its energy,
its heat, its model in the world and its item come with it.

```java
static final BlockEntry<? extends Block> LAB_COMPUTER = OwnComputers.block(CONTENT, "lab_computer",
        new OwnComputer(HardwareEra.STANDARD, CaseStyle.NEUTRAL, LAB, rl("lab_computer"), LabBehaviour::new))
        .named("Lab Computer").tab(MY_TAB).register();
// in your listener for ComputersRegisterEvent: event.ownComputer(LAB_COMPUTER.get());
```

The fourth part names its cases in your files, `geo/computer_<case>_lab_computer.geo.json` and the atlas of the same
name in `textures/model/computer/`; null draws it as a Personal Computer. The fifth makes what it does besides being a
computer, a `ComputerBehaviour`, one for each that stands in the world:

```java
public final class LabBehaviour extends ComputerBehaviour {

    private final IntField samples;

    public LabBehaviour(final IOwnComputer computer) {
        super(computer);
        this.samples = computer.fields().integer("Samples", 0).save();   // saved with the computer
    }

    @Override
    public void tick(final ServerLevel level) { }
}
```

It is a member of its data network too: `carriesOut()` names the Operations of yours it does, `tables()` and
`fillRows(...)` the rows it writes, `refuses(...)` why it will not take a request. From elsewhere it is reached with
`computer.behaviour(LabBehaviour.class)`.

`OwnDevices` declares the rest the same way:

| Call | What it makes |
| --- | --- |
| `printer(CONTENT, id, new OwnPrinter(...))` | A printer: its era, the paper and the ink it prints with, how long a page takes, its queue's name |
| `scanner(CONTENT, id, new OwnScanner(...))` | A flatbed scanner: its era and how long a page takes |
| `monitor(CONTENT, id, new OwnMonitor(...))` | A monitor: its tube, whether it joins others or takes a touch, where its glass and its button are |
| `rackUnit(CONTENT, id, new OwnRackUnit(...))` | An item for the racks: its face, what it draws, what it cools, and what it does on each tick |
| `mainframeModule(CONTENT, id, new OwnMainframeModule(...))` | A module that docks on the Mainframes of a style, with a behaviour of its own |

A printer, a scanner and a module are drawn from your files (`geo/<name>.geo.json`), or from this mod's when they name
none; a monitor from models by hand in `models/block/monitor/`; a rack unit wears one of the faces of the rack's own.
What each file is called is on the class.

## What a system looks and sounds like

*Added 2026-12-23, version 34.*

On the client:

- `DesktopLooks.register(rl("lumen"), DesktopLooks.Frames.FLAT, () -> new DesktopLooks.Colours(...), wallpaper)` gives
  your desktop its window frames, its colours and its wallpaper, and `DesktopLooks.wallpaper(picture)` adds one more to
  the list every desktop offers. The picture is `textures/gui/wallpaper/<path>.png`, 384 by 256. For monitors joined
  into a wide screen, put one of the same name in `textures/gui/wallpaper/wide/`, 596 by 256 with the usual picture as
  its middle; without it the usual one covers the glass and loses some of its top and foot.
- `BootSplashes.register(rl("micro_os"), 0xFF101820, splash)` draws what your system comes up behind; the system says it
  has one with `OsDef.withSplash(rl("micro_os"))`.
- `TrayPrograms.register(...)` puts an icon by the panel's clock, with its tip; a click opens its program.
- `DesktopNotifications.show(...)` raises a notice from a window, and `DesktopPictures.take(host, 1024, png -> { })` takes
  a picture of the desktop in front of the player, for a program the player asked to look at it.
- `Desktops.openFile(host, path)`, `openFolder` and `openProgram` open something else on the desktop your program is on,
  as the player's own double-click does; `Desktops.filesChanged()` has the open file windows read their folders again.
- `AutopilotAnswerers.register(...)` answers what Frames Autopilot is asked and has no command for.

From the register event, `event.systemSound(rl("micro_os"), SystemMoment.STARTUP, MY_CUE)` gives a system, or a desktop,
its sounds; `event.mirrorRepository(rl("micro_os"), "micro", "Micro packages")` a repository of its own on the network's
mirrors; and `event.fileKind(new FileKindDef("scan", MyTexts.SCAN_FILE, icon, List.of(rl("scanner"))))` a kind of file,
with its name, its icon and the programs that open it.

## A phone's app

*Added 2026-12-23, version 34.*

`event.phoneApp(new PhoneAppDef(...))` puts an app in the stores of the phones, the tablets and the pocket computers,
where it is fetched, takes room and runs as the players' own do. What it shows is a `PhoneApp`, registered on the client
with `PhoneApps.register(id, MyApp::new)`: it draws on an `IPhoneScreen`, whose rows, buttons, switches and headings are
those of the device's own system. A button you place yourself keeps `margin()` from either side, as the system's do.

## Models

*Added 2026-12-23, version 34.*

**A language model** is one that talks, for a mod that has something to answer with:

```java
event.languageModel(new LanguageModelDef(rl("babble"), "Babble", "symbol:mind", "cyan",
        8_000_000_000L,                    // its parameters, which are its weight
        131_072L,                          // the longest window it takes
        40L));                             // the tokens a tick one conversation holds while it answers
```

It is a file like any model's (`LanguageModels.file(model, window)`), which the Neural Manager lists and loads into the
memory of a machine that runs an inference service, with as much of the file's window as that machine has memory for:
write the file with the longest and let each machine take what it can. `LanguageModels.loaded(network)` finds those that are up, and a
conversation holds its part of the machine's tokens while it answers with `LanguageModels.hold(loaded, holder)`, an
`ITokenLease` renewed while it lasts and released when it is over: when there is no room, there is nobody to answer. What
the model says is your mod's. A chest leaves it on a medium with the loot function `jsc:pretrained_model`, the model
named in it: `{"function": "jsc:pretrained_model", "language": "myaddon:babble"}`; `LanguageModels.on(medium, model,
window)` gives such a medium, as for your creative tab.

**An architecture** for the models players train is `event.architecture(new Architecture("myaddon:perceiver", ...))`:
its era, what it does (generates or forecasts), its pace, the best accuracy it reaches and its largest window.

## Looking things up

`JsComputersApi.operatingSystem(id)`, `desktop(id)` and `program(id)` answer the definition of any mod's, or empty.

## What is not open

The calls a Σ# program can make are fixed, on purpose: a program built on one machine must mean the same thing on
every machine and every world, which it could not if a mod could add calls. What a mod adds instead is a language
(J's Core's `IProgrammingLanguage`), an instruction set, or a kind of component. [docs/API.md](../../docs/API.md)
says why at length.

## What can go wrong

- **"already registered".** Two registrations of one id, yours or another mod's. Ids are in your namespace.
- **"has the path of ...".** A desktop knows a program by the path of its id alone, so two mods' programs cannot share
  one; it is also at most 32 letters long.
- **A computer answers nothing.** It is off, its system is still coming up (`ready()`), or its chunk is not loaded.
- **Nothing shows up.** Your listener was not on the mod bus, or ran after loading (it is then refused with a line
  in the log).
- **A program installs but has no window.** Nothing registered one for its id: `DesktopApps.register` on the client,
  or it is a Σ# program.
- **Another player sees a placeholder.** Your window runs on its opener's client only, and on that of whoever clicks
  it; return true from `worldSafe()` only if what it draws follows from what every client knows.
- **A component shows a placeholder.** The player's game has no renderer for the kind (your mod is missing there),
  or it reaches outside and is not allowed.
