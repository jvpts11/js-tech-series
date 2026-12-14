# J's Computers: the design

This folder contains the design spec of J's Computers. The entire mod is made based on these documents, with the sole
purpose of not only making every system that exists, and will exist, sane and easy to build by anyone, but also of
leaving no doubt about the things yet to be made.

Each page covers one subject. Inside a page, what the mod already does comes first; what is designed but not built yet
is in a section called **To build** at the end of the page, and the list at the bottom of this page gathers all of them
in one place. Every number in these pages is a first estimate, to be tuned in play.

For using the mod rather than building it, the player and developer guides are one folder up: the
[getting started guide](../GETTING_STARTED.md), [hardware](../HARDWARE.md), [the network](../NETWORK.md),
[systems and programs](../SYSTEMS.md), [Σ#](../SIGMA.md) and [the API](../API.md).

## The pages

| Page | What it covers |
| --- | --- |
| [Overview](overview.md) | What the mod is, its principles, the two ways to play it, and its configuration. |
| [Eras](eras.md) | The generations of computing, what fits with what, and the makers. |
| [Hardware](hardware.md) | Processors, memory, graphics cards and motherboards. |
| [Catalogue](catalogue.md) | Every part of every era with its figures, generated from the code. |
| [New parts](new-parts.md) | The parts designed and not in the code yet, with their figures. |
| [Survival](survival.md) | The mod's own chain, its machines, the Prebuilder and the Preinstaller, abandoned buildings and villagers. |
| [Recipes](recipes.md) | What every block and item is made of, and where. |
| [Storage devices](storage-devices.md) | Disks, removable media and volumes. |
| [Power](power.md) | Power supplies, energy, power supply failure, power loss and UPSes. |
| [Temperature](temperature.md) | Thermal budgets and what heat does. |
| [Computers](computers.md) | Every kind of computer, the Subframe and failover. |
| [Servers and racks](servers-and-racks.md) | Servers, racks and their units, datacenters, supercomputers. |
| [Peripherals](peripherals.md) | The peripheral cable, monitors, the printer, drives and expansion cards. |
| [Wireless](wireless.md) | Access points, Wi-Fi cards, portable devices and notifications. |
| [The network](network.md) | Topology, cable lines, routers, conflicts, distant networks, chunk loading. |
| [The Internet of the world](internet.md) | Addresses, names, ports, HTTP, the web, dial-up and links between dimensions. |
| [Operations](operations.md) | Everything the network does, its queues, priorities, logs and statistics. |
| [Databases](databases.md) | Every network an IQL server: its databases, tables, engines and what they weigh. |
| [Storage](storage.md) | Local and network storage, buses, chemicals, corruption and recovery. |
| [Autocrafting](autocrafting.md) | How the network crafts on its own. |
| [Interface](interface.md) | The windows: the Network Interactor, the Network Manager and the rest. |
| [Programs](programs.md) | Programs, software houses, package managers, the Mirror and backups. |
| [Σ and Σ#](sigma.md) | The design of the mod's programming languages. |
| [Operating systems](operating-systems.md) | Firmware, kernels, systems, desktops, help, and the web. |
| [Systems written by players](player-systems.md) | Operating systems and desktops players write in Σ or Σ#, and share. |
| [Quince](quince.md) | The third family: Quince's computers, servers, Mainframe and systems, after Apple's. |
| [Security](security.md) | The directory, accounts, ID cards and hardware security modules. |
| [Artificial intelligence](ai.md) | Training models and generating items. |
| [Teracoin](teracoin.md) | The mod's cryptocurrency. |
| [Quantum computing](quantum.md) | The Exa's QPU and what it is for. |
| [The cosmological simulator](simulator.md) | The Singularity-era system, fixed in outline. |
| [Sound](sound.md) | What computers sound like, sound hardware and Soundfoundry. |
| [Manuals](manuals.md) | The in-game manuals. |
| [Advancements](advancements.md) | The mod's advancements. |
| [Formulas](formulas.md) | Every formula in one place. |
| [The API](api.md) | What add-ons can extend. |
| [Implementation](implementation.md) | Performance, configuration keys, compatibility and saved state. |
| [The series](series.md) | How J's Computers works with the other mods of the J's Tech Series. |

## To build

Everything below is designed and waiting to be built, in the order of the pages. Each item links to the page that
describes it.

- The lithography program on the computer linked to a Legacy or later Lithography Station, with its mask picker.
  [Survival](survival.md)
- Motherboards with expansion slots in groups, and PCI sound cards on Legacy boards. [Eras](eras.md),
  [Hardware](hardware.md)
- Compute cards without video outputs, and the two-socket boards drawn inside their case. [Hardware](hardware.md)
- Owners of files, with accounts. [Storage devices](storage-devices.md)
- Overvoltage on the computers, with their fuses; the bypass beep and the coil whine, with the sound pass.
  [Power](power.md)
- The AI Server, the Security Control Computer and the Simulation Node. [Computers](computers.md)
- The AI Rack, and the bay drives' own draw. [Servers and racks](servers-and-racks.md),
  [Artificial intelligence](ai.md)
- The NPUs, the HSM modules and the Simulation Interface. [Peripherals](peripherals.md)
- The portables' password and pattern, and Paint opening a PNG. [Wireless](wireless.md)
- Access control (GRANT, REVOKE and AUTH) and the audit log. [Operations](operations.md)
- Viruses and hacking. [Storage](storage.md)
- A graphics card's temperature. [Interface](interface.md)
- The firewall, the IDS and the antivirus, and the AI's programs. [Programs](programs.md)
- The player's generics, in version 4, and `System.Robots`. [Σ and Σ#](sigma.md)
- Accounts and passwords, and the web of the world. [Operating systems](operating-systems.md)
- Trust in the players' systems, with signatures. [Systems written by players](player-systems.md)
- Security: the directory, roles, ID cards, hardware security modules, and later offensive security.
  [Security](security.md)
- The AI: AI Servers, datasets, models, training, generation and forecasting. [Artificial intelligence](ai.md)
- Teracoin as J's Economy's currency. [Teracoin](teracoin.md)
- The cosmological simulator. [The cosmological simulator](simulator.md)
- The AI's dataset and model types, and Teracoin's API for J's Economy. [The API](api.md)
- The `[ai]` settings. [Implementation](implementation.md)
- The Exa, whole: its machine table, its makers and its features; slot groups and widths; the new makers.
  [Eras](eras.md)
- The workstation boards leaving the PC, slot widths, linked graphics cards, SPARC, the Itanic, ARM beyond Quince,
  and the Exa's processors, memory, graphics and boards. [Hardware](hardware.md)
- Every part designed and not in the code yet. [New parts](new-parts.md)
- The Exa's ores and materials, its benches and machines (the Hybrid Bonder, the Fibre Draw Tower), titanium by the
  Kroll process, the Hyperscale Datacenter, the Networked Village and the new finds. [Survival](survival.md)
- The recipes of every new thing. [Recipes](recipes.md)
- Disks' real speeds, the Exa's disks and the computational drives. [Storage devices](storage-devices.md)
- The notebooks' batteries, chargers and docks. [Power](power.md)
- Immersion cooling and the Mainframe's Cooling Module. [Temperature](temperature.md)
- The Workstation Computer, the Floor Server, the notebooks, the nine Mainframes and their modules, and the network
  that disappears with its Mainframe. [Computers](computers.md)
- The AI Rack's units by era, the Exa's racks, CXL, the immersion tank, the Server Router, the supercomputer's uses,
  Slurry, the Seismic Survey Station and the Cluster Manager. [Servers and racks](servers-and-racks.md)
- The modems, the Exa's monitors, the holographic monitor, the augmented reality glasses, the docks and the
  Structure Projector's drawings. [Peripherals](peripherals.md)
- The phones raised a great deal. [Wireless](wireless.md)
- The Exa's data cables, no chunk quota by default, names, the call right and the new gateways. [The network](network.md)
- Addresses, names, ports, HTTP, the web, dial-up and the ICI card. [The Internet of the world](internet.md)
- Databases, the query in the log, item work's weight and OPTIMIZE. [Operations](operations.md),
  [Databases](databases.md)
- The Map, the Interactor and the task managers. [Interface](interface.md)
- The new houses, the professional programs, AutodeckCAD, workloads, the remote control, TeamPeeker, the Mirror and the
  new programs. [Programs](programs.md)
- Ports, Http, Blazar, Iql.Connect and phone apps. [Σ and Σ#](sigma.md)
- The new systems, Frames' two shells and missing pieces, Linux's. [Operating systems](operating-systems.md)
- The Quince's Workstation Computers, quinceOS 30 and its notebooks. [Quince](quince.md)
- The AI's balance, its formula, its software's names, the Exa's AI, AI Slop and J's Agents.
  [Artificial intelligence](ai.md)
- The Crypto Shop Terminal, OpenSouk, Ethera, the fees, the difficulty, the cold wallet. [Teracoin](teracoin.md)
- The QPU. [Quantum computing](quantum.md)
- The new advancements, the manuals, the formulas, the API, the settings and the series.
  [Advancements](advancements.md), [Manuals](manuals.md), [Formulas](formulas.md), [The API](api.md),
  [Implementation](implementation.md), [The series](series.md)
