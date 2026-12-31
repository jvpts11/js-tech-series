# Changelog of J's Computers

Every change to J's Computers, newest first, taken from the series' changelog
([CHANGELOG.md](../CHANGELOG.md)), which records each change once with the mods it concerns and keeps
the releases before 0.5.0a. This file is written from it by `./gradlew changelogs`.

## [Unreleased]

### API
- Models: `GeoLook.textureFile` names `textures/model/<folder>/<model>.png`, so a model's atlas sits
  in `textures/model/`, out of the game's block atlas. A mod that brings its own cases for one of J's Computers'
  machines puts their atlases at `assets/<yourmod>/textures/model/computer/`.
- Versions: J's Computers' API is at version 42. The entries below say what versions 24 to 42 brought.
- Pictures and files between programs (version 42): `DesktopClipboard` holds a picture or files copied on a
  computer; `DesktopPictures.windows` and `takeWindow` name a computer's windows and take a picture of one with the words
  in it (`WindowPicture`), and `ofFile` opens a file's picture; `DesktopProgram.filesDropped` and
  `TerminalProgram.filesDropped` take the files dropped on the game's window; and `Desktops.seenFromAfar` says whether
  the desktop on the screen is another machine's. Experimental.
- Commands (version 42): `CliOutput.fail` ends a command as failed and `status` says how it ended, which `&&`
  and `||` go by. Experimental.
- Graphics cards (version 42): `GpuSpec` says how wide a card's edge is, for the small ones that go in x8
  slots (`wide`); a card declared the older way is an x16 one. Experimental.
- Stored items (version 42): `StorageKey.names` says whether a stack is of a key's kind. Experimental.
- Installers (version 41): `InstallerStyle.FRAMES_12` is Frames 12's own installer and
  `InstallerStyle.NONSTOP` the operator's console NonStop OS is put on from. Experimental.
- Mainframe modules (version 40): `MainframeStyle.ofEra(Era)` is the style the modules of an age's own
  Mainframe come in. Experimental.
- Terminals (version 39): `ITtySink.redraw(line, back)` writes again a line that is already on the screen, for
  a count or a bar that fills in its place, and `InstallerStyle.DROIDIX` is Droidix's own installer. Experimental.
- Language models (version 38): `LanguageModels.reachable` lists the models a network may talk to, those of the
  networks it is federated with included; `LanguageModels.hold` takes a lease for a `ModelConversation`, whose tokens
  take their room on the cards and grow with `ITokenLease.reaches`; and `LanguageModels.forget` lets a conversation's
  room go. `CommandScope.Need.ENVYA_CARD` is a command only a machine with an Envya card has. Experimental.
- Houses (version 37): `SoftwareHouse` gains `FUTUREMARC`, `GIBBON_LABS` and `MORTON`. Experimental.
- Programs at the prompt (version 36): `CliOutput.settled` says whether all a command had to say is there, for
  a pipe or a file, and `PackageManagerKind.DROIDIX_STORE` is the Droidix Store on a PC, which has a window and no
  command. Experimental.
- The chain (version 35): `ComputersRegisterEvent.mould`, `film` and `chip`, with the package
  `dev.jstech.computers.api.chain` and its `ChipDef`, bring a mod's own moulds, films and chips to the Injection
  Moulders, the printers and the Lithography Stations, as many as it likes. Experimental.
- Computers in the world (version 34): `Computers.at` opens a computer that stands somewhere as an
  `IComputer`: its system, its programs (which it can install and remove), its memory, its cards, its files, the players
  at it, and `IPrompt`, a window of its prompt a program types in. `ComputerEvent` says when one goes on or off, its
  system comes up, a program is installed, removed, opened or closed, and a file changes. `ComputerMessages` registers a
  payload only a player at the computer's screen may send. `IComputerFiles.folder` says where a system keeps a person's
  folders, `PaintPicture` reads and writes the pictures the paint programs keep, and `hangWallpaper` hangs one.
  `hostname` is the name a computer is reached by, and `ask` asks a site as a browser on it would. Experimental.
- Programs (version 34): `ComputersRegisterEvent.work` ticks a program on the server and says what it holds
  of the memory, `site` answers at its computer's address, `shellCommand` adds a command with its manual, and
  `fileKind` a kind of file. On the client, `TerminalPrograms` draws a program that takes the whole terminal,
  `TrayPrograms` an icon by the clock, `DesktopNotifications` a notice, `DesktopLooks` a desktop's frames, colours and
  wallpaper, `BootSplashes` what a system comes up behind, `DesktopPictures` a picture of the desktop, `Desktops` opens
  a file, a folder or another program on it, and `AutopilotAnswerers` what Frames Autopilot answers when it has no
  command for what it is asked. A window whose program says `fillsWindow` goes up to its frame, and a line left on the
  terminal may be one added, one removed or a label. Experimental.
- Networks (version 34): `Networks.of` opens a network as an `INetwork`: what it stores, Operations that
  take, put and craft, statements in its engine's language, its event log and the alerts of the phones. `resource` adds
  something a network stores that is no item and no fluid, `table` gives the rows of a table of the network's language,
  `mirrorRepository` a system's own repository, and `engine(def, planner)` an engine that plans its own way.
  `federated` lists the networks it reaches, by the names it knows them by. Experimental.
- Computers and devices (version 34): `OwnComputers.block` declares a whole computer in one call, with a
  `ComputerBehaviour` of what it does besides, and `OwnDevices` a printer, a scanner, a monitor, a rack unit and a
  Mainframe module. `MonitorKind`, `PrinterModel` and `Architecture` are open classes rather than enums, and a program
  whose id has the path of another mod's, or one longer than 32 letters, is refused as the game loads. Experimental.
- Models and phones (version 34): `languageModel` adds a language model, loaded and counted as the
  network's own models are, whose conversations hold their tokens through `LanguageModels.hold`, and which the loot
  function `jsc:pretrained_model` leaves in a chest by its id (`language`) and `LanguageModels.on` puts on a disk or a
  stick. It loads with as much of its context window as the machine has memory for. `architecture` adds an architecture
  to train, and `phoneApp` an app in the phones' stores, drawn through `PhoneApps`. Experimental.
- The photo of J's Computers' API travels in its jar, so an add-on's tests hold it to the API with
  `ApiUse.photoOf("computers")`, as one built on the Core holds itself to the Core's.
- What the definitions are made of (version 34): `Platform`, `ShellKind`, `PackageManagerKind`,
  `ProgramKind`, `SoftwareHouse`, `InstallerStyle` and the rest of the types a system's or a program's definition
  names are promised, so the API no longer names anything it does not promise. Experimental.
- Memory (version 33): `RamForm.E3_S`, a drive of memory, the form of the modules a CXL Memory Pool's trays
  take. Experimental.
- AI (version 32): `IDatasetType` and `IModelType` let another mod add a kind of dataset (what SAMPLE reads
  for it) and a kind of model (what TRAIN teaches from it and what INFER makes of it), registered through
  `ComputersRegisterEvent.datasetType`/`modelType` or `JsComputersApi.registerDatasetType`/`registerModelType`; a
  type declared twice stops the game with what to fix. `RackChassis` gains the AI Servers of the Standard, the
  Advanced and the Exa. Experimental.
- Engines (version 31): `EngineCapability.NEAR_DATA`, an engine that runs a query's filtering and sums on
  the computational drives and its steps in memory on PIM memory, so only the answer crosses the cable. Experimental.
- Neverstop (version 30): `RackChassis.NS16200`, the Pakard NS16200's chassis, and
  `RackChassis.neverstop()`, whether two servers of a chassis run as a pair in one rack. Experimental.
- Modems (version 29): `ExpansionCardKind.MODEM`, the PC's modem cards, experimental.
- Slots (version 24): a board's expansion slots come in `ExpansionSlotGroup`s, each a count of slots of
  one bus, their physical `SlotWidth` (x1, x4, x8, x16), the lanes they are wired with, the pair of slots they share
  their lanes with and whether they take a card on a riser; `MotherboardSpec.grouped(...)` declares a board by them and
  `slotAt(int)` reads the group a seat is in. A card says its width through `IExpansionCardSpec.width()` and whether a
  narrower slot slows it through `hasSpeed()`. `PcieGeneration` gains PCI Express 7.0 and 8.0 and Sun's SBus, of the
  family `ExpansionBus.SBUS`.
- Graphics (version 24): `GpuSpec` gains `link` (a `GpuLink`: SLI, SLX, CrossWire, CrossWire XDMA or
  EVLink, set by `linking`), `matrix` (its matrix factor, set by `matrixOf` and read by `matrixFactor()`, its chip's own
  when not set) and `outputs` (none on a compute card, `computeOnly()`); the eight-argument constructor stays.
  `ExpansionCardKind.NPU` is a neural processor card.
- Processors (version 24): `CpuDesign` gains `npuTops`, its neural processor's trillions of operations a
  second, which `CpuSpec.withNpu(int)` sets; the nine-argument constructor stays. `CpuSocketId` gains the Exa's
  sockets and Sun's and Pakard's.
- Memory (version 24): `RamSpec` gains `form`, a `RamForm`: a desk's `DIMM` or a notebook's `SO_DIMM`, which
  no desk's board takes. The four-argument constructor makes a DIMM; a mod that takes a `RamSpec` apart by its
  components needs the fifth.
- Disks (version 24): `StorageTier` says how fast a disk of its kind reads, `mbPerSecond()` and
  `itemsPerSecond()` at `MB_PER_ITEM` megabytes an item, and how long it takes to find what it reads, `seekMicros()`.
- Quantum (version 24): `QpuSpec` is a quantum processor module's sheet, its logical qubits, its gate
  budget and its draw; `ComputersRegisterEvent.quantumModule` and `JsComputersApi.registerQuantumModule` make an item
  one.
- Boards (version 25): `MotherboardSpec` gains `soldered`, the processor a board carries soldered on it,
  set by `withSoldered(CpuSpec)`; such a board's socket is `CpuSocketId.SOLDERED`, it has one processor seat, and that
  seat takes no processor. The eleven-argument constructor stays; a mod that takes a `MotherboardSpec` apart by its
  components needs the twelfth.
- Machines (version 26): `IHostAddress` says where a machine is found, `IHostAddress.Block` at a block or
  `IHostAddress.Notebook` by its `NotebookId`, since a notebook's machine stands in no block while it is carried.
  `IOperatingSpace` gains `hostAddress()` and `screenAddress()`; `hostPos()` and `monitorPos()` are deprecated and
  give null for a machine or a glass that is no block. `IDesktopProgramFactory` gains a
  `create(IHostAddress, IHostAddress, ResourceLocation)` form, which calls the block form for a machine at a block
  and opens no window elsewhere until a factory overrides it.
- Memory forms (version 26): a `FormFactor` says the memory modules its boards seat, `memory()`, a
  desktop's `RamForm.DIMM` or a notebook's `RamForm.SO_DIMM`, and a build takes only modules of that form. The
  record's canonical constructor gains the field; the four-argument constructor stays and seats DIMMs. `FormFactor`
  is experimental again for the change.
- Later boards (version 27): a `ComputerDef` says whether its case takes the boards of its forms of later
  eras too, `laterEras()`, as a maker's Mainframe takes the later boards of its line; every other case takes its own
  era's alone. The record's canonical constructor gains the field; the five-argument constructor stays and takes its
  own era's. `ComputerDef` is experimental for the change.
- Racks (version 28): the Exa's server chassis, `RackChassis.EXA_SERVER`, `EXA_STORAGE_SERVER`,
  `EXA_COMPUTE_SERVER` and `EXA_SUPERCOMPUTER_NODE`, experimental.
- Graphics cards (version 34): `GpuSpec.withOutputs()` gives a card for computing alone the video outputs
  its board carries. Experimental.
- ChromoOS (version 34): `PanelStyle.CHROMO`, `InstallerStyle.CHROMO` with `triesFirst()`, for an
  installer that offers to try its system first, and `InstallerChrome.SPLIT_PAGE`, a page in two halves.
- Tab at the prompt (version 34): another mod's command offers what its usage says to Tab, and names of
  its own with `IShellCommand.choices(IShellTyping)`. Experimental.
- What a compiler warns of (version 34): `IProgrammingLanguage.report` gives a `CompileReport`, what came of
  a build with what its compiler only warns about and whether it gave up counting, as `lines()` prints them, and
  `Complaint.warning()` reads a complaint as a warning. A language that does not override it reports what it compiles,
  as before. Experimental.

### Added
- Wide screens. Flat monitors placed side by side make one screen in the shape they have together, up to
  21:9, with a wider desktop on it: more room for windows, wallpapers painted that wide and terminals with more columns.
  The frame under the glass thins so that the picture fills it. MC-DOS, firmwares and installers stay in the middle, at
  the size they have. A monitor taken away gives the shape back.
- A system keeps a journal of what happened to it, which a crash or a power cut does not erase: each start,
  why the computer went down, its services, its programs and who came in over the network. `journalctl` and `last` read
  it on Linux, the logs under `/var` on the other Unixes, the Event Viewer on Frames and the Console on a Quince.
- The Unix shells take several commands on a line, with `;`, `&&`, `||`, `$?` and `2>`, and have `sed`,
  `test` and `[`, `true` and `false`. `grep` takes patterns and nine options, and `rm`, `cp`, `mv`, `mkdir` and `rmdir`
  the options they have, each telling what is wrong in the words of its own system.
- `ssh computer command` runs one command there and prints here what it said. On Frames, `dir` takes `/S`,
  `/B`, `/W`, `/A` and `/O`, `net view` lists the network's computers and what each shares, `title` names the window,
  and the prompt and the Megashell know the home folder, by `~` and by the variables that hold it.
- Programs of the players at a terminal read a key as it is pressed (`Console.ReadKey`, `HasKey`), put the
  cursor where they like, choose colours, `ConsoleColor`'s or any, and know how large the glass is: a game at the
  prompt. Sigma has them under the names of `conio.h`, and both languages the sines, logarithms and `PI` of `Math`.
- A window written in Sigma# hears the keyboard (`OnKey`, `IsDown`), asks how much room there is
  (`RoomWidth`, `RoomHeight`, `OnResize`) and scrolls when it is taller than the screen. A `TextGrid` is a sheet of
  coloured letters that costs little to redraw, `Monospaced` gives a label, a text or a canvas letters of one width, and
  `Present` shows a picture only once it is whole.
- `Gpu.Run` and `Gpu.Start` have the machine's graphics card work out many cells at once, from the Transition
  on.
- `sigma run` with no name, or with a folder, builds every source there and runs the program. When one file
  alone does not build, it says how to run it with the others.
- `iql -Q`, `-e` and `-c` run a statement and give the prompt back, as the engines' own clients do.
- Limelight, the search of Quince OS X and of quinceOS: the glass on the menu bar, or Control and Space,
  looks for programs, documents and settings, and works out a sum.
- Autopilot makes a folder where it is told to, and says what it is called.
- A request in the Network Interactor may go on to the inventory of whoever made it, "And from there into my
  inventory": the item goes through the computer as always, and stays in it when the player left or has no room. In a
  terminal, `TO INVENTORY` does it, and Shift and Enter in the window.
- The item's details in the Network Interactor scroll.
- Browsers have the menus, the tabs, the history and the bookmarks they had, save a page, print it and show
  its source. Doodle, the search engine of every network, finds its sites by their words, and Mosaik's own pages list
  the sites there are. Start pages and shortcuts lead only to sites that answer.
- OpenSouk and KnotHub have pages for a phone, to look through and search; buying stays on a computer.
- Print Screen copies the desktop, Alt with it the front window, and Paint takes the picture with Ctrl+V.
- A desktop's windows are worked from the keyboard, by the same keys on every system, with Ctrl and Alt held:
  Page Down and Page Up go from one to the next, F4 closes one, the arrows fill the screen or half of it with it or put
  it away, D shows the desktop, and Space opens Start, or what the system has for it.
- Keys in the programs. File Explorer: F5, Ctrl+N, Ctrl+Shift+N for a folder, Ctrl+F and Ctrl+L. Terminals:
  Ctrl+L clears, over ssh too, and Page Up and Page Down go through what was said. Paint: Ctrl+A, C, X, Y, N and O.
  Task managers: Delete. Media Player: Space and the arrows. Messenger and the Network Interactor: Ctrl+Tab.
- StellarOffice Writer undoes and does again, chooses the whole document and finds words.
- Terminal editors installed, vim or nano, are among the programs a file opens with, and a `.wallet` file
  opens in the Crypto Wallet.
- A program installed opens by its name in every terminal, a player's own among them.
- Three small graphics cards for the boards of servers, whose slots are x8: the Sun XVR-300, the Velocion
  FlarePro 2270 and the FlarePro WX 2100, so a server of any house has a card for the screens of its era.
- A WAN Gateway Computer takes the modules of a Mainframe at its sides.
- A tape with a whole Mirror on it, every package there is, in the creative inventory.
- Setup changes a program already installed: it adds and removes parts, and says which. `setup /S` runs with
  no window.
- A device taken out safely is told of as each system did, "Safe To Remove Hardware" on Frames.
- With monitors of the Exa and the hologram, the Map projects each machine with the model it has, and a
  machine can be projected part by part.
- A conversation with a language model left alone for an hour lets go of the memory it held on the graphics
  cards, and is read again when somebody goes on with it (`ai.idle_conversation_minutes`).
- Visual Paradox, a program of diagrams for every desktop from the Legacy on. A plan of production says how
  many machines a goal takes, from the recipes of the game and of any mod, with what has to be brought and what is left
  over; it measures how long the machines really take, compares up to three ways of making the same, has what is missing
  crafted, puts its recipes in the machines by itself, in new ones as they are built too, and shows the plan at work.
  JEI's and EMI's plus button adds a step to it.
- Visual Paradox draws a network as it stands and tells what falls when one of its cables is cut, and the
  shortest cable that would keep it up; the racks of a server room from their front, with the heat each makes; the
  tables of a database, sent to the server with nothing dropped; automation as boxes and arrows, which become jobs; and
  the classes of a Sigma# project, read from its sources and written back with every method's inside left alone.
- A diagram is kept in a `.vpx` file, copied as a code to share with another player, printed, or saved as a
  picture in the screenshots folder.
- IQL: `TELL 'words' IN 'room'` has the network say something in its Messenger, for a job to let everybody
  know.
- The Craft Planner's Diagram button opens a craft as a plan in Visual Paradox.
- A notebook's battery stands by the clock of its desktop. A click on it tells how full it is, how long it
  lasts at what the notebook is spending, and its power mode: Saver works at six tenths of the clock on less than half
  the power, Best a tenth faster for a third more. The mode is in the settings and in `config powermode` too.
- Building a program takes time, by how much there is of it and how good the processor is, at the prompt as
  in the studios. The prompt gives each source a line with when it was done over a bar, and Virtual Studio fills the
  bar at its foot, ticks the sources in the Solution Explorer and has a Cancel build button. What did not change since
  the last build is kept, and Rebuild Solution builds it all again.
- Frames 12 has a look of its own from its installer on. The installer draws each disk as a bar and tells
  whether Autopilot will work; File Explorer opens on icons, shows each picture by itself and the way to the folder
  under its title; Start takes a program or a question and suggests something to do; menus have pictures; and the copy,
  the volume, the notices and the first window are panes of the same kind, light or dark.
- Autopilot says what a file is: how many rows a table has and which columns, what a script asks for, the size
  and the main colour of a picture, how a text begins. Ask it "what is notes.txt?", or from the file's menu.
- Frames Server 2003 and 2008 have a dress of their own, grey and dark, with the name of the system in the
  corner. Server 2003 opens on Manage Your Server, which lists the roles the computer has with a way to what looks after
  each; Server 2008 on Initial Configuration Tasks, with what a new server needs and how each thing is set.
- A system monitor for each system that had one: GNOME's and Cinnamon's with Processes, Resources and File
  Systems, Plasma's with an Overview of dials, CDE's Process Manager and Quince's Activity Monitor. Each ends programs
  too.
- NonStop OS has the installer of its console, System Generation: the volume, the node's name, and each step
  told for both processors as the two halves of the mirrored volume fill.
- Knot keeps a whole project: branches, a history drawn as a graph, merges, and a window where a place two
  branches changed is settled by picking a side or writing it anew, at the prompt as in the window. KnotHub is a site
  now, with a page for each player and each repository: its files, its commits, what is wrong with it, the branches that
  ask to come in, and its releases. Networks federated with it read it, clone it and, when they may, push to it.
- Messenger has accounts, the same on every computer of the network and on the phone, with friends, rooms,
  pictures, files and a password. A room can be private, open to the network, or open to the networks it trusts. It
  looks on each system as the messengers of its time did.
- The Contraption Manager lists what moves: Create's contraptions and trains, Create Aeronautics' ships and
  the Core's own structures. It draws each block by block, shows what is aboard, works it from a panel the player puts
  together, and keeps rules that work it with nobody there.
- Benchmarks, each on the screens of its day: Morton's SysInfo on MC-DOS, 3DMarc 2001, which draws its scenes
  as the graphics card would manage them, and Nerdbench 6, with a stress test and a list of the server's players.
- The YourIQL Workbench, and a Nextgre Planner Studio made anew: a dashboard, the tables in a grid that is
  edited in place, and, in the Workbench, a drawing of a database sent to the server.
- IQL: a column may say `REFERENCES table(column)`, and a value that is not there is refused. Each engine
  says it in its own words.
- A window to ask for an item: how many, from which servers, where it goes and when it arrives, with the same
  request in IQL. It takes, crafts or locks, and at a federated network it takes, crafts there or sends ours, showing
  what that network lets ours do.
- Harborer builds images: a Harborfile says what goes in, `harborer build` makes it, and `push` and `pull`
  carry it through the network's Mirror to the other machines.
- `dpkg` on Debian and Linux Mint, which lists what is installed, tells of a package and of its files with no
  network at all; and `parted` on every install disc, for whoever would rather say it all on one line.
- Linux runs on the processors it ran on: Debian and Gentoo on nearly every one there is, from the older
  Quinces' to SPARC's and the Itanic's, and the others on ARM chips, a server's among them.
- A Dock Station of three steps, with the disks standing in it where they are seen; a Mining Computer of rails
  and risers that takes up to four power supplies, each feeding its own cards, with the cards put on and taken off by
  hand; and an immersion tank whose fluid is seen, with the servers standing in it.
- An editor of its own for each system: Notepad on Frames, Text Editor on GNOME and CDE, Kate on Plasma, xed
  on Cinnamon, and SimpleText and TextPad on Quince, which write in bold and in colours and keep it in `.rtf`.
- With the Core's light on, a monitor lights the desk before it a little.
- Websites with a look of their own. A page may ask for a style sheet, a `.css` file, or write its style in
  itself: colours, gradients, pictures behind things, borders, room, widths, sizes of text, rows, grids and tables. A
  browser shows what its time knew: Mosaik where things stand, Netscope and Internet Expedition the colours of the old
  tags, coloured tables and a repeated ground, and Fireferret, Chromo, Safaro, Ledge and the portables everything.
- A page's pictures may be a `.pix` file of its site or a block's face (`block:minecraft:bricks`), as well as
  an item, and a picture may be a link.
- Blazar sites serve style sheets and pictures, built into the site and asked for by their names. A new
  Blazar Web App comes with a `Site.css`; in Virtual Studio each line of a sheet that gives a colour shows a sample of
  it, and a preview of one of the site's pages stands beside the sheet as it is written.
- The firmwares no PC ever had: Sun's machines start at OpenBoot and its `ok` prompt; the Hyperdomes at their
  boot console, with the cells of the cabinet and a menu of commands; Pakard's other Itanics at the EFI Boot Manager;
  a Mainframe up to the Transition at an operator's console, and from the Standard on at a Hardware Management Console.
  Each does in its own way all that a PC's setup does: start something once, order the disks, install, erase and set
  a server's array. A machine told not to start by itself, or stopped by a key during its self-test, stands there until
  it is told what to start, and so does one with nothing to start.
- Startup Security, in the recovery of a Quince with its own chip: a new one starts only the newest of
  Quince's systems it can run, and it can be set to start the older ones too, or anything at all. A Quince of an older
  world goes on starting whatever it did.
- Subframes: a cabinet of its own for a second Mainframe's work, one of each era, one block wide, two tall
  and two deep, with its parts behind a door that opens at a click. It lends its processors, its queues and its memory
  to the network's Mainframe from the moment it is placed and never contests the network; it runs the network only
  while the Mainframe is gone, and gives it back to the first Mainframe that comes. A second power supply stands by and
  takes over when the first fails or is pulled out. It takes a Mainframe's modules at its sides. Its window says which
  Mainframe it adds to and how much.
- The Large Prebuilder, a machine of seven blocks by five by six, builds the machines of several blocks: a
  Mainframe, a Subframe with both its supplies, a WAN Gateway, a Floor Server with its drives, or a Mainframe's
  Storage, Card Expansion or Memory Expansion Module. What comes out is one item with every part inside, which stands
  assembled where it is placed. Two arms bring the parts to a cabinet that rolls out of its housing, and a scanner
  passes over it at the end.
- The Large Preinstaller, of the same size, writes the firmware, the system and the programs of a Mainframe,
  a Subframe or a WAN Gateway with its parts inside, from the media on its shelves, which it never uses up. Its console
  names the machine and shows how far each of the three is.
- The bays of a Mainframe's modules open by hand: a click pulls out a disk's sled or a drawer of memory, or
  swings the Card Expansion Module's cover open on its seven numbered slots; a click with the part puts it in that bay,
  sneaking with an empty hand takes it out, and another click shuts it. The sled of the disk the Mainframe runs from
  stays in, and says why.
- A Mainframe and a WAN Gateway with their service panel off show their insides as the small computers' cases
  do: plates that name each place, a numbered cover over each free slot, each disk's size, the supply's watts, the
  cables between the parts that are in, and a light over them. Each era's has its own, and so has each maker's.
- Addresses: every network has a private IPv4 range of its own (10.x.0.0/16), with the gateway at .1, the
  Mainframe at .2 and the other computers on leases from .10 that last four days and renew at half. An address can be
  fixed from the Network Manager's Addressing tab or the computer's own Settings (Address page), and is refused when
  another computer holds it. A WAN Gateway gives its network a public IPv4, which every gateway of the network shares,
  and each network has an IPv6 prefix its computers make their own address from; MC-DOS, Frames 95, 98 and 2000, the
  classic Quince systems, Unix and Solarix 2 have IPv4 only, as their originals had.
- Hostnames: every computer has a hostname of its own, kept with its system (as /etc/hostname on Unix
  systems) and apart from the name players give the machine; until one is given it is pc-, srv- or mainframe- and six
  characters of the computer's id. `hostname NAME` sets it on Unix systems, Frames' This PC and GNOME's About rename
  both names, and installers set it from the computer name typed. Two computers of one network with one hostname are
  a conflict: the Map rings them with NAME CONFLICT, the Cluster Manager raises an alert, and both computers say "A
  duplicate name exists on the network" with a Rename... button.
- Names and domains: each network answers to its own `<name>.com` and can add domains of its own, naming
  every computer in one or setting A, AAAA and CNAME names in it. Short names reach the network's own computers, full
  names reach those of federated networks, and a domain two federated networks both claim is skipped and logged.
- The Network Manager's Addressing tab: the network's addresses and every computer's (fix one, or let it
  go back to a lease), its domains and names, port forwarding, and its certificates.
- Ports: Sigma# programs listen and connect on ports, with connections that answer both ways, and send
  datagrams (the Port, Connection and Datagram types). A network's IPv4 addresses are its own, so its gateway
  translates them on the way out, and a port forwarding rule lets callers from outside reach a server; IPv6 addresses
  are reached directly. BorderLink has a new right, Call, for a federated network's programs to call this network's
  servers.
- Firewalls: each system has its own, as in its time: Frames Firewall with Advanced Security (its window,
  wf.msc, and `netsh advfirewall`) from Frames XP, iptables until the Transition era and nftables from the Standard on
  Linux, pf on the BSDs and Quince OS X, and IP Filter on Solarix 10 on and PK-UX. A connection in or out passes only
  what the firewall lets through.
- Services: a player's program becomes a service that starts with the system and starts again when it
  falls: a systemd unit file with Restart= on Linux, an rc.d script on FreeBSD and NetBSD, rcctl on OpenBSD, and `sc`
  with the Services window on Frames. A service that falls five times in ten seconds is left down, and `systemctl
  status` shows its last lines.
- HTTP: Sigma# programs serve HTTP and HTTPS, with routes by method and path, and call URLs in every
  method (the Http, HttpServer, HttpRequest and HttpResponse types); `Json.Stringify` writes any value as JSON. curl
  and wget are programs of their own that hold the terminal until the answer comes, and say what went wrong in the
  real tools' words.
- Certificates: a network sets up its certificate authority on one of its servers from the Network
  Manager's Certificates page, issues certificates for 90 days, a year or with no limit, renews and revokes them, and
  exports its root certificate. Another network's computers trust it with update-ca-certificates, `certutil
  -addstore Root` or `certctl trust`. HTTPS to a server whose certificate is untrusted, expired, revoked or for another
  name is refused.
- Internet tools: ipconfig, ip, ping, nslookup, dig, tracert and traceroute, netstat and nc, each in the
  systems that have them. Each system's book prints a page for every internet command it runs, and the Book of Sigma
  has pages for Port and Connection and for Http.
- Dial-up: the PC's modems, Hayzes' Smartmodem 2400B, Accura 56K and Accura V.92, each given a telephone
  number the first time it is put in a computer. A modem dials any other modem in the same dimension, with no cable,
  and while the call lasts the two networks are federated at the slower modem's speed, with a modem's lag on every
  call across. Frames 95 and XP dial with Dial-Up Networking (Connect To, Connected to) and answer with its Dial-Up
  Server, which sets a password and what a caller's network may do; Linux dials with wvdial and answers with pppd,
  the BSDs dial with ppp and pppctl. Calls start and end in both networks' event logs.
- Links between dimensions: the Interdimensional Communication Interface, an Exa card for the WAN Gateway
  Computer, links its port by address (another network's public IPv4, its domain or its name) to a gateway in another
  dimension, and the two networks are federated there and here, at 512 items a tick, 20 ticks on every call across and
  1.6 kW at each end while linked. BorderLink sets it with Link to, and says when the far gateway's chunk is not
  loaded. No link reaches a dimension marked against them, as J's Space marks its own.
- Virtual machines and Solarix zones are computers of their network while they run, on a desktop machine
  or a rack server: each has an address and a hostname of its own and a name in the network's DNS, described as a
  guest or a zone of its machine, and programs, services and files of its own, so two guests of one machine serve
  different sites on the same port. ssh reaches a guest at its name, and `zlogin` gives a shell inside a zone.
- The Addressing tab says when a network's public address is shared by several WAN Gateways, as CARP
  shares it.
- Pickers list computers by the name players gave them, with the hostname and the address under it: ssh's
  list, Remote Control, a Request's SEND TO and the Cluster Manager.
- New systems: Solarix (Sun's Unix, from Solarix 2 with OpenWindows to Prophet Solarix 11.4), PK-UX
  (Pakard's Unix on the Itanic, 11i v1.5 to v3, with CDE in Pakard's colours), NetBSD (on every machine its ports
  reach, with CTWM), NixOS (the whole machine in one file, each change a generation kept at boot), CachyOS (packages
  built for the processor's x86-64 level), Frames 12 with Autopilot (on a neural processor of enough TOPS), Frames XP
  64-Bit Edition and Frames Server 2003 and 2008 on the Itanic, quinceOS 30, and Droidix on a computer. Each has its
  installer, its boot, its console greeting, its package tools (pkgadd and pkg, swinstall, pkgsrc, nix-env), its fsck
  and its panics; Solarix, NetBSD, NixOS, CachyOS, Frames 12, quinceOS 30, PK-UX and Droidix each bring an
  advancement.
- Frames: the Win+X menu of Frames 10 and 11, Megashell (the second shell, with its cmdlets and scripts),
  the Format dialog, Frames 95's Shut Down dialog and its MC-DOS mode, the Printers folder, and the "Please insert a
  disk" message of an empty drive.
- Linux: Linux Mint's "Something else" partitioner, the greeters of LightDM, GDM and SDDM with their
  sessions, Starred files in GNOME Files, Nemo's compact view, and a live stick pulled out stopping the system it runs.
- Processes: every system lists its own processes, the system's, the background's and the player's
  windows, each with its share of the processors, its memory, disk and network. The Task Manager of Frames 10 and 11
  groups them with their power use, ends a task or a tree, and sets a priority; its GPU page shows the 3D, Copy,
  Video Decode and Compute engines, its Storage page the disk's active and response time, its Memory page what is
  cached. htop, pstree, renice, killall, top -S on FreeBSD and rc-status on Gentoo work at the prompt.
- Workloads: each program asks its own share of the processors, the graphics chip, the disk and the
  network; a machine with too little slows every window down, a professional program asks two cores before it
  installs, and a Crafting Computer working a craft keeps its process busy.
- Virtual machines: Integrity VM on PK-UX, Logical Domains on a SPARC T server and KVM on Linux split a
  server into guests, each given its processors and memory while it runs (hpvmstatus and the rest, ldm, virsh and
  virt-install), with the Integrity VM Manager and the Virtual Machine Console in windows. Solarix 10 zones (zonecfg,
  zoneadm and the Solaris Container Manager).
- Sun: DTrace (dtrace at the prompt, Chime in a window), StellarOffice Writer, ZFS Administration on the
  Sun Java Web Console, NFS shares with the Solaris Management Console, JumpStart installing Solarix over the network
  on the machines it names, down to a Vintage Sun started from NET in its boot sequence, and the SPARC T's many threads serving more transfers at once at half the pace each.
- Sun Ray: the Sun Ray 1 desktop unit and the Payflex smart card. Cabled to the network of a Solarix
  server running Sun Ray Server Software, a unit shows the session of the card put into it, which waits on the server
  while the card is out and follows the card to any unit; utwho and Sun Ray Administration list the units and
  sessions.
- Pakard: memory pulled from a running Itanic machine is taken out of service instead of crashing it,
  Ignis-UX installs PK-UX over the network, Glimpse and GlancePlus show the machine's performance, SAM administers it
  area by area, Serviceward keeps a cluster's packages running on the first node that answers (OverView Network Node
  Manager maps the nodes), and a crashed Hyperdome's standby partition takes over.
- ARM: a rack server on ARM says what it does with less power than the x86 one beside it; Your phone
  shows the Droidix phone a player carries on a computer running Droidix.
- Old Quince: HyperDeck, stacks of cards whose Item Catalog reads the network's stock and whose Order
  more button runs a script that asks the network to craft what is short; QuartzPress, page layout on master pages
  printed as bound books on a Large Scale Printer; AltiVec on PowerPC G4 machines, which runs the media programs four
  times as fast, shown in the Quince System Profiler and in qTunes' import.
- Linux servers: Harborer runs programs from images in containers that share the system, held to their
  memory limit (harborer at the prompt, Harborer Desktop in a window); Helmsman keeps deployments running over a
  cluster of the network's machines, moving the pods of a node that stops answering (helmsman, and the Helmsman
  Dashboard); Framer runs Frames programs on Linux, each drawn as the Frames it is told it runs on; mdadm makes RAID 1
  arrays that GNOME Disks shows degraded and rebuilding; Courier runs playbooks over an inventory's machines,
  installing programs and writing files (courier-play, and Courier Tower); Beacon draws the network on a dashboard,
  with its alerts.
- Design: a page on virtual machines, zones, containers and clusters
  ([computers/docs/design/virtual-machines.md](computers/docs/design/virtual-machines.md)).
- Manuals: the Daemon Handbook's chapters on Solarix, PK-UX and NetBSD; pages in the Guide to Operations
  on virtual machines, containers and Helmsman, Courier and Beacon, HyperDeck and QuartzPress, Framer, Sun's and
  Pakard's tools, processes, the Sun Ray and md RAID; the new editions in the Frames Resource Kit; and every new
  command in its system's help book. CTWM's xman and Droidix's Tips open the manuals on those desktops too.
- Manuals: the Programmer's Survival Guide goes on past the first computer. A new chapter climbs from the
  Vintage to the Exa, an era at a time, with what each step takes, and shows how to use Midsoft Lithography for masks,
  moulds and films. The Book of Sigma tells how to split a program into several files.
- Sun's Starflare (Vintage), Pakard's Hyperdome (Legacy) and Hyperdome 2 (Transition) and IMB's Exa
  Mainframe: Mainframes in every way but their cabinets, each in its own dress, with its own window and its own
  bezel. The Starflare and the Hyperdomes are closed hardware: each takes the boards of its own line alone (the
  Starflare System Board; the Hyperdome the sx1000 and sx2000 cells; the Hyperdome 2 its own cell and the i4 and i6),
  from its era on, as the real cabinets took their later cells, and no other Mainframe takes those boards. The Exa
  Mainframe takes the Exa's MTX boards.
- Mainframe modules: cabinets that dock on a Mainframe's side, behind the blanking cover of its module
  port, up to four a side, each one chained on the outer side of the one before, in every Mainframe's style. The I/O
  Module (optical drives, hot-swap bays, USB ports and the peripheral port), the Console Module (a screen and keyboard
  joined to an I/O Module beside it by a short console cable), the Storage Module (six drives), the Card Expansion
  Module (seven card slots behind the board's switch), the Power Module (a UPS for the Mainframe, the Advanced's and
  the Exa's on lithium), the Tape Library Module (ten tapes of its era, a library numbered after the racks'), the
  Cooling Module (the Advanced's and the Exa's: a coolant distribution unit, the facility's cold water in and hot
  water out through its roof) and the Memory Expansion Module (sixteen modules of its era). Each has a window, opened
  with an empty hand, that shows it as it stands with what it holds and does, its place in the row and what it lacks;
  its parts go in and out there or by hand. A module docked on another style's Mainframe does nothing. Built from a
  Module Cabinet of its style and the Module Connector.
- The Exa's racks: the Exa Server Rack and the Exa Supercomputer Rack, in titanium, and the Exa's units:
  the 1U server (five drives), the 2U storage server (ten) and compute server, the 2U supercomputer node, the KVM
  switch, the UPS and its battery expansion, the CDU cooling unit (4,000 W), the power shelf, the 800G fibre
  interface, the vent panel and the tape library with its LTO-10 cartridges.
- CXL in the Exa's racks: the CXL Switch (1U), the CXL Memory Pool (2U, ten trays of DDR5 or DDR6) and the
  Accelerator Pool (2U, eight graphics or compute cards). With a switch mounted, a server short of memory borrows from
  the rack's pools by itself and gives it back when done, and a player can pin a reserve for a server on its card in
  the rack's screen (click for more memory, shift-click for less, right-click for cards). Pooled memory counts in full
  but runs at half speed; pooled cards pass through the switch. A pool that goes down takes its memory away at once:
  the programs that no longer fit are closed and the event log says so. Lending stays within one rack.
- The immersion tank, the Exa's rack type of its own: a cabinet lying on the floor, 3 long, 2 deep and 2
  tall, its eight seats taking the 1U, storage and compute servers and the qServes of every era, set in from the top
  or from its screen, their fans stopped. Its servers stand in Immersion Oil (single-phase, up to about 100 kW) or
  Two-Phase Immersion Fluid (up to about 200 kW, which boils off slowly as it works and must be topped up), poured in
  from above; the facility's cold water comes in low on its end and leaves hot high up, a kilowatt for each
  millibucket a second. Its screen shows its servers standing in the fluid, its heat against what its water takes
  away, its level and temperature, with PUMP and power switches. With the pump off, no water or no fluid, its servers
  heat, slow down and trip. Its heat out through a HEAT line comes with J's Industrial.
- The Dry Cooler, a machine of the cooling plant, three blocks of coils and fans: Hot Water in, Cold Water
  out, up to 100 mB a second, as much as the air around it allows (a cold biome all of it, a desert a tenth). Its fans
  sound as the Cooling Tower's while it works.
- The Exa's data cables, one for every line: the Cat 8 Cable (access, 1,024 items a tick over 48
  cables, shorter than the Cat 6a as the real one is), the CPO Fibre Cable (backbone, 8,192 over 2,048), the
  Hollow-Core Fibre Cable (long distance, 1,024 over 40,000) and the Photonic Link Cable (high compute, 32,768 over
  64). An Exa board carries its optical port itself: an Exa Mainframe, Cluster Management Computer or WAN Gateway takes
  the fibre with no Optical Network Card.
- New WAN Gateway Computers: the Exa's, on the Exa Mainframe's cabinet; Sun's Netra line, one an era of
  SPARC (the Netra T1, 240 and T2000, Prophet's Netra SPARC T4-1 and S7-2), and Pakard's Integrum cx line, one an era
  of the Itanic (the cx2600, cx2620, cx2800 i2 and cx2800 i6), each in its house's dress and on its house's server
  board of its era. They come with their recipes later.
- The WAN Gateways' ports numbered: each back port's number printed over it with its link lamp beside it
  (green while its line is up, red while it is down, dark with no card), and each line module and blank on the front
  carries its port's number at its top, on every gateway.
- Manuals: a picture of a desktop can fill Settings and the Task Manager with what the example machine
  of its era says of itself (`"example": "machine"`), the Network window with an example network's storage
  (`"storage"`) and the Network Manager with its Services tab (`"services"`). Settings and the Control Panel, the Task
  Manager, the Network window, the Services tab and the Midsoft Boot Manager of a machine with Frames 7 and Frames XP
  are pictured in their manuals.
- The Exa's parts, each its own item, in a creative tab of its own: 66 processors (chiplets, a neural
  processor in each, efficiency cores counted), 21 graphics cards, 16 compute cards, 6 neural processor cards, DDR5 and
  DDR6 memory with the processing-in-memory modules, 26 boards on PCI Express 5.0 to 8.0, hard disks to 320 TB, NVMe
  drives to 8 PB and three computational drives, the PowerTitan supplies and the racks' power-shelf modules, and IMB's
  seven quantum processor modules, Kookaburra to Albatross.
- The Advanced's late parts: the data centre cards, the Envya Tessera B200 and B300 and the Velocion
  Radiance MI355X, with CDNA 4's dies to make them; the first neural processor cards (Doodle TPX 7, Amazone Trainium 3,
  Midsoft Maia 200); the Velocion Epic 9005 (Turin) and Threadkiller 9000 (Shimada Peak) processors; the Integra Servo
  6980P (Granite Rapids) with its board, the MF EEB-A Server Board (2x LGA 7529), and its dies; and a DDR3 RDIMM for
  Pakard's last Itanic boards, which stayed on DDR3.
- Slots: every board's slots are its chipset's, each of a width and wired with its lanes; a card too wide
  for a slot does not go in, and one in a slot with fewer lanes runs slower, by an eighth at the most. The two x16 slots
  of a board made for two cards share their lanes, x8 each once both hold one; a mining board's x1 slots take a card on
  a riser. The assembly screen draws each slot at its width, its lanes printed on the board, and says in its tooltip
  what a slot takes and what it shares. A server's expansion seats are not its board's slots one by one: each card sits
  in the board's first free slot that takes it, so a Vintage server's ISA cards find the ISA slots at its board's end.
- Linked graphics cards: two to four cards of one chip linked by their bridge (SLI, SLX with its HB bridge,
  CrossWire, bridgeless from the R9 290, EVLink) run as one, 1.8, 2.4 or 2.8 times one card, in one queue, their video
  memory mirrored, or pooled over EVLink. The bridges are items, set in the bridge seat over the cards, which says why
  a pair does not link; the front panel's GRAPHICS row shows the link and its gain, or the lanes each card runs at. A
  Mainframe's bridge sits over the tops of the risers in its card cage. Two Tridex Voodoo GFX link by the Tridex SLI
  Cable, a ribbon, each drawing every other line.
- AI: every graphics chip has a matrix factor, by how far its units multiply matrices, and every Exa
  processor a neural processor; compute cards and neural processor cards light no monitor.
- Disks: a disk says how fast it reads and how long it takes to find what it reads: 120 MB/s and 10 ms for
  a hard disk, 500 MB/s and 0.1 ms for a SATA SSD, 3,500 MB/s and 0.02 ms for an NVMe drive.
- Sun Mesosystems, Prophet and Pakard: the SPARC processors, SuperSPARK to SPARC M8, on their MBus, UPA and
  Fireplane modules and their sockets, and Integra's Itanic, Merced to Kittson; the boards their houses made for them,
  each assembled on a jig of its own, the SPARC M7's on the Standard's DDR4 with a DDR4 RDIMM of its own; their
  sockets, the SBus slot and their dies.
- Notebooks' parts: the processors and graphics of the notebooks of every era, soldered in them, as data
  for the notebooks to come; and the SO-DIMMs, EDO to DDR5, which only a notebook's board takes.
- Houses: the hardware makers, Integra to Tallas, by the names their parts print, and the new software
  houses (Sun Mesosystems, Pakard, Doodle, Metta, Stuttgard Lab, Chronos Group, Flagstaff Foundation, Neurotic and
  ClosedAI); seventeen of them with their marks, the full mark and the 16 x 16 symbol, for a light surface and a dark
  one, for the boot screens and the hardware that will wear them.
- Workstation Computers: a Personal Computer built for heavier work, one sober tower of each era, Vintage
  to Exa: two processors side by side, eight memory modules, seven cards and four disks on the two-socket EATX boards,
  and the bays its front draws. The Vintage's takes a new board, the MF EATX Vintage Motherboard (2x Socket 8), for
  two Pentium Pros. Each is made of its case, its own bezel and two of its era's case fans. Opened, it shows its
  two-socket board as it stands in the case: both processors under their coolers side by side, each with its four
  modules, and the expansion slots below them, from the Vintage's board to the Exa's.
- Sun's and Pakard's workstations: the SPARKstation 1, 5 and 20 and the Ultra 1, pizza boxes whose lid
  comes off, the Ultra 60 and the Blade 1000, Sun's towers, and Pakard's zx6000, its Itanic tower; each opened shows
  its own board, its processors, memory and cards, and the supply, drives and fans it carries. Their hardware is
  closed: each takes its own board alone. The Sun-4c board of the SPARKstation 1 and the SPARKstation 5's board carry
  their processor soldered on, the SPARC 25 and the microSPARK II 110, shown in their seat under a padlock and made of
  the microSPARK die; their processors' modules carry their own sinks, so they take no cooler.
- SBus graphics cards: Sun's CG3, GX, TurboGX and ZX, for the boards with SBus slots.
- The Exa's computers: the Exa Personal, Crafting and Cluster Management Computers, in the Exa's three
  cases.
- Exa monitors: the Exa Monitor; the Exa Touch Monitor, touched where it stands, a tap, a long press or a
  drag; and the Holographic Monitor, its picture projected over its plinth, swaying and crossed by a line of light,
  and made wider, up to four blocks, by using the plinth while sneaking. Sat at, its screen is framed as a projection.
  A projection holds four monitors' video memory for each block of its width and, while
  lit, keeps its computer working, so the computer draws more power and runs hotter. The Exa Peripheral Cable,
  titanium, reaches 24 blocks.
- Floor Servers: a real server standing on the floor, for small networks and the early game, with no
  rack: two blocks wide, one tall and two deep, placed whole, lying with its top cover off and the parts of its own
  server in view, its board with all that is on it, its supplies with their watts and five numbered fans that turn
  while it runs. One of each era, the Legacy's to the Exa's, Sun's Enterprise 450 in the Vintage and
  Pakard's Integrum rx4640 and rx3600 in the Legacy and the Transition. Each holds one server of its own, which joins
  the network at the Floor Server, runs every service a rack server runs and stores the network's items on the drives
  in the bays of its front; its window shows those bays, its power switch, its server's card and a button that opens
  its server's assembly, the server switched off. The generic ones take the rack servers' boards, Sun's and Pakard's
  their maker's own: the Gigaplane, the zx1 and the zx2. Broken, it is given back whole, its server and its drives
  inside, and placed again it is the same server. Each one's own server, which no rack seats, is shown beside it.
- Notebooks: 95 portable computers, each after a real one, from the Kompakt Portable of 1983 to the
  Formwork and the Exa's, an item and a block at once. Used in the hand, the lid opens and it is held up, its desktop
  at a monitor's size; sneaking, the lid closes and it sleeps, every window kept, off its network until it wakes. Set
  on a desk, sneaking or not, it stands with its lid open, its screen live in the world as a monitor's, and runs on in
  the hand when picked up. Its processor and graphics are soldered to its own board; its window, sneaking with the
  lid closed, shows its underside with the cover off: what is soldered on the board, which says so when pointed at, a
  seat for each part that swaps (SO-DIMMs, a disk in its caddy or an M.2 stick, a Wi-Fi card on the ones that took
  one), its battery's seat, the BATTERY readout, the LID OPEN switch and the BATT lamp.
- Notebook batteries, one an era, fitting every notebook of their era: each holds its notebook's
  watt-hours less its wear, a little with every full charge down to half of new; its icon shows two bars, its wear
  as a power supply's and its charge over it.
- Notebook chargers, one an era (45 to 140 W): a brick on the desk, a power line into its back, its cord
  taken in hand and plugged into one notebook within three blocks. It runs an awake notebook and charges its battery
  from what is left, and fills a sleeping one's battery; its window shows what it is plugged into, its line and the
  charge going in.
- Notebook docks, one an era: the Expansion Base, the Port Replicator, the USB Dock, the USB-C Dock and
  the Exa Dock. A notebook of the dock's era set on it stands on it as one block, charged by the dock's power line and
  joined through it to the network and its monitors; with its lid closed it runs on, its picture on the dock's
  monitors, while the dock's LID CLOSED: DISPLAYS switch is on. Its window, from the dock's plate, shows the notebook,
  its power, its network and its two monitors.
- The Formwork's four expansion cards, USB-C, USB-A, HDMI and Ethernet: its ports are the cards in its
  bays, and a line behind it takes only what a card gives it a port for.
- The notebooks' bench recipes and their keyboard, and the processor dies their own processors are made
  of: the Integra 8088 and 286, the PowerQ 603, the Pentix M's Banias and Dothan, the Centro Duo's Yonah, the Atomos'
  Bonnell and Airmont, the Velocion Bobcat, Broadwell, Skylake, Ice Lake, Tiger Lake, Meteor Lake, Panther Lake,
  Quince's Q4 and Q5, the Snapdrake Oryon and the Snapdrake SQ's A76.
- Portables: a Lock button on a strip beside the held-up screen, and an auto-lock time in each system's
  settings, as a real one's: qOS's Auto-Lock, Droidix's Screen timeout and Frames Pocket's Power. A player holding a
  portable up lifts it before the chest, a tablet in both hands.
- The web: seven browsers, each with the systems of its day: Mosaik, Netscope Navigator, Internet
  Expedition, Fireferret, Chromo, Safaro and Ledge. They open the pages of the network's sites and of the federated
  networks', with an address bar, links, forms, Back and Forward, cookies and a start page each, and each has its own
  pages for a name not found, a connection refused or timed out, and a certificate not trusted, with its way to go on
  anyway and Not secure after it; a trusted HTTPS page shows a padlock. Every portable has its family's browser:
  Safaro on qOS, Chromo on Droidix and Expedition on Frames Pocket.
- Midsoft Blazar: websites written as .blz components of HTML and Sigma# (`@page`, `@inject Network`,
  `@foreach`, `@if`, `@onclick`, `@bind`, `@code` and components inside components), from Virtual Studio's Blazar Web
  App and Blazar Component Library templates, put on a Linux or Frames server with Project, Install as Service...
  (port, https with the network's certificate, memory limit, start and restart). A site keeps a session for each
  browser, under a cookie of its own, for a minute after its last visit, and a form's accented letters arrive whole;
  its program, cached pages and sessions weigh on the server's memory, past its limit a browser gets 503, the
  Task Manager and `systemctl status` show its weight, and its own network opens its status at `/_blazar`.
- Ready-made websites, on media of their era found in the world: Mining Log, Miners Board, Steve's Home
  Page, Mirror Front Page, Overworld Portal, Factory Status, Overworld Supply and BlockWiki. Each is put on a server by
  its Setup (address, port, folder, as a service, with or without its sample content); the shop, the dashboard and the mirror's
  page read the network live.
- Postie: sends a request to a server by hand (method, address, query, headers, body, bearer token) and
  shows the answer's status, time, size, body, headers and cookies, keeping each request sent to send again.
- Mirror Servers: a server program, on Linux, Frames and the BSDs from the Legacy, that hosts the
  network's repositories (a system's packages, updates, stores, boot images and players' repositories), each as
  complete as what was brought to it: uploaded from the disc in its drive or from what a computer installed from
  media, synced from another mirror of the network or of a federated one, or restored whole from the backup tape of a
  complete mirror found in abandoned datacenters. Each missing package says where to get it, and a players' repository
  takes what Virtual Studio publishes into it. Computers install from the network's Mirror Servers or from the sources
  their system lists: apt's sources.list, pacman's mirrorlist, GENTOO_MIRRORS in Portage's make.conf, pkg's
  repositories, `pckmgr source` on Frames, and Linux Mint's Software Sources, which lists the mirrors fastest first.
  Installers offer the desktops a Mirror Server holds, and the firmware starts over the network the boot images it
  holds. With no desktop to open its window on, `mirror` at the prompt does the same: status, upload, sync, restore,
  missing and new. A copy that cannot write to the mirror's disk stops and says why, in the Mirror Server window and
  the event log.
- Remote desktop: another computer's desktop on your screen, full screen under a connection bar or in a
  window, its picture by the way between (60 frames a second over fibre, fewer colours across a federation, a grey 2
  over a telephone line): Remote
  Desktop Connection on Frames (recent computers; display, the clipboard both ways and your disk C seen there), PC
  Elsewhere (to a host waiting for calls, over the network or a modem), GNOME's Connections, KDE's KRDC, the UNIX VNC
  Viewer with its F8 menu, and Quince's Screen Sharing. A computer lets others in from System Properties' Remote tab
  (anyone of its network or listed players, and VNC sharing), a server from the start; RDP locks the far monitor,
  which says who is connected, from where and since when, and signing in there ends the session. A computer of a
  federated network is reached through a gateway forwarding port 3389 or 5900.
- TeamPeeker: a partner's computer by its name and a one-time code, on the network or a federated one with
  no port to forward, for remote control or file transfer. Free for personal use, it suspects commercial use after a
  few minutes, or at a server farm, and ends the session, until a licence file found on sticks in abandoned buildings
  is loaded.
- Remote access controllers: every rack server answers at its name with -mgmt, in a browser of its
  network, even switched off: its system, power, hardware and health, Power on, Power off, Reset, and a Virtual
  Console showing its power-on self-test and its system starting.
- Neverstop: the Pakard NS16200, a 2U rack server of the Transition on Pakard's zx2 board, and NonStop OS
  J06.14, which runs on it alone. Two in one rack run in step, each process with its backup on the partner, and when
  one goes down the other takes every process over with no transaction lost, the failover in the rack's event log;
  the rack's card and a PAIR lamp show the pair. At TACL's prompt, STATUS lists the process pairs, STATUS PAIR says how
  the pair stands and PEEK gives a processor's figures.
- The Rescue Stick: a bootable USB stick found in abandoned computer shops, hacker dens, Midsoft offices
  and startups, which starts any computer of the Standard or later on a small system of its own: a menu (start, start
  into memory, safe graphics, the memory test, the first disk) and tools to repair a file system, recover deleted
  files, mend the start-up, check a disk's health and wipe a disk, installing nothing.
- Notes and a music player on every portable, from the factory: notes kept on the device, a line copied,
  cut and pasted, and a saved note shared to a computer as a text file; songs copied from a computer's music folder
  and played out of the portable as its carrier walks, silent once it is put down: qTunes on qOS, Soundfoundry on
  Droidix and the Media Player on Frames Pocket.
- Continuity: a qPhone switched on in the inventory hands a Quince computer of Quince OS X or later its
  open note, offered in the Dock to take up in TextPad, and its song, which plays on in the computer's qTunes from
  where it was. What a qPhone copies is on the computer's clipboard too, and pasting it says where it came from.
- The modem's lights in the taskbar while a dial-up call is up: Frames 95's two lights, Frames XP's two
  screens with the call's speed and length, and GNOME 2's Modem Lights applet.
- A JumpStart install shows the OpenBoot ok prompt and the install going on; a Hyperdome's card boxes each
  partition's boards, the running one and the standby, and its service panel shows the standby partition.
- Databases: every network's engine keeps the master database (its catalogue of items, its Operations,
  servers and the system tables `tables`, `columns`, `views`, `procedures`, `jobs`, `hosts`, `dns`, `sessions`,
  `warnings` and `crafting`) and the databases players make beside it: `CREATE DATABASE` on the network's servers or on
  servers of its own (`ON`, `LOG ON`), `ALTER DATABASE ... ADD FILE`, `USE`, and tables named `shop.prices`. Each engine
  writes a database's files on the servers with its own names, growing 64 MB at a time; a database whose server is
  away is Recovery Pending until it comes back, and a new Mainframe takes over the databases whose files lie on its
  servers. `DROP` and `TRUNCATE DATABASE` refuse a database that holds items unless told `WITH ITEMS`.
- Tables: columns typed INT, REAL, TEXT, BOOL, TIME, ITEM or FILEPOINTER, with PRIMARY KEY, NOT NULL,
  UNIQUE and DEFAULT; `INSERT`, `UPDATE`, `DELETE`, `ALTER TABLE`, `TRUNCATE`, `DROP` and `CREATE INDEX`. `QUERY` reads
  rows whole: joins, `WHERE`, `GROUP BY` with COUNT, SUM, AVG, MIN and MAX, `HAVING`, `ORDER BY`, `DISTINCT`, `CASE`,
  `WITH` and subqueries, limited in each engine's own words (TOP, LIMIT, FETCH FIRST). An item is found by its id, the
  end of its id or the name the game shows, so `WHERE item = 'Oak Planks'` and `LIKE '%planks%'` find planks.
- Item tables (`CREATE TABLE ores AS ITEMS`): a table that holds real items, a row a kind, set apart on
  the network's servers so nothing else takes them; items go in and out with `MOVE` and `SELECT`, never by writing
  rows.
- Triggers that run after rows are written, changed or taken out (32 deep, with `inserted` and `deleted`),
  transactions over rows (`BEGIN TRANSACTION`, `COMMIT`, `ROLLBACK`), procedures with `@parameters` given by place or
  by name, and `WAIT` (`WAIT 30`, `WAIT 100t`, `WAIT 5m`), which pauses a procedure, trigger or job in the world's time
  without holding the tick and survives a save.
- What a database weighs: each row of the catalogue and of the tables takes 128 bytes of the Mainframe's
  memory; when memory is short part of the index waits on the disk and the network's work slows to match, which htop
  on the Mainframe shows. Subframes lend their memory to the index, a run of the item kinds each, and a lookup on
  another frame pays its hop on the data cable. Drives move items at their own speed (about 30 a second on a hard
  disk, 125 on an SSD, 875 on NVMe), and a power cut while a disk writes can corrupt a file.
- The Operations log keeps the statement that set each Operation going: the Network Interactor's and the
  ISMS's Operations show it, with Copy query and Open in the studio, and the `operations` table has it in its `query`
  column.
- ISMS: the Object Explorer lists the databases, their tables, triggers, indexes and the System Tables;
  New Database, Database Properties (state, size, rows, what is kept in memory, the files and what fills them) and a
  table's Design open in windows of their own; a picker on the toolbar chooses the database a query tab uses, and a
  refused statement shows in red in Messages, numbered as the running engine numbers it.
- Network Interactor: an item's detail says where it lies, by table and server, and the Advanced request
  chooses the tables a request pulls from.
- Network Manager: the Map's Index view shows how the index lies on the frames, each frame's run of item
  kinds, rows and memory, and the hop of each link in milliseconds of the world.
- Sigma#: `Iql.Connect` opens a connection to a database of the network from a connection string
  (`Server`, `Port`, `Database`, `User`), whose `Run`, `Query` and `Exec` take their values apart from the statement,
  so no value changes what a statement does; Blazar pages reach it as any program. `Uri.EscapeDataString` and
  `Uri.UnescapeDataString` write and read text as a web address carries it.
- Prophet Database, a fourth Network Operations Engine, from Prophet 7 in the Vintage to 26ai in the Exa,
  and with it the declared states (KEEP, WATCH, FORGET) and the features of its versions: PL/IQL, the catalogue split
  by mod, materialized views, RMAN backups, queues, Data Guard with a standby Mainframe, switchover and failover, RAC,
  Flashback Query, GoldenGate copies to a federated network, pluggable catalogues kept for a team, In-Memory items,
  Autonomous tuning and blockchain tables, whose rows nobody can change. A version without a feature answers
  ORA-00439. Its icon is the house's database drum, taller and red, drawn for every desktop look.
- Prophet IQL Developer, Prophet Database's studio from the Standard: its connections tree, the pluggable
  catalogues, a worksheet with Explain Plan, and the Data Guard page with Switchover, Failover and Validate. Its icon,
  a worksheet with a pencil beside the house's drum, is drawn for every desktop look.
- Near-data processing in the Exa: the Vaultis Bolt NVMe CS computational drive filters and sums a query's
  rows where they lie, and DDR6-PIM memory runs its steps in memory, on Prophet Database from 11g and on NextgreIQL
  with `CREATE EXTENSION nearscan`. `EXPLAIN PLAN FOR` and `EXPLAIN QUERY` show each step and where it ran.
- A request of a fluid fills the empty containers kept in the computer's local storage first, an empty
  bucket becoming a full one, so fluids reach the player as items.
- AutodeckCAD, Autodeck's drafting program, a professional one that asks for a Workstation Computer's two
  processors: a structure drawn block by block in a 3D view with the blocks of the player's inventory (Block, Fill,
  Wall, Move, Copy, Mirror, Rotate, Erase, layers with Hide above and Ghost below, Undo), a command line where every
  command can be typed, the bill of materials against the network's stock with Request what is short as Operations
  (every kind a drawing holds),
  Send to projector (turn, mirror, every layer or layer by layer, only what is missing), and `.adk` drawings. It wears
  its era's face: AutodeckCAD 2002 on Frames XP, 2010's light ribbon on Frames 7, the dark ribbon on Frames 10, Frames
  11's flat one, and the Exa's on Frames 12, whose Assist drafts three variants from a sentence, priced against the
  stock.
- AutodeckCAD on MC-DOS: `adk` takes the whole screen in green, the drawing in wireframe with its hidden
  lines removed, the screen menu down the right and the command line along the foot.
- With Create installed, AutodeckCAD exports a drawing as a Create Schematic, printed by the network's
  printer on an Empty Schematic from its tray, ready for a Schematicannon, or saved to the player's schematics folder.
  A Schematicannon against a Logistics Uplink's item face takes its blocks from the network's storage.
- The Holographic Monitor draws the Network Manager's Map as a volume when the window is left on the Map: each
  machine as the block it is, on one of three floors, with its name and a line of light to what it is joined to, and
  pulses along the lines of the busy ones; and a machine part by part, its parts drawn out to its sides in named groups,
  from the Map's side panel. Using the picture opens the computer, as using the plinth does.
- Slurry, the supercomputers' job queue: every job a supercomputer runs (a weather forecast, LINPACK, a
  seismic survey's imaging, a big query) waits in it for its nodes, in the order sent, a smaller job going past one
  that does not fit; LINPACK takes the whole machine. A job runs as fast as its nodes and works them flat out, so
  their racks heat: without liquid cooling a hot rack slows its nodes, and an overheated one stops them. At a Linux
  prompt with the slurry package, `sbatch`, `squeue` and `scancel` send, list and cancel jobs.
- Weather, a program that shows the world's weather days ahead: a card for each day with its sky, when the
  rain or the thunder comes and goes and how sure; today's spells and the world events coming; and how the network
  works it out. A computer alone sees six hours, a server a day, a supercomputer five days on eight nodes and ten on
  forty-eight; a network's forecast is kept and every computer on it shows it, run on its own every few minutes.
- LINPACK and the TOP500: an HPL job measures a supercomputer's Rmax and puts it on the server's TOP500
  list, which a new ready-made site, TOP500, shows; first place makes the advancement "Number One". Sigma# programs
  read the list with `Supercomputers.Top500()` and today's weather in words with `Supercomputers.WeatherToday()`,
  and the Overworld Portal's weather line now says the real weather.
- The Seismic Survey Station, two blocks long, finds the ore under the ground: it strikes the ground 512
  times, its geophones listening, writes the survey to the network and sends it to a supercomputer enough for its
  square (32 x 32 to 256 x 256) to be imaged, layer by layer. Made of eight Geophones, a new component.
- The Seismic Viewer opens a station by the name it goes by, its own network's or a federated one's: the
  ore bodies in 3D with their coordinates and north (while imaging, the ground's outside, the layer reached and the
  unknown hatched), the ground in slices from the side and from above with its depth and the ores to show, each body
  with its centre, depth, spans, blocks and how sure (shown in the volume, marked on your maps, copied), and the
  survey's facts. Views save to `.svw` files and open again.
- The Seismic Map: "Export map..." prints a slice's band on parchment, which shows its picture in the hand
  and in an item frame and opens large to be read.
- Big IQL queries, a million rows and more, run on the network's supercomputer split across up to 32
  nodes, and the prompt waits for them; `EXPLAIN` shows the parallel plan and how long it takes against the Mainframe
  alone. Where a supercomputer is ready, a query reads up to a million rows instead of 100,000, so a single large
  table reaches the parallel plan too.
- The Cluster Manager's window, reworked: Inventory lists every machine, the supercomputers, the datacenter
  sections, the AI clusters and groups of any servers you make, each taken with its admin password (set with
  `passwd --admin`; `passwd` alone says whether a server has one), a federated one by BorderLink's call right; Jobs is
  Slurry's queue; Images installs, updates and
  removes systems and programs from the network's Mirrors on a whole group or cluster, a system by network boot;
  Monitoring shows each managed machine's load, heat and draw; Alerts lists what needs a look; Research, with J's
  Industrial, its research groups.
- A new book, "Embarrassingly Parallel": supercomputers, Slurry, jobs, seismic surveys and groups of
  servers.
- Artificial intelligence: the AI Rack, a cabinet of the Standard, the Advanced and the Exa that takes AI
  Servers and their units only, with water at its top. An AI Server is two bays tall, its baseboard pooling eight
  graphics, compute and neural processor cards (Doodle's TPX, Amazone's Trainium, Midsoft's Maia) with no slot cut.
  The GPU Interconnect Switch adds the rack's video memory up, the Power Shelf feeds its AI Servers on a busbar
  whatever their own supplies give, the High Compute Switch joins racks, and the Rack CDU takes water onto the chips;
  without it a hot AI Rack's servers slow.
- The Cerebrum Systems CS-3, the Advanced's wafer-scale engine, three bays of an AI Rack: a whole wafer
  with 44 GB on it, lent to the rack's running AI Servers, the fastest tokens of all while a model fits on the wafer.
  It runs only with a Rack CDU in its rack. Its engine, the Cerebrum WSE-3, is a whole wafer the Packaging Line seals
  uncut, through the Advanced's lithography from its own mask.
- AI software: the frameworks Lantern, Theia, Espresso, TensorStream and PyLantern, with OpenCompute for
  any maker's cards, the NeuroSim simulator, and the inference services TensorServe and vServe.
- The Neural Manager: the network's AI in one window on every desktop and on MC-DOS (neuralmgr), its
  pages Overview, Models, Datasets, Trainings, Servers and This PC; Servers heads each AI Rack's machines with a
  strip of its CDU's water, its Power Shelf and its Interconnect. Models are made with a name, an icon and a tile,
  their weights written over time, trained, fine-tuned, carried into a next generation, loaded and unloaded; a
  training writes checkpoints, goes back to the last one when its machine loses power, pauses and stops.
- The AI's statements, at any IQL prompt, in scripts and jobs: SAMPLE (items, STOCK OF an item, PLANS OF a
  database) INTO a dataset, TRAIN, INFER, LOAD and UNLOAD, each with a priority; TRAIN, INFER and LOAD are Operations
  of their own in the Mainframe's log and terminal that hold no queue. From Sigma 3, Operations.Sample, Train, Infer,
  Load and Unload. A model learns each sample of a dataset once, and a stock series teaches forecasting, never making
  the item; a SAMPLE whose dataset cannot be written gives back the items it read.
- Synthetic items: the network counts, store by store, how many of its items models made; moving them
  between servers carries the count, and items that leave the network leave it. A model trained past half synthetic
  collapses, and what INFER fails to make comes out as AI Slop, which a composter takes; the Model Collapse challenge.
  The server config's [ai] section lists what INFER may make and what each item costs, and turns AI Slop off.
- Forecasts: a forecasting model trained on a stock predicts it days ahead. The Automation Manager's
  Forecast job crafts before a stock runs out (CRAFT n item WHEN forecast(item, days) < n), and the Predictive Cache
  takes a forecasting model in its Properties, reads coming 20% sooner with it.
- The Plan Coach: a model trained on a database's timed plans and loaded on the network reckons
  NextgreIQL's plans; Nextgre Planner Studio marks the steps it reckoned learned and lists it among its statistics.
- AI Vector Search in the Prophet Database: CREATE VECTOR INDEX ... USING MODEL over an item table, the
  VECTOR type, VECTOR_DISTANCE and VECTOR_EMBEDDING, a query ordered by distance showing what made each row alike,
  DROP INDEX, ALTER INDEX ... REBUILD and SHOW VECTOR INDEXES; Prophet IQL Developer lists the vector indexes with a
  page each.
- The Tallas HX1, an Exa card with one model cast into its silicon, serving only it, fast and on little
  power; the lithography program's Models tab writes a trained model's mask set on an Exa station.
- Supercomputers train models too (sbatch train), the Cluster Manager lists the datacenter sections that
  hold AI Racks as AI clusters, and an Accelerator Pool lends its sleds to the AI Servers that serve models.
- Pretrained models on USB flash drives, now and then in university labs and datacenters of the Standard
  on, their tooltip saying what model each holds.
- Two new books: "Teach Your Graphics Card to Hallucinate", the AI; and "Paying More for Less", Quince's
  computers and systems.
- Locks with a name and a time: `LOCK 64 iron_ingot AS 'rocket' FOR 30m` lets go by itself when its time
  runs out, `UNLOCK 'rocket'` lets go of that lock alone, and `CRAFT 1 rocket USING LOCK 'rocket'` spends what it holds.
  Locks keep their owner, are saved with the world and come back after a power loss. A LOCK and an UNLOCK leave a row
  in the Operations log, with a SubOperation for each server.
- `LOCK ... IN MEMORY` keeps a hot copy of what it holds in the Mainframe's memory, or a machine's named
  after ON, 4 MB an item, shown as the process lockcache; it warms from the disks at their speed, and a request using
  the lock reads it without the disks' wait. A power loss empties the copy, and it warms again after the boot.
  `FOR NETWORK` sets a lock aside for a federated network, whose RECEIVE takes it first.
- What a request does with held items: `WAIT 5m` waits a time of its own, `NOWAIT` fails at once, and
  `SKIP LOCKED` takes what is free. The Mainframe finds two Operations waiting on each other every second, and the one
  of lower priority, or the newer, gives way with the other's id as the cause.
- SEND and RECEIVE with federated networks (`SEND 64 iron_ingot TO NETWORK 'Base B'`, `RECEIVE 16 diamond
  FROM ANY NETWORK`), `CRAFT ... ON NETWORK`, `QUERY ... ON NETWORK` and `LOCK ... ON NETWORK`, each by the right its
  port grants; and with AE2, Refined Storage and Create through the block that joins them, `VIA` picking the block. A
  SEND to Create is packed by the Logistics Uplink's Packager out of the network alone, for the address after
  `ADDRESS`.
- An Operation's life: `PAUSE`, `RESUME`, `RETRY` and `CANCEL OPERATION`, and `SET PRIORITY ... FOR
  OPERATION`; in a procedure, trigger or job, `WAIT FOR OPERATION @last` and `WAIT UNTIL STOCK iron_ingot >= 64
  TIMEOUT 10m` hold the rest of the body without holding the tick.
- Composed Operations: `LOCK FETCH CRAFT 64 torch` locks what it uses, brings the rest from a federated
  network and crafts, as one Operation with its steps as SubOperations; `THEN` chains different items, up to eight
  steps. `CHECK CRAFT` says what a craft would use, what is missing and where the rest is.
- `MIGRATE` moves an item, the most asked for (`HOT 50`) or the least (`COLD 200`) to the disks of a tier;
  `SCRUB` reads every disk and mends what a RAID copy, parity or a ZFS mirror can; `RESTORE BACKUP 'nightly'` and
  `EXPORT TABLE ... TO 'file'` or `EXPORT LOG OPERATIONS` write their rows in the log, and so do the Backup Service's
  backups.
- Sigma's `Operations.Send`, `Receive`, `Lock`, `Unlock`, `Pause`, `Resume`, `Retry` and `Compose`.
- interac: `lock 64 iron_ingot --as rocket --for 30m`, and `locks` and the Locked tab show each lock's name,
  owner and time left.
- The Network Interactor's detail of a settled Operation that did not go through whole has a Retry button.
- fetch, on every system of the Transition era and after with nothing to install: it takes the terminal
  and turns the system's logo in three dimensions, its faces lit and its sides darker, shaded with characters, beside
  who is signed in and a readout of the machine, until any key gives the terminal back. Running it on all sixteen
  such systems with a prompt earns the new challenge The Gigalarper.
- The AI Rack's Power Shelf wears as a redundant supply does: its four units carry what its AI Servers draw,
  its tooltip shows each one, a unit failing is warned of in the event log, and when the last fails every AI Server it
  feeds goes down, none coming up until the shelf is replaced.
- Ethera (ETA), the world's second chain. miner --coin eta mines it on graphics cards alone, each card
  only while its video memory holds the DAG, which grows every 60 blocks and retires a 2 GB card at epoch 30, a 3 GB at
  158 and a 4 GB at 286; processors are no use to it and ASICs cannot mine it. A block every fifteen seconds pays 2
  ETA, until the Merge at the block the server sets, after which nothing is mined and validators make the blocks.
- Staking Ethera: a validator of 32 ETA from the Crypto Wallet's new Staking tab, its key file written
  beside the wallet; Lightkeep, the validator client at the prompt (lightkeep validator start, status and stop), signs
  for every key file its computer holds, every epoch of about six minutes it signs earning by the stake and every epoch
  it misses costing as much; the same key signing on two machines is slashed, losing one ETA and leaving the chain 36
  days later. Validators wait in an activation queue and leave through an exit queue, four an epoch, and what they hold
  above 32 ETA is swept to the wallet every four epochs.
- The Staking Pool, a service on a rack server, stakes Ethera for those with less than 32 ETA: every 32 ETA
  pooled becomes a validator its server signs for, its rewards shared by stake less a fee from 0 to 100%. The Staking
  Panel shows a network's pools, their stakers and their validators, and on the pool's own server its settings.
- The Crypto Wallet switches between TRC and ETA at its top right, a wallet getting its Ethera address the
  first time; it lists deposits, staking rewards and stakes back, and the phone's wallet names them too.
- Ethera's settings, in the new [ethera] section of jscomputers-server.toml: target_seconds (15), reward
  (2 ETA) and merge_height (20,000).
- The Vaultis Coldkey, a cold wallet of the Transition: plugged into a case's USB port, the Crypto Wallet
  lists it and the first computer gives it its Teracoin address, its key never leaving the device. A send from it is
  signed by pressing its right button on the Coldkey the wallet draws, its left rejecting it; in the hand its screen
  shows its address and the balance it last saw.
- OpenSouk, a marketplace website installed on a server: one account buys and sells, with wallets added
  from the computer and the one sales are paid into; listings of items (held in the site network's storage, delivered
  to the buyer's network or collected at a Crypto Shop Terminal), files of up to 64 KB (each sale a copy, saved into
  the buyer's Downloads) and anything else (held until the buyer confirms, or three days pass). The site holds each
  payment in escrow and pays the seller, less a fee its admin sets from 0 to 100%, once the buyer has the goods;
  ratings, search, messages and disputes the admin decides. The browser draws its pages; curl gets them as HTML. The
  Crypto Wallet names a sale, the site's fee and a refund by their order.
- The Crypto Wallet's Pay window: a website that sells for TRC opens the wallet on it, saying who asks and
  its certificate, what for, the amount, the wallet that pays and where the TRC go; the wallet's PIN, chosen at its
  first payment, confirms it, and a Coldkey signs on its right button.
- The Crypto Shop Terminal, a kiosk two blocks tall of the Standard, its name on its topper: it sells what
  its network keeps into its tray, buys items at the shop's prices into the storage, and hands out OpenSouk orders
  waiting there, paid with a wallet on a USB stick, a Coldkey, or the phone in the player's hand. Its card reader, the
  Payment Terminal, is a part of its own.
- Shop Manager, a program that runs a network's shop: its listings and prices, what it buys, the sales log
  with today's totals, its terminals and their names, and the wallets it is paid into and buys with.
- The portables' settings, each system's own: brightness, dark mode on the systems of 2019, the size of the
  letters, wallpaper (a photo of the gallery may be one), sounds, low power, what each app takes and has spent, what
  may alert, privacy, erasing everything, and the Developer options behind seven presses on the build number.
- A passcode or a pattern on a portable: four digits, six from 2017 on, or Droidix's nine dots, checked by
  the server. The lock names the portable's owner, five wrong tries make it wait a minute, and only its owner may then
  be let in without it.
- Apps for every portable: a Clock (alarms by the world's time, a timer, a stopwatch) and a Calculator from
  the factory, Files on Droidix, and in the stores the Weather, which shows the forecast a supercomputer gave the
  network.
- The portables move as the real ones do: qOS's icons fly in at the unlock, apps grow out of their icons
  and go back into them, pages bounce, the control centre, the switcher's cards and the jiggling icons to rearrange;
  Droidix's ripples, drawer, recents and quick settings; Frames Pocket's busy wheel and its stylus's circle.
- Portables make sounds: an alert, the Clock's alarm, the clicks of the keys and the camera, at the
  portable's own volume; the alerts and the clicks can be turned off.
- Video on the portables, from the Droidix of 2009 on: 480p at 30 pictures a second, 1080p at 30 in the
  Standard, 4K at 60 and slow motion in the Advanced, as fast as the game runs and with the sounds heard round it. The
  gallery plays, cuts and likes them and sends one to a computer as an MP4, which the Media Player plays; the Advanced's
  phones and tablets film their own screen too. `media.max_video_megabytes` (128) caps one.
- Apps written by players for the portables, in Sigma# with the new `Phone` library: pages, lists, fields,
  switches, pictures and a canvas, drawn in each system's own look, with the location, the veins around, the camera,
  notifications and storage of the app's own, each asked for the first time. The same project builds an `.apk` for
  Droidix, a `.qpa` for qOS and a `.cab` for Frames Pocket.
- A Phone App project in Virtual Studio: an emulator of each family's devices beside the code, Start on the
  player's own phone over the Wi-Fi, and Publish into the family's store on the network's Mirror. At the prompt,
  `sigma build --app <folder>` makes the package.
- The portables' stores list the apps players published, the games by themselves and the most installed
  first; Droidix also installs an `.apk` from its files once Developer options let it.
- Soundfoundry on the portables: the network's Soundfoundry Server streamed wherever an access point
  reaches, its library, playlists and liked songs, songs kept on the portable to play with no network, and the music
  sent to a computer's speakers. It is Droidix's own music app and in the other stores.
- Messages said in the Messenger come to the portables of whoever is not reading as an alert.
- The Metta AR Glasses of the Exa, worn on the head or in a face slot of Curios or Accessories: over the
  world they show the network's machines with what they are doing, their heat, power and storage, the cables lit by kind
  (V), the items the buses move, the event log's warnings, the way to a machine picked on the Network Manager's Map,
  and the desktop of a computer in the air (B). They reach the network through a Wi-Fi the wearer's telephone knows or
  through the telephone, and charge on the Advanced charging dock.
- Doomscrolling for Beginners, the handbook of the telephones and the glasses, among the books a computer's
  help prints, and pages in the Guide to Operations on a portable's settings, filming, apps made by players and the AR
  glasses, in English and Portuguese.
- Start screens of their own for the systems that had none. The Quince System welcomes you to Russet, Quince
  OS 9 brings its extensions in along the foot of the screen, Quince OS X shows its panel with what is starting, and
  from the Standard on Quince's systems go from the fruit's bar to a login window. Droidix on the PC, Frames 12 and
  OpenWindows have theirs, X comes up woven before CTWM, and a player's desktop comes up over its own wallpaper with its
  name and author. Quince's systems and Droidix also close behind something other than a bar with no name.
- Four advancements for the players' apps and the AR glasses: There's an App for That; Developers,
  Developers, Developers; The Future's So Bright; and Look, Ma, No Monitor.
- Quantum computers: IMB's quantum computer, the Exa's signature machine, built 3 wide, 4 tall and 3 deep
  from the QPU Chandelier, the Dilution Refrigerator, the QPU Control Electronics, machine casings and any glass round
  its console. A right-click hangs one of IMB's seven processors in the chandelier. Given energy, cold water, a way
  out for its hot water and 60 mB of helium once, it cools down to 10 mK in five minutes and is calibrated in one
  more; without any of them it warms, and starts over from there. Its console shows every plate's temperature, the
  qubits, the gates, the mixture, the draw and the problems it is on.
- OPTIMIZE, an Operation a quantum computer answers: the Mainframe sends it by itself the searches too big
  for its planners. Which recipe makes each thing of a craft, weighed all together instead of the first of each, so
  the craft takes the least out of storage; which server each raw material is drawn from; and the order of a long line
  of Operations, the shortest first within each priority. It holds none of the Mainframe's queues, and a craft whose
  search is held for 20 seconds goes on with the plan the network makes alone. NextgreIQL weighs the answer beside its
  own plans.
- Quizkit, IMB's tool at the prompt of every Exa system: `quizkit backends` lists the network's quantum
  computers, `quizkit jobs` what they are on, and `quizkit shor` has the key of a wallet found.
- CRACK, and wallets that stand against it: a Teracoin or Ethera wallet's public key goes on its chain the
  first time it spends, and from then on a quantum computer of 2,330 logical qubits, an IMB Peregrine or an Albatross,
  finds its key in minutes. An Exa computer makes wallets that sign with ML-DSA, whose addresses start with `trc1z`
  and `eta1z` and whose keys are never found. The Crypto Wallet's Wallets tab says which keys are exposed, and
  `quantum_attacks` in the server's settings turns the searches off.
- The Data Port, an entry of the chain's machine kit that puts a machine on the network by itself.
- A book for the quantum computer, Spooky Action at a Premium, and a section on quantum computing in the
  Guide to Operations.
- Three advancements for quantum computers: Absolute Zero, Roughly; All of the Above; and Not Your Keys,
  Your Coins.
- The Exa's materials: ilmenite and magnesium lie in the deepslate, a vein every 32 chunks, and
  titanium is won from the ore as the real one is, by the Kroll process: chlorinated with coke in the Chemical Reactor
  into titanium tetrachloride, its iron leaving beside it as the Board Etcher's ferric chloride, then left as a sponge
  by magnesium under argon, and melted in the Induction Furnace. The Chemical Reactor gives two liquids from two
  outlets.
- The Exa's benches and machines: the Exa Electronics Workbench, with its digital microscope; the Exa
  Electronics Assembly Line, which ends in a robot's cell; the Exa Lithography Station, its extreme ultraviolet
  through High-NA optics; the Hybrid Bonder, which joins dies copper to copper with no solder; and the Fibre Draw
  Tower, six blocks tall, which draws silica capillaries, stacks them into a preform and draws hollow-core fibre under
  helium.
- Recipes for everything of this update and for the whole Exa: every processor, graphics card and AI
  accelerator from dies of its own microarchitecture, its memory by its real amount and its lid of titanium; the
  boards, the computers, the racks and their units, the cables, the AI Servers, the quantum computer, the AR glasses,
  the telephones and Quince's, Sun's and Pakard's machines; and the parts they are built of (HBM4 and PIM stacks,
  co-packaged optics, MicroLED screens and projectors, waveguides, qubit chips). Each house's gateway has a bezel of
  its own, moulded in its own mould, and the bridges that link graphics cards are made at the bench too.
- The rest of the Exa's devices: its router, optical router, repeater, hub (ten ports), Server Router (64
  racks) and HBW Interface; its Import, Export and External Storage Buses (128 items a tick) and Crafting Interface
  (16 patterns); the Exa Wireless Access Point and Wi-Fi card, Wi-Fi 8, 80 blocks and 256 items a tick; the Epsilon
  EcoTonk ET-5880, the Epsilon Perfecta V39 II, the Artisan Cobble X, the MF PowerGuard 1500 Li, which carries 1,500 W
  for half an hour; the Exa's Pattern Encoder, Extended CD Drive, Vinyl RW Drive, Redstone Interface and charging
  dock; the Mining Computer (Exa) with its board and risers; and its coolers and 140 mm fan.
- EMI: with EMI installed, alone or beside JEI, J's Computers does all it does with JEI. The fill button
  writes a recipe into the Pattern Studio, a thing drags from EMI's list onto one of its cells, each class of a chip
  and each installer is listed apart, and an installer's page says who sells it and where it is found.
- The Hyperscale Datacenter, the largest of the abandoned buildings, of the Standard, the Advanced and the
  Exa: a campus of 96 by 64 blocks behind its fence, with some 200 racks in two halls, each in a section of a Server Router
  (the Standard's Server Racks and storage servers, the Advanced's and the Exa's AI Racks on chilled water, the Exa's
  immersion tanks, a backup row of Tape Libraries), the plant that cools them, a battery hall, an operations centre
  with a wall of 42 screens and the Mainframe's room. It belongs to Doodle, Amazone, Midsoft or Metta, or in the Exa
  ClosedAI, whose name stands across its front in letters of concrete. Its caged vault alone holds the largest models
  of its era.
- The Networked Village: about one village in ten, in each of the game's five kinds and their materials,
  is built round a working network of one era, from the Vintage to the Advanced: the Mainframe, a rack and the
  batteries in the Town Hall, the line along the street on poles from the exchange under its mast, and a router in
  every house, the library, the LAN house and the computer shop. Its servers still hold some of what the village put
  away. `villagers.networked_village_chance` sets how many are (0 for none), and `/locate structure
  #minecraft:village` finds them.
- What lies in the abandoned buildings: from the Standard on, a datacenter has two rows of its era's AI
  Racks; startups and hacker's dens keep pretrained models too, as datacenters and university labs do; a datacenter's
  chests may hold a mirror's copy on a backup tape, which a Tape Library restores, and a TeamPeeker commercial licence
  on a USB stick; and the websites ready to publish turn up in software houses, startups, game studios, libraries and
  hacker's dens.
- Overclocking: the firmware of a computer a player builds runs its processors faster or slower than they
  were sold, by the clock and by the voltage. A faster clock does more and makes more heat, more voltage holds a
  faster clock for far more heat, and the colder the processor the more it holds. A little past what it holds the
  system crashes sooner or later; far past it the machine goes dark and the board goes back to the processor's own
  settings, which the next self-test says. Integra locks its processors from the Standard on but for the K and the X;
  Velocion locks none.
- Liquid nitrogen: the Nitrogen Pot goes over a processor in the place of its cooler, and the Nitrogen
  Dewar, filled at an Air Separation Unit, pours into it with the computer's side off. While it holds any the
  processor is far under zero, and it boils dry in minutes.
- Processors: the Celer line is whole, eleven processors from the Legacy to the last of 2022, with the
  Processor 300 after them; the bottom of a maker's line is the same die as the top, and overclocks like it.
- Graphics cards: Integra's Arco, twenty cards of the Advanced and the Exa: for the desk, for the
  workstation (the Pro cards), with no fan of their own, and the Exa's.
- UPSes: a PowerGuard has a window, with its charge, how long it carries what it feeds, what that is, its
  alarm and a test of its battery, and shows its charge on its own front: a needle on the Vintage's, lights on the
  next, figures on the last.
- The Prebuilder shows a server being put together: its chassis open on the table, each part carried to
  its place by the arms, with the board of its own form.
- ChromoOS, Doodle's light system for small notebooks and, as ChromoOS Flex, for any x86-64 or ARM64
  computer from the Standard on: a shelf, a launcher that searches its apps and quick settings, with a look of its own
  in each era, and Chromo built in.
- ChromoOS Flex's installer is one page: install it, try it from its medium first, or recover a ChromoOS
  already on the disk and keep its files.
- Verified Boot: ChromoOS puts its own missing files back at the next start, and stops at a page of its
  own when its kernel is gone. Powerwash, in its Settings, takes everything off and starts it as new.
- Eight Chromobooks among the notebooks: Doodle's Chromobook Pixel, Pakard's Chromobook 11 and Tokiba's
  Chromobook 2 in the Standard, Doodle's Pixelbook, Dwell's Chromobook 3100 and Legendo's Flex 5 in the Advanced, and
  Doodle's Pixelbook Exa and Pakard's Chromobook Exa 14 in the Exa, with Integra's Celer processors for notebooks and,
  in the Exa, its Arco graphics on the processor's die.
- The advancement Light as a Browser, for starting ChromoOS; it counts towards Professional Larper and The
  Gigalarper.
- `LOAD MODEL 'x' ON y WINDOW n` loads a model with a shorter context window, and a model too big for a
  machine with its whole window loads with the one its items need.
- The loot function `jsc:pretrained_model` takes an `era`, for a model whose window the hardware of that
  era holds.
- A Supercomputer Node whose fabric reaches an HBW Interface on a network is a computer of that network,
  with an address, a hostname, ssh, Remote Control, shares and the network tools.
- The Network Manager lists supercomputer nodes, and its Map draws them under their supercomputer.
- The rack's window says why a supercomputer node is not online.
- A bucket of water used on a CDU fills the racks' loop, then the plant's; one used on a Supercomputer
  Rack, an AI Rack, an immersion tank or a Mainframe's Cooling Module fills its inlet.
- The CDU says in one line what it is waiting for, or how much water and heat it moves.
- The CDU, the racks cooled with water and the Cooling Module tell which of their ports is which.
- A rack hotter than its air can cool, with no water coming, says NO WATER and how to bring it.
- Tab finishes the word being typed at every prompt of every system: commands, folders, files, switches,
  packages, services, hosts, disks, processes and items.
- When several names fit, Tab goes round them, Shift+Tab goes back and Escape puts back what was typed.
  Linux, UNIX, the BSDs, Quince and MC-NET show the names under the line meanwhile.
- Tab works in the terminal windows, in the terminal panels of Virtual Studio, VS Code and Exposure, and
  in the MC-DOS Shell's command prompts; in an ssh session, a zone or a virtual machine it offers that machine's own
  files and commands.
- AutodeckCAD's command line has SELECT: the blocks between two corners, every block, or none. On MC-DOS,
  where nothing could be picked, MOVE, COPY, MIRROR and ROTATE now work, and Edit on the screen menu starts by
  picking.
- A package manager installs a package from its file: `pckmgr install bin\hello-1.0.0.cpk`, as `sgpack
  build` says to.
- A program is started by the path of its file too: `/usr/bin/nmap`, or `C:\LITHO\LITHO.EXE`.
- The Users page of Settings shows who is signed in, the computer's accounts, and who may use its screen
  from another computer or is on it now. It only said that it was coming.
- A Frames sets its network address in Settings, on the Address page the other systems have; Network
  Connections of the Win+X menu opens it.
- A remote session is a process of the computer it reaches, about 4% of one of its cores, and ending it
  ends the session.
- A PC Elsewhere number typed for a host dials it, and reaches the computer whose modem answered.
- A Frames program's setup installs on a Linux computer with Framer, and Framer runs what is installed
  there.
- `sbatch weather` takes how many days ahead to look.
- IQL takes a bus's conditions off with `WHEN ALWAYS`, and its tags with `FILTER TAG NONE`.
- `scanf` and `fscanf` work in Σ, the variable handed with `&`, as in C.
- IQL's Midsoft server and NextgreIQL have versions for the Exa, 2025 and 18: an IMB Exa Mainframe came
  with no engine and took neither.
- IQL: `COUNT` with an item says how many of it the network holds, by id or by the name the game shows,
  with a WHERE for some of its variants only.
- IQL: an UPDATE writes the columns a table of items has of its own, by their types and rules, and a
  transaction takes it back.
- IQL: MOVE from one bus to another, and MOVE from one server to a bus, which takes from that server
  alone.
- IQL: a job may hold several statements between braces, or a file of them, and wait halfway with WAIT;
  one that stops says at which statement, and why, in the network's event log.
- Gentoo has OpenRC's own commands: `rc-service` starts, stops and asks after a service, `rc-update` sets
  which ones start with the system, and a script in /etc/init.d makes a service of a program.
- The shell of the Arch Linux and Gentoo discs takes several commands on a line, joined with && or a
  semicolon, and goes on with the rest after the world is loaded again.
- fdisk on those discs shows the partitions a disk already has, and warns before it replaces a table or a
  file system and when the disk is in use; `umount` unmounts, with -R and -l.
- Two books: It Works on My Machine, of virtual machines, zones, containers and Helmsman, and Ship It on
  Friday, which builds a site with Blazar a page at a time and says what breaks. Both are printed from a computer's
  help and turn up in abandoned libraries, university labs and software offices.
- The Software Catalogue: a magazine, crafted of paper, an emerald and a book, that sells every system and
  program by mail, a number for each era and all of them open from the start. Pay in emeralds, iron or diamonds, and a
  few minutes later a rocket falls burning from space, lights its engine, lands on its legs near you, opens its doors
  and slides your parcel out; it breaks nothing and climbs away once you have it. A server's owner sets its prices, how
  long it takes, and whether it takes orders at all.
- KVM Switch: every row has a power button, which starts the server of that row or switches it off, and the
  red button beside the screen starts a server that is off. Each says what it is about to do.
- `ls -R` goes down into the folders of a Unix, `which` answers for every name it is given, and `cd /d` moves
  to another disk's folder on Frames.

### Changed
- The music of Soundfoundry, Media Player, qTunes and the games follows Minecraft's "Jukebox/Note Blocks"
  slider. It followed "Music", so whoever plays with the game's own music off heard none of it.
- Settings, Task Manager, BorderLink and the other programs that show one thing of the machine have one
  window: opening one again brings it to the front.
- A part's tooltip begins with what it is, "Power supply" or "Graphics card", and the search of the creative
  inventory and of JEI finds it by that.
- About twenty lists that only the wheel moved show a thin bar at their edge, which can be dragged.
- What is on a screen belongs to the computer. Every window of every program, each terminal with its folder
  and what runs in it, an installer half way and a firmware's page are the same for everybody at that computer, are
  drawn on its monitor, and are there after the world was closed. What runs goes on to its end with nobody at the glass.
- Each terminal window is a terminal of its own: two of them on a computer run two things at once.
- A text file holds up to 1,048,576 letters. It held 32,767.
- The icons of the portables' apps are plainer: one flat shape each, on qOS, Droidix and Frames Pocket.
- The Network Interactor's keys work from anywhere in its window: Ctrl+Shift+R requests, Ctrl+Shift+C crafts
  and Ctrl+Shift+F marks a favourite, the arrows walk the items, and a letter goes to the search. C and F alone did.
- A floppy drive put on a computer is A:, and a second one B:, on MC-DOS and Frames. One already there keeps
  the letter it has.
- A monitor no longer links to a Mainframe's or a Subframe's cabinet itself, but to a module at its side. One
  linked already goes on working.
- A cable meets a structure of several blocks only at its ports. A cable already there goes on working.
- Games, drawing programs and the players' own weigh on the graphics card: they hold some of its memory and
  keep it busy, which Task Manager, the heat and the energy show, and a weak card draws them slower.
- Task Manager and the other systems' monitors show what a machine really does: the memory each program holds,
  the disk read and written, the network's traffic and the work of the graphics card.
- A player's program is in every list of processes, with its processor, memory and graphics.
- A window of a player's program that an error stopped says so in the words of its system, with the error.
- `cp` of a folder asks for `-r`, `>` makes no folder that is not there, an error goes to the screen and not
  into the file or the pipe, and a backslash on a Unix is a letter of a name.
- A program's dialogs are windows of their own. A click on the taskbar puts the front window away.
- Menus, panels and pictures that pass go at the next click, wherever it lands, and Escape closes what is in
  front before it leaves the computer.
- Every scroll bar can be held and dragged, the pointer takes the shape of resizing at a window's edge, and a
  field of any window, an installer's and a firmware's too, has the keys of a text field.
- Programs whose menu titles were only words have menus that work.
- A system looks as its own version did on any machine: Solarix 10 has the Java Desktop on a new one too.
- Frames 95 and XP say Control Panel, 95 MC-DOS Prompt, and Notepad's new page is Untitled up to Frames 10. The
  power button of Frames 10, 11 and Server opens a small menu over itself.
- GNOME, Plasma and Cinnamon have menus, setting icons and a name for the system's monitor of their own; the
  icons of the network on XP, Quince OS 9 and Quince OS X are redrawn; and each house offers only its own wallpapers.
- A phone keeps the order of its home when an app is installed, and a new app goes last.
- F12 opens the boot menu of every PC of the MF house, as its screen says.
- Installers say why a choice cannot be made, move by the arrows, and show the look of their own system from
  their first frame.
- A program started at a terminal that stops for an error is told of at that terminal alone, and a device
  linked to a computer only to whoever placed it.
- A package manager takes the name of a program of two words, and Virtual Studio comes through its own
  Installer.
- A server that will not start says why: a supply that failed, heat, a shelf or too little energy.
- A burnt power supply has uses in the recipe viewers: what can be got back from it.
- Recipes that asked for one wood, stone or dye take any there is, another mod's too.
- JEI and EMI show each machine's recipes on the machine's own screen.
- A server with no system takes nothing new, neither items nor files, and the network says so: install a
  system on it. What it already holds stays there and can be taken out.
- A disk of the NVMe kind is `nvme0n1` on Linux, and its partitions `nvme0n1p1` and on, as such a disk is.
  It was `sda`.
- The Network Manager is made anew: ten pages down its side, with the machines and their map, the queues and
  every Operation, the services, the log, the figures, the addresses, the Wi-Fi and the parts of each machine. Each
  system draws it with icons of its own, and Frames 95 comes with it too.
- The Start menu of Frames 11 is a larger pane with the pinned programs six in a row, every program a click
  away, and the files opened last; that of Frames 10 is larger too, its tiles with their programs' own pictures and
  whole names, and the everyday programs of the network among them.
- The menus of Frames 11 have a card of their own, with what is done most to a file beside one another at
  its head, each with a small picture.
- The windows' pictures over the taskbar are larger, on a dark pane on Frames 10, 11 and 12, and a program
  with several windows shows the edge of a second button behind its own. From Frames 7 on a chosen icon of the desktop
  is under a pane of light rather than washed in blue.
- OpenSouk's offers that are neither items nor files have a picture of their own, a paper signed and sealed,
  and its check out tells where each wallet is and what is on its way to it, waiting for a block.
- Each system gives a notice in its own way: Frames 95, CDE and the classic Quinces in a window that waits,
  Frames XP and 7 in their balloons, Frames 10 in a dark toast with Open and Dismiss, Frames 11, GNOME, Plasma, Cinnamon,
  ChromoOS, Droidix and Quince OS X each in theirs. The yellow balloon was on nearly all of them.
- Frames XP's blue Setup marks the chosen partition with its grey band, makes a partition with C and deletes
  one on a page of its own, where only L does it.
- The nine ready-made websites are made anew with the look of their time and more pages: Steve's Home Page
  under a night of stars, the Overworld Portal in three columns with the network's stock and a poll, the Miners Board
  with its forums, topics and posts in tables, the Mining Log and BlockWiki with their side columns, Overworld Supply
  with a card for each item, a dashboard for the Factory Status, the Mirror Front Page and the TOP500. A site already
  set up gets its look when its Setup is run again on the same folder, and keeps what its visitors wrote.
- Quince's start-up choices are its firmware's setup: Open Firmware reads and keeps its settings, lists a
  disk's folders and starts from a device named to it, and its word to go on is `q-boot` (`quince-boot` still works); the
  Startup Manager shows a disc and the network as what they are, and with Control held starts from its pick from then on;
  the recovery has the Startup Security Utility and a Startup Disk of its own. No page of a PC's setup is on a Quince
  any more, and the Russet 128K, which has no setup, asks for a disk when it has nothing to start.
- The Prebuilder takes 2 seconds and half a second for every part, rather than 10 seconds whatever it builds.
- Autocrafting is work, and a recipe is as much of it as the era of what it makes: an item of a Vintage
  recipe weighs 1, of a Legacy one 12, then 250, 1,000, 5,000 and 25,000 for the Exa's. A Crafting Computer with a card
  in every slot makes its own era's parts at about the pace a Vintage one makes the Vintage's, and older parts almost at
  once. An era is the item's tag (`jsc:era/...`), so a pack says what its own items weigh. A server sets how much work it
  is with `balance.crafting_work_scale`; at 0 it is as it was.
- Driving a machine is work of the Crafting Computer's as its bench is, and a computer shares its speed
  evenly among every craft and every machine it works for. The Craft Planner and the engines count on it in their
  estimates.
- A supercomputer puts every Crafting Computer of the network at the same craft, the recipe in one of them
  enough, each on a step of its own, so the branches of a big thing are made at the same time; they drive its machines
  together too. The craft's rows name the computers at each step.
- A supercomputer shares a big craft out among the federated networks that craft for its orders: each makes a
  part from its own storage, as much as has them all done at about the same time, and the part comes over the line as it
  is made. A branch takes a slot of the supercomputer's, a small craft stays at home, and what a network fails to make is
  made at home.
- The assembly screen of a Crafting Computer says how many items a second it handles of its own era's parts.
- A bench part that takes more of a thing than a stack asks for it in two trays.
- The Deposition Chamber has a Gas Inlet, which the junctions of qubits ask for: one built before needs the
  block put in its place to stand formed again.
- A portable's camera has the game draw the view once more at its own resolution, so a photo is sharper than
  the window it was taken from; Paint opens the photos sent to a computer.
- The portables are ARM machines, as the real ones are: 32-bit ARM until the Transition and on the Droidix
  devices of 2014, ARM64 on the others, said on their tooltip and their About page.
- Arch Linux and Gentoo install by hand from their disc alone, with no Mirror and no network, so a lone
  Mainframe can have either as its first system. Arch's disc carries the base system, the kernel and GRUB; Gentoo's the
  stage 3 (`tar xpvf /mnt/cdrom/stages/stage3-*.tar.xz`), the package tree `emerge-webrsync` lays out, and the sources
  of the kernel and GRUB. Desktops, other programs and newer versions still come from a Mirror, during the install or
  after it. The walkthrough on each medium and Linux by Hand say it so.
- The LOCKS table lists every lock taken by hand, a row each, with its name, owner, time left, what is warm
  in memory and the network it is set aside for.
- The Network Interactor pauses any Operation that can be paused, not crafts alone: what moves items, a
  composed Operation, a LOCK warming its copy, a MIGRATE and a SCRUB.
- The Operations log names every kind of Operation by its own verb, the new ones too: LOCK, UNLOCK, SEND,
  RECEIVE, BACKUP, RESTORE, MIGRATE, SCRUB, EXPORT and COMPOSED, each with its colour.
- Teracoin: a Mining Pool's fee goes from 0 to 100% (it was 0 to 5%), still 1% by default, and the
  Mining Panel's scale reads every quarter.
- The miner names each graphics card it hashes with, and its video memory, beside its slot.
- Teracoin's difficulty under the server's control: `adjust_difficulty` (true) turns its adjustment off,
  the chain keeping `fixed_difficulty` (0, the start); `most_adjustment` (4) and `adjust_blocks` (10) set how far and
  how often it moves; and a window run four times its time without its blocks lowers it at once, so a server that lost
  its big miners does not wait hours for its next block. Every default keeps the old behaviour; the manual's Teracoin
  page lists each setting and what it does to a server's TRC an hour.
- IQL items by the name the game shows reach further: SAMPLE and INFER take one, `DELETE 3 'AI Slop'`
  clears AI Slop as `DELETE 3 ai_slop` does, Sigma's Operations calls (Pull, Push, Craft, Lock, Send...) take the shown
  name as a statement does, and a name several items share, where the network holds none of it, is refused with their
  ids rather than one picked.
- The Network Manager's Map is redrawn: the machines as icons by kind in rings for their state (up, busy,
  down, off, a NAME CONFLICT in red) on a dark grid, each hanging by its cable from the Mainframe, an optical router
  or its datacenter section, the cables in their family's colour with dots running along them with the traffic;
  Hierarchy and Floor plan layouts, sections and routers as groups that open, federated networks as clouds past their
  gateways, a search, the picked machine's address, state, load, memory and link beside a legend, a minimap and Fit.
  The Index view keeps its own drawing.
- Quince's Expedition, a browser waiting for a web the world had yet to build, is gone: Quince's systems
  browse with Mosaik, Netscope Navigator and Safaro.
- The Mainframe's Mirror service, and `mirror install`, are gone: a network's Mirror is a Mirror Server, on
  any of its computers, the Mainframe too, and serves what was brought to it. The disc of a system brings every desktop
  of it, so each package a Mirror may serve comes on a disc there is. A world whose Mainframe ran the service needs a
  Mirror Server in its place, and what players had published there is published again, into a players' repository.
- Transfers: a server serves as many transfers at once as it has cores, each beyond them sharing its pace;
  a server running FreeBSD serves twice as many at the full pace.
- Linux on a 64-bit ARM processor names it aarch64, as uname -m does.
- CDE's Style Manager is a row taller, for the ninth colour scheme, Pakard's.
- A server's drives go with it: pulled out of a rack, a server takes the drives of its own bays inside
  its item (its tooltip says how many), and they go back into its bays wherever it is mounted again, in a rack or an
  immersion tank; a rack broken drops its servers with their drives inside. A server's assembly screen, opened with it
  in hand, shows its drive bays at its front, before its fans, where its drives are put in or taken out. A Drive
  Shelf's drives stay the shelf's.
- The Server Router reworked: its input face, where the network comes in, turns toward the player who
  places it and carries the IN tag; each of its five other faces is one datacenter section's, tagged DC1 to DC5, the
  series' data port on every face, and its screen names the sections by their tags. The input was its back face. The
  abandoned datacenters' routers are turned round with it, so their fronts still meet the backbone.
- The makers' Mainframe boards (Sun's Starflare System Board and Pakard's cells) are each drawn as itself
  inside its Mainframe, in its own colours and with its own slots, where it was drawn as its era's board; the
  Starflare's UltraSPARK modules stand in their own connectors. The Exa's three Mainframe boards are drawn in the
  frame of every Mainframe board, with the seats their parts stand on, so their processors, memory and cards show.
- Quince's Pro machines, the Russet Power G4 and the two Russet Pros, are Workstation Computers, each in
  its own case on its own logic board: they stand with the Workstation Computers in the creative tab and in their item
  tag, `#jsc:workstation_computers`.
- Sound cards: the Tone Blaster Live and Audigy go in a PCI slot, as the real cards did.
- Abandoned buildings: an operations desk takes as many graphics cards as its screens need and its board
  has slots for, and a desk whose screens need more stands on a workstation board; the Legacy data centre's desk has
  two screens, as many as a Legacy board can drive.
- Monitors: a monitor's face shows the windows that read their machine as they are, to everyone in
  sight: Settings, the Control Panel, the Task Manager, the Network Manager, BorderLink and the Network window show what
  the computer last told them and ask it again every few seconds while a player is near. The Network window's face
  shows the 64 items the network holds most of and its status line; its whole list stays with the player at the
  monitor.
- Kubiki: a running game's tune plays through the monitor showing the game too, goes quiet while no
  player is near enough to see it, and comes back when one is, going on from where the game has got to rather than
  from the top.
- Text consoles: what is typed while a command runs is kept, and each line ended with Enter runs when the
  prompt comes back, in the order it was typed; Ctrl+C throws the waiting lines away with the command.
- Installation media: the shell of a medium answers `ls -l` (a line for each name, with its size, and a
  total), `ls -a`, `du` and `du -s`, each with `-h` for sizes in K, M and G, the letters together or apart. The `ls`
  of an installed system takes its letters together too (`ls -la`).
- Windows: a window whose least size does not fit the work area, as the Backup Console's on a small
  screen, opens maximised.
- Villages: the computer shops sit on the land as the village's own houses do, on a slope too, with no
  gaps of air kept round them.
- Integration blocks: the blocks of the Create, Applied Energistics 2 and Refined Storage integrations
  exist only when their mod is installed, so a game without that mod shows no block it cannot use.
- Textures: the atlases of the computers, cabinets, racks, printers, drives and parts are kept
  out of the game's block atlas, which they swelled for nothing: with the series' mods and their integrations the
  block atlas is 2048 by 2048 rather than as large as 8192 by 8192, a size some graphics cards cannot hold.
- Boards: a Personal Computer takes the ATX boards alone; the two-socket EATX boards go in the
  Workstation Computer, where a Personal Computer of an older world built on one has to move it. Such a computer
  keeps the board and its parts, which all come out, but does not start, and its window says why over the board and
  over its power button.
- Sun's and Pakard's workstation boards are each their machine's own and go in no other case; Sun's
  MBus, UPA and Fireplane modules are drawn at the size their machines hold them.
- Chip classes: a card keeps the class of chip it was made from in earlier versions, so the chips a player
  stored and the patterns that ask for them still make it: with the SBus cards in the Vintage's VGA and Rendition
  families, the new cards take the classes left free, and the 3D Blaster takes the Rendition chip's class B or a plain
  one.
- The two-socket EATX boards' jig is a Vintage tool, the first board that needs it being the Vintage's.
- Sun's Gigaplane board and Pakard's zx2 are their machines' own, as their workstations' boards are: the
  Gigaplane goes only in the Enterprise 450, the zx2 only in the Integrum rx3600, and Pakard's zx1 in the zx6000 and
  the Integrum rx4640, as HP's zx1 served both.
- Portables: closing the screen no longer locks it; it keeps the app last open and opens on it again, and
  its glass shows the same in either hand, in its dock and to the players near, until it is locked by its Lock button,
  by switching off or by its auto-lock time running out with its screen closed.
- Mobile Device Charging Docks: a portable stays on in its dock and is used where it stands with an empty
  hand, still charging; sneaking takes it out. On and idle, its lock shows how full it is, with a bolt while it
  charges.
- Networks: a network whose last Mainframe is broken ends, with its name, addresses and domains, rather
  than staying behind orphaned; the next Mainframe lays down a new network. Network names are unique on the server,
  and the Rename network dialog says so, and who holds the name, when a name is taken.
- A computer's hostname no longer follows the name players give the machine: the two are set apart, the
  hostname with the system and the name with the machine.
- Prophet YourIQL is the light engine it was in its day: saved views and procedures from 5.0, versions 3.23
  to 11.0, and the owner of each version (YourIQL AB, Sun Mesosystems from 5.1, Prophet from 5.5), shown in Network
  Services. The declared states moved to Prophet Database, so a network running YourIQL keeps none, and the Prophet
  Reactive Console needs Prophet Database.
- A supercomputer's speed is worked out from each processor's own work per cycle, by its
  microarchitecture, and its graphics cards' shaders, rather than from its year.
- A server's file listings show datasets, models and checkpoints with icons of their own kind.
- The Air Separation Unit gives helium too, a millibucket a step, out of the outlet its krypton leaves by.
- NextgreIQL runs, of two plans as quick as each other, the one that takes less out of storage.
- The escrow of a new OpenSouk site signs with ML-DSA.
- Firmware: every age's setup is its own, after the real ones of its years: the Vintage's menu of capitals
  on the tube, the Legacy's blue and yellow with an item's help, the Transition's grey with tabs, the Standard's EZ
  Mode with the whole machine on one panel and its Advanced Mode, the Advanced's black and red with dials and an OC
  Explorer, and the Exa's, which asks what to start and draws the processor's curve of clock against voltage. All of
  them start, order, install, format, set a server's array and the processor's clock, and say how warm the machine is.
  Everything on them answers a click, a number picks a device, and on the graphic ones a disk is dragged to the front
  to start first.
- The inside of the small computers' cases: every part says what it is, the watts on a supply, the name on
  a graphics card, how much a disk holds, a board with its tracks and its words, and the cables run from the supply
  and the board to the parts that are in, flat and combed, as they go in. The cases have pressed steel, screws, brass
  posts and the supply's cover in the later ones.
- Disks and drives have homes of their own in those cases: a cage with a tray for each disk, behind a window
  of the supply's cover from the Advanced on, each disk's size on its front, and a frame round the bays where an optical
  drive or the hot-swap bay shows its body and its cables.
- The blocks the multiblock machines are built of are drawn again, each with its machine's colour and its
  part's shape on it.
- The Prebuilder keeps the memory a board has no slot for, for the next machine, rather than refuse the
  whole order, and a case put in with Shift goes to the case's own slot.
- Recipes: the Chiller Compressor takes copper beside its casing, the Dry Cooler Fan aluminium plates and
  the Hybrid Bonder's Plasma Chamber aluminium plates in place of glass, as each was laid out as another machine's
  block was and only one of the two could be made.
- Server drives work at the speed of the real ones, a hard disk far slower than an NVMe drive. A server
  that already had a settings file keeps the pace it had, and `disk_speed_scale` in it sets the pace of any other.
- A token of a model's context window costs 4 MB of video memory at most, and the models found in the
  world come with a window the hardware of their era holds, so the largest can be used.
- `run`, `start` and `open` in a terminal window take a program's name in quotes.
- The Portuguese of the game says crafting, craftar and crafting table, as players do, in the names of the
  crafting blocks, items, programs and windows.
- Every page of every manual was read again beside the game and rewritten where
  it was wrong or left something out: what each thing is for, where to get it, the first steps, how to know it worked,
  and what to do when it does not.
- The Portuguese of the manuals and of the game was written again, in Brazilian
  Portuguese as a player speaks it.
- A remote session's picture follows the worst line between the two computers: fibre 60 frames a second,
  Ethernet 30, the WAN 15 in fewer colours, a telephone line 2 in grey. It followed how many networks stood in
  between.
- A build prints what its sources only warn about, and says so when it stopped counting errors at a
  hundred.
- The Mainframe's `interac` screen, and the tips of parts, speak the player's language.
- New Desktop App projects in Virtual Studio stay open: the program they start from opened its window and
  ended at once.
- Storage Insights' search looks at every type the network holds, not at the sixteen biggest.
- The Sun Ray takes its data cable at its back, where its socket is.
- IQL is read by one rule wherever it is typed: a semicolon ends a statement, and in a text with none each
  line is one. `run` and a program's RunFile take a file the studio saved as it is, reads and table statements
  included, and look the whole of it over before any of it runs.
- IQL: a WHERE, an ORDER BY and a LIMIT after a view's name work on the rows the view gives. They were
  ignored.
- IQL: INSERT and MOVE refuse the name of a bus no bus has. INSERT took from the computer instead.
- IQL: a statement in a studio may be 8,192 characters long, from 512.
- `iql QUERY operations` starts each line with the Operation's id, which CANCEL and the others take.
- Gentoo no longer answers systemctl, which it never had; services made there with a unit file go on
  working.
- Deleting a partition in fdisk leaves the others their numbers.

### Fixed
- EMI: the gases and chemicals of a recipe's page can be clicked, on the glass of the machine they are
  drawn in, and ours have a tooltip in EMI's list. In a program of a desktop, EMI and JEI know the gas or the chemical
  under the pointer too.
- MC-DOS's DEFRAG ends at 100% with the disk drawn together, also when there was nothing to do, and the
  colour of what cannot be moved is told from its panel.
- Explorer's search is over when another folder is opened, which showed empty for as long as the words stood.
- Crypto Wallet says so when the file it is given is no wallet.
- An item that stands for another mod's copy of it is no longer listed twice where an item is chosen.
- Task Manager scrolls with the wheel and by its bar, and its figures no longer cover one another.
- MC-NET's `copy` copies a file and its `rename` renames one. Both said that the file was not there.
- FreeBSD's `pciconf` takes `-l -v`, as its own help writes it, and not only `-lv`.
- Sending a sound of many megabytes to the server froze the game of whoever sent it.
- An installation typed in a terminal goes to its end when the window is closed. The bar stopped where it was.
- `cd ~` and the variables of the home folder on Frames, which said that the path was not found.
- A program installed by `apt` did not open by its name in the terminal of some systems.
- A window left open in an older world smaller than its program needs grows to what it needs.
- The calendar shows the first day of a world.
- A Floor Server just placed opens its assembly, and two quick clicks on a part no longer empty the machine.
- The Explorer's list moves with Home, End, the page keys and the first letters of a name.
- The front of a Mainframe's ports opens again to take its cover off.
- A notebook charger's cord goes to the notebook's port.
- `systeminfo` names the network's domain. It gave its code.
- The models of the machines no longer flicker where two of their faces lay in the same place, and the sides
  that were one flat colour are drawn.
- MC-DOS's DEFRAG draws the disk as it works. It drew nothing.
- CHECK CRAFT says what is lacking for an item the network knows how to make and has nothing of to make it
  from. It said that nothing on the network makes it.
- A click with the right button on the welcome of Frames does nothing. It opened the program under it.
- What a player types in the Editor is seen on the computer's monitor as it is typed, and whoever sits down
  next finds the pages as they were left, saved or not. The others saw an empty page called untitled, and a player who
  had been at the computer went on seeing the page as they had left it.
- Monitors: a window moved or a folder opened at a computer is seen on its monitor at once. It was seen when
  a program was opened or closed.
- Villages: computer shops have no structure void in them any more, those already built included. It could
  not be seen, but it was outlined under the crosshair and named by the mods that name what is looked at.
- Cluster Manager: the cluster map says a working node is online. It said NO NODE of every one of them, though
  their crafts were counted and used.
- A server in a rack works with every core of its processors. An install, a build from source and the rest
  of what is timed by the cores went at the pace of one core a processor.
- A system installed on a server in a rack comes with all it comes with on a desk: Linux Mint had no
  Cinnamon there, nor its Software Manager and Update Manager.
- A machine switched off halfway through an install lets go of its disc. The drive went on saying it was
  reading, and the only way to the disc was to break the drive.
- ssh: the prompt after the line that connects is the far computer's. It was still the one of the computer
  the player sits at, until something else was typed.
- `programs` on a computer with no desktop lists only what runs at its prompt. It listed the desktop's own
  programs too, which nothing there could open.
- At a Unix prompt, the folder the other drives are mounted in lists them, and `df` with a path shows the
  file system that path is in, or says there is no such file. The folder was empty, and `df` showed every drive.
- `man` opens the page of the system the computer runs. Where several books print one command, it opened the
  first book's, which could be another system's.
- A network engine installed on a network that has one says which goes on working and where to change it.
  The setup ended as if the new one were in charge.
- A setup says of a service or an engine that it runs in the background. It sent the player to look for it
  in the Start menu, where it is not.
- Firmware: a machine with several processors counts the cores of all of them. It counted the first one's.
- The assembly screen writes SIMM over the seats of a board that takes SIMMs. It wrote DIMM on every board.
- The setup on an installer's disc runs by its path at the prompt, `D:\SETUP` or `/mnt/d/install.sh`, as the
  disc's README says to. It was a command not found.
- Installers: the text installers numbered a machine's disks by their bays, so a cabinet with none of its own
  offered disks 4, 5 and 6 where the self-test and the rest of the page said 0, 1 and 2.
- `df` names each drive as its system does, by controller and target on Solarix, `ada0p1` on FreeBSD, `wd0a`
  on OpenBSD, as its other tools did already. It called them all as Linux would.
- At a Unix prompt, a drive with nothing in it, or one the machine does not have, is told by where it would be
  mounted. It was told as at a DOS prompt, by a letter.
- Firmware: the self-test and the setup say how many processors a machine has, as they do its memory.
- The assembly screen prints the bus the board's slots are. It printed ISA on every board of the Vintage.
- Save As and Open windows: a name typed and then Cancel, or a click on a folder, saved or opened it anyway,
  as did the names Exposure and VS Code ask for. Only Enter and the window's own button do it now, and Enter does it with
  the name left as it was offered too. A line typed for a program being debugged waits for Enter as well, and an address
  typed in Files is left behind by a click elsewhere, not gone to.
- Installers: a system installed over the network from the Mirror said it was being read from whatever drive
  had an installer in it, and to leave it in. It says where it is read from, the right drive too when two hold one.
- IQL: `INSERT * FROM LOCAL` puts back into the network everything the computer holds, as `SELECT *` brought
  it, or what a WHERE keeps of it. The star was refused as an unknown item.
- Windows: how often an open program asked the server for news hung on the frames the screen
  drew: the network's log, map, statistics and Operations, the Task Manager, the studios, the Craft Planner and the
  Machine Monitor fell behind on a slow game, and asked several times a second on a fast one. They go by the clock.
- Studios: the ISMS, NextgreAdmin, Prophet's programs and This PC name the network by the name it was given,
  where they wrote `jsc-net-` and a piece of its id.
- Package managers: with several packages named on one line, `apt install vim emacs`, only the first was
  installed, and nothing said so of the rest. Each is set up after the one before it, on every system, and a name that
  is no package is told before anything is fetched. Taking packages off works the same way.
- Launchers: a machine with more programs than its launcher shows at once had some nobody could reach.
  The wheel moves the lists of Frames 11's Start, Kickoff and GNOME's Activities, and the results of their searches.
- KDE: Kickoff's Favorites, System and Utilities all listed every program, and its foot offered a Sleep that
  did nothing. Each lists its own programs, what is typed is searched for, and the foot has Restart.
- Frames: searching for the Task Manager in Start finds it.
- Frames 95: Start is as wide as its longest name needs. "Disk Defragmenter" ran out past its edge.
- Files: Home on Frames 10 and 11 cut the names of its folders and ran one into its pin, and what did not
  fit under the window's edge could not be reached. The folders stand in as many columns as their names fit, and the
  page scrolls.
- Files: the settings files and logs of a Linux or a Unix, /etc/hosts, /etc/fstab, /etc/passwd,
  /var/log/syslog and the others, were listed and could not be opened. They say what the machine is, a name written to
  /etc/hostname becomes its hostname, and a program says it is a binary file.
- Devices: a USB stick in a port of a case's front was missing from lsusb, usbconfig, Device Manager and
  Info Center.
- Installers: a disk of a terabyte or more is given in terabytes, where Frames' Setup wrote 16777216 MB, and
  the last second is "About a second left".
- Terminals: pacman, dnf, emerge and keg open an error as the real ones do, and no longer with apt's "E:".
- Terminals: a program with a window of its own opens by its command in a terminal window, `mines` for one,
  as the manual says. The prompt answered that it knew no such command.
- Monitors: a trash window left open on a monitor in the world shows what is in it, and an explorer left
  open on one far away no longer asks its computer again at every change to a disk, each time writing a warning in the
  server's log.
- Paint: a stroke drawn while the game ran slowly could lose where it began. It paints where the click was.
- Racks and servers: on a player's screen the servers of one rack shared the console of whichever was up
  first, its greeting, the lines typed at it, the windows left open. Each one keeps its own now.
- Monitors: with the same program open at a screen and on a monitor in sight, or on two monitors, only one
  of the windows went on being told how its machine stands, and the other stood still or showed the other machine's.
- Monitors: Automation Manager, Backup Console, Cluster Manager, Craft Planner, Crafting Manager, Pattern
  Studio, Storage Insights and other managers stood empty on a monitor in the world, and wrote a warning in the
  server's log every few seconds. They show their machine to whoever sees the monitor.
- Files: what is starred in GNOME Files was forgotten when the player left the world. The computer keeps it.
- Windows: some fifty programs could be dragged so small that their parts stood on one another. A window is
  no smaller than its program is drawn for.
- Racks and servers: a rack's card said READY of a server its own assembly found an error in, with no memory
  for instance. It says INCOMPLETE, and so does a Floor Server's screen.
- Firmware: "No bootable device" lay over the top of the maker's logo; the logo goes while it is up.
- KVM Switch: its bar named the machines F1 to F8 while the keys 1 to 8 put them on the screen.
- Recipe viewers: JEI's list left out the disks that come with a system on them, all but the first
  disk of an installer on several, and all but one of the microblocks the creative tab shows. It lists each now.
- A Vintage Crafting Computer too slow for one item a tick never fed its machines: it now hands them one as
  often as it has done the work.
- With a supercomputer, every craft on the same Crafting Computer had the whole of its speed, as if each had a
  computer of its own.
- An IQL request for 0 of an item took one of it, or all of it: `SEND 0` sent one and `DELETE 0` deleted the
  lot. It is refused now, and only `LOCK 0` keeps its meaning, all there is.
- `iql "QUERY items"`, the whole statement in quotes, was a syntax error at the prompt.
- A window of another mod's program, opened from the Start menu, a desktop icon, the taskbar or a notice,
  said it is shown only to whoever opened it, to the very player who did. And one that comes back when its player
  returns to the world goes on with a click, instead of having to be closed and opened again.
- A window of another mod's program opened with eight pixels less room each way than the program asks for.
- An install disc or stick of another mod's program or system showed a key in place of its name and of what
  it does, and so did the Kickoff menu and This PC for what the program does.
- Autopilot was missing from Frames 12's taskbar on a computer whose monitor the player had seen in the world
  before sitting at it.
- A balloon by the clock with a long heading wrote it over its cross and out of its side.
- A photo in a phone's gallery or a frame of a video whose file is larger than 64 kilobytes stopped the game.
- The LGA 7529 socket, the Quince Q socket and Sun's SPARC M socket could not be made: each asked for more
  copper foil in one tray than a stack holds.
- Leaving an editor in a terminal window brought back the computer's first prompt, in its folder, in place of
  that window's own.
- A line of the wallpaper's top showed along the foot of a desktop, under its taskbar.
- A picture kept deep in a computer's folders, its path past 48 letters, was lost as the wallpaper once the
  desktop was opened again.
- The iron bars of the abandoned buildings stood unjoined, each a lone post; they join the walls and one
  another.
- Quince's systems, Droidix on the PC, OpenWindows, CTWM and the players' own desktops finished their start
  behind GNOME's loading screen, which was drawn for every Unix desktop with none of its own; each has its own
  now.
- Sigma#: `CheckBox("on", true)` came out not ticked, and a widget whose `Enabled`, `Visible` or `Checked`
  was written `true` in so many letters stayed as if it were false; both hold what the program says.
- Sigma#: a program whose listing is longer than a file holds, 32,767 characters, could not be saved, so it
  could not be run; it is kept packed now, and runs, is debugged and is packaged as any other.
- The Daemon Handbook named Quince OS 9's browser Expedition; it is Netscope.
- Task Manager: on Frames 10 and 11 its Processes page drew its columns at fixed places, so the names
  vanished and the headings ran over its side at the window's usual width; the columns now start from the right, and
  a narrow page leaves out Power, GPU, Network, Status and Disk before the name. Its Apps rows named the programs by
  their keys rather than by their windows, and End task on a window's program closed nothing; it now closes the window,
  from the Task Manager and from `taskkill` alike.
- Sigma#: a call to the system that answers nothing, such as `Console.PrintLine` or `Thread.Sleep`, left an
  empty value behind on the stack of the function that made it, so a service that loops for as long as the world runs
  took a little more of the server's memory, and of the save, with every call.
- Sigma#: a lambda inside another that kept the outer lambda's variable compiled and then read nothing
  there; it is now refused when compiling, saying so.
- Files: a system file a player had edited (as /etc/pf.conf or /etc/rc.conf.local) was read as the system
  first wrote it, so the edit did nothing; what the player wrote is what is read.
- Crafting Computers and the Cluster Management Computer had addresses but no name in the network's DNS,
  and servers in racks and floor cabinets had neither an address nor a name of their own; each now has both.
- A program killed at once, or for running out of memory, counted as one that ended well; it counts as
  fallen, so a service set to start again when it falls does.
- Shells: `echo words >> file` added the words to the end of the file's last line; they go on a line of
  their own, as each echo's line ends.
- BorderLink's window drew seven rights' switches; with Call it draws all eight.
- Kubiki: its tune never played while the game was open on a monitor rather than at the computer's own
  screen.
- The BSDs: after signing in, FreeBSD's prompt named root and ended in #, and OpenBSD's ended in #, though
  the player is signed in; both end in $, FreeBSD's naming the player, and `whoami` and `screenfetch` name the player
  too.
- Linux: the kernel's version a system shows at boot, in a crash, in This PC and to `uname` is the one
  built for it, not "6.8-jsc".
- OpenBSD: its boot printed an empty "starting package daemons:" line.
- IQL: `QUERY computers` gave every server of a rack the system of the one the rack's screen showed, not
  its own.
- Tapes: a tape holding one backup said "1 backups".
- Manuals: the Midsoft Boot Manager of a machine with Frames 7 and Frames XP was pictured blank, its
  example machine of the Transition built with a processor too old to run Frames 7.
- Databases: a transaction's ROLLBACK undoes only its own inserts, updates and deletes, newest first,
  finding each row again however the table moved; a deleted or updated row is put back unless another took its key,
  and the rollback says how many it kept.
- Databases: CREATE DATABASE and ALTER DATABASE say so when a server could not write the database's
  files, instead of saying done; and a database's log lies on its first server when the Mainframe's system keeps
  no folders (MC-NET's flat disk), where it could not be written before.
- IQL: a subquery is no longer cut at the outer query's row limit.
- AutodeckCAD: a large drawing is sent to the projectors and the printer in parts, so none is too large to
  send; the stock of a big drawing is asked for a page at a time.
- AutodeckCAD: moving, turning or copying is refused when a block would land outside the drawing or a copy
  has no room, instead of losing blocks.
- AutodeckCAD Assist: "no" and "without" in an ask are read first, and battlements sit on the top course.
- Browsers: an item's picture on a web page was drawn over every window in front of the browser; it stays
  in the browser's window.
- A server copied with the middle button in creative, a computer cloned with its parts, and any other
  machine that came with another's identity get one of their own as they are placed, so every one of them joins the
  network. A world with servers that already share one parts them as it loads: the first keeps it, and each other gets
  its own.
- Firmware: Enter on the page that lists the hardware started or installed the first device of a list that
  was not on the screen. It does nothing there.
- A long query you had not saved in the IQL Server Management Studio comes back whole and marked as
  unsaved after the game was closed, instead of being lost.
- Modify on a procedure in the IQL studio no longer drops it first, so a mistake in the new text leaves
  the old procedure as it was.
- The IQL studio, Exceed and AutodeckCAD keep a document marked as changed when you go on editing while it
  is being saved.
- Close All Documents in the IQL studio asks about every query with changes, one after the other.
- The database shown in the IQL studio changes only once the network accepts it.
- New File on a name that is already taken opens that file instead of an empty page that would have
  written over it.
- Save As in the code editors keeps the tab marked as unsaved when the disk refuses the file.
- The Problems list no longer blames a program for a class written in the file beside it.
- Opening a sheet in Exceed and clicking another cell or saving no longer erases its first cell, and Open
  asks before losing a formula still being typed.
- File managers, the Trash and This PC go on updating after you look up a recipe over the desktop or close
  a remote session.
- AutodeckCAD on MC-DOS says why a drawing could not be saved, and warns you before you leave without it.
- An AutodeckCAD drawing the disk refused stays marked as unsaved.
- Assist's previews in AutodeckCAD show the drafts of your last question.
- Moving several recipes at once in the Crafting Manager moves the ones you ticked.
- Dial-Up Networking goes on working on a computer after you opened it on another, and the Dial-Up Server
  dialog waits for the computer's settings before it opens.
- Integrity VM Manager scrolls through all of a server's virtual machines, and the graph tells every guest
  apart.
- A save made while a studio was building is no longer answered with the build's result.
- A file opened while another program was reading one is no longer lost.
- Group and server names in the Cluster Manager no longer take the | character, which cut them short, and
  an admin password may hold one.
- The Cluster Manager's refused message goes away when you try something else.
- Files swept with the mouse can be deleted, copied, cut and renamed from the keyboard and the toolbar.
- The Network place no longer offers New and Paste where nothing can be made.
- Delete, rename and drag keep to the file you picked when the folder changes meanwhile.
- HyperDeck keeps your script and notes on the computer's disk.
- HyperDeck tells you when the network refused a craft, and its counts follow the network's stock.
- A path typed in a file window's name box starts at the folder you are in, and a typed folder that does
  not exist is said so.
- GlancePlus, the Helmsman dashboard, Harborer Desktop and Integrity VM Manager draw the right graphs with
  two windows open.
- GlancePlus's Thread List button no longer takes you back to the graphs.
- Editing a backup job whose tape library or disk is gone says so, and no longer sends the job to another
  one.
- CachyOS Hello shows whether it really comes up at the next start.
- A note handed over from a phone waits when TextPad has no room for another page.
- Two Craft Planners, or Crypto Wallets on two computers, each get their own answers.
- QuartzPress asks before New, Open or Close throws away a publication that is not saved.
- QuartzPress no longer drops you from a server when you print a document with a very long name.
- QuartzPress says when a publication is too long to print instead of printing a book without its last
  pages.
- Page Setup... in QuartzPress's print sheet opens the Setup tab instead of quietly changing the paper.
- StellarOffice Writer asks before New, Open or Close throws away words that are not saved, and shows a
  star in its title while there are any.
- StellarOffice Writer's Print, Cut, Copy and Paste buttons work, the Delete key too, and its Edit menu
  has commands of its own.
- nano, vi, vim, emacs and ee say a file is written only once it is on the disk, and stay open with the
  reason when it could not be saved.
- Save in the question about closing a changed file in Virtual Studio and Virtual Studio Code keeps the
  file open when it cannot be saved.
- New Project in Virtual Studio no longer writes over source files already in the folder.
- In the Network Interactor the keyboard stays on the item it was on when the list changes order.
- The Network Interactor's list of where an item is kept, and the sources of an advanced request, follow
  the network while the window is open.
- An advanced request with no source ticked is no longer sent, and Enter sends the advanced request as it
  is set up.
- The list of sources in an advanced request scrolls when there are more than four.
- Items sorted by name in the Network Interactor follow the alphabet of the game's language, accents
  included.
- TO INVENTORY is greyed out for a liquid or a gas in the Network Interactor.
- Two windows of the same program on a monitor seen in the world each show their own contents.
- After dismissing an error or pressing Stop, a browser's links go on from the page shown and not from the
  address that failed.
- A browser no longer shows a slow page over the one you asked for after it.
- Start in Virtual Studio no longer runs an old build when the new one could not be written.
- Pressing Build or Start twice in Virtual Studio no longer mixes two builds.
- Paint takes a picture's new name only once it is saved, so the wallpaper never points at a file that is
  not there.
- A file opened in a program that is already running opens in the new window instead of taking the place
  of what was open.
- A Remote Desktop session no longer goes missing after another viewer's connection was refused.
- Closing an old remote session's window no longer hides the bar of the session you are in.
- The Task Manager keeps the program you picked selected when others open or close, so End Task ends the
  right one.
- Shut Down, Cancel, Switch To and New Task work in the Task Managers of Frames 95 and Frames XP.
- The Update window uses the name you are typing, and names the item you opened it on.
- A name typed at the Workshop's anvil is used when you click Take it, and no longer lands on the next
  item.
- What is left in the Workshop's furnace can be taken out after its card is removed.
- A Seismic Map of the largest square no longer disconnects players near the printer, and is no longer
  blank after the world is saved.
- The key of a Vaultis Coldkey and the Wi-Fi passwords a phone, tablet or watch remembers are no longer
  sent to the games of players who see the item in a hand, in an item frame or on the ground.
- Editing a train's schedule from the Station Monitor keeps the changes again, however long the editor
  stays open, and the schedule item it lends can no longer be kept.
- A craft asked of Refined Storage or AE2 ends with a reason when its interface is broken or unloaded,
  instead of waiting for ever.
- Two networks that share one Refined Storage network no longer see each other's items as Refined
  Storage's own.
- A Refined Computational Interface no longer forgets enchanted results it owes when the world is saved.
- Lithography Stations and every other chain machine take in only the liquids and gases their recipes use,
  and a station that helium had blocked works again.
- Machines that work wafers of the Legacy and later eras run at full speed when the line gives enough
  power.
- Every machine of the chip chain takes the time its screen and the recipe viewer show: a boule takes 120
  seconds to pull, a coil 4 seconds to wind.
- A mask or a mould takes the place of the blank it was made on even when the slot held a stack of blanks,
  which come out of the outlet, and a Tallas mask set always keeps its model.
- The Preinstaller gives every disk files of its own; disks prepared in a line no longer share one set.
- The Preinstaller writes a system onto the disk the computer starts from, refuses a program the disk's
  system is too old for, and says how servers and notebooks are prepared.
- The Prebuilder seats the widest cards first, so a kit that fits is no longer refused for the order its
  parts arrived in.
- A contraption no longer tears apart a Mainframe, Mining Computer or WAN Gateway that is installing or
  copying, and leaves a Server Rack where it is while one of its servers does.
- A Crypto Shop Terminal and an Extended CD Drive ride a contraption whole and are no longer lost when it
  sets them down.
- Radiance cards that link with no bridge give a Mainframe one queue each again, and its queue's tooltip
  counts them so.
- Game studios, mining farms and hardware boxes of the Advanced era no longer hold graphics cards of the
  Exa.
- Workshop cards and PCI Crafting Cards no longer go in a Sun board's SBus slots.
- A program that beeps or plays tunes in a loop no longer floods the game with sounds.
- A recording a program plays follows the system's volume, mute and outputs, and stops when the speaker it
  plays on is removed.
- Deleting a picture from the gallery's album asks first, as it already did with the picture open.
- A video in the gallery cannot be cut before it has loaded; the Save button says Loading until then.
- A wall of more than sixteen Seismic Maps no longer slows the game or shows maps with a missing picture.
- The Seismic Survey Station's window marks the supercomputer the survey really goes to.
- The Alerts app and the Wi-Fi page of phones and tablets scroll, so every watched item and every network
  in reach can be opened.
- Linux Mint's "Something else" partition table scrolls, so later partitions, free space and a second disk
  can be reached.
- Escape in Linux Mint's installer closes the partition form or the question on screen instead of leaving
  the monitor.
- NetBSD's installer says when a menu entry is not on its medium, and Reboot and Exit leave the installer.
- The Mainframe's queue tooltip lists only graphics cards, and cards joined by a bridge as a single queue.
- The Network tab's panel keeps up with the network: the total and the servers follow what is stored, and
  an item that runs out is no longer shown.
- The Mod filter of the terminal no longer carries over between the Network and Storage tabs.
- Going to another dimension beside a working fabrication machine no longer keeps the old dimension in
  memory.
- The touch marks of a phone's developer options go away when Developer options are turned off.
- Safaro's Share and Tabs buttons are greyed out instead of reloading or leaving the page.
- A device's name being typed is kept when the game window changes size.
- A notebook aboard a moving structure shows its screen.
- A damaged Prebuilder, and any other damaged chain machine, shows and sounds its work again.
- Coming back to a Prebuilder at work no longer plays all its sounds at once.
- A bus's window says why a tag or an AFTER condition was not added, and keeps what was typed.
- The Logistics Uplink's stock grid no longer shows empty rows after Create's stock runs down.
- A note emptied and closed on a phone or tablet is deleted instead of coming back.
- A phone's camera left for the home screen no longer brings the app that opened it back later.
- Phones and tablets in charging docks far away are redrawn less often, so nearby screens stay smooth.
- A phone's store no longer offers an older version of an app as an update.
- A phone's Crypto Wallet keeps the address and amount when a send does not go, and says why.
- Autocrafting gives back what a recipe leaves in the grid, such as a cake's empty buckets, and takes a
  tool or mould that stays unchanged only once.
- Pausing or switching off a Crafting Interface no longer loses its job the items its machine is still
  making.
- A machine recipe that gives its product by chance no longer fills the machine with ingredients for one
  item.
- A craft interrupted by two restarts in a row, or whose result's mod was removed, no longer loses the
  items it was holding.
- Cancelling a machine job and asking for the same item again no longer hands the new job's products to
  the cancelled one.
- After a restart, a machine job goes back to the interface it was using, even beside a copied crafting
  line.
- The private part of a Personal Computer's disk can no longer be drained by selecting its public part
  again and again.
- What the network's disks hold is saved every few seconds, so a crash no longer loses or doubles minutes
  of transfers.
- ROLLBACK now brings back a table emptied or dropped inside its transaction, and what it could not undo
  is refused there.
- Leaving the game with a transaction open undoes it instead of blocking your item statements until the
  server restarts.
- A job that ends with a transaction open has it undone, so its next run can move items again.
- Blockchain tables can no longer be wiped with TRUNCATE DATABASE, DROP DATABASE or RESTORE DATABASE.
- ALTER TABLE ADD COLUMN is refused when the rows already there would break NOT NULL, UNIQUE or PRIMARY
  KEY, and PRIMARY KEY on a new column now works.
- Adding a file to a shared database no longer frees the items its tables hold.
- Databases stay with their network while its Mainframe is off or far away.
- The Prophet Database backs up databases of any ordinary size, writing a large one into several files.
- CREATE OR REPLACE PROCEDURE keeps the old procedure when the new one is refused.
- A long message put on a Prophet Database queue no longer crashes the server.
- Cancelling a supercomputer's last job frees its nodes at once.
- Breaking an HBW Interface fails the jobs that were waiting for it.
- Installs from the Cluster Manager's Images tab skip machines that are off, unsuitable or already done,
  and the network's event log says why a machine was skipped.
- Models and datasets deleted from a disk disappear from the Neural Manager and can no longer be loaded,
  trained or fine-tuned.
- AI models built on an add-on's architecture come back when the add-on is installed again.
- The world no longer keeps every backup ever made: besides those your tapes and drives hold, it keeps
  each job's newest 30, or 256 for a job that writes to tapes, so tapes put away in a chest still restore.
- A tape backup cut short gives its room back, and a tape restore says which part is missing and reports
  in the event log how it ended.
- A notebook copied in creative is a notebook of its own with everything the other had, and losing one
  copy no longer resets the other.
- A phone or tablet copied in creative is a device of its own; the stored items and the wallet stay with
  the original, and a copy destroyed no longer takes them.
- A notebook's song stops when the notebook is put away.
- A song on a phone no longer cuts out twice a second, and it goes on when its carrier goes through a
  portal.
- A modem card copied with its number is given a number of its own, so calls reach the right computer.
- Remote Desktop, VNC, TeamPeeker and the AR glasses refuse a computer in another dimension instead of
  showing whatever stands at the same coordinates in this one.
- Turning a rack to another of its servers ends the remote sessions to the one it showed before.
- A monitor locked by a remote session is freed when its user connects to another computer.
- After three wrong TeamPeeker codes, each further one makes you wait longer before the next.
- TeamPeeker says so when a licence could not be kept on the computer.
- A computer appears once among the recent connections of a remote desktop program.
- A link between dimensions stays with the network it was made to: no other network can take it by adding
  the same domain, nor cut it by dialling the same port.
- A network with several gateways between dimensions is reached through any of them that is loaded.
- A network can no longer add the .com domain that belongs to another network by its name.
- Two federated networks stay two while a Mainframe is switched off or a standby takes its place; the
  neighbour no longer gets the other's servers.
- A certificate authority that is full lets its oldest revoked or expired certificate go to make room for
  a new one.
- A web page with a very wide and very long table no longer freezes the game.
- Web pages keep text with a < in it, tables inside tables, line breaks in preformatted text, non-breaking
  spaces and every numbered character.
- A server keeps its address however long nobody asks for it, and a new computer is never given it.
- The fixed address of a computer that was broken or picked up can be set again on another.
- A virtual machine's or a zone's own firewall is now applied to what reaches it and to what it sends.
- An OpenSouk item order in dispute is still delivered when the seller is found right, and its items go
  back to the seller when the buyer is refunded.
- A program you built can be copied, moved and replaced between drives and archived like any other file,
  and stays the program it is.
- A copy or a move that does not go through now says why.
- Pasting a folder into itself is refused instead of filling the disk with copies of it.
- Choosing Replace for a folder moved onto one of its name now replaces it, and a replacing move that
  fails leaves everything as it was.
- Compressing something beside an archive of the same name makes a second archive instead of writing over
  the first.
- Files, This PC and Settings open on a computer with dozens of docked drives or more than sixty-four
  programs, instead of dropping the player from the game.
- A pin, a Start tile or a star made of a very long word no longer throws off the server whoever opens
  that desktop or comes near its monitor.
- An item's page, the Cluster Manager and Knot open even when a database, a computer or a commit message
  has a very long name or text.
- AutodeckCAD's Assist says when a building is too large for a file instead of dropping the player.
- Printing a drawing as a schematic with no printer, or with a full queue, leaves no file behind on the
  server.
- A reboot typed over ssh restarts the computer at the other end, not yours, and closes the session.
- A remote session in a window ends when its player is no longer allowed in or the two computers lose
  their connection.
- A computer's windows can be read from afar only by a player in sight of a lit screen that shows them.
- Asking the Network Interactor for items out of a database table no longer lets go of the table's hold
  when nothing is moved.
- Items sent to the network from a computer that is broken or fills up meanwhile are kept by the network
  instead of being lost.
- Every copy of a crypto wallet, a backup made before it was switched to Ethera too, comes to the same
  Ethera address.
- Backspace works when typing to a program that a player's own system gave the keyboard to.
- The listings on a Crypto Shop Terminal follow it when it is renamed.
- Knot says how many files a commit saved, and says when the KnotHub is full.
- A listing of items on OpenSouk stays up while the site cannot send its items home, instead of keeping
  them.
- A website's Setup on a server that is on no network says so instead of waiting for ever.
- The Seismic Viewer shows the outside of surveys taken on high ground.
- A rack with no server to show no longer drops the players whose desktop was open on it.
- Turning a KVM Switch to another server closes the desktops open on the one it showed, so nothing done
  there lands on the wrong server.
- A website that redirects after a login keeps you logged in.
- A computer set to config remote off now also refuses ssh, Remote Control and Courier, and closes a
  session already open on it.
- A command typed into an ssh session whose far computer has gone off or out of reach is no longer run on
  the computer you are sitting at.
- The firewall now stops ssh (port 22) and shared folders (port 445 on Frames, 2049 on Unix systems).
- A shared folder no longer gives away the rest of the disk through .. in a path.
- Renaming a file or removing a folder on another computer's share now does it there instead of on your
  own disk.
- Every server in a rack can be reached by ssh, share folders, be a Helmsman or Serviceward node and be
  counted by Beacon, whichever server the monitor shows.
- Programs on every server in a rack hear channels, finished Operations and network events, whichever
  server the monitor shows.
- Pulling or losing one disk of an mdadm mirror moves its items to the other disk instead of losing them.
- A different disk put in the bay of an mdadm mirror's member leaves the array degraded until it is added
  with mdadm.
- Taking out or swapping the disk a system is being installed on ends the installation instead of writing
  the system to another disk.
- Installing a second system on a disk no longer brings back files you deleted from the first one.
- Choosing the other system of a dual-boot disk once lasts for that start only.
- A ZFS repair no longer overwrites a file you have written again since the old one was damaged.
- Another player can no longer build over your operating system or desktop by using the same author, name
  and version.
- QUERY now counts, sums, filters and sorts every row of a network's tables, not only the first ones.
- Items held by an Operation of several steps no longer stay locked after a restart, a chunk reload or a
  failed fetch.
- End task and renice act on the window you picked, and each window's program has a number of its own.
- Two players' terminal windows on one computer no longer share or change each other's folder.
- Exceed keeps the rows and columns of a CSV file that do not fit on the sheet when it saves, and a
  crafted file no longer crashes the game.
- Exceed no longer treats the words Infinity and NaN as numbers.
- A half-written HyperDeck script line stops the script instead of crashing the game.
- DIR with many stars no longer freezes the server.
- Backup and database files written by hand take the disk space their text needs.
- Folders can no longer be renamed or moved so that the files inside end up with paths too long to save.
- Harborer Desktop can run an image again after a container is removed, and itemindex runs without a
  memory limit set by hand.
- Installing a site again restarts it with the new version, and the installer says so when a server has no
  room for another service.
- Helmsman says a deployment is ready again only when it had been short, and no longer lets you remove the
  control plane from its own cluster.
- nano, vi and the other editors opened over ssh read and saved the file of the computer you sit at; they
  work on the machine at the other end now, and a program that draws its own screen says ssh does not carry it.
- The hours a bus and a Crafting Interface write beside what they did stay right after a night slept
  through.
- A system being installed on a computer that a moving structure carries goes on from the drive it reads.
- A chord a program plays sounds whole on every speaker, instead of losing notes.
- A song on a phone goes with whoever carries it without starting over.
- SAMPLE and TRAIN write their files as the kind they are when no kind is typed, so what they made can
  always be read again.
- `taskmgr`, `explorer`, `calc`, `notepad`, `control` and the consoles of Frames open their programs from
  its prompt: it said there was no such command, since a program that comes with the system counted as not installed.
- Solarix, NetBSD and PK-UX show their disk check after a sudden shutdown, where the screen stayed black.
- An OpenSouk order cut short while the buyer's network was writing it counts what arrived, sends only the
  rest, and is never sent or paid for twice, across a restart too.
- The items of a refunded OpenSouk order, or of a listing taken down, are sent home until they are there,
  instead of staying at the site when the seller's network had no room.
- A model collapses by the share of synthetic samples it learned to make items from: learning stock or
  plans no longer dilutes it.
- The stock of an item the network never held can no longer be sampled or learned.
- A SAMPLE that cannot write its dataset no longer loses the items that find no room: they go back as soon
  as there is some.
- The eight cards of an AI Server's baseboard all run at full memory whatever slots its board has, and an
  Exa AI Server no longer refuses a fifth card.
- Closing a window with unsaved work in the Editor, Paint, Exceed, the programming studios, the IQL studio
  or Autodeck now asks before the work is lost.
- The Text Editor can select, copy, cut, paste, undo and redo, and Replace All can be undone.
- Nothing typed at a Linux login screen or at a computer locked by a remote session reaches the windows
  behind it any more.
- A second window of Firewall, Services, Neural Manager, Knot, Gateway Manager, Server Admin, Software
  Manager, Staking Panel, About This Computer or System Preferences no longer stops the first one from updating, and
  each Knot and Gateway Manager window keeps to its own folder or Gateway.
- KDE's Partition Manager applies its pending operations one by one, stops at the first one the machine
  refuses, says why, and keeps the rest in the list.
- Erase Disk and Set Startup on the classic Quince systems check that the volume is still the one you
  picked before touching it.
- Editing or removing a port forwarding rule always changes the rule you picked, even if somebody else
  changed the list meanwhile.
- 'Only these users' on the Remote tab now needs at least one name, instead of letting anyone in.
- Restart Unit in Sun Ray Administration now really restarts the unit, and says so when the unit does not
  answer.
- Safaro's Show Details shows what is wrong with a site's certificate instead of going straight to the
  site.
- A browser's error page buttons no longer work while the next page is loading.
- KDE, GNOME, Cinnamon and Droidix no longer turn into Frames 11 when the dark theme is chosen; the choice
  now shows only on the Frames that have one.
- ZFS Administration says a snapshot was taken only when it was, tells you why when it was not, and no
  longer gets stuck on a name already in use.
- The Vinyl page and the Vinyl plate scroll through every recording.
- The Autopilot pane takes questions again when an answer never comes.
- The IQL studio shows the whole of a statement that cannot be undone before running it.
- Exposure's outline stays filled while the code does not yet compile, and New Project works at the root
  of the disk.
- Clicking a breakpoint, a stop or an error in a file that is not open now lands on the right line once it
  opens.
- Virtual Studio keeps its list of recent solutions after the game is restarted.
- The Media Player no longer plays the last pictures or video over your song when its window comes back.
- Two computers with a picture under the same path each show their own.
- Files' recent, frequent and starred items no longer carry over from one world to another.
- The Frames 10 Start menu shows the results of a search from the top after the list was scrolled.
- Cancel on Frames 7's Ease of Access page no longer switches every visual effect back on.
- The Cluster Manager follows the cluster you pick again after its computer was away for a while.
- Cut with nothing selected in the code editors takes the whole line away, not only a copy of it.
- Shrinking a volume in Disk Management asks for the very size the dialog shows.
- ee's ^L brings back a deleted blank line too.
- Framer's configuration no longer picks a program that is not on its list's screen.
- The Object Explorer Details show when a player's own table last changed, and no longer give a time to a
  table that has not changed.
- A manual page read with man stays where you were when its window changes size.
- The Network Manager's machine filter no longer shuts by itself while its list is open.
- qTunes marks the song it imported even when the library changes while it goes on.
- A click under the last program of Quince's Force Quit window no longer picks that program.
- The Quince Store's Updates tab lists the programs the Mirror has newer, each with an UPDATE button.
- Remote Control keeps the machine you picked when its list changes.
- Serviceward no longer says a package halted on no node at all when it starts again.
- A program's long drop-down list no longer scrolls past its last entry.
- A program's slider with a very wide range gives the right value.
- Snake keeps your best score when you start again or change the walls in the middle of a game.
- Storage Insights no longer lights a fluid's or a chemical's row as if it opened a detail.
- With many programs open, a taskbar shows them as icons, so more of them stay within reach.
- The Update window no longer takes the name of the item it was opened on before.
- Chromo's Details button shows what may be behind an error, and the start pages' search boxes and
  Fireferret's Search button work.
- A machine that takes no items by hand, as a hangar's or a shipyard's terminal, no longer shows an empty
  inventory under it.
- Notifications of one world no longer show in the next.
- More than eight windows open on a desktop no longer show through one another.
- A click towards the horizon of a 3D drawing no longer places a block far away.
- Manuals with a long glossary open faster.
- A manual on a lectern in protected land can no longer be taken by a player who may not use it.
- Models read from FBX move their faces rightly when the file turns or sizes their mesh.
- A Crafting Interface you break or take off its cable now keeps its patterns, name and settings in the
  item and goes on with them where you mount it next.
- A Crypto Shop Terminal's basket keeps the items you picked at the price you saw: if the shop removes or
  reprices one before you pay, nothing is sold and the window asks you to check the basket and pay again.
- Breaking a computer now pays out the experience its Furnace Card earned for the network, as a furnace
  does.
- A Floor Server's assembly window now closes when anyone switches the server on.
- A scanner turned off in the computer's Device Manager no longer scans, and its window says so.
- Breaking a Vinyl RW Drive while it records now stops the song.
- A notebook stays plugged into its charger when both are moved together on a train or a contraption.
- Searches for wallet keys no longer keep a network's planners out of its quantum computer.
- Networked Villages no longer appear where a mod pack or the server's settings removed the game's own
  villages.
- In creative, putting a smart card in a Sun Ray unit now takes it out of your hand, and taking out one of
  two copies no longer ends the session shown on the other unit.
- A notebook dock that takes several eras now names them all when it refuses a notebook.
- The Prebuilder now names a part that has no place in a server instead of talking about graphics cards.
- The recipe page of the Advanced masks now shows how much faster an Exa computer writes them.
- The lithography program now calls the Exa station's light EUV.
- A two-slot motherboard declared by a mod pack with an older bus now keeps a slot of its own bus.
- Running more than 64 different programs no longer stops new ones from counting for the Works on My
  Machine advancement.
- Soundfoundry now asks again for album covers a busy server could not make at once.
- A Seismic Map with impossible data no longer crashes the game when it is drawn.
- A rack with a Neverstop pair running many programs now puts less load on the server.
- The land around a hacker's den is no longer dug away down to its basement.
- Abandoned buildings no longer start inside a Hyperscale Datacenter or a Networked Village.
- Two External Storage Buses on one inventory, or on the two halves of a double chest, no longer count
  what is in it twice.
- An External Storage Bus on a very large inventory costs the server less time.
- Backups and restores waiting for a tape go on after the area unloads or the server restarts, instead of
  being lost.
- Breaking a Floor Server keeps what its system did since the world was last saved.
- A Floor Server's name taken off in its assembly no longer comes back.
- The network's storage total follows the Data Compressor as it starts and stops.
- On Quince OS X and quinceOS, the question of what to force quit is shown to whoever opens the machine,
  not only to those watching when it was asked.
- A craft that asked a quantum computer first no longer fails for want of one kind of an item when the
  network has others that will do.
- A Network Gateway no longer drops its link, nor fills its log, when its computer's chunk unloads.
- A notebook just set on a desk shows its own state at once, instead of nothing or what it was in the
  hand.
- Hoppers and pipes no longer pull the QPU out of a quantum computer.
- The quantum computer's console says when it is damaged, on the wrong voltage, out of a fuse or held by
  redstone, instead of always saying it has no power.
- A seismic survey keeps what it has found when the area unloads or the server restarts, and waits for
  ground that is not loaded instead of showing it as empty.
- A drive can no longer vanish when the server in your hand is swapped while its assembly is open; the
  window closes.
- A server higher in an Exa rack no longer takes CXL memory or cards that a lower one is still using.
- Crafting, smelting and enchanting at the Workshop count for quests, advancements and progression, and
  the Workshop follows the game rule that limits crafting to known recipes.
- Combining two enchanted books at the Workshop is no longer free.
- A named item left on the Workshop's anvil keeps its name.
- A computer with a Network Anchor Card that is moved by a contraption or a moving structure no longer
  leaves its old chunks loaded for ever.
- Import, Export and External Storage buses no longer reach into a block on somebody else's claim, and
  their activity list says so.
- Export Buses that send everything but a list, or by tag, no longer slow the server down in front of a
  full chest.
- The loose match of an Export Bus now works with an 'only these' filter: a worn or enchanted item goes
  out too.
- Removing one of two equal memory sticks from a running cabinet no longer crashes it.
- A reboot typed at the terminal no longer happens after the computer was switched off or lost power.
- Installs and other long tools now finish when run in the background, from crontab or AT, and from a
  batch file; in a pipe or a redirect they say they need the whole terminal.
- ASIC miners no longer send and save their uptime every tick.
- A cluster install stops when the Cluster Management Computer is switched off.
- The Cluster Management Computer's window no longer searches the datacenter's cables every tick.
- Computers, racks, miners and chargers are no longer burnt by a medium-voltage line, and those burnt
  before work again.
- The Extended CD Drive copies the disc it started with, and its trays stay shut while it works.
- A virtual machine or zone keeps its name, settings and programs when it is stopped or its host restarts.
- A running craft keeps its supercomputer slots counted after its chunk is loaded again.
- Several HBW Interfaces on the same racks no longer multiply the supercomputer: one runs the nodes, and
  the network's log warns about the others.
- New supercomputers no longer take the number of one that is out of loaded chunks.
- A crafting pipeline no longer runs a bench stage twice after the world is loaded again.
- Access points, HBW Interfaces, network bridges and other network machines copied with their data now
  each work on the network.
- A carried notebook no longer joins a network by being walked over a cable.
- Cancelling or breaking a 3D printer no longer loses an item that was already paid for.
- A 3D printer shows the right progress after its chunk was unloaded.
- A 3D printer moved together with its computer keeps printing the jobs already queued.
- Pulling a drive from a full mirror no longer takes part of the array's items away when the Data
  Compressor is used.
- The firmware now says that changing an array keeps what it holds.
- A Server Router now leaves the racks past its budget unmanaged, and picks the nearest ones first.
- A UPS now feeds the running computers first, so one computer filling its store no longer makes the other
  lose power in an outage.
- The Mainframe Cooling Module stops cooling when it is off, dry or without power.
- A signed book can no longer be printed in another player's name by editing its file.
- RAID 0 is now faster while every drive is in, and an array being rebuilt is slower until it finishes.
- Sending a survey to imaging again keeps what was already imaged.
- IT Technicians now pay less for an old part than any technician sells it for.
- The two disks of an mdadm mirror now count as one disk as large as the smaller of the two, so everything
  a mirror holds fits on whichever disk is left.
- Making a mirror with mdadm brings what both disks hold together, and mdadm refuses with a reason when it
  does not fit.
- Erasing a backup tape no longer destroys the same backup on another tape.
- Backup jobs find their Tape Library again after its rack or Mainframe was moved.
- Backups and jobs still find a server that was given a new identity because it had been copied, and that
  server keeps its admin password.
- Turning off every alert in the Cluster Manager now keeps them all off.
- A craft that needs a chance output keeps running its machine until the output appears, even when another
  step uses the same machine.
- Very deep crafts that lack materials no longer freeze the server while they are planned.
- A Receiving Bus tied by hand to a Crafting Interface that was taken down ties itself to its machine
  again.
- A failed job takes its leftover liquid back out of the machine.
- Long texts in a database are no longer lost when the world is saved.
- In NextgreIQL, a craft with hints that comes up short is now shown as partial, and plans end when their
  work does, after a reload too.
- Closing one of two Prophet catalogues that keep the same item no longer stops the other from keeping it.
- An INFER or a LOAD under way continues after the world is reloaded.
- A machine never loads more AI models than its memory holds, and its trainings and generations share its
  speed.
- Calling a model by its name now uses its newest generation.
- A model whose weights its disk refuses is dropped with a warning instead of being made forever, and
  deleting a model while it is being made cancels it.
- A finished training waits for its model's computer instead of being thrown away, and a paused training
  stays paused after a reload.
- Several INSERTs at once no longer plan on the same free space.
- A request that has to wait no longer lets go of the hold it was told to use.
- Asking for ALL of an item ends as completed when all of it was moved, and a full destination is given as
  the reason when it was not.
- An UPDATE never leaves its item in between when the world closes, and it no longer waits on a blocked
  Workshop furnace.
- An enchantment asked for from the network is refused if the offers changed before it was done.
- A LINPACK run uses the nodes that are up when it starts, so a missing node no longer blocks the queue.
- External Storage Buses can now store gases and chemicals in Mekanism tanks.
- A timed backup changed or deleted while the Mainframe is out of reach now reaches its Automation Engine
  once the Mainframe is loaded again.
- A craft still being planned when the world closes, as while a quantum computer searches for it, is
  planned again when you come back instead of being forgotten.
- A database refuses a number too large for an INT column instead of keeping the largest one it can hold.
- Prophet's autonomous tuning no longer looks as often as it can while an item merely sits above its band.
- The event log of a network that shows old events being let go now refreshes in the windows open on it.
- Choosing a Predictive Cache forecast model that cannot be loaded keeps the one you had and says why.
- A SAMPLE into a file that holds another item's samples, or anything else, is refused before it reads any
  item.
- A connection string takes an IPv6 address, as [fe80::1]:1433 or fe80::1,1433.
- Jobs and statements naming a bus or server called create, ae2, rs or network work again without quotes.
- Two federated networks that gave themselves the same domain are both told of it in their event logs.
- netsh and the Frames Firewall say so when a firewall is full instead of dropping the new rule.
- The portables' and Teracoin's saved files from the version before are kept beside the new ones the first
  time a world is opened.
- Cutting a video on a device with a full gallery or no room is refused before the cut is made.
- The achievement for installing a player's app comes only when the app was really installed.
- A package file that pretends to be another mod's phone app is no longer installed.
- A phone or tablet locked with a code no longer passes touches to the app running behind its lock.
- Turning quantum attacks off in the server's settings stops the searches already under way.
- Notebooks with Integra's built-in graphics now call them Integra Arco, as the desktop cards are called.
- The manuals explain what an IQL transaction takes back and what it does not, and what ALTER DATABASE ...
  ADD FILE does to a database that shares the network's disks.
- The manuals say how many backups a job keeps, and that a long RMAN backup or an unplugged catalogue is
  written in several files that have to stay together.
- The manuals explain that config remote off shuts out ssh, Remote Control, Courier and the remote
  desktops at once, and which firewall ports ssh and shared folders come in by.
- The manual says that a RAID 1 array on Linux copies items and never files, and what happens to each when
  a disk is pulled out.
- The manual says that a system or a desktop a player builds is that player's, and what others may do with
  it.
- The BorderLink guide says that a network whose Mainframe is switched off stays federated, and that what
  is asked of it waits.
- The manual names the files the IQL studio and HyperDeck keep on the disk, isms_recovery_1.iql and
  hyperdeck.cfg, which can be opened and copied.
- An empty bucket held to a liquid inlet of a chip chain machine takes the liquid back out, unless work in
  progress has claimed it, so a wrong liquid no longer leaves the machine stuck.
- RECEIVE ALL from a Create network orders everything its logistics hold of the item.
- Several Network Interfaces between the same two networks no longer count what AE2 or Refined Storage
  holds more than once.
- Hydrogen, oxygen and other gases that are also Mekanism chemicals now cross to AE2 and Refined Storage.
- A CC: Tweaked computer that starts or stops while the Network Gateway sends events no longer upsets the
  Gateway.
- A craft waiting for a Create package goes on after the Logistics Uplink's chunk unloads and loads, and
  fails with a reason when the uplink is broken or the package never comes.
- A train paused by a Station Monitor is let go when the monitor is broken or carried off.
- A Create package opened into a Logistics Uplink is taken only when the network has room for all of it,
  so nothing in it is lost.
- A firewall rule for one single address is refused by nft and reported as not read by pf, instead of
  opening or closing the port for everybody.
- A pf rule with a source port, or for icmp alone, is no longer taken as the policy for all traffic.
- A telephone or tablet in a Charging Dock can be used aboard a moving structure.
- A phone app that opened the camera stops counting as open once you leave the camera for something else.
- An app by another maker with the same name as one on the device is refused instead of replacing it and
  taking over its permissions.
- A wallet key found by a quantum computer is no longer lost to a full disk or a computer out of reach:
  the search keeps it and saves it as soon as it can, on a USB stick too.
- Closing a full-screen remote desktop with Esc ends the session and frees the far monitor.
- The Network Manager's log for the last hour, day or week drops events as they get older, on a quiet
  network too.
- Deleting an AI model unloads it from every machine that had it loaded.
- The AI manager counts the real copies of an item on every server beside its synthetic ones.
- A program started over ssh shows its output and takes its input in the terminal you started it from, and
  Ctrl+C stops it.
- OpenSouk takes no payment for items that are no longer in the site's storage.
- Seismic surveys tell apart more than 31 kinds of ore, and the map has letters for up to 62.
- Update no longer uses up a repair material on an item that is not damaged.
- A server with more expansion cards than its board has slots for runs again with the ones that fit, and
  its assembly window names the cards that do nothing.
- A Floor Server's assembly window no longer counts parts lying in the first slots of your inventory as
  parts of the server.
- A Blazar site keeps to its session limit even when many browsers ask at once.
- Easy Disc Creator keeps the recording when you copy the same music disc twice in a row.
- Rolling back, formatting or erasing a disk is seen by the network's storage at once.
- File copies paused by a player who leaves the game go on by themselves, and only a player with a copy on
  that computer can pause them.
- A service of your own can no longer take the name of one of Frames' own services.
- The Frames Services window no longer offers a Stop and a Restart that do nothing for the Print Spooler.
- UPDATE ... SET COMBINE works with two different copies of the same tool.
- COMBINE WITH enchanted_book asks which book when the network holds several kinds, and takes the kind in
  quotes after it.
- A player's desktop can no longer take the place of GNOME, Cinnamon or another desktop of the mod.
- A program is told when the computer it is connected to is unloaded, instead of sending to nobody.
- Rack and Floor Servers open their active partition, roll back to the chosen snapshot and repair ZFS
  mirrors when they start.
- A virtual machine or a zone keeps to the memory it was given, and one that runs out refuses a program
  instead of taking the server down.
- Stopping OpenBSD's display manager closes its windows and puts whoever was at the desktop back at the
  console.
- A player's system with a kernel of its own shows the right folders and file system on multiplayer
  servers.
- Autopilot says when a program is not installed instead of saying it opens it.
- Autopilot understands "switch from light mode to dark mode" and no longer cuts the names of folders.
- Restarting a computer takes every player at it to the self-test, not only the one who asked.
- Arch and Gentoo started over the network on an empty computer open their installation shell.
- Courier keeps the end of its output, where the recap is.
- Playbooks with plays that have no name run every play on its own machines.
- A Defrag keeps its result when another partition is opened, and never writes an empty file over a system
  file.
- Virtual Studio's filter can show the Web projects, and the Σ desktop project says that it runs at a
  terminal.
- A copied disc, floppy or USB stick is a medium of its own, with files of its own.
- JumpStart finds clients whose names were typed with capitals.
- An installation waits when its drive's chunk is unloaded instead of stopping.
- The terminal of a player's own kernel goes on showing output after the program has written a lot, and
  keeps its colours when the world is loaded again.
- Two processes no longer share a number, so End task ends the one you picked.
- A service's memory limit can be written as a percentage or in bytes with a B.
- Formatting the system disk also clears its hostname, firewall, services and shares.
- Knot takes in a whole folder, however many files it has.
- A shell inside a virtual machine or a zone no longer sees or changes the server's own disks.
- A command brought by an add-on no longer replaces one of the mod's own with the same name.
- megashell -File and -Command typed inside Megashell leave you in Megashell.
- The iql command runs database statements and shows the columns of a full query.
- Package managers told only to preview, such as apt install -s, no longer install anything.
- Package managers find the package to remove when options come before its name.
- killall sends the signal you give it.
- The Sigma commands and sgdb understand ~ and drives under /media on Unix systems.
- Virtual machine commands refuse a size they cannot read instead of using the smallest one.
- service netif status and other words no longer drop the Wi-Fi connection.
- Free in interac's Locked tab lets go of the right item when two items share a name.
- Formatting a second partition during a manual Arch or Gentoo installation no longer breaks the
  installation.
- The craft dialog offers up to 16 recipes for a thing, where it stopped at 8.
- OverView maps a network of up to 128 machines and says how many of them fit on the map; an alarm is
  never the one left out.
- The Solarix Management Console's Mounts page lists the shares of up to 128 machines and says how many do
  not fit.
- Storage Insights no longer stays on loading on a computer that is off the network.
- The Network Manager's Addressing tab lists up to 512 computers and says when the network has more.
- Pause Printing and Purge Print Documents in the Printers folder work on a Large Scale Printer, whose
  paused state now shows there.
- PRINT, lp and AutodeckCAD print on the printer set as the default.
- Knot keeps files with nothing in them: they are cloned and pulled, and deleting one is a change to
  commit.
- knot pull no longer writes over a file whose changes were not pushed.
- Commits made with knot at the prompt are dated by the day, as those made in Knot's window are.
- The Mining Panel opens every mining pool of the network, not only the first eight.
- Items on their way from a broken computer whose owner left the game go to the network instead of
  vanishing.
- Closing the Workshop gives a player back only what they put in it; another player's items, and what an
  UPDATE left on a card, stay there.
- A printer, drive or monitor beside a computer with no free port links to the next one its cable reaches.
- AutodeckCAD's Assist reads the size out of sentences with words such as box and next in them.
- FILL, ERASE and WALL with far coordinates no longer freeze AutodeckCAD: they stop at the edge of the
  drawing.
- The assembly screen of a SPARKstation 20 shows both sockets of its first row before a board is in.
- Uninstalling a player's package takes its whole folder off the disk.
- RECEIVE into a server whose rack is not loaded says so at once.
- Operations.Update, Sample and Infer take an item by its name as the game shows it, spaces and all.
- The network boot screen shows the address the network really gives the computer, and no two Sun Ray
  units of a server show the same address.
- A dead disk stays dead however it is partitioned or formatted.
- A snapshot with no name is refused.
- Opening a small archive that hides a huge text no longer costs the server.
- Ejecting a drive whose tray is out, or whose disc is being read, tells the player why nothing happened.
- Virtual machines and zones can no longer be made inside a virtual machine or a zone, where they never
  ran.
- rm_install_client says when the name is not one of its clients.
- taskkill /IM and Megashell's Stop-Process -Name stop a program by its name.
- A Megashell script that runs past its 512 lines says that it stopped.
- doas and sudo run a line exactly as it was typed, quotes and spaces included.
- nmcli radio wifi takes ON and OFF in any case and refuses any other word.
- interac lock --as keeps the name as it was typed.
- On an installation medium, a folder cannot be made over a file nor a file written under one, pacstrap is
  not found inside the new system, pipes are refused with a message, and a session keeps 1,024 files and folders.
- Virtual Studio's completion no longer offers the variables of a block that has closed.
- In Sigma written as C, lock and dispose are names like any other.
- A CDU, a Chiller or a Cooling Module filled with plain water no longer stops for good once its own cold
  water comes back.
- A Virtual Studio left open on its solution comes back on it after the game is closed and opened: a
  request made by the picture of the desktop on the monitor took the answer meant for the window.
- The Book of Sigma's table of what Σ has, and what Σ# adds, tells Σ as it is written now, the way of C.
- `base.Name()` in an override called the override again, until the program stopped for calling too deep.
- A property with `private set` was written from anywhere, and one with a `get` alone could not be given
  its value in the constructor.
- An event of a delegate with values, such as `event Action<int>`, did not compile.
- Each place of an array of structs starts as an empty struct. They started as nothing, and reading one
  stopped the program.
- A project's memory setting in Virtual Studio did nothing.
- The files of a C program with both `main` and `on_tick` are refused, where the second never ran.
- `sbatch`, `squeue` and `scancel` always answered that the computer was on no network.
- A supercomputer's job belongs to whoever sent it.
- Monitoring in the Cluster Manager reads each rack server's own processor and memory. It showed zeros.
- Beacon counts the servers in racks.
- Copying a file onto a name in use, or onto a full disk, says that. It said the file was not found.
- Frames XP's format page takes the line it opens on when Enter is pressed at once. It kept the old file
  system.
- On Ubuntu's disk page, E erases the disk of the line picked. With more than one way to install listed it
  could ask about another disk.
- In a Frames desktop's prompt, `run file.iql` and `start` with a command reach the prompt. The window
  took them for programs.
- F6 on a Sigma file in PACE runs it.
- The seats of a machine with no board say that the board comes first.
- `cmmakepkg` refuses a word that is no program.
- The notice that a save could not bring the running programs back is in the player's language.
- TeamPeeker, Chromo and Postie turned up in the abandoned buildings of eras before their own.
- The Saved column of 67ark showed the kind of the file.
- Autopilot opens a program by the name the Start menu gives it, such as File Explorer, and reads `in` as
  well as `to` before a folder.
- Solitaire, Snake and Kubiki stand under Games in CDE's Application Manager.
- Frames 12 looks for a graphics card before it draws its effects.
- A Craft Planner on no network said that it was loading, for ever.
- A craft given up because the Mainframe went off said that no Crafting Computer was free.
- Every rack server takes a Network Anchor Card, and an immersion tank takes the backbone's fibre.
- IQL: an UPDATE of an item, such as `UPDATE iron_pickaxe SET REPAIR`, and one of Create's trains or
  schedules were taken for a change to a table of rows and refused.
- IQL: MOVE from a bus ignored its WHERE, ORDER BY and LIMIT.
- IQL: `@last` named nothing outside a procedure; it is now the last Operation you started on the network.
- An engine its Mainframe had stopped for want of memory could not be started again without turning the
  machine off.
- The Nextgre Planner Studio runs CREATE EXTENSION and draws the plan of a QUERY, and the Prophet IQL
  Developer takes a whole procedure.
- IQL: an EXEC on Prophet with brackets inside a quoted value never came back.
- A path typed at a Unix prompt means the same file to every command: vim, emacs, less, lp, pipes, arrows,
  ark, courier, knot and programs run by their path read ~, /media and $HOME as cd and cat do.
- A command left running with & stays in `jobs` until it ends, `kill %1` stops it, and two with the same
  line both run.
- An install by hand on an empty disk, left halfway, comes back with the world.
- Gentoo's `make` alone builds the kernel without installing it, as the real one does, and Arch's list of
  steps no longer names a step of Gentoo's.
- A crafting router follows its tags, its loose match and "all but" when it sends a craft on.
- Σ: a name of a library not brought in is told in Σ's own words, and `File.Changed` answers when a file
  was last written, to the tick.
- The Get started window of Frames 10, 11 and 12 opens with room for what it says in any language: names
  and sentences were cut in Portuguese.
- The Recycle Bin and the Trash are named in the player's language on the desktop and on their windows.
- Lithography: opening the program on a computer linked to an Injection Moulder threw the player out of
  the world, there being more moulds than its message could carry. The moulds and the films are no longer sent at all,
  since each player's game knows them.
- Programs: a desktop, This PC, Settings, a prompt's hints and the Network Manager's Services tab listed
  only so many programs, commands or engines, and any past that were left out with no word. They list every one,
  however many mods bring them.
- Programs: the Setup window cut short why it refused a program, where a program comes from, and a long line
  in Portuguese. The reason is folded over as many lines as it takes, and the window grows to hold the rest.

## [0.6.9a] - 2026-12-23

Codename: Carbon.

### Fixed
- Racks: a hall of racks took the game's frame rate down for everybody near it, most of all under a shader
  pack. Every frame worked out hundreds of parts of every rack, though only the fans on its roof move, and sent the
  graphics card every unit each row could hold rather than the ones it does. A rack is now drawn as what it shows, once
  for every rack that looks the same, and looks as it did: a hundred and twenty full racks cost about a quarter of the
  frame they did, and under a shader pack about a tenth.
- Racks, Mainframes and monitors: each asked the server the same things over and over every tick. A rack
  asked of each server, many times, whether it runs, whether its board has its firmware and which disk it starts from;
  a Mainframe walked every cable of its network looking for another; a monitor or any other peripheral walked its
  cable. They now keep the answer until a part or a cable changes. A cut cable is still noticed at once.
- Saves: every server kept a blank text screen, that of a system a player writes, whether or not it had one:
  some thirty kilobytes a server, all of them written again at each save of the world.
- Textures: the pictures the models of the computers, cabinets, racks, printers, drives and
  parts are painted with were stitched into the game's block atlas too, where nothing draws from them, and took the
  graphics card's memory twice. They are kept out of it.

## [0.6.8a] - 2026-12-13

Codename: Carbon.

### Fixed
- Loading: J's Computers failed to load, and the game with it, on a Java runtime without the module that
  holds Java's default random number generator (`jdk.random`), as some launchers' runtimes are: the crash report named
  "L32X64MixRandom". Teracoin's mining and its wallets draw their chance and their keys from generators every Java
  runtime has. Every release from 0.6.0a on had it.

## [0.6.7a] - 2026-12-10 - The Tetric Update

Codename: Carbon.

### Added
- Snake on UNIX: UNIX System V comes with Snake, which takes the whole terminal: a Vintage computer runs
  UNIX with no desktop to open Snake's window in. Type `snake` at the prompt; the arrows turn the snake, N starts a new
  game and Q gives the terminal back.
- Kubiki, the falling blocks, from the Vintage on: pieces of four squares fall into a well, slide and turn,
  and a row filled from wall to wall is cleared; every ten rows the pieces fall faster. A window on every desktop, and
  the whole terminal on UNIX System V with `kubiki`. While a game runs the computer plays its tune, Korobeiniki in an
  arrangement of the series' own: four chip voices through a sound card, or the melody beeped by the speaker in the
  case on a machine without one. M turns it off.
- Recipe viewers: pointing at JEI's transfer button over a recipe, while the Pattern Studio is in front,
  marks green the cells whose items the computer's network can craft, as AE2's terminals do.
- Manuals: a page can picture a computer's screens as the game draws them, built for an example machine
  as the page is shown: the power-on test, the boot menu or a system's own loader, a system coming up, a crash, a page
  of an installer, a text console, and a desktop with its programs' windows open. The pictures read in the reader's
  language and never fall behind the screens they show; the kinds a page names are listed in the modpack guide. A
  picture can show a part of a screen larger, so a console's lines can be read in a page's column, and a desktop's
  picture can open its Wi-Fi list on example networks, the Network Manager on its Wireless tab, or BorderLink on a
  gateway's four ports.
- Secure by Default, the book of OpenBSD: a yellow paperback from the Blowfish Project with Puffy on its
  cover, in the order a new machine goes: the machine and its sets, the installer question by question and the disk
  it lays out, the boot> prompt, what the kernel and rc print and the first login, the daemons and a desktop, packages
  and ports, syspatch, pf and doas, the disk tools, swap, the network and Wi-Fi, and ddb after a panic, each screen
  drawn as the game shows it. OpenBSD's help opens it first, and OpenBSD's chapter leaves the Daemon Handbook.
- The Wireless Handbook, the Wi-Fi booklet from JSC Technologies: what the Wi-Fi carries, the four access
  points in a scene and where each goes, their reach, speed and signal, the network's Wi-Fi name and password in the
  Network Manager, the cards and the computers that take one, joining from each of the twelve desktops that had Wi-Fi
  with its own list drawn, from the prompts of Linux, the BSDs and Frames, and from a phone, a PDA or a tablet, the
  docks and a lost portable, Sigma's Wireless and ships, and every message with what to do.
- The BorderLink Administrator's Guide, Nouvell's red ring binder: extension and federation, the WAN
  Gateway Computer in a scene with its five lines and four ports, BorderLink's window drawn and its command, the rights
  of a port and relaying, working on the far side from the Network Interactor, IQL and Sigma, the orders that cross
  the line on their own, a line that goes down, Create's trains and logistics, Knot across a federation, and every
  message with what to do.
- IQL: INSERT takes from what the player typing it carries with FROM INVENTORY, on every system with a
  prompt and a data cable, the Vintage ones included: `INSERT 32 "Piston" FROM INVENTORY` by the id or the name the
  game shows, `INSERT * FROM INVENTORY` everything but the hotbar, the armour and the off hand, and a WHERE to keep
  only some. `QUERY inventory` lists what the player carries, a row a stack with its slot. Only the player typing at
  the prompt has an inventory to take from: a script, a job or a service is refused.
- IQL: MOVE hands the player typing it what the computer holds in its own storage with TO INVENTORY, so a
  SELECT and a MOVE take things out of the network and into the player's hands at any prompt: `MOVE 32 "Oak Planks"
  TO INVENTORY`, `MOVE * TO INVENTORY`, and a WHERE to keep only some. Only what fits in the inventory leaves the
  computer, and the network's items never go straight to the player: a MOVE with a FROM is refused. Before, only the
  terminal's window could take things out of a computer.
- IQL: every verb takes an item by the name the game shows, in quotes and in any case, besides its id:
  `SELECT 32 "Oak Planks"`, `CRAFT 8 "Piston"`, `LOCK 64 "Iron Ingot"`. The name is looked for in what the network
  holds first and then among every item, so a CRAFT can name something the network has none of yet; only the whole
  name counts.
- IQL: two new tables. `QUERY local` lists what the computer running the statement holds in its own
  storage, where a SELECT brings things, and `QUERY locks` what is locked on the network; both take WHERE, ORDER BY
  and LIMIT, and the Management Studio's explorer lists them.
- IQL: CANCEL calls off Operations in flight, as the interactor's cancel does: `CANCEL <id>` with the id
  QUERY operations shows, or `CANCEL * WHERE ...` for every one in flight the WHERE keeps, by the operations table's
  columns. Scripts and jobs can run it, so a job can clear Operations that are stuck.

### Changed
- Manuals: the Daemon Handbook draws FreeBSD's loader, its boot lines, its installer and GNOME on it,
  System V's installer and CDE, and Quince's installer, desktop and crash pages; the Frames Resource Kit draws the
  desktop of each edition, the setups of XP, 10 and 11, XP's stop error, the MC-DOS prompt and the Command Prompt;
  the Linux Desk Reference draws the installers of Ubuntu, Debian, Fedora and Mint, Ubuntu's boot lines, and GNOME,
  KDE Plasma, Cinnamon and CDE; Linux by Hand draws GRUB on Arch and on Gentoo; Learning IQL draws the IQL Server
  Management Studio, the Book of Sigma Virtual Studio, and the Programmer's Survival Guide shows the Crusher, the
  Induction Furnace, the Injection Moulder and the Vintage Lithography Station built; the Guide to Operations draws
  the firmware of each era, the self-test and GRUB on its starting pages, each game in its window, the Network
  Manager's Wireless tab and BorderLink's window, and shows in a scene the Crafting Computer, the Russet 128K, the
  printer, the scanner, the speaker, the drives, the Extended CD Drive, the Vinyl RW Drive, the Server Router, the HBW
  Interface, the four access points, the Personal Computers and the UPSes of every era, the Electronics Workbenches,
  the two job sites, the Mining Computers, the ASICs and the 3D printers, and each of the twenty abandoned buildings
  as the game lays it.
- Manuals: every table is brought in by the words before it. A table that came straight after another, as
  the Book of Sigma's error codes did eleven in a row, now has a sentence of its own saying what it holds, and stays
  right after it; a table that moves on to the next page is named by its number in the text it leaves behind, so you
  know where to look.
- Solitaire comes with the Legacy's desktops, not the Vintage's.
- Abandoned buildings: each is of any of the eras it may be of, each as likely, wherever it stands; the
  distance from the spawn no longer picks the era, so the Vintage's parts a survival game starts from and the
  Advanced's are found near the spawn and far from it alike. The settings `survival.era_distances` and
  `survival.older_era_chance` are gone.
- Σ# scripts: a script started at a prompt runs in the background and what it prints comes out at that
  terminal, and onto its glass while the terminal is closed; it printed nowhere.
- Processor load: the Task Manager, the System Monitor and the tray show how hard a machine worked over
  about the last second, not its last tick alone, so a craft or a transfer that works in bursts shows; each program's
  CPU is the instructions it ran, and the system's row the work the machine does itself, crafts, Operations and
  moving the network's items. A Crafting Computer feeding a machine, and the computer a player moves items or orders
  a craft from, work for it too. Before, each row's CPU was the machine's load shared out by memory, and nothing seemed
  to move it.
- Teracoin: the chain aims at one block every 2 minutes by default, not 10, so mining stays worth doing as
  more rigs join a world; `teracoin.target_minutes` still sets it.
- Days: they count from Day 0, as the game's calendar does, on every screen and in every file a machine
  writes: the clock, the portable devices, the wallets, the backups, the Craft Planner, the mining panel, the
  messenger, the boot splash, `date`, `msgsvc` and the ports snapshot, which turns its day at dawn like the calendar.
- Σ# Watches: a Watch set at a total exactly on its threshold fires when the total crosses it: a
  WatchBelow of 8 on a network holding 8 fires when one is taken out, a WatchAbove of 8 when one more comes in. A
  Watch fires once a crossing, and is armed again when the total goes back.
- Craft plans: what a craft makes on the way reads "Crafted first: 1 Osmium Dust from 200 Oxygen", in the
  window's own ink; only what nothing can make is in red.
- Buses: the stock condition's editor gives the item its whole line and puts the count's steppers under
  it, Shift stepping by 16; an item held on the cursor and clicked onto the field writes its name there, and the
  field's text takes the theme's colour. A stock condition with no item, or with an item that does not exist, is
  refused with why, and the editor stays open. The Fill First hint and the chest notes say what they do in fewer
  words, and "holds" moved into the line's tooltip.
- Network Bridge: placed against one of the network's cables, it turns its data port to that cable.
- Desktop: the tray's memory meter says "RAM and swap", which is what it counts.
- Systems: screenfetch, uname and the boot lines read the machine as it is: its RAM in megabytes, its
  system disk in megabytes of its era, the kernel each distribution builds (6.11.5 on Gentoo and Arch), the uptime
  since the system last started, and `root@` on the BSDs. The FreeBSD boot lines mount the root from
  `zfs:zroot/ROOT/default` on a ZFS install, and the OpenBSD boot loader names the machine's own architecture, as
  its installer does.
- Task Manager: a program built to an `.exe` that gives itself no name is listed by its file's name.
- Packages: `sgpack init` takes the program to run (`sgpack init Restock bin\Release\Restock.exe`) and, in
  a project that has a manifest, puts that program in place of the one it named; the Virtual Studio's Package builds
  the startup project, then packs what the build made.
- Player systems: a system built in parts says which medium it wrote, as a whole one does, and signs
  itself with the computer's name when the project names no author.
- Network Interactor: one type reads "1 type", and the Local tab says "on this computer"; the status bars
  and the cards cut what does not fit, and a federated network's caption drops "(FEDERATED)" when there is no room.
- Servers: a server's name is the one its console was given, on the KVM and in the Cluster Manager alike.
  The Cluster Manager counts the servers in their seats, and its banner says how many jobs were skipped, and why.
- Drives: a memory stick or a disc reader keeps its drive letter when another disk is added after it.
- ASIC: set to a pool with no network, it waits for one rather than mining alone.
- Miner: in front of a terminal it takes only its own keys, Q and Ctrl+C, and the line under it stays
  clear.
- Achievements: Built from Ports is earned from any BSD's ports tree, and Professional Larper's page lists
  the thirteen systems it asks for.

### Fixed
- Abandoned buildings: the books of the systems and the languages turn up in the chests of a library, a
  university lab, a Midsoft office and a software house office, as the manuals said they did; none ever had. Any of
  the nine may be there, the three new ones among them.
- BorderLink: its window on a monitor in the world asked the gateway for its state every second, which
  the server refused and wrote a warning about each time; a monitor's face now asks nothing, as the other programs'
  windows there do.
- Monitors: a monitor in the world kept an old picture of its computer's console while nobody had the
  console open; what a tool, a program or a setup prints now reaches the glass whenever a player is near enough to
  see it.
- Mining Computer: its background mining was lost when the world was saved right after it started.
- Crafting: the craft popup, the Craft Planner and the Crafting tab now count what the networks this one
  is federated with hold for its orders, and list what they make for it and what AE2 or Refined Storage joined to it
  can craft; the Craft buttons have it made there, as a typed CRAFT does. Before, such a craft showed every ingredient
  missing.
- Machine jobs: a job that stopped for want of an input the network had none of said the machine "stopped
  taking anything"; it now names the input, a gas included. A machine of any mod with no power, such as an unpowered
  Mekanism infuser, is named as having no power, and the craft it served says so.
- Crafting: a craft's steps in the Operations view were numbered by their place in the list while its
  failure counted them another way, and the last one did not fit; they are numbered as the failure counts them, what
  comes from federated networks first, the failed step is kept in sight, and a list too long to fit says how many more
  there are.
- Pattern Studio: a recipe sent from another mod's page no longer adds the machines and tanks that page
  lists as an input kept in the machine, and it starts a new draft, without the name and note of the last one.
- Liquids and gases: they have their pictures in the craft popup and in the Crafting Interface's inputs,
  and a pale gas such as oxygen is drawn with a dark rim, so it shows on a light window.
- Workshop: a shift-click on a slot moves its stack to the inventory, and on the crafting result crafts
  all it can.
- Recipe viewers: their keys for recipes and uses work over the items of the Pattern Studio and the Craft
  Planner, and over any item a desktop window shows while its search box has the keyboard.
- Terminals: a long tool run from a desktop terminal, such as `make install clean`, came back to a prompt
  at home; it comes back in the folder the window stands in, and is found again there after a load.
- IQL: a name in quotes after FROM or TO keeps its spaces, so a DELETE to a bus named "Ore Chest" exports;
  a comparison such as `qty > 100` is no longer taken as a redirection; a DELETE's record names the bus it went to; a
  CRAFT reports its operation's number; an error in a script points at the line it is on.
- Federation: a federated operation is named by the item it moves.
- Virtual Studio: a program run under the debugger waits for the line it reads instead of being stopped;
  Implement interface works on a class that inherits an abstract method, and the folder survey looks for `.sg` files;
  the error list cuts long lines with an ellipsis; the Debug button lost an arrow that opened nothing.
- Player systems: the keyboard went to nothing when the front program ended; it goes back to the system,
  and the template's shell says so when it exits.
- Unix shells: `cd` and `ls` name a folder that is not there in Unix words, never the DOS prompt's, and
  `ls` of one printed nothing. `mount` refuses an option run into its path for a missing space. The file managers show
  Unix paths in their details panel.
- Installers: OpenBSD's named a 64-bit machine IA-32; bsdinstall's ZFS Configuration page, with one disk,
  says a mirror needs a second one, and an Auto (ZFS) install puts its swap before the pool, as FreeBSD's does: the
  EFI partition on p1, swap on p2, the pool on p3.
- Gentoo by hand: the installed system listed two `etc` folders, and its `grub.cfg` opened empty; the
  filesystem table, the build options and the boot menu the player wrote now land where the system keeps them. The
  reboot waits a moment so "Rebooting into the new system" is read, said once and with no prompt under it while the
  machine closes down, and a refused reboot shows the `/etc/fstab` lines it read. A folder the system lays out, such
  as `lib64`, refuses a change in its own words, not the installer's.
- Solitaire and Snake: their windows opened smaller than what they draw, by the frame and the title bar,
  so Solitaire's seventh column and the edge of Snake's arena were cut off.
- Terminals: what a statement takes from the player's inventory or hands to it shows on the hotbar under
  the glass at once, not only once the terminal is closed.
- Arch and Gentoo live media: booted on a machine whose disk still held another system, the session
  answered as that system (`ksh: du: not found` over an OpenBSD disk); it now answers as the Linux it is.
- FreeBSD: `service -l` lists every rc.d script and `service -e` those that start, cron and sshd as the
  installer turned them on.
- Boot screens: a kernel's line longer than the glass goes on in the next row instead of being cut, a log
  longer than the glass scrolls, and a system with a desktop shows its last lines before the desktop's loading screen.
  OpenBSD's log reaches its daemons and its date.
- OpenBSD: `syspatch`'s progress bars fit the terminal. A listing row that left one column spare ran one
  character past the terminal's edge.
- Network Manager: the Wireless tab's name and password fields took nothing typed.
- 3D Printer: it said "1 items".
- Files: a file opened from a reader was shown under another path when two discs were alike, and a file
  dropped on a reader in the Files app was not copied.
- Manuals: the IQL engine runs on a Mainframe; the operations log keeps 256 entries; KEEP 0 on an Export
  bus; the mining scenes and tables name cards their power supplies can run; the Gentoo GRUB entry is named Gentoo;
  bsdinstall's Auto (ZFS) and its ZFS Configuration page; the Σ editors include Emacs; a system can be built in parts.

## [0.6.6a] - 2026-12-08

Codename: Carbon.

### Added
- The Programmer's Survival Guide: a pocket field guide from Blockwright Press, olive with a safety-orange
  band, that takes a survival world from the first ore to the first computer, in order: the energy from another mod's
  generators, where each ore lies and how much of it, the bench and the first machine, metals and chemistry, silicon
  and chips, moulds, the parts of a Vintage computer, assembling it, its firmware and its first system, what can be
  found in abandoned buildings or bought from villagers, and what to do when something does not work. It is in the
  game only without J's Industrial: there every player is handed it with the Technical Reference on their first join,
  it sits among the programs of the creative tab, a computer's help lists it, and the Large Scale Printer prints it.
- The Vintage without a computer: the Injection Moulder cuts the Vintage's moulds, jigs and dies by itself,
  from its new Pantograph tab, and the Vintage Lithography Station writes the Vintage's masks by itself, from its new
  Masks tab, each picking the tool or the mask from a list, with a blank in its slot; the tab's LCD counts the work
  down, and says Refused, with why under the mouse, when it cannot. A later era's moulds and masks are still cut and
  written from a linked computer. Before, a Vintage mould needed a running computer, and the first computer needed
  moulds.

### Changed
- Recipes: the Peripheral Port takes four copper wires instead of a Vintage peripheral cable, and the
  Display Line's Test Stand two copper coils and two glass instead of a tube screen, since the cable's jacket and the
  tube screen were made by the very machines these blocks are part of.
- Wireless access points of every era draw no energy for now: each takes only its data line, its power lamp
  always lit, and its tooltip and the Network Manager no longer give a draw. An energy cable no longer links to one,
  nor holds a fixed one on its own.

## [0.6.5a] - 2026-12-08

Codename: Carbon.

## [0.6.4a] - 2026-12-07

Codename: Carbon.

### Added
- The Tech Larper Manual: a book of mining Teracoin, a glossy black paperback from Blockwright Press. It
  walks a player from an empty wallet to a rig that mines for their own pool: the wallet and its address, the miner at
  a computer's prompt, building a Mining Computer card by card, the ASICs, setting up a Mining Pool and reading the
  Mining Panel, and what to do when any of them cannot mine. Its pictures are the blocks themselves, a rig and a rack
  running a pool, to turn and look at from every side. A computer's help prints it at the Large Scale Printer, as the
  other books, and it is on the creative tab beside them; the Guide to Operations' library has a page on it.
- Akashic Tome: every manual of the series, the Technical Reference, the Guide to
  Operations and its seven books, Plant Drawings and the Mission Handbook among them, goes into an Akashic Tome when
  crafted with it, as the tome takes other mods' books, so one tome can hold them all.

### Fixed
- Manual: the pages on mining pools say that a pool takes no fee until its owner gives the address the fee
  is paid to.
- Miner: a miner left mining at a computer's prompt goes on mining in the background when the world is
  loaded again, instead of stopping; miner stop ends it.
- Miner: run again with no address, the miner says in full that it pays the address given before, so a
  run that names none no longer reads as mining for no address at all.
- Manual: the pages on mining and on mining pools say that the computer keeps the miner's address, that a
  miner left mining goes on after the world is loaded again, and that a Mining Pool works as soon as it is installed,
  with nothing to set, its owner changing the rest in the Mining Panel.

## [0.6.3a] - 2026-12-06

Codename: Carbon.

## [0.6.2a] - 2026-12-06

Codename: Carbon.

### Fixed
- Monitors: a monitor in the world shows its machine's desktop whole again, as the open screen shows it.
  The desktop was drawn higher than the glass, so the top row of icons lost its pictures and the name on the frame
  of the open screen showed along the bottom of the glass. A desktop held on a touch monitor's glass had the same
  fault.
- Small windows: a machine starting in sight no longer shrinks the whole interface for an instant
  each time its monitor changes screen, which made it pulse, and the monitor shows each screen in its place on the
  glass. On a window too small for a computer's screen at the player's interface scale, such as a laptop's, every
  screen drawn on a monitor in the world was fitted to the window as if the player had opened it.

## [0.6.1a] - 2026-12-05

Codename: Carbon.

## [0.6.0a] - 2026-12-05 - The Cryptobro Update

Codename: Carbon.

### API
- Versions: at this release J's Core's API is at version 113, J's Computers' at
  version 23, J's Industrial's at version 1 and J's Space's at version 19. The entries below say what each version
  brought.
- Each thing where it belongs: J's Core's API stays at version 12 and J's Computers' is at version
  8. The series' model has its own package: `dev.jstech.core.network`, `operation`, `peripheral` and `tier` are now
  `dev.jstech.core.jstechseries.network`, `.operation`, `.peripheral` and `.tier`, and the client side of the series'
  look `dev.jstech.core.jstechseries.theme.client`; `IMonitorable` and `INetworkNodeCapability` go to the network's
  package, `Era` and `Eras` to the tiers', the progression axes of eras and tiers to `SeriesAxes`, and the Operations
  engine's settings to `OperationSettings`. The platform names none of it: a cable's era is any `IAxisStep`
  (`CableType.step`, `Builder.describe(TextKey, IAxisStep)`, `IAxisStep.named` and `colour`), its plugs are by the kind
  of port they enter (`CableType.plug(String)`, `IPlugged`), a mod's networks keep their own grid
  (`INetworkGrids`, `CoreGrids.keepNetworksIn`, `networkOf`, `joinedNetwork` and `assignNetwork`), and a manual's
  highlighters are found through `GuideHighlighters.findWith`. `CoreRegisterEvent` gives way to
  `RegisterOperationTypesEvent`, for kinds of Operation, and the programming languages move to J's Computers' API,
  `dev.jstech.computers.api.language` (`IProgrammingLanguage`, `ILanguageProcess`, `IMachineView`, `LanguageRegistry`,
  `ExecutionBalance`), registered through `ComputersRegisterEvent.languages()` and read through
  `JsComputersApi.languages()`. `Device.fillsFromContainers` lets a bucket fill and empty a device's block, and
  `FluidBlockItem` is the item of a block that keeps its fluid in it. The old fixed catalogue of materials,
  `ModMaterial`, `MaterialForm` and `MaterialItems`, is gone: a mod declares the forms it uses with `MaterialUses.use`.
- Multiblocks worked from their terminal, entries where they say, and big blocks apart: J's Core's
  API stays at version 12, all experimental. The block a multiblock is worked from is its terminal, where it was its
  controller: `MultiblockPattern.Builder.terminal`, `terminalBlock()`, `terminalX()`, `terminalY()`, `terminalZ()`
  and `TERMINAL_CHAR`, `IStructureTerminal`, `LevelStructures.terminalHolding`, `MultiblockPartBlockEntity.terminalPos`
  and `setTerminal`, `FormedPartBlockEntity.terminal()`, `Projectables.terminalOf` and `addTerminals`,
  `ShapePreview.terminalBlock` and `withTerminal`, and `"terminal"` in a pattern's file. A place takes entries
  (`Place.entry`, `Place.Entry`, `MultiblockPattern.Builder.entry`, `"entries"` in a file), counted under their name
  and making their place a port of their kind, and two counts may go together (`MultiblockPattern.Builder.together`,
  `MultiblockPattern.Together`, `"together"` in a file, `ShapeMatch.Wrong.APART`, `MachineStructure.NEEDS_TOGETHER`).
  A block bigger than a block, placed whole, is a big block, in the new package `dev.jstech.core.bigblock`
  (`AbstractBigBlock`, `IBigBlock`, `IBigBlockGeometry`, `BigBlockFootprint`, and `BigBlockPartBlockEntity` with its
  `originPos`), which takes the place of `AbstractMultiblockControllerBlock`, `IMultiblockBlock`,
  `IMultiblockGeometry` and `MultiblockPatternGeometry`; J's Computers' Mainframe and racks stand on it.
- Hardware and computers as registries: J's Computers' API stays at version 8, all experimental.
  `ComputersRegisterEvent` declares parts (`processor`, `graphicsCard`, `memory`, `disk`, `motherboard`,
  `powerSupply`, `expansionCard`), the kinds they are made of (`memoryGeneration`, `slotGeneration`, `formFactor`,
  `cardKind`), what an era's software ships on (`eraMedia`), computers (`computer`), servers (`server`) and machines
  (`machine`), and `JsComputersApi` the same. `RamGeneration`, `PcieGeneration`, `FormFactor`, `ExpansionCardKind` and
  `HostScope` are records open as ids where they were enums; `PlainCardSpec` is a card of a kind of a mod's own;
  `ComputerDef` and `CaseParts` say what a computer is; `RackChassis` is a record of a server's `ComputerDef`, its
  height, its cabinet and its `Look`; `SmallComputerBlock` is the block of a small computer another mod brings. The
  part item classes (`CpuItem` and the rest) are gone: a part is an item and its entry. `IOperatingSpace.era()` gives
  an `Era`.
- Cards made for their machine: J's Computers' API stays at version 8, all experimental.
  `ExpansionCardKind` is `(id, machines, refusal)`: `onlyIn(refusal, machines...)` makes a kind for its machines alone
  and `fitsIn(machine)` asks it, the plain `new ExpansionCardKind(id)` going in any computer.
  `IExpansionCardSpec.controlPorts()` is how many machines a card reads on the industrial control cable.
- The plug of a card that reads machines: J's Computers' API stays at version 8.
  `IExpansionCardSpec.controlPlug()` names the connector the industrial control cable plugs into on the card, and a
  computer with such a card is a device whose port takes the cable's plug of that kind.
- Removed: `ArchitectureSpec`, `ComputersRegisterEvent.architecture` and
  `JsComputersApi.registerArchitecture`, the former name of the instruction set registration, deprecated in 0.5.0a
  for one cycle. Register an `IsaSpec` with `ComputersRegisterEvent.isa` instead.
- Cases that seat memory by processor: J's Computers' API is at version 9. `CaseParts` gains
  `memoryPerProcessor`, how many modules each processor on the board opens, so a workstation's case counts one
  processor and four modules on a board of one socket and two and eight on a board of two; the six-number constructor
  is kept, counting the memory whatever the processors. Experimental.
- Power supplies that wear: J's Computers' API is at version 10. `PsuSpec` gains `lifeDays`, how long the
  supply lasts at full load, and `units`, two or more for a redundant one, with the earlier constructors kept and a
  supply named without a life lasting as a PowerGold; `PsuCondition`, `PsuConditions` (a supply's wear on its item),
  `PsuWear` (the wear's rule) and `PsuTexts` are new. A scripted supply's sheet takes `life_days` and `units`.
  Experimental.
- Cooling as parts: J's Computers' API is at version 11. `CoolerSpec` (a processor's cooler: its era, its
  kind, stock, tower or water, and the watts it takes away), `CaseFanSpec` (a case fan: its era, its size and its
  watts) and `CaseCooling` (what a computer's case takes away on its own and its fan seats at the rear, on the top and
  at the front) are new. `ComputersRegisterEvent.cooler` and `caseFan`, and `JsComputersApi.registerCooler` and
  `registerCaseFan`, declare other mods' items; `ComputerDef` gains its case's `cooling`, the four-part constructor
  kept for a computer cooled from outside it, which keeps no temperature. A modpack's startup script declares them with
  `JsComputers.cooler(item, {era, kind, takes_away_watts})` and `JsComputers.caseFan(item, {era, size_mm,
  takes_away_watts})`. Experimental.
- System tools under the menu: `DesktopEnvironmentDef` gains `menuOnly`, the bundled programs its menus
  list with no icon on the wallpaper, and `onWallpaper`; the six-part constructor is kept for a desktop that puts an
  icon of every program on it. Experimental.
- A kind of card that keeps chunks loaded: J's Computers' API is at version 12. `ExpansionCardKind.ANCHOR`
  is the Network Anchor Card's kind. Experimental.
- The WAN Gateway Computer: J's Computers' API is at version 13. `HostScope.WAN_GATEWAY_COMPUTER` is the
  machine, and `ExpansionCardKind.WAN_INTERFACE` the kind of the WAN Interface Cards, which go in that machine alone.
  Experimental.
- Quince's hardware: J's Computers' API is at version 14. `FormFactor` gains `drivesAScreen`, whether a
  board of that form shows a picture with no graphics card, as an all-in-one's and a server's do (`EEB`'s is true, and
  the two-part constructor makes a form whose boards do not); `MotherboardSpec.hasOwnVideo` reads it. `CpuSocketId`
  gains `DIP_64`, `POWERQ_G3`, `POWERQ_G4` and `QUINCE_Q`, the sockets of Quince's logic boards; `RackChassis`
  gains `QSERVE_LEGACY`, `QSERVE_TRANSITION`, `QSERVE_STANDARD` and `QSERVE_ADVANCED`, the qServe of each era, which
  a rack draws as `RackChassis.Look.QSERVE`. Experimental.
- Quince's processors and instruction sets: J's Computers' API is at version 15. `Isas` gains `M68K`,
  `POWERPC` and `ARM64`. `IsaTranslator` is a translator a system carries, which runs the programs built for one
  instruction set on a processor of another at a speed of its own; `IsaTranslators` holds them (`CHAMPOLLION` and
  `CHAMPOLLION_2`), and `ComputersRegisterEvent.translator` adds one. `IsaFit` says which build of a program a machine
  runs, and how fast. `OsDef` gains `isas`, a `SystemIsas` of the instruction sets it is built for and the translators
  it carries, with `withIsas`, `withTranslators`, `builtFor`, `runsOn` and `translators`; `IOsHost.runsSystem` asks a
  machine. `CpuDesign` gains `memoryItems`, the memory in a chip's package, and `heatSinkWatts`, a heat sink it
  carries on itself, with `withMemory` and `withHeatSink`, as `CpuSpec` does; `ComputerBuild.packageMemory` adds the
  memory up. Experimental.
- Wi-Fi on the board: J's Computers' API is at version 23. `FormFactor` carries `carriesWifi`, whether a
  board of it carries its Wi-Fi as an all-in-one's does, and `MotherboardSpec.hasBuiltInWifi` says whether a board's
  machine joins a Wi-Fi with no card, from the Legacy on; the forms of `FormFactor` without it carry none.
  Experimental.
- Cooling built in: J's Computers' API is at version 22. `CaseCooling` carries `builtIn`, whether its
  maker built its processors' cooling in, so none of them is ever bare; the form with four figures builds none in.
  Experimental.
- The Mining Computer: J's Computers' API is at version 21. `HostScope.MINING_COMPUTER` is the Mining
  Computer's own scope, for a program or a command that runs only on a mining rig. Experimental.
- Media in bytes: J's Computers' API is at version 20. `MediaFormat.capacityBytes()` is what a medium of
  the format holds in real bytes, a USB stick's being its model's, in place of `capacityItems()`. Experimental.
- Symbols for the directives: J's Computers' API is at version 19. `IProgrammingLanguage.CompileOptions`
  carries `defined`, the symbols a build defines for `#if` beside the instruction set and the version; the form
  without them defines none. Experimental.
- OpenBSD and Linux Mint: J's Computers' API is at version 18. `OsDef` carries the packages its installer
  lays down with the system, `withPackages`, and the name of the picture it comes up behind, `splash`. `Platform`
  gains `OPENBSD`, `PackageManagerKind` gains `PKG_ADD`, `ShellKind` gains `KSH`, and `InstallerStyle` gains `OPENBSD`
  and `MINT`. Experimental.
- Wi-Fi cards: J's Computers' API is at version 17. `ExpansionCardKind.WIFI` is the kind of the Wi-Fi
  cards, which the Personal, Crafting and Cluster Management Computers alone seat. Experimental.
- Quince's systems: J's Computers' API is at version 16. `OsDef.desktopSystem` makes a system that comes
  up at a desktop of its own, the one under its own id, with the shell its terminal opens and the manager its
  packages come through. `Platform` gains `QUINCE`, `PackageManagerKind` gains `KEG`, `PanelStyle` gains
  `QUINCE_CLASSIC` and `QUINCE_X`, and `InstallerStyle` gains `QUINCE_SYSTEM`, `QUINCE_OS_9` and `QUINCE_OS_X`.
  Experimental.

### Added
- The manuals take a player through the whole game: where each of the chain's ores lies and how it is
  refined, every chain machine drawn built with its recipes, the recipe of each era for every computer and device,
  the abandoned buildings of each era and the settings that shape them, a first computer in survival, and how to
  build, power, cool and connect each machine of a network, with what goes wrong at each. The file managers of every
  system, Virtual Studio, Virtual Studio Code, Exposure, Knot, the Task Manager, Disk Management, backups across
  tapes, the portables' apps and alerts, federation's rights and orders, and every integration with another mod have
  their pages, in English and Brazilian Portuguese.
- Σ, written in functions: the smaller language is now the language of the earliest machines, functions
  and structs at the top of a file, pointers with `&`, `*` and `->`, arrays, `typedef`, `enum`, function pointers,
  numbers written in hexadecimal, a number or an address as a condition, and `NULL`. Text is an array of `char`, as
  `char name[32]`; there is no string type. `use standard;` brings its library in, and a program starts at
  `int main(void)` or stays up with `on_init`, `on_tick` and `on_stop`. A function says it failed with what it gives
  back, and `last_error()` says why. Its own calls on text write into the characters in memory: `strcpy`, `strncpy`,
  `strcat`, `strlen`, `strstr` and `sprintf`; `fgets` reads a file's line into them, and `bus_items` writes the
  network's stock into an array of the program's own struct. `scc` builds Σ and `sgsc` builds Σ#; a `.sg` file
  written the old way, with classes, is told to become a `.sgs` file built with `sgsc`. The Book of Sigma's chapters
  on Σ, the editors' templates and `computers/docs/SIGMA.md` are written for it.
- Systems built of parts: a system a player writes can be a solution of parts, each in a folder of its
  own: `boot`, a boot sector of up to 512 bytes the machine runs first; `kernel`, from `kmain`, with memory in pages,
  a scheduler the timer's interrupt calls at the end of every slice, `save_context` and `load_context`, interrupts
  installed with `irq_install` and a table of the 24 system calls; `drivers`, which talk to the machine through its
  ports and interrupts (the screen, a keyboard sending a PC's key codes, the disk and the network); `fs`, the mod's
  `fs_fat` or one of the system's own; `init`, `shell`, `libstd` and `setup`. Each part may be written in Σ or Σ#,
  and the kernel's reach the machine with `use kernel;`. A `.osproj` file says the system's name, version, author,
  era, instruction set, memory and file system. `sigma build --os` builds it part by part, says what it made of
  each, and refuses a kernel that lacks what a machine needs to boot it: an entry, a memory manager, a scheduler,
  a timer and a keyboard handler and a system call's entry; a system call its table leaves out is a warning.
  Installed, the machine runs the boot sector and then the kernel, whose tty hands the keys typed to the program in
  front of it. Virtual Studio and Exposure start a new Σ system with every part, and the Book of Sigma has a chapter
  on it (computers/docs/design/player-systems.md).
- System images: `sigma build --os` leaves the system's image in the folder's `out`, and the files that
  install it in `out\media`: `setup.exe`, `autorun.inf`, a readme, a license, `sources\install.img` and
  `sources\setup.inf`. Easy Disc Creator's Burn an image burns an image onto the blank disc in a drive, which then
  installs the system.
- Programs built to run by name: `sigma build` makes a program the machine's system runs as it runs its
  own, `Name.exe` on the Frames and MC-DOS, `Name.app` on Quince and a bare name on Linux and the BSDs, in
  `bin\Debug`, or `bin\Release` with `--release`, beside the sources, with a `.config` that says its version, what it
  was built for and the memory it asks for. `--listing` keeps the listing too, and `-o` still writes a listing where
  it is asked to. A built program needs no runtime, starts by its name at the prompt and with a double click in the
  file manager; `sigma run` of a source needs the Sigma Runtime. With no source named, `sigma build` builds the
  program in the folder the prompt is in, or in a folder named, its `src` included, and `--start` starts it once it
  built. `sigma package` packs a built program, and its package needs no runtime either.
- Other mods' storage in Σ#: `External.AE2` and `External.RefinedStorage` reach Applied Energistics 2's
  and Refined Storage's networks through the Network Bridge nearest the machine: `MeNetwork.Nearest()` and
  `RsNetwork.Nearest()`, with `Count`, `Items`, `Craft` (a job whose `Done`, `Brought` and `Failure` are read as it
  goes), `Insert`, `Extract`, `Energy` and an ME system's `CraftingCpus`. Each namespace of `External` has a
  `Present` that says whether its mod is installed; a call into one that is not stops the program saying so. In Σ,
  `use ae2;`, `use refined;`, `use create;` and `use cc;` bring them in.
- System.UI: `Table.AddItemRow` shows an item's icon in a row's first cell, and `ToolBar` is a row of
  buttons with a picture and a word each, with `Picked` and `OnPick`. A player's desktop shows icons that start
  programs with a double click, and a button on its panel for each window.
- Virtual Studio: the Start Window keeps the recent projects between sessions, grouped by when they were
  opened. New Project offers every shape in both languages, in a list that scrolls: Console App, Script, Class
  Library, Desktop App, Service, Package, Operating System and Empty Project. Properties has pages (Application,
  Build, Memory, Debug and References) with the project's kind, output, folder, memory and icon. Build writes the
  program into `bin\Debug` or `bin\Release`, Start runs it with the memory it asks for, and Clean deletes both; a
  Package project's Build packs each project it references. An empty project offers to become a Console App.
- Exposure: a New Project wizard with a tree of every kind in both languages, a workspace of projects
  each with its `src`, `res` and `bin`, a Package Explorer with Run As, Build Project and Clean, the Problems, What
  the compiler said and Console tabs, and F11 to run.
- Virtual Studio Code: a folder opens as the workspace, and Run builds the folder's program and starts
  it. Select Language Mode, from the status bar's language or Ctrl+K M, sets the language a file is read in.
- Knot: a repository is a folder. Changes lists every file the working copy changed, by its path,
  ticked to go into one commit together; History lists the commits with the files each saved; Clone brings a
  repository from KnotHub into a folder, and a folder can be made a repository.
- File managers drawn as their systems drew them. Frames 10's File Explorer: This PC with its folders,
  the drives' tiles with their bars and the network locations, Quick access as its home, the navigation tree, the
  ribbon's tabs for each place, the address's crumbs, back and forward, search and a details pane. Frames 11's
  command bar with New, Sort, View and Filter, and Home with Gallery. Frames 7's Computer with its drives grouped,
  its command bar, Favorites and Libraries, and the details pane at the bottom. Frames XP's menu bar, toolbar,
  address bar with Go, the blue task pane, Tiles and My Computer, and System Properties with its seven tabs. Frames
  95's My Computer of big icons with the free space in its status bar. Dolphin's Places with capacity bars, its
  Information panel and split view; GNOME Files' path buttons, sidebar with volumes to eject and Other Locations;
  Nemo's menu bar, sidebar with usage bars and Computer view; CDE's File Manager with its menus, its iconic path and
  Open Floppy and Open CD-ROM; Seeker's volumes on the desktop with their whole names, scroll bars, the grow box,
  the list view's triangles and OS X's columns. This PC on the desktop opens File Explorer, and the machine's facts
  are in Settings, under System.
- Disk Management: the New Simple Volume wizard (its size, how it is formatted, and its last page);
  Shrink says the total size after; Delete and Format are greyed on a mounted partition and on the EFI one.
- Setup: the disk page of the Frames' Setup has a size box for New, and Refresh, Delete, Format and
  Extend under the list of partitions.
- Backups across tapes: a backup larger than the room left on a tape fills that room and goes on onto
  the next tape, each part marked as one of so many; a restore reads every part, and the library's tapes say "full"
  and "part 1 of 2".
- Commands: `hostname` on the Frames; `diskpart`'s `list volume`, `select volume` and `detail volume`;
  `rd /s /q`; `df -T` and `btrfs filesystem du`; `sudo`, and `lsblk` showing a stick mounted at `/media/<letter>`;
  `systemctl` with `list-units`, `status`, `start`, `stop`, `restart` and `is-active`; on OpenBSD, `ifconfig`,
  `netstat`, `disklabel`, `sysctl`, `swapctl`, `bioctl` and `pkg_add` from a disc; `datacomp status`; `tasklist`
  lists the System process and the services on the Frames. `pckmgr list` and `apt list` read what is installed with
  no network.
- The Task Manager opens with Ctrl+Shift+Esc on the Frames and from the taskbar's menu, and the tray
  shows how much memory the programs hold.
- Villagers with no job take a Programmer's Desk or a Repair Bench as their work station.
- Messenger: Everybody, the network's own name and how many people are on it, each line under its
  sender's name; Gallery says to whom a picture was sent. qOS settings show a storage bar.
- IQL: `CRAFT n PATTERN 'name'` orders what the network's pattern of that name makes, the way to ask for
  one kind of an item when its id names several (an empty server, one built, one given its firmware). The name is
  matched whatever its case; a name no pattern has, or one shared by patterns that make different things, is refused
  saying so. It works in procedures and on every network engine, and the IQL Reference in ISMS lists it.
- 67ark at the command prompt, with 7-Zip's letters: `67ark a` packs files into an archive, adding to one
  that is there, `67ark x` takes them out where the prompt stands or into a folder, leaving a file already there as it
  is, and `67ark l` lists what an archive holds.
- Knot at the command prompt, as git's: `knot push <file> -m <message>`, `knot pull <file> [revision]`,
  `knot log [file]` and `knot status`. A network with no KnotHub of its own uses one on a network it is federated
  with, in the window too: reading it needs that network's port to grant seeing, and pushing to it, sending.
- Sigma#: `OperationInfo` tells why an Operation fell short (`Cause`), the ticks it waited and ran, the
  tick it settled at and who asked for it (`By`), for a program that keeps a log of its own.
- A Mainframe keeps the last 256 settled Operations in its log, where it kept 32.
- Quince's Crafting Computers: one in the case of the Russet Pro (Transition), the Russet Pro (Standard)
  and the Russet Studio, made at the era's Electronics bench of the empty machine and its era's Crafting Card. Each
  takes only its own Quince Logic Board, the machine's board with four slots for the Crafting Cards, made of that board
  and the PCIe x16 Slots it lacks on that board's jig; like every Quince machine it has no drive bays. The Studio's takes its peripherals
  and its access line from behind, and the crafting cable on any face.
- Ruthenium ore, in veins of its own in the deepslate, as the Advanced's other metals lie: crushed in the
  Crusher and melted in the Induction Furnace, it gives the ruthenium every Advanced wafer's wiring takes, which the
  nickel ore's little by-product could not keep up with.
- The Injection Moulder: a chain machine of every era, three blocks wide, two high and two deep, that
  will mould the plastic bodies of sockets, slots and connectors, fan frames, bezels and cable jackets, each in the
  mould its job lends it. Formed, it shows its clamp closing on the mould, the screw driving the shot through the
  glowing barrel, the part cooling and the ejector pins pushing it out onto the take-off belt, and its screen draws
  the same cycle. Built of a Machine Casing, its entries, a Peripheral Port for the computer that cuts its moulds, a
  Clamp and an Injection Unit; and the Mould Blank, a block of steel of four Steel Plates at the Vintage bench, which
  its moulds are cut from. Its recipes come with the moulded bodies.
- Crafting Interfaces: the crafting cable an interface faces runs up to its plate, so the interface's own
  cable shows connected to it; it still stays apart from the network the interface is mounted on.
- A gas named on the network: a full Gas Cylinder, or any item that carries a gas of J's Core, names
  its gas in a bus's filter and on a Pattern Studio cell, as a bucket names its fluid, so an Export Bus can send that
  gas out of the network's storage.
- The chain's machines of recipes take the series' machine upgrades on their Upgrades tab, in slots of
  their era: 2 for the Vintage and for a machine that serves every era, built of Vintage parts, 3 for the Legacy and
  the Transition, 4 from the Standard. What the upgrades gain adds up and what they save multiplies. The Cooling
  Tower, the Chiller and the machines of a work of their own take none.
- Every chain machine's recipes are shown on its own face in the recipe viewers, the Crusher's byproduct chance on its counter and the Optical Polisher's fibres on its drawing tower; a bench's kinds keep their pages.
- The CDU: placed whole as the Supercomputer Rack is, the rack's own cabinet with two pumps and a plate exchanger in its bay, it stands between the racks and the Chiller, taking the racks' Hot Water back and sending them Cold Water, up to 64 mB/s for eight racks, and heating the Chiller's water a millibucket for a millibucket. Its four water ports are in its roof, its energy at its back, and it has its own screen, the names under its sight glasses kept inside their dark bank. Its item shows the CDU, in a slot, a hand and the recipe viewers.
- Liquid cooling for the datacenter: Cold Water and Hot Water go round two loops through the pipes, 1 mB a second carrying 1 kW. The Supercomputer Rack takes Cold Water at a port in its roof and gives Hot Water at another, and sheds up to 8,000 W more; its window shows a drop, blue while it gets all it asks and amber when short, its tooltip the watts and the flow. The Chiller cools the racks' water, up to 120 mB/s for 30 kW, heating the tower's; the Cooling Tower cools the Chiller's, up to 200 mB/s, evaporating plain water from its FILL inlet. Both are built of the chain's kit and parts of their own (the tower's Basin, Louvres, Fills and Fan, the Chiller's Evaporator, Condenser and Compressor), each with its own screen. Plain water piped into a COLD inlet counts as Cold Water, to fill a loop. The Guide to Operations has a page on it.
- A wafer's steps in the recipe viewers, JEI, EMI and REI alike: Lithography, Plasma Etching, Ion Implantation, Deposition and Packaging, each page the step running on its machine's own face, its loop playing, the step's items in the face's slots, its liquids in its sight glasses as fluids a viewer looks up and its gases in theirs, each glass saying on its tooltip how much the step takes. A page a mask, an era, a metal or a chip; U on a wafer in process shows the steps it goes through. The Air Separation Unit has its page too, on its face: nothing taken, as it draws the air round it, and the nitrogen, oxygen, argon and krypton a step gives in its four glasses.
- Midsoft Lithography, the program of a computer cabled to a Lithography Station from the Legacy on,
  writes the station's masks: put a Mask Blank in the station, pick the mask, and Write puts it on the blank in one
  exposure's time, half on a computer two eras newer, the mask then standing where the blank was. On MC-DOS and MC-NET
  it takes the whole screen (`litho`), the arrows and Tab picking the mask and W writing it; on the desktops it is a
  window with a tab a kind of chip and Write Mask. Both show the station: what it does, the wafer it exposes, its
  liquids and gases, the memory its computer holds for it and what is in its mask slot. A station exposing a wafer
  writes no mask, and offers only the masks its computer's era makes chips for. The recipe viewers show a Mask Writing
  page for each mask, the station, the computer and the program's installer what it needs and never uses up, and the
  Mask Blank and every mask say in their tooltips how they are made. The Guide to Operations and the
  Frames Resource Kit have its pages. The masks of the Legacy and later eras could not be made.
- The qRusset G3's flavours and the coloured qRusset's colours have their recipes: the first of each,
  empty, dyed at a crafting table with the dye of the colour, the Bondi Blue into the Blueberry, Strawberry, Lime,
  Grape and Tangerine, the blue into the green, pink, silver, yellow, orange and purple. A computer with parts inside
  is not dyed, so no dye eats its parts.
- Crushed zirconium ore refines to hafnium in the Induction Furnace, four to one dust, the use its ore
  is mined for: it was crushed and then used by nothing.
- Eras of other mods: an era another mod declares between the series' own is an era of hardware
  everywhere, its machines, its tables and its progress. Whatever a rule of the series says era by era, an era that
  says nothing takes the nearest earlier era's, as the Exa and the Singularity take the Advanced's.
- Hardware of other mods: any mod's item is a processor, a graphics card, memory, a disk, a board, a supply
  or a card because it is declared one with its sheet, and J's Computers' own four hundred parts are declared the same
  way. Its tooltip is written from the sheet, and it fits by the same rules as every other part. The generations of
  memory and of slot, the form factors and the kinds of card are open too.
- Computers of other mods: every computer is an entry saying its era, the boards its case takes, the
  machine it is and how many parts its case counts, the Personal, Crafting and Cluster Management Computers, the
  Mainframes and the servers among them. Another mod brings a small computer in the cases J's Computers ships, and a
  machine of its own, which only the programs made for it install on.
- Hardware from a modpack: KubeJS's startup scripts declare parts and their kinds, each as an object of
  its sheet's fields (`JsComputers.processor`, `memory`, `motherboard` and the rest).
- The network's event log: the Network Manager's Log tab shows, beside the Operations, what happened to
  every machine on the network, newest first, at three levels (INFO, WARN, ERROR): a machine or a server's bay
  switched on or off, two Mainframes on one network and the end of it. It filters by level, machine and period,
  prints, and exports to a text file on a disk of the Mainframe. A network keeps its last seven days, at most 2,000
  events, saved with the world.
- Other mods' machines in the network's language: `QUERY` reads the state table another mod declares,
  by its id or, when no other table shares it, its last part (`QUERY mymod:reactors WHERE temperature > 90`), a row
  for each of its machines on the network with its columns, their units in the heading, and `at`, where it stands. A
  name no table has, or one two tables share, is said rather than read as nothing. The studio's Object Explorer and
  its suggestions know those tables and their columns.
- The world's events on the network: `QUERY events` lists the world events the network sees, under way
  where it stands or coming when a machine on it is the event's instrument; the event log writes each one expected,
  under way and over; and a job can wait for one, `WHEN EVENT mymod:solar_storm COMING` (or `UNDER WAY`, `ENDED`).
- Eras reached by building: the first working computer a player assembles of an era takes them and their
  team to that era, along J's Core's axis of hardware eras that other mods can gate on, never back. When a team
  reaches an era, or one of J's Industrial's tiers, each network it owns (the team of its Mainframe's operator)
  writes it into its event log, "Era Standard reached by" the team, and a job can wait for it, `WHEN ERA standard
  REACHED` or `WHEN TIER t3 REACHED`.
- Two-socket workstations: three new EATX boards, the MF EATX Standard WS (2x LGA 2011) and the MF EATX
  Advanced WS on 2x LGA 4677 and on 2x SP5. On any two-socket EATX board, the Legacy's and the Transition's too, a
  Personal or Cluster Management Computer counts two processors and eight memory modules, and its assembly screen opens
  a second row under the first for them; a board of one socket uses the first row only. The Crafting Computer takes no
  EATX board. The two-socket boards are not drawn inside the case yet.
- A rack's heat for any mod: a Server Rack answers J's Core's thermal budget from any of its blocks, the
  heat of the machines turned on in it against what its cabinet and Cooling Units take away, and the share of their
  speed they keep while it is over.
- Computers run on energy: a running computer draws its parts' watts over its power supply's
  efficiency from the grid, J's Energy in the low voltage class or FE while J's Core lets the series take it, from any
  cable or block that gives it, J's Industrial's Industrial Controller Computers too; a rack's powered bays draw the
  same from the cabinet, each through its own supply. Without
  energy a computer does not start, and one that runs out goes dark at once, which the network's event log writes as
  an ERROR. Every assembly screen has a DRAW readout, the parts against the supply with a bar amber near the rating
  and red past it and the watts from the line in its tooltip, or NO POWER when nothing reaches it. The server setting
  `power.draw_energy` turns the draw off, for a world with no energy.
- Power supplies wear out: a supply wears while it is on, faster the nearer its rating it runs (eight times
  its full-load life up to half its rating, three times up to four fifths), and the wear stays on the supply. At full
  load a PowerBasic lasts 60 game days, a PowerGold 100, a PowerPlat 150 and a ServerPSU 250, each a little more or
  less, and a rack over its thermal budget halves its servers'. The wear is a bar under the supply in the assembly
  screens and a line in its tooltip. From 80% worn it is degraded: an amber edge on its seat, a warning at every boot
  in the voice of each firmware, a mark under Power supplies in the Device Manager, a line on the firmware's Hardware
  page and a WARN in the network's event log. At 100% it fails: the machine goes dark at once (an ERROR in the log) and
  does not start, "PSU failure", until the supply is replaced. The MF ServerPSU 3000P (Redundant) has two units that
  share the load, so one can fail and the other carries it all. The server settings `hardware.psu_failures` and
  `hardware.psu_life_multiplier` turn it off or stretch every life.
- Sudden shutdowns: a computer or a rack's server that loses its power instead of being switched off shuts
  down suddenly. A line that still brings something, only less than the machine draws, is unstable power: a system
  that is up goes down on its red page first (INTERNAL_POWER_ERROR on Frames, each Unix's own panic) and the machine is
  dark after it; a failing power supply puts up its red page too, naming the supply; a line cut altogether takes it
  with no page. What a Mainframe's Operations were carrying (a pull on its way to a player, what an INSERT had not
  written, a craft's pool, what a pipeline held between its stages) and what a Personal Computer's card was working on
  are lost, and the network's event log says how much and of what; the server setting `item_loss.power_loss` gives it
  all back instead.
- The check of the disks after a sudden shutdown: the disks a system had in use are left unclean, the mark
  riding on each disk, and the next system to start from them checks them first, as its file system needs: ScanDisk
  on Frames 95, chkdsk from Frames XP on, under the mark on Frames 10 and 11, fsck on Linux, FreeBSD and UNIX. FAT and
  UFS take a second for every 64 items in use, from 5 seconds to a minute; the journals of NTFS and ext take 2
  seconds; btrfs nothing; MC-DOS and MC-NET check nothing, as the real ones did not. A clean shutdown leaves no mark.
- The Local heading of a computer's monitor shows what it draws, its parts' watts (DRAW) and what it takes
  from the line in FE a tick (LINE), and its id across from its title, which tells it from machines of the same name.
- UPSes: the MF PowerGuard, a UPS block for every era (the 300 of the Vintage and the Legacy, 90 kJ for up
  to 300 W; the 500, 240 kJ and 500 W; the 800, 480 kJ and 800 W; the 1500, 1.35 MJ and 1,500 W). The energy cable
  plugs into its back or either side, and every computer standing against it draws from it. While the line brings
  what they draw it feeds them and charges on top, an empty battery full in ten game minutes; when the line goes or
  falls short, the battery carries them and its amber lamp lights; above what it carries it is in bypass, its green
  lamp blinking, and protects nothing. A line one class too high, or a surge, does not get through it: it carries the
  computers on its battery instead. A look at it says how it stands, and how long its battery lasts.
- The Rack UPS carries its rack: every one holds 2.7 MJ and carries 3 kW, and the new UPS Battery
  Expansion, one for every era, adds 2.7 MJ each. It charges on top of what the rack draws and carries the bays when
  the line goes; above 3 kW a UPS is in bypass.
- A system knows its UPS: the battery stands in the notification area, green on the line, amber on the
  battery, red near the end or in bypass, its charge in the tip. As the line goes, Frames raises "On battery" from
  the battery with its charge, how long it lasts and that it shuts down at 10%; Plasma raises Power Management's
  notice with its bar; the other desktops their notice with the charge under it; MC-DOS and MC-NET print the UPS's two
  lines, and a Unix at its console gets the UPS daemon's broadcast. At 10% of the battery every system shuts itself
  down cleanly, so nothing is lost and no disk is checked, and the network's event log says so as a WARN; no machine
  stays up on so low a battery. In an outage a machine switched on starts on the battery, as it would on the line.
- The PDU, one for every era: it measures what every bay of its rack draws and lays their power open to
  the network. `QUERY power` lists every server of a rack with a PDU, the rack unit it tops, its watts and whether it
  is on; `UPDATE power SET on = no WHERE server = 'VAULT-01'` switches bays off, or on with `yes`, from a prompt or
  a job, as their PWR switches would, and says how many did not start for want of energy.
- The Drive Shelf (2U, Standard): ten drive bays that join those of the server mounted right above it,
  its storage and its array; with no server right above it, it does nothing, and says so.
- The rack's screen shows its own units: a click on any of them picks it for the card. The Rack UPS
  shows its charge on its readout, and its card where the power comes from, the charge, what it holds, the load, how
  long it lasts and when it shuts down; a battery expansion lights its cells; the PDU lights an outlet for each unit
  drawing and shows the rack's draw, its card each unit's; the Drive Shelf's badge points at the server it extends,
  and its card counts its bays and drives. The header says ON BATTERY or BYPASS.
- The guide's list of the network's tables and their columns has the `events` and `power` tables.
- Temperature: every computer has a heat budget, what its case takes away on its own (60 W for the
  Vintage's minitower up to 300 W for the High Performance) and what the cooler over each processor and its case fans
  add, and its parts' watts heat it against it. Its temperature is its surroundings' plus 60 °C times the heat over
  the budget, the surroundings from its biome (about 20 °C in the plains, 38 °C in the desert, 8 °C in the snow, and
  10 °C more in the Nether), and it gets there over about half a minute. Up to 80 °C it runs at full speed; to 90 °C
  it loses a little, as a processor that stops holding its boost; at 90 °C it throttles, slowing its capacity and its
  programs' credits just enough to hold there, down to a quarter; at 100 °C, when not even a quarter holds the heat,
  it trips: it goes dark at once, its disks are checked at the next start, the network's event log writes the trip
  as an ERROR, and it does not start again until it has cooled below 60 °C. A computer slowed by heat wears its power
  supply twice as fast. The server settings `temperature.ambient_base`, `biome_factor`, `nether_extra` and
  `restart_below_c` set the surroundings and the restart.
- Coolers and case fans, the parts that cool: each era's stock cooler (a bare heat sink in the Vintage, 20
  W, to the Advanced's with its lit ring, 200 W), the Standard and Advanced tower coolers (250 and 300 W), the MF
  AquaLoop 240 and 360 water coolers (300 W Standard, 400 W Advanced) and each era's case fan (80 to 120 mm, 20 to 60
  W). A cooler or fan of the case's era or an older one fits. A water cooler takes its processor's cooler seat and two
  fan seats for its radiator, the two on top when the case has them, else the two at the front, and brings its
  radiator's own fans. Each is drawn inside the case by its own model: the cooler on its processor, the fans on the
  case's seats and the radiator under the roof or behind the front, lit with the light of an Aesthetic case.
- The assembly window's COOLING face: tabs under the lamps turn the window between the board and the
  cooling, which shows the case's fan seats where they are and a cooler seat over each processor, the radiator lying
  on the seats it takes; the tab's lamp lights while the machine lacks cooling. TEMP, HEAT, BUDGET, AMBIENT and CLOCK
  read how it stands, and the state reads THROTTLED while it holds 90 °C.
- The temperature where a player looks: the TEMP tile of the terminal's Local tab, the processor's
  temperature and the case fans that turn on the firmware's hardware page, and the Device Manager's Batteries (the
  UPS's) and Cooling (the coolers, the case fans that turn of the seats, and how hot the processors and the graphics
  cards run). After a trip the next self-test warns of it in its firmware's voice, and the boot goes on.
- The Mainframe's cabinet takes 1,500 W away on its own, and a cooler over each socket adds to it.
- Every computer's heat for any mod: a computer that keeps a temperature answers J's Core's thermal
  budget, its parts' watts, its budget, its temperature in kelvin and the share of its clock its heat leaves it.
- The Vent Panel, one for every era: a perforated 1U blank that adds 500 W to its rack's heat budget,
  drawn in the colour of the rack it is mounted in, with a card on the rack's screen as the Cooling Unit's.
- The Mainframe draws what is in it, as a Personal Computer does: each part by its own model, the board
  standing on the back of the card bay facing the front, on it the processors with the cooler over each, the memory
  and the cards; the supply in its niche on the floor of the disk bay, and each disk in a sled with a handle and the
  lamp that says it carries a system. The nine MTX boards have models of their own (four sockets, eight memory slots
  as long as their era's modules, six expansion slots and their connectors). No cables are drawn inside.
- Storage corruption: a network conflict corrupts a tenth of what both networks store, and a thermal trip
  may corrupt the disks of the computer that shut down (a chance of 25% for each disk, 5% of it). Corrupted items
  leave the network's index and wait for the Defrag, still taking their room; corruption can also hit a system's own
  files, and a system missing the file that starts it does not start. Over half corrupted, bad sectors take the
  capacity it goes over half by; over nine tenths, the disk dies with all it held, and formatting does not bring it
  back. The private part of a Personal Computer is never touched.
- The Defrag, on every system: DEFRAG on MC-DOS and MC-NET, its map of clusters in sixteen colours; the
  Disk Defragmenter of Frames 95 (its grid of blocks), XP (its volumes and two bars) and 7 (its schedule and the state
  of each disk), and Optimize Drives on 10 and 11, from the Start menu; and `fsck` on Linux, FreeBSD and UNIX. A pass
  tries every corrupted item once (a hard disk gives back 95%, an SSD and an NVMe disk less as the damage grows),
  mends a quarter of the bad sectors left, takes 3 minutes on a hard disk, 1 on an SSD and 30 seconds on NVMe, and
  doubles that disk's wait for the network while it runs. It can be paused and stopped; Frames 7, 10 and 11 run it once
  a week on a disk that needs it. Corrupted items are drawn in yellow and bad sectors in black, and each says what it
  gave back and lost; the network's log says so too.
- This PC and the Storage Insights show corruption: the corrupted share of a disk in red on its bar, what
  bad sectors took hatched at its end, and a dead disk crossed out, "This disk has failed".
- Every state of matter is data: gases, plasmas, supercritical fluids, slurries and exotic matter of J's
  Core are stored, indexed, moved by buses and requested like items and liquids, each weighing as a liquid does, from
  J's Core's own stores and a chemical mod's tanks alike; Mekanism's hydrogen, oxygen, chlorine, hydrogen chloride,
  deuterium and tritium are J's Core's gases. The Network Interactor draws each with a swatch of its own (a gas a translucent cloud, a plasma
  glowing from its centre, a supercritical fluid half liquid and half gas, a slurry grainy, exotic matter changing
  colour), names its kind, and its category filter lists Liquids, Gases, Plasmas, Supercritical, Slurries and Exotic
  matter, with Chemicals for what has no state.
- Subframes: a Mainframe's network engine plays orchestrator or Subframe, ticked on the Network Manager's
  Services tab or typed at its prompt, `iqlengine role subframe`. A Subframe counts for no network conflict, keeps no
  index and runs no Operations; it lends the orchestrator its share of capacity and its graphics cards' queues when
  both run the same engine, and is a reserve when it runs another. When the orchestrator falls and nobody runs the
  network for 60 ticks, a Mainframe in failover takes it over first, then a Subframe running the same engine, then one
  running another, the lowest-placed first; the network's engine becomes the new orchestrator's, and the event log
  says who stopped answering, who took the network over, which engine runs now and how many Operations were
  discarded. The Services tab shows the role with its two boxes, every Subframe with what it lends ("lends 1,382 it/t
  and 2 queues", or "takes no work: a reserve"), and who takes the network over should the orchestrator fall.
- The WAN Gateway Computer, one for each era from the Vintage to the Advanced: a computer of a 4x2x2
  cabinet, a block wider than the Mainframe's, at either end of a long-distance line. It takes the Mainframe's
  hardware and runs a system, joins its own network through the backbone as a Personal Computer does, and has four
  ports for the long-distance line on its back, one in the middle of each lower block, each taking the line of the
  gateway's era and the older ones. Its WAN Interface Cards, only for it and four at most, work its ports in turn:
  the Modem Card (Vintage, Telephone Line, 1 it/t), the T1 Card (Legacy, Leased Line, 8 it/t), the T3 Card
  (Transition, T3 Line, 24 it/t), the VLDC Card (Standard, VLDC, 64 it/t) and the Optical Transport Card (Advanced,
  Dark Fibre, 256 it/t), each taking its era's line and the older ones. A line is up while the gateway runs with a
  cable its card takes in the port. The cabinet shows a line module for each card, a green lamp for a line up and a
  red one for a line down, and a blank where no card is; its assembly screen, the Mainframe's without the operations,
  shows how many lines are up ("2 / 3 UP") and a lamp for each port.
- Two places over a long-distance line. With a Mainframe on one side only, an up line extends that network
  over the other place, whose computers, racks and cables join it as if one cable ran between them; with a Mainframe on
  each side, the two networks federate and stay two, each with its own storage, index and Operations, and a Mainframe
  put across an extension makes a federation, never a network conflict. Each port says what the network at its far end
  may do here: see this network's items, take items, send items, craft here, fill its orders from this network's
  stock, have things crafted here for its orders and keep here what finds no room on its own (a new port lets it see
  and nothing more), and whether it relays for the networks behind it, up to three lines away. A line coming up, with what it
  does, and going down are lines in the network's log, and the first federation earns Information Superhighway.
- Nouvell BorderLink, the WAN Gateway Computer's service, a version for each era (1.0, 2.1, 3.8, 4.6 and
  5.2): without it a gateway's lines stay down. On the Frames desktops it is a window with the four ports (the line,
  the gateway at the far end, the mode and whether it is up), and under them the port picked, with what the far side
  may do here, its relay and whether it is on, set with OK, Cancel and Apply; on MC-NET it is its own operating space,
  with Ports, Log (the gateway's own lines of the network's log) and Console; at the prompt, `borderlink` lists the
  ports, shows one (`borderlink port 2`), sets its switches (`borderlink port 2 relay on`) and shows the log.
- The Network Interactor's Federated tab, after Network, and MC-NET's Federated heading: a network this one
  is federated with, in a view of its own, with its card (over which port and line, at what speed, what this network
  may do there, its item types, servers and craftable items, and what crosses to it now). From it, Request takes items
  into this computer, Craft there has it craft something that stays there, and a stack dropped on its grid is sent to
  it. A picker on its toolbar shows one network or all of them together: their grid sums what each lets be seen, an
  item's card says how much of it each network holds, and a take draws on them in the order of the ports, port 1
  first. Each crosses the line as an Operation that runs on both networks: the line holds what is on its way at the
  speed of the slowest line on the way, it waits while the far side is not loaded, a line going down interrupts it,
  losing what is on the line (or sending it back where it came from, with `item_loss.network_split` off), and
  cancelling it cancels the far half too.
- Orders and federated networks: an order its own network is short for fills what it lacks from the stock
  of the networks that let it fill its orders there, in the order of the ports, and has what none holds made on one
  that crafts for its orders, then fetched; it starts at once and waits for what comes in, each fetch and far craft a
  line of its own under it, and fails with the reason when a network drops out. What a network has no room for, when
  none of its storage has any left, is kept on the first network that lets it keep its overflow there. They run as
  the Operations FETCH and STORE, and `borderlink port 2 fill on`, `craftfor` and `store` set the new rights. A
  CRAFT typed at a prompt or written in IQL of something nothing on the network makes is made on the first federated
  network that crafts for its orders and makes it, and brought over as it is made.
- The advancement Information Superhighway, a goal: join two networks through their WAN Gateways.
- Quince, the third maker of computers, and its twenty computers from the Vintage to the Advanced. The
  Russet 128K, the qRusset G3 in six flavours, the white qRusset of the Transition, the thin one of the Standard and
  the Advanced qRusset in seven colours are all-in-ones: their glass shows what the machine shows, as a monitor's
  does, a click on it sits the player down at the machine, and their sound comes from their own case. The Russet
  Power G4 and the Russet Pro of the Transition and of the Standard are towers whose left side comes off to show the
  parts inside, with their own fans turning while they run; the Russet Studio is a small box that drives a monitor.
  The all-in-ones and the Studio take their cables only from behind, where each line plugged in shows its socket on
  the back and its cord into the machine, and have their power button behind them; a tower's is on its front.
- Quince's hardware is closed: each of its machines takes only its own logic board, one of sixteen (one
  for each machine, for the qServe of each era and for the Quince Mainframe of each era), and no other board goes in
  it; the memory, the disks and the cards are the common ones. The Russet Pros' Quince Heat Sinks sit on the processor
  where a PC's cooler does.
- The qServe, Quince's 1U server for the ordinary racks, one for each era from the Legacy with its case,
  drawn in the rack with its era's face; and the Quince Mainframe of the Transition, the Standard and the Advanced, the
  Mainframe's cabinet in Quince's aluminium, which takes Quince's logic board for it.
- Quince's firmware. A machine of Quince's starts with its own picture: the Happy Quince of the Russet
  128K's ROM and of Open Firmware, EFI's fruit with its spinner on the Transition's grey and with its bar on the
  Standard's black, and the Quince chip's on the Advanced. Switched on while sneaking, it opens its start-up choices,
  as holding the key did, and waits there: Open Firmware's prompt on the Legacy (`quince-boot` goes on, `shut-down`
  switches it off), the Startup Manager on the Transition and the Standard, with the volumes it can start from, and
  the Startup Options on the Advanced, whose Options open its setup. Switched on with parts that make no computer, it
  shows the Sad Quince and what is wrong, where any other machine only beeps.
- Quince's processors: the Motoroller 68000 of the Russet 128K, the PowerQ G3 and the PowerQ G4 (the
  whole module, its heat sink on it, which cools it with no cooler over it) of the Legacy's machines and the qServe,
  and the Quince Q1, Q2 and Q3 of the
  Advanced, which carry their graphics and their memory in the package, 8, 16 and 24 GB: a machine runs on one with no
  memory module, the memory shared with the graphics, and the boards keep their memory slots besides. Each goes on
  Quince's logic boards alone; the Transition's and the Standard's boards take the Integra processors of their era.
- Quince's instruction sets, the 68k, the PowerPC and the ARM64, each running only the programs built
  for it. `sigma build` builds a program for the instruction sets named after `--isa`, and with several makes a
  universal build, the listing for each one after another in one file, every machine running the one for its own
  processor. A system can carry translators that run another set's programs more slowly: Champollion runs PowerPC
  programs on x86-64 processors at half their speed, and Champollion 2 x86-64 programs on Quince's own chips at four
  fifths of it.
- A system is built for an instruction set, and a machine whose processor runs none it was built for
  neither installs nor starts it: the setup lists it "for ... processors", a cluster's installation leaves such a
  node out, and a disk carried from one maker's machine to another's shows the firmware nothing to start. The
  systems there were are built for the x86 line, as before.
- Quince's six systems: the Quince System on the Russet 128K's 68k, from three floppies its installer
  asks for one after another, each floppy saying which of the three it is; Quince OS 9 on the PowerPC; Quince OS X
  on the PowerPC and on Integra, carrying Champollion; Quince OS X Server on Integra and on Quince's own chips; and
  quinceOS on Quince's chips, whose recovery (reinstall it, First Aid on its disk, the startup disk) opens from the
  start-up screen's Options. Each comes up at a desktop of its own: the menu bar with the fruit's menu and the
  program in front, the Seeker for files, the disks and the Trash on the desktop, and from Quince OS X the Dock, in
  the looks of their days, with their own wallpapers, icons and pointers. They run on the kernels quince_classic and
  wallace (`uname` says Wallace), format their disks as HFS, HFS+, HFS+ journaled and APFS, and Disk Utility's First
  Aid prints what fsck_hfs does. Help is the Help Center, and the Help Viewer from Quince OS X, and opens on The
  Daemon Handbook, which gains a chapter on Quince's systems; the classic systems have no command line.
- Quince's desktops are drawn at 100%, the size their systems were designed at, where every other system
  keeps three quarters; the Display setting changes either.
- The Seeker as each of Quince's systems drew it, titled with the folder it is on (Quince HD at the disk's
  root, which is what a Quince system calls its startup disk until the player names it) and opening on its icons: the
  Quince System's counts the items, what is in the disk and what is free under its title, Quince OS 9's says the
  items and the room left over its list, and from Quince OS X it has back, forward and the views over a sidebar of
  the devices and the places, with the items and the room left along its foot. Like the real one it keeps the Unix
  folders, Volumes and the Desktop Folder out of sight at the disk's root.
- Quince's classic systems open each program in a block of memory of its own, as its Get Info sets it:
  of one size on the Quince System; on Quince OS 9 in its preferred size while that much is free, in what is left
  above its minimum otherwise, and not at all below it. About This Computer shows each program's block and how much
  of it is in use.
- Quince OS X and quinceOS out of memory end nothing themselves: the programs pause and Force Quit
  Applications asks which to quit, and they go on once there is room; only with nothing left to quit does the
  system go down.
- Quince's crash pages: the bomb of the classic systems, with its error's number and, on Quince OS 9,
  the program that was running, and the grey page of the later ones asking you to restart in four languages. Both
  stand until the player presses Restart or a key.
- Quince's programs: Preview, qTunes (the machine's music, the same player every music program on it
  shares), Expedition (a browser, waiting for a web the world has yet to build), the Quince Store (the programs the
  network's Mirror serves, free, from the Standard) and, on Quince OS X Server, Server Admin, which starts and stops
  the Mainframe's IQL Engine, Mirror and Automation Engine. From the Standard, `keg` installs the Mirror's programs
  at the Terminal.
- A program's source started on a computer is built for the computer's own processor, so it runs on a
  PowerPC or a 68k as it does on the x86 line.
- Wi-Fi: a Wireless Access Point for each era from the Legacy on, a network device that takes its era's
  access cable and the energy cable through one face and gives its network to the small computers with a Wi-Fi card
  within its reach (24, 32, 48 and 64 blocks) while it has its energy (10, 12, 15 and 20 W). The Legacy's blue and black
  box and the Transition's piano-black one stand on a desk with their antennas, their lamps for power and traffic, and
  a socket and cord on their back for each line plugged in, the data's in the colour of the era's access cable; the
  Standard's white saucer and the Advanced's rounded square are fixed to a ceiling or a wall on their mounting plate,
  take their cables through it, and come off with the block they are fixed to.
- The Wi-Fi cards, one for each era from the Legacy on (PCI, then PCI Express), for the Personal, Crafting
  and Cluster Management Computers alone, their antennas standing out of the computer's back. A computer with one and
  no cable joins the network through an access point that reaches it, on the Wi-Fi picked for it in its system, at the
  speed of the older of the card and the access point (4, 16, 64 and 128 items a tick), and its copies of files and
  songs go no faster. The Network
  Manager lists each access point as an ACCESS POINT node on its cable and counts them on its Hardware tab, shows a
  computer's link as Wi-Fi, in a colour and dashes of its own on the Map, and says which end sets its speed for the
  computer picked.
- The portables: twelve PDAs, smartphones and tablets with the hardware of their era (the Hightide Pocket
  and Pocket Pro, the qPhone, qPhone 5 and qPhone X, the Motoroller Landmark, the Hightide Wave, the Sunsung Nebula S10,
  the qPad Air and qPad Pro, the Sunsung Nebula Tab and Tab S7). Carried where an access point reaches you, a portable
  joins its network at the speed of the older end, and the Network Manager lists it as a PDA, SMARTPHONE or TABLET on
  Wi-Fi. In the hand it is held as the game holds an item, its screen lit; used, it is held up in the middle of the view
  over the blurred world, its own face framing its screen, which you press with the mouse.
- The portables' systems, each in the look of its years: Frames Pocket of 2002 and 2007 on the PDAs, the
  qOS of 2007, 2013 and 2017 on the qPhones and qPads, Droidix of 2009, 2014 and 2019 on the others. Each starts with
  its maker's mark, its system's start and its lock, shows the world's time and the day, keeps the network's alerts in
  its own place (a balloon and the Today, the lock and the Notification Center, the lock and the shade) with a badge on
  the Alerts icon, shows its hardware, Wi-Fi and battery in its settings, and installs its apps from its store (the
  Frames Marketplace, the Quince Store, the Droidix Store), served by the network's Mirror, all free. A swipe up from
  the foot of the glass goes home on a device with no home button, as the qPhone X; one with its button keeps the
  button for that.
- A portable runs on its battery, the bar under its icon (about two game days, a day and a half on a PDA),
  and switches off flat. A Mobile Device Charging Dock for each era from the Legacy on (the PDA's cradle, a white base,
  an aluminium stand, a wireless stand) holds a portable of its era by a right click, charges it from the energy behind
  it at its charger's watts, shows the battery filling on its screen and lights its lamp, and gives it back to an empty
  hand.
- The portables' network app, a smaller Network Interactor in each family's look: Stock, the network's
  items, searched, each opening to be requested into the portable's own storage, never straight into the inventory;
  Device, that storage, each line taken into the inventory or returned, with the Deposit of the inventory row by row or
  all at once; and Craft, what the network makes, how many, its plan and the jobs running. A portable holds its storage
  over its era's item size, less its system: 4 items on the Hightide Pocket, 112 on the qPhone 5, 1,000 on the qPad
  Pro. On Frames Pocket the left soft key requests the item picked and the Menu holds the other pages.
- The network's alerts to its portables: an item below the level a portable watches it at, an Operation that
  failed, a degraded power supply, a UPS on its battery and a network conflict, each to the portables on the network
  that take its kind. The Alerts app turns the five kinds on or off and watches up to 12 items, each with its level; a
  watched item is told once until it comes back up. A client setting, Alerts on the HUD, shows them as J's Core's
  notifications too, naming the device they came from.
- The camera, the gallery, Maps, prospecting and the Messenger on the portables. The camera takes what you
  see without the hand or the HUD, at its era's resolution (640 x 480, 1280 x 960, 4032 x 3024); the gallery keeps it in
  the portable's storage and sends it to a personal computer of the network as a PNG file in its pictures folder. Maps
  draws J's Core's map round you with the network's Mainframe, its access points and their reach; prospecting shows
  which way the veins within 64 blocks lie and how strongly, never where; the Messenger talks to the network's service.
- Whoever loses a portable loses what was on it: a portable whose item is destroyed (lava, fire, the void,
  despawning) is let go at once, and one out of every inventory and dock for 72 hours of the server running too, as the
  new `[wireless] lost_device_hours` setting says.
- PNG pictures on the computers' disks: a file naming a picture the server keeps, weighing what the
  picture does, as a song's file does.
- The chain's ores, all in the Overworld: lead, zinc, nickel, aluminium, tantalum, chromium, manganese,
  mercury and fluorspar near the surface (y 0 to 80, fluorspar down to −32 for its tuff, a vein about every 12
  chunks), cobalt, silver and lithium deeper (y −16 to 40, every 16 chunks), and zirconium, tungsten and molybdenum
  in the deepslate alone (y −64 to 0, every 24 chunks); tin keeps J's Core's veins. Each ore lies in the stone and the deepslate, the last three in the deepslate
  only and fluorspar in its five rocks, and the forms the chain takes of each metal, compound and alloy (crushed ore,
  ingots, nuggets, dust, lumps, plates, sheets, foils, wires, rods, boules, wafers, crystals, lenses) come with them,
  with the chain's liquids: mercury, the acids and solvents, photoresist, ultrapure water, liquid crystal and the
  batteries' electrolyte.
- The chain's parts: memory and controller chips, their masks and finished wafers for each era from the
  Vintage to the Advanced; the mask plate, ceramic packages, ceramic and tantalum capacitors, ferrite, inductors and
  transformers; the laser diodes of the CD, DVD and Blu-ray drives; the cold cathode lamp, the tube, LCD and LED
  screens and the self-lit panel, their lights animated; FR-2 and FR-4 laminates and each era's etched board; glass
  and optical fibre, aluminium and gold bonding wire, floppy film, the platters, the blank disc and thermal paste. Each
  is on the tab of the era it first appears in, and in the new `#jsc:chain` tag.
- The Electronics Workbench, one for each era from the Vintage to the Advanced, where the parts are
  assembled by hand: a bench makes the parts of its era and of the eras before it from the nine trays of its window,
  each ingredient in a tray of its own and in any order, with nothing else in the trays. It works as a furnace does,
  the part waiting in its tray once done, draws 40, 60, 300, 80 and 120 W from the Vintage to the Advanced through the
  socket on its back, and takes nothing through its sides. Each era's parts are a kind of recipe of their own, shown
  with the benches that make them.
- The chain's machines: thirty-one multiblocks, each built of its own blocks round the Machine Terminal.
  The Crusher, Grinder, Induction Furnace, Electrolytic Cell, Rolling Mill and Wire Drawer work ore and metals; the
  Coke Oven, Chemical Reactor and Air Separation Unit the chemistry and the gases; the Siemens Reactor, Crystal Puller
  and Wafer Saw the silicon; the Plasma Etcher, Ion Implanter, Deposition Chamber and Packaging Line the chips; the
  Laminator, Board Etcher, Ceramic Kiln, Coil Winder, Optical Polisher and Display Line the boards, parts, glass and
  screens. A Lithography Station serves the Vintage, the Legacy and the Advanced, and the ArF Lithography Station the
  Transition and the Standard, and each era has its Electronics Assembly Line. A machine is built of its casing
  (Machine, Refractory, Lined, Vacuum or Clean Room), its working blocks and its entries (the item, liquid and gas
  inlets and outlets, the Power Entry and the Peripheral Port), told apart by their connector and their band, and it
  forms as its Machine Terminal is placed, as a block beside the terminal changes, or as a player uses it. Formed, it
  is drawn whole with its own model, showing what it works on in the colours of what goes in and comes out, its
  beacon turning and its particles given off while it works; breaking its terminal gives back the Machine Terminal.
- The chain's machines at work: each works a kind of recipe of its own, its steps and its draws first
  estimates, from 0.5 kW for the Coil Winder to 10 kW for the Advanced Lithography Station, drawing J's Energy at low
  voltage through its Power Entry and only while it works; the Coke Oven burns part of its own coal and draws nothing.
  Things reach a machine through its inlets and leave through its outlets, so a hopper, a pipe, a bus or a Crafting
  Interface works it. A Lithography Station from the Legacy on works only linked by peripheral cable, on its
  Peripheral Port, to a running computer of the era before its recipe's or a later one, which runs the exposure as its
  `litho` process and holds memory for it by the era, from 2 MB to 2,048 MB; a computer two eras newer exposes in half
  the time. An Electronics Assembly Line works the bench recipes of its era and the older ones, at its era's bench's
  draw. The Guide to Operations explains them in a section of its own.
- The Prebuilder and the Preinstaller, two chain machines that make whole computers. The Prebuilder (3 by 3
  by 2, its Case Lift, Robot Arms and Parts Trays) takes one empty case, of a Personal, Crafting or Cluster Management
  Computer or a rack server, and up to sixteen parts in any order, and puts every part in its seat by the same rules
  as the assembly screen, the board first; a part that does not fit builds nothing, and it says why. Formed, it shows
  the work: the case rises on its lift with the kit in its two trays, and its two arms, each with its turret, its links
  and their hydraulics, its telescope and its suction cup or two fingers, take each part from its tray, carry it over
  the case turned as it will sit and set it on its seat through the open side; the finished computer sinks into the
  base. The Preinstaller (2 by 2 by 2, its Cradle, Console, Board Fixture and Disk Dock) writes the firmware of a
  board's era onto a computer's board, a loose board or a rack server's, and a system and its programs onto a
  computer's system disk or a loose disk, from the install media among its inputs, which it reads and never uses up,
  by the installer's rules; a job takes its step and a second more for every 100 MB it writes. Formed, it shows the
  work too: a computer comes out of its housing on the cradle and docks while its console's screen fills the firmware's
  bar and the system's, a loose board rises in the fixture under its pin head, a loose disk rises into the dock, and
  the disc in the console's window turns while a system is read off it.
- A motherboard made at an electronics bench or on an assembly line comes with no firmware on it, and its
  tooltip says so: a computer built on it powers up and turns its fans and nothing more, its assembly screen says NO
  FIRMWARE and its monitor that its board has none, until a Preinstaller writes it. Boards from the creative tab, from
  loot and from trades carry theirs. A board's tooltip names its firmware: a text BIOS, a blue BIOS or a UEFI.
- Recipes for everything the mod has: every part, computer, server, rack, peripheral, medium, cable,
  router, bus, card, cooler, UPS and rack unit is made at the Electronics Workbench of its era, or by that era's
  Electronics Assembly Line, from the chain's parts, by the rule its kind has in the design: a motherboard from its
  populated boards and its components, a processor or a graphics card from its microarchitecture's chips, a computer
  as its empty case. The Crafting Computer and the Cluster Management Computer are an empty Personal Computer of the
  same case with its era's card in it for good; a computer with parts inside is not taken. Quince's logic boards and
  machines follow the real machines. Every cable recipe gives 8. The chain's machines have theirs, from the ore to the
  chip, and the benches and the machines' blocks theirs, the mechanical ones at the Crafting Table, as do the Vent
  Panel and the Guide to Operations. No two recipes a machine or a bench runs take the same things. The raw ore of a
  metal the furnace melts (tin, lead, zinc, silver, nickel, cobalt and manganese) gives its ingot in the furnace and
  the blast furnace, as the game's raw iron does, so the machines' first step needs no machine. Each Lithography
  Station's light is made at the bench of the era before (the KrF laser at the Vintage bench, the ArF laser at the
  Legacy's, the EUV source at the Standard's), since an era's own bench takes chips only its own station makes. The
  lead-free solder balls a Packaging Line takes from the Transition on are cut from its wire at the crafting table,
  one for one.
- The chips of every microarchitecture: a processor, graphics, hashing or mobile chip of each era's
  dies, and its mask; the Vintage's Layouts, each chip's drawing cut in PVC film, from which the Vintage's
  Lithography Station writes a mask on a mask blank; the masks and finished wafers of the laser diodes and the LEDs.
  The board's components join the chain, sixty of them: the processor sockets, three of them Quince's, the memory and
  expansion slots, the drive connectors and the power connectors; and each era's populated board, its etched board
  with its controllers, its clock and its passives; and the copper coil.
- A chip is made in one pass, each step a recipe of its machine turning one of the chip's wafers into the
  next: a Lithography Station exposes a silicon wafer through the chip's mask, which stays in the station; the Plasma
  Etcher etches it, the Ion Implanter dopes it with one dust and the Deposition Chamber lays its wiring on, up to four
  metals at once through its four inlets, each step with the gases and liquids of its era. A newer era's chip takes
  more of them and draws more power in the same time. Each wafer's tooltip names the machine it goes to next, and the
  recipe viewer shows every step, so any network, another mod's too, can make a chip from its wafer. The Packaging
  Line cuts the finished wafer into its chips, eight small or four big.
- The Air Separation Unit takes in the air itself and gives nitrogen, oxygen, argon and krypton.
- OpenBSD: the Blowfish Project's system at release 7.5, from the Legacy, secure by default. It starts
  through `boot>`, which waits five seconds without a count, comes up in its kernel's own words and greets at `ksh`,
  the computer's name and a hash for its prompt. Its installer asks at the terminal, question by question: the name,
  sshd, X and xenodm, the root disk (`wd0` on IDE, `sd0` on SATA, the whole disk or the room beside what it holds)
  and the sets, `bsd.rd`, `comp` and `man` of which may be left out, keeping their room off the disk and taking
  `make`, `man` and `apropos` with them. `rcctl` switches its daemons: cron and sshd, pf, pflogd and syslogd that
  always run, xenodm, which a desktop installed waits for before the computer comes up at it, and every service
  installed, which comes switched off. Packages come with `pkg_add`, `pkg_info` and `pkg_delete`, the ports tree with
  `cvs` and `make`, and the release's two patches with `syspatch`; `pfctl` reports on its firewall, `doas` runs a
  command as another user, and `/etc` holds its `pf.conf`, `doas.conf`, `rc.conf.local` and `myname`. A panic stops
  in its debugger, `ddb>`, with `show panic`, `trace` and `ps`, until `boot reboot`. Puffy is its mark, in
  `screenfetch` and on This PC, and one picture of the sea hangs on every desktop it takes. The Daemon Handbook has a
  chapter on it.
- Linux Mint: Spearmint Linux's distribution, from the Standard, the one that comes up at its desktop,
  Cinnamon, behind its own mark and five dots, its Menu button wearing the same mark. Its medium starts a live
  session, the whole desktop off a disk in memory, which writes nothing to the computer's disks, with Install Linux
  Mint on it: a guided installer in five screens, the installation type, the divider beside another system, who you
  are, the copy and the end, which puts it on ext4 with a swap as big as the memory. Its two programs of its own are
  the Software Manager, the Mirror's programs by Mint's categories with Network and Desktops, a program put forward
  each day and the newest arrivals, with no ratings, and the Update Manager, which installs the updates ticked, a
  program at once and the desktop the next time it starts, its shield on the panel while there are any. The Linux
  Desk Reference has a chapter on it.
- Starting through the network: from the Legacy on, the firmware starts a system's installer from the
  Mirror of the network's Mainframe, with no medium in a drive. The Legacy and the Transition have Network (PXE) on
  the Boot page of the Setup, which shows the network card's agent and then the Mirror's menu in the BIOS's blue; the
  Standard and the Advanced have HTTP Boot in the Boot Manager, the Mirror's list on the firmware's own page with
  INSTALL and BACK. The menu lists only the systems the machine runs, each with its house, and Boot from the local disk
  last; with no Mirror on the network it says so and goes back to the firmware. A live medium's desktop starts the same
  way, its installer copying over the network.
- Systems that players write: an operating system written in Sigma#, a class that implements `ISystem` in
  the new namespace `System.OS`, declaring its name, version, author, era, instruction set, memory and kernel with
  `=>` and a value the compiler knows. Any computer runs it as its process 1, a server in a rack too, whose drives
  keep the network's items whatever it runs and on which another computer starts programs with
  `RemoteComputer.Start` as on any other: `OnBoot` draws its own boot page
  (`Boot.Logo`, `Line`, `Progress` and `Done`), `OnTick` and `OnInput` run it, `OnShutdown` says goodbye, and a fault
  it does not catch, `Panic.Halt` or `Program.Exit` brings the machine down on its own panic page, in its colours, with
  the error and its lines, restarting after the seconds it asked for or when the player restarts the machine. It
  stands on one of the mod's kernels or a kernel of its own, whose scheduler (none, cooperative, or preemptive in
  slices of 16 to 256 instructions, a high program getting two a round and an idle one running only when the others
  wait), file system, drivers, memory rule and shell it chooses, answering `OnSchedule` and `OnOutOfMemory` if it
  wants; with a shell of its own it writes its own text screen (`Screen`, `Input`). It starts services, processes and
  a desktop, and reads the machine's disk, memory and devices (`Processes`, `Disk`, `Memory`, `Services`, `Drivers`),
  which Sigma reaches through `Standard`. `sigma build --os` writes its installer onto a blank medium of its era,
  `sigma build --desktop` makes a desktop's package, and `sgpack --publish` puts both on the Mirror as the author's,
  marked community; the boot manager lists it by its name. The Book of Sigma has a section on it, and the guide a page.
- Desktops that players write: a class that implements `IDesktop` declares its menu's word, where its panel
  runs, the style of its window frames, its six colours, its icons, its wallpaper and its programs. It is drawn as the
  mod's desktops are, one panel with its name and the clock, the menu listing its programs, the Terminal and Settings,
  any window put away, and Shut down. A system that starts it brings it, and the package managers of the mod's systems
  install it from the Mirror by its name.
- Version 3 of Sigma and Sigma#, which `sgsc` and `scc` 3.0 build. Both languages gain `const`, labels and
  `goto` (`goto case` and `goto default` in Sigma#), INTERCAL's `comefrom`, `abstainfrom`, `reinstate`, `ignore` and
  `remember`, the directives `#if`, `#elif`, `#else`, `#endif`, `#define`, `#undef`, `#error` and `#warning` (with
  the instruction set, the era, `SIGMA_3` and a project's own `define:` lines as symbols), and pointers: `&`, `*`,
  `->`, `p[i]`, the arithmetic and comparisons of pointers, `sizeof` and the type `byte`, with raw memory taken and
  given back by `Memory.Alloc`, `AllocZeroed`, `Resize`, `Free`, `Copy`, `Fill` and `Compare`, which Sigma writes
  with C's names (`malloc`, `calloc`, `realloc`, `free`, `memcpy`, `memset`, `memcmp`). Every block knows its size:
  a read outside a live one stops a Sigma program with its system's own words, such as Segmentation fault (core
  dumped) on Linux. Sigma# alone gains, in `unsafe` methods and blocks, the pointers and `stackalloc`; `sealed`,
  static classes, `params`, local functions and `nameof`; tuples and their taking apart; extension methods; operators
  and indexers on a program's own types; and exceptions: `try`, `catch`, `finally` and `throw`, thirteen exception types
  from `Exception` to `AccessViolationException`, each with its message, file, line and trace, the halts of the
  language thrown as them, and `finally` run when a program is stopped by `sigma stop`, the Task Manager or `kill`. A
  build held to version 2 refuses all of it where it is written, a program written for version 2 compiles to the very
  listing it always did, and a listing that uses an instruction of version 3 is written in version 4 of the format.
  The Book of Sigma has a section on version 3, and its pages of errors and stops have every new code.
- The debugger: `sgsc --debug` and Virtual Studio's Debug configuration build a program with the lines a
  debugger reads, and define `DEBUG` for `#if`. Virtual Studio and Virtual Studio Code debug it with breakpoints set
  in the margin or with F9, Continue, Step Over, Step Into and Step Out on F5, F10, F11 and Shift+F11, the variables,
  watches and calls of the stopped program, and what it prints in the Output and the Debug Console, where it also
  reads its input. Virtual Studio's Diagnostic Tools show the credits it has spent, split between its calls and the
  steps, and the status bar of both turns orange while it is debugged. `sgdb`, which comes with `sgsc`, does the same
  at the terminal with gdb's commands, from `break`, `run`, `next`, `step` and `finish` to `print`, `backtrace`,
  `info locals` and `info credits`. Each step spends what running spends, a breakpoint on a line without code stops at
  the next line that has some, and a program started by a debugger belongs to it: it ends when debugging stops and is
  not saved with the world.
- Programs that hear the network: `Operations.OnSettled` calls a handler with each Operation of the network
  that settles, done or not, or once with the one whose id it is given, and `Pull`, `Push` and `Craft` answer with
  that id in `AskResult.Id`, so a program can ask for a craft and hear when it is done. `Network.OnEvent` calls a
  handler with each entry written to the network's event log, a `NetworkEvent` with its level, its machine, its text
  and its tick. Both come with version 3 of Sigma#, cost nothing to listen and are kept when the world is saved.
- The Sigma reference, the last chapter of the Guide to Operations: a page for each namespace of the
  library with every call, what it gives, what it costs and the version it came in, written from the library itself.
  `info sigma` and the Help of a desktop open it, and the Book of Sigma has a page on debugging.
- Updates on every desktop: Settings > Programs marks each program the Mirror has a newer version of,
  with "update available" and the two versions under its name and an Update button that installs it as the package
  manager's upgrade does, and says at the top how many updates there are; the Unix desktops light the row. Each
  package manager lists them with its own command and installs nothing while it does: `apt list --upgradable`,
  `dnf check-update`, `pacman -Qu`, `emerge -pvuD @world`, `pkg version -vRL=`, `pkg_add -un` and `keg outdated`.
  A package a player publishes again under its name is an update too, which every upgrade, the Update Manager and
  Settings install from the Mirror's copy, and Settings lists the packages of players with the other programs.
- Abandoned buildings: twenty kinds lie across the Overworld, each of one era, the Vintage near the
  world's spawn and the Advanced far away: a house with an old computer in its attic, an electronic waste dump, an
  overturned delivery van, a computer shop, a LAN house, a school computer room, a public library, a radio and
  television station, a telephone exchange, a university lab, a bank with a Mainframe in its vault, a Midsoft office,
  a software house office, a startup building, a game studio, a hacker's den in a basement, an electronics factory
  with six of the chain's machines, a crypto mining farm, a datacenter and a supercomputing centre. About one in five
  still works, its machines whole, their systems installed and set to come up as soon as they have energy; the rest
  are ruins, their computers open with half their parts in their seats. Their chests draw 4 to 8 things from their
  building's and era's table, the main one always with a way to a graphical system, and their frames show boxed
  programs.
- The hardware box: a carton found in the abandoned buildings, printed with its era's machine, a
  computer's parts or a graphics card; it opens once and stays open.
- The Programmer and the IT Technician: two villagers who trade in computers, at the Programmer's Desk and
  the Repair Bench, made at the Crafting Table. A villager's level is the era of what it sells; the Programmer sells
  systems and programs and buys paper, books and blank media, the IT Technician sells parts (boards with their
  firmware), network cables in eights and monitors, and buys copper, tin and the parts of older eras. Every kind of
  village may have a computer shop with both job sites and a Vintage demo computer running MC-DOS, and the recipe
  viewer shows on each installer who sells it and where it is found.
- A server sets the abandoned buildings in `jscomputers-server.toml`: the share that still work
  (`survival.working_ruin_chance`), the distances where each era begins (`survival.era_distances`) and, for each
  building, whether it is laid, how far apart and of which eras (`structures.<building>`); and whether the villagers
  take their job sites and the villages have the shop (`villagers`).
- A server can switch the mod's own chain off with `survival.own_chain` in `jscomputers-server.toml`: off,
  the recipes of the chain's machines do not load and the chain's veins are not laid in the chunks made afterwards, so
  the parts are made by J's Industrial's chain where it is installed, or found and bought only.
- A Server Router for each era from the Legacy on: each takes the data cables of its era and the earlier
  ones, wears the bank of ports of its era's backbone, and manages racks across all its sections by its era, 4 for the
  Legacy's, 8 for the Transition's, 16 for the Standard's and 32 for the Advanced's. Its window shows its era in the
  corner and its racks against that budget.
- The Network Anchor Card, one for each era's slot: while its computer runs, it keeps the chunks round it
  loaded through J's Core's chunk loading, under the name of whoever works the computer and within their quota: the
  computer's own chunk in the Vintage (5 W) and the Legacy (8 W), the 3 by 3 round it in the Transition (10 W) and the
  Standard (12 W), the 5 by 5 in the Advanced (15 W). A server in a rack takes one too, and the rack keeps the chunks
  round it. A full quota leaves out the farthest chunks and the network's log says so; the card's tooltip shows the
  area it keeps, how much of their quota its reader keeps already, and its draw. It is drawn in its slot inside the
  computer and on the assembly screen.
- A datacenter section's diagnostics: the Cluster Manager's section gains a Diagnostics tab with the last
  minute's latency (from a request entering the router to its server's answer) against the section's base, its
  throughput against the most it can move, and how many alerts stand; the last hour, minute by minute, the latency and
  the throughput each on its own scale; and the alerts standing and since when: a server's disks over 90% full (WARN)
  or 98% (ERROR), a rack over its thermal budget, the router at its rack budget, and the latency over twice the base
  while it lasts. Each alert goes into the network's event log as it is raised, and the router keeps the hour across
  restarts.
- A network conflict costs: what the discarded Operations were carrying is lost, and the log says what.
  The network splitting under an Operation (a cable pulled between the Mainframe and a server it was reading or
  writing) loses what it was carrying too. The server's `[item_loss]` settings gain `network_split`,
  `network_conflict` and `corruption`, all on by default; with one off, that situation gives everything back.
- Other mods' machines do the network's work: `RUN` asks a machine of the network for a kind of Operation
  its mod registered, `RUN mymod:accel_run ON 'Cyclotron-3fa2c1' WITH beam = 'proton', energy = 20 PRIORITY HIGH`,
  from a prompt, the studio, a job (so a job can answer a world event on another mod's machine) or a program. `ON`
  names the machine by the name a player gave it, by its block's name and short id, or by where it stands; without
  it, the able machine with the fewest such requests in flight takes it. `WITH` gives the fields the kind reads, by
  name, and a field it has not or a value it cannot read is refused, naming the field. The request waits for a queue
  by its priority, goes to the machine and lets the queue go, so a machine's long work holds none of the Mainframe's
  queues; it stays in the Processes tab, where calling it off stops the machine, and goes into the log under `RUN`,
  with its kind, the machine and what was asked, once the machine says it is done. A machine that leaves the network
  first fails it, saying so.
- Cards made for their machine: a kind of card says which machines it goes in
  (`ExpansionCardKind.onlyIn`), and every computer's slots keep its cards out but those, saying which machine the card
  is made for; the cluster cards now go in the Cluster Management Computer alone. A card that reads machines gives its
  computer ports on the industrial control cable (`IExpansionCardSpec.controlPorts`), and the computer keeps its links
  on it by itself. A small computer another mod brings can be drawn from that mod's own files (`modelsOf`), on the
  cases J's Computers ships.
- A request to a machine that will not take it: without `ON`, a request goes to a machine that takes it (a
  controller that reads the machine named), and one that names a machine that will not take it is refused with the
  machine's reason.
- A machine of the network that waits on items for an Operation it was given is brought them: once a
  second the Mainframe sends it the first item it needs that the network stores, an export the log shows, and has the
  ones the network lacks and can make crafted, so a machine laying a plan gets its blocks from the network's disks and
  its autocrafting.
- Kept conversations: whoever is at the server that runs the Messenger Service deletes the conversations
  it keeps, from the Kept conversations button its Messenger shows there or with `msgsvc` at its prompt (`list`,
  `delete N`, `delete --all`, `status`). A deleted conversation leaves every Messenger at once, without a word.
- The Data Compressor, a service of a server bay (Vaultis, Standard): its drives hold a fifth more items,
  and every read from the bay waits two ticks longer; worth it on a hard disk, a poor trade on NVMe.
- The Tape Library, a 2U rack unit of every era with ten slots for the tapes of its era and a drive that
  winds them, and the tapes: the 9-track reel (150 MB), the DLT (40 GB), the LTO-3 (400 GB), the LTO-6 (2.5 TB) and
  the LTO-9 (18 TB). On a tape an item weighs what it weighs on a disk of the tape's era, so they hold 150, 2,560,
  1,600, 10,240 and 73,728 items. Its card in the rack lists the tapes, what they hold and what the drive is doing.
- The book of losses: a network writes down every item that stops existing, with when, how many, how and
  where: what a dead disk took, what a Defrag gave up on, what a RAID 0 lost with a drive, and what a DROP destroyed.
- The Backup Service (Vaultis, Legacy), a service on a rack server, and the Backup Console, its window on
  any desktop, in four tabs: Jobs, Back up, Restore and Tapes. A job backs up the network's items, the files in every
  computer's home folder, the computers' settings, the network's .craft patterns, the IQL and Sigma# scripts with the
  Mainframe's saved views, procedures and jobs, and the computers' system images, to a Tape Library or to a file in the
  Backups folder of another server's drive that weighs what the backup weighs. It runs by hand or at an hour, every
  day or one day of the week, as an Automation Engine job. A restore gives items back through the book of losses, the
  lesser of what the backup holds and what was lost since, each loss once: what was taken out, exported or crafted
  never comes back, and a backup undoes a DROP. Files, settings, patterns and scripts are written back, and a system
  image put back fixes a corrupted system. A tape winds to the end before it writes and to the backup before it reads.
- The network's language: `BACKUP <job>` runs one of the Backup Service's jobs now, and a WHEN reads the
  world's clock, `clock = '02:00'`, and the day of the week, `weekday = 'Sunday'`.
- The Media Player, which comes with every desktop under its own name there: Media Player on Frames 95 and
  11, Frames Media Player on XP, 7 and 10, Dragon Player on KDE Plasma, Videos on GNOME, Celluloid on Cinnamon, Audio on
  CDE and the QuinceTime Player on Quince's systems, each looking like the player it is named after. It plays the
  computer's songs through the computer's own player, the one Soundfoundry plays through, and image sequences: a
  folder of pictures from Paint or a camera, shown in the order of their names at 12 a second, from 1 to 20 in its
  options. CDE's Audio shows the picture where it draws a recording's wave. With no sound card it plays no recording,
  and says so.
- In Files, a folder's menu has Play and Add to the Media Player's list, and a song or a picture opens in
  the Media Player from Open with.
- Touch monitors: the Touch Monitor (Standard) and the Advanced Touch Monitor, flat panels with their glass
  flush to the bezel and a touch mark on the chin, used where they stand. With the crosshair on the glass a right click
  taps, holding and moving drags, and holding still a second is the right button; the first touch puts the computer's
  screen on the glass, and the touches after it reach it there. A touch on a field, a document or a prompt brings up a
  typing line where the chat's is, which types into the screen as the keyboard would, Enter sending Enter and Escape
  putting it away, while the mouse still aims and the right button still touches; Frames 10 and Frames 11 also put up
  their touch keyboard on the glass, docked along the desktop's foot and floating in its middle. Touch monitors of one
  kind join into one big touch screen. Sneaking uses the block, and a click on the bezel sits down at it as before.
- Scanners, a flatbed for each era on the peripheral cable: the Pakard ScanJot, the Epsilon Perfecta 1240U,
  the Pakard ScanJot G4050, the Epsilon Perfecta V600 and the Epsilon Perfecta V39, at 8, 4, 2, 1 and 0.5 seconds a
  page. Their lid opens while they read what lies on the glass, and the item stays: a written book or a book and quill
  becomes a .book, an enchanted book a .ench, a map a .map, and a Printed Paper sheet a .txt or a .pix, in the scans
  folder of the system at the cable's other end. The .book and the .ench open in the Editor and the .map in Paint, each
  with its icon in every desktop's look; a .ench and a .map are sealed to the world that scanned them.
- A printer copies a scanned map onto an empty map in its tray, from the Print dialog, `PRINT` or `lp`.
- The Large Scale Printer, a Legacy machine 4 wide, 3 tall and 3 deep of the Paper Feeder, the Print Unit,
  the Inking Unit and the Perfect Binder, the one machine that prints books: 3 paper and 2 seconds a book, paper by
  hand, a bus or a hopper, energy through its back. A peripheral cable to its port lists it in the systems' Print
  dialog for .book and .ench files, and the help prints the systems' and languages' own books on it (Frames 95's
  Print, CDE's File > Print, Ctrl+P). Its books go into the network or a chest beside it, by a switch; a written book
  comes out as a copy, a book and quill as a book and quill, and an enchanted book with every enchantment at its level.
  The server setting `printing.enchanted_books` turns the printing of enchanted books off, and it then refuses them
  saying why.
- The Vinyl RW Drive, one for each era, and the Blank Vinyl Record. Soundfoundry records any music disc a
  jukebox plays into Music/Vinyl, in the song's own time, while the drive plays it aloud, and cuts a recording of a disc
  onto a blank vinyl, the cut being the original disc itself; its VNL button on the Legacy and Transition looks and its
  Vinyl page on the Standard and the Advanced drive it.
- Easy Disc Creator, by Roxa, a program on a CD for the Frames systems from Frames 95 on: it copies a
  floppy, a CD, a DVD, a Blu-ray disc, a USB stick or a vinyl onto a blank of the same format or a larger one, at the
  medium's write speed, reading the source first and asking for the blank when there is one drive. Install discs copy
  like any other; the disks of the network's storage and the .dat files never do.
- The Extended CD Drive, a duplicator tower two blocks tall with one reading tray and seven writing trays,
  working on its own through its screen: the Legacy's for CDs, the Transition's for DVDs and CDs, the Advanced's for
  Blu-ray discs, DVDs and CDs.
- USB sticks by model: the Vaultis Pocket 8G and 16G (USB 2.0) and 32G (USB 3.0) of the Standard, made at
  the Standard bench, and the 64G (USB-C) of the Advanced, made at the Advanced bench. The USB Flash Drive of before is
  the 32G, and every stick has a flat icon of its own in a slot; in a USB port, in the hand and on the ground each is
  drawn in three dimensions, its body and its plug in its own colours, the 64G's a slimmer USB-C.
- Power in the system monitors: the Task Manager's Power tab on Frames XP and 7 and its Power page on
  Frames 10 and 11, and the System Monitor's Power and Temperature, show what a machine's parts draw against its
  supply, what the line gives in watts and FE a tick, its processor's temperature and its surroundings', each with its
  history over the last game hour, day or 7 days, and the energy it took from the line today. A machine takes a
  reading a second and keeps a week of them.
- The Network Manager's longer statistics: the Stats tab covers the last game hour, day or 7 days, with
  the day's peak and the time it came, and a graph of the orchestration capacity used over the last 2 game hours; the
  Log's Operations view gives each Operation's time, id and who asked for it, and filters them by kind (CRAFT makes it
  the history of the crafts), by who asked and by period; Devices gives each machine's uptime in game days and hours.
- The Craft Planner's Print puts the plan on the computer's printer as a shopping list, the missing
  ingredients on grey bands; its pill says how many ingredients are missing and which, and Craft stays grey until the
  network holds them all.
- Teracoin, the world's cryptocurrency: one chain of blocks for the whole server, saved with the world, a
  block about every 10 minutes, its difficulty following the miners every 10 blocks over a floor that grows with the
  world's days, 50 TRC a block halving every 2,100 blocks, and one block in twenty bringing a rare item into the network
  storage of the machine that found it. Its numbers are in the `[teracoin]` section of `jscomputers-server.toml`, and
  an operator restarts the halving with `/jstech crypto halving reset`.
- Blockwright, the house of the Teracoin software, and its four programs from the Transition on: the
  Crypto Wallet, whose wallets are files on the computer's disk (Overview, Send, Receive with the address as a square
  of blocks, Transactions, Print and Wallets), the Blockwright miner at every prompt (`miner`, in the foreground or in
  the background, alone or for a pool), the Mining Pool, a service on a rack server that shares each block's reward by
  the work its miners gave less its owner's fee, with its card on the rack's window, and the Mining Panel, which shows
  a network's pools, their miners and blocks, and their settings at the pool's own server. A portable carries a wallet
  of its own in its Wallet app: its balance whole on its card however many coins it holds, the warning before one is
  made on as many lines as it takes, and its newest moves, which the wheel scrolls.
- The Mining Computer, a mining rig of each era from the Transition: an open frame with its mining board,
  processor, memory, one supply, one disk and up to 4, 6 or 8 graphics cards on risers. The risers go in at its
  assembly window; the cards are seated on them in the world, the rig switched off, and come out sneaking with an empty
  hand. It runs a system and the miner, reached by ssh, and mines at start when told to. The MF Mining Boards, the
  Mining Risers and the PCIe x1 Slot come with it, and the crypto mining farm's rigs are Mining Computers now, whole
  in a working farm and missing a third of their cards in a ruin.
- The ASICs, Blockwright's Forge S1 of the Standard (1,000,000 H/s at 1,400 W) and Forge A2 of the
  Advanced (10,000,000 H/s at 3,200 W): blocks made only to mine, their fans turning, their window setting the payout
  address and the pool.
- The 3D printers, the Prosa i3 MK3 of the Standard and the Rattan Lab X1 of the Advanced, which turn TRC
  into items: each prints the real item a row at a time, the Prosa sliding it into its tray and the Rattan's belt
  carrying it into its floor, paid item by item from the wallet that sent the job, the TRC paid leaving the world. Their
  window shows the item at work, the queue and the output. The Crypto Wallet's Print tab chooses the printer and the
  copies from the server's price list, and its Auto print prints one item by itself whenever the balance passes what
  the wallet keeps by its price.
- Create, from 6.0.11 on the 6.0 line: a computer rides a contraption running, as if it were not carried,
  on a bearing, a piston, a minecart or a train: its system, programs and open windows go on, it is used aboard as on
  the ground, a monitor aboard shows its screen as it moves, and a whole network aboard works through its own cables
  and power; a computer copying files or installing a system is a block Create may not move. The Mainframe, the Server
  Rack, the Mining Computer and the WAN Gateway ride whole, each of their blocks holding on to the others, and come
  down working, each part still bound to the machine however the contraption turned it. Wi-Fi reaches from where a
  contraption is, or a ship of Create Aeronautics flies, so a train or a ship talks to the ground as it passes; a
  computer aboard a ship keeps running in flight. With J's Industrial too, the industrial control cable reads Create's
  turning blocks into the `create_kinetics` table (speed, stress, capacity, overstressed, and a Rotation Speed Controller's
  target speed), and `UPDATE create_kinetics SET target_speed = ...` sets the Rotation Speed Controllers its WHERE
  keeps. On another version of Create this work stays off, with a warning in the log.
- Blocks for Create, each shown and made only with Create, from the Vintage era on. The Rotational
  Interface, a computer's peripheral with a shaft out of its face, drives its kinetic network at a speed from -256 to
  256 RPM and the capacity it is set to, or reads it; its steel panel has a tachometer, the gearbox turning, the stress
  meter, the DRIVE/READ rocker, the speed's knob and the capacity's thumbwheels. The Rotational Scanner, in line on a
  kinetic network, reads every block of it onto a scope and every machine of it into the `create_machines` table. The
  Station Monitor stands against a train station: its departure board shows the next trains, the one at the platform
  stands there with its schedule as Create's cards, its levers hold a train or send it on, and Edit opens the schedule
  in Create's editor; the `create_trains` and `create_schedule` tables read and change the same. The Portable
  Computational Interface docks as Create's Portable Storage Interface does, its connector meeting another's across up
  to two blocks: docked, the data cables at their backs join their networks in a federation, and peripheral cables
  reach across. The Logistics Uplink, with a Create Packager and a Stock Link against its item face, makes the network's
  storage stock of Create's logistics network: Create's Stock Keepers order from it, the network orders from Create
  (`create_stock`), and a craft orders from Create what it lacks, unless told not to; its window shows the way it is
  joined, what Create may see, how many of each it keeps, Create's stock with an order, and its moves.
- IQL and Sigma for the blocks for Create: `SET ROTATION 'name' DRIVE rpm [capacity]` or `READ`,
  `UPDATE create_trains SET held = yes|no` or `at_platform = no`, `UPDATE create_schedule SET what = 'station'`,
  `ORDER n 'item' FROM CREATE [VIA 'uplink']` and `SET UPLINK 'name' KEEP n`, `ORDERS TAKE|REFUSE` or
  `CRAFTS ON|OFF`; in Sigma, `rotation("name")`, `scanner("name")`, `train("name")` and `uplink("name")`, each found
  by its name among the devices of the machine's network.
- A long-distance line through two docked Portable Computational Interfaces: cables laid from WAN Gateway
  Computers' ports to the two interfaces' backs are one line while they stay docked, its length the two runs'
  together, so the gateways link as over any line, under their ports' BorderLink settings. A train that carries a
  gateway federates its network with the station's while it stands at the platform, and parts as it leaves.
- Sending what a network keeps to a network it is federated with, from IQL and Sigma: `MOVE ALL TO NETWORK
  'name'` sends everything, `MOVE ALL item TO NETWORK 'name'` all of one item and `MOVE n item TO NETWORK 'name'` that
  many, the network named by the name its players gave it or by its id, with a `PRIORITY` if wanted; in Sigma,
  `Network.SendTo(network, item, amount)` and `Network.SendAllTo(network)`. Each item goes as an Operation of its own
  that takes its items out of storage only as it starts across, never what a craft holds, and puts back what the far
  network had no room for.
- Create's logistics sees the federation: through a Logistics Uplink, Create sees what each network
  federated with the uplink's lets it see, and a Packager takes from them what each lets it take, as their BorderLink
  ports say. What it takes of a federated network crosses the line at once, an Operation of the line in both
  networks' logs; it takes from the uplink's own network first, then from the federated ones in its ports' order.
- AE2 and Refined Storage make what only they make: an order of something neither the network nor one it
  is federated with makes, in IQL or Sigma, is made on the AE2 or Refined Storage network joined to it and brought
  into its storage, an Operation of its own in the log that waits on the other mod's job. A Refined Storage task
  whose result has no room on Refined Storage's own disks for half a minute is stopped, and the order fails saying
  so, rather than wait for ever.
- AE2 and Refined Storage: the ME Computational Interface and the Refined Computational Interface, shown
  and made only with their mod, join that mod's network at their face to ours at their data port behind. Each network
  sees the other's storage as its own, takes from it and stores in it, and has made what the other makes: AE2 and
  Refined Storage ask our network for its crafts as for their own, and an order of ours that falls short asks theirs.
  In AE2 the interface takes a channel. Items and fluids cross, and so do Mekanism's chemicals, its gases among
  them, with Applied Mekanistics for AE2 or Refined Storage's Mekanism integration.
- The blocks for Create, AE2 and Refined Storage are made at the Vintage Electronics Workbench, each of
  the part of its mod it works with, an etched board and a controller chip: the Rotational Interface of an Andesite
  Casing, a Shaft and an electric motor; the Rotational Scanner of a Shaft, a Stressometer and a PVC sheet; the Station
  Monitor of a Train Casing, a Display Link and a glass lens; the Portable Computational Interface of an Andesite
  Casing, an electric motor and two copper wires; the Logistics Uplink of a Stock Link and a steel plate; and the ME
  and Refined Computational Interfaces of their mod's own interface and a steel plate. Each recipe loads only with its
  mod.
- Partitions and file systems: a disk holds a partition table, the Master Boot Record from the Vintage to
  the Transition (four partitions, the first 2 TB) or the GUID Partition Table from the Standard, and each partition
  its own file system: FAT12, FAT16, FAT32, NTFS, exFAT, ext2, ext3, ext4, XFS, btrfs, UFS or ZFS, each from its era,
  read by its systems and resized by its rules (an ext4 partition in use only grows). Every partition holding a file
  system is a volume of its own, with its drive letter, its name on Linux and its place in the network's storage.
- The disk tools: Disk Management on Frames XP to 11 (it cannot resize on XP), the KDE Partition Manager
  with its pending operations, GNOME's Disks, diskpart, MC-DOS's FDISK, UNIX's fdisk, Linux's `fdisk -l`, `lsblk`
  and one `mkfs` for each file system, FreeBSD's `gpart show`, and OpenBSD's `fdisk` and `disklabel -h`. None deletes
  or formats the partition the system runs from or a swap it swaps to, a disk changes between MBR and GPT only when
  empty, and a new table erases the disk. On the classic Quince systems, the Special menu's Erase Disk lists the
  volumes the system reads and asks before it erases the one picked, the startup disk listed and never chosen, and
  Set Startup lists the volumes with a system on them, the machine starting from the one picked the next time.
- The installers' partition step, as each real one: Frames XP's text-mode list and its format choice,
  the table of Frames 7 to 11 with New, Delete, Format and Extend, Install alongside on Ubuntu and Linux Mint with its
  divider, Debian's and Fedora's partitions under each disk, and FreeBSD's Auto (ZFS), with a mirror on a second disk,
  and Auto (UFS); MC-DOS, UNIX System V and Frames 95 take their disk. Under UEFI an installer makes the 512 MB EFI
  partition first, and on Linux, the BSDs and UNIX a swap partition as big as the memory.
- Two systems on one disk: GRUB lists every other system and the Frames Boot Manager, the Midsoft Boot
  Manager each Frames with its partition, and the F12 boot menu every system on every partition; on the Vintage the
  disk starts its active partition, set with FDISK or UNIX's fdisk.
- Snapshots on btrfs and ZFS: `btrfs subvolume snapshot`, `list`, `set-default` (the next start mounts
  the snapshot) and `delete`, `btrfs filesystem du -s`, and `zfs snapshot`, `list -t snapshot`, `rollback` (at once,
  past later snapshots only with `-r`) and `destroy`. A snapshot keeps the items and the files, weighs what changed
  since it was taken, and is saved with the world.
- ZFS mirrors: a pool on two disks repairs a damaged part from the other as it is read, the items when
  the network takes them and the system's files when the machine starts, and all of it with `zpool scrub`;
  `zpool status` shows the pool, its disks, the repairs and the last scrub, and a pool missing its second disk is
  degraded and repairs nothing.
- Swap and the page file: a computer promises its memory and its swap together, and the part of a program
  in the swap runs at a quarter of its speed on a hard disk, 60% on an SSD and 90% on NVMe. Frames' page file is one
  and a half times the memory on 95 and XP and the same from 7, weighing on the system's disk; the other systems swap
  to a partition. The Task Manager shows it (PF Usage and Commit on XP, the Memory page on 10 and 11), the System
  Monitor has a swap line, and Linux has `free`, `swapon --show` and `top`, FreeBSD `swapinfo` and
  `sysctl vm.swap_total`.
- The guide's Disks and partitions section (partitions and file systems, the disk tools, two systems on
  one disk, snapshots, ZFS mirrors, swap), and the books' pages on FDISK and diskpart and on the disks, the swap and
  the snapshots at the Unix prompts.
- 50 new advancements, 119 in all, in two new tabs and the four of before. Fab, on white concrete, follows
  the chain from the Vintage Electronics Workbench through the Siemens Reactor, the Crystal Puller, the Wafer Saw, a
  mask, the Lithography Stations of every era and the Packaging Line to a computer built by the Prebuilder and
  flashed by the Preinstaller. Teracoin, on gold, has the first wallet, a block found, a pool, a rig's risers filled,
  an ASIC, a gift to another player's wallet, 1,000 TRC held for seven days, a 3D print and the halving. Hardware
  gains the Transition and Advanced builds, a burnt supply, a thermal trip, a UPS, thermal paste, Advanced fans, a
  redundant supply losing a unit, a Quince machine and a printed book; Operating Systems gains Quince System and OS X,
  OpenBSD, Linux Mint, a portable unlocked, a disk checked after a sudden shutdown, a system installed from a
  building's chest (only the installer found there counts, not a copy), a Programmer's trade and an installer copied;
  Networks & Operations gains an access point, a portable's request, a photo sent, a vein found, a Messenger message
  and a network boot; and Sigma a breakpoint. The hidden ones show only once earned, and the guide's achievement
  pages list every one.
- Sigma# 3 reads the machine it runs on, in `System.Machine`: `Power` (the draw from the line, the
  supply and how worn it is, the UPS and its charge), `Thermal` (the temperature, the heat made and the thermal
  budget, the clock left, throttling, the last thermal trip), `Wireless` (the access point joined, the card's
  standard, the link's speed and the signal where the machine stands), `DiskHealth` (each drive's death, damage, bad
  sectors, corrupted items and last Defrag), `Settings` (a program's own settings, kept the way its system keeps them:
  Frames' registry, an INI file on MC-DOS, `~/.config` or `/etc` on a Unix, the Library's Preferences on Quince OS X),
  `Sensors` (what a J's Core sensor in front of a linked Redstone Interface reads) and `Signals` (a J's Core radio in
  front of an interface, sending through a transmitter, and every frequency heard where the machine stands). A server
  in a rack reads its own supply and the rack's UPS and heat. The Book of Sigma gains a section on them.
- Sigma# 3 gains tools for text, files and data: `System.Text` (`StringBuilder`, `Regex` priced by the
  text it reads and stopped when a pattern would read it hundreds of times over, `Json` read into a tree with
  indexers, `Csv`, `Hash` SHA-256 and CRC-32, `Base64`), `Path` and `Directory`, a file's size and the tick it last
  changed, `File.Watch` to be told when a file changes, `Queue`, `Stack` and `Set`, `List.Find` and `List.Sort` with
  a function, and `Calendar` and `Stopwatch`. The Book of Sigma gains a section on them.
- Sigma# 3 reaches past its machine: `EventLog.Write` puts an entry in the network's event log, which
  `Network.OnEvent` hears; `Channel` sends copies of values up to 32 KB between programs on different computers, over
  the network, the federation and Wi-Fi, a tick for each hop, and the channels a program hears are kept when the
  world is saved. `System.Navigation` flies the J's Core moving structure a computer stands on (go to a place, hold a
  height, follow a route, dock to another structure's clamp) and reads its altitude, speed, tilt and heading.
  `System.Teracoin` reads and sends from a wallet file, reads the chain, sets the machine's miner as the `miner`
  command does, and lists the network's Mining Pools. The Book of Sigma and the library reference gain their pages.
- The chain's machines are heard as they work: each runs a loop of its own while it works, from real
  recordings, the Crusher's jaws on the ore, the Grinder's drum, the Induction Furnace's hum, the Electrolytic Cell
  bubbling over its current's hum, the Rolling Mill, the Wire Drawer, the Coke Oven's fire, the Chemical Reactor's
  agitator, the Air Separation Unit's compressor, the Siemens Reactor, the Crystal Puller's pump, the Wafer Saw, the
  Plasma Etcher, the Ion Implanter, the Deposition Chamber, the Packaging Line, the Laminator's press, the Board
  Etcher's spray, the Ceramic Kiln, the Coil Winder, the Optical Polisher, the Display Line's gantry, the Lithography
  Stations and the Electronics Assembly Lines of every era, the Preinstaller, the Large Scale Printer, the Cooling
  Tower's fan and the Chiller's compressor; and the CDU's pumps hum while they move the racks' water. Each has its
  subtitle, and is heard on the machines channel of the sound mixer.
- The devices are heard as they work: an ASIC's fans scream while it mines, and a Mining Computer's cards'
  fans whir while its miner works; a scanner's head sweeps its glass once a page; a UPS's relay clicks as its battery
  takes the load from the line and as it gives it back, and its alarm beeps while it runs on the battery; an
  Electronics Workbench is heard putting a part together; a Pattern Encoder's drive turns while its head is on the
  disc; a Redstone Interface's relay clicks as its output goes on or off; and a portable set down in a Charging Dock
  clicks into it and the dock beeps. All from real recordings, each with its subtitle.
- A 3D printer's stepper motors are heard while it prints, and stop while it is paused; and the series'
  villagers are heard at their work as the game's own are, the programmer typing at the Programmer's Desk and the IT
  technician's screwdriver at the Repair Bench.
- The Prebuilder is heard as it is seen at work: its press as the lift brings the empty case up and again
  as the built computer sinks into the base, a servo as each arm sets off for a part and as it carries it over, and
  each part clicking into its seat, all on the moments its drawn work reaches.
- Autocrafting: a machine pattern's input can last several runs, as a Lithography Station's mask lasts
  every wafer it exposes. In the Pattern Studio, Shift-click an input and set "One lasts this many
  runs"; the cell shows the runs in its corner, as an output shows its chance. Such an input is kept in the machine:
  while a job runs, the Crafting Interface puts more in only when the machine holds less than its amount, reading the
  machine rather than counting what it fed, so one put in by hand is used too. The planner takes one for every few
  runs it lasts, across the steps of a craft.
  A pattern file written before keeps every input lasting one run.
- Network names: a network takes the name its players give it, with Rename... in the Network Manager on
  its Mainframe or `net name "<name>"` in the Mainframe's shell. The Network Manager heads its window with it, and the
  Network Interactor's Federated tab, its status card and BorderLink name each network, and the WAN gateway it is
  federated through, by it.
- Wi-Fi by name and password: the Network Manager's Wireless tab sets the network's Wi-Fi, which every
  access point of it carries (its name, a password and whether it asks for it), and lists those access points, with
  where each stands, its era, its reach, the devices on the network through it and whether it is on. A phone, a PDA
  or a tablet joins only a Wi-Fi its player picked on its Wi-Fi page, opened from its settings on Frames Pocket, qOS
  and Droidix alike, giving the password once; from then on it joins it by itself whenever it is in reach, until the
  password changes. Its settings name the Wi-Fi it is on.
- Each system's own Wi-Fi picker: a computer with a Wi-Fi card joins only a Wi-Fi picked in its system,
  as a phone does, and from then on by itself whenever it is in reach. Its network icon opens the picker its real
  system had: Frames XP's Wireless Network Connection with the key asked twice, Frames 7's list over the tray and its
  Connect to a Network, Frames 10's dark flyout with its quick tiles and Frames 11's list, both asking the key in the
  network's row; GNOME 2's nm-applet menu and its dialog, GNOME 3's system menu, Wi-Fi Networks and its dialogs over
  the dimmed screen, KDE 4's Network Management, Plasma's Networks applet and Cinnamon's network applet; a fan in
  Quince OS X's menu bar opens its AirPort menu, called Wi-Fi on the flat face and on quinceOS, and Quince OS 9's
  AirPort, with its Choose network pop-up and its signal meter, is in the Apple menu. Each switches the radio, and a
  box such as Connect automatically, left unticked, joins for this time only. On a Wi-Fi, the network icon shows the
  signal in bars. At the prompt: nmcli on Linux from the Transition on; iwlist, iwconfig, wpa_passphrase and
  wpa_supplicant on the Legacy's Linux, the key written into /etc/wpa_supplicant.conf; ifconfig, wpa_passphrase and
  service netif on FreeBSD; and netsh wlan on Frames from 7 on, which joins a network the machine keeps a profile of.
  Frames 95, KDE 2, GNOME 1, CDE, MC-DOS and the Quince System, which had no Wi-Fi of their own, leave a card unused.
  Quince's all-in-ones, from the qRusset G3 on, carry their era's Wi-Fi on their logic board, as the real ones did, and
  join a Wi-Fi with no card; their board's tooltip says so.
- Quince's WAN Gateway Computer, from the Transition on: the gateway in Quince's brushed aluminium, taking
  Quince's logic board for the Mainframe of its era. And Quince's displays, one for each era from the Legacy on: the
  tube in clear graphite plastic, the aluminium-framed panel, the black glass to its rim and the hairline bezel. Each
  is made at its era's bench with a bezel moulded for it.
- Quince's pointers: the arrow black with its white edge, the I-beam over text that can be typed into and
  the pointing hand over a link; Quince OS X and quinceOS add the open hand over what can be dragged about and the
  closed one while it is.
- Quince OS X and quinceOS move as the real ones did: a window minimised pours into its place in the Dock
  in the genie, foot first, and back out the same way; a window opens from a little smaller as it comes clear and
  closes shrinking a little as it fades; a starting program's icon leaps in the Dock until its window is up.
- The portables move: on qOS an app grows out of its icon over the home, which sinks back a little, and
  goes back into it; on Droidix a tap ripples where it lands, then the app grows out of its icon; on qOS from 2013 an
  alert comes in as a banner sliding down from the top for a few seconds, a tap on it opening the alerts. Frames
  Pocket keeps only its busy wheel, as the real one had.
- System files: every system's folders hold the files a real one of its kind does (Frames' boot manager,
  kernel, drivers and registry, Linux's and BSD's kernel, loader, libraries and configuration, MC-DOS's IO.SYS,
  MCDOS.SYS and COMMAND.COM, Quince's boot.efi, kernel and launchd), and each of them can be deleted, after the
  warning the system gave. A file deleted takes away what it did: without one the system needs to start, the machine
  says at its next start which file it wanted, in its system's own words, and does not run; without its shell there
  is no desktop, without the network driver no network, without the video driver only the basic display, without the
  sound files no sound, without a drive's driver no drive, without a program's files the program does not open, and
  without the pointers, the sounds or the wallpaper the plain ones. Installing the system or the program again puts
  them back.

### Changed
- Each Frames edition keeps its own disk: Frames 95 puts a person's files in My Documents at the root, its
  desktop in its system folder and autoexec.bat and config.sys beside them; Frames XP keeps each person under Documents
  and Settings and what everybody shares under All Users; from Frames 7 on, the people are under Users. A 32 bit
  edition has one Program Files. Every program, the desktop, the scanner, the music, the pictures, the wallets and the
  backups follow the tree of the edition installed.
- Frames 95's My Computer is a window of big icons under its menu bar (File, Edit, View, Help), each name
  whole on two lines, the Control Panel with its own picture, an empty CD drive shown, and a drive's free space and
  capacity whole on the status bar. Its Explorer is titled "Exploring - (C:)", has the toolbar of its day (the place
  box, Up, Cut, Copy, Paste, Undo, Delete, Properties and the four views), a heading over each pane (All Folders,
  Contents of) and counts objects and the disk's free space; a disk nobody named is called by its letter, (C:).
- Frames XP's folder toolbar has its standard buttons, flat with a picture beside each name: Back with its
  caret, Forward, Up, Search, Folders and Views; its address has the caret of the places it can go to and a green Go.
- Frames 10's File Explorer: flat arrows, the caret of the places gone through lately, the address with the
  place's picture first and its caret and refresh at the end, the ribbon's help, chevrons in the navigation pane, and
  "11 items    1 item selected" on its status bar. Frames 10 and 11 list an empty CD drive among the drives.
- GNOME's Files and Nemo show the path as a row of buttons from Home; GNOME's Files, Nemo and Dolphin have
  buttons of a picture each (back, forward, Nemo's up, the search, the views, the menu) and draw their grids' pictures
  at twice the size. Nemo's sidebar bookmarks progs; Dolphin's Information panel tells of the folder while nothing in it
  is chosen.
- A qPhone's Settings list the Wi-Fi it is on, its network, its battery, its storage with a bar and what
  fills it (the photos and the items it keeps), the Messenger's room and the device, each value in a column on the
  right. A phone names the network it is on by the name it was given, in its settings and in Messenger.
- The Backup Console's Tapes say what each tape holds: the job, the day and, for a backup spanning tapes,
  which part; a tape written on that was never labelled says "no label", not "blank".
- Knot clones a repository into a folder of its name, and refuses a folder that already holds files, as git
  does.
- `sigma build --os` writes the boot sector, the kernel and the shell's and the setup's listings into the
  project's obj folder; installed, the system keeps them at its own root.
- Virtual Studio: "Same folder for solution and project" puts both in one folder; the Edit menu has Undo,
  Redo, Cut, Copy, Paste and Select All; Build saves what is open first; a build says where it wrote the program as
  Frames writes a path; Start runs the program under the debugger with what it prints in the Terminal; a Σ Console App
  says it starts at int main, and the templates' descriptions end at a whole word. Live checking reads a system's
  kernel, drivers, file system and init together, as its build links them. Virtual Studio Code's terminal opens in the
  workspace's folder.
- Player kernels can tell the boot screen how far they are with `boot_progress(int)`
  (`Hardware.BootProgress` in Σ#); a new system's kmain reports its steps.
- `whoami` answers as each system names its user (root on the BSDs, player on Linux, the machine and
  player on Frames); `lsblk` lists the optical drives as sr devices; `df` sizes a mount by its era; `systemctl` names
  Fedora's and Arch's cron and SSH services as they do. Frames 95's prompt says "Bad command or file name"; later Frames
  say a command is not recognized.
- The installers: the end of a setup says the installation medium can be taken out; Frames 10 asks to
  "Name your PC"; a graphical setup's partition question has OK and Cancel; the partition table sizes its columns to
  what they hold and a new partition starts at half the free space.
- The Task Manager's Performance page gives memory in use and free in megabytes.
- A machine's case says a Network Anchor Card's full quota with an amber lamp before it.
- Σ# reaches Create's and ComputerCraft's blocks through `External.Create` and `External.ComputerCraft`,
  where they were in `System.*`: a program that uses `Rotation`, `Scanner`, `Train`, `Uplink` or the Gateway adds
  the `using` of its namespace.
- Saves: what a disk holds is kept by the world under the disk's id, not inside the item, and a machine
  is sent only what is shown of it; a program's state and a rack server's session are saved apart from the chunk's
  data, the snapshot held to the program's memory, so a world full of computers no longer grows its chunks past
  what a chunk may hold.
- Programs hold the system's memory: from the Transition on, each process takes its share of the
  machine's memory, so a program that starts copies of itself without end brings the Frames down on a blue page,
  MEMORY_MANAGEMENT. Ending the system's own process brings them down with CRITICAL_PROCESS_DIED.
- A Mainframe's crafting dispatch looks its buses' interfaces up once and runs only while crafts are in
  flight; reading a block from another chunk no longer asks the chunk to load; a formed machine's parts look for
  their terminal when placed and loaded, not every tick. A world with many networks idles lighter.
- File Explorer on Frames 10 and 11 opens on Quick access and is titled by the place it is on.
- The printed page is typed in a monospaced font, and a print's table keeps its first column whole.
- Copying a disc takes as long as its medium's speed: a floppy slowest, a Blu-ray fastest, a stick at
  once.
- The Performance tab shows its facts stacked beside the graph, which keeps a minute with the newest at
  its right edge, its grid moving with it.
- A full Chunk Anchor card says how many places it holds and how many it may, in the tower's screen and
  to whoever watches the console.
- A computer draws power and heats by how hard it works: with nothing to do its parts draw 30% of their
  watts, and all of them at full load. How hard it works is the most of what its programs spend of its processors,
  the share of its Operations' queues a Mainframe gives out (its Subframes working as hard) and the bench work it
  does for a craft; a server in a rack works by its own programs. The Task Manager's processor load is that load,
  where it showed a number that drifted on its own, and what a program reads of the machine's draw, what a UPS
  carries and what a rack sheds follow it. The power supply a build needs still counts every watt of its parts.
- A Crafting Receiving Bus whose interfaces are idle sends whatever comes out of its machine to the
  network, as an Import Bus does: an ore put into a crusher by hand comes out crushed and goes to the network. While
  a job of its interfaces runs it still moves nothing on its own, so the job is credited what it fed for. A fluid or
  a gas the machine makes, left in the tank at its outlet when a job ended before it came out, goes to the network
  too, where it stayed, filled the tank and stopped the machine for good; a tank of anything the machine does not
  make stays, as the machine's own.
- The Electrolytic Cell gives chlorine and oxygen by outlets of their own, so a cell given no salt no
  longer fills the chlorine's pipe with oxygen: its service end has the hydrogen's and the chlorine's outlets up top
  and the oxygen's under the chlorine's, where its power entry was; the power entry moves to its head's end, in the
  place of its Lined Casing, its stencil above it. A cell built before forms again once a Gas Outlet and the Power
  Entry stand in their new places.
- An idle chain machine stands empty and cold: what goes through it shows only while it works (the ore,
  the melt, the wafers, the boards, the strips, the glass, the wire on its spools, the parts on an assembly line's
  reels, the brine in a cell's sight tube, the etchant in an etcher's sump), and so does the glow of its work (a
  furnace's heater and melt, a kiln's lining, a plasma, an implanter's beam, a lithography station's flash). A tool
  shows while one is in its slot, working or not: a lithography station's mask (the memory chip's or the
  processor's, as the mask is), an Injection Moulder's mould left between its halves. Status lamps stay lit.
- The Packaging Line's belt moves: cleats across it and down its front edge ride with the strips, where
  ribs painted on the belt stood still under them.
- An old device works on a newer computer, as a real one does: every device's port takes the peripheral
  cable of every era, so a Floppy Drive joined to a Standard Mainframe with the Mainframe's own cable reads the
  floppies of the Vintage, and a Standard computer reaches a Vintage monitor, speaker or printer the same way. A
  computer still takes no cable newer than its own era's. The drives' line on what cable their port takes is gone.
- Board components: each socket, slot and connector is made of its own plastic body, "Socket Body (LGA
  1700)" or "Body (DDR5 DIMM Slot)", which the Injection Moulder moulds from the plastic the component took before,
  in the body's own mould, lent to the job and never used up; the component takes its body where it took the
  plastic, so no component's lot makes another any more. Each body's mould is cut on a Mould Blank in the moulder by
  the computer linked to its peripheral port: the Lithography program shows a linked moulder with its plastic, its
  mould slot and the moulds it cuts, a list each for the sockets, the slots and the connectors, and Cut Mould cuts
  the one picked in one step, the mould standing where its blank was; on MC-DOS, W cuts it. The recipe viewer has a
  Mould Cutting page for each mould, and the Guide to Operations a page on cutting one.
- Case fans: each era's fan is built on its own frame and rotor, "Fan Frame (Vintage)" to "Fan Frame
  (Advanced)", which the Injection Moulder moulds from the plastic the fan took before, in the frame's own mould; the
  Lithography program lists the five moulds in a Fans list of their own.
- Bezels: every server case, Personal Computer, monitor, mainframe and server rack, and the floppy drive,
  is built with its own bezel, "Bezel (Server Case)", and each MF AquaLoop with its own pump cover, which the
  Injection Moulder moulds from the plastic the product took before, in the piece's own mould; a mainframe's bezel
  is moulded of two sheets of its era's plastic and a rack's of one, and the Prebuilder's robot arm takes a cover
  moulded of a PVC sheet. The Lithography program lists their moulds in a Bezels list.
- Cable jackets: every cable is made with its own jacket, "Jacket (Cat 5e Cable)", which the Injection
  Moulder extrudes from the PVC the cable took before, through the cable's own extrusion die, "Extrusion Die (Cat 5e
  Cable)", cut on a Mould Blank like a mould and lent to the job like one; the Lithography program lists the dies in
  a Cables list.
- Board jigs: every motherboard is assembled on its form factor's jig, "Board Jig (ATX)", one each for
  AT, Baby-AT, ATX, EATX, EEB, MTX and MNG, and each of Quince's logic boards on its own; a jig is cut on a Mould
  Blank at the Injection Moulder, listed in the Lithography program's Jigs list, and is never used up: a job lends it
  to the Electronics Assembly Line and takes it back, and at the bench it stays in its tray.
- Films: a computer's printer prints the Vintage's Layouts and each era's phototool on Blank Film, two
  of a PVC sheet at the Vintage's bench. The Lithography program shows a printer linked to its computer as it shows a
  station, with its tray and a Layouts and a Phototools list, and Print Film (W on MC-DOS) prints the film picked; the
  printer waits for Blank Film in its tray as it waits for paper. A Layout is no longer made at a bench, and each
  era's etched board is etched through its phototool, which a job lends the Board Etcher and never uses up; the
  Vintage's phototool is also laid out by hand on a Blank Film at the Vintage's bench, so the first etched board needs
  no printer. The recipe viewer has a Film Printing page for each film, and the Guide to Operations a page on
  printing one.
- Seven small parts each take the material that makes them what they are, so a bigger part's lot never
  makes one of them: the Vintage stock cooler its clip (a steel rod), the hot-swap drive bay its rails (a steel rod),
  the copper coil its bobbin (a PVC sheet), the inductor its tinned leads (a tin nugget), the glass lens its
  aluminium ring (an aluminium sheet), the ceramic package its tinned lead frame (a tin nugget) and the Vaultis Array
  PCI its read cache (a Legacy memory chip).
- The Vintage Lithography Station's mercury lamp is made with a Mercury Arc Tube, quartz, a tungsten
  nugget and 100 mB of mercury sealed at the Display Line, in place of a bucket of mercury.
- The Board Etcher has a second inlet, below the first, for the phototool its job lends it: with one
  inlet the laminate and the phototool could not both be in, and no etched board was ever made.
- No recipe's lot holds another recipe a machine works, counting the earlier eras' recipes a later bench
  works too, so a lot arriving a part at a time never starts the wrong one. The Mould Blank takes a chromium nugget
  (tool steel), the Blank Film a silver dust (its emulsion), ultrapure water 50 mB of sulfuric acid (its ion-exchange
  beds' regenerant), the Vintage stock cooler an aluminium sheet (its fins), the Russet Pro's 2006 heat sink a steel
  plate (its mounting plate), the Legacy speaker a Legacy etched board (its amplifier), the tape reel an aluminium
  sheet (its reel), the DLT tape a cobalt dust (its coat), the CD-RW a zinc sulfide dust (its dielectric) and epoxy
  resin a caustic soda dust; water electrolysis keeps a caustic soda dust in the cell as its electrolyte; and the
  six EATX boards with two processor sockets are assembled on a jig of their own, the Board Jig (Dual EATX).
- A Crafting Computer plans with every output a machine pattern always gives, not only its first: a thing
  a machine makes beside its result, as each class of a chip comes off the Packaging Line beside the plain ones, can be
  crafted, and what else a run gives counts for the steps after it instead of running the machine again.
- A Crafting Interface that runs one recipe at a time tells recipes apart by their items' components too:
  two recipes that differ only in them, as two classes of one chip do, were one recipe to it, so both were fed into
  one machine, which then ran neither and stopped the craft.
- A machine step of a craft that waits for what an earlier step is still making is no longer taken for
  a stopped machine: a long chain's last step starts with its first inputs and waited for the rest longer than its
  machine may stand still, so a craft of memory modules or drives ended partial with most of its parts still coming.
- The Network Interactor's storage gauge counts what the network holds as it counts its room: it counted
  a liquid's or a gas's millibuckets as items, so a network holding a few tanks read as full, its gauge red and its
  card holding more items than it had room for.
- JEI shows the recipes and uses of a stack in the Network Interactor's grid, on every tab with one, as it
  does over a slot: the grid is drawn by the desktop, so its stacks were never seen as ingredients.
- Crafting Computers on one crafting cable agree about which interfaces each drives: each counted the
  cable's interfaces from its own side and drove its share in that order, so one interface could be driven by two
  computers and another by none. A Repeater on a crafting cable now carries it on, as it carries the data lines: the
  interfaces beyond it are on the same network instead of the cable ending at it.
- A window on a computer's desktop stays inside the desktop: one opened on a larger desktop, or one the
  desktop shrank under with the game's window, shrinks to fit, never below its program's smallest, and moves in. The
  Crafting Manager's buttons and the ends of its lists lay under the taskbar in a small game window, so its lists
  seemed to stop before their end.
- The Crafting Manager loads a machine recipe into a second interface the player names, so a second
  machine works it too: a recipe the computer kept anywhere was refused as "Already loaded". Into the interface that
  holds it, or into the first place with room, a recipe kept is still left as it is.
- Files copies and moves a folder onto another drive, a disc or a floppy, with every file and folder in
  it: pasting one there did nothing and said nothing. A move takes the folder away only once all of it is across.
  Shift+click selects the run from the row clicked last, Ctrl+click adds a row or takes it out, and a copy or a cut
  after Ctrl+A takes everything selected instead of nothing.
- The Crafting Manager reads recipe files from the computer's own disk as well as from a disc: "From"
  chooses the disk among the computer's own and the medium in each linked drive, named with the drive letters the
  file explorer gives them. A double click opens a folder, `..` goes back up, and the Manager remembers the last
  folder of each disk. Files are picked as the file explorer picks them: a click takes one, Shift+click the run from
  the one clicked last, Ctrl+click adds or drops one, and Ctrl+A takes them all. Load all takes the folder shown, and
  Download writes into it. A click on a file used to add it to the picked ones or take it out.
- A liquid or a gas a machine recipe makes can be ordered: the Network Interactor's crafts, the
  terminal's, a portable's network app and the Craft Planner list it with its own icon, and order it in millibuckets,
  a bucket to begin with and by tenths and whole buckets. A machine recipe whose result was a liquid was left out of
  every list, so mercury or phenol could only come as part of something else. A prompt finds a liquid or a gas by its
  name as it finds an item: `iql CRAFT 1000 jscore:mercury`, and a key's own id such as `gas|jscore:chlorine`; it
  answered that no item was called that. The Craft Planner no longer cuts the player off for a recipe that takes a
  liquid somewhere in its tree: the liquid's line of the tree could not be sent.
- An order or a job that takes from the network leaves what a craft holds reserved: a second order took
  the solder a first one had reserved, and the first one's step stood waiting for what was gone. An order counting on
  stock another craft reserved plans to make its own instead.
- An order of a machine's own result is shared among the machines that hold its recipe, as a craft's
  step is: of sixteen wafers two Deposition Chambers each take eight, where the whole order went to one and the
  other stood idle.
- The Electrolytic Cell's BRINE is on a plate on its brine tank, where it read as the name of the item
  inlet under it. An empty item inlet of a machine's screen says what it takes: the items of the machine's recipes,
  and on the cell how its brine is made from the salt and the water; that Ctrl and a click lock it is said under them.
- A bucket used on a machine's liquid inlet empties into it and comes back empty, and an empty one used on
  a liquid outlet fills from it; a bucket used on any liquid or gas entry of a machine never pours into the world. A
  full bucket on a Liquid Inlet poured its water out beside the machine.
- A bucket of a liquid left-clicked onto the Network Interactor's grid hands over its liquid and comes
  back empty, as a right click does: a left click stored the bucket itself, with its liquid in it, as an item.
- A machine's port bound to one product wears a pipe marking on its faces out of the machine, as plants
  mark their pipes: a band in the colour the product's cylinder shoulder wears, its formula and an arrow the way it
  flows. A Crafting Input Router feeding such a port says what the port takes, and when its filter sends something
  else, what it sends, where it said the port took nothing.
- A Crafting Interface set against its machine no longer lists its inputs as having no router on its
  cable: it feeds the machine directly.
- A mask on a Lithography page of JEI wears a ring in its slot's corner, as every slot of what a
  machine needs and never uses up does now; its tooltip and a line under the page say it stays in the station, and that a
  pattern made from the page keeps it in the machine.
- A bus whose run of cable is longer than its cable reaches says so on its OFFLINE lamp: how many cables
  the run has past the last router, how far its cable reaches, and that a router or a repeater on the way renews it.
- A monitor with no computer in reach says on its glass how a monitor finds its computer, and how
  far its era's peripheral cable reaches; it was dark. A peripheral that links tells the players near it, over the
  hotbar, which computer it linked to, where, and over how many blocks of cable.
- An empty Gas Cylinder used in the air opens the list of every gas of the Core, made yet or not,
  with a search; Mark marks it for the gas picked, painting its shoulder for it. Marked, it fills with that gas alone
  and stands for the gas in a pattern's cell or a bus's filter; sneaking and used in the air, it loses its mark. A gas
  had no name in a pattern until a machine had made it into a cylinder.
- JEI and EMI list the Core's gases, each drawn as the cylinder painted for it, and find the recipes
  that take or make one; a gas dragged from JEI onto a Pattern Studio cell sets that cell to the gas, and a page sent
  to the Studio brings its gases with it.
- The Network Interactor's Operations tab lists one line an order: a craft's machine steps are in its
  detail alone, where each stood in the list as a CRAFT of its own. A live order's detail has Pause and Cancel side by
  side: paused, nothing new starts, what the machines already hold is finished and counted, what it reserved stays
  reserved and it never times out, its row says "hold" and Pause becomes Resume; cancelled, what it held goes back to
  the network and it is logged as dropped.
- A CRAFT has a colour of its own, purple, and a RUN teal, in every view of the Operations; as writes
  they were amber, and a RUN blue. The palette `jsc:operation/types` gains `craft` and `run`.
- An amount stepper takes digits: its number is a field, so 1000 is typed rather than stepped to.
  The Pattern Studio's amount popup opens with the amount selected, and the digits typed straight away replace it.
- Quince's own computers are Russets, not PCs: their parts' screen says RUSSET and "Name this
  computer...".
- On a small window a desktop rises into the room over its monitor, so the recipe viewer's buttons in the
  window's bottom corners no longer cover the name and the light on the monitor's chin.
- The Injection Moulder shows what it moulds: the part it ejects, drops and carries out on its belt is the
  recipe's own body, and both halves of its mould show that body's mould, or the mould it cuts; the pellets in its
  hopper are the colour of the recipe's plastic. Its screen's face shows the same body leaving the mould, and so does
  its recipe page.
- Autocrafting: a job lends its machine the tool its recipe keeps in it, a mask or a mould, and takes it
  back to the network when it ends, so one Lithography Station exposes every chip, each job bringing its own mask; a
  station kept the first mask it was fed and could serve no other chip. A recipe brought from the recipe viewer into
  the Pattern Studio keeps its tool in the machine, which the viewer now shows as the station's catalyst.
- Chip classes: the Packaging Line tests a wafer's dies and sorts them into a row of seven bins under its
  window, the plain chips and classes A to F, as a fab grades its dies. A wafer gives as many plain chips as before and
  as many again of each class its chip has, from two to six, so no model costs more wafers. Each model of a family
  takes its own class of the chip that makes it (the die of a processor or a graphics card, the memory of a disk or a
  module, the controller of the rest), so the lot of a bigger model no longer makes a smaller one: fed an NVMe 8T's
  nine memory chips, the Advanced Electronics line made a 4T. A classed chip says its class in its name, "Memory Chip
  (Advanced, Class A)", and in its tooltip, carries a dot of paint on its package's corner in its class's colour, and
  lists apart in the recipe viewer, whose Packaging Line pages show the bins. The line's packaging takes what it took
  for a wafer before. Chips already in a world stay plain.
- Wafers: each chip has a wafer of its own for each step, no longer one Wafer in Process for every chip
  with its chip and layer kept on it: an Exposed, an Etched, a Doped and a Finished Wafer of that chip, such as the
  Exposed Processor Wafer (Way 4, Advanced), each drawn as its era's wafer at that step. A wafer goes through each
  machine once, the layers gone: a chip of a newer era takes what all its layers took, in one pass. The wafers of
  light have theirs too, gallium nitride's laser diodes and LEDs each their own, so the finished gallium arsenide
  wafer, which the recipe viewer showed no recipe for, shows its steps. A Wafer in Process or a Finished Wafer in a
  world before is gone.
- Crafting Interfaces: an interface against one of the series' machines, its own or its formed one's
  port, runs one recipe at a time unless it is set otherwise, as one feeding through routers does: the machine's one
  inlet took two recipes' inputs into the same slots, and a recipe of exact inputs, as the Packaging Line's are, never
  ran.
- Autocrafting: where several recipes make the same thing, a craft makes it the first way that closes, so
  zinc ingots smelted from zinc dust ground from zinc ingots no longer stop a plan that has the raw zinc; and the craft
  dialog opens on the first recipe that can deliver, not on one that loops back on itself.
- Autocrafting: a craft asked of a machine whose inputs are short builds the whole tree, or, where the tree
  does not close, fails saying what raw thing the network is short of and nothing on it makes, instead of running the
  machine's step alone on what is in stock and timing out. With a partial craft allowed it makes what it can.
- Network Interactor: what makes an item and what it is used in take three lines each in the details
  panel, a last line saying how many more, so the Request and Craft buttons below them stay in one place.
- The manual's page on building a chain machine says how many upgrades a machine takes by its era:
  two in a Vintage machine, three in a Legacy or Transition one, four from the Standard on.
- Autocrafting on many machines: a craft shares a machine step among the machines whose Crafting
  Interfaces hold its recipe, a share each, as far as its Crafting Computer's threads go, so two kilns of one recipe
  each fire half the stone where one fired it all while the other stood idle.
- Abandoned buildings of real blocks: every block of every building and of the villages' computer shops
  is one a player can get back by breaking it. The Fitting block is gone: the signs are the game's signs with their
  words on them, the lights sea lanterns and lanterns, the benches' wafers, chips and Phi coprocessors item frames
  holding the real items, the seats and counters the game's slabs and stairs, and the cable trays and coolant lines
  the real cables of J's Computers and the Core's copper pipes, the cold water's dyed light blue and the warm
  water's red. The datacenter is cooled by two Chillers on its roof and a Cooling Tower in its yard, the
  supercomputing centre by a Chiller and two Cooling Towers in its yard and a CDU at the head of each row of racks,
  all formed.
- The chain's machines wear the series' ports: every entry, on a formed machine and as a loose block, a
  steel recess in the machine's own wall with an opening the shape of what it carries (an item hatch, a liquid's mouth,
  a gas's perforated cap, the gold ring of FE, a J's Energy bushing, the peripheral socket) and lamps green in and red
  out, lit by day and by night. A loose entry is the Machine Casing with its port on every face. Some machines were
  reshaped round their ports, none moved: a vaporizer row and a product cabinet on the Air Separation Unit, a raised
  chamber on the Plasma Etcher, a reflux condenser on the Chemical Reactor, the Induction Furnace's casting table
  raised. They wore green and orange frames round pictures that told an inlet from an outlet only by colour.
- Every chain machine has a screen of its own: its Main tab is the machine drawn at work, the jaw crusher, the ball mill turning its charge, the coke battery, the induction furnace, the reactor's propeller and the rest, moving while it works and still while it waits, with its slots let into its body where its items go in and come out, its sight glasses showing what each tank holds, and its meter, LCD, lamps and switch as every machine screen has them. The Crusher has an outlet for each of its three byproducts, as zinc ore gives indium, germanium and sulfur, and writes the running recipe's byproduct chance beside them; the Plasma Etcher's glasses show its acid as well as its two gases; the Optical Polisher shows its lens polisher, or its fibre drawing tower while it draws fibre. The words stencilled on the machines' parts are in the player's language. The Large Scale Printer opens every machine's screen too, its face its feeder with the sheets it holds and the three places a book waits in, and a sixth tab, Queue, for what its own window did: the queue, the copy it is on, PAUSE and CANCEL, the BOOKS TO lever, the books printed and whether the server lets enchanted books print.
- One port per product: a machine's repeated ports are each bound to their own and tagged with it in the
  pipe-marking colours, so the pipe on one carries that alone. The Air Separation Unit's four gas outlets give
  krypton, argon, nitrogen and oxygen; the Electrolytic Cell's two hydrogen and the anode's chlorine or oxygen; the
  Siemens Reactor's two gas inlets take hydrogen chloride and hydrogen, the Plasma Etcher's chlorine and argon, the
  Display Line's two liquid inlets liquid crystal and mercury, the ArF Lithography Station's ultrapure water and
  photoresist. The Chemical Reactor's inlets are A and B: while it works a recipe, A takes its first liquid or gas and
  B its second, and idle each takes anything. Every port of a kind took any of it.
- Every machine of the chain has a terminal of its own, the Plasma Etcher Terminal of the Plasma Etcher,
  the Crusher Terminal of the Crusher, in the chain's tab and drawn as its formed machine: made at a crafting table of
  the Machine Terminal, a part now, and the first working block of that machine no other machine has (the Plasma
  Etcher's of an Etch Chamber), placed at the machine's terminal place it forms that machine, and broken it gives
  itself back. One Machine Terminal stood for every machine and turned back into it when broken.
- A chain machine's terminal, before its machine forms, is a block of the casing the machine is built
  in, its panel set in the front of that casing: the Coke Oven's in refractory brick, the Lithography Stations' in
  the clean room casing, a machine built of no casing in the plain Machine Casing. Its sides showed one of the
  machine's other blocks, often an item outlet, and its front a frame of its own.
- `mkfs` on Linux is `mkfs.ext4`, beside a `mkfs` for each other file system, and formats a partition,
  `mkfs.ext4 /dev/sdb1`, refusing the one the system runs from.
- Removable media in real bytes: a floppy disk holds 1.44 MB, a CD 700 MB, a DVD 4.7 GB, a Blu-ray 25 GB
  and a USB stick 8 to 64 GB by model, and a file takes on a medium exactly the bytes it weighs. A medium's tooltip
  says what it holds to the byte and what is still free. Files, patterns and stored items fill a medium; an installer
  always fits, as the system takes its room on the disk it goes to. A copy needs a blank holding at least the source's
  bytes.
- Statistics in game time: the `stats` command and Σ#'s `Mainframe.PeakToday` count the last game hour
  and the game day, as the event log does, where they counted real hours; a machine's uptime is kept across a reload.
- Disks of their era: the Dock Station's trays take only disks of its era, the Standard, or of an older
  one. A disk newer than a computer, a server or the Dock, held over its slot, names itself, says it is too new and
  the era it needs; a refusal over a slot breaks into short lines.
- The DVD Drive is a Transition drive, as the Transition's own programs come on DVD.
- Virtual Studio's Start button starts debugging, and Ctrl+F5 runs without it; its configuration is a
  choice between Debug and Release, Debug first. In Virtual Studio Code F5 starts debugging, Ctrl+F5 runs the file, and
  the Run icon of the side bar opens Run and Debug.
- `kill -9` stops a program without its `OnDestroy`, as SIGKILL runs nothing; `kill` and `sigma stop`
  still let it say goodbye.
- The chain's machines, as the benches, make a recipe only from exactly what it takes: while an inlet
  holds anything the recipe does not take, the machine makes nothing of it.
- Computers draw energy, switched off, lets the chain's machines run free of energy too.
- A one-block computer broken gives itself back whole, once: one item with
  every part in its seat and its name, whose tooltip lists the parts and what it still lacks to run, and which stands
  again as it was when placed. Only the media in its front drives come out on their own. Before, its parts spilled.
- A computer, or a server in its rack, that its UPS takes over writes it in the network's log: "On its
  UPS's battery: the power went".
- Building from the network: a player who carries a portable joined to a network builds from its storage.
  J's Core's building tools take from it what the inventory lacks, and the Multiblock Builder takes from it when
  Network storage is the source chosen on its display, which shows what the network holds of each block. A block that
  cannot stay goes back to the network, or to the player when the network has no room; out of every access point's
  reach, the network is no source.
- IQL: the computers table gives every computer its era, a Cluster Management Computer's too, and names a
  WAN Gateway Computer as one; the network's log calls a gateway `WAN-` and its short id, This PC "WAN Gateway
  Computer".
- A WAN Gateway Computer's line is up while the gateways at both its ends run Nouvell BorderLink with the
  port on and each card takes the line, where it was up while the gateway ran with a cable in the port.
- The Network Interactor's Operations tab and MC-NET's Ops heading name the network an Operation crosses
  to, and its details say where the crossing has got to: on the line, waiting for the far side, or what became of it.
- The Network Manager's Services tab lists the Subframes right under the engine's card, by machine, engine
  and what each does, and no longer shows a note under a Subframe that runs another engine: it is a reserve now.
- The Server Router of before is the Standard's, and manages 16 racks where it managed 8; it takes the data
  cables up to the Standard's, where it took every era's.
- A rack's heat is a temperature: the cabinet has one temperature for every machine in it, from its
  heat budget (1,000 W, its Cooling Units and now its Vent Panels) and the load of its powered bays, by the same rules
  as a computer's. The cut the rack had, the budget over the load down to a quarter, is now its throttling at 90 °C;
  past what a quarter holds, at 100 °C, every running bay goes dark at once, and no bay switches on until the cabinet
  has cooled below 60 °C. The rack's screen shows the temperature beside its units, "THROTTLED" with the share in
  its header, a server's state THROTTLED, and the Cooling Unit's and the Vent Panel's cards what they add, the
  budget, the load and the temperature.
- The cases bring no cooler and no fans of their own: the cooler over a processor and the case fans are
  parts the player fits, and a computer built before has none until they are fitted.
- The workshop cards cost energy: the Workshop's work and an UPDATE's are paid by the computer that has
  the cards, smelting 2 kJ an item, enchanting 10 kJ for every level the enchanting table would take, repairing 2 kJ
  for every percent of durability given back, combining 10 kJ for every level the anvil would ask, naming 5 kJ. The
  computer owes it and pays it off as the grid fills its store, and the cards' next paid work waits until it has. The
  server setting `update.cost` makes it levels instead (half of what the game's own block takes, at least one, still
  no lapis), both, or nothing; a player still needs the level an enchanting offer asks for. Before, enchanting took 1,
  1 and 2 levels, the anvil two thirds of its levels, and the furnace nothing.
- Item data with a version: each of the 21 kinds of data J's Computers' items carry (a server's storage
  and hardware, a disk's files and systems, a medium's contents, a name, a printed document, a card's recipes and the
  rest) is saved with the version of its layout beside its value, so a later change to one can bring an item saved
  before it up to date. An item saved before reads as it was; what travels to the players is the value alone.
- Listeners declared: every class of the three mods that answers the game's events is
  handed to the buses from its mod's constructor, through a `listen` method of its own, rather than found by an
  annotation, so what runs is what the constructor says; a mod's mistake in what it declares stops the load saying
  what to change.
- Its own settings: how long the disks take to answer, the share of its capacity a Subframe lends and the
  time the computers' programs may take each tick leave J's Core's balance file for J's Computers' own,
  `jscomputers-server.toml`, in a "Disks and programs" section, where a server that changed them sets them again; the
  Operations engine's keep the series' file, `jstech-operations.toml`.
- Programming languages are J's Computers': a mod adds one through J's Computers' registration event,
  as Sigma and Sigma Sharp are added.
- Drawn by J's Core's models: the Mainframes, the racks, the drives, the Dock Station, the Pattern
  Encoders, the printers, the Redstone Interfaces and the small computers' cases and parts are drawn by J's Core's
  models from the same files, with their lamps, trays, discs and parts as before, and GeckoLib is no longer needed by
  any mod of the series.
- The Redstone Interface speaks the Core's signals: whatever reads sensors (a comparator's reader, a
  controller, another computer's interface) reads the strength its lens shows, read or emitted, and an interface
  whose lens is on a sensor or a machine reads what that says, as it reads redstone.
- Reduce motion is the Core's: the setting is J's Core's accessibility one, `motion.reduce` in
  `jstech-accessibility.toml`, and J's Computers' own client setting of that name is gone.
- Permissions: reading Soundfoundry's music catalogue again and acting on a Network Gateway from a
  computer are permission nodes of their own, which a server's permission mod grants by player, dimension and claim;
  without one, reloading the catalogue takes an operator and every player may act on a Gateway, as before.
- Eras in saves: an era is saved by its id (`jscore:legacy`), and progress along every axis by the
  step's name, so an era another mod inserts moves nothing a world saved. A world saved before starts its progress
  over, and the era advancements wait for the era by its id.
- Tooltips of the slots a card fits are one sentence for every card ("Fits a PCI-e slot").
- A DROP runs without asking: the studio no longer asks before a DROP of items or of a saved view,
  procedure or job, as a real database does not. It still asks before a DELETE of ALL.
- Manuals: the Guide to Operations and the six books beside it are written in Markdown, a file for each
  page in each language, so a resource pack rewrites or translates any page by shipping its file. They say what they
  said before. The chain's pages are one section of the Guide, The Fab, opening with a page that walks the chain in
  the order you use it, and the Teracoin section gains a page on the Crypto Wallet of a portable and Teracoin from a
  program.
- Survival in the documentation: the Guide's welcome and library pages, the README, Getting started and
  the modpack page say that every part is made along the mod's own chain and every book at the Crafting Table or the
  Large Scale Printer, the creative tabs being for creative.
- The design pages describe what came with this release: J's Computers' and J's Core's pages say
  what is built, and each lists at its end only what is still to build.
- Starting again after a thermal trip: a computer or a rack starts again below 60 °C, or within 5 °C of
  surroundings warmer than 55 °C, where it waited to be within a degree of them; the event log and the assembly
  window say how cool it has to be.
- The MF PowerGuard's red lamp asks for a new battery once the battery is near its end, down to the 10%
  at which the systems shut themselves down; it was always dark.
- Lost portables: a portable last in the inventory of a player who is away is no longer let go after
  72 hours unseen, since it is in their inventory still, and one holding a wallet is never let go, so its key is never
  lost.
- The Advanced High Performance Cluster Management Computer has its recipe, from the Advanced High
  Performance Personal Computer and a Fabric DPU, as every other case's has.
- Autocrafting: a Crafting Interface is called by the machine it feeds in every window, the Crafting
  Manager's lists and pickers and the windows of the routers and Receiving Buses: a formed machine by its own name
  ("Ion Implanter"), not by the port the interface faces ("Item Inlet"); two machines of a kind each with its place,
  "Plasma Etcher (19, 122, 316)". One a player named keeps its name, and one facing no machine is called by its place
  as before.
- Crafting Manager: a search on the "This computer" line narrows the recipes to those whose name, or whose
  place's, holds what is typed. Its place picker is as wide as its longest place, with how full each is beside it.
  The Interfaces tab drops the Machine column, which the interface's name now says, and spreads the rest so no head
  runs into the next.
- Pattern Studio: the Machine and Multi-stage tabs have an Into row, which opens the Crafting Manager's
  "Load into" picker with the interfaces the computer drives, each by its machine. Load puts the recipe there, or in
  the first with room when none is chosen, as before; a chosen one full or gone says so and the recipe goes nowhere
  else. Load put a machine's recipe in the first interface with room, whatever its machine, so an Advanced chip's etch
  steps landed on the lithography station's interface.
- Autocrafting: a craft that fails says why under its status in the Network Interactor, as every other
  Operation's reason shows: a machine step that fell short names its machine, the step's number of all and its recipe,
  "Plasma Etcher (19, 122, 316) stopped taking anything at step 2 of 33, Adv memory L1 etch", where it said its
  ingredients ran out. Its steps are listed numbered and by their recipes' names, with their runs and done, running,
  waiting or failed; an Advanced chip's thirty-three steps all read "Wafer in Process (Advanced) x1" before, and the
  list kept thirty-two of them. The log of recent Operations lets go of the oldest a bus ran first, so a craft asked
  for stays in it however busy the buses are.
- Each step of an Operation shows its kind beside it (CRAFT, FETCH), in its colour in the Network
  Interactor, as the Operations list shows an Operation's; in the Network Manager and the network terminal too.

### Fixed
- A system built from a folder named relative to where the prompt stands keeps its whole folder.
- A player's system that panics stays on its panic page until a key is pressed, then restarts; it no
  longer comes back to the boot screen while it goes down. Its console no longer echoes a typed line twice, and its
  letters stand in the middle of their cells.
- The prompt printed when a program ends names the folder the shell is in.
- Files are stamped by the world's clock, as the tray and `date` read it, so a file made in the morning
  says the morning.
- What the explorers draw in their panes is clipped where the pane ends, wherever the window stands, so the
  XP task pane shows its boxes and a free-space line no longer runs out of its tile. Menus and drop-downs open over the
  window's edge. A disc that cannot be written to has no free space.
- The taskbar keeps its buttons in the order the windows were opened after the monitor is closed and opened.
- The Task Manager's columns line up under their headings.
- cmd redirects `echo test> file` with no space before the arrow; `diskpart` lists the CD and DVD drives.
- The explorers' side panes show a scroll bar when they hold more than they show; Frames 95's Start menu
  is as wide as its longest entry; Quince's disc wears a disc.
- Easy Disc Creator says when a copy is done, with its icon, and counts drive letters as the explorers do.
- Frames 11's command bar no longer overlaps Filter and Details, and its navigation pane lists the network
  once, with Home and Gallery in their pictures.
- A setup's partition list reads the disk's table only when one is written; the firmware says when the
  chosen medium cannot start the machine.
- Dolphin's free space fits its bar.
- Federation: items sent to a network with no room for them stay where they were, and the sending side
  says the send failed and why, where they were taken and lost; a network that may not send says which network and
  that its gateway grants sending.
- The Automation Engine's jobs run on NextgreIQL's and Prophet's engines too.
- A computer is named after the PC it is installed on, and keeps that name through the setup.
- The Frames' Setup under UEFI makes the 512 MB EFI system partition on an empty disk, first.
- POWER switches a computer on with AUTO START on.
- F12 during the self-test opens the boot menu, where the machine went on past it.
- Ubuntu's installer starts on installing alongside the system already there, and its first line can be
  clicked.
- Programs installed on one of two systems on a disk no longer vanish when the other is opened.
- A setup open on a monitor closes when the computer loses power.
- bsdinstall says to remove the installation media, whatever it was, and the login banner counts every
  disk of a ZFS pool.
- The crash page counts its percentage the same on every screen that shows it.
- A long GRUB entry is cut at the menu's edge, as GRUB does, where it wrapped.
- A new scale in Settings applies at once.
- A rack server's firmware shows its processor and memory.
- Drive letters stay with their drives after a restart.
- The Frames show paths from `C:\`, `C:\Users\Public` included; Enter on a path typed into a save
  window saves there; a stick's path is its letter's.
- `dir` with `*` and with a file's name lists what they match.
- The boot subvolume of a Btrfs disk cannot be deleted; a ZFS snapshot shows the room it uses; the disks
  are numbered the same in the firmware and at boot.
- A scanner's sweep is heard while it reads and stops when it is done.
- The Media Player opens what it is given in the window it has open, and Play on a folder of songs
  plays the folder from its first song.
- Easy Disc Creator: a refused burn clears its question, and a question waits until no other box shows.
- The line a program halted on is not printed twice on its console.
- A Mainframe reports the memory of its video card, as a computer does.
- Running a program from the desktop by a path that starts with `/` finds it, and a program that cannot
  start says so in a balloon.
- Programs a rack server runs are started and listed as a computer's are.
- Σ#: `Split` on a `char` splits on that letter.
- Two computers with a wallpaper of the same path each show their own.
- A system on one of the mod's kernels uses that kernel's paths.
- A cable laid on a block that takes it on another side says which side.
- A server in a rack keeps running when its bay is looked at from the rack's window; a bay takes one
  unit.
- Virtual Studio: a click in the code moves the keyboard to it.
- Quince's desktop shows a volume's whole name.
- Nouvell BorderLink and the Lithography program, installed on a computer with a desktop, get their
  launcher in the start menu and its search, where their windows could not be opened there; BorderLink's window
  opens whole, its OK, Cancel and Apply inside its frame.
- Crafting Manager: when the crafting cable runs on past the 1,024 blocks a network follows, its status
  line says so, where the machines beyond that point dropped out with no word.
- Starting through the network: a guided installer chosen from the Mirror's list, Fedora's among them,
  comes up at once, where the monitor went back to "No bootable device" and the installation never moved.
- Fedora's installer: on its pages that ask, the keys its foot names do what it says, c continuing, q
  quitting and r drawing the page again, where only Enter went on; never while a name is being typed.
- MC-DOS greets with the computer's name and the drives it can reach, where it said "machine" and "no
  drives" on a computer with a name and a floppy drive.
- A computer's terminal shows only its own programs' lines, where an installation's lines on other
  computers of the network appeared in every open terminal.
- IQL: `SET` on a router or bus sets a filter by a gas, a liquid or any kind of data by its id, as it
  did by an item, where it said it was set and stored nothing; one named that does not exist is answered "no item,
  fluid or gas named".
- Autocrafting: an order short of something with no recipe and none held says what it is short of and
  how much, where it said there was no way to make it.
- Quince OS: a program's bundle in Applications opened in the Seeker starts the program, where it opened
  an empty folder.
- A Mainframe that took up another place's network while that place's Mainframe was off no longer
  stands by for good once the other runs it again across a federated WAN line: with no line extending that network
  over its place, it lets the network's id go and runs its own network, so its Operations, its machines and the
  Network Interactor on its computers come back.
- Pattern Studio: an output's amount popup takes, under its amount, any chance from 1 to 100 percent,
  as the 5 of a rare byproduct needs, and a recipe sent from JEI keeps the chance of each byproduct. Right-click only
  stepped through 100, 75, 50, 25 and 10, and a transfer made every byproduct sure, so the network planned too few
  runs of the machine that gives it and the next step waited for what never came.
- Prophet YourIQL: KEEP, WATCH and FORGET name an item by its full id, by its short name from any mod
  (`tin_ingot`), or by the name the game shows (`KEEP Tin Ingot >= 128`), in any capitals and with or without quotes.
  A short name of the series, as the manual's own `steel_ingot`, answered that no item was called so. When two mods
  have an item of the same name, the one the network can make is taken, then the one it holds; otherwise the answer
  lists their ids.
- Programs: a Σ# script that is waiting for its next turn, or for what it listens to, reads as parked in
  the list of running programs. It read as finished while it was still up and still heard every Operation.
- Autocrafting: a pattern holding a thing the game no longer has, an item a later version took away, is
  left out whole when it is read, with a line in the log saying why. It was read back without that thing, as a
  recipe that made its result out of less, and the planner took it as the cheaper way: the job then fed a machine
  that had no recipe for what it got, and the order failed.
- A Standard or Advanced access point that cannot go where it is placed says why over the hotbar: it goes
  under a ceiling or on a wall, never on a floor, where the Legacy's and the Transition's stand on a desk; and it needs a
  solid face, which a cable in the wall is once a facade closes its face. It was not placed, without a word. The manual
  explains how its cables run inside the ceiling or the wall, through a facaded cable block.
- A phone or tablet held up with its battery flat shows its empty battery for three seconds, a red sliver in
  it and a plug under it, before its screen goes dark: its screen stayed black, as one broken would.
- A Crafting Interface that feeds its machine through routers with empty filters sends each input through
  one against a face of the machine that takes it: a liquid went to the first router on the cable, even the one on
  the item inlet, and the job waited there for good with nothing said.
- The Pattern Studio loads a machine's or a pipeline's recipe into the Crafting Interface chosen under
  Into when another interface holds it already, so a second machine can share the step: the button stood greyed out
  as "Loaded" while any interface held the recipe. With the first interface with room chosen, a recipe held anywhere
  still shows as loaded.
- A machine's console keeps what was said at it when its terminal is closed and opened again: the
  commands typed and the machine's answers are still there, as a desktop's programs are, where it came back a fresh
  console. What the machine says while nobody looks is there too.
- A piece that leaves a machine's loop before its end (a strip off the Packaging Line's belt, a board
  into a machine's mouth, a part set down on a board) no longer slides back, over its last moment in sight, toward
  where it shows again: it goes on at the pace it kept, or stays where it was set. Seen on the assembly lines, the
  Ceramic Kiln, the Large Scale Printer and the Packaging Line.
- The ore falling through a Crusher and the water raining in a Cooling Tower fall on and are gone at the
  bottom, as their approved models draw them: each lump and each drop slid back up to the top over one frame.
- A Crusher standing idle holds no ore: the lumps falling into it and those lying on its bars show only
  while it works. A Cooling Tower rains only while it works.
- `interac ops` keeps a space between an operation's id and what it does: the six-character id filled
  its whole column and ran into the word after it.
- A monitor showing a desktop in the world no longer asks its machine for anything: a Pattern Studio, a
  Crafting Manager or a Network Interactor open on a monitor in sight asked the server for fresh state a few times a
  second, as if a player were at the screen, and the server refused every one of them and wrote so to its log.
- A craft makes its bench steps while its machines work: a lithography station's tin nuggets for its
  next layers, made from tin ingots at the bench, waited for every machine of the craft to stop, which in a chain of
  steps never came, so the station stood still once the nuggets in stock were used up and the craft ended short. The
  Crafting Computer is claimed for each bench run beside the machines and let go of again.
- The chain machines' working loops no longer run backwards: at the end of its loop the Packaging Line's
  strips slid back where they started, and the assembly lines' boards and parts did, and in the middle of it a strip,
  a board or a part took the place of the one beside it and slid back to it. Each now moves on in its place, and the
  next one stands where it got to as the loop starts again. The Ceramic Kiln, the Injection Moulder and the Large
  Scale Printer had pieces that jumped back the same way, and no longer do.
- A craft restored after a restart while its machine steps ran stands in the Operations list waiting to
  resume, its steps in its detail, and can be paused or cancelled; it vanished from the list until it planned again,
  and a second save before then lost it.
- The Network Interactor's search starts empty on another tab picked: what was typed on one tab narrowed
  the next tab's list.
- A desktop's icons no longer light under the pointer through a window standing over them.
- `iql` at a command line hands the statement on as it was typed: a name in quotes, `'Kiln A'`, reached
  the language without its quotes and the statement failed.
- `interac list 9654` looks for 9654 in the names held; a number alone was read as an amount and the
  whole stock listed.
- A bus clicked onto a face of a block with cables on two of its sides goes on the cable that face
  touches: it went on whichever cable came first in a fixed order of sides, the one above among them.
- MC-NET's prompt with no space on it says `install interactor` puts one on from its disc in a drive; it
  named `netgetter`, a package manager MC-NET does not have.
- The Structure Projector and the Multiblock Builder call the chain's machines by their names
  ("Advanced Lithography Station") and no longer by the words of their ids ("Lithography Advanced").
- A monitor's screen opens whole on a small window: the interface's scale goes low enough for the frame
  round the glass, whose top and chin fell out of an 854 by 480 window.
- What keeps the recipe viewers off a Quince all-in-one's frame is its own face, not its era's monitor.
- The Injection Moulder shows a fan frame or a bezel it moulds, and that part's mould on its mould halves,
  as it shows a component's body: it showed neither, its belt and mould empty while it worked.
- Autocrafting: a machine job that gives up or is cancelled takes back to the network what it fed the
  machine and no recipe used, items, liquids and gases, so the next job finds the machine as it would have found it; a
  failed lead-acid battery left its lead and PVC in the Electrolytic Cell, and no other recipe of exact inputs ran
  there after it. Not while the machine still works a step, nor while another job runs on the same interface, and an
  input meant to stay in the machine, one that lasts many runs, stays.
- Craft dialog: a short ingredient is named by the raw thing behind it that nothing makes, not as
  "Missing 2 Polysilicon Rod - nothing on the network makes it" when a pattern makes polysilicon and the chlorine is
  what is short.
- Craft dialog: every recipe of an item has its card, one the dialog cannot describe too, so the card
  picked is the recipe that runs; one left out had moved every card after it onto the next recipe. A recipe picked
  there is the only way the craft makes the result itself, as the dialog showed it.
- Network Interactor: a click on an item puts the keyboard down from the search, so C opens its craft
  instead of typing into the search.
- Autocrafting: a machine's job no longer fails while the machine is still working a step longer than the
  pattern's timeout, as a wafer step of ten or twenty seconds did against the Pattern Studio's 200 ticks; the job
  waits as long as the machine says it is working.
- Pattern Studio: Burn, Save to disk, Load and Clear take a name, note or timeout just typed without Enter
  first; Burn wrote the timeout from before, and Clear left the typed name and timeout behind.
- Abandoned buildings: a working building's racks stand with their UPS charged, as its battery banks are;
  they stood at no charge.
- Abandoned buildings: a working building's computers show a picture. None of the eras' processors in
  them has graphics of its own, so each now holds a modest graphics card of its era (a VGA-256, a Vertex FX 5200, a
  Vertex 8600 GT, a Vertex GTX 550 Ti, a Vertex RTX 3060), which the chests may also give; and the Legacy computer is
  whole, its processor a Pentix 4 2.4C that fits its Socket 478 board.
- Abandoned buildings: a working datacenter works. Over each hot aisle hang as many Server Routers as their
  era's rack budget asks (five in the Legacy, one in the Advanced), each over its own length of the tray, so every
  rack is managed, where most stood outside any router's budget; its Mainframe stands in the hall, against its south
  wall facing the rows; the operations room's computers are on its network, and each drives its own screen and a row of
  the wall of screens, which stands a block off the wall with its cables behind it, where the wall was linked to
  nothing; the battery banks feed every rack, the Mainframe, the desks, the Chillers and the Cooling Tower; the plant's
  pipes meet the ports that take its water, the tower a block off the wall where its cold outlet was walled in; and
  its hall and its two rooms are lit by panels in the ceiling, where the hall was dark and the rooms unlit.
- Abandoned buildings: a working supercomputing centre works. The fabric runs behind each row of racks,
  where a supercomputer rack takes it, where it ran over their tops and joined none, and the HBW Interface at its east
  end joins every node to the network of the Mainframe under it and of the control room's computers; the Cluster
  Management Computer comes up, where it stood off and on no network, and drives its two screens and the
  visualisation wall, which stands a block off the front with its cables behind it; the racks' water runs from each
  CDU over every rack's inlet and back from its outlet, the chilled water between the CDUs and the Chiller and the
  condenser water between the Chiller and both towers, each dyed apart and at the ports that take it, where the runs
  met no port and the hall's loop joined the yard's; the battery banks feed the racks, the CDUs, the Mainframe, the
  desks, the Chiller and the towers; and panels in the ceiling light every room.
- Abandoned buildings: a working building's Mainframes and rack servers show a picture. A Mainframe's board
  and the Legacy server's drive no screen by themselves, so each now holds the plainest graphics card of its era that
  its board takes.
- Every fan turns real blades: a case fan's, a cooler's and a radiator's, and the fans of the ASIC
  Forges, the Prosa i3 MK3's head and the Russet towers, are seven wide plates pitched about their own line, as a PC
  fan's. They were flat strips lying in the fan's face.
- The Russet Pros' heat sinks are made: the Transition's at the Transition electronics bench of 4
  aluminium sheets, 2 copper rods and a thermal paste, the Standard's at the Standard bench of 6 sheets, 4 rods and a
  paste. Passive, with no fan of their own, they had no recipe.
- A mining rig's riser no longer tells how to take its card off whenever the player looks at it: the hint
  shows when a click without sneaking finds a card seated there, which a sneaking click with an empty hand takes off.
- Fluorspar is good for something as it is mined: the Crusher crushes its ore, in any rock, or raw
  fluorspar into 2 fluorspar dust, the dust the chain's hydrofluoric acid, liquid crystal and calcium fluoride take,
  with a fluorspar crystal one time in ten. Nothing took the ore or the raw before, so a recipe viewer showed no use
  for them.
- The abandoned buildings' monitors look into their rooms, the way the computers beside them on their
  desks look; every one of them was turned to the wall, its screen hidden.
- The page of a chain machine's multiblock in JEI, EMI and REI shows its terminal again, in the shape and
  among the materials: it named the terminal the machine's becomes once formed, which has no item, so the page left it
  out. It names the Machine Terminal a player places there now, and the Structure Projector's ghost asks for it too.
- JEI, EMI and REI show the recipes of a chain machine by the machine itself, drawn as it stands formed and
  made small enough for a slot, where they showed one of its parts: the Advanced Electronics Assembly Line's recipes
  showed its placement head, the Crusher's its roll. An assembly line's recipes still show the Electronics Workbench
  first, whose recipes they are. Each machine's picture is an item of its own, its guide entry's too, in no creative
  tab, and places nothing.
- Disks: a partition asked for with a size past what a number holds is refused, where its size wrapped
  round and it was made; a partition named by a number past any partition's names none, where the command acted on
  the one the number wrapped round to; and formatting another disk that carries a system no longer takes a
  Mainframe's installed services with it, which only the disk it starts from does.
- An Electronics Workbench goes on with the part under way when its chunk loads again, where it started
  the part over.
- Σ#: a value sent on a channel, written longer than it weighs as a list of numbers is, reaches the
  programs hearing it, where it stopped the server's tick, and one written past 128K letters is refused where it is
  sent, as a generic component's is; a text too big for the program stops it before it is built (`Text.Format`,
  `Text.Replace`, `Regex.Replace`, a `StringBuilder`'s `Append` and `ToString`), where it was built first and could
  run the server out of memory; a pattern read reads at most 16M letters a call, and one nested too deep to compile
  stops the program; a system registers at most 64 services, and a program watches at most 64 things at once.
- Teracoin: the first window of blocks is timed from the first block found, so a world idle a long while
  meets quick blocks as quick; a wallet whose file cannot be written leaves no address behind; a name already taken
  in a folder written with its slash is seen as taken; and two miners off any network standing at the same place in
  two worlds are told apart.
- On the classic Quince systems, a question or a note is their own alert, the stop or the caution sign
  beside the words and the round buttons along its foot, where it was the dialog of the other desktops.
- Every desktop's launcher stays on the screen however many programs are installed, where Frames 95's,
  XP's and 7's, KDE's, Cinnamon's and the period desktops' ran up past the top of the screen. Frames XP's left column
  holds the programs it has room for, and All Programs opens beside the menu the list of every program, in as many
  columns as it needs, where it opened Settings; Frames 7's left column holds what it has room for and its search
  finds the rest; the other launchers' lists scroll with the wheel, a thumb at their side.
- Disk tools: Disk Management and the KDE Partition Manager show their status bar along the foot of the
  window, which the window cut off, and open big enough for three disks, their columns spreading across a wider
  window. Disk Management's disks show their picture and say they are online, and each volume has its picture; the
  KDE Partition Manager draws each partition as wide as its share of the disk, filled as far as it is used, with a
  padlock beside each mounted one and the drive's picture beside each device; GNOME's Disks rules off a disk's name
  from its details; as the real tools did.
- The Disk Defragmenter opens big enough for all it shows, where the window cut it off: the status bar
  along the foot on XP, and on Frames 10 and 11 the right of its list of drives and the button under its schedule,
  whose columns keep to the list and their headings to their columns.
- Installers: a disk the installation is set to erase, as one formatted at the firmware is, is listed as
  one stretch of unallocated space, as the installation counts it, where it still listed the partitions it would lose
  under words about free space; under a disk that holds nothing, which the installation lays out afresh, Frames 7 to
  11 say Next erases it, where they said it made a partition of free space and left every other partition; and the
  sizes in their table keep to their columns on a big disk, where they ran into each other. The text setups of Frames
  95 and XP are in the grey of their screens and underline their heading, as theirs did, and FreeBSD's menu of its ZFS
  pool offers Select and Cancel, as bsdinstall's did, where it offered OK.
- Frames' notice as its UPS takes over says the UPS carries the PC, on one line.
- Swap: the Task Manager's Memory page names the kind of memory after its size ("32.0 GB DDR4"), and
  top, when part of a program is in swap, ends with what that costs on the disk it is on and the program it slows the
  most.
- Teracoin: the Crypto Wallet and the Mining Panel are written in their desktop's own text, their headings
  and the balance larger and their tabs roomier, as their designs draw them, where every line was in the small type;
  they open big enough for it, the Print tab lays its prices three to a row with the order beside them, and their
  tables' headings no longer offer a sort that sorted nothing.
- A Mining Pool on a server nobody has named goes by the server's name on the network, where the Mining
  Panel said the network had no pool, the miners and ASICs listed it with no name and `miner status` said it ran on
  nothing ("on , fee 1%").
- A mining rig's cards stay on its risers while its screen is open, where opening the screen counted none
  and they went out of sight on the rig in the world until a card was next seated or taken off.
- A terminal window shows what a tool in front asks in the player's language, where it showed the
  question's key ("jsc.miner.press_q" for the miner's Press Q to stop); and the miner opens in Blockwright's gold,
  where it opened in a red, and counts "1 minute" since a pool's last block, where it said "1 minutes".
- The Backup Service backs up Teracoin wallets: the Back up tab offers them beside the system images, with
  the computers that keep one, and a restore puts a lost wallet's file back where it was, with its address.
- The Backup Console is written in its desktop's own text and opens big enough for it, where every line was
  in a type smaller still than the small one: its jobs' table keeps a column for what each job keeps, where it was
  squeezed to a letter, the buttons stand under the jobs, and the tables take the columns of its design.
- The Messenger's Kept conversations window lists its conversations in rows as tall as its design draws
  them, with room round its words and buttons, where the rows were squeezed together.
- A scanner's window shows the page under its glass as it is read, the light bar running down each page,
  where it filled the preview over the whole scan and showed nothing of a map or an enchanted book until it was done;
  a printed sheet, a map and an enchanted book each have their own paper and ink. Its header names the scanner in its
  era's accent and says which page it reads ("PAGE 3 OF 12"), what it makes and its pace sit in readouts, Scan stays
  lit while it reads, a map goes by its number, and the window takes the places of its design.
- The Extended CD Drive's window says what disc it reads by the disc's own kind and its size ("CD-ROM,
  120 KB", "DVD-ROM, 3.9 GB"), where it gave only the format and called any disc under a megabyte "0 MB"; each
  writing tray is a row of its own, the window is headed by the tower's name in its era's
  accent without the era, Copy stays lit while it copies, the formats it writes fit their readout ("CD, DVD, BD"),
  and the window takes the places of its design.
- Easy Disc Creator's Disc Copier is drawn as designed: Roxa's band over its Copy tab, each drive chosen
  from a list that says what every drive holds, a line under each field saying what the chosen one holds ("Plant
  backup: a CD-RW, 150 KB of 700 MB", "A blank CD-RW, 700 MB: room for the copy", a music disc's song and length),
  the speed with how long the copy will take, and the copies in a list; it opens with the first disc and the first
  blank already chosen. While it copies, the steps done are green and Frames XP's bar fills in blocks, as Frames
  XP's progress bars now all do. Its messages are boxes with the error mark, or the blank they ask for, beside the
  words. Names of discs and drives are in the player's language, where they were in the server's.
- A copy between two drives is written at the blank's own speed, as Easy Disc Creator says, where it was
  written at the speed of the disc copied. A vinyl copy waiting for its blank shows its recording done and its cut
  waiting, where it showed a disc copy's steps, and names the song recorded without its file's extension.
- The Standard Soundfoundry's Vinyl page answers its clicks, where Record, Cut, Eject and the choice of
  a recording landed off the page and did nothing. The page shows the drive's record beside its lines, its entry in
  the sidebar is a round record, and a cut says which disc it gives back ("Music Disc, C418 - cat").
- The classic Soundfoundry shows a vinyl recording on its own display, the record lamp and the time
  recorded with the song marked "*** RECORDING"; its level meter is green to yellow to red, and the path a recording
  is saved to fits the VNL plate, its first folders left off.
- The Large Scale Printer's window is headed by the machine's name in its era's accent, where it gave its
  terminal block's; an enchanted book queued before the server turned their printing off says "off on this server"
  in red, as the Enchanted readout's "off" now is, where it said it was waiting; each queued book sits in a slot, and
  the window takes the places of its design.
- The Print window lists a computer's Large Scale Printers first when the document is a book, the first
  of them chosen, where a book went to the first page printer unless one was picked; the printers are listed in the
  desktop's own text, where it was the small one.
- The touch keyboards of Frames 10 and Frames 11 are the size their design draws them, a third bigger,
  their keys easier to touch; and the typing line of a wall of touch monitors says it types into the touch wall.
- Racks and servers: a datacenter section's Diagnostics tab in the Cluster Manager is drawn as designed,
  in the desktop's full text, its figures a third larger, the last hour on a fine grid under a legend of swatches,
  and the alerts' header on a band; it keeps the whole chart, four alerts and both notes in a maximized window. A
  section with one rack or one server says so in the singular, where it said "1 racks" and "1 servers".
- The Craft Planner shows a plan the network falls short of whole: each stage at all its runs and each
  ingredient what the plan needs against what the network holds, so the red Missing pill names what is short and
  Craft stays greyed while it is, where the plan was cut to the stock, offered to craft only part of it, and said an
  item whose raw material the network had none of could not be crafted. While Craft is greyed, Print is the window's
  default button. The printed list lines its three tables up on one column with each figure right-aligned under its
  head, and dates itself from Day 1 as the desktop's clock does, where it said Day 0 on the first day.
- Quince: the startup disk's icon opens the Seeker on what the disk holds, where it opened on an empty
  folder; quinceOS and Quince OS X Server draw Quince OS X's program icons in the Dock and on the desktop, where
  most were plain stand-ins; the QuinceTime Player has its place and its icon in the Dock, after Preview; and an
  all-in-one's name, light and vents stand under its glass as its face is designed, clear of the qRusset G3's
  striped foot, which shows its shell's two tones side by side.
- Quince: New Window and the Go menu's Applications and Utilities open those folders with what they hold,
  where they opened empty; About This Computer names each program as the desktop does (TextPad, the Seeker), cuts a
  long name short of its size, stands tall enough to keep the line under the bars in sight, and credits Quince
  Computer, Inc.
- Quince: the bomb of the Quince System and Quince OS 9 and the grey page of Quince OS X and quinceOS
  show over the desktop the system went down on, where they were drawn behind it and the player saw only the
  stilled desktop with no Restart to press; Force Quit Applications names each program as the desktop does, where it
  wrote the window's key, and breaks its bold first line within the window.
- Quince: the Quince Store features the programs with windows of their own before the services behind
  them, shows three rows of them in its window as designed, and cuts a long name or house short of the next column,
  where names ran into each other and off the window; the menu bar keeps its menus clear of the clock, leaving out
  those that do not fit beside a long program name.
- Quince: quinceOS Utilities breaks each choice's line within its window, where the lines ran past its
  edge, and draws a disk or the fruit on each choice's tile, as designed.
- Quince: the classic installers cut a long disk name on their desktop short of the glass's edge, where
  it ran off the glass.
- Settings lists a computer's programs in the order they were installed, where the order changed from one
  time to the next, and its Programs page scrolls when there are more programs than the window holds, where the
  last ones ran off the window.
- A peripheral cable plugs into a Lithography Station's Peripheral Port, so a station of the Legacy on
  works through its computer.
- The Network Interactor's Operations tab gives each Operation its own state, where it read the states in
  another order and showed a finished Operation as waiting and a running one as failed.
- The Exa and the Singularity draw what the Advanced draws: the supercomputer rack, the server rack, the
  speaker and the Pattern Encoder's USB-C took the Standard's look in those eras.
- `man` at a UNIX prompt finds an entry of the manuals written in Markdown again, the Core's among them,
  by its name or its English title.
- Crafting: a pipeline whose stage times out or ends short stops there, as a partial craft saved as one,
  where the next stages went on with what was not there, and its record counts what its last stage made, where it
  counted the stage's number; a bus's baseline drops when a machine's held items leave, so later outputs are
  credited; a plan's fluid and matter inputs are named and counted as what they are, where they read as Air with
  nothing in stock; a recipe the Crafting Manager loads from a file written by hand is mirrored as the computer writes
  it, so taking it out of the ROM takes its mirror too, where the mirror stayed and another was written beside it; and
  the planner says what a recipe lacks when none of its runs can start, where it said no recipe made the item.
- Operations: a SELECT or MOVE into another computer or Server stops once that machine is broken, where it
  went on taking items out of the network into a store nobody kept; a server or bus whose chunk is let go waits for
  it to load, where the network took it for gone; Storage Insights lists a bus's faces within what its reply carries;
  the Network Manager's log lists the newest Operation first, where it listed the oldest first; EXPLAIN ANALYZE on a
  SELECT runs the SELECT; and IQL orders a column of numbers and words the same way every time.
- Prophet: a craft that made less than asked is asked for again for what it did not make, where all of it
  counted as on its way; and the crafts it has under way are saved with the Mainframe and taken up again after a
  reload, where it forgot them and ordered them twice.
- The gateway runs a program at no more than the host's priority ceiling, watches at most 32 names a
  computer and refuses a chemical nobody knows, and says nothing of stock when it is turned off, where it said there
  was none.
- Files and disks: deleting the entry of a whole medium deletes nothing, where it erased everything on
  it; a restore writes through the disk's own checks; an archive refuses a file named only with spaces, where every
  file after it came out holding the wrong bytes, and one that does not unpack whole gives nothing back; an archive
  written by hand no longer weighs nothing by claiming recordings too large to add up; and a project named after a
  reserved word (`class`, `using`) is refused, where its first source did not compile.
- Systems: a machine standing at its self-test with its system folder deleted goes on to a disc put in
  after, never into the deleted system; the Linux desktops list their disk tool, KDE's Partition Manager and GNOME's
  Disks, in their menus, where it had no launcher; an installation keeps the disk it was prepared on once its copy
  begins; the drive a player's packages are installed on, listed and removed from is the system's; and a program
  handle on another machine needs that machine running and allowing remote programs.
- Firmware: the storage page shows the array the machine has, where it showed none, and a change to an
  array in use asks for Enter a second time.
- A Mirror shelf holding a package larger than a save's longest text is saved whole, where the world's
  save failed; a playlist deleted in one window is not made again by adding to it from another; and a broken Import
  Bus gives a fluid or chemical it held back to its source, or to its network where the source takes nothing in on
  that face, where the fluid was lost.
- A machine started again after a rebuild comes up cold, where it came back with its old desktop; a
  program's recording of unknown length keeps its voice to the end; and a monitor's Console heading shows a running
  tool's output.
- Payloads stay within what they carry, where a player was disconnected: a rack server's long name on This
  PC, a process name up to a job's length, a wallpaper's long path, and a Crafting Manager removing more recipes than
  one message holds, which it now sends in turns.
- Windows: a second Settings or Storage Insights window gets its own answers, where only the last opened
  did; closing an editor or ISMS tab left of the one in front keeps that one in front; a text window's pop-up list
  scrolls to its pick; a restored desktop gives each window of a program its own place; a click on a zoomed editor
  lands on the row under it, Replace All marks the file changed, and checking one folder keeps the problems found in
  the others; the Virtual Studio reopens a recent folder with a dot in its name as a folder, builds nothing for a
  library, and refuses a new project over a solution that is there, where it wrote over its files; and the Crafting
  Interface's Software tab wraps its statements instead of cutting them.
- The Pattern Studio says the disc is out after it was ejected, where it said the bay was empty; the IQL
  script picker lists every script on the system disk; and the Cluster Manager reads unloaded racks without loading
  them.
- Shells: `head -n 20 notes.txt` and `tail -n 20 notes.txt` read the file, where they read the count as
  its name; `export A=1 B=2` sets both names, where B went into A's value; crontab refuses days it does not know,
  where a list it misread ran every day as part of the command; a machine's jobs count against its memory, so it
  holds no more than its memory allows; `cluster install` says a second install is refused while one runs, where it
  said it had started; a terminal tool that fails as it runs lets go of the terminal, where it failed again every
  tick and took the machine's tick with it; and an installer's fdisk refuses a partition that would run past the last
  sector the table leaves usable.
- IQL: a clause said twice is refused, where the second replaced the first, an IF or a WHERE among them;
  LIMIT takes one row or more, where LIMIT 0 returned every row; MAX JOBS past what a count holds is refused, where it
  wrapped round to another number or to none; and a bus's TIME BETWEEN refuses minutes, where 18:30 was quietly 18.
- Sigma and Sigma#: an element or a field written as a value answers what was written, where an element
  answered nothing and a field's object was worked out twice; a floating comparison with NaN is false and -0.0 is
  0.0, as IEEE 754 has them; an error after a hundred warnings is still reported, so the program does not build; a
  method that takes a struct by its address has room for it; two caught locals of one name in sibling blocks are kept
  apart; a lambda in a field's starting value that keeps the variable of the lambda around it is refused as not built
  yet, where it read nothing; a type argument with a dotted name is read as a type; null no longer fits a struct, nor
  may one be locked or disposed; a delegate made on an object runs the object's own override; completions inside a
  nested type find that type; a package file marked with no last line and holding none is refused, where it failed
  to read; and renaming a program over and over keeps only its last name in its memory.
- The anvil card names an item put on it after another as itself, where it renamed it to the name typed
  for the one before and charged for it.
- Music: a song brought again to a nearly full disk lands on its own file; a computer switched off while
  it played no longer says its voices were taken; a playlist keeps a song a line, and as many as it holds; an
  operator's catalogue reload is always answered; and a data pack's albums under the namespace "config" no longer
  take the place of the server folder's own.
- Buses: the per-item max is marked as set by whoever set it, apart from the keep; an Export Bus whose
  filter or tags change sends by them from its next send; a second click on a condition's or a tag's remove takes
  off nothing more; and the Crafting Interface's most jobs and routes go a step from what the interface holds, so
  quick clicks all count, its Software tab naming each setting in the player's language.
- Gateways: the budget shown counts the ticks a gateway rested as spent on nothing; the header counts
  every Gateway, not the sixteen the rail lists; an operation is looked up by its id for an hour after it settles,
  as documented; a Gateway at the world's origin shows its detail; and a second Gateway Manager window is kept up
  to date.
- Peripheral links: a cable beside a device is passed through only once it is known to lead on, so a
  link along it is found.
- Start-up and terminals: the start-up chooser keeps its pick on its row when a volume goes; the
  self-test bar of a screen left open for days stays whole; the Command Prompt keeps the lines of the last 64
  machines, where it kept every one visited, and shows a selection made forwards over repeated text from its real
  end; the installer's Switch Disk goes to the first disk when none was chosen; and text past sixteen bits, an emoji,
  keeps the letters after it in their cells.
- Programs' saves: two windows saving at once each hear how their own save went; the Editor and Paint
  keep a page changed after its save was sent marked unsaved; the Archiver opens only an archive it wrote; and a
  Code editor's file with a path too long for a disk says so instead of waiting.
- Desktop programs: two System Monitors or Task Managers of one machine both stay up to date; a program
  refused for memory is closed at once; a program opened again with its machine's layout is listed once, and one let
  go with an old layout is closed; the Trash picks no hidden row; the Application Manager opens no icon it did not
  draw; the Settings scale steps the right way from a size it does not list; a command a finished one queues waits
  its turn; and Tab moves between the fields of a program's window.
- More desktop programs: Exposure's outline is read again for a file opened again and goes to the
  declaration it names; the Help viewer's Home opens the book it opened on, a link to another book's page opens it
  there, and find-next from a chapter starts inside it; the profiler keeps the rows being read in place; Recent
  Files lists no path that would read back as two; the Network Interactor keeps a search with a ; in it; the
  Network Manager and the Cluster Manager drop a filter or a selection for what is gone, or keep a click made
  while an answer was on its way; Prophet's console never scrolls past its lists; and a program's file dialog
  opened in a window behind another is answered.
- Monitors in the world: up to 512 faces are kept while in sight, where past 48 they were built again
  at every picture, losing their windows and their moving parts.
- Recipes: two pipelines that end in the same thing by different ways are two recipes; the catalogue's
  dots plan with the machines' recipes too, as the plan does; a recipe's mirror never writes over another's; a
  recipe moved to a card that will not take it stays where it was; and a recipe named twice in one removal is taken
  off once.
- Prophet: a watch that crafts to a level counts what its own crafts still bring, so it no longer asks
  twice for the same gap; and an interval past the numbers a console sends falls back to the default.
- Storage: an External Storage Bus counts a bucket of a liquid or a gas as an item's room, as its free
  room is counted; a disk's drive letters start at D: with no system disk, C: staying the system's; and a computer
  broken while its upload was on its way hands what came back to the player.
- Files: a copy between two other machines goes at the slower of their cables; a move that replaces a
  file on the same disk puts it back if the move does not go through; and a folder read for a code editor stops
  short of what one reply can carry.
- Installers and automation: an installer restarts only from its last page; a copy begun from a found
  installer still counts as found once it is re-timed; a job made again under its name starts afresh; and an IQL
  script job takes IQL files only.
- Messenger, clusters and more: a Messenger window whose service has gone is told so; the Cluster
  Manager says moving only of a move that started, and keeps the Mainframe in a long list of destinations; a
  printed picture's last row and column keep their ink; a disk's size just under a terabyte reads 1.0 TB; the
  Soundfoundry share shows two bars for a cable of no speed of its own; a playlist's song chosen past the numbers
  plays nothing; Professional Larper also asks for screenfetch on Linux Mint and OpenBSD; Network.Computer("") finds
  none; a player-written system's banners credit its author; run or open at the prompt says a program opens from
  the desktop; and a Server's parts are not taken in or out of one no longer held.
- Recipe viewers: a recipe of more slots than the Pattern Studio holds, or with a very long id, comes
  over instead of failing to send.
- Systems and their disks: Quince OS 9 keeps its scans and wallets in Documents, not in a Documents
  inside it; the start-up menu keeps the firmware setup and the chosen system when it has to leave systems out; a
  player's system with a very long reboot delay waits all of it; a copy given another extension takes the kind it
  names, as a rename does; the Recycle Bin says when its index is full rather than that the disk has no room; a name
  on the system disk starting with media: or net: is refused, as it would read as another volume; a disk swapped
  under the prompt leaves no folder or ssh target of the last one behind; and a server cabinet that has left the
  world reads as holding nothing.
- The prompt: du gives each thing's size and a total; interac lists by name from everything held, keeps
  its panel's numbers whole on a narrow glass and acts on the thing picked when two share a name; the MC-DOS Shell's
  tree shows the folders inside the folder looked at however deep it is, and its search reads up to 1,024 folders;
  MSD changes only a port it draws; sh refuses an arrow naming an empty name and an arrow on a command in the middle
  of a pipeline; an empty file reads as no lines, and a last newline starts none; a hidden answer a tool was given is
  not given again after the world is loaded; and the calculator says when a power or a number is not one.
- Settings and IQL: an accent colour written with a sign is refused; an IQL job's trigger is the same
  whatever the case its name is written in, and a trigger word inside a name is not taken for the trigger; and SET
  BUS refuses a second setting written after a filter's list instead of filing its words as items.
- Installing by hand: fdisk refuses a partition number or a first sector it cannot give, and a size
  written with a point or counted back from the end, instead of misreading them, and a size in P is petabytes;
  mkfs refuses the mounted root and the mounted EFI partition, and a disk given a GPT label before any partition;
  a place of the medium counts as bound into the new system only when it is bound under its root; and chroot needs
  the root mounted.
- Sigma: completion offers nothing after a finished using; .5, 10.ToString(), -2147483648 and
  -9223372036854775808L read as they do in C#; an editor paints a string's whole width, and a mistake quotes it as
  typed; a backslash ending a line leaves the string unclosed there; a lambda may keep a variable a lock declares;
  a package pasted with Windows line ends reads; a very long run of operators or of calls is refused as too deep
  rather than taking the compiler with it; -= takes off a combined handler as a whole; a listing's instructions
  after a field are said to be outside any method; a project may not be named Script or IScript; and a startup
  script that leaves an era out is told the eras there are.
- The ISMS profiler: a trace started again from its own handler goes on hearing the network, and a
  completed statement shows no length rather than nought ticks.
- Frames 10: the taskbar's search box shows what is typed into it, its end in sight when it is long, rather
  than the line it waits with.
- File explorers: the count of what a folder holds counts the stored items' folder with the rest, as every
  icon the window shows.
- MC-NET Setup: its first page says it makes the machine the network's MC-NET server, with no wrong article.
- Drives: looked at, a drive says the newest peripheral cable its port takes and the computer it is linked
  to, or that no computer reaches it on a cable it takes. A Floppy Drive on a Standard computer's own peripheral cable
  stayed unlinked and nothing said why: its parallel port takes the Vintage peripheral cable or an older one, which a
  newer computer takes too.
- Command Prompt: a network system with no operating space installed says "netgetter install interactor
  puts one on." with one space before "puts", not two.
- Mainframe Console: a program installed at its prompt shows its bar to the end and says it is in, as at a
  Command Prompt, rather than stopping at "Setting up".
- Autocrafting: a Crafting Receiving Bus on the item outlet of a formed machine, as every chain machine is,
  ties itself to the Crafting Interface or the routers on the same machine's inlet. It looked only at the very block it
  faced, so it never credited the job, the output stayed in the machine and the craft failed on its timeout. Two
  interfaces, or two routers, on ports of one formed machine count as one machine too.
- Pattern Studio: a cell's tooltip says "1 item per run", not "1 items".
- Autocrafting: a craft planned on stock that other orders used before it could reserve it has its network
  make what it lacks, straight into the craft, and goes on. It waited on what was gone until it timed out, and so did
  every order planned at the same time on the same stock, none of them able to start. What nothing on the network
  makes, and a tool a machine has on loan, it still waits for: they come back, or come from a federated network.
- Autocrafting: a craft is planned however many steps deep it goes, up to 64. The planner stopped at 16 and
  called the rest missing, so a part whose materials lie many steps deep, as a chip's from its ores, could never be
  asked for.
- Autocrafting: the craft popup's estimate counts what the network crafts first. For a machine's recipe it
  counted the last step alone, so a chip made from its silicon wafer said only its packaging's time.
- Chip fabrication: a liquid or a gas a wafer's step does not use stays in the machine's tank and stops
  nothing. A Plasma Etcher kept stocked with acid for an older era's wafers etched no Advanced wafer with its chlorine
  and argon, and said NO INPUT; the other way round too.
- Portable devices: a device switched on draws nothing on that tick. Picked up on a tick when a step of
  drawing fell due, a new one came out a step short of full, as if it had been on for that step.
- A chain machine's port labels stand inside their panel's frame, at the depth of its wall, where they
  floated off it; photoresist is labelled PR, where its name ran into the arrow.
- A processor under no cooler heats by itself while it works, slowing from 90 °C and stopping at 100 °C,
  whatever its case or its cabinet cools; the assembly screen says so over a bare seat. Quince's all-in-ones, whose
  maker built their cooling in, are the exception.
- An access point fixed to a ceiling or a wall hangs from a cable block that brings it a line it takes,
  bare or behind a facade, as well as from a solid face.
- A plan feeds a recipe's byproduct that comes only by chance from what it expects to get, planning those
  ways after the ones that make it for sure, and runs them again when they come out short.
- A bus's screen and the Crafting Interface's open in their era's look from the first frame, where they
  showed the Standard's for a tick; a computer's screen opens with its windows already open, where its desktop showed
  bare for a tick.
- A desktop's hints stay up while the pointer moves over the same thing, where they came up again at
  every move.
- Installing Quince OS X on a Standard machine no longer disconnects its player: the installer carries
  every file system's name to the screen.
- The Network Manager lists a WAN Gateway Computer as a WAN gateway, by its name, where it said a PC,
  unnamed; and the Network Interactor's Federated tab cuts a long caption before its count and fits each card's lines.
- The Mainframe's Operations columns take the room their figures need, so DONE no longer runs into its
  count past 1,000; a failed start's box grows to hold its last line.
- A craft on a network whose storage has gone dark says so while it waits, and fails for that reason,
  where it waited without a word and then blamed a lock another Operation held; the network's log says that the
  storage of a server that stops suddenly left with it, and that orders needing it wait.
- A machine step whose Crafting Interface feeds no machine says so on its order while it waits, where it
  waited without a word for good.
- A Prophet KEEP whose craft makes nothing waits twice as long each time before it tries again, up to
  sixteen times as long, and starts over once a craft makes something: one that failed every half minute filled
  the Mainframe's log and hid everything else.
- The Network Interactor's craft window breaks a missing item's line onto two rows where it cut it
  mid-word, and says the item is crafted first rather than "before the stages start" for a recipe with no stages.
- The Frames 11 installer opens on its welcome page, where its first page said "Setup is finished."
- A machine step whose machine stops for a fault of its own says which on its order ("stopped: No
  energy", a blown fuse, overheating), where it said the machine had stopped taking anything.
- A craft's machine step shared among several machines waits while another of its machines is at work,
  where the one fed first took all its craft had and the others, given nothing, were given up on as machines that
  stopped taking anything, failing the whole order; one given up on for an input that never came says so.
- A craft waiting for what another craft holds, or for a Crafting Computer another uses, waits while
  the network's other crafts are at work, and gives up only after a whole wait in which none moved: a large order of
  many crafts failed after a minute, its crafts given up on one after another while the others worked.
- An order in progress when the world was saved is planned again a few seconds after it loads, the way
  an order is planned, with what federated networks give it, and is written down as failed, saying why, when nothing
  makes it any more: one that could not be planned at the very moment the world loaded was lost without a word.
- Blocks aboard moving structures, a Create train's among them, work as on the ground: a
  click on one reaches it, where the train took the click for its own carriage behind the block; a menu or a desktop
  shown on a monitor aboard stays open, where it closed as it opened; a monitor's or a case's screen aboard shows its
  machine's picture, and a ship's cabin its readings in flight, where they stayed dark; a model of the Core's aboard
  moves as it does on the ground; and a part standing in the world, a structure's hands or a zipline behind a block
  aboard no longer take the click meant for it.
- Sigma: a program that declares an interface builds, where the compiler failed as such a program became
  whole, taking the game down from the editor; and a call made through the abstract class that declares a method
  runs the method of the object's own class, where the program was refused as it loaded ("nothing answers").
- Logistics Uplink: a Packager is told it may take only what the network gives it, never what a craft
  holds reserved, where with a craft holding much of an item it could pack more than left the network.
- Logistics Uplink: what it orders from Create goes to the address on its Packager's sign, where it went
  with no address, so its packages never reached the Frogport that waits for them.
- Portable Computational Interface: its connector aboard a Create train is lit as the day around it,
  where it was drawn black.
- Portable Computational Interface: its connector is drawn whole, where it was drawn inside out, its near
  sides missing and its far ones showing through as loose plates; and docked, the steel clip over the joint is drawn,
  where a player never saw it.

## [0.5.3a] - 2026-11-04

Codename: Boron.

### Changed
- Programs: Virtual Studio and Virtual Studio Code have new icons, nearer the studio and the editor they
  stand for: Virtual Studio's knot in white on its purple plate, and Virtual Studio Code's ribbon in white on its blue
  one, in every desktop's look.

### Fixed
- Programs: `install` at a prompt takes a program by the package name its disc shows, as the package
  managers do: `install kde-plasma` installs KDE Plasma and `install mines` the Minesweeper. It took only the
  program's id, so every program whose package name is not its id was "no such program" by the name on its disc.
- Monitors: A program left open at a computer is still drawn on its monitor in the world after the world
  is left and joined again. Its window was drawn empty, white on the lighter desktops, until the computer's screen was
  opened.

## [0.5.2a] - 2026-10-14

Codename: Boron.

### Changed
- Racks and servers: Every storage server has two expansion slots, so its storage card has room beside a
  graphics card, which a board with no video of its own needs for a monitor. Only the Legacy storage server had two;
  the others had one, and a graphics card in it left no room for the Vaultis Array or the Vaultis Cache.

### Fixed
- Redstone Interfaces: A Redstone Interface placed facing up or down stands in its own block, its lens
  toward the block above or below it, without its feet. It turned on the bottom of its block instead and lay half
  inside the block under it. Its back is closed too: the gland where the cable plugs in and the bends of its wires
  showed their insides.
- Cases and parts: The fans of the cases, the coolers, the processors and the graphics cards no longer
  flicker where their blades cross, and a card or an M.2 drive no longer flickers along the edges of its slot. In the
  Advanced High Performance and Aesthetic cases, the frames of the two front fans no longer flicker against the water
  cooler's radiator behind them, and their outer sides are closed.
- Buses: The arrows on the External Storage Bus no longer flicker where the two of them meet.

## [0.5.1a] - 2026-10-14

Codename: Boron.

### Changed
- Hardware: A motherboard's tooltip says whether it drives a screen by itself: a server board has a screen
  output of its own, for its console, and every other board needs a graphics card, or a processor with graphics, for
  a monitor. The manual's page on motherboards says so too, and what to do when a card will not go into a server.

### Fixed
- Programs: A server in a rack runs Σ# programs as any computer does, each server its own: `sigma run`
  at its prompt starts one there, where it said the machine could not run programs, and a script runs on by itself,
  listed and ended by its number with `sigma ps` and `sigma stop`. What a server runs is kept on its Server item with
  the rest of its run, so it is still running when the world comes back, and it ends when the server is switched off,
  restarted or pulled out of its rack. A server's programs reach its drives, its network and the operations they ask
  of it; Gateways, Redstone Interfaces, sound and windows are still a computer's alone.
- Cases: The water cooler of the Advanced High Performance and Advanced Aesthetic cases lays its radiator
  across the two fans at the front, behind both of them, with its tubes coming down to it from the pump. It stood on
  end behind one of the fans, well above and below them.
- Assembly: Once a board is in, the window of a computer or a server draws only the slots the board and
  the case wire. The others were drawn dimmed and looked like slots waiting for a part, but took none, so a card held
  over one went nowhere without a word: a storage server whose one card slot held a graphics card seemed to have five
  more. Before a board goes in, every slot still shows dimmed where its part goes.

## [0.5.0a] - 2026-10-13 - The Start Me Up Update

Codename: Boron.

### API
- Versions: J's Core's API is at version 4 and J's Computers' at version 7. Everything this release
  adds to either, or changes, carries `@ApiStatus.Experimental`: it keeps the mark through this release and loses it
  when the next cycle begins. Each mod's API is now kept line by line, every type and member a mod can reach with the
  version that brought it, and the tests fail when the code and that list disagree; `docs/API.md` says how.
- Added: `ComputersRegisterEvent.graphicsProgram` and `JsComputersApi.registerGraphicsProgram`: a program
  whose windows draw through a surface says so on both sides, so the server counts the video memory they hold too. An
  ISA or a file opener registered after the game has loaded is refused with a line in the log.
- Added: `IsaSpec`, `ComputersRegisterEvent.isa` and `JsComputersApi.registerIsa`, which take over from
  `ArchitectureSpec`, `architecture` and `registerArchitecture`.
- Added: `EngineDef`, `EngineCapability`, `ComputersRegisterEvent.engine` and
  `JsComputersApi.registerEngine`. A mod registers a Network Operations Engine by its package (a program registered
  like any other), the dialect it speaks, the version it ships in for each age of Mainframe and the extras it offers;
  until it brings a planner of its own it plans the way the Midsoft IQL Server does. Its package is of the new kind
  `ProgramKind.NETWORK_ENGINE`.
- Added: the package `dev.jstech.computers.api.planner`, for the engines that take extensions (NextgreIQL
  among them): `IPlannerRule` weighs every plan the planner considers and is switched on or off per Mainframe;
  `IPlannerOperator` is a hint the dialect accepts after a statement; `IPlannerStatistic` shows among the planner's
  statistics and may say how long a step takes; `IExplainNode` adds notes under a plan's steps. A plan is a
  `PlanCandidate` of `PlanStep`s, whose cost a rule or a hint may change or which it may set aside, saying why. They
  are registered with `ComputersRegisterEvent.plannerRule`, `plannerOperator`, `plannerStatistic` and `explainNode`
  (or the `JsComputersApi.register...` methods of the same names).
- Added: `ProgramRequirement` and `ProgramSpec.requires`, with `requiring`: a program says what it needs
  of the network's engine (the engine it is written for and the oldest version of it, or the capabilities it uses),
  which is checked when it is opened rather than when it is installed.
- Added: kinds of component for Σ# programs' windows: `ComponentKind` and `IComponentValidator`,
  registered with `ComputersRegisterEvent.componentKind` (or `JsComputersApi.registerComponentKind`) in the adding
  mod's namespace; on the client, `ComponentRenderers.register` with an `IComponentRenderer`, which reports what a
  player did through `IComponentActions`.
- Added: programs with windows written in Java: `DesktopApps.register` with an `IDesktopProgramFactory`
  making a `DesktopProgram`, which draws itself or through a `SurfaceRenderer`, for whoever opened it; this replaces
  registering a window factory with the mod's own desktop code.
- Changed: what a program declares with `ProgramSpec.withRam` is what it holds on a machine of the Legacy
  era, grown on the later eras and shrunk on the Vintage; `ProgramSpec.legacyMb()` says it, with what a program of its
  kind holds when it declared nothing, and `ProgramSpec.ramMbOn(HardwareEra)` and `ramMbOn(HardwareEra, boolean)` say
  what it holds on a machine of that era. The forms of `ramMbOn` that took the system an `OsDef` names are gone.
- Changed: `OsDef` says its shell with a `ShellKind` (`shell`, where it had the id `shellId`), and so do
  `linuxDistro` and `terminalSystem`. `ProgramSpec` has a `description`, `of` no longer takes the display name
  (`named` and `described` give the English words), and `name()` is the name to translate. A
  `DesktopEnvironmentDef`'s native names are `TextKey`s, and so are what `nameOf` and `launcherLabel` give.
- Changed: `ComputerTerminalMenu` stands on the Core's `CoreMenu`, which now holds what it had from the
  menu it stood on before. Its layout constants (`INV_X`, `INV_Y`, `HOTBAR_Y` and the `STORAGE_` ones) and
  `storageSlotCount()` are gone: `invY()` and `hotbarY()`, with the new `invX()`, give where the inventory is drawn.
  `openingTab` says which tab a terminal opens on.
- Changed: an operating space's screen is handed an `IOperatingSpace`, a narrow face of the machine (its
  menu as the game's kind of menu, the machine, the monitor, the space and the era), in place of
  `ComputerTerminalMenu`, which is no longer part of the API. `IOperatingSpaceScreen.open` takes it and gives back the
  screen built on its menu.
- Deprecated: `ComputersRegisterEvent.architecture`, `JsComputersApi.registerArchitecture` and
  `ArchitectureSpec`. They still work, handing what they are given to the instruction set registration, and go in the
  next cycle; `ArchitectureSpec.toIsa()` gives the same values under the new name.
- Removed: `ArchitectureSpec.runs` (ask the `IsaSpec` from `toIsa()`), and
  `DesktopEnvironmentDef.programFor`.
- Changed: its advancements stand on J's Core's event trigger, `jscore:event`, with the events named in
  the mod's namespace (`jsc:post_passed`); `JscEventTrigger`, `JscTriggers.EVENT` and the mod's own `AdvancementTab`,
  `AdvancementSpec` and `ConditionalAdvancementProvider` are gone.

### Added
- Eras: Two hardware eras join the ladder: the Transition, between Legacy and Standard (the late 2000s,
  64-bit, blue BIOS, flat panels, systems and programs on DVD), and the Advanced, after Standard. Each has its own look
  on the computing screens: the Transition in navy glass, its headers, buttons and selected tabs in two bands over a
  line of sky blue; the Advanced light and flat, white panels on grey under a thin blue line. Both palettes can be
  recoloured by a resource pack like the others.
- Eras: Blu-ray discs, the Advanced era's medium: the BD-ROM and the rewritable BD-RE, each holding four
  times a USB stick. Advanced programs ship on Blu-ray, and its systems and services on the stick.
- Hardware: The Vintage era fills out, so a weak machine and a top one can be built in it: the Velocion
  5x86-133 on Socket 3; the Integra Pentix 75, 133 and MMX 233 and the Velocion K5 PR133 on Socket 7; the Integra
  Pentix Pro 150, 180 and 200 on Socket 8; and, on Slot 1, the Integra Celer 300A, Pentix II 300 and 450 and Pentix III
  600, with the MF AT Slot 1 Motherboard, the top of the era, that takes them with SDRAM and the first AGP. New cards:
  the Atrion Wonder VGA, the Atrion Rave Pro and, on the AGP, the Envya Prism TNT. New memory: the SIMM-16, the EDO-32
  and EDO-64, and the SDRAM-32 and SDRAM-64 the Slot 1 board takes. And the MF PowerBasic 200 and the Vaultis Trench
  HDD 200M.
- Hardware: The Legacy era fills out the same way, a socket at a time: the Velocion Duro 1300 on Socket A;
  the Integra Celer 2.0 and the Pentix 4 2.4C, 3.2C and EE 3.4 on Socket 478; the Celer D 325J and the Pentix 4 520,
  540 and 560 on LGA 775; the Velocion Semper 3100+ and Sprint 64 3200+ and 3700+ on Socket 754; the Sprint 64 3500+,
  4000+ and FX-55 on Socket 939; and the Integra Servo 2800, 3060 and 3200 for the servers on Socket 604, with an ATX
  board for each new socket. The Pentix 4 chips and the Servos run two threads a core. Thirteen new graphics cards run
  from the Envya Prism TNT2 M64 and the Atrion Radiance 7000 through the Vertex 4 Ti 4200 and the Radiance 9600 XT to
  the Vertex 6800 Ultra on AGP, and on the first PCIe boards the Vertex 6200 and 6600 GT and the Radiance X300 and X800
  XT, the top of the era. And the SDRAM-256, DDR-256, DDR-1024 and DDR2-512, the MF PowerBasic 350 and the Vaultis Link
  IDE-HDD 40G.
- Hardware: The Transition gets its hardware catalogue: on LGA 775 the Integra Pentix D 805, the Celer
  E1200 and the Centro 2 Duo, Quad Q6600 and Extreme QX9650; on AM2 the Velocion Sprint 64 X2 and the Ascent X4 9850; on
  AM3 the Sprint II and the Ascent X4 and X6, up to the X6 1100T; on LGA 1156 the Pentix G6950 and the first Centro c3,
  c5 and c7; on LGA 1366 the Centro c7 920, 960 and 980X and the Integra Servo 5520, 5570 and 5680; the Servo 5450 on
  LGA 771; and the Velocion Optera 2218, 8356, 8384 and 8435 on Socket F. A board for each: the ATX boards for LGA 775,
  AM2, AM3 and LGA 1156, the LGA 1366 workstation board, the two-way server boards and the Mainframe's MF MTX-T.
  Fourteen new graphics cards run from the Envya Vertex 7300 GS and the Atrion Radiance X1300 to the Vertex GTX 480 and
  the Radiance HD 5870. And DDR2 and DDR3 in three sizes each, a registered DDR2 for the servers, and the MF PowerBasic
  450B.
- Hardware: The Standard fills out: on LGA 1155 the Integra Celer G530 and the Centro c3 2120, c5 2500K and
  c7 2600K and 3770K; on LGA 1150 the Pentix G3258, the Centro c3 4160 and the Servo 1231 v3 beside the Centro c5 and
  c7; on LGA 2011 the workstation Centro c7 3820, 3930K, 4930K and 4960X and the Servo 2609, 4650 and 4657L v2; the
  Velocion FX-4300, FX-6300, FX-8350 and FX-9590 on AM3+, the Fuse A4, A8 and A10 on FM2+, and the Optera 6212, 6272
  and 6380 on G34. A board for each new socket: the ATX boards for LGA 1155, AM3+ (on the PCIe 2.0 its chipset had) and
  FM2+, and the two-way and four-way G34 server boards. Thirteen new graphics cards run from the Envya Vertex GT 730 and
  the Velocion Radiance HD 7750 to the Vertex GTX 1080 and the Radiance R9 Fury X, on the new Maxwell and Pascal
  designs, with the Envya Tessera K40 compute card for the servers. And the Stratix Layer DDR3L-4096 and the
  DDR3-16384 RDIMM of the servers.
- Hardware: The Advanced era gets its hardware, from 2017 to today. Sixty-two processors: the Velocion
  Sprint 200GE and the Awayken 3, 5, 7 and 9 on AM4 and AM5, up to the 9950X; the Integra Pentix G4560 and the Centro c3
  to c9 on LGA 1151, 1200 and 1700, where the hybrid Centro count their efficiency cores beside the performance ones,
  and the Centro Ultra on LGA 1851; the workstation Centro c9 on LGA 2066 and the Velocion Threadkiller on sTR4 and
  sTR5, up to ninety-six cores; and for the servers the Velocion Epic on SP3 and SP5 and the Integra Servo Bronzo,
  Plata, Oro and Platina on LGA 3647, 4189 and 4677, with the Servo W-3175X and w9-3495X of the workstations. A board
  for each socket: six ATX boards, four workstation boards, five two-way server boards and the Mainframe's four-way
  boards on SP3, SP5, LGA 3647 and 4189. DDR4 begins here and DDR5 follows it, in the Stratix Layer DDR4-8192 to
  DDR5-131072 RDIMM, and the LGA 1700 board takes either. The MF PowerGold 1000G, the PowerPlat 1200P and 1600P, and
  the ServerPSU 2000P and 3000P (Redundant) of the servers. And the Vaultis Keep HDD 12T, 16T, 20T and 24T, the helium
  drives, which are made only as hard disks.
- Hardware: Seventeen Advanced graphics cards run from the Velocion Radiance RX 550 and the Envya Vertex GTX
  1650 to the Radiance RX 7900 XTX and the Vertex RTX 5090, on the Turing, Ampere, Ada Lovelace and Blackwell designs
  and on RDNA 1 to 4, with the Envya Tessera V100, A100 and H100 compute cards of the servers. The Forge Logic Crafting
  Card T4 is the crafting card of the Advanced boards, and the Fabric DPU the cluster card that reaches eight nodes at
  once.
- Hardware: Processors and graphics cards name the architecture they are built on in their tooltip, with
  the chip's codename: "Architecture: Centro Conroe", "Architecture: Kepler GK110".
- Hardware: The graphics card is a resource. Each lit monitor holds video memory by its size in blocks and
  its era's colours (64 KB for a Vintage monochrome tube up to 256 MB for an Advanced panel, a big screen its every
  monitor), and a graphics program's window holds a quarter of a block, a whole one while it fills the screen. A
  monitor the card has no room for stays dark and says why on its own menu, and lights the moment there is room; a
  graphics program that does not fit does not open, and the notification area says how much it needs and how much is
  free.
- Hardware: The Integra Centro c5 4590, c5 4690K and c7 4790K carry graphics on the die, as their real
  counterparts do: they give the board one video output, so a machine with one drives a screen without a graphics card,
  and the Device Manager lists it. Those graphics borrow the system's memory, up to a quarter of it and 1792 MB at most,
  and hold of the RAM what the screens they drive need.
- Hardware: A Mainframe's graphics card queues run at most at the processor's speed and no faster than the
  card can (its cores, their clock and its design, cut by a slot older than the card). The queues tile turns amber while
  a card holds its queue back, and its tooltip lists each queue's speed and names the card behind each.
- Hardware: A server's graphics cards add a twentieth of an item a tick for each of their threads to what
  it sends out; its assembly shows the bonus beside its processor's capacity.
- Hardware: Four sound cards, one for each bus of the Vintage and Legacy boards: the Artisan Tone Blaster
  (ISA) and Tone Blaster 128 (PCI), which make their notes by FM and play recordings at 8 bits in mono at 22 kHz, and
  the Tone Blaster Live (AGP) and Tone Blaster Hi-Fi (PCIe), wavetable cards playing recordings at 16 bits in stereo at
  44.1 kHz; and the Tone Blaster Audigy, the sound card of the Legacy's PCIe boards. A sound card sits only on a board
  of its own era, in a slot of that board's bus, and a machine takes one. From the Transition on, a board has its sound
  built in, and its tooltip says so. A computer's tooltip says whether its case only beeps or its board plays
  everything, and a monitor's that its computer's sound comes out of it.
- Hardware: The Optical Network Card, from the Standard. The backbone's fibre enters a Mainframe or a
  Cluster Management Computer only while the machine holds one; without one the machine takes the copper of its
  backbone alone. It fits a PCIe slot and is drawn inside the computers that seat it. A server never seats it.
- Computers: The small computers drawn as the cases of their age: the Personal Computer, the Crafting
  Computer and the Cluster Management Computer fill their block as a real tower of each age, the left side a panel of
  its own: a beige AT minitower with its MHz display for the Vintage, a beige ATX tower for the Legacy, a silver and
  gloss black mid tower for the Transition. From the Standard age on each comes in three cases, a block each, that
  differ in look alone: Neutral, closed and quiet; High Performance, mesh and more fans; Aesthetic, glass and light,
  with red LEDs in the Standard and addressable light in the Advanced. A plate at the foot of the front tells the
  machines apart. The Transition and Advanced machines are new blocks, and so are the High Performance and Aesthetic
  cases of the Standard.
- Computers: A small computer's left side comes off, to see what is inside: sneak and use the case with an
  empty hand, or throw the SIDE PANEL switch beside the inventory on its assembly screen. It stays as it was left,
  through a save and for every player.
- Computers: Inside a small computer, each part the player installed is drawn by a model of its own, the
  one of that item: the board on the tray, the processor in its socket, the memory in its slots, the cards hanging in
  theirs, the supply and the disks where the case of that age keeps them, an M.2 drive on the board; and on the
  processor the cooler the case brings, unless the processor is a Slot 1 cartridge with its own. A part of another age
  sits where this case puts it, and a supply made for the other end of the case is turned over, without the leads made
  for its own board. In an Advanced case the hard disks sit in the cage under the shroud, hidden like the supply, and
  the helium disks above 8 TB are drawn each with its own sealed lid and label. The parts are drawn when the side is
  off, or through a case's glass or mesh. A board for two processors has no place in a small case yet and is not drawn.
- Computers: A small computer's power lamp is lit while it runs, and its disk lamp blinks while it works its
  disk, whatever the disk. Its fans turn while it runs: the case's own, and those of the parts in it, the cooler's and
  the cards'.
- Computers: The front of a computer's case. The Personal, Crafting and Cluster Management Computers have
  the 5.25-inch bays of their era's case, one on the Vintage and Standard cases, two on the Legacy and Transition ones,
  none on the Advanced. Four parts go in them, each in its era's tab: the Hot-Swap Drive Bay (Vintage), the Internal CD
  Drive (Legacy), the Internal DVD Drive (Transition) and the Internal Blu-ray Drive (Advanced), which is there to read
  the newest discs in an older computer. Any of the four goes in any bay, one to a bay. The cases are drawn with their
  fronts as they now are: the power button, the lamps and, from the Transition on, two USB ports on the left of the
  face, an empty bay showing its cover and a part in a bay drawn in it, a drive with its tray and the hot-swap bay with
  its caddy; a disc lies on a drive's tray and a USB flash drive plugs into a port, each drawn as the item it is. What
  the bays and ports hold falls out when the case is broken, or when the part holding it is taken out of its bay.
- Computers: Working the front of a case. A click on the power button switches the machine on and off,
  whatever the hand holds, as the button on its assembly screen does; a click anywhere else on the case still opens
  that screen. A drive in a bay works as an external drive does: its eject button opens and closes its tray, which stays
  in while the machine reads the disc, a disc goes on the open tray with a click and comes off it with a sneak-click,
  and its lamp blinks while it reads. A USB flash drive plugs into a front port with a click and comes out with a
  sneak-click, lying as the port does. A disk slides into the hot-swap bay with a click and comes out at a click of the
  empty hand, with the machine on or off, its caddy riding in and out and its lamp blinking while the machine runs its
  system from that disk and works it; an empty hot-swap bay shows its opening and the board at its back, and an empty
  hand on it opens nothing. A stick standing in a port and a drive's open tray are aimed at as the parts they are, out
  of the case, outlined on their own, and worked there: a sneak-click on the stick pulls it out, and the tray takes a
  disc and gives it back as from the front, and slides back in when pushed with an empty hand. The power button, each
  drive's eject button, each port and the hot-swap bay are outlined on their own while looked at, exactly where a click
  works them.
- Computers: What the front holds, to the system. The hot-swap disk is one of the machine's own, with a
  letter, taking a system and booting it, keeping the machine's items (with its own share offered to the network on a
  Personal Computer's Storage heading), and counting in its capacity and its power draw as the disks inside do, though
  it takes none of the board's disk slots; taken out, it takes its items with it, and with the machine running from
  it, its system too, as on the assembly screen. Each drive and port on the front is a drive like the external ones: a
  letter, This PC (whose Eject opens a drive's tray), the explorers, installing systems and programs, the firmware and
  its boot menu, the Crafting Manager, the Pattern Studio and live media.
- Mainframes: The Transition and Advanced Mainframes. The Transition's cabinet is gloss black after the IBM
  z9 and z10, with brushed-silver fins down its sides, a honeycomb service door, a silver badge and a blue slit of light
  down the middle of its front; the Advanced's is near black after the z14 and z15, its door a perforated sheet folded
  into facets, with a line of white light up each side. Each takes the MTX board of its own age, and their lights come
  on while the machine runs on a build that makes a computer.
- Mainframes: A Mainframe has a power button on the sill in the middle of its cabinet, in every era: a click
  switches the machine on and off, whatever the hand holds, as the button on its assembly screen does, and it is
  outlined on its own while looked at; a click anywhere else on the cabinet still opens that screen.
- Racks and servers: The Transition and Advanced Server Racks and servers. The Transition rack is gloss
  black with brushed-silver posts, honeycomb rear doors and a header with a silver badge and a blue lamp; the Advanced
  rack is the era's white with hidden screws, finely perforated rear doors and a white line on the header. The
  Transition 1U server, after the HP DL360 G5 and the Dell PowerEdge 1950, has a brushed-silver face with four 2.5"
  drives, a slim DVD and a blue power light; the Advanced one, after the HPE DL360 Gen10 and the Dell R650, is black
  with slim NVMe carriers, a honeycomb vent and a white light. Both take two processors and five drives, the
  Transition's two cards and the Advanced's any number; each seats in a rack of its age or later, and every rack draws
  every server it can seat in that server's own shape. Their items and their empty cases show the server's face. A
  server's assembly screen is drawn in its chassis's era, and a server with no board yet in its chassis's era too.
- Racks and servers: The Advanced Supercomputer Rack and its node. The rack keeps the Standard one's shape
  (the hollow shell, the cooling unit on its roof with the coolant going in and out on different blocks, the livery
  panel over the service opening, a lit band per row) in the era's near black with white light, its livery a white
  trace stepping across it like a circuit. The Advanced Supercomputer Node, 2U, has four accelerator sleds with white
  latches, two NVMe carriers, a honeycomb vent and a white line on its ear; it takes the Advanced parts, up to four
  cards (the co-processor and three GPUs), and seats only in its era's rack, which seats the Standard node too and draws
  each node as it is.
- Racks and servers: A Storage Server and a Compute Server, with their cases, for the Vintage, the Legacy,
  the Transition and the Advanced, 2U each and drawn in their era's faceplate. A storage server has 5 drive bays in the
  Vintage, 7 in the Legacy, 8 in the Transition and 10 in the Advanced; a compute server 1, 2, 2 and 3, with up to 2, 2,
  4 and 4 processors and 1, 2, 2 and any number of cards. Each takes its era's server boards and seats in a rack of its
  era or a later one. The Legacy storage server has two card slots, one for its RAID controller and one for a graphics
  card, since its board has no video of its own and a monitor needs one to show the firmware.
- Racks and servers: The Vintage server board has ISA slots beside its PCI ones, and the Legacy server
  boards PCI slots beside their PCI Express, as the boards of their time did, so the era's storage cards, the ISA and
  the PCI Vaultis, seat in the servers they are for. A card in the older slot runs at that slot's own speed.
- Racks and servers: A KVM Switch, a Rack UPS and a Cooling Unit for every era, from the Vintage to the
  Advanced, each in its era's faceplate; the ones there were are the Standard's. A rack seats the units of its own era
  and of the earlier ones, as it does servers, and says so when a unit is too new for it. A Cooling Unit adds its era's
  watts to the rack's heat budget: 300 W for the Vintage one, 600 W, 1,000 W and 1,500 W up to the Standard, 2,500 W
  for the Advanced.
- Racks and servers: The Fibre Optic Interface and the Advanced Fibre Optic Interface, 1U rack units: a
  server rack takes the fibre backbone only through one mounted in any of its rows. The Standard one takes the Fibre
  Optic Cable; the Advanced one, which only an Advanced rack seats, takes the OM5 Fibre Cable as well.
- Racks and servers: The Advanced HBW Interface, the Advanced supercomputer's uplink, in the era's white
  with finned OSFP cages: it takes the OSFP fabric and every earlier high compute cable, and the backbone up to OM5. A
  Cluster Management Computer reaches the Advanced supercomputer through the Fabric DPU. An HBW Interface finds its
  nodes along any high compute cable of its era or an earlier one, in each Supercomputer Rack that takes that cable:
  the Transition's InfiniBand reaches the Standard's racks, and the OSFP only the Advanced's.
- Network: The data cables are lines by job, with a cable of each line for each era. Access, which joins
  the small computers to a router: Thin Coaxial, Ethernet, Cat 5e, Gigabit Ethernet and Cat 6a. Backbone, which joins
  the routers, the Mainframe and the racks: Thick Coaxial, HBW, 10GBASE-CX4, Fibre Optic and OM5 Fibre. Long distance,
  which will join two networks between Gateway computers: the Telephone Line, the Leased Line, the T3 Line, VLDC and
  Dark Fibre. High compute, for a supercomputer's nodes: InfiniBand from the Transition, High Compute and OSFP. And one
  Crafting Cable for every era. Each wears its own jacket and ends in its era's plug where it meets a device.
- Network: A machine takes its own era's cable of a line and every earlier era's, never a later one's, on
  every block of it, and two eras of one line touching do not join: they meet at a router of the newer era.
- Network: Speed and range count on every line. A run longer than its cable reaches carries nothing, so
  whatever is only beyond it is off the network; an Operation reading a server moves no faster than the slowest cable
  between the Mainframe and that server. Every cable's tooltip says how many cables one run of it reaches and what
  starts a new run (a Repeater, a Router or a Hub), and the manual's tables of reaches and speeds are read from the
  cables. The speeds and ranges are first estimates.
- Network: The backbone's fibre runs only straight: a cable laid against its side is left out, and the
  optical router is what turns it. A long distance line runs between two ends and takes no third, is thicker than the
  other cables, and shares no block. The long distance cables have no use until the Gateway computers come.
- Network: A router for every era: the Vintage Router, the Personal Router of the Legacy, and the
  Transition, Standard and Advanced Routers. Each joins its era's access line to its backbone, and takes the cables of
  both lines of its era and of every earlier one on any of its six faces, all of them one network. The small computers
  reach the network through a router: the access line goes from them to a router, and the Mainframe and the Server
  Racks take only the backbone.
- Network: The Optical Router, from the Standard, and the Advanced Optical Router take only the backbone's
  fibre, from the Standard's to their own era's, and are where it turns and branches.
- Network: A repeater for every era, from the Vintage Repeater to the Advanced Repeater. The access,
  backbone, high compute and crafting cables run through it each on its own, never joining one another there, and each
  run starts its reach over at it, so a cable can go twice as far with a repeater halfway. The routers, optical routers
  and repeaters wear the same face on all six sides, the connector of their era in the middle and two blinking lamps
  above it.
- Network: The Network Manager shows how each node is linked. The Devices tab has a LINK column with the
  cable and its speed, and a square for a fibre port; a machine joined to the network that lost its link is listed as
  "no link", and the line under the list says why: its fibre bends where no Optical Router turns it, or a run is longer
  than its cable reaches. The Map draws each link by its line (the fibre thick and aqua, an earlier era's cable in
  dashes, a link down red), with its speed, the Optical Routers the fibre goes through and a legend; a node's card has a
  NETWORK section. The Hardware tab, which now scrolls, adds the optical links up and down, the backbone and the slowest
  link in use.
- Operations engines: The Network Operations Engines. What makes a storage network work is software its
  Mainframe runs: every new Mainframe, of every age and system, ships with the Midsoft IQL Server installed and running,
  in the version of its age (4.2 on a Vintage Mainframe, 2000 on a Legacy, 2008 on a Transition, 2012 on a Standard,
  2022 on an Advanced). It is the IQL Engine of before under its own name, and it keeps the views and procedures.
  Everything that asks the network for work (the Network Interactor, the terminals, the buses, the gateways, the craft
  dialogs, the programs and the network's language) comes in by one door, the Network Operations Service, which hands
  it to the engine running; computers bind to the network, not to an engine. With no engine running the network still
  pulls, pushes, moves, exports and fills, but crafting, a craft's plan and the language are refused with "Network
  Operations Service unavailable", and the Network Interactor offers nothing to craft. A running engine weighs its
  memory on the Mainframe.
- Operations engines: An engine is the Mainframe's choice: a Subframe that runs another engine lends its
  Mainframe neither capacity nor queues until the two run the same one. Changing or stopping the engine hands only new
  work to the new one (or to none): every Operation already made carries on, a craft on the plan it was made with,
  after a reload too.
- Operations engines: A software house's tools are written for its own engine. The IQL Server Management
  Studio opens only on a network running the Midsoft IQL Server, from its 2000 version on; anywhere else it stays
  installed and says "No compatible Midsoft IQL Server was found on this network." An engine is a package of its own
  kind, and `install iqlengine` installs it the way every program is installed, from its disc at the Mainframe, written
  down with the system so the memory it holds is counted.
- Operations engines: The jobs are the Automation Engine's alone: "at this time, or when this happens, do
  that", the same whichever engine plans the network's work. A job is made only where the Automation Engine is
  installed (IQL's CREATE JOB says so where it is not) and fires only while it runs. The Automation Engine and its
  Manager now reach back to Frames XP, so a Legacy network keeps its jobs. The Manager's "Keep Stock" is now "Restock
  below", which says it does not count what is already on its way and points whoever wants a level held, counting
  it, to Prophet YourIQL's KEEP.
- Operations engines: The Network Manager has a Services tab, and opens wider so its seven tabs fit. At the
  top, the engine that plans the network's work: its state, the Mainframe it runs on, its dialect, the memory it takes,
  how long it has been up, how many requests it planned today, its indexes and what it can do, with Stop and Replace
  (Configure is there and does nothing yet). Under it, the engines installed, the Subframes (one that runs another
  engine is marked "takes no work", and a note says what would put it back to work) and the other services, the
  Automation Engine and the Mirror. With no engine running the card says what still works and offers Start.
- Operations engines: Replacing the engine asks first, saying where new requests will go, that the
  Operations in flight finish on their plans, that scripts in the old maker's own statements may stop working, and
  which Subframes will take no work. Then it takes time, more for a network holding more kinds of item (from two
  seconds up to two minutes), and the window shows the steps with a bar; the network has no engine until the new one is
  up. A replacement under way is written down with the Mainframe.
- Operations engines: The IQL Server Management Studio (the command and id `isms`), which takes over from
  the Network Management Studio, installs from the Legacy age on, and leaves no `nms` behind. It is complete: a menu bar
  where every item does something, with its keys (File with Recent Files, Save All and Print; Edit with undo, find and
  replace, go to line, comments, capitals and IntelliSense; View; Query; Tools; Window; Help); a toolbar; query tabs,
  each with its text, its results, its messages and its plan; a script run a statement at a time, each in its own
  packet, its tables stacked one under another with each table's real columns, to a grid, to text or to a file;
  Execute Selection, Cancel Executing Query (which stops the Operations the run set going) and Parse, which underlines
  the word the language cannot read; the status bar with the engine, its version, the computer, the rows read and the
  time taken. The Object Explorer lists the tables with their columns and row counts, the views, the stored
  procedures, the servers, the Management folder (the index and its health, the items held by hand, the Operations log)
  and the Automation Agent's jobs, each node with a menu of its own: a table's first rows or its script, a view or a
  procedure scripted as CREATE or DROP, a procedure run or modified, a server's items, the index analysed, rebuilt or
  vacuumed, an item let go, a job started, paused or deleted, the engine started, stopped or restarted. Display
  Estimated Plan shows how a CRAFT would be made, without making it; the Activity Monitor shows the network's
  Operations with the Network Manager's own list; the Object Explorer Details (F7) list what the node picked holds, with
  its columns and a search; the Template Explorer, template parameters filled in a dialog, the Properties Window, the
  IQL Reference and the Keyboard Shortcuts. Scripts, results and the studio's settings are files on the disk of the
  computer that opens it, through the system's file window, as the prompt's `iql` and Σ's `Iql.RunFile` keep theirs. A
  statement that cannot be undone (items dropped, everything of an item sent out, a saved object dropped) is asked
  about first, with "Don't ask again". The studio wears the look of its computer's age: the IQL Query Analyzer of the
  Midsoft IQL Server 2000, grey, with its Object Browser and Maintenance, on a Legacy computer, and the studios of
  2008, 2012 and 2022 after; on a Vintage network the engine is used from the prompt.
- Operations engines: The IQL Server Profiler, from the studio's Tools, in a window of its own: it records
  what the network's work does as it happens, the statements that come through the network's door, the Operations
  taken on and settled, the locks taken, the plans chosen for a craft and what the buses moved, each with who asked, on
  which computer, how many items and how long it took, a row's detail below the grid. A trace starts, pauses and stops,
  picks the groups of events it records, finds a row, replays a statement in the studio, and is saved to and opened
  from the computer's disk.
- Operations engines: NextgreIQL, a second Network Operations Engine, from the Nextgre house: the explicit
  one, which shows how it built a plan and lets the player take part in it. A Mainframe from the Legacy on installs it
  as a package, in the version of its age (7.0 on a Legacy, 8.3 on a Transition, 9.0 on a Standard, 16 on an Advanced),
  and it plans every craft it is asked for by weighing the plans it could make: bench recipes first, machine recipes
  first, each other bench recipe of the result, the raw materials from the fastest servers, one stage at a time. Each
  costs the time it is reckoned to take, built up the plan's tree: a bench step at the speed of the network's crafting
  computers, a machine step at the time that recipe was measured to take on this network, a pull at what each server
  and the cable to it carry; the cheapest not set aside is the one that runs, and how it ran is measured for the next
  plans. Its dialect is the network's language with more: `EXPLAIN` before a CRAFT or a SELECT shows the plan and runs
  nothing, `EXPLAIN ANALYZE` runs it and fills each step in with what it took, and hints after a CRAFT change the plan
  (`PREFER SOURCE`, `AVOID SOURCE`, `MAX PARALLEL`, `PREFER MACHINE`, `PREFER BENCH`). `ANALYZE` gathers its
  statistics. Its rules can be switched off for each Mainframe, and other mods add rules, hints, statistics and notes
  to its planner. The Midsoft IQL Server does not speak these words.
- Operations engines: The Nextgre Planner Studio, NextgreIQL's own tool, on any windowed system from the
  Legacy on: on its Explain tab a statement's plan as a tree of boxes, each with the time reckoned against the time it
  took, the hints marked on the boxes they changed, and beside it the plans weighed with their costs and why any was set
  aside; Explain (F7) and Explain Analyze (Shift+F7). Its Statistics tab lists what the planner reckons with, its Rules
  tab its rules, each switched on or off, and the hints it takes, and its History tab the plans made lately, any of
  which opens on the Explain tab. It opens only where NextgreIQL runs.
- Operations engines: Prophet YourIQL, a third Network Operations Engine, from the Prophet house: the
  state-oriented one. A Mainframe from the Legacy on installs it as a package, in the version of its age (3.23 on a
  Legacy, 5.0 on a Transition, 5.6 on a Standard, 8.0 on an Advanced). Told what state the network is to keep, it works
  out the crafts to get there and stay there: `KEEP item >= n` or `KEEP item BETWEEN a AND b` holds a level, counting
  what is already on its way so nothing is asked for twice, and says when nothing on the network can make it or when
  the level is over its band; `WATCH item < n DO statement` runs a statement once when a level crosses a line, and
  again only after it crossed back (`CRAFT item TO n` makes up to a level); `FORGET` lets either go and `SHOW STATES`
  lists them. It looks at the network once a second by default and does only what changed: on a network standing still
  a look costs one comparison. How often it looks, how much it asks for in one craft and whether it reacts at all are
  settings of the Mainframe. The Midsoft IQL Server does not speak these words.
- Operations engines: The Prophet Reactive Console, Prophet YourIQL's own tool, on any windowed system from
  the Legacy on: its States tab lists each state with where it stands, its level against its band, the work on its way
  and the last thing done for it, and under them the selected state's graph (the band, the level as it went, and where
  the work on its way takes it) with the Operations set going for it; its Subscriptions tab the watches, its Reactions
  tab what the engine did, its Settings tab how it looks and reacts. A statement is written at the YourIQL prompt,
  checked and applied. It opens only where Prophet YourIQL runs.
- Operations engines: A shared list of the network's Operations in flight, which the Network Manager's
  Processes tab and the studio's Activity Monitor both show.
- IQL: The network's language reads what it was always written with. A definition (a view, a procedure, a
  job) typed at the prompt's `iql` or written in a file of statements goes to the engine, where it used to answer "iql
  failed: null" or stop the file. An `IF` decides whether an action runs at all, reading the network's holding of its
  item. An `ORDER BY` sorts every row before the `LIMIT` takes the first ones. A `WHERE` on a `SELECT`, a `MOVE`, a
  `DELETE` or a `DROP` picks the variants it touches (a damaged tool, a name), where it used to be read and ignored
  without a word.
- Storage and buses: Buses for every era. The Import and the Export Bus come in a Vintage, a Legacy, a
  Transition, a Standard and an Advanced make. The Vintage bus moves an item a tick, one kind at a time, with no
  filter; the Legacy one eight, with a filter of up to five items (only these, or all but these), what the faced chest
  keeps and how many a move takes; the Transition one sixteen, with a keep and a max for each item it lists; the
  Standard one thirty-two, with a priority over the network's other buses and conditions to wait for (the network's
  stock of an item, the hours of the day, another bus having finished); the Advanced one sixty-four, filtering by tag
  as well and matching loosely, an item whatever its damage and components. The speeds are first estimates, and no bus
  moves faster than its cable carries.
- Storage and buses: A storage bus mounts on an access or a backbone cable of its era or an earlier one, on
  any cable block that holds a data or a crafting cable, on a face no wire crosses; clicked where it cannot go, it says
  why on the action bar.
- Storage and buses: A bus can be switched off, and keeps a log of what it did lately: each move it made,
  and each time it held back and why (what the chest keeps, no room, a condition). What a program set on a bus is
  marked with the program's name.
- Storage and buses: Each bus's window has three tabs, in its era's skin: Configure, the rows its era can be
  set to, which scroll above the inventory when they do not all fit; Activity, what it moved and why it held back, at
  the hour it happened; and Software, its address and the IQL statements and the calls that set it as it is set, with
  which programs set what. A setting a program set carries the program's mark until a hand changes it in the window.
  Conditions and tags are written in the window: the network's stock of an item or a tag, the hours of the day (one
  window of hours a bus), another bus having finished. A lamp at the right end of the title bar says whether the bus
  reaches the network, green or red, the word in its tooltip.
- Storage and buses: The External Storage Bus, of every era: it moves nothing itself, the network uses the
  inventory it faces as storage of its own, ten times slower than its servers. The Vintage one shows the network all of
  it; from the Legacy, a filter decides what the network sees, and the network may read and write it, only read it, or
  only write to it; from the Standard, a priority decides which storage the network fills first; the Advanced one
  filters by tag and matches loosely as well. Its window tells how many slots the inventory has and how many are in
  use.
- Storage and buses: What comes into the network fills the storage of the highest priority first, then the
  fastest.
- Storage and buses: IQL sets a bus by its name: `SET BUS 'Ore in' KEEP 16 MAX 64`, and the filter (only
  these, all but these, by tag), the loose match, each item's own quantities, the mode, the priority, on or off, an
  External Storage Bus's access, and what it waits for (the network's stock of an item or a tag, another bus); a job
  that switches a bus on between two hours of the day keeps it to those hours. A name in single quotes is read as one,
  as in SQL.
- Storage and buses: Programs set buses too, in both languages: `bus("Ore in").Keep(16).Max(64);`, with a
  call for every setting. A setting set from software carries the name of the program or the job that set it, which
  the bus's window marks, and what the bus's era cannot be set to is refused as it is in the window.
- Storage and buses: Each bus has a model of its own: a metal clamp round the cable, a ring in its kind's
  colour (green the Import, orange the Export, violet the External Storage, blue the Crafting Input Router, yellow the
  Crafting Receiving Bus, red the Crafting Interface, whose plate shows a slot for each pattern it holds), a funnel
  opening to the inventory for the buses that take from it, a nozzle for the ones that put into it and a wide thin
  panel for the External Storage Bus, chevrons along its sides pointing where the items go, and a plate against the
  inventory with its mark over its era's grille. Its housing is in its era's colours, the router's and the Receiving
  Bus's in the crafting line's amber, and so is its item. The buses are drawn with the cable in the world's mesh, their
  faces shaded as they are turned.
- Storage and buses: A bus's four lamps blink while it moves items, the External Storage Bus's while the
  network reads or writes through it and the crafting parts' while a machine is fed or emptied through them, and go
  dark a few seconds after.
- Autocrafting: The Crafting Interface, of every era, is where a network's machine recipes live: a part on
  the crafting cable that holds 3 patterns in the Vintage, 6 in the Legacy, 8 in the Transition, 9 in the Standard and
  12 in the Advanced, and feeds one machine. Set against the machine it feeds it directly, through that face; standing
  apart, it feeds it through a crafting cable of its own, dyed apart from the main one, with a Crafting Input Router
  against each face of the machine that takes an input. Its window shows the machine it feeds and the way there, its
  patterns and each pattern's inputs with the router each one goes through and why, its mode, its state and how many
  jobs it runs at once, what it is doing now and its last jobs, and its address and the IQL and calls that set it.
- Autocrafting: The Crafting Input Router, a part that does nothing of its own: an interface puts an input
  into the machine through it. Which router an input goes through is the one chosen for it in the interface's window,
  else the first whose filter takes it, else the first that takes anything; a pattern with an input no router takes
  cannot run, and the window says so. A router filters by every item its filter lists, up to five.
- Autocrafting: An interface is exclusive when it feeds through routers (one recipe at a time on its
  machine, jobs of the same pattern running together) and shared when it sits against the machine (several jobs at
  once, of different recipes too, as far as the machine takes them); either can be changed in its window, and so can
  the most jobs it runs at once (Auto, or 1 to 64) and whether it is paused. Two interfaces on one machine take turns.
- Autocrafting: The Crafting Receiving Bus ties itself to the interfaces of the machine it faces, or is tied
  by hand to an interface anywhere on the crafting cable. What the machine gives back is credited to the jobs that fed
  it, never more than the lots each was fed, in the order they were fed; an output that comes after its job settled is
  still owed to it, and an item no pattern declared goes to the network as unexpected; a fluid or chemical no pattern
  declared is the machine's own (an infuser's infusion, a generator's fuel) and stays. Its window shows what it
  credited, what came late and what was unexpected. It filters by every item its filter lists, up to five, and its
  window, like a Crafting Input Router's, wears the skin of the Mainframe that commands it.
- Autocrafting: A Crafting Card drives Crafting Interfaces and keeps a ROM of bench recipes of its own, both
  by its era: 2 of each in the Vintage, 4 in the Legacy, 5 in the Transition, 6 in the Standard and 8 in the Advanced.
  The Crafting Computers on a crafting cable drive its interfaces in the order the cable reaches them, as many as their
  cards drive between them; the rest wait for another card. The numbers are first estimates.
- Autocrafting: A craft whose recipe an interface holds waits for as long as that interface cannot feed it
  (its machine gone, the interface paused, no router taking an input); one whose recipe no interface holds fails after
  its timeout, and says so.
- Autocrafting: IQL sets the crafting network by name: `SET INTERFACE 'Mixer' EXCLUSIVE OFF`, `MAX JOBS 3`,
  `PAUSE INTERFACE` and `RESUME INTERFACE`, `SET INTERFACE 'Mixer' ROUTE 'Coarse dirt' INPUT gravel TO ROUTER 'North'`
  (or `AUTO`), a router's filter with `SET ROUTER 'North' FILTER ONLY gravel`, and `RENAME INTERFACE` and `RENAME
  ROUTER`. Programs do the same with `craftInterface("Mixer").Exclusive(true).MaxJobs(2).Pause()` and
  `craftRouter("North").Only("gravel")`, new in Σ 2 as `CraftInterface` and `CraftRouter`.
- Personal-use cards: The Crafting Table Card, the Furnace Card, the Enchanting Card and the Anvil Card, one
  of each for every era from the Legacy on, seated in any PCI, AGP or PCI Express slot of a Personal Computer. In the
  Device Manager each wears its own picture.
- Personal-use cards: The Workshop, by Autodeck, the program that works them on a Personal Computer, on
  every windowed system from the Legacy on but Frames 95: a tab for each card (dim, with "no card", when the card is
  not in), the station on top with what is on it beside, the player's inventory below and a status bar with the cards,
  the furnace and the player's level. Items go in and out with the cursor as in any container, and a shift-click on the
  inventory sends a stack to the station. Crafting: the grid with the game's recipes, Craft, Craft all (which refills
  the grid from the inventory) and Clear grid; the grid goes back to the player when the window closes. Furnace: no
  fuel, two times a furnace's pace on a Legacy computer, three on a Transition, four on a Standard and six on an
  Advanced; it goes on smelting with the window closed while the computer is on, keeps what goes in and comes out in
  the computer, pays the experience when its output is taken, shows in the panel's tray while it works and says in a
  balloon when it is done. Enchanting: the three offers of a table with every bookshelf around it, for 1, 1 and 2
  levels and no lapis. Anvil: the anvil's repairs, combinations and names for two thirds of its levels, and it never
  wears. What the cards hold falls out of a broken computer. The numbers are first estimates.
- Personal-use cards: UPDATE, the network's door to the personal-use cards, with the same rules, price,
  pace and queue as the Workshop: an item the network holds goes to a card of the Personal Computer that asks, the card
  works on it, and it goes back to the network, to the server it came from when that server has room. SMELT through the
  Furnace Card (free, a stack at a time, in the same queue as the Workshop's own smelting, which goes first); ENCHANT
  through the Enchanting Card, OFFER 1, 2 or 3 picking one of the table's three offers and no OFFER listing them;
  REPAIR, COMBINE and NAME through the Anvil Card. Whoever asks pays the card's levels and has to be there; only the
  asking computer's own cards do it, so a job of the network's language, which runs as the Mainframe, cannot. In the
  network's language, `UPDATE [qty] <item> [FROM <server>] SET <action> [args] [WITH <item>] [WHERE ...] [PRIORITY
  ...]`, the WHERE picking which of the item's variants (the most worn first for a repair); in Σ 2,
  `Operations.Update(item, action, qty)`. It is a new kind of Operation, with the item before and after and its three
  steps (SUB_SELECT, SUB_UPDATE, SUB_INSERT) in the log; it needs an engine, as a craft does. While the card works,
  the item waits in a drawer no query sees, kept with the computer and dropped with it; what the network has no room
  for afterwards waits at the card's own slot in the Workshop. If the computer stops or loses its card, the UPDATE is
  discarded and what the card held is left there too. No craft ever uses a card.
- Personal-use cards: "Update..." in the Network Interactor, in an item's dialog and in the details panel:
  a window with a tab for each action (Enchant, Smelt, Repair), dim where the computer has no card or the item does not
  take it, the item with how many the network holds and where, the card and the computer, the three offers with their
  clue and price, the amount to smelt with the wait behind the Workshop's own smelting, and the repair of the most worn
  of the item with its material from the network, its name and its price beside an anvil's.
- Peripherals: Peripherals take ports by kind, as on a real computer, in place of one count of ports on the
  board: a monitor takes a video output of a graphics card (one on a Vintage card, two on a Legacy or Transition one,
  four on a Standard or Advanced one), a pair of speakers the audio output of the sound card, or of the board from the
  Transition on, and every other peripheral a device port of the board (two on the Vintage, then four, six, eight and
  ten). A server board has a video output of its own for its console. A machine without a graphics card has nowhere to
  plug a monitor. A peripheral with no free port of its kind waits unlinked and links when one frees; taking out a card
  unlinks the monitors it fed. The numbers are first estimates.
- Peripherals: A peripheral cable for each era, laid in the shared cable block beside the data cables: the
  Vintage beige cable (DE-9 at a screen, DB-25 at a device), the Legacy black one (VGA and USB), the Transition white
  one (DVI and the white USB), the Standard braided one (HDMI and USB 3) and the Advanced space grey one (DisplayPort
  and USB-C). Each ends in the plug of the port it enters. A run reaches 8 cables on the Vintage, then 12, 14, 16 and
  20. A port takes its era's cable and every earlier one, so a newer computer takes an older device's cable and an
  older device never takes a newer one; cables of two eras never join. A peripheral takes the cable on its back, where
  its model has the port, and a computer on any face; a peripheral against its computer still needs no cable. The one
  Peripheral Cable block is gone: the Standard's cable keeps its id.
- Peripherals: The Network Gateway's back has the Vintage serial port, the DE-9, in its middle, and it takes
  the Vintage serial cable, which every computer takes, so a computer of any era links it.
- Peripherals: A hub for each era, a plain block with six equal faces in the network tab: cabled to a
  computer, it takes one of its device ports and offers its own, two on the Vintage switch box, four on the Legacy and
  Transition USB hubs and seven on the Standard and Advanced ones. Every device cabled to a hub takes one of the hub's
  ports; when they are all in use the next device waits, or links another way that has a port free. Screens and
  speakers do not pass through a hub. The cable after a hub reaches as far again as the cable before it, and a hub may
  hang from another hub. A hub taken away drops the devices behind it.
- Peripherals: Disabled devices: a computer can disable a device on its ports, which stays linked and keeps
  its port while the computer neither reads nor writes it, and everything hanging from a disabled hub with it. A
  disabled monitor goes dark and opens none of its computer's screens, a disabled speaker plays nothing, a disabled
  drive's disc is not seen, a disabled Redstone Interface neither reads nor emits and no program finds it, and a
  disabled Gateway answers nothing. The computer remembers what it disabled.
- Peripherals: A Redstone Interface for each era, in the devices tab: a small sensor on the peripheral
  cable, drawn as the sensor of its day, that lets its computer read a redstone signal or emit one. It is placed as an
  observer is, its lens toward what the player looks at, any of six ways, and only its lens reads or emits; emitting,
  it powers the block in front as a lever does. Its lens shows the strength it reads or emits, its green lamp that it
  reads and its amber one that it emits. It takes a device port, or a hub's, and with no computer to power it reads and
  emits nothing.
- Peripherals: The Redstone Interface's window, in the skin of its era: its name, unique among its
  computer's interfaces, the computer it hangs from and the signal at its lens, the IN and OUT buttons, the strength it
  emits chosen by clicking one of sixteen cells, and the same setting written in IQL and in Sigma. Programs set the
  Redstone Interfaces of the computer they run on: `redstone("Gate").Out(15)`, `.In()` and `.Level()` in Sigma and
  Sigma#, and `SET REDSTONE 'Gate' IN` or `SET REDSTONE 'Gate' OUT 15` in IQL. What a program set is marked with its
  name, as on a bus, and a setting made in the window clears the mark.
- Peripherals: Two Pattern Encoders for the new eras: the Transition one, a LightScribe DVD burner in silver
  and gloss black that writes DVDs and CDs, and the Advanced one, a Blu-ray writer in space grey with a white front that
  writes Blu-ray discs and, in its USB-C port, sticks. And the Blu-ray Drive, white all over with its slim tray high on
  the front, which reads Blu-ray discs and the older DVDs and CDs. Each takes its era's cable on its back, and each
  opens and closes its tray with its eject button and the sound the other disc drives make.
- Peripherals: Speakers, linked to a computer over the peripheral cable like a monitor, one for every era
  from the Legacy on: the Artisan ToneWorks (Legacy); the Artisan Inspira 2.1 (Transition), gloss black satellites with
  a silver-framed mesh front, and its subwoofer, a block of its own with the bass port in front and the driver on its
  sides; the Artisan WattWorks T20 (Standard), tall and gloss black with the tweeter over a silver-ringed woofer; and
  the Artisan Cobble (Advanced). Each takes half of an audio output. A computer's sound comes out of its monitors and
  its speakers; with two or more speakers, the one to the left of whoever sits at its monitor plays the left side of a
  stereo recording and the one to the right the right, and a speaker alone plays both. The Inspira's satellites play
  everything but the bass, and a subwoofer set against one of them, with no cable of its own, gives all of its
  computer's satellites the whole range. A ToneWorks plays at 22 kHz with its bass and treble cut, a Cobble the whole
  range. Using a speaker opens its screen, in its era's look: its model, the name a program finds it by, taken when the
  screen closes and refused while another speaker of the same computer has it, whatever the case of its letters; the
  computer it plays for; the side it plays; how well; and whether a subwoofer joins it. A speaker's power light is lit
  while its computer runs. Set down, stepped on or broken, a speaker sounds like metal, as the other devices do.
- Peripherals: Printers, one for each era, each the printer of its day on a period base: the Epsilon FX-80
  dot matrix, the Pakard DeskJot 940 and FotoSmart C4280 inkjets, the Pakard LaserJot 1102 laser and the Epsilon EcoTonk
  ET-2720 ink tank printer. A printer is a peripheral of a computer, on the port of its era in the middle of its back,
  and prints whatever the computer's programs send it: a sheet of paper from its tray for each page, a page taking as
  long as the printer's sound lasts, the page sliding out and the busy lamp blinking while it prints. Documents wait in
  its queue in the order they came; with the tray empty or no room for the next sheet in the output the queue waits,
  and paper clicked into a full tray says the tray is full. Its window, in the skin of its era, shows the paper, what
  prints now and its page, the queue with the machine each document came from, the sheets that came out, and Pause and
  Cancel job. A printer's tooltip says whether it prints in colour.
- Peripherals: The Printed Paper, the sheet a printer turns out: its tooltip gives the title, the pages, the
  first lines and the printer, and a right click reads it page by page, on the fanfold paper with its green bars and
  tractor holes from the dot matrix and a plain sheet from the others. A printed picture shows on it as that printer put
  it on paper, and in an item frame it shows on the frame, as a map does.
- Peripherals: Print in the programs: the Editor, Exceed, the IQL results of the management studio, the
  Network Manager's log, the Network Interactor's list, Exposure's open file, and Paint's picture. Each printer prints a
  picture in its own hand, at the resolution a real one prints at, drawn smoothed as paper is seen: the Epsilon FX-80
  in the round dots of its ribbon, the Pakard DeskJot 940 in grainy dots of four inks with paler rows from its head's
  passes, the FotoSmart C4280 in dots of ink too fine to see, the LaserJot 1102 in a fine halftone of toner, its greys
  growing a dot at a time, and the EcoTonk ET-2720 as it is. The Print window is each system's own: the classic one of
  Frames 95 and XP and the older desktops, with the printer, its status, where it is and its paper, the pages, the
  copies and the way the page lies, and on Frames 11 and the flat desktops of today the same beside a preview of the
  page; it says beside each printer's name whether it prints Mono or Color, and counts the sheets before anything is
  sent.
- Peripherals: The Dock Station is redone as a full block, a black aluminium enclosure on four feet with
  three trays and the USB port: a hard disk in the 3.5" bay, a SATA disk in the 2.5" bay and an NVMe in the M.2 tray, of
  any era, each shown in its tray's window with its lamp, and the flash drive in the port, lying across as the port
  does. A disk going in or out of a tray sounds like a server on its rails. Its window lists each tray and the port
  with what it holds, the letter the computer gives it, its era and how full it is, whether it is mounted, and Eject.
  It takes the peripheral cable of every era, so an Advanced computer reaches it with its own cable and installs Frames
  11 from a stick in it, and a stick that installs a system or a program says what it installs.
- Peripherals: A disk in a Dock Station's tray is an external drive of the computer the dock is linked to,
  lettered after the dock's stick: This PC and the explorers list it and open it, the shells read and write it by its
  letter, and on Linux, UNIX and FreeBSD it is mounted under `/media` or `/mnt`.
- Monitors: Eight monitors, each drawn from a real monitor of its time: on the Vintage the Mono I
  (paper-white), the Mono II (green, the Vintage Monitor that was), the Amber and the sixteen-colour CGA; the Legacy
  Monitor, a colour picture tube; the Transition Monitor, a 19-inch flat panel; the Monitor; and the Color Monitor, a
  27-inch IPS panel, for the Advanced. Every screen has the desktop's shape, and the era's video port in the middle of
  the back.
- Monitors: A monitor's face shows live what a player standing at its machine sees: its self-test, its
  system coming up or going down, its boot manager, its firmware and its installer, each drawn whole by the very screen
  that shows it at the machine; its prompt with the last lines printed, in the terminal's own font; or its desktop with
  the folders, files and pinned programs the machine keeps and the windows it has open, each drawn by the program
  itself when the player's game has it open or kept from the last visit. The server sends the screen a phase opens with
  once, when the phase begins, and only to the players near it; each player's game draws it, often close up, slowly a
  little further off, once a second past thirty-two blocks, and as far as the game draws, sixty-four blocks; a room of
  many monitors draws each one's picture in turn, so a room of screens costs the server nothing.
- Monitors: The monitor's tube colours what reaches its glass: on the Mono I, Mono II and Amber every
  system comes out in that one phosphor, brighter or dimmer, and on the CGA as the nearest of its sixteen colours, both
  on the opened screen and on the face in the world. The Vintage screens no longer paint themselves green: the monitor
  does. A program that takes a terminal's whole glass (an editor, the diagnostics, the shells) reaches the player
  through the tube as the console does: on a green or amber monitor it is green or amber too.
- Monitors: Flat monitors of one kind side by side (Transition, Standard and Color) join into one screen,
  up to eight wide and six tall, when together they fill a whole rectangle: one bezel round all of it, one chin, one
  power button, and the picture across the whole glass. It counts as one monitor on one video output.
- Monitors: A monitor has a real power button standing out of its bezel, outlined on its own in the series'
  accent while it is looked at: it switches the monitor alone, and the computer behind it runs on, switched on and off
  at its own case or on its assembly screen. Switched off, the face goes dark and its lamp goes out, every screen open
  on it closes, and a click on its glass opens nothing and says "The monitor is off". Switched on with no picture, a
  monitor from the Legacy on sleeps with its lamp amber, as monitors with power saving did, and a Vintage one keeps its
  lamp lit. A big screen switches whole from its corner's button. A click anywhere else opens the screen. An opened
  screen has a strip beside its frame on the left with the computer's Power and Restart, each saying what it does under
  the pointer, on every screen the monitor shows, its start, its firmware's setup and an installer included.
- Operating systems: Frames 7, the Frames of the Transition, installed from its DVD through its own setup
  (Install now, the two phases and their steps, Set Up Frames). Its windows are tinted glass with a glowing title, a
  red close button and rounded top corners. The superbar keeps programs as icons, pinned and open together, with the
  round orb that opens a Start of two columns (the programs, All Programs and the search on the left; the folders,
  Computer, Control Panel, Devices and Printers and Shut down on the glass on the right), a notification area with the
  network, the sound and the flag, a clock over the date and the corner that shows the desktop. It comes up with four
  lights that close into its flag over "Starting Frames", then Welcome beside the ring, and goes down the same way.
  This PC is Computer, the settings are the Control Panel, which opens on its categories (System and Security, User
  Accounts, Network and Internet, Appearance and Personalization, Hardware and Sound, Programs, Ease of Access), each a
  link to its page. The Calculator and Minesweeper are glass, the Command Prompt says "Midsoft Frames [Version
  7.0.7600]", the explorer carries a command bar (Organize, which opens the selection's or the folder's menu, Open and
  New folder), and the file dialogs list Favorites and Computer. It has its own icons for every program, file type and
  device, its emblem and orb, its wallpaper of blocks, its pointers, the Device Manager in glass, the copy window's "N%
  complete" over a green bar, its volume popup of glass (the outputs listed beside the slider, the Mixer opening the
  sound settings), its screenfetch flag, its own way of moving, and Ease of Access with Performance Options, either of
  which turns the animations off. Soundfoundry wears its Legacy form there. It starts with its own chime, goes down with
  the same one, and keeps Frames XP's error sound. Installing it and booting it earns "Never Upgrading" in the
  Operating Systems tab.
- Operating systems: Frames 10, the Frames of the Standard, whose Command Prompt opens on "Midsoft Frames
  [Version 10.0.10240]". Its windows are square and white with a line of the accent round them and three wide buttons;
  the taskbar, Start and the Action Center are dark. The taskbar carries the white mark of Start, a search box that
  opens Start to be typed into, Task View (every open window side by side, a click bringing one forward), the programs
  with a line under the open ones, the notification area, the clock and the Action Center's button. Start has its rail,
  Most used and every program from A to Z beside the tiles, which the machine keeps: the right button on a program pins
  it, on a tile unpins it or makes it small, medium or wide, and a tile dragged onto another takes its place. The
  Network Manager's tile turns between its glyph and the state of the network and the System Monitor's shows the
  processor, while animations are on. The Action Center lists the notices with Clear all, and its quick buttons open the
  network, the sound and every setting, or keep the notices quiet. Notices also rise in the corner. The settings open on
  a grid of their eight pages, the File Explorer has the ribbon folded over its address (Home: Cut, Copy, Paste, Delete,
  Rename, New folder, Open and Properties; View: Large icons and Details; File: the prompt in the folder), the
  Calculator is dark, and Get started greets on a band of the accent above the machine's programs, each on its tile. It
  installs from its medium with a blue first setup that asks who will use the PC, comes up with its mark and the dots,
  shows the lock screen with the time large in its corner, then signs in with a round picture of a grass block and
  Welcome; the first start says Hi instead. It has the icons with white glyphs for its tiles, its wallpaper, a flat
  Device Manager, the copy window with its speed graph, a dark volume flyout whose arrow opens the outputs, the classic
  Print window in flat controls, Save As with Quick access, the screenfetch panes in blue, and an Effects section in
  Personalize (transparency, and animations, off with which windows open at once and the tiles stop turning).
  Soundfoundry wears its Standard form there. It starts with its own chime, goes down with the same one, and shares
  Frames 11's error sound. Installing it and booting it earns "What Happened to Frames 9?".
- Operating systems: KDE and GNOME have the faces they had on Transition hardware. KDE is KDE 4's Plasma: a
  light, see-through panel with the orb that opens Kickoff (Favorites, Applications with each program's description,
  Computer, Recently Used and Leave, which shuts down or restarts), the pager of four desktops, the window list, the
  tray and the clock; the Folder View on the desktop holding its files, the cashew in the corner offering the desktop's
  settings, and Oxygen windows with rounded top corners. GNOME is GNOME 2 with Clearlooks: Applications (the programs by
  what they are for), Places and System along a top panel with the launchers, the clock, the user and the power; a
  bottom panel with the show-desktop button, the window list, the switcher of four workspaces and the trash; and blue
  titles. Both keep the desktop's wallpaper and the icons with Frames XP's gloss, and Soundfoundry wears its Legacy form
  on them, as on FreeBSD there.
- Operating systems: The Experience Index of Frames 7: five scores from 1.0 to 7.9 read off the machine's
  parts (the processor, the memory, the desktop's graphics, the graphics of games and the main disk), each growing by
  about a point when the part doubles, and the base score, the lowest of the five. The System page of the Control Panel
  shows them under the machine's parts.
- Operating systems: The basic look. A desktop that drew its effects on the graphics card (Frames 7, 10 and
  11, Cinnamon, KDE from its Transition face and GNOME from its Standard one) needs a graphics score of 3.0 for them;
  under that, and always on graphics that are part of the processor, it runs with every effect off whatever its
  settings say. Frames 7 drops to Frames 7 Basic, opaque windows in its own colours, and says so in its notification
  area; every effects page keeps the choices and says why none of them shows.
- Operating systems: Every era's creative tab has, after its installers, a disk with each of its systems
  already on it, the way a computer comes from the shop: put in a machine of that era, it comes up at once as "My
  Computer". Each is the era's biggest disk, so the most room is left once the system is on it.
- Operating systems: A part taken out of a running computer brings its system down: a stick of memory, an
  expansion card or the disk the system runs from puts Frames on its red page, naming the part on Frames 10 and 11;
  Linux and FreeBSD panic on a machine check, and UNIX on a memory parity error. A machine left with what it needs (the
  other stick of two) starts over once the page has stood its time; one left with no computer goes dark. The processor,
  the board or the power supply taken out switch the machine off at once, with no page, and a disk the system does not
  run from or a drive in a hot-swap bay is only a disk gone.
- Operating systems: `ps` on Linux, FreeBSD and UNIX lists the system's own processes before the programs:
  its first process at number 1, systemd on the distributions that start it and init on Gentoo, FreeBSD and UNIX, then
  each service it runs, at a number that service keeps. The programs a player starts are numbered from 1000, after
  them, on every system. `kill` takes a signal before the number (`-9`, `-KILL`, `-SIGKILL` or `-s KILL`, TERM when none
  is given) and `kill -l` lists them. A signal to a service's process stops the service until the machine starts over,
  and one to process 1 ends the system's init: the kernel panics in its family's own words, `Attempted to kill init!`
  with the signal's exit code on Linux, `Going nowhere without my init!` on FreeBSD, `init died` on UNIX, with the line
  that did it at the top of the page, at the prompt it was typed at.
- Operating systems: FreeBSD installs through bsdinstall, in its own grey dialogs on navy. It opens with
  Install, then asks for the machine's hostname, whether to add the ports tree, the disk (the whole of an empty one,
  beside a system already on one, or the whole of one that is erased first, after asking), where `pkg` and the ports
  fetch from (the network's Mirror, or nowhere), which services start at boot (`cron` and `sshd`) and, when the Mirror
  answers, a desktop to install with it, None always offered. It extracts the system with a gauge and ends with Reboot.
  With no Mirror it fetches nothing, and a ports tree asked for is laid down empty for `portsnap fetch` to fill.
- Operating systems: UNIX installs from its own console installer, which names the parts of its one copy as
  it writes them, offers to erase a disk that already holds a system or to install beside it, and ends with Reboot.
- Operating systems: `cron` is a switch, FreeBSD's `cron_enable` in `/etc/rc.conf`, on unless bsdinstall
  turned it off. Off, the jobs in a machine's crontab wait instead of running, while a job put in the background with
  `&` runs anyway. FreeBSD says "Starting cron." as it comes up and FreeBSD and UNIX say "Stopping cron." as they go
  down, while it is on.
- Operating systems: On a FreeBSD installed through bsdinstall, other computers reach the machine only when
  `sshd` was ticked on the services page; it shows as `sshd_enable` in `/etc/rc.conf` and is the same switch as `config
  remote`. Every other system keeps letting them in, as before.
- Operating systems: Choosing a faster disk on an installer's disk page makes the copy quicker, and the
  time left changes to match.
- Operating systems: `ee` on FreeBSD, the editor it gives a newcomer: its five rows of shortcuts along the
  top, the row saying where the caret stands, and its Esc menu drawn over the text, whose items all work (leave the
  editor, saving or not; a page of every key, closed by any key; read a file in or save the one open; show or hide the
  rows of shortcuts; search). `vi` on FreeBSD and UNIX speaks each system's own, with no Vim status line. Both come with
  the system and are listed in `/usr/bin`.
- Operating systems: FreeBSD's console welcome names the three ways to find things, `apropos` for a command
  by what it does, `man intro` to learn the system and Tab twice for every command here, above the day's tip. `man
  intro` is a real page, and on every Unix console a second Tab in a row lists what the first could complete to, every
  command on an empty line, as sh and bash do. FreeBSD has no `help`: typed there, it is not found like any other
  unknown word, and the line points to `apropos` and `man intro` instead.
- Operating systems: KDE Plasma, GNOME and Cinnamon on FreeBSD hang FreeBSD's own wallpaper for each, in
  FreeBSD's reds with its orb, in place of the one they bring on a Linux.
- Operating systems: This PC on KDE Plasma, GNOME and Cinnamon, on FreeBSD and on the Linux distributions
  alike, is the page each desktop has for it: KDE's Info Center, GNOME's About and Cinnamon's System Info, each laid out
  its own way. They show the system with its release, the kernel and its build, the architecture (vel64 or IA-32 on
  FreeBSD, x86_64 on a Linux), the desktop, the processor, the memory, the graphics card, the system disk and how much
  of it is used, and the machine's host name.
- Operating systems: The ports tree on FreeBSD. `portsnap fetch extract` brings the tree from the network's
  Mirror and lays it out under `/usr/ports`, a folder for every program the Mirror serves, filed by category, as real
  files that take room on the disk; `portsnap fetch update` brings it up to date. In a port's folder, `make install
  clean` fetches the program's source from the Mirror and builds it on the machine, for as long as its processor takes
  with all of its cores, then installs it and cleans up. `make` on its own builds, a later `make install` finds that
  build instead of making it again, and `make clean`, `make reinstall` and `make deinstall` do what they do on FreeBSD.
  A program that installs only on one kind of machine, as the Crafting Manager does on a Crafting Computer, is refused
  elsewhere. Building a port earns the new Built from Ports advancement.
- Operating systems: A program built from source on the machine that runs it asks ten percent less of it
  than the package does: less memory while it runs, a lesser processor, and less free disk to install. That goes for a
  port on FreeBSD and for everything Gentoo builds. The machine remembers which of its programs it built until the
  program is removed or the disk it was on is formatted; the same program installed again as a package asks what a
  package asks.
- Operating systems: The Vintage systems get their text-mode shells, drawn in the sixteen colours of the
  colour adapter in the terminal font, which a phosphor monitor shows in its own tones. MC-DOS has the MC-DOS Shell
  (`DOSSHELL`), Midsoft's menu shell in the manner of the DOS 4 and 5 Shell: the title, the menus File, Options, View,
  Tree and Help with each one's letter lit, the path and the drives, the directory tree and the file list over the
  Main group and the Active Task List, and the key line with the clock. Every action of its menus is one of MC-DOS's
  own commands (TYPE to view a file, COPY, MOVE, DEL, REN, MKDIR, PRINT, FORMAT from the Disk Utilities), what the
  machine lacks is greyed (Print with no printer linked), and its menus and dialogs throw the DOS shadow. Its task
  switcher keeps the command prompts (Shift+F9) and programs it started, each with its own screen: Alt+Tab, with Alt
  held, names the next task in a banner, and EXIT ends a prompt. UNIX System V has PACE (`pace`), Bellwether Labs'
  Panelled Access Command Environment: numbered frames in cascade, the Office of the player with its Filecabinet listing
  each file's type, the Programs, the System Administration, and the UNIX System, a shell of its own that exit brings
  back to PACE, with the `-->` command line and the function-key labels along the bottom. Both list a folder of some
  hundreds of files, leaving out the far end of the folder tree rather than any file.
- Operating systems: A Vintage machine runs what `scc` compiles, though it can never hold the Sigma Runtime:
  a compiled listing runs by its bare name at the prompt, on MC-DOS without its extension the way DOS finds a program,
  and on UNIX from the current directory or the PATH. `scc` says how to run what it just built, and UNIX answers a word
  it cannot find in its own shell's words, `hello: not found`.
- Operating systems: MC-DOS prints from its prompt with `PRINT`, which installs its resident part the first
  time and lists what is printing and what waits; UNIX, Linux and FreeBSD with `lp`, which answers with a request id
  (`-d` for the printer, `-n` for the copies), and `lpstat`, which lists the requests and, with `-p`, the printers.
- Operating systems: The Unix shells' `echo` takes `-e`, reading `\a` (the bell), `\n`, `\t` and `\\` in
  its text.
- Operating systems: screenfetch on Frames 95, XP and 11: a package of Frames' own manager, run at the
  Command Prompt, drawing the Frames flag with the version each gives for itself. Professional Larper now asks for all
  nine systems it installs on.
- Devices: The device tools at a Unix prompt: on Linux `lspci` lists what sits on the board (the board
  itself, its port controller, its audio and network, the graphics and expansion cards) and `lsusb` what is plugged
  into its ports, `lsusb -t` as a tree with each hub's ports under the hub and the free ports too; on FreeBSD `pciconf
  -lv` and `usbconfig`. A device the computer disabled is marked by each.
- Devices: The Device Manager on the Frames desktops, with an icon of its own, a monitor with a gear before
  it: the machine's hardware and every port it has, what is plugged into each and which are free, hubs with their own
  ports under them, and how many device ports are in use. Devices are listed by port, by type or by connection, and a
  device is disabled or enabled again from it, crossed out while disabled. Frames 95 keeps it in System Properties with
  the views as radio buttons and the actions as buttons under the tree; Frames XP has its console window, the views in
  the View menu, the actions on a right-click and in the Action menu, and a status bar that says what disabling a
  device does; Frames 11 has the views as a switch in its menu row.
- Devices: The Midsoft Diagnostics on MC-DOS and MC-NET, which have no Device Manager: `msd` takes the
  whole terminal and shows what the machine is made of (its processor, memory, graphics card, network, system and
  drives), and LPT Ports and COM Ports open the list of the board's ports with what is attached to each and whether it
  is on, where a device is enabled or disabled from the keyboard.
- Devices: KDE's Info Center has a second page, Devices by port, beside About this System: every graphics
  card with its outputs, the audio and the board's ports, each port beside what is plugged into it or free, a hub with
  how many of its own ports are in use, and a button that disables or enables the device selected.
- Devices: CDE's Workstation Info has a Devices... button that opens the workstation's devices in a dialog
  of their own: Video, Audio and every port by its name (COM1 and LPT1 on a Vintage machine) with what is plugged into
  it or free, and Disable and Enable for the device selected.
- Devices: Every row of the Device Manager and of the Info Center has its icon, drawn in the look of the
  desktop it is on (the period one of Frames 95 and the older Linux desktops, Frames XP's with its gloss, the flat
  modern one): the board's parts, every port, and every device that stands on one, the monitors, speakers and drives of
  each era with their own.
- Desktops: The Task Manager of every system shows the graphics card: Frames XP a Video Memory meter, its
  history and a box of its figures; Frames 11 a GPU page with how busy it is, how full its memory is, its cores and
  slot, and what holds its memory; the Plasma monitor a GPU card beside memory and processor; GNOME its video memory
  history; the System Monitor the card's name, its memory and its load.
- Desktops: The desktops move, each with the timings of the system it imitates. Frames 11, Plasma, GNOME and
  Cinnamon grow a window in out of clear as it opens and shrink it away fading as it closes (the window is gone from
  the desktop at once, and drawn going away for as long as that takes), each window fading as one picture, and carry it
  down to its button and back when it is minimized and restored; on Frames 95 and Frames XP only the title bar flies
  down to the taskbar and back, and windows open at once, as they did; KDE 2 and 3 and GNOME 1 send its outline to the
  button. The launchers slide out of their panels, fading in on the modern desktops (KDE 3's menus roll), Frames XP's
  menus and tooltips fade in, and GNOME's overview grows in. A desktop that comes straight up from its boot picture
  comes up under that picture's colour, which gives way to it. A monitor's face in the world shows everything where it
  ends.
- Desktops: More of each system's own motion. Frames XP's balloons fade in and out, and the desktop behind
  its Turn Off dialog drains to grey over a second and a half (a veil deepens instead where the graphics card cannot
  grey it). CDE's Front Panel has its busy light, which blinks while a program starts and while a copy runs. A wait
  with no known end (looking for printers, getting through to the Mainframe or a gateway, loading the network) has each
  system's bar: Frames XP's three green blocks crossing it, Frames 11's segment growing and shrinking, GTK 1's and KDE
  2's block going end to end, Breeze's and Cinnamon's sliding segment and Adwaita's bouncing one; Frames 95 and CDE had
  none and show the empty trough. The file managers of the period have their throbber in the toolbar's corner, Frames
  95's mark rippling like a flag, XP's with a light crossing it, Konqueror's gear and Nautilus's ring of dots, turning
  only while a place is slow to answer. Each console blinks its cursor to its own hardware's beat, on its screen and on
  the monitor's face alike: a VGA card's every 229 milliseconds (MC-DOS, MC-NET, UNIX and FreeBSD's syscons), Linux's
  framebuffer console every 200, the Frames console every 530 and CDE's dtterm every 250. The progress bars of the
  modern desktops glide to each new amount. Frames XP's Performance Options gains "Fade or slide ToolTips into view".
- Desktops: The desktops draw the player's pointer over the monitor's glass in their own system's cursors,
  as big as the computer's own pointer however large the desktop is drawn: Frames 95's arrow and hourglass, Frames XP's
  with the sand falling, the Aero ring of Frames 11, the X core cursors of CDE, GNOME 1 and KDE 2 and 3, Plasma's
  Breeze, GNOME's Adwaita and Cinnamon's DMZ-White, the later ones with their soft shadow blended into what is under
  them, never over a program's dialog. It turns busy while the program in front waits on the machine, and to its
  working pointer while a program starts or a copy runs (busy on a system that had no working pointer, and KDE bounces
  the program's icon beside the arrow as it starts); each turns at its system's pace, and stands in its first picture
  with motion reduced. Off the glass the game's own pointer is back, and the Desktop cursors setting turns the
  desktops' pointers off. A program's start, which the working pointer, KDE's bouncing icon and CDE's busy light show,
  lasts as long as the program's weight takes to load from the machine's disk at its processor's pace: about a second
  for a light program on a quick machine, up to five for a heavy one on a slow machine.
- Desktops: A file copy takes time: its size read at the pace of the slower of the two volumes (a hard
  disk, a solid-state or NVMe disk, a floppy, a CD, a DVD, a stick), or to another machine at the slowest cable on the
  way, and the file arrives when that time is up. A machine copies one file after another; a move to another volume
  takes as long, and putting a big file in the trash takes its disk's time. A copy that outlasts a moment shows each
  system's copy window: Frames 95's and XP's "Copying..." with the paper flying from folder to folder over a bar of
  blocks and the seconds remaining ("Deleting..." with the paper flying into the Recycle Bin), Frames 11's window with
  its speed graph and details, KDE 2 and 3's KIO progress dialog (which can be kept open), GNOME 1's gmc dialog and
  Cinnamon's File Operations; Plasma shows a notification over the panel and a ring filling at the tray, GNOME its
  operations pie and its popover, and CDE no window, only its busy pointer and busy light. Cancel calls off whatever of
  the copy is left, and the pause button of Frames 11's window, Plasma's notification and Cinnamon's File Operations
  holds the copies where they are until it is pressed again. The numbers are first estimates.
- Desktops: Each system's own page for its visual effects, in the Settings window, kept by the machine:
  Frames 95's Effects from the Display page, Frames XP's Performance Options from the System page (its presets, and a
  box for each effect, the shadows under the icons' names among them), Frames 11's Visual effects, Plasma's animation
  speed and desktop effects, KDE 2 and 3's window behaviour and menu effect, GNOME 1's wireframe, GNOME's Reduce
  Animation, and Cinnamon's effects, speed and the style of opening, closing and minimizing windows, each from
  Personalize. The pages that were dialogs keep their OK, Cancel and Apply. Only the effects there are on these desktops
  are listed; CDE and the text consoles have none. `config effect <name> on|off` and `config effectspeed <percent>` set
  the same from a prompt.
- Desktops: J's Computers' own client settings, beside the game's options: Reduce motion, off by default,
  which draws every desktop's windows, menus and boots where they end and holds every blinking and turning thing still;
  and Desktop cursors, on by default, for the desktops' own pointer.
- Desktops: New wallpapers, built from blocks the way the game's own art is: a stepped grass hill under slab
  clouds for Frames XP, a blue flower drawn like an item for Frames 11, a wall of Breeze-blue blocks for KDE Plasma, a
  blocky dusk with a square sun for GNOME and green block stairs for Cinnamon; Frames 95 keeps its plain teal. Frames 11
  hangs a dark version of its flower while its dark theme is on. They are pictures a resource pack can replace, under
  `assets/jsc/textures/gui/wallpaper/`, and the thumbnails in Personalize, which scrolls when it holds more than its
  window does, are the pictures themselves.
- Desktops: The rest of what the desktops drew out of rectangles is pictures too, in the same block style:
  each Frames edition's mark on its Start button, the sky Frames 95 starts on and the bands Frames XP welcomes and
  closes on, the marks KDE Plasma and Cinnamon come up behind, the pictures on CDE's front panel, the network and
  speaker icons of every panel, and the picture down the side of the Frames 95 wizard: a computer, a boxed program and
  a disk. The clock's hands, the calendar's day and everything that moves are still drawn over them.
- Desktops: File icons are pictures in each desktop's own style: a Frames 95 folder is not a GNOME one.
  Seventeen kinds of file, from folders and documents to Sigma source, programs, packages and pictures, each drawn at 16
  by 16 for every desktop, in the explorer, the file dialog, the studios' trees and on the desktop itself. They are
  files a resource pack can replace, under `assets/jsc/textures/gui/file/`.
- Desktops: Icons for every program on CDE: twenty-eight programs that run under it, from the Network
  Management Studio to Vim, Emacs and the desktops themselves, wore the Frames 95 icon there and now wear CDE's. The
  Help Viewer has an icon on every desktop it runs on, Workstation Info has one outside CDE as well, and a setup, the
  welcome and a window a Sigma program opens show their own icon on the panel and the title bar instead of the plain
  one.
- Desktops: A resource pack can recolour the computing screens. Every colour of them is a palette, under
  `assets/jscore/palettes/` and `assets/jsc/palettes/`: each hardware era's skin; each desktop's windows, panel, start
  menu and launcher, and the chrome each style of desktop draws its title bars, buttons, fields and tabs with; CDE's
  eight colour schemes; the terminals' inks, on glass and on paper, and their popups; the code and query editors and
  their highlighting; the accents Settings offers; the firmware's setup, self-test, boot menus and install screen, the
  installers' frames and pages, the splash screens and the systems' start and shutdown pictures; the monitor frames and
  the Server Rack's cabinet of each era; every program and game (the Network Interactor and Manager, the studios,
  Messenger, Files, Knot, Storage Insights, the Gateway, Cluster, Automation and Craft Planner managers, Paint, the
  Style Manager, Minesweeper, Snake, Solitaire and its cards); the Operation types' colours; the desktop's own colours
  (the crash page, a dragged label, the selection band, the tray balloon, the power shade); J's Core's components,
  widgets and dialogs, the green of a Vintage tube and the toasts' accents; and the Industrial machines' screens. A file
  gives a colour for each named role (`text`, `accent`, `panel` and so on), written `#AARRGGBB`. A pack's file may name
  only the roles it changes, and the others keep the colours the mod ships; a file that cannot be read is logged, and
  its screens keep those colours too. A change of pack reaches a screen that is already open. Only the colours an image
  file stores stay in it. A theme preset still puts on the accent the mod ships, since the machine that keeps it knows
  no resource pack.
- Desktops: Text is drawn plain, with no shadow, on every screen of the series: the labels, fields, menus,
  lists, buttons, tabs, terminals and the machine screens, which used the game's dark shadow and smeared on the light
  panels, and the last that kept one, Frames XP's window titles, its Start button and its Start menu's name and
  buttons, and the labels and check boxes of a window a Σ program opens. In J's Core, whoever paints a background still
  says which colour it is, and the rule for a shadow worked out from the letter and that ground is kept, so a shadow can
  come back where it reads better.
- Programs: Soundfoundry, Voidsoft's music player, for the desktops of the Legacy era and later. Its
  playlist and how it plays belong to the machine, so the music plays on with the screen closed, the next song follows
  when one ends, and it stops when the machine goes off. It plays out of the machine's monitors and speakers as its
  sound hardware plays them, at its own volume on top of the system's, with a balance that turns the left or right
  speaker down. It shuffles through the whole list before a song comes round again, repeats the list or stops after the
  last, and keeps playlists as `.m3u` files. Songs open in it, and songs brought from the player's own computer can go
  straight onto its playlist. A machine whose sound only beeps has nothing to play a song on, and says so. Its window
  wears a skin of its own, the same on every desktop: dark iron plates with rivets and displays lit in amber, the time
  in seven-segment figures, an analyser whose bars move with what is being heard, the song scrolling by with its rate
  and whether it is stereo, where the sound comes out, sliders for the volume, the balance and the point in the song,
  and the buttons to play, pause, stop and skip. The eject button opens a song or a folder of them, or imports songs
  from the player's own computer; the playlist under it adds, removes, picks, sorts and keeps lists from its buttons,
  plays a song on a double click, and can be put away with PL, and either part folds down to its bar. The keys Z, X, C,
  V and B go back, play, pause, stop and go on.
- Programs: Soundfoundry's sharing window, which NET opens, in the same skin: a search finds songs by their
  title, artist, album or file name among Voidsoft Music, the server's catalogue sold as the online store of the time,
  and the songs the other computers of the network running Soundfoundry keep in the `Shared` folder of their music
  folder, each listed with its size, the computer it is on and the slowest cable on the way to it, its signal bars
  following how fast a song really comes over that cable. A song picked and downloaded comes in at a speed in proportion
  to what that cable carries, the songs coming in at once sharing it (a catalogue song at the speed of the computer's
  own cable), with its progress and time left, and is kept in the music folder, and on the playlist when asked. It
  waits while the computer sharing it is off, goes on after the world is loaded again, and is given up on, saying why,
  when the song stops being shared. The downloads and the songs this computer shares have a tab each, and the bar along
  the foot says how many songs it shares, how many computers it reaches and how many songs are on their way. The
  Ethernet speed under `[soundfoundry]` in `jscomputers-server.toml` sets the scale. A window now opens inside the
  desktop's work area wherever it fits.
- Programs: Soundfoundry Server, a Voidsoft service for a server in a rack: it streams the music catalogue
  and the network's own library, which is the songs in the server's music folder, to the computers of the network. A
  song a computer sends it lands in a folder named after that computer. Each computer listening holds 4 MB of the
  server's memory, which the server's memory listings show, and a server with none left turns the next one away; a song
  playing from a server that goes off or leaves the network stops and says why. Several servers can serve one network.
- Programs: Soundfoundry on the Standard desktops, Frames 11 and the Linux desktops of that era, is
  Voidsoft's streaming player: a home page with the catalogue's albums, the network's songs and those downloaded; an
  album's page with its songs, each marked as on the disk or only streamed, and a button that downloads the album; a
  search through the catalogue, the network's library and the computer's own files; the computer's own files, brought
  from the player's computer or sent to the network's library; playlists, the liked songs first, kept as `.m3u` files;
  and the Soundfoundry Server streamed from, picked when there are several. Playing an album, a playlist or a page's
  songs puts them on the list; a song on the disk plays without a server. Songs download and go up at the speed of the
  slowest cable between the computer and the server. Its window wears Voidsoft's graphite and orange on every desktop,
  and is the first window drawn in its own skin that can fill the desktop.
- Programs: Covers on the Standard Soundfoundry: a catalogue album shows the `cover.png` (or `cover.jpg`)
  beside its songs, any other song the picture its own file carries, and a song with neither a cover made of its
  album's colours and initials.
- Programs: Music files on a computer's disk: Ogg Vorbis (`.ogg`) and Wave (`.wav`), with an icon of their
  own in every desktop's style. A song is brought from the player's own computer, picked in their system's file dialog,
  into the system's music folder (`Users/Public/Music` on Frames, `Music` in the home folder on Linux, FreeBSD and
  UNIX), and is refused before it is sent when the disk has no room for it; one that finds the room gone by the time it
  has arrived is said not to have gone in, rather than to have. The recording stays on the server and the disk keeps a
  file naming it, but that file weighs what the song weighs, by the disk's era like any other file, and an archive with
  songs packed in it weighs them too; the Archiver shows their sizes in megabytes. A song cannot be edited or added to,
  renamed into text, or made out of text.
- Programs: The server's music catalogue: the albums its owner puts in
  `config/jstech/soundfoundry/catalog/`, a folder each, and those a data pack carries in `soundfoundry/catalog/`, named
  by an optional `album.json`, else by what their songs' tags say, else by the folder. It is read when the server starts
  and when its data packs are reloaded, and `/soundfoundry catalog reload` reads it again for an operator, saying how
  many albums and songs it found; a file it cannot read is passed over and named in the server log. `catalog` under
  `[soundfoundry]` in `jscomputers-server.toml` turns it off. The documentation has a page on music on a server.
- Sound: J's Computers' machines make their sounds, from real recordings. A computer's power button clicks;
  a computer beeps once when its self-test passes, through the Transition, whose firmware is still a BIOS, while from
  the Standard on, with a UEFI, a machine comes up quiet; a Vintage computer comes on with the noise of its fan and
  drives; a computer with a hard drive hears it spin up, turn while it runs and wind down when it goes off, while one
  with a solid-state disk stays quiet. A monitor sounds as it lights. The drives sound as media go in and come out: a
  floppy disk slides in and is ejected, the tray of a disc drive and of a Pattern Encoder rides out and in, a USB drive
  is plugged into and pulled out of a Dock Station, and a Floppy Drive's head is heard stepping while a system or a
  program installs from its disk. Each running server in a rack is heard by its fans, and five or more running close
  together, in any number of racks, are heard as the hum of the room instead.
- Sound: More machine sounds: a Vintage or Legacy computer switched on with parts that do not make a
  computer (no processor, no memory, parts its board does not take) beeps its self-test failing; a hard drive is heard
  seeking while its machine boots, installs, or reads and writes files on it; a picture tube is heard going dark, and
  a flat panel goes dark silently; a server or a rack unit slides into and out of its bay on its rails, and a rack that
  is broken drops them quietly; a CD or DVD drive is heard turning while a system or a program installs from its disc;
  and a running Vintage Mainframe's tape reels are heard turning.
- Sound: Frames 95, XP and 11 have their own sounds: a chime when the desktop comes up, the same chime when
  the system shuts down, and an error sound when it raises an error box. They come out of the computer's monitors and
  speakers, heard by everyone near them, and only through a sound card or the sound on the board: a machine with
  neither, or with no monitor and no speaker, only beeps. They are sound cues picked by the system a machine runs, so a
  resource pack can give any other system chimes of its own.
- Sound: The Unix desktops have their own sounds, taken from the sound themes they ship: GNOME and Cinnamon
  the freedesktop.org theme's error, notice, bell and device sounds, and GNOME on a Legacy machine the start-up,
  shut-down, error and notice of its second series; KDE Plasma the Ocean theme's chimes, error, notice, bell and device
  sounds, and on a Legacy machine the Oxygen theme's. GNOME today, like the real one, makes no sound coming up or going
  down. The Frames editions gain a notice and a bell, and XP and 11 their device sounds. A system sounds its notice
  when its desktop raises a notice, and when a craft, a program's setup window or a build in Virtual Studio finishes;
  its error when a craft, a query or a build fails; its bell when a click lands beside a box waiting for an answer, or
  a Unix shell prints the bell character; and its device sounds when a USB drive goes into or comes out of a Dock
  Station of a computer up at its desktop, or when its network comes up or goes down. The systems with no bell of their
  own (MC-DOS, MC-NET, FreeBSD and UNIX at their console, and CDE) ring the speaker in the case instead, as does a
  machine with no sound to play one.
- Sound: The minefield clicks as its cells are opened and flagged, goes off when a mine is opened and plays
  a jingle when it is cleared, out of the computer's monitors like the system's sounds.
- Sound: Each system keeps its own sound settings on its disk: how loud it plays, whether it is muted, and
  where its sound goes, out of the monitors, the speakers or both (both on a fresh system). A choice with nothing linked
  to play it gives way to what is linked, so a machine with somewhere to play is never silenced by it. On every system,
  `config volume 60`, `config mute on` and `config output speakers` change them and `config` lists them. They touch
  only what the system plays; a machine's own noises, its drives and fans, stay as they are.
- Sound: Every desktop turns its sound from the speaker on its panel, each in its own way: Frames 95 and XP
  open the small Volume popup with an upright slider and a Mute box; Frames 11 its quick settings, with an arrow that
  opens the choice of output; KDE Plasma its Audio Volume applet; GNOME its system menu, dropped from the top bar;
  Cinnamon its sound applet with a Mute output switch; and the period KDE and GNOME of a Legacy machine the mixer popup,
  whose Mixer button goes to the settings. The speaker wears a red cross while the system is muted, tells the volume
  when the pointer rests on it, turns it a step for each notch of the wheel, and opens a menu with Sound settings on
  the right button. CDE, which keeps no speaker on its panel, has an Audio page in its Style Manager: the volume on a
  scale, Mute, and the monitor and the speakers as toggles that may both be on.
- Sound: The Settings window's Sound page: the volume, Mute, the output, what plays the sound (the sound
  card by its name, the board's own sound or the speaker in the case), the speakers linked with the side each plays,
  and Test, which plays the system's startup sound the way the settings now have it. A speaker's screen says it is off
  while its computer plays only out of the monitor.
- Sound: A computer's sound hardware plays as many sounds at once as it has voices: 9 on an FM card, 32 on
  a wavetable card, 64 on a board's own sound, and one in the case. A stereo song takes two voices of a card that plays
  both sides and a mono one takes one, each note of a chord one and each chime of the system one. A sound that finds no
  voice free takes those of the sound that started first, which stops, and Soundfoundry says so when it was its song; a
  new beep cuts the one before it off. A paused song holds no voice.
- Σ and Σ#: Σ and Σ# have versions, one number for both: 1 is the language as 0.4.0a shipped it, and this
  release brings 2. The version lives in the compiler's package, sgsc 2.0 being Σ# 2, so a machine whose compiler is
  still 1.0 builds Σ# 1 until an upgrade brings it up (`pckmgr upgrade`, the upgrade verb of each Linux and BSD
  manager, or on MC-DOS installing the compiler again from newer media). A build can be held to an older version with
  `--lang N` on sgsc and scc, or with a `langversion: N` line in a project, and what came later is refused where it was
  written: "'Sound' needs Σ# 2; this project is Σ# 1". Both compilers say which they are before anything else ("Σ#
  Compiler 2.0"). The editors follow the machine's compiler, and Virtual Studio the project as well: the list of
  suggestions offers only what that version has, and the margins and the builds hold a file to it.
- Σ and Σ#: Virtual Studio's Project Properties has a Language version under the Platform target: Default,
  which follows the installed compiler and says which one it is ("sgsc 2.0"), and a button for each version of the
  language. A version's button writes `langversion: N` into the project and Default takes the line out again; under
  them, the error a lower version gives for what came after it, and the line the choice wrote.
- Σ and Σ#: Programs make sound. Σ# and Σ have `Sound.Beep`, a beep out of the speaker inside the case;
  `Sound.Tones`, a tune through the sound card, written as notes by name or pitch (`C4:250 E4 G4 C4+E4+G4:500`) with
  rests, chords and lengths; `Sound.Play` and `Sound.Stop`, a song from the machine's disks out of its monitors and
  speakers; and `Speaker.Named`, a linked speaker found by its name, which plays a song out of itself alone. A tune
  holding something that is no note stops the program, naming it. A machine with no sound card plays its tunes out of
  the case, one square note at a time. The documentation of the language has a section on it.
- Σ and Σ#: Σ 2 brings the old names the languages of those machines used, written with no type in front
  of them, for what the library already does: `puts`, `gets`, `exit`, `abs`, `sqrt`, `pow`, `floor`, `min`, `max`,
  `strlen`, `strstr`, `atof`, `itoa`, `sprintf`, `rand` and `srand`. Each is the library's own call written the short
  way (`puts(s)` is `Console.PrintLine(s)`, `strlen(s)` is `s.Length`, `rand()` is `Random.Next(32768)`), so a program
  compiles to the very listing the long way gives, and Σ# has them too. `sprintf` reads its format as `printf` does and
  gives the text back instead of printing it. A method or a variable of the program's own under one of those names is
  still the one called, so no program changes. Σ's `Standard` library gains `Random` in the same version, with `Next`
  and `Seed`. The editors offer the old names, each way it is written, priced as the call it stands for, and only to a
  project whose version has them; `computers/docs/SIGMA.md` lists them with the long way of each.
- Σ and Σ#: `printf` and `sprintf` in Σ 2 read the rest of what C wrote in a hole: flags, widths,
  precisions, `%u`, `%x`, `%X`, `%o`, `%e` and `%E`, and put the value in the hole the way C does (`%05d` of -42 is
  `-0042`, `%.2f` rounds the number the machine holds half to even). A number with a fraction and no precision is still
  written as the language writes it. A plain hole compiles to the same listing as before; one of these is written down
  as a single call that formats the value, and the first version refuses it for the version it needs.
- Σ and Σ#: Σ 2's small helpers: `strcmp`, `toupper`, `tolower`, `isdigit`, `isalpha`, `isspace`, `itoa(n,
  base)` for a base from 2 to 36, and `atoi`, which reads text that is not a number as 0. They stand for calls the
  library gained in the same version and that Σ# can write the long way: `string.Compare`, the `char` type's `ToUpper`,
  `ToLower`, `IsDigit`, `IsLetter` and `IsWhiteSpace`, `Convert.ToString(n, base)` and `Convert.ToInt(text, fallback)`.
  A member added to a type the first version had is refused there the way a later type is ("'string.Compare' needs Σ#
  2"), and the editors do not offer it to a project held to that version.
- Σ and Σ#: A program's Main in Σ 2 may be `static int Main()`, whose answer is the code the program ends
  with (what a parent reads from `Process.ExitCode`, unless the program ended itself with `Program.Exit`), and may take
  `string[] args`, handed the words the program was started with. The first version refuses both shapes for the version
  they need.
- Σ and Σ#: A program's console keeps an open line, the way the consoles of the old machines did:
  `Console.Print` and a `printf` with no line break leave the line open for what follows, `PrintLine` and a break end
  it, and it ends when the program does. A program that waits for a line asks with what it left open, which stands
  where the prompt was at a desktop's terminal and at a machine's own prompt, and the answer typed goes on the same line
  (`How many ingots? 16`). What is typed is written into the program's console as it is typed, so every terminal looking
  at it shows it once and a save keeps the whole exchange, the open line included. Σ 2's `putchar` prints one character
  on the open line, the `Console.Print(char)` it stands for.
- Σ and Σ#: Reads of less than a line in Σ 2: `getchar` takes the next character typed, the line break at
  its end included, and `scanf("%d", out n)` reads one value into the variable handed with out (`%d`, `%i` and `%u` a
  whole number, `%f` and `%e` a number, `%s` a word, `%c` a character), giving 1 when there was one and 0 when what was
  typed was not one; what is left of the line waits for the next read. They stand for `Console.Read()` and
  `Console.Scan(out value)`, which Σ# can write the long way. Text that is not the value asked for lets its line go
  rather than stopping every read after it.
- Σ and Σ#: Files as C's stdio works them, in Σ 2 and Σ# 2: `FILE f = fopen(path, mode)` with C's six
  modes, `fclose`, `fgets(out line, f)`, `fputs`, `fprintf`, `fscanf` of one value, `fgetc`, `fputc`, `feof`, `rewind`,
  `fseek` and `ftell` counted in characters, `remove` and `rename`, on the machine's own files and the same terms as
  `File.*`. A file opened is one of the program's own objects, kept with it in a save; what it writes reaches the disk
  when the file is closed or when the program ends with it open. They stand for `File.Open`, `File.Move` and the new
  `FILE` type's `Close`, `ReadLine`, `Read`, `Scan`, `Write`, `Seek`, `Position` and `AtEnd`. A program holds only so
  many files open at once, by its machine's era: 8 on a Vintage machine, 20 on a Legacy one and 64 from the Transition
  on, after which `fopen` gives `null`, as C's does when a table of open files is full. The count is of the files the
  program holds, so it is the same after a save and a load.
- Σ and Σ#: `strcpy(out dest, src)` and `strcat(ref dest, src)` in Σ 2, in C's order, compile to the
  assignment and the joining written by hand (`dest = src`, `dest = dest + src`), to the same listing. `ref` is written
  for `strcat` alone; a variable called `ref` is still a variable.
- Σ and Σ#: The widgets of Σ# 2 for programs' windows: `TextArea`, `NumberBox`, `Slider`, `RadioGroup`,
  `ComboBox`, `TabView`, `GroupBox`, `ScrollView`, `Table`, `TreeView`, `MenuBar`, `ContextMenu`, `StatusBar`, `Image`,
  `Chart`, `LogView`, the system's own `OpenFileDialog` and `SaveFileDialog`, and the computers' own `ItemSlot`,
  `ItemPicker` and `OperationView`. Each system draws them in its own look, Frames 95, XP and 11, KDE 2 and Plasma,
  GNOME 1 and GNOME, Cinnamon and CDE: a radio button is round or a diamond, a tree opens with a boxed plus or a
  chevron, a slider's thumb is a raised block or a dot of the accent. Each is saved with its program like the widgets
  before it.
- Σ and Σ#: A Σ# program on a machine that only has its terminal, as the Vintage systems do, MC-DOS among
  them, opens its windows there in letters, as the full-screen programs of the age drew their dialogs, instead of
  stopping for want of a desktop: the machine's ground in blue, a menu bar along the top, the window in a double frame
  with its shadow, the status line along the bottom. Tab moves between the widgets, the arrows move inside one, Enter or
  Space presses, Escape shuts what is open, F10 opens the menu bar, and a click lands where it is. A picture, a chart,
  an item, an operation, a canvas or a component that draws itself has no letters to be drawn in, and a program making
  one there stops, saying so; a machine with neither a desktop nor a terminal still stops it, saying so.
- Σ and Σ#: `GenericComponent`, a component of a kind another mod adds: it holds any value of the language,
  copied when it is handed over and charged by its size (a draw and the price of every started 4 KB, in the editor's
  tooltip and when it runs alike), and tells the program what a player did as a `ComponentAction`, a name and a value,
  through `OnAction`. What it holds is checked against the bounds every component shares (no handlers, files, threads,
  windows or widgets, nothing that holds itself, at most 32 KB, sixteen levels deep and 4096 parts) and against what
  its kind takes. A game without the mod shows a placeholder naming the kind. A kind that reaches outside the game is
  off unless the server's settings and the player's own both turn it on (Outside components, in each).
- Σ and Σ#: A program a mod writes in Java can open a window of its own on a desktop, drawing itself or a
  surface of pixels or of the graphics card, for whoever opened it; another player at the machine and the monitor's
  face in the world see a placeholder in its window, and one whose drawing fails shows the placeholder from then on. A
  window with a surface holds video memory on the machine, as a paint program's does.
- Manuals: The Guide to Operations, J's Computers' own manual: a beige binder with a cyan band, in the
  mod's tab among the programs, whose bar lights blue blocks one after another as a desktop of the 2000s did while it
  loaded. It is a guide written to be read, in thirteen chapters, from starting a first computer to the achievements
  and the other books: what a computer is in the mod, a first computer built part by part, the firmware with pictures
  of the real BIOS and UEFI screens of each age, the parts inside a computer, the computers, their systems and
  programs, the network, Operations and their catalogue, storage, autocrafting and the devices, each idea before the
  parts that serve it, and what a first network needs (a Mainframe runs nothing until a system such as MC-NET is
  installed on it, so it needs a disk and a graphics card too).
- Manuals: Six books beside the Guide to Operations, each an item among the programs of the J's Computers
  tab, and each dressed as the manuals of its systems' time were: the Frames Resource Kit, for MC-DOS and every Frames,
  a white paperback with Midsoft's blue spine and band; the Linux Desk Reference, for Fedora, Debian and Ubuntu,
  graphite on a wire coil with a green prompt; Linux by Hand, for installing Gentoo and Arch Linux by hand, a kraft lab
  notebook of squared paper with paper flags, a pasted label and an INSTALL LOG stamp; the Daemon Handbook, for FreeBSD
  and UNIX System V, a red cloth hardback in gold with a ribbon; Learning IQL, purple, with a table of results on its
  cover; and the Book of Sigma, white with a large blue Sigma. The three books of the UNIX-like systems share their
  chapters on the shell, the desktops, the editors at the terminal and finding help. They are written whole: the
  Midsoft systems, MC-DOS, the Frames desktop, programs and editions and the Command Prompt; the Linux distributions
  and their install; Arch Linux and Gentoo by hand, the disks and what to do when the reboot refuses; FreeBSD and UNIX
  System V; IQL from a first query to its engines, tools and recipes; and Sigma from a first program to its library,
  errors, packages and worked examples. Every command a system runs has its page in that system's book, every program
  and system is named or explained, every verb and clause of IQL is in Learning IQL, and every member of the Sigma
  library and every error of its compiler is in the Book of Sigma. Every page speaks to its reader, says what its
  numbers count, and a word used before its own page leads there. In English and Brazilian Portuguese.
- Manuals: Twenty-one scenes in the Guide to Operations, each beside the page it shows, with numbered
  balloons: the first computer and its monitor, the front of a case and a case open with every part in its seat, a
  running Mainframe with its service panel off, a Server Rack, a supercomputer, a datacenter, a Cluster Management
  Computer and its racks, monitors joined into one screen, devices on a hub, the Dock Station, a first network, routers
  and fibre, failover, storage in a rack, buses at a chest and a furnace, the whole autocrafting line, the Pattern
  Encoder, an Input Router and a Receiving Bus, a Redstone Interface lighting a lamp, and the Network Gateway beside a
  ComputerCraft computer.
- Manuals: The manuals inside the computers, beside the manual pages of each machine's commands, in each
  system's own help. Every desktop has Help: Frames 95's Help Topics with its Contents, Index and Find and a topic
  window of its own, XP's Help and Support Center, 7's Help and Support, Get Help on 10 and 11, KDE's Help Center, the
  Help of GNOME and Cinnamon, and CDE's Help Viewer, each with the books of the Technical Reference, the Guide to
  Operations and the Plant Drawings, a search over the entries and the commands, links between pages, and Back. At a
  prompt, `help` on MC-DOS and MC-NET takes the whole screen in the sixteen colours, with its contents, index, links
  and Find; `info` on a Linux distribution reads every chapter, section and entry as a node with its menu; and `man` on
  UNIX and FreeBSD pages an entry as a page of section 7 (`man graphics-cards`). A system's help opens first on the
  book written for that system, whose top page lists the other manuals after its chapters, so a Help with no tree of
  its books, as GNOME's and CDE's, still reaches every one.
- Manuals: The computers' help programs read the manuals' new parts: a table of several columns as columns
  of text, set out row by row on a screen too narrow for it; listings and sessions as their lines; keys by their names;
  scenes as their captions and the list of their balloons. A command whose page a manual prints shows that page at
  `man`, at `HELP` on MC-DOS and in each desktop's Help.
- Manuals: Pages for the commands in the manuals, made from each command itself: what it is for, how it is
  typed, what it does, a table of its options and one of its examples, every system it runs on (with the package to
  install first, where one is needed, said once when every system needs the same one) and the commands to read next,
  each leading to its own page. They say what `man`, `help` and `/?` say at a prompt, word for word, so the book and the
  machine never disagree.
- Modpacks: With KubeJS installed, a modpack's scripts reach J's Computers as `JsComputers`:
  `JsComputers.installer('frames_95')` and `JsComputers.programInstaller(...)` give an installer with its software
  written on it, which no plain item id can name, `JsComputers.readyDisk(...)` a disk with a system already on it, and
  `JsComputers.systems('legacy')`, `JsComputers.programs(...)` and `JsComputers.eras()` list what there is. With the
  item tags below, a modpack can give J's Computers recipes and chest loot of its own. KubeJS stays optional: without
  it, nothing of it loads. The page Recipes and loot (`computers/docs/MODPACKS.md`) shows how, with a datapack or with
  KubeJS, and the Guide's first page and its page on the books say a modpack can give the mod recipes, which the recipe
  viewer then shows.
- Modpacks: Item tags for J's Computers, so a datapack or a script can ask for a whole group of its things:
  `#jsc:era/vintage`, `#jsc:era/legacy`, `#jsc:era/transition`, `#jsc:era/standard` and `#jsc:era/advanced` hold
  everything of an era, and one tag per shelf of the creative tabs holds that shelf in every era:
  `#jsc:personal_computers`, `#jsc:crafting_computers`, `#jsc:cluster_management_computers`, `#jsc:mainframes`,
  `#jsc:racks_and_servers`, `#jsc:rack_bays`, `#jsc:peripherals`, `#jsc:network`, `#jsc:components` and
  `#jsc:programs`. J's Core writes them from the tabs, which a mod's tab or shelf asks for when it is declared.
- Creative tabs: J's Computers shows its things in six creative tabs: one for what every era shares, then
  one for each era from the Vintage to the Advanced, side by side in that order, with the era's own icon (a floppy, a
  CD, a GeForce 8800 GT, a Haswell board and the RTX 5090). Each tab has the same shelves: Personal Computers, Crafting
  Computers, Cluster Management Computers, Mainframes, the server rack with its servers, the rack's bays, the
  peripherals, the network, the components, and the programs (blank media, then the installer of every system and
  program of that era). A thing is in the tab of the era it carries (a machine's chassis, a part's specification, a
  cable's generation, a medium's format), and in one tab only.
- Advancements: Sixty-six advancements in four tabs. Hardware follows the machines, from the first
  self-test and the eras a computer can be built in up to racks, datacenters, clusters and supercomputers; the Time
  Traveller challenge asks for a working computer of every era, from the Vintage to the Advanced. Operating Systems has
  one for the first install of each system, the prompts and desktops, and challenges for installing every distribution
  and running screenfetch on every system that takes it; the three advancements of the old Computers tab moved into
  it, so a world that had earned them shows them unearned there. Networks & Operations covers joining a Mainframe,
  Operations, IQL, autocrafting and the ways a network goes wrong, and Sigma goes from installing the compiler to a
  program that stays up for a week. Some stay hidden until earned, and the one for hearing a ComputerCraft computer
  through a Network Gateway exists only when ComputerCraft is installed.
- Advancements: An advancement goes to the player who caused it. What a machine does on its own, such as a
  self-test ending, a job firing or an Operation finishing, goes to whoever works that machine: the last player to place
  it, open its screen or build it, which the machine keeps across restarts. An Operation typed at a terminal goes to
  the player who typed it, however long it takes to finish and across a restart of the world. What a player earns while
  they are away is given to them the next time they join.
- Documentation: J's Computers' documentation, in its `docs` folder, written for a reader who knows nothing
  of the mod yet, with what can go wrong at the end of every page: to players their first computer and network, the
  hardware and what every number on a part means, the systems and how to install them, the network and IQL, and
  autocrafting; and to addon authors everything a computer is made of, with the code that adds each. The cables are
  explained in `computers/docs/CABLES.md`: the shared cable block and its colours, each data line with its cables,
  speeds and ranges by era, the routers and repeaters, the buses and crafting parts, and the peripheral cables. The
  pages on cables, Σ#, ComputerCraft and music moved to J's Computers' folder.
- Design: The design of J's Computers, in `computers/docs/design`: one page per subject, from the eras and
  the hardware to the network, Operations, the systems, Σ#, sound and the API, each saying how its system works and
  ending with what is designed and still to be built, gathered on the first page; with the formulas in one place and a
  catalogue of every part of every era with its figures. It follows J's Industrial's design where the two meet: how
  hardware is made with and without J's Industrial, the energy computers draw, the cable systems, storage for every
  state of matter, research groups in the Cluster Manager, and recipes that stay visible before they are researched;
  and J's Space's: the computers J's Space adds, its telemetry line, the Enigmatic hardware and networks across worlds.
  The series' README now says plainly that every mod of the series depends only on J's Core and never on another mod of
  the series.
- Translation: Brazilian Portuguese (pt_br) for J's Core, J's Computers and J's
  Industrial: every word the mods show, from the blocks and items to the desktops, the programs, the terminals and the
  installers. The names of the fictional products and makers, the commands a player types and the files on a virtual
  disk stay as they are.
- Logos: Logos and icons for the series and for each mod. The mods list shows each mod's
  logo over the series logo, mod list screens that show an icon show each mod's own, and the READMEs carry the logos.

### Changed
- Operating systems: Every edition of Frames goes down when a program it has no memory left for is opened,
  a window, a program started at its prompt or a service, instead of refusing it: Frames 95 at once, and Frames XP, 7,
  10 and 11 after a balloon that warns, once the memory passes nine tenths, naming the programs that hold the most. The
  crash brings the machine itself down: its blue page, in the style of each edition's real one, is on the monitor for
  everyone looking at it, in the world too, and nothing typed or clicked at it reaches anything. The programs the
  machine was running die with it, its session ends, and once the page has stood its time the machine starts over from
  its self-test into an empty session. Frames 95's crash was a picture on the player's own desktop only: the keyboard
  still reached the program behind it, and a player who left the monitor during it came back to every window open
  before the crash. Linux, FreeBSD and UNIX have their own crash pages too, their kernels' panics on the console.
- Operating systems: Linux, FreeBSD and UNIX no longer refuse a program they have no memory left for: as the
  real kernels do, they let it start and then end what holds the most, a window, a program or a service, until
  everything fits. Each one is logged in the kernel's own words (`Out of memory: Killed process 1234 (calc)` on Linux,
  `pid 1234 (calc), jid 0, uid 0, was killed: out of swap space` on FreeBSD) and printed on the console, and the new
  `dmesg` lists those lines after what the kernel found as it came up. A desktop closes the window that went and says
  why in a balloon; a program ended in front of a terminal leaves the shell's `Killed` and gives the prompt back; a
  service ended stays down until the machine starts over, a Mainframe's network engine, Automation Engine and Mirror
  included. Only when nothing is left to end does the kernel panic, on its own page, and the machine starts over: a
  machine whose system and desktop alone hold more than it has panics as soon as it is up.
- Operating systems: What a program holds in memory grows with the era of the machine it runs on, as
  software grew with the machines it was written for: each program holds what it declares on a Legacy machine, a
  sixteenth of that on a Vintage one, eight times on a Transition, thirty-two on a Standard and a hundred and
  twenty-eight on an Advanced, the tools a system ships included (16 MB on a Legacy machine). Each edition of Frames
  holds more of itself, Frames 95 32 MB, XP 128 MB, 7 1 GB, 10 3 GB and 11 8 GB, so the typical machine of each era,
  two sticks of its middle size, holds its system and about eight programs, and filling the board pays. The Linux
  distributions, FreeBSD and UNIX stay light, and a Linux desktop holds a little more than one program: KDE Plasma 80 MB
  on a Legacy machine, GNOME 72, Cinnamon 56 and CDE 8.
- Operating systems: Frames 11 installs from the Advanced era on, and the Standard era has Frames 10. The
  family now runs Frames 95, XP, 7, 10 and 11, and a program asking for a newer Frames reads it in that order. "More
  like, Bloat 11" follows "What Happened to Frames 9?" in the Operating Systems tab, as "Never Upgrading" follows "The
  goat".
- Operating systems: Frames 11 calls its file manager File Explorer, as Frames 10 does, rather than Files.
- Operating systems: FreeBSD's prompt is root's, as a machine fresh from its installer stands at:
  `root@host:~ #`, with `root@host` in red and the rest in the prompt's own colour.
- Operating systems: `apt upgrade`, `dnf update` and `upgrade`, `pacman -Syu`, `emerge --update @world` and
  `pkg upgrade` bring the installed packages up to the versions the Mirror serves, as `pckmgr upgrade` does; `apt
  update`, `pacman -Sy`, `emerge --sync` and `pkg update` still only read the lists.
- Operating systems: A manual page's paragraphs wrap to the width of whatever shows them, at a terminal,
  under `--help` and `/?`, and in the Help Viewer, with the lines they wrap onto set in under the first, instead of
  breaking at fixed places. The Help Viewer files every command under what the command says it is for, so each command
  sits under the same heading wherever it is listed.
- Terminals: The terminals write in the game's font, one character to a cell, and a monitor's console draws
  it at the machine's display scale, the same scale its desktop is drawn at.
- Terminals: A desktop's terminal window opens eighty columns by twenty-four rows, as terminals do, and
  smaller only when the desktop has no room for that. Its rows, and those of the terminal inside an editor, are as far
  apart as the full-screen terminal's, so what is drawn in characters keeps its shape instead of being squashed flat.
- Desktops: Save in the Editor, or Ctrl+S, on a page never saved opens Save As to ask where and under what
  name, rather than writing untitled.txt without a word.
- Desktops: The explorer's rows, the file dialog's and those of the file trees in Virtual Studio, Virtual
  Studio Code and Exposure are tall enough for a 16-pixel icon, as a list of small icons on a real desktop is. The file
  dialog opens taller to make room for them.
- Desktops: What moves while a machine comes up and goes down (Frames 95's running bar, Frames XP's blocks,
  the rings and running dots of Frames 11, GNOME and Cinnamon) moves smoothly between ticks, on the clock every motion
  is read against, and stands still in its first position for a player who reduced motion, Frames XP's blocks standing
  at the left end of their trough rather than outside it.
- Desktops: A desktop's windows are known by the program they belong to rather than by the name they show,
  so a machine's layout comes back the same whatever desktop or language it is looked at under, and the Task Manager
  and the System Monitor list each window by the name the desktop gives its program.
- Desktops: The desktop's code is split into parts by what each one does, apart from the screen that shows
  them: where it sits and how big it draws, how its owner chose it should look, what it tells the player, the power
  dialog, the machine's memory as it weighs it, its menus, the inventory laid over a window, what it can start, its
  launcher and panel, the window manager, the layout the machine remembers, how it opens a program or a file, what the
  pointer drags, where a click, a key or the wheel goes, and how it is painted. The desktop draws onto any surface that
  gives it a size, so it can be drawn with no screen open.
- Σ and Σ#: A box typed into tells its program's handler at most once a tick, holding every letter typed by
  then, so a player typing fast no longer fills the program's queue with a call a key. A window carries at most 128 KB
  to the screens showing it, whatever its program holds; past that, what its last widgets hold is left out and they say
  so.
- Σ and Σ#: A widget asking for a width or a height gets it down to 8 pixels; anything under 60 used to be
  raised to 60, the least a window may be, so a short widget pushed what came after it out of its window.
- Σ and Σ#: try, catch, finally, throw, goto and const, and comefrom, abstainfrom and reinstate after
  INTERCAL, are kept for a later version of Σ and Σ#: written as a statement or as a name, each is refused at the word
  with what to write until then (S2014), where it failed with a message about something else.
- Σ and Σ#: The words of access hold in Σ and Σ# as in C#: a private member, which is what a member with
  no word is, is reached only from its own type and the types nested in it, a protected one also from the types built
  on it, and reaching one from anywhere else is the error S3060. They were read and ignored. internal is taken as public
  is. The Book of Σ and the description of Σ# say so, and how shifts work.
- Σ and Σ#: The instruction set of the Vintage processors is called IA-16 (it was x86-16): a project that
  names `jsc:x86_16` names `jsc:ia_16`. What a processor understands (IA-16, x86, x86-64) is its instruction set: the
  firmware lists it as the Instruction Set, a build of mixed processors is refused for mixing instruction sets, and
  `sgsc --arch` asks for an instruction set by the same ids and names as before. The word architecture is left for the
  design of a chip.
- Hardware: How much a processor orchestrates counts the design of its cores as well as how many there are
  and how fast they run: a newer design does more in each tick of its clock, and two threads a core add a fifth. An old
  chip at a high clock no longer outruns a better one that came after it. Vintage machines orchestrate less than before
  (a 486DX2 one item a tick, a K6-II 11) and Standard ones up to three times more (a 4790K 2,074), and no processor does
  less than one item a tick. A Crafting Computer that does less than one run a tick keeps what a tick's work leaves over
  for the next, so a run takes as many ticks as it costs.
- Hardware: A server's RAID controller and read cache are expansion cards now, not gadgets in the rack's
  front bays: Vaultis makes an Array and a Cache for each era's slot, from ISA to PCI-e 4.0. The Array joins the drives
  of the server it sits in and keeps the array's mode on itself, so a server pulled from its rack takes its array with
  it; the Cache cuts the server's reads by 10% on the ISA card, 15% on the PCI one, 20%, 25% and 30% on the PCI-e 2.0,
  3.0 and 4.0 ones. In any other computer a storage card sits in its slot and does nothing. The front bays that took
  gadgets take drives: a 1U server has 1 drive bay in the Vintage, 3 in the Legacy, 5 in the Transition, 4 in the
  Standard and 5 in the Advanced; the Storage Server 10, the Compute Server 2, the Supercomputer Node 2 and the Advanced
  one 3.
- Hardware: The Legacy 1U server takes two expansion cards rather than one: its board has no video of its
  own, so one slot goes to the graphics card a monitor needs and the other is free for a storage card.
- Hardware: A disk goes in a computer, and in a Server Rack's drive bay, of its era or a newer one: an NVMe
  made for the Standard age no longer fits a Vintage computer, while an old disk still goes in a newer machine. A disk
  already in a computer stays.
- Hardware: A part's tooltip names its slot and its memory as the parts' own sheets do: PCI-e 3.0, AGP 8x,
  DDR3. A medium's tooltip names its format in the player's language ("Floppy", "Blu-ray") instead of the code's name
  for it.
- Hardware: A compute card is counted at the clock it is rated at, the one a card with no fan of its own
  holds in a server: the Tessera K40 does as much as the Vertex GTX 780 Ti on the same chip. The Integra Phi 9000 has a
  new icon.
- Hardware: The Vintage server boards hold the Integra Pentix Pro, as the boards of the time did: the MF
  MTX-V of the Mainframe takes four on Socket 8 and the MF EEB-V two. The Socket 7 chips stay on the desktop boards.
- Hardware: Vintage names, fixed to their years: the MF AT Standard Motherboard is the MF AT Classic, the MF
  PowerBasic 300B is the MF PowerBasic 300 (its id follows, `jsc:psu_300`; the Bronze seal came a decade later), and
  the graphics cards carry their makers of the time: the Artisan 3D Blaster, the Envya Prism 4 and the Tridex Voodoo
  GFX, while the VGA-256 is IBM's own and carries none. Every Vintage part has a new icon drawn from the real one.
- Hardware: Legacy parts that never existed as named give way to real ones, and their ids follow: the
  Velocion Sprint XP 3800+ is the Sprint XP 2800+ (`jsc:cpu_velocion_sprint_xp_2800`), the dual-core Velocion Dual
  240, 280 and 285 are the single-core Velocion Optera 244, 248 and 250 of their years, and the two-way LGA 775 server
  board is the MF EATX Legacy Motherboard (2x Socket 604). The Integra Vertex processors are the Integra Pentix, the
  name of their line (`jsc:cpu_integra_pentix_700` and on), which leaves Vertex to the graphics cards.
- Hardware: Legacy boards take the memory and the bus their chipsets had: the Socket 370 board SDRAM on AGP
  4x, the Socket A board SDRAM and DDR, and the Socket 940 server and Mainframe boards DDR. The Radiance 9200 SE is an
  AGP 8x card with four pipelines and 128 MB, and the Legacy graphics cards carry the makers of their time, Envya and
  Atrion. Every Legacy part has a new icon drawn from the real one.
- Hardware: Parts move to the era of their years. From the Legacy to the Transition: the Integra Duo
  processors, now the Integra Centro 2 Duo (`jsc:cpu_integra_centro_2_duo_e4300` and on), the Servo 5100 and 5160, the
  Servo 5365, now the Servo 5335 it really was, the DDR2-2048, the Vertex 8800 GT and GTX 280 on PCIe 2.0 (the GTX 280
  draws 236 W) and the SATA-SSD 64G, which holds 256 items at the Transition's weight. From the Standard to the
  Transition: the Velocion Ascent X4 955, X4 965 and X6 1090T (`jsc:cpu_velocion_ascent_x4_965` and on), the AM3 board,
  now the MF ATX Transition Motherboard (AM3) on PCIe 2.0, the Radiance HD 6850, a Velocion card of 1 GB, the hard
  disks up to 2T, and the DVD. The disks read as their catalogue writes them, 500G to 8T, and their ids follow
  (`jsc:disk_hdd_500g` and on). A Personal Computer from the Transition on takes the workstation's EATX board as well as
  an ATX one.
- Hardware: Standard names follow the catalogue, and their ids follow them: the Integra Apex processors are
  the Integra Centro c5 and c7 (`jsc:cpu_integra_centro_c7_4790k` and on); the Servos are `jsc:cpu_integra_servo_2620`
  and `jsc:cpu_integra_servo_2690`, and the Servo 2699, a chip of the next socket and of DDR4, gives way to the Servo
  2697 v2 (`jsc:cpu_integra_servo_2697_v2`); the Radiance HD 7970 is a Velocion card (`jsc:gpu_radiance_hd_7970`) and
  the Vertex GTX 550 Ti and 780 Ti are Envya's; the memory is the Stratix Layer DDR3-8192; the MTX-P Motherboard and
  EEB-P Server Board are the MF MTX-S Motherboard (4x LGA 2011) (`jsc:motherboard_mtx_s_2011`) and the MF EEB-S Server
  Board (2x LGA 2011) (`jsc:motherboard_eeb_s_2011`); and the MF EATX Standard Workstation Board is the MF EATX
  Standard Motherboard (LGA 2011) (`jsc:motherboard_eatx_standard_2011`). Every Standard part has a new icon drawn from
  the real one.
- Hardware: The Standard server boards have the memory slots of their kind: 16 on the two-way board and 48
  on the Mainframe's four-way one, where a machine still counts only as many as its case holds; a rack server reports
  the slots its case has rather than the board's.
- Hardware: The Vaultis Swift SSD 8T and the Bolt NVMe 4T and 8T move to the Advanced, the years they sold
  in, with new icons.
- Computers: The assembly screens are drawn as the machine they assemble. On the left, the open case of its
  age, the board on its tray once there is one, and every part's seat where that part sits: the processor in its
  socket, the memory beside it, the cards along their slots, each drawn as its own model shows it, with its bracket on
  the back panel, the supply where that age's case keeps it, the bays and the disk cage at the front. An empty seat
  shows the shape of the part it takes. The Mainframe and a rack server carry their cards in two I/O cages. On the
  right, the machine's front panel, its power button over its readouts; beside the inventory, the AUTO START and SIDE
  PANEL switches (FAILOVER on the Mainframe) and the PWR, DISK and NET lamps. A server's panel shows its checks where
  the power button would be, since it is switched on in its rack, with every problem in their tooltip. The Personal
  Computer's servers, the Crafting Computer's throughput and the Cluster Management Computer's RAM buffer and kinds of
  cluster show in their readouts' tooltips. A part held over a slot that keeps it out says which rule does, on the
  assembly screens and on a rack's rows and bays: the board's socket, a generation of memory, a card's bus, a disk of a
  later era, a socket the board does not have, the cabinet a chassis belongs in.
- Computers: A computer finds its removable drives in one place, and everything that asks for them gets
  the same answer in the same order: the drive letters, This PC, the explorers, the firmware's boot menu and
  installer, the Setup of a program, the Cluster Management Computer, the Crafting Manager, the Pattern Studio and the
  live media. With several drives holding installers, each of them now takes the first in the order the drive letters
  go, where some took the first one cabled. A system being copied from a drive stops if that drive is turned off for
  the computer.
- Computers: A Standard computer with nothing to boot shows its dialog over the maker's mark and the
  machine's name, and the self-test's bar is gone, where it showed below a short dialog and hid under a tall one.
- Computers: J's Computers makes an installer, a blank medium with a system or a program written on it, in
  one place, which the creative tabs share with anything else that hands one out.
- Racks and servers: A server rack's screen shows the cabinet from the front: its posts, each mounted unit
  as its faceplate with its own slot, its drive caddies, vents over what its chassis does not cable and, on a computer,
  its power button with its lamp; an empty unit is a blank panel, and a KVM Switch, a UPS, a cooling unit or a fibre
  interface is a unit too. A drive caddy's lamp is lit while its drive sits in a switched-on unit, and an array being
  rebuilt fills a bar across its unit. A click on a computer's faceplate puts it on the card beside the cabinet: its
  name, its state, the disk it boots from, its system, its network, its array and what a linked monitor shows. A front
  slot still holding a drive after its unit came out shows, so the drive can be taken back, and says why it takes
  nothing more.
- Racks and servers: A server in a rack follows the rule of its system when it runs short, as every
  computer does, each server on its own: a Frames server goes down on its blue page and starts over, the kernel of a
  Linux, FreeBSD or UNIX server ends what holds the most and logs it for `dmesg`, and MC-NET refuses as it always did.
  At a server's prompt `ps` lists its init and its services, `kill -9 1` panics it, and a signal to a service stops it
  until the server starts over; a service ended on a server, by a signal or for its memory, serves the network no more
  until then. The page is on the monitor showing that server, and a key holds FreeBSD's reboot there as on any
  computer. A server used only to refuse what did not fit, and nothing ended it.
- Racks and servers: A Server Rack's roof fans turn as fans: the housing stays still and only the rotor
  turns in it.
- Network: The Server Router wears the look of the other network devices: a bank of four ports on every
  face, framed in router blue, and the routers' two blinking lamps.
- Network: J's Computers' four data cables (Ethernet, HBW, High Compute and Crafting) are laid in the Core's
  shared cable block, each in the lane of its line: access top left, backbone top middle, compute in the middle and
  crafting middle right. They are items now rather than blocks of their own, drawn four pixels thick in their new
  jackets with the plug of their kind where they meet a device, and they can share a block. A world's old cable blocks
  are gone from it.
- Mainframes: The Standard Mainframe's roof fans look like fans: each is a square housing that stays still,
  with a dark well in its opening and a five-bladed rotor turning in it, where before the whole square turned with a
  cross painted on it.
- Mainframes: The Vintage Mainframe's tape reels can be seen: the window in front of them is a clear pane,
  where a handle stood over one reel and a painted glint over the rest, and the reels are aluminium reels with three
  windows and the tape showing through them. They run in bursts, as a tape drive reads: forward, a stop, a short rewind,
  a stop, forward again, the take-up reel a little faster.
- Peripherals: The Pattern Encoders are the devices of their day, each a full block: the Vintage one a beige
  floppy drive, the Legacy one a grey CD writer with a tray, the Standard one a black writer with a tray and a USB port,
  a USB 3 socket standing on end. The medium in the bay is the very item the player put in, seen where it sits: a
  floppy slides in and out of the slot, a stick goes into the port and comes out of it at once, as on every other
  device with a port. A disc lies on the tray, which the eject button on the front opens and closes as on a real
  burner: the button is outlined when looked at, a disc is laid on the open tray with a click and lifted off it with a
  sneak-click, nothing is written on it until the tray is closed, and the tray stays shut while a pattern is written.
  The panel's Eject is the same button, and its slot takes a disc only while the tray is out. Two lamps on the front say
  what the encoder does: the power lamp is lit while a computer is at the other end of its cable, and the activity lamp
  blinks while a pattern is written and stays lit on an error. The body no longer has a status screen, and the
  encoder's item shows it switched off.
- Peripherals: The Floppy, CD and DVD Drives are the drives of their day, each a full block in the colours
  of the Pattern Encoder of its era: the Floppy Drive a cream external drive with its bezel low on the front, the CD
  Drive a pale grey external CD-ROM drive with darker end caps, the tray at the top and the headphone jack, the volume
  slider and the eject button under it, and the DVD Drive a black writer with a diamond-cut top and a silver trim. The
  medium in a drive is the very item the player put in: a floppy slides in and out of the slot, and a disc lies on the
  tray, which the eject button opens and closes. A disc goes on the tray and comes off it only while the tray is out, a
  computer sees the drive empty while it is, and the tray stays shut while the computer reads the disc. Ejecting a disc
  from This PC or the Pattern Studio opens the tray, and the disc waits on it for the player's hand. The power lamp is
  lit while a computer is linked, and the activity lamp blinks while the computer reads the drive.
- Peripherals: Every disc tray, on a drive of its own, in a case's bay or on a Pattern Encoder, is moulded:
  the well a disc lies in, the smaller well inside it, the slot to the back the laser reads through and the spindle's
  hub, where it was a plain slab. An open tray is aimed at and outlined on its own, out of the block, and pushed with an
  empty hand it slides back in, as a real one does: from above, the tray stands in front of its button.
- Peripherals: The drives and the Pattern Encoders take their cable in the middle of their back, where a
  cable comes up to them, instead of low down, and the port there is their era's: a DB-25 on the Vintage ones, a USB
  port on the Legacy ones, a blue USB 3 port on the Standard ones.
- Monitors: A monitor's own sessions (the self-test, the boot menu, the firmware setup, the installers and
  the KVM) take from a player only what the session they have open sends, and only for the monitor it is on; a system's
  settings asking for the firmware setup must be on the monitor they name.
- IQL: Every table of the network's language reads every column it has: a WHERE tests any of them, and an
  ORDER BY sorts by any of them.
- Autocrafting: A machine recipe no longer names a machine: it lives in the Crafting Interface of the
  machine that makes it, so the Pattern Studio's machine draft has only its inputs, its outputs, their chances and its
  timeout, and loading one puts it in the first interface the Crafting Computer drives with room for it. A bench recipe
  goes into the ROM of one of the computer's Crafting Cards. The Crafting Manager lists the interfaces the computer
  drives, what each holds and what it is doing, and moves a pattern from one to another.
- Autocrafting: The crafting catalogue is planned once and kept while the network's patterns and storage
  are as they were, for a second at most, where it planned every recipe again on each refresh.
- Peripherals: An unlinked peripheral looks for a computer twice a second rather than every tick; a linked
  one still sees a cut cable at once.
- Saves: J's Computers' blocks keep their state as J's Core's declared fields: the computers, the server
  racks, the drives, the Pattern Encoders, monitors, speakers, Network Gateways, data cables, Server Routers, HBW
  Interfaces and tanks. The players who see one are sent one update a tick however much of it changed.
- Menus: J's Computers' menus are J's Core's declared menus: the computers', the devices', the buses', the
  terminal's, the Command Prompt's and the monitors' sessions. Each stays open only while its block stands and the
  player can reach it, for every variant of the block, and every screen draws its slots and answers its buttons from
  the one layout its menu places them by. What a client sends from one of them acts on the menu the player has open,
  never on a block the message names that the player is not looking at.
- Advancements: J's Computers' advancements are earned through J's Core's event trigger; what a world's
  players earned before stays earned.
- Translation: What the machines say is text a language file can translate, the way a real system's
  messages are on a machine set to another language: every command's manual and messages, and what the machine
  answers about Operations, IQL, packages, ports, the Mirror, installs, programs, the Network Gateway, remote computers,
  jobs and clusters; every error and warning of `scc` and `sgsc`, the problems of a listing and of a package, the Error
  List of the studios, the cost of a call shown beside a suggestion, and why a program was stopped; and what the
  installers and the tools of an installation say, from the guided installers' titles, headings, hints and steps,
  Setup's progress and refusals, the boot managers' menus, the Frames editions' start and shutdown screens and the
  welcome tips to what fdisk, pacman, emerge, the ports and the kernel build ask and answer at a live medium's prompt.
  What is typed, names, paths and code, the file, line, column and code of an error, and what real systems print the
  same in every language (kernel and init logs, compiler and build lines, file listings, package names, the contents
  of files) stay as they are; what goes down a pipe or into a file, and what a program reading another program's
  output or a ComputerCraft computer is handed, is English, the machine's own language. The columns of a table, such
  as `cluster list`, stay in line under their headings whatever length the words come out in.
- Translation: Every screen is text a language file can translate: the hardware's tooltips, the names of
  the eras, the firmware's setup, the self-test, the boot menus and every page of a guided installer, with the parts a
  firmware lists named in each player's language; the Pattern Studio and the Pattern Encoder; the Network Interactor,
  Storage Insights, the Crafting Manager, the Craft Planner and the Crafting Computer's screen, with a craft's recipe
  choices and what a plan is short of; the Gateway Manager, the Gateway's screen and its log; the assembly screens and
  the reasons a build is not a working computer; a network machine's space, heading by heading, and the Operations
  list, an Operation's status included; the IQL Server Management Studio; the Cluster Manager, the Automation Manager,
  the Messenger and Knot; the code editors and the programs that open files; the explorer, This PC, the trash and Open
  with; the Task Manager, the System Monitor, Settings, the welcome, the Network Manager, Setup and Remote Control;
  CDE's own windows; the panels and start menus; and the desktop's own words, dialog buttons and search field. Items,
  machines and recipe results are named in each player's language, and so are clusters, routers and nodes nobody named
  and the programs a desktop bundles, while Dolphin, Kate and Nemo keep their names; the names a player gave, the query
  language's own words and the Operation keywords stay as they are, and the network's categories keep their English
  names underneath, so a saved filter survives a change of language.
- Storage: The Tank belongs to J's Industrial now (`jsindustrial:tank`), on its own Storage
  shelf and in its manual. A Tank placed under the old name is gone from a world made before. J's Computers' manual
  explains fluids on a page of their own, with a tank of any mod.
- Integrations: The bridge to Mekanism's chemicals lives in J's Core now, still behind its guard:
  every mod of the series reaches Mekanism's gases, infusions, pigments and slurries through the Core, and none needs
  Mekanism to run. A check of the sources keeps every optional mod (Mekanism, JEI, EMI, FTB, ComputerCraft) named only
  inside an integration, and out of the class that starts it.
- Saves: What the series kept with a world in files of its own is kept as states, each
  file carrying the version of its layout: the data networks of each dimension and the awards players earned while
  away stay in the files they were in, and the ledger of a world's recordings moves from the text file beside them into
  the world's saved data, as `jstech_media_ledger.dat`. A world saved before is read as it was; the text ledger is read
  once and goes once the world has been saved with it.
- Saves: Everything else the series saves carries the version of its layout too: every
  block entity of J's Core, J's Computers and J's Industrial, the networks a chunk is on, the operator of a machine,
  the programs a player first ran and the store of what the drives hold. A save from before is read as it was, and
  saved again with its version.
- Settings: The series' settings files are written by J's Core's settings files:
  `jstech-balance.toml` (the balance of the Operations engine, the programs' time and the recordings),
  `jscomputers-server.toml` (the computers and Soundfoundry) and the player's `jstech-audio.json`. They keep their names
  and their settings, so nothing set in them is lost; each now says the version of its layout, and every balance
  setting has a comment saying what it does along with its range. J's Core's "Operations and programs" section is now
  "Engine and programs". A sound preferences file with one volume written wrongly keeps the others.

### Removed
- Racks and servers: The RAID Controller and the Cache Card, which went in a rack's gadget bays: the Vaultis
  storage cards take their place in the server itself.
- Autocrafting: The Crafting Switch and the Crafting Input Bus. The Crafting Interface holds a machine's
  recipes and feeds it, and the Crafting Input Router puts each input in through its face.
- Autocrafting: The machine picker of the Pattern Studio, and with it, in J's Core, a block's list of
  the recipe types it is the machine for and the data files that gathered them: a machine recipe belongs to the
  interface of its machine.
- Operations engines: The script a Mainframe kept for the Network Management Studio's editor: a studio's
  scripts are files on its computer's disk.
- Manuals: The unused hook for the Modonomicon guidebook: the series' manuals are drawn by J's Core
  itself.

### Fixed
- Installers: Arch's pacstrap and Gentoo's tar count the room on the root partition before they lay the
  base system out: on a root too small for it pacman says the partition is too full and installs nothing, and tar runs
  out of space. Both laid the whole system out on any partition, however small.
- Installers: Arch's and Gentoo's live installs take the firmware's partition mounted at /boot/efi, besides
  /boot and /efi: mount refused that place, though grub-install looks there when it is not told where.
- Installers: A machine that already had a name takes the one typed in a system's installer: the old name
  came back as soon as the disk's console was read again, so the machine went on answering to it after the install.
- Installers: A guided installer's progress follows the disk the system goes on. Picking another disk, or
  erasing one to install over it, timed the copy for that disk but left the steps on the page, and when they unlock,
  sharing out the time of the first disk the installer had suggested.
- Installers: Choosing another disk in a system's installer after agreeing to erase one takes the erase
  back; the copy erased the disk first agreed to while installing onto the other.
- Installers: A system's copy that fails with a long reason shows as much of it as fits above the buttons,
  the last line ending in dots, where it ran on under them.
- Installers: A Linux installed by hand is only offered software its hardware era runs, as every other way
  of installing already was; a Vintage machine could be given a desktop that needs Legacy hardware while it was being
  built.
- Installers: An operating system installs only when the disk has room for it beside the systems already
  there, a disk refuses a seventeenth system instead of dropping it, and the DOS boot screen shows the real free space.
- Installers: A system's setup is saved while it runs, so a reload in the middle of it goes on from where it
  was; formatting the disk it runs from stops it.
- Installers: `fdisk` keeps the partition number and first sector typed, a partition that takes the rest of
  the disk reserves its room, and `mount -t` and `-o` are read right; a huge `MAKEOPTS` no longer stops every build
  step.
- Installers: `fdisk` answers a size past any disk with "Value out of range." A long run of digits threw out
  of the tool, and was played again on every load of the world; a size in terabytes went round to below nothing.
- Installers: The files of an install by hand hold 131,072 characters between them, and a line that adds
  past that answers `No space left on device`; a line such as `cat f >> f`, run again and again, grew the machine's save
  without end.
- Installers: The setup on an installer medium, opened from the explorer, runs for a drive west or north of
  the world's origin; it did nothing there.
- Installers: The steps pacman counts through while it installs are no longer cut short at a fixed width.
- Operating systems: A program that only installs on a Crafting Computer is refused on any other machine
  however it is asked for: Gentoo's emerge built the Crafting Manager on a Personal Computer, where pacman, apt and pkg
  refused it.
- Operating systems: A program that shows itself only in windows, typed at the prompt of a Linux or a
  FreeBSD with no desktop, says it cannot open a display, as on a real one: it was a command not found, though it was
  installed.
- Operating systems: A restart closes every program a computer was running, as on any machine. The
  programs a player started at a prompt kept running through a reboot, as if the machine had never stopped; only
  switching it off ended them.
- Operating systems: Shutting a computer down from its desktop shows the system's own goodbye, and the
  machine goes dark only when it has finished; it used to cut the power at once, dropping the player out of the
  computer with no screen at all. Restarting from the desktop shows the goodbye too before the self-test, as restarting
  from a prompt already did.
- Operating systems: The help command's manual page gives first a line that works on every system that has
  help, help on help itself; its only example was help dir, a command of the DOS family alone, which answered with an
  error on every Unix.
- Operating systems: Settings, the System Monitor and the Network Manager call a machine's system by its
  name. A Linux, FreeBSD or UNIX system was shown by its id, `ubuntu` rather than Ubuntu, and the System Monitor showed
  every system that way, the Frames editions included.
- Operating systems: Every program says what it does on its install disc, in the package manager and in the
  installed-programs list. CDE, Cluster Manager, Emacs, Exposure, Gateway Manager, Help Viewer, Vim, Virtual Studio,
  Virtual Studio Code and Workstation Info had nothing to say there.
- Operating systems: screenfetch draws every logo as neofetch draws it. Ubuntu's was another, older logo
  copied with mistakes, and Debian's had a stray quote. Each was printed in one colour, readout included; now the art
  is in its own colours (Ubuntu red and white, Debian white with a red centre, Gentoo magenta and white) and the user,
  host and labels in the logo's. In a terminal narrower than the logo and its readout the rows used to wrap, which
  broke the logo in two with the readout pushed into it; they are now cut at the edge, as neofetch does. FreeBSD's is
  unchanged. The art is neofetch's, credited in THIRD_PARTY_NOTICES.md.
- Operating systems: `pckmgr` and the Unix package managers are there off a network too, and say they
  cannot reach the Mirror.
- Operating systems: A player's package taken off a machine can be installed on it again. Removing it
  deleted its files but left its folder, and the next install found the folder there and gave up as if the system had
  no folders.
- Operating systems: Erasing a system disk forgets the programs a player installed from the Mirror, which
  lived on it; the desktop went on showing icons for programs whose files were gone.
- Shells: MC-DOS's write puts in the file everything typed after its name, as it is typed: quotes and the
  spaces between words were taken out, so a Sigma program written at the prompt lost the quotes of its strings and did
  not compile.
- Shells: A program in front of a machine's own prompt, on a machine with no desktop, reads what is typed
  there: the line went to the shell as a command instead, so such a program could never be answered.
- Shells: A command that takes the whole terminal, such as `less` given a file, `interac` or an editor, is
  refused on a line that pipes or redirects, instead of printing nothing and leaving the file it was sent to empty. A
  line that ends in `clear` or `cls` now clears the screen, as the command does on its own.
- Shells: A shell takes its pipes and arrows only where they were typed bare. An arrow in quotes (`grep ">"
  notes.txt`), a file name a star opened out into, and a name whose value is a pipe are words for the command, where
  they could empty a file nobody named. A line sent to the background is kept as it was typed, its quotes too.
- Shells: A star in the last part of a path opens out in that folder: `ls data/*.sgs` lists the Σ files in
  `data`.
- Shells: `touch` makes a file that is not there and leaves one that is as it was, where it emptied it.
- Shells: The text tools of the Unix systems (`grep`, `wc`, `head`, `tail`, `sort`) read a file named from
  the root, such as `grep -i error /var/log/cron`; the slash was taken for a DOS switch and the file left out.
- Shells: `mv` with a bare new name moves the file into the current folder, as on a real shell; a move
  across drives that cannot delete its source takes the copy back; a copy never overwrites a file when every copy name
  is taken.
- Shells: Sharing a folder whose name another share already has is refused instead of replacing it, an
  unknown theme name is an error, a bare `&` does nothing, and a live installer keeps the quotes and spaces of its
  lines.
- Shells: `AT` schedules a command that has `/DELETE` among its own words. The word anywhere on the line
  made it a delete, which then looked for a job numbered by the time.
- Shells: A terminal tool that fails on an answer lets go of the terminal, and is not played the answer
  again when the world is loaded.
- Files: A file cut and pasted where a file of its name already is makes the desktop ask whether to replace
  it: Yes moves it over the other, No leaves it where it was. The paste did nothing and said nothing, and the cut was
  gone with it.
- Files: The system's Save As window opens on the kind of the name the program offers, or on every file
  when none of its kinds is that one. It always opened on the first kind listed, so a note the Editor offered as
  untitled.txt and the player named journey.txt was saved as journey.txt.sgs, the first language's sources.
- Files: A file can no longer be written, renamed or copied onto the name of a folder. The disk then held a
  file and a folder of the same name, which a listing showed twice and nothing could tell apart.
- Files: Copying or moving a file to another drive or medium, or to another machine's shared folder, no
  longer writes over a file of the same name already there. A copy on the same drive always refused; across drives it
  was a plain write, which replaces, and a move then deleted the original as well.
- Files: A file can no longer be made under a path whose parent is a file, and `rmdir` and `copy` respect
  an installer medium as the other commands do.
- Files: A file on a disk holds at most 32,767 characters, which is what a disk can carry to a player's
  game: a disk with a longer file dropped whoever opened the computer it was in. A save, a copy, an addition or a burn
  past that is refused, and says why; a file already longer is cut to it when its disk is loaded.
- Files: A disk holds at most 16,384 files and 4,096 folders, so that what it holds can always be listed; a
  write, a copy or a new folder past that is refused like one on a full disk.
- Files: Saving a file whose path is near the longest one allowed no longer fails to send its answer, which
  left the editor waiting: the answer names the path, and with it ran past what the answer could carry. It is now text
  of any length.
- Files: Text cut to fit a message, and a volume label, are never cut between the two halves of an emoji or
  a rare character, which reached the other side as a question mark.
- Desktops: A desktop opens on a machine with more than sixteen programs installed, more than 256 entries
  or more than 256 icons pinned to cells, and the network, cluster and plan screens send at most what their lists hold:
  the lists a desktop is sent were capped and refused whole past their cap, which took the desktop away, and a big
  network could fail to open them.
- Desktops: On a desktop, a window's buttons light only under the window in front, the minimize, maximize
  and close buttons of a window behind another answer the first click and bring it forward, a click on the bare desktop
  takes the keyboard away from the window that had it, and a click on the monitor's frame below the glass no longer
  reaches the taskbar. The desktop's pointer is drawn where the mouse is to a fraction of a pixel, so it moves as
  finely.
- Desktops: Items dragged in a desktop window's inventory land in the cell they are let go over, the
  hotbar's row included, and the player's items in the Network Interactor and the Pattern Studio stay on their cells
  while the window is resized.
- Desktops: A chest in a desktop window, in an inventory, a grid or on the pointer, no longer shows a white
  line down its front corner: an item drawn at the desktop's three-quarter size is laid on the screen's pixels, as at
  the game's own sizes, so its faces meet without a gap.
- Desktops: This PC fits its hardware list's names to the longest of them, keeps a drive's bar clear of the
  words saying what is free, and marks a line it shortens.
- Desktops: Cinnamon's menu searches as you type, lists the category chosen, and has its Quit button at the
  foot of the favourites.
- Desktops: Open with's Choose another program lists every program on the computer that opens files.
- Desktops: Refreshing a folder no longer doubles its path in the title, a link clears the message at the
  foot of a help page, and a copied selection keeps its line breaks.
- Desktops: The editors save the document they were asked to, and close only once the save is confirmed;
  the explorer keeps a listing asked for while another was on its way; Write Out with a new file name writes to that
  name.
- Desktops: A folder being typed into the Settings' sharing field is no longer lost when the page refreshes
  before it is shared, and the field keeps the keyboard through the refresh, so what is typed after it lands there too.
- Desktops: The amber of cautions on the Legacy computing screens was hard to read on their light panels; it
  is a darker goldenrod now, which reads on every ground those screens draw.
- Desktops: The JSC Technologies mark on a modern machine's self-test and Frames 11's start, and the logos
  Frames 95 and Frames XP come up behind, stand in the middle of the glass, where they stood well left of it. In Frames
  XP's setup the lockup in the side panel's header starts in line with the steps listed under it.
- Desktops: The cursor stays where the player left it when a monitor moves on by itself from one screen to
  the next: a system coming up hands its start to the desktop, a restart goes to the self-test, an installer turns its
  page. Each change used to put the cursor in the middle of the window. J's Core does this for every window built on it.
- Desktops: The terminal's scrollback is let go when a world is left.
- Programs: Paint saves its pictures, under the `.pix` name a file of their kind takes, and Files calls them
  pictures. A Save As dialog adds the kind of file to a name typed without one, makes a new folder where it is and
  names it at once, and its list has a menu on the right button, with New folder and Rename.
- Programs: Exceed asks before opening a sheet over one with changes that are not saved, which it threw
  away without a word.
- Programs: Minesweeper no longer fails on the first open area of a board.
- Programs: The Knot client reaches every revision.
- Σ and Σ#: A Sigma# program's windows leave the desktop when it ends, stopped or done, though it was the
  last program the machine ran: with nothing left to run the machine sent nothing more, and the windows stayed on the
  screen.
- Σ and Σ#: The code editors go on suggesting while an if, a while or a for is typed as far as its
  condition: the body not yet written stopped the reading of the whole file, and nothing was offered until it was.
- Σ and Σ#: A Sigma script that overrides only some of Script's methods runs: the ones it leaves alone are
  Script's own, which do nothing. One with no OnInit of its own was halted the moment it started, as the manual's own
  example would have been.
- Σ and Σ#: A shift in Σ and Σ# takes only the low bits of its count, as C# does, five for an int and six
  for a long, and is of the kind of its left side: 1 << 32 was 0, and an int shifted by a long count came out a long.
- Σ and Σ#: Σ, the smaller language, refuses what it does not have wherever it is written: in what a field
  starts as, in what a constructor hands to the one it calls first and in what an enum's names are numbered with, which
  it let through.
- Σ and Σ#: An array in Σ and Σ# answers to `Length`, the number of places it has, which Σ's own advice for
  `foreach` told a program to use and nothing let it read. It is only read: an array is as long as it was made.
- Σ and Σ#: A `break` out of a `switch` no longer lets go of a lock the switch sits inside. Written in a
  loop, inside a `lock`, it let go of the lock at the break and again where the lock ends, and the second letting go
  halted the program for giving up a lock it did not hold. It now lets go only of the locks taken inside the switch.
- Σ and Σ#: An `out` parameter given a value in every section of a `switch` that has a `default` counts as
  given. The compiler threw away what each section did and refused a correct program.
- Σ and Σ#: The compiler catches two `switch` labels that pick the same value written two ways, such as
  `65` and `'A'` in a numeric switch. They were compared as written and both accepted.
- Σ and Σ#: A source nested more deeply than anyone writes, a few thousand brackets, blocks or operators
  inside each other, is refused with an error saying so instead of crashing the compiler with a stack overflow; and
  classes inside each other thousands deep, and a class or an interface that stands behind itself (error S3059), are
  refused, where either stopped the game.
- Σ and Σ#: The Σ compiler clears the field `dispose` names, not a field of the object it held; reads a
  variable a lambda uses only inside a string's `{...}` from where the lambda keeps it; and no longer stops on a `$"`
  string whose last character is a backslash at the end of the file.
- Σ and Σ#: The Σ compiler builds what it used to get wrong: a constructor chained to another picks the
  overload whose types fit, not the first of that many arguments, and its arguments are compiled; a struct captured by
  a lambda before it is given a value starts empty; an `out` argument written to a field keeps its object. A float or
  double literal too large or too small for its type is an error rather than infinity or zero, an unclosed `{` in a
  string is reported once, a `switch` whose section breaks out is checked for its missing `return`, and a record's own
  constructor, `ToString` and `Equals` are left out only for a written one with the same parameters.
- Σ and Σ#: A program asking for an array past its memory is stopped with "out of memory" before the array
  is made, where an array of two billion places ran the game itself out of memory.
- Σ and Σ#: A file a program writes a little at a time costs its memory only what the file holds; each
  write kept the whole file before it too, so a small file ran a machine out of memory.
- Σ and Σ#: A program that waits a very long time no longer wakes at once, a delegate bound to a disposed
  object stops the program, and the calls that return lists cost by the rows they return.
- Σ and Σ#: A package keeps a file whose text has a line starting with `--- `. That line was read as the
  start of another file, so the package came back from the Mirror with the file cut in two.
- Σ and Σ#: A Σ package (`.pkg`) is read whole and only as it was written: a `#` inside a value is kept, a
  file with no final newline comes back without one, a name given twice or a name reaching outside the package's folder
  refuses the package, and only a file that starts exactly with the format's head is taken for one.
- Σ and Σ#: An assembly listing that names a slot a method does not have, labels two lines the same, leaves
  text unquoted or writes instructions after a method with no slots line is refused with the line, where it ran or
  dropped them.
- Σ and Σ#: A Virtual Studio project's name is one word of letters, digits and underscores, so a comma or a
  quote in it can no longer split or break its sources when it is opened again.
- Σ and Σ#: The Virtual Studio no longer drops the connection when a program's listing is longer than a file
  holds: the build fails and says so. The code editor and the terminal editors refuse to save a file that long, with the
  reason, where they dropped the connection too.
- Σ and Σ#: Text a save keeps whole at any length: what a running program holds, its listing, a hosted
  program's binary, the files of an install by hand, a file's revisions in Knot, a job's script and a pattern waiting
  at the encoder. Past 65,535 bytes a save wrote such text as nothing, so it came back empty.
- Σ and Σ#: On the client, a line drawn far off a Sigma window, a bar or a scroll with values near the
  largest a number holds, deleting a selection in a text field whose anchor had been left behind, and a calculator or a
  spreadsheet formula nested hundreds deep no longer crash the game. The calculator takes 256 characters, and a formula
  past that depth is an error in its cell.
- Σ and Σ#: A text box laid out with no width in a program's window no longer hangs the game, a value a
  program's widget cannot show leaves it working, a click just above a list no longer picks its first row, and hover
  and click agree on the edge of a grid cell.
- IQL: Opening a large `.iql` in the studio and running it no longer drops the connection: a script goes a
  statement at a time, and a statement longer than a packet carries is refused before it is sent, its line named.
- IQL: The disks table answers, with each server's disks, and the columns the studio's explorer lists are
  the ones a query reads, rather than names that read nothing; the explorer says when the index is not there instead of
  failing.
- IQL: A second studio window no longer takes the answers meant for the first: every answer names the window
  and the tab that asked.
- IQL: Saving an IQL file from the studio to a full disk no longer fails to send its answer: the reason was
  longer than the answer could carry, which is now text of any length. A long answer to a statement is carried whole
  for the same reason.
- IQL: A file of IQL statements run at the prompt with `run` runs every statement in it. It was read as one
  statement, so any file of two, or one with a comment line, failed as a syntax error, although the same file run by a
  program worked. Both now read a file the one way the studio writes it: a statement a line, with blank lines and `--`
  comments left out, and the whole file is checked before any of it runs.
- IQL: An IQL quantity below zero, a day name it does not know and a number past what it holds are refused
  instead of read as something else; a job's trigger words and a procedure's semicolons inside quotes stay text; a
  schedule goes on after the world's clock is set back; and `UPDATE ... FROM` with `ALL` takes all the named server
  holds.
- IQL: `SELECT ... TO HAND` from the prompt hands the items over; it reported a failure every time.
- IQL: An IQL statement whose `LIMIT` asks for more than 256 kinds of item says that 256 were shown.
- IQL: `QUERY` of servers, computers, recipes and operations reads the same tables as `SELECT`, with its
  columns, and honours `WHERE`.
- IQL: An automation job is paused only when there is such a job, and deleting one forgets its pause and its
  trigger, so a new job of the same name runs.
- IQL: A long name no longer drops the player looking at it. A job named with more than 48 letters broke the
  Processes tab of its Mainframe, a supercomputer node with many programs installed broke the Cluster Manager, and more
  than 64 jobs broke the Automation Manager's list. A job, a view or a procedure takes a name of at most 64 letters,
  from the Automation Manager as from IQL's `CREATE`.
- Operations: Cancelling by a short id that several Operations start with asks for more of it instead of
  stopping one of them.
- Operations: A Mainframe whose system disk is erased or taken out while it runs lets go of the Operations
  it was carrying, as switching it off does: items are conserved and every hold on the storage is released. They used to
  stand frozen, holding the storage, for as long as the Mainframe went without a system.
- Operations: An Operation step that fails on the server's thread no longer takes the tick down with it, and
  the Operation ends as crashed with its real message, where it showed as cancelled.
- Autocrafting: What a machine gives back after its last job settled reaches the network. Nothing collected
  it once no job was running, so a job given up on, or one whose machine was slower than its timeout, left its late
  outputs in the machine.
- Autocrafting: A machine's output is no longer lost when the network has no room for it. A machine step
  pulled everything finished out of the machine and stored what fitted, and whatever a full network refused was gone.
  Only what is stored leaves the machine now, and the rest waits in it until there is room.
- Autocrafting: An import bus broken mid-move drops only what the network has not taken, and a reload sends
  again only that part; items a craft makes that the network cannot take are dropped above the machine, and a fluid or a
  chemical that cannot be stored is said in the log, where they were lost.
- Autocrafting: A craft whose planning failed no longer waits in the Mainframe's list for ever; it is turned
  down as a craft with no way to make it.
- Autocrafting: A craft asks for at most 2,147,483,647 of anything, and a plan's sums stop at the largest
  number they hold rather than going round to nothing, which showed a huge request as already covered.
- Autocrafting: The crafting screen requests the quantity whose plan it shows, never zero, and an amount of
  more than nineteen digits is refused instead of read as 1.
- Autocrafting: A machine recipe's draft keeps no cell of nothing or less, and holds each amount to what one
  run can move, however it was filled; a pattern file read back is held to the same.
- Autocrafting: A pipeline in the Pattern Studio holds at most 16 stages, what its window shows, and a
  pattern too large for a file is refused before it is sent to the encoder.
- Autocrafting: Two recipes for the same result are mirrored on a Crafting Computer's disk under names of
  their own (`torch.craft`, `torch_2.craft`), and removing one removes only its own file.
- Autocrafting: A Pattern Encoder's Cancel queue and Eject buttons could be clicked on the first frame of
  its screen, before the screen knew whether they had anything to do.
- Storage: A computer on no network hands over what its own storage holds through the Network Interactor.
- Storage: A degraded RAID 1 or RAID 5 array keeps the size it was formed with, and a drive whose contents
  cannot be read in full keeps them until it is written again.
- Storage: A simulated insert into an inventory counts every slot, and a volume that cannot be written takes
  nothing.
- Storage: A rack with no addressable computer offers no storage of its own, and a supercomputer survey
  reaches every node.
- Storage: The Network Interactor's Category button keeps its word clear of its arrow, "Nothing on the
  network." no longer fades where the pointer passes, and the Status tab fills the window above the inventory.
- Storage: Setting a RAID mode in the firmware of a rack with no single server to set it on no longer drops
  the connection.
- Computers: A computer, a Mainframe or a rack taken by anything but a player, an explosion, a command or
  another mod's machine, gives back what it holds: its parts, its servers and drives, and a Mainframe or a rack its own
  cabinet too. Only a player's break in survival gave them back; anything else lost them, and a creeper took a whole
  Mainframe. A player in creative still takes the machine and leaves nothing.
- Computers: A computer has one name. Renaming it in its system's settings, at its prompt or in its
  installer renames it on the assembly screen, and the other way round; the two kept names of their own and showed
  different ones. A disk put into a machine with no name of its own names it, as a disk sold with a system does, and a
  machine with a name keeps it over the disk's. A server in a rack and its system are named the same way.
- Computers: A monitor on a computer switched on with parts that do not make a computer says so, and that
  its assembly screen lists why; it said the computer was powered off, so a player who had pressed the switch thought it
  had not taken.
- Computers: Switching a machine off and on while it stood at a failed self-test no longer brings it back
  standing at the old failure, which outlived the power cycle and could send the machine past the new self-test it owed.
- Computers: The Legacy's PCI Crafting Card seats in the Legacy's own boards, AGP and PCI-e, as the
  personal-use cards do, and in the later ones: it fitted only a Vintage PCI board, so no Legacy Crafting Computer could
  take it.
- Computers: An Integra Phi stays out of a computer's card slots, as the manual says: only a supercomputer
  node seats one. A Personal Computer or a Mainframe took it, where it added nothing.
- Computers: Nothing in the mod loads a chunk any more by looking at a place it remembers. A monitor asking
  after its computer, a computer counting its screens, speakers and drives, a Mainframe reaching the servers, racks and
  computers of its network, a cluster's nodes and the file and cluster screens all looked at the block at the
  remembered place, and the game answered a place whose chunk was not loaded by loading it from the disk, or making
  it, in the middle of the tick. Besides the stutter, a chunk caught that way while the game was letting it go could
  stop every chunk from loading until the server restarted. A place whose chunk is not loaded now counts as away, and an
  ssh session whose far machine is away ends as one whose machine has stopped.
- Computers: Nothing a player can save, type or build sends the game more than a packet carries any more,
  which dropped the connection. A Save As or Open dialog (Exceed's and Exposure's among them), an editor's Save and the
  Virtual Studio refuse a name or a folder too long for one, and say so; the print dialog keeps its fields to their
  length. A desktop listing a folder of a great many files, a terminal with a long scroll behind it, many windows open
  at once and a Mainframe with a long list of operations reach the screen cut to what it can show.
- Racks and servers: A server's slots take only the parts its board takes, as a computer's do: a processor
  of the board's socket and era, memory of its generation and a card of its bus. They took any processor, memory or
  card, and the server then failed to start.
- Racks and servers: A rack refusing a chassis of a later era than its own says so, instead of telling the
  player to take it to the kind of rack they are already at.
- Racks and servers: A supercomputer node's assembly screen is titled Supercomputer Node, its name field
  asking for a node's name; it said Server.
- Racks and servers: A server with nothing to boot no longer costs its rack time on every tick. A machine
  whose self-test found no system stands at that failure and goes on by itself once one is installed, and to notice that
  it was asking about its disks, and about every drive it is cabled to, twenty times a second; a datacenter of servers
  kept only for storage spent half of an idle tick on the question. It now asks once a second, each machine on its own
  tick of that second. The rack itself also answers questions about its bays without working out afresh, each time,
  which units are mounted in it.
- Racks and servers: A server rack's screen shows how far the cabinet is throttling even when the rack is
  not on a data network. The reading was only written for servers registered on a network, so a rack off the network,
  and every supercomputer rack, showed a cabinet running free however hot it ran.
- Racks and servers: A rack's KVM switch keeps the machine it was switched to through a save. It came back
  from every reload showing the first machine in the rack.
- Racks and servers: The Mainframes' and the racks' items show the machine as it comes, empty and switched
  off. They are drawn with the same models as the machines in the world, and took on the hardware, the servers and the
  lamps of the last one drawn, or showed every part at once, every kind of server in every row, before any was.
- Mainframes: The service panel of every Mainframe no longer flickers where it meets the edges of its
  opening: its edges lay on the walls of the opening and fought them for the surface, which showed through the grille,
  the louvres and the glass.
- Mainframes: A Mainframe of any era is mined at a pickaxe's pace. It needs the right tool, and no tool
  counted, so taking one down in survival took far longer than a block of metal should.
- Network: Breaking a router in the same tick it was placed no longer throws. What carries the network is
  put in the network's map when it first loads, which comes after it is placed, and breaking a router before that asked
  the map to take out something it never had. Cables already allowed for it; all three now ask the same way.
- Network: Typing a Server Router's name no longer closes its screen at the letter E, the key that closes an
  inventory: while the name is typed every key goes to it, and Escape leaves the field.
- Network: The Import and Export Buses, the Supercomputer Node and the HBW Interface say in their tooltip
  what they are for, like the rest of the network and rack equipment. The words were written but never shown.
- Monitors: A monitor is used by one player at a time. A second player who used it while somebody was at it
  was handed a session over the one being typed into, and ended the remote session the screen was holding; now they are
  told who is using the monitor, and the one at it keeps it until they walk away or close it.
- Monitors: A self-test, installer or KVM screen closes when its monitor is broken, rather than staying open
  on nothing, and a terminal opens on a monitor whose machine is beyond what the player's game has loaded, where it
  failed.
- Monitors: A terminal reopened on a tab that is no longer there, the Craft tab after the last Crafting
  Computer left or the Patterns tab after the card came out, opens on Network for the player too. Only the server moved,
  so the screen showed an empty tab the server was no longer filling.
- Network Gateway: What a Gateway spent on a machine's behalf is still owed after a save when the machine
  runs no program; the save left it out, so a reload wiped the debt the machine was still paying down.
- Network Gateway: A Gateway cuts what a ComputerCraft program hands it, the level of a log line and the
  names in a request, to what its log keeps. A long one stopped the chunk with the Gateway in it from saving. A sentence
  a machine keeps in its save is held to the 8,192 letters it travels in.
- Network Gateway: Two Gateways on one ComputerCraft wired network can no longer publish the same name: a
  rename to a name taken is refused and a default name is numbered until it is free; `a-b` and `a_b` count as the same
  name, as they do there.

### Security
- Payloads: The server reads no more text from a client than each message is meant to carry. An automation
  job's fields, a terminal's server names, the program to uninstall and the name help is asked for were read at
  whatever length a client sent, where the messages beside them were already held to a size.
- Payloads: The Network Interactor, the craft manager and the file windows ignore requests only a tampered
  client sends (a count below none, a recipe before the first, a file renamed from a medium onto a disk), which failed
  on the server.
- Payloads: A crafting pattern whose grid is not nine cells, which a tampered item or file could carry, is
  refused as it is read, and a `.craft` file nested over a hundred deep is refused rather than read to the end of the
  stack.
- Messenger: Nobody can read or write another pair's private conversation in the Messenger by naming its
  room, and nobody is shown the names of the private rooms they are not in, which told who talks to whom.
- Cluster Manager: The Cluster Manager installs on and switches only the nodes of the cluster chosen. A
  modified client could name any reachable rack anywhere, and a row past a cabinet's last stopped the manager's job.
- Monitors: Taking over a remote machine changes only the monitor the player is at.
- Firmware: Booting a live medium from the firmware setup takes only a reader the machine is linked to, and
  only a system its hardware runs, as installing from one already did.
- Terminals: The Interac screen a machine draws is at most 256 columns by 128 rows: a size asked for without
  a limit could take all of the server's memory.
- Shells: A pattern of many stars no longer freezes the server. A shell's file names and IQL's `LIKE` match
  a pattern in a single pass however many stars it holds; each tried every way the stars could split, which a pattern
  of ten of them against a long name made last for hours.
- IQL: An IQL condition nests at most 64 NOTs and brackets deep and compares at most 256 things, and a
  longer one is refused with the reason, where thousands of brackets from a program or a file crashed the server.
- IQL: IQL stops a request after 4,096 statements, its procedures' and views' counted, and says why:
  procedures running one another over and over held the server's thread.
- Σ and Σ#: A Sigma program no longer stops the server's thread, or takes the machine's tick down with it,
  when it copies an object that holds itself, nests thousands of `=` or `? :` in one line, writes thirty calls inside
  one another, calls itself deep with a method of a great many locals, is sent a message with its memory full, or stops
  another program as it leaves. A listing whose method claims more places than any method has is refused when it is
  read.
