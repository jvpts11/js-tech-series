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
| [Virtual machines](virtual-machines.md) | Hypervisors and guests, Solarix zones, Harborer's containers, Helmsman and Serviceward clusters. |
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
| [NixOS](nixos.md) | The system whose whole machine is one file: rebuilding, generations, installing it by hand. |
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

What is designed and waits to be built. Each item links to the page that describes it.

- Security: the directory, roles, ID cards, hardware security modules, the audit log, GRANT, REVOKE and AUTH, and later
  offensive security with its viruses, the IDS and the antivirus. [Security](security.md), [Operations](operations.md),
  [Storage](storage.md)
- Accounts and passwords, and the owners of files that come with them. [Operating systems](operating-systems.md),
  [Storage devices](storage-devices.md)
- Trust in the players' systems, with signatures, and who sees what on a portable, by role.
  [Systems written by players](player-systems.md), [Wireless](wireless.md)
- The player's generics, in version 4, and `System.Robots`. [Σ and Σ#](sigma.md)
- What a database still lacks: views, procedures and jobs of its own, what depends on a dropped table, subqueries in the
  item verbs, window functions, a federated engine from Σ#, near-data timing, encryption. [Databases](databases.md)
- Cards lent to an INFER by demand, the Exa's qServe and the bay drives' own draw.
  [Servers and racks](servers-and-racks.md)
- A graphics card's temperature. [Interface](interface.md)
- With J's Industrial: the supercomputer's simulated research data, the immersion tank's heat to its machines, liquid
  helium and SIMULATE on the QPU. [Servers and racks](servers-and-racks.md), [Temperature](temperature.md),
  [Quantum computing](quantum.md)
- Teracoin as J's Economy's currency, and its API. [Teracoin](teracoin.md), [The API](api.md)
- The cosmological simulator, with the Singularity's hardware. [The cosmological simulator](simulator.md)
- The bypass beep, the coil whine and Linux Mint's own sounds, with the sound pass. [Power](power.md),
  [Sound](sound.md)
