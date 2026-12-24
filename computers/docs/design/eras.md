# Eras

An era is a generation of computing. There are seven of them, and the first five have parts:

| Era | Period | Word | An item on a disk | Instruction set | Firmware | Systems come on | Programs come on |
| --- | --- | --- | --- | --- | --- | --- | --- |
| Vintage | the 80s and 90s | 16 bits | 1 MB | IA-16 | text BIOS | floppy | floppy |
| Legacy | 2000 to 2004 | 32 bits | 16 MB | x86 | blue BIOS | CD | CD |
| Transition | 2005 to 2010 | 64 bits | 256 MB | x86-64 | blue BIOS | DVD | DVD |
| Standard | 2011 to 2016 | 64 bits | 256 MB | x86-64 | UEFI | USB stick | DVD; services on USB |
| Advanced | 2017 to 2026 | 64 bits | 256 MB | x86-64 | UEFI | USB stick | Blu-ray; services on USB |
| Exa | from 2027 | | | | | | |
| Singularity | after the Exa | | | | | | |

A newer era is faster at everything: more cores at higher clocks, better designs, more memory, faster disks and cables.

## Eras are not tiers

Eras always go by their full names, the same ones the game shows: Vintage, Legacy, Transition, Standard, Advanced, Exa
and Singularity. Hardware is never written as T0, T1 and so on, because that is how J's Industrial writes its industrial
tiers, and the two have nothing to do with each other. In the code, `HardwareEra` (in J's Core, with a stable level from
0 to 6 that is what blocks and saves keep) and `IndustrialTier` (T0 to T9) are separate types that never turn into each
other: a player can have an Advanced computer next to a T2 industry, or the other way round.

Nothing in J's Computers is separated by industrial tier. Every computer, peripheral, cable and part exists per era, or
starts at an era.

## What a machine of each era has

| | Vintage | Legacy | Transition | Standard | Advanced |
| --- | --- | --- | --- | --- | --- |
| Expansion slots | ISA, PCI, AGP 2x | AGP 4x and 8x, PCIe 1.0 | PCIe 1.0 and 2.0 | PCIe 2.0 and 3.0 | PCIe 3.0, 4.0 and 5.0 |
| Memory | SIMM, EDO, SDRAM | SDRAM, DDR, DDR2 | DDR2, DDR3 | DDR3 | DDR4, DDR5 |
| Device ports on the board | 2 | 4 | 6 | 8 | 10 |
| Video outputs per graphics card | 1 | 2 | 2 | 4 | 4 |
| Sound | a sound card, or the speaker in the case | a sound card | on the board, or a sound card | on the board | on the board |
| Peripheral cable, and its reach | beige, 8 | black, 12 | white, 14 | braided, 16 | space grey, 20 |
| Ports on a hub | 2 | 4 | 4 | 7 | 7 |
| Crafting Card: interfaces it drives and bench recipes it holds | 2 | 4 | 5 | 6 | 8 |
| Patterns in a Crafting Interface | 3 | 6 | 8 | 9 | 12 |
| Video memory one monitor block holds | 64 KB (1 colour), 256 KB (16 colours) | 4 MB | 16 MB | 64 MB | 256 MB |
| Memory of a program of the era that says none of its own | 1 MB | 16 MB | 48 MB | 96 MB | 256 MB |
| Systems that start here | MC-DOS, MC-NET, UNIX System V | Frames 95, Frames XP, FreeBSD, Debian, Ubuntu, Fedora, Arch, Gentoo | Frames 7 | Frames 10, ChromoOS | Frames 11 |

## What fits with what

- Every computer exists in every era, with that era's name (Vintage Personal Computer, Legacy Mainframe), and its case
  only takes a motherboard of its own era (and of the form factors the case takes, [Computers](computers.md)).
- A motherboard only takes processors and memory of its era, of its socket, and of the memory generations it lists.
- A motherboard takes expansion cards of any era whose slot belongs to the family of its bus (ISA, PCI, AGP or PCI
  Express), except sound cards, which only go in a board of their own era. A card newer than its slot runs at the slot's
  bandwidth ([Hardware](hardware.md)).
- A program runs on the instruction set it was built for and on every newer one, never on an older one: x86-64 runs x86
  and IA-16 programs, and IA-16 runs only its own ([Σ and Σ#](sigma.md)).
- An operating system needs hardware of its first era or newer.
- A rack takes servers of its era or older.
- A port takes the cable of its era and of every era before it, never of a later one. Two eras of the same cable line
  that touch do not join: they meet at a router of the newer era. Peripheral cables follow the same rule at a
  computer, but a device takes every era's peripheral cable, so a newer computer uses an older device and reads its
  media ([Peripherals](peripherals.md), [The network](network.md)).
- Each removable medium goes in its own kind of drive. A drive also reads older optical discs: a DVD drive reads CDs, a
  Blu-ray drive reads DVDs and CDs.
- Power supplies of any era go in any computer: a power supply is just power, and a new one runs an old board fine.

Moving up an era means a new computer (the new era's case), a new motherboard, new processors and new memory. Expansion
cards come along if their bus is of the same family; disks and power supplies always come along to the next era.

## Exa and Singularity

The Exa starts in 2027: it is the era in which computing at the scale of exaflops becomes something a player can own.
The Singularity comes after it. Neither has parts yet, and their hardware is still to be designed; with J's Industrial
installed, the Singularity's hardware is made of its computronium, matter arranged to compute. Wherever a rule is given
era by era, both use the Advanced values until they have their own.

## Telling the eras apart

Each era has a colour, the colour of its screens, which a part's tooltip uses on the era line so the era reads before
the word does: Vintage phosphor green (#33FF33), Legacy blue (#245EDC), Transition sky blue (#3FA9E0), Standard blue
(#0078D4), Advanced violet (#9B59FF), Exa cyan (#00E5FF), Singularity white (#F2F2F2).

The creative menu has a tab with what every era shares and one tab per era with parts, all with the same shelves: PCs,
crafting computers, cluster management computers, Mainframes, server racks, rack bays, peripherals, networking,
components and programs.

## Makers and product lines

A commercial brand gets a parody; the codename of a design or a chip stays the real one (Haswell, Conroe, Kepler GK110).

| Brand | Stands for | What it makes |
| --- | --- | --- |
| Integra | Intel | processors, Phi coprocessors, graphics on the die (HD) |
| Velocion | AMD | processors; graphics cards from the Radiance HD 6000 on |
| Atrion | ATI | graphics cards until 2010 |
| Envya | NVIDIA | graphics cards; Tessera compute cards |
| Tridex | 3dfx | the Voodoo graphics cards |
| Artisan | Creative | the 3D Blaster graphics card; the Tone Blaster sound cards |
| Stratix | Kingston / Corsair | memory |
| Vaultis | Seagate / WD / Samsung | disks |
| MF | ASUS / Gigabyte | motherboards and power supplies |
| Forge Logic | FPGA accelerators | Crafting Cards |

- **Integra processors:** Pentix (from the Pentix 75 to the Pentix 4, Pentix D and Pentix G), Celer (entry level, to the
  G6900 that ended the name),
  Centro 2 Duo, Quad and Extreme (Transition), Centro c3, c5, c7 and c9, Centro Ultra (Advanced), and Servo (servers and
  workstations, with the Bronzo, Plata, Oro and Platina ranges in the Advanced).
- **Velocion processors:** 5x86, K5 and K6 (Vintage), Duro (entry level), Sprint XP, Sprint 64 and Sprint II, Semper,
  Ascent (Phenom), Optera (servers), FX, Fuse (processor and graphics on one chip), Awayken (desktops, Advanced),
  Threadkiller (high-end desktops) and Epic (servers and Mainframes).
- **Integra graphics:** Arco, from the Advanced on: the desk's, the workstation's Pro and the edge's E.
- **Envya graphics:** Prism (the first 3D cards) and Vertex; Tessera (compute, for servers).
- **Atrion graphics:** Wonder, Rave and Radiance; Radiance passes to Velocion from the HD 6000 on.
- **Stratix memory:** the Layer line, with RDIMM modules for servers.
- **Vaultis disks:** Trench (Vintage hard disks), Link (Legacy IDE, Transition SATA SSDs), Keep (hard disks), Swift
  (SSDs) and Bolt (NVMe).
- **MF boards and power supplies:** Baby-AT, AT, ATX, EATX, EEB and MTX boards; PowerBasic, PowerGold, PowerPlat and
  ServerPSU power supplies.

The software houses (Midsoft, Nouvell Networks, Autodeck and the rest) are in [Programs](programs.md).

## How hardware is made

Today every part comes from the creative menu, with no recipes. J's Computers never depends on J's Industrial, so it has
its own path, and J's Industrial adds another:

- **On its own**, J's Computers makes every part of every era, up to the Singularity, from vanilla materials and J's
  Core's materials: the easy chain, with its own machines and a bench per era, each era asking for a new part of the
  world, and the Singularity's computronium coming from the cosmological simulator ([Survival](survival.md)).
- **With J's Industrial installed**, the industrial chain is the hardcore path, at scale: every era is made with the
  lithography of its real time in J's Industrial's Clean Room (the Vintage with mercury ultraviolet light, the Legacy
  to the Standard with deep ultraviolet, the Advanced with extreme ultraviolet, the Exa with high-NA extreme
  ultraviolet, the Singularity beyond), boards on its SMT Line, disks on its disk lines, the monitors of each era and
  the lasers of optical drives; a wafer gives tens to hundreds of processors, and its processor dice come out as a mix
  of the era's models, as real binning does. The Singularity era's hardware is made of **computronium**, J's
  Industrial's matter arranged to compute.
- J's Computers' own chain can be switched off; with J's Industrial installed, the industrial chain is then the only
  path ([Survival](survival.md)).

## The era a player has reached

J's Core keeps, per player, the era they have reached, as a progression axis (`jscore:hardware_era`). Advancements can
wait on it, and operators set it with `/jstech progress`.

### Recipes, disks and reaching an era

- **Every part has its recipe**, by J's Computers' easy chain ([Survival](survival.md)), and the industrial path when
  J's Industrial is installed (above).
- **Disks only in machines of their era or newer:** a new machine reads old disks, and an old one refuses a disk newer
  than itself (in rack bays, by the server's era), saying "Too new for this computer", or this server, or this Dock
  Station. A Dock Station's trays take the Standard's disks and older; a pen drive in its USB port goes in whatever its
  era.
- **Reaching an era by building:** a player reaches an era the first time a valid assembly of that era is powered on,
  at the same moment as the "Build a working ... computer" advancements, which takes the operator and their team to the
  era, forward only. Assembly counts, owning the parts does not. J's Industrial and the other mods gate content on
  the era a player has reached.
- **What an era or a tier reached sets off on the network:** when a team reaches an era, or one of J's Industrial's
  tiers with J's Industrial installed, every network the team owns writes it in its event log (INFO, "Era Standard
  reached by" the team, "Tier T3 reached by" the team), and an Automation Engine job waits on it with `WHEN ERA
  standard REACHED` or `WHEN TIER t3 REACHED`, set off once ([Operations](operations.md)). Nothing else shows: the
  advancement already marks the era.

## To build

- **Motherboards with slots in groups**, like real ones, each board copying the real chipset it stands for (430TX,
  440BX, nForce2, i915, P55, X58, Z97, X670E, the SP5 servers and so on): the video slot (AGP or PCI Express x16) and,
  next to it, the slots for other cards (ISA and PCI on old boards, PCI and PCI Express x1 later). For example "1x AGP
  8x + 5x PCI" on a Legacy board, or "1x PCIe 2.0 x16 + 2x PCIe x1 + 2x PCI" on a Transition one. PCI goes away in the
  Advanced; before AGP a graphics card goes in any slot of its bus. Legacy sound cards are PCI, as the real ones were,
  and so is the Legacy Crafting Card. Today each board has a single kind of slot, and the Legacy sound cards sit on AGP
  8x and PCIe 1.0. The widths and the linked graphics cards that come with the groups are in [Hardware](hardware.md).
- **The Exa, whole.** It spans 2027 to 2037. Where a real roadmap exists (announced chips, memory and bus standards,
  process nodes), the Exa follows it with its real codenames, the ones the market already uses even when leaked (Nova
  Lake, Razor Lake, Coral Rapids, the RTX 60), with leaked figures as estimates like every balance number; the public
  roadmaps end in 2028. From 2029 on it is extrapolated: every category goes on at its real growth rate of the last
  decade (server cores about 1.35 times a year, graphics about 29% a year, PCI Express doubling every three years,
  memory about 16% a year), invented codenames follow each maker's own pattern (Intel's lakes and rapids, AMD's Italian
  cities for its servers, NVIDIA's scientists), and brands are parodied as always. If reality changes, the Exa follows
  it. Its row of the first table: 64 bits; an item on a disk 256 MB; x86-64 with APX and AVX10 (the extensions Intel
  and AMD's x86 group standardised, first on Diamond Rapids and Nova Lake); UEFI; systems on a USB stick or over the
  network; programs only downloaded, or on a USB stick, never on a disc. What a machine of the Exa has:

  | | Exa |
  | --- | --- |
  | Expansion slots | PCIe 5.0, 6.0 and 7.0 (8.0 late in the era) |
  | Memory | DDR5 on its first boards, then DDR6; HBM as the accelerators' video memory |
  | Device ports on the board | 12 |
  | Video outputs per graphics card | 4 |
  | Sound | on the board |
  | Peripheral cable, and its reach | titanium, 24 |
  | Ports on a hub | 10 |
  | Crafting Card: interfaces it drives and bench recipes it holds | 10 |
  | Patterns in a Crafting Interface | 16 |
  | Video memory one monitor block holds | 1 GB |
  | Memory of a program of the era that says none of its own | 512 MB |
  | Systems that start here | Frames 12, Droidix for PCs, quinceOS 30 |

- **Parts go by their real release date.** The Advanced's gaps (Turin and the Zen 5 Threadkillers, Granite Rapids, the
  B200, the B300 and the MI355X) belong to the Advanced; the Exa's own parts start in 2027, with Rubin, the MI455X,
  Venice and Clearwater Forest, which ship that year.
- **Every era adds a new operating system**, and the Exa adds several ([Operating systems](operating-systems.md)).
- **The Exa's own features**, as the Advanced has the AI: quantum computing, its signature, built
  ([Quantum computing](quantum.md)); racks that lend memory and accelerators over CXL ([Servers and
  racks](servers-and-racks.md)); processing near the data, on the disks and in the memory ([Databases](databases.md));
  immersion cooling ([Temperature](temperature.md)); a neural processor in every processor ([Artificial
  intelligence](ai.md)); the holographic monitor, the touch monitors used in the world and the augmented reality
  glasses ([Peripherals](peripherals.md)); the optical data cables ([The network](network.md)); and the card that links
  networks in different dimensions ([The Internet of the world](internet.md)).
- **A program's memory doubles every era**, instead of following a typical machine's memory (which grows 32 times to
  the Standard): 1/16 of the Legacy's in the Vintage, then 1, 2, 4, 8, 16 and 32 times the Legacy's from the Legacy to
  the Singularity. A system tool holds 64 MB on Frames 10, Virtual Studio about 1 GB.
- **The new makers and product lines:**

  | Brand | Stands for | What it makes |
  | --- | --- | --- |
  | Sun Mesosystems | Sun Microsystems | SPARC workstations and servers, the Solarix system, until 2010 |
  | Prophet | Oracle | SPARC machines after it bought Sun in 2010; the Prophet Database and YourIQL |
  | Pakard | HP | Itanic workstations, rack and floor servers and the Hyperdome Mainframes; notebooks; PK-UX |
  | IMB | IBM | the ThinkPack notebooks (1992 to 2005), the Exa Mainframe, the QPUs |
  | Kompakt | Compaq | the first portables (the Kompakt Portable, 1983) and notebooks, bought by Pakard in 2002 |
  | Tokiba | Toshiba | notebooks: the T1100 (1985), Satelight, Libretta, Portage |
  | Legendo | Lenovo | the ThinkPack from 2005, Yogi 2-in-1s, Legio gaming notebooks |
  | Dwell | Dell | Latitudo, Inspirion and XPZ notebooks, the Alienwarp gaming line |
  | Formwork | Framework | the modular notebook (2021), every part swappable |
  | Quadcomm | Qualcomm | the Snapdrake ARM processors of Frames notebooks |
  | Doodle | Google | the TPX neural processor cards; the Chromobook Pixel and the Pixelbooks; Droidix, ChromoOS |
  | Amazone | Amazon | the Trainium neural processor cards |
  | Metta | Meta | the augmented reality glasses |
  | Hayzes | Hayes | modems |
  | Cerebrum Systems | Cerebras | the CS-3 wafer-scale engine |
  | Tallas | Taalas | the HX1, a card with one model cast into its silicon |

  MF also makes notebooks (the Eeh PC netbook, Zenbuk, Realm), and Midsoft its Surfaze tablets and notebooks from
  2012. The product names are parodies too: Integra Itanic, Sun's SPARKstation, SuperSPARK and UltraSPARK, Prophet
  SPARC, Velocion Radiance MI and Envya Tessera's compute cards, Envya's Grace, Vera and Rosa ARM server processors,
  MF's PowerTitan supplies and Stratix's DDR6 and CAMM2 modules. The full list is in the [Catalogue](catalogue.md).
- **Two platforms born, grown and gone, as the real ones:** SPARC, Vintage to Advanced, none in the Exa, and the
  Itanic, Legacy to Advanced, none in the Exa ([Hardware](hardware.md)). SBus is a new expansion bus family, the
  Vintage's only (the SPARCstations' bus until PCI in 1997).
- **The ARM instruction set beyond Quince**, from the Advanced: Quadcomm's Snapdrake in Frames notebooks and Envya's
  ARM servers; the PDAs, tablets and phones are ARM too, as the real ones are ([Hardware](hardware.md)).
