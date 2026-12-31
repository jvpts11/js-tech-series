# Peripherals

The peripheral cable, monitors, the printer, drives, the other devices a computer can have, and expansion cards.

## The peripheral cable

A short cable made only to link peripherals to a computer. It has nothing to do with the network's cables: it carries no
network id, no network data and has no throughput. It is a point-to-point link, checked by type and by reach. It lives
in J's Core's shared cable block, in a lane of its own, and takes a colour like the other cables.

There is one cable per era, with the plugs of its era:

| Era | Cable | Plugs | Reach |
| --- | --- | --- | ---: |
| Vintage | beige | DE-9 on a screen, DB-25 on a device | 8 |
| Legacy | black | VGA and USB | 12 |
| Transition | white | DVI and the white USB | 14 |
| Standard | braided | HDMI and USB 3 | 16 |
| Advanced | space grey | DisplayPort and USB-C | 20 |
| Exa | titanium | USB-C of the Thunderbolt kind | 24 |

- A computer's port takes the cable of its era and of every era before it; cables of two eras never join. A device's
  port takes the cable of every era, as a real old drive still works on a newer computer: a newer computer reaches an
  older device with its own cable, and a Floppy Drive reads its floppies on a Standard Mainframe.
- A device takes the cable at its back, where its model has the port; a computer, on any face. A device right against
  its computer needs no cable.
- **Ports by kind**, as on a real computer ([Hardware](hardware.md)): a monitor takes a video output of a graphics card
  (or an EEB board's console output, or a processor's with graphics on the die); speakers take an audio output of the
  sound card (or of the motherboard from the Transition on), one output per pair; every other device takes a device port
  of the motherboard (2, 4, 6, 8 or 10, by era).
- Every system's **Device Manager** ([Operating systems](operating-systems.md)) shows what is on each port, with an icon
  per device, and turns each one off and on: a monitor turned off goes dark, a speaker goes quiet, a drive is no longer
  seen, a Network Gateway stops answering. The computer remembers.

### Hubs

A hub per era: the Vintage switch box (+2 ports), the Legacy and Transition hubs (+4), the Standard and Advanced hubs
(+7) and the Exa's (+10). A simple block with six identical faces. It takes one device port of the computer; the cable
after the hub reaches as far again, and hubs hang from hubs. Monitors and speakers don't go through hubs. When a hub
loses its link, the devices behind it drop.

## Monitors

A block that shows the screen of the computer it is linked to: firmware, system, programs. It can sit against the
computer (no cable) or be linked by a peripheral cable. A computer without a monitor runs just the same, but nobody sees
it; the computer's block only opens its case ([Computers](computers.md)).

Ten monitors, all of their time:

| Monitor | Era | Screen |
| --- | --- | --- |
| Mono I Monitor | Vintage | white phosphor |
| Mono II Monitor | Vintage | green phosphor |
| Amber Monitor | Vintage | amber phosphor |
| CGA Monitor | Vintage | 16 fixed colours (the CGA palette) |
| Legacy Monitor | Legacy | colour tube |
| Transition Monitor | Transition | 19" flat panel |
| Monitor | Standard | flat panel |
| Color Monitor | Advanced | 27" IPS panel |
| Exa Monitor | Exa | 32" microLED panel |
| Holographic Monitor | Exa | a projection over its plinth |

The tube paints what reaches the glass: a phosphor monitor shows the screen in its own colour. The Exa Monitor's glass
runs edge to edge in a titanium hairline, over a titanium chin with a cyan light line and a round button, cyan when on
and amber asleep. The Holographic Monitor has no glass: a low titanium plinth (6/16 of a block) projects the screen
floating over it, with no frame, seen from every side (mirrored from behind), in its own colours with a cyan cast and
fine open lines across it, which thin out as one walks away so the words stay easy to read. It moves as a projection
does: a line of light goes down it, it sways and flickers a little, motes and rings of light rise from the emitter, and
for a moment each turn a few strips of it slip aside. Sat at, its screen is framed as what it is, the picture floating
between the plinth's lights and not inside a flat monitor's case. Using the plinth while sneaking
makes the projection a block wider, up to four blocks, and once more brings it back to one; it joins no other monitor. A
projection is heavy work: it holds four monitors' video memory for each block of its width, and while lit it keeps its
computer working, at least fifteen hundredths of all the computer can do for each block of its width, so the computer
draws more power and runs hotter.

- A monitor takes a video output ([Hardware](hardware.md)). Without a graphics card, a processor with graphics on the
  die or an EEB board, there is nowhere to plug a monitor.
- Every monitor that is on holds video memory: one block of its era (64 KB for a one-colour tube, 256 KB for the
  sixteen-colour one, 4, 16, 64 and 256 MB from the Legacy to the Advanced). A monitor that doesn't fit in the video
  memory stays dark and says how much it needs.
- **Panels:** identical flat monitors side by side join, up to 8 × 6, into a single screen on a single video output,
  holding the video memory of every block.
- **Wide screens:** the screen has the shape the blocks have together, from 3:2 to 21:9. Between the two the frame under
  the glass thins until the picture fills it, and past 21:9 the glass keeps that shape in the middle. A wider screen is
  a wider desktop, never a stretched one: 384 by 256 points alone, and up to 596 by 256. The windows have the more room,
  a terminal more columns, and every wallpaper of the systems a picture painted that wide. What a real machine draws at
  a size of its own (MC-DOS, the firmware, the boot, the installers) stays 384 wide in the middle, black at each side.
  A monitor taken away gives the shape back, and the open windows are moved and cut to fit. A tube and the Holographic
  Monitor are no part of it.
- The number of monitors has no effect on the network's performance; it is limited by video outputs and video memory.

**Its face in the world** shows live what its screen shows (the POST, the installer, booting, the prompt, the desktop
with its windows), at about 10 frames a second up to 16 blocks away and 2 up to 32; further away, only the power light.
A monitor is used by one player at a time.

**The power button:** the monitor has a real power button on the block. Clicking it turns the computer on and off;
clicking the rest opens the screen. With the screen open, Power and Restart are on the left. JEI's (or EMI's) list of
ingredients is always beside the screen.

## The printer

A printer per era, of its time: the Epsilon FX-80 (dot matrix, Vintage), the Pakard DeskJot 940 (Legacy), the Pakard
FotoSmart C4280 (Transition), the Pakard LaserJot 1102 (Standard) and the Epsilon EcoTonk ET-2720 (Advanced) and
ET-5880 (Exa). It takes a device port.

The printer is **generic**: it prints whatever programs send it through their Print action (the Editor, Exceed, IQL
results, the Network Manager's log, the Network Interactor's list, Exposure, an image from Paint). Every system has its
own Print: the dialog on Frames, PRINT on MC-DOS, lp and lpstat on the Unix systems.

- Paper: vanilla paper from the tray, one sheet per page, no ink.
- 3 output slots; a queue showing the machine each job came from; Pause and Cancel.
- What comes out is the "Printed Paper" item (title, pages, first lines), read page by page like a book. The sheet looks
  like the printer that printed it, and a printed image shows in an item frame.

It is for the network's documentation, evidence on roleplay servers, material lists, physical guides inside the game,
and reports for other players.

## Drives

Drives are peripherals linked by the peripheral cable, and each takes a device port. A drive reads its own medium and
the older optical ones.

| Drive | Era | Reads |
| --- | --- | --- |
| Floppy Drive | Vintage | floppy disks |
| CD Drive | Legacy | CDs |
| DVD Drive | Standard | DVDs and CDs |
| Blu-ray Drive | Advanced | Blu-rays, DVDs and CDs |
| Dock Station | Standard | USB sticks, and disks |

A drive's era is the era of the port at its back; by the port rule, it takes the cable of its era and of the eras before
(a DVD Drive serves a Transition computer through a Transition cable).

The **Dock Station** has three trays (a 3.5" hard disk, a 2.5" SSD and an M.2 NVMe disk) and the USB port for a stick.
Its model is three steps, a tray on each: the disk itself stands in its slot, or lies under a clear lid, and the front
shows the letter the computer gives each and blinks while it is read. A click with an empty hand on a disk, or on the
stick, takes that one out, each with a selection box of its own; anywhere else it opens the window. A disk in a tray is
an external drive of the linked computer (a letter on Frames, in This PC, mounted under `/media` or
`/mnt` on the Unix systems), with Eject. It is also where a disk whose system no longer starts goes to be repaired
([Storage](storage.md)).

The media themselves (formats, eras, pressed and rewritable) are in [Storage devices](storage-devices.md). A crafting
pattern (`.craft`) is an ordinary file on a writable medium, written by the Pattern Encoder
([Autocrafting](autocrafting.md)).

## Other devices

**Speakers:** a line per era (none in the Vintage, which only has the speaker in the case): the Artisan ToneWorks
(Legacy), the Artisan Inspira 2.1 with Subwoofer (Transition), the Artisan WattWorks T20 (Standard) and the Artisan
Cobble (Advanced) and Cobble X (Exa). Each speaker takes half an audio output, and the player chooses whether sound
comes out of the monitor, the speakers or both ([Sound](sound.md)).

**Redstone Interface:** a sensor per era (Vintage to Exa), linked by the peripheral cable, that reads or gives out
redstone through **one** face, its lens, placed like an observer. It shows the strength from 0 to 15 and takes a device
port or a hub port. A computer can have several, each with a unique name; programs set it by name
(`redstone("Gate").Out(15)` in Σ#, `SET REDSTONE` in IQL).

**Network Gateway:** the bridge with ComputerCraft (CC: Tweaked, an optional dependency). A single block with no era: a
peripheral with no processor, memory or system, with a buffer of 9 slots, linked to a computer through the Vintage
serial port (DE-9) at its back. On the CC side it is the `jsc_gateway` peripheral, named `gateway-N`. The bridge goes
one way: a CC program uses our network, and one of our programs reaches the CC computers' devices and power switch,
never their files or their prompt. The Gateway Manager program (and the `gateway` command) names it, sets what the other
side may do and reads its log ([Programs](programs.md)). Without CC: Tweaked, the block links and keeps items, but the
ComputerCraft side never wakes.

**Pattern Encoder:** the writer of crafting patterns, one per era ([Autocrafting](autocrafting.md)).

Routers and repeaters belong to the data network ([The network](network.md)); the Server Router to the racks
([Servers and racks](servers-and-racks.md)); access points to [Wireless](wireless.md).

## Expansion cards

An expansion card goes in a slot of its bus's family ([Hardware](hardware.md)). Every card's tooltip gives its era, its
slot and its draw.

| Card | Computers | What it does |
| --- | --- | --- |
| Graphics card | all | Monitors, video memory, queues on the Mainframe, the server bonus ([Hardware](hardware.md)). |
| Sound card | all (one per machine, of the motherboard's era) | The Artisan Tone Blaster line, from the Vintage to the Transition; from the Transition on, the motherboard has sound ([Sound](sound.md)). |
| Crafting Card | Crafting Computer | What makes a Crafting Computer craft: speed and threads, and by era the interfaces it drives and the bench recipes in its memory ([Autocrafting](autocrafting.md)). |
| Personal-use cards (the Workshop) | Personal Computer | The Crafting Table, Furnace, Enchanting and Anvil Cards, for the Workshop program and the UPDATE Operation ([Operations](operations.md)). |
| Cluster Interface Card | Cluster Management Computer (one per machine) | The reach and lanes of rack management ([Servers and racks](servers-and-racks.md)). |
| Optical Network Card | Mainframe, Cluster Management Computer | Lets the machine take the backbone's fibre ([The network](network.md)). Standard, PCIe 3.0, 15 W. |
| Phi coprocessor | Supercomputer Node | The supercomputer's crafting slots ([Autocrafting](autocrafting.md)). |

The sound cards, with their synthesis, voices and recording, are in [the catalogue](catalogue.md).

### Crafting Cards

By Forge Logic. Speed is a multiple of the computer's processor capacity; threads are the steps of a craft run in
parallel. The interfaces a card drives and the bench recipes in its memory follow the era (2, 4, 5, 6 and 8,
[Eras](eras.md)).

| Card | Era | Slot | Speed | Threads | Draw |
| --- | --- | --- | ---: | ---: | ---: |
| Crafting Card ISA | Vintage | ISA | 0.02 | 1 | 10 W |
| Crafting Card PCI | Legacy | PCI | 0.03 | 2 | 25 W |
| Crafting Card | Transition | PCIe 1.0 | 0.05 | 2 | 75 W |
| Crafting Card T3 | Transition | PCIe 2.0 | 0.10 | 4 | 100 W |
| Crafting Card PCI-e 3.0 | Standard | PCIe 3.0 | 0.15 | 6 | 110 W |
| Crafting Card T4 | Advanced | PCIe 4.0 | 0.20 | 8 | 125 W |

### Personal-use cards

One card of each kind serves every era from the Legacy on: it goes in any slot but ISA, and only in a Personal Computer.

- **Furnace Card:** smelts with no fuel, at a multiple of a furnace's pace by the computer's era: 2 (Legacy), 3
  (Transition), 4 (Standard), 6 (Advanced).
- **Enchanting Card:** the offers of a table with fifteen bookshelves, for 1, 1 and 2 levels, with no lapis lazuli.
- **Anvil Card:** two thirds of an anvil's levels, rounded up.
- **Crafting Table Card:** the 3×3 grid, in the Workshop program.

No network craft uses these cards; the network opens them through the UPDATE Operation, with the same rule and the same
price as the Workshop ([Operations](operations.md)).

### Phi coprocessors

By Integra, PCIe 3.0, Standard:

| Coprocessor | Cores | GHz | Slots it serves | Draw |
| --- | ---: | ---: | ---: | ---: |
| Integra Phi 5100 | 60 | 1.05 | 2 | 225 W |
| Integra Phi 7120 | 61 | 1.24 | 3 | 250 W |
| Integra Phi 7290 | 72 | 1.50 | 4 | 270 W |
| Integra Phi 9000 | 96 | 1.80 | 6 | 300 W |

Redstone is not a card: it is the Redstone Interface peripheral (above). The RAID Controller and the Cache Card go on a
server's board ([Servers and racks](servers-and-racks.md)).

## The drives, touch and the Dock Station

- **The DVD Drive is a Transition drive,** as the real ones were and as the Transition's programs need, since they
  install from DVD ([Programs](programs.md)); the internal DVD drive of a case's bay is of the Transition too.
- **Touchscreen monitors:** a touch version of the flat monitors from the Standard on. A player uses the computer by
  touching the monitor's face in the world, with the right button, without opening the screen. Its glass is flush to the
  edge, with the touch mark on its chin, and joined touch monitors make one big screen, one surface (the Exa's is the
  Exa Touch Monitor). The first touch only wakes the monitor; then a right click taps, holding and moving drags, and
  holding still for a second is the right click. The touch keyboard is that of Frames 10 and 11; the other systems take
  the text through the typing line alone, where the chat's is, which sends every key but Esc. Clicking the frame still
  sits the player down.
- **The Dock Station only takes disks of its era or older** in its trays, the Standard's and older; a pen drive in its
  USB port goes in whatever its era ([Eras](eras.md)).

## Copying music, media and books

- **The Vinyl RW Drive**, one per era, reads and cuts vinyl. Soundfoundry records any disc a jukebox plays, the game's
  or another mod's, into an audio file, in the song's own time. With a blank vinyl record in the drive, it cuts the
  recording onto it, again in the song's time, and the cut is the original disc itself: music discs are rare, and they
  are the one thing a copy may make. Only a song that came from a disc goes onto a vinyl. The drive plays the music
  aloud in the room while Soundfoundry records it; Soundfoundry's VNL button (on the Legacy and Transition skins) and
  its Vinyl page (on the Standard and Advanced) drive it, and keep the recordings in Music/Vinyl. A recording or a cut
  the world stops in the middle of is lost. Blank vinyl records are made at the Electronics Workbench.
- **Easy Disc Creator**, by Roxa, a program on a CD from Frames 95 on, copies a medium onto a blank one of the same
  format or a larger one, at the medium's write speed, shown in KB/s: floppy disks, CDs, DVDs, Blu-ray discs, USB
  sticks, and vinyl through the Vinyl RW Drive. With one drive it reads the source first and then asks for the blank.
  Install discs copy like any other. Items never do: it refuses the disks that hold the network's storage and the .dat
  files.
- **The Extended CD Drive** is a duplicator tower two blocks tall, one reading tray and seven writing trays, from the
  Legacy, with a DVD version from the Transition and a Blu-ray one from the Advanced and the Exa. It works on its own,
  through its screen in the look of its era's devices, its speeds in KB/s; the DVD version reads and writes CDs too,
  and the Blu-ray one all three.
- **The scanner**, a flatbed per era on the peripheral cable like the printer (the Pakard ScanJot, the Epsilon
  Perfecta 1240U, the Pakard ScanJot G4050, the Epsilon Perfecta V600, the V39 and the V39 II), reads a written book
  or a book and quill into a .book file, an enchanted book into a .ench file and a map into a .map file, and the
  Printed Paper back into a .txt or a .pix. Its lid is closed at rest and opens while it reads, at 8, 4, 2, 1, 0.5 and
  0.25 seconds a page by era; the item stays and nothing is used up, and the file goes into the scans folder of the
  system at the cable's other end. A book and quill becomes an unsigned .book, which prints back as a book and quill.
  The .book and the .ench open in the Editor and the .map in Paint, each with its file icon. A .ench and a .map belong
  to the world they were scanned in: changed, or carried to another world, they do not print.
- **Printing the copies**: the printer copies a map onto an empty map in its tray. Books are printed by the **Large
  Scale Printer** alone, a multiblock 4 wide, 3 tall and 3 deep, from the Legacy, of the Paper Feeder, the Print Unit,
  the Inking Unit and the Perfect Binder, which draws 2 kW through its back. Paper goes in by hand, an import bus or a
  hopper; a book costs 3 paper and nothing else and takes 2 seconds (estimates), a written book comes out as a copy, and
  an enchanted book comes out with every enchantment at the level it was scanned with. What it prints goes straight into
  the network or into a chest beside it, by a switch, and one of its blocks takes a peripheral cable, through which a
  computer sends it what to print: it is a printer in the systems' Print dialog, with a queue of 16 jobs of up to 64
  copies each. The server setting `printing.enchanted_books` turns the printing of enchanted books off, and the printer
  then refuses them saying why.

## The cards that came with Carbon

The Wi-Fi cards ([Wireless](wireless.md)), the WAN Interface Cards and the Network Anchor Card
([The network](network.md)).

## The notebook docks

One an era, the series' own: the Expansion Base (Vintage), the Port Replicator (Legacy and Transition), the USB Dock
(Standard), the USB-C Dock (Advanced, a riser tilting the notebook ten degrees) and the Exa Dock. A dock takes only the
notebooks of its own era (the Port Replicator those of the Legacy and the Transition), and a notebook set on it stands
on it as one block, lying on its plate in front of the row of ports at its back and leaning as the plate leans; one
larger than the dock reaches out over its front. It charges the notebook from the dock's power line and joins it to the
network and the dock's monitors at once; with the lid closed on a dock, its LID CLOSED: DISPLAYS switch on, the notebook runs on with its
picture only on the dock's monitors, and with it off the notebook sleeps. Its window, from the dock's plate, shows the
notebook and the switch; picking the notebook up leaves the dock empty ([Power](power.md),
[Computers](computers.md)).

## The Holographic Monitor's volumes and the projector's drawings

When the Network Manager's window is left on its Map, a Holographic Monitor draws the network as a volume over its
plinth. Real distances would leave the machines of a large network too small to tell apart, so it is laid out by what
each machine is, on three floors: what leads out of the network at the top, with the networks it is federated with
above; the Mainframe in the middle, among the Subframes, the servers, the Crafting Computers and the Supercomputers; and
the computers people sit at below. Each machine is the block it is, its name under it, joined to its own by a line of
light along which pulses run while it works, and in an amber frame when it is busy or down. More than twelve of one kind
in one place stand as one of them with their count. From the Map's side panel, a machine shows part by part: the machine
in the middle and its parts drawn out to its sides in named groups (the board, the processors, the memory, the cards,
the disks, the power supply), each counted. The picture answers a click as the plinth does: it opens the computer. Flat
monitors are unchanged.

The Structure Projector shows an AutodeckCAD drawing: a computing peripheral cable plugs into either of its sides, and
the Workstation Computer at its other end sends the drawing ("Send to projector": turned or mirrored, every layer or
layer by layer, only what is missing). The projector is J's Core's and keeps working alone: J's Core defines the
projection source on its link (a drawing of block ids and cells the projector keeps, saved and sent to the players who
see it, until another is sent or it is switched off), and J's Computers registers how its cables reach a computer.

## The augmented reality glasses

**Metta's AR Glasses** (Exa) are worn on the head, or in the face slot of Curios or Accessories when one is installed,
where they are drawn the same. They stop no blow. A battery of two game days feeds them, charged on the Advanced
Mobile Device Charging Dock.

They reach a network as real ones do: through an access point the player's own telephone knows, or tethered to the
telephone itself when no access point reaches them but reaches it. A box in the corner says which, and how full they
are. With no network they show nothing else.

Over the world, for the wearer alone, five times a second:

- **A card beside each machine** of the network before the wearer, within 24 blocks: its name, the Operation or the
  program it is at, its temperature, its power and its storage. The one looked at is whole, the rest are dimmer.
- **The cables lit by kind** at a key (V), each line in its own colour, faint through the floor and the walls that
  hide them; the cable looked at says its line and the network it carries.
- **The items a bus moves**, sliding between the bus and its cable.
- **What the event log warns of**, for a few seconds in a corner.
- **The way to a machine** picked in the Network Manager's Map ("Lead my AR glasses here"): a mark over it with its
  name and how far it is, held to the edge of the view while it is out of sight.

Another key (B) opens the desktop of the computer looked at, or of the one they lead to, **in the air** before the
player: the same remote session a computer opens ([Programs](programs.md)), refused for the same reasons, smaller than
a monitor and with the world going on round it. The far monitor says who is there, "from AR glasses".

## The modems

- **The PC's modems are cards of their own**, by real date: Hayzes' Smartmodem 2400B (1985, 8-bit ISA, Vintage),
  Accura 56K (1998, 16-bit ISA, Legacy) and Accura V.92 (2001, PCI, for the late Legacy boards with no ISA), the
  telephone line in and the phone out on each. They dial out over the telephone line ([The Internet of the
  world](internet.md)). The WAN Gateway's Modem Card stays the gateway's line card only.

## To build

- **Cards still to build**, each designed with its system and existing per era:
  - the HSM modules ([Security](security.md));
  - the Simulation Interface ([The cosmological simulator](simulator.md)).

  The Satellite Cards belong to J's Space ([The series](series.md)).
