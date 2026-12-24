# The API

The public API lets other mods add to J's Computers, and work with the computers a player built, without touching its
code. Its full explanation, from zero and with code, is in the public API guides ([J's Computers](../API.md) and the
series' one, `docs/API.md`); this page keeps the design behind it.

## What it is made of

Packages and nothing else: `dev.jstech.computers.api` and those under it, one for each side of a computer an add-on
works with, plus the types an add-on has to hold to add something (`IsaSpec`, `KernelDef`, `OsDef`, `ProgramSpec`,
`DesktopEnvironmentDef`, `OperatingSpaceDef`, `EngineDef` and what those are made of). Everything else is internal and
changes without warning.

| Package | What it is for |
| --- | --- |
| `.machine` | the computers that stand in the world, their files and their prompt; the computers and the devices an add-on brings |
| `.event` | what happens to a computer: on, off, its system up, a program installed or opened, a file changed |
| `.network` | a network: what it stores, the Operations an add-on asks of it, its tables, its log, resources of an add-on's own |
| `.shell`, `.web` | a command of the prompt, and the site a program keeps |
| `.ai` | dataset and model types, language models and their tokens |
| `.portable` | the apps of the phones, the tablets and the pocket computers |
| `.planner` | what the engines' planners take, and an engine's own |
| `.client` | what is drawn in the player's game: windows, terminal programs, looks, the tray, notices, phone screens |

**An add-on does what a player could do.** It writes a file where there is room and the system lets it, types at the
prompt what a player types, and asks the network for things as Operations, which take their time and show in the log
under its name. Nothing of the API goes around the rules of the game.

**It reaches as far as a player does too.** A program asks a site, of its own network or another's, as a browser on its
computer would: by the computer's hostname, with every firewall, gateway and right between the two in its way, and the
answer as late as the line makes it. A network lists the ones it is federated with, by the names a statement knows them
by and with whether each lets it call.

An add-on is an ordinary NeoForge mod that declares its dependency on J's Core and J's Computers in its
`neoforge.mods.toml`.

## How things are added

Each mod opens its registries once, during loading, by firing an event on the mod bus:

- **`CoreRegisterEvent`** (J's Core): programming languages and Operation types.
- **`ComputersRegisterEvent`** (J's Computers): instruction sets, kernels, operating systems, programs, desktops,
  operating spaces, network engines, component types for programs' windows, and what the engines that take extensions
  (NextgreIQL) add to their planner: rules, hints, statistics and notes under a plan's steps. Also an engine that plans
  its own way, the work and the site of a program, commands, computers of an add-on's own, kinds of file, resources the
  networks store, tables of the network's language, dataset types, model types, language models, architectures, apps for
  the phones, the sounds of a system or a desktop, and a system's own repository on the mirrors.

After loading, every registry closes and refuses changes: what a world knows how to do doesn't change under it. A
repeated id is refused (the one exception is a language, which replaces the one before with the same id, with a line in
the log). J's Computers adds its own systems, desktops, programs and Σ# through the same events, so the add-ons' path is
the one that always runs.

**In the player's game** (registered when the client starts):

- a **component type** for Σ# programs' windows (`GenericComponent`): the add-on says what it takes and registers what
  draws it, in the system's skin;
- a **program with its own window** written in Java (`DesktopApps`): it runs on the client of whoever opened it; other
  players and the monitor's face in the world see a placeholder, unless the program says what it draws is safe to show,
  and one that came back with the machine's session goes on for whoever clicks it;
- a **surface** (`SurfaceRenderer`): an array of colours or a render target of the size asked for, which spends the
  machine's video memory;
- a **program that takes the whole terminal**, drawn as a grid of characters;
- a desktop's **frames, colours and wallpaper**, a system's **boot picture**, an icon in the **tray**, the notices of a
  window, a **phone app's** screen, and who answers what Autopilot has no command for;
- a **picture of the desktop** in front of the player, for a program the player asked to look at it.

**Blocks and items of an add-on's own** are declared with J's Core's content kit, starting from one call that already
says all it has as what it is: a computer, a printer, a scanner, a monitor, a rack unit or a Mainframe module. Each
works as J's Computers' own do and carries what the add-on has it do besides. J's Industrial's Industrial Controller
Computer is made this way, with the public API alone, and a test of its build keeps it so: it is the proof that the API
is enough for a computer with a job of its own.

A power supply can be declared self-sizing (it never refuses, and its rating is only a label); none of the mod's own is.

## What is not open, and why

- **A Σ# program's calls are fixed** ([Σ and Σ#](sigma.md)): an add-on brings a language of its own, an instruction set
  or a component type instead.
- **Sockets need no registry:** an id `namespace:path` is enough.
- **The hardware formulas** (the processor's 40, the 256 items per GB) belong to the mod.
- **The behaviour of existing Operations doesn't change;** an add-on adds new types.
- **The families of systems, the shells, the package managers, the installers and the kinds of file system** are the
  mod's: a system of an add-on's chooses one of those there are. A package manager of its own is a command that installs
  through the computer it runs on.
- **Teracoin's rules and the Wi-Fi's** are the mod's.

## Versions and stability

- `JsCoreApi.VERSION` and `JsComputersApi.VERSION` are integers that go up with everything added to or changed in that
  mod's API; an add-on can refuse to load below the number it needs.
- `JsCoreApi.SETTLED` says whether the API's shape has settled. It hasn't: it settles when J's Computers and J's
  Industrial are finished.
- What is new in the current cycle or the last release carries `@ApiStatus.Experimental`; the mark comes off when the
  next cycle starts.
- Each mod's API is written down line by line in a file (`api/core.txt`, `api/computers.txt`), with the version that
  brought each line; a test compares the code with the file on every build. Nothing enters or leaves the API without
  someone reading it and deciding.
- Every release opens its section of the CHANGELOG with an API part.
- What is going away is marked `@Deprecated` first, with its replacement, stays a whole cycle and leaves in the next.

## What Carbon opened

**The programming languages are home.** They belong with programs, so they are J's Computers' API, not J's Core's:
`ComputersRegisterEvent` takes the languages, and `CoreRegisterEvent` keeps the kinds of Operation, which every mod of
the series shares.

**Anyone extends J's Computers:** through the API, an add-on also declares **new eras, new hardware and new computers**,
besides the programs and the rest. J's Computers registers its own hardware through them, Quince's whole family, the
cooling parts and the items of the survival chain among it, as it does its programs, so the add-ons' path is the one
that always runs. Like the other registries, they are filled by the
register events while the game loads and close after it; KubeJS's startup scripts can fill them too.

| Registry | What an entry declares |
| --- | --- |
| Eras (J's Core) | an id (`namespace:path`), a name, a colour, a **position in the order**, its years (for the installers' banners) and its installation medium |
| Processors | the era, the socket, cores, threads, gigahertz, the design's efficiency, the instruction set, the watts, graphics on the die, the name and the codename |
| Graphics cards | the era, cores, megahertz, the design's efficiency, video memory, the slot's generation, the watts, the video outputs |
| Memory | the generation, the capacity, the speed |
| Disks | the kind (hard disk, SSD, NVMe), the capacity, the era |
| Motherboards | the era, the form factor, the socket and how many, the memory generations and slots, the groups of expansion slots, the disk slots, the ports |
| Power supplies | the rating, the efficiency, the line (its base life) |
| Expansion cards | the kind, the slot |
| Cooling | the kind (cooler, tower, water, fan), the watts it takes away, the slots it takes ([Temperature](temperature.md)) |
| Computers | the case, the form factors it takes, its machine (the host scope, [Programs](programs.md)), its block, how many of each part the case counts, the watts the case takes away and its fan slots |

Every item comes with its entry, with the era and the usual fitting rules. Eras are a registry, saved by their id: an
add-on's era comes after the Singularity or between two eras, and the rules that compare eras follow the order. A
value kept per era falls back to the nearest earlier era that has one. The old instruction-set declaration
(`ArchitectureSpec`, `registerArchitecture`) is gone, and every component an item saves carries the version of its
layout, an item from before reading as version 0.

**What else Carbon opened:**

- **An event when a player reaches an era** (in J's Core, where the eras are), so other mods can gate their content
  on it ([Survival](survival.md)).
- **A computer's temperature and thermal budget**, read through a capability of J's Core, which is how J's
  Industrial's chillers join later ([Temperature](temperature.md)).
- **The kinds of recipe of the survival chain's machines**, as data, one kind per machine: JEI and EMI show them and
  KubeJS changes them.

Everything Carbon added is **experimental** for its first cycle, as J's Core's three levels say, raised
`JsComputersApi.VERSION` and is written line by line into `api/computers.txt`.

Cable types already belong to J's Core. J's Space (its machines that run as computers, the Flight Control and Aerospace
Design Computers, the Satellite Cards and the rest of its hardware, and the Enigmatic hardware) and J's Industrial (the
Industrial Control Computer and its Fieldbus Cards, the machines that run as computers, and the hardware's industrial
recipes) build on these registries.

## What the later systems opened

- **The new instruction sets** (SPARC, IA-64, 32 and 64-bit ARM) registered through the hardware registry, as any mod's
  may be, with their translators (Champollion 2, Refract) on the instruction set translator's base
  ([Hardware](hardware.md)).
- **J's Agents**, an add-on in its own repository (`jsagents`), brings assistants and coding agents into the computers
  and depends only on this public API ([Artificial intelligence](ai.md)).
- **J's Core's dimension tag** "no interdimensional link here", which the ICI card reads, and **J's Core's projection
  source** on its peripheral link, which the Workstation Computer fills for the Structure Projector
  ([The Internet of the world](internet.md), [Peripherals](peripherals.md)).

## To build

- Teracoin's API for J's Economy, designed with J's Economy ([Teracoin](teracoin.md)).
