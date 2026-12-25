# Implementation

Performance, the settings and their keys, compatibility with other mods, and how state is saved.

## Performance

**Nothing in the mod may weigh on the server's TPS.** Work per tick is close to O(1); what is heavy (rebuilding the
index, planning a craft, compiling a program) runs off the tick, on a virtual thread (Java 21), and the result lands on
the main thread. The world is only touched on the main thread.

- **The network's index** ([Operations](operations.md)) is an in-memory map from every storage key to the places that
  hold it. The key has three kinds (item, fluid, chemical, [Storage](storage.md)) and tells apart items with different
  components. Every store counts its own changes, and a rebuild only reads again the ones that changed. A rebuild runs
  on a virtual thread and carries the number it was asked with: an older one that comes back late gives up instead of
  writing over a newer one. A change counter on the catalogue lets whoever watches the network (Σ#'s watches, programs)
  know with one comparison that nothing changed, and do nothing on a quiet network.
- **Disk waits:** every disk parks its own virtual thread for the length of its wait; several disks wait in parallel
  without touching the world off the main thread, and the transfer resumes on the main thread.
- **Dispatch:** J's Core's Operation dispatcher runs each Operation's work on a virtual thread per task; planning a
  craft and NextgreIQL's planner also run off the tick, on a snapshot of the stock.
- **Programs:** the credits per tick and the clock of each machine and of the server ([Σ and Σ#](sigma.md)) are what
  stop a program from weighing on the server.
- **Crafting:** the crafts per coprocessor slot come from 8 × 2^(N-1), with no table and no arithmetic per tick.

## Settings

Settings are declared once with J's Core, each with its range: a value outside its range is pulled back into it, with a
warning in the log, and a file with something wrong is written again in full. Every TOML file has a settings screen in
the mods menu ([Overview](overview.md)).

**`jstech-balance.toml`** (J's Core, server, in `config`, or in a world's `serverconfig` for that world alone):

```toml
[balance]
hdd_latency_ticks = 10
ssd_latency_ticks = 3
nvme_latency_ticks = 1
operation_waiting_timeout_ticks = 1200   # how long an Operation waits
operation_priority_aging_ticks = 600     # waiting per priority level
subframe_efficiency_factor = 0.6         # the share of capacity a Subframe lends
crafting_work_scale = 1.0                # how much work crafting is, times the eras' weights; 0 none
orphaned_operations_expiry_hours = 24    # 0 never
program_machine_micros = 1000            # a machine's clock per tick
program_server_micros = 8000             # the server's clock per tick

[media]
download_kilobytes_per_second = 1024
upload_kilobytes_per_second = 512
max_file_megabytes = 32
max_video_megabytes = 128
player_quota_megabytes = 512

[calendar]
days_per_season = 28

[world]
chunks_per_owner = 25
```

**`jscomputers-server.toml`** (J's Computers, server):

```toml
[boot]
show_boot_menu = true                    # stop at the boot manager

[install_by_hand]
gentoo_every_step = false
arch_every_step = false

[prompt]
list_commands = false                    # the listcmd command on every machine

[soundfoundry]
catalog = true                           # the server's music catalogue
ethernet_kilobytes_per_second = 512      # a song's speed over the network
hbw_kilobytes_per_second = 2048
hpc_kilobytes_per_second = 8192

[programs]
outside_components = false               # window components that reach outside the game (a web address)
```

**`jscomputers-client.toml`** (J's Computers, each player):

```toml
[client]
reduce_motion = false
desktop_cursors = true
outside_components = false
```

**`jstech-audio`** (J's Core, client, JSON): each player's volumes and audio.

**What isn't a setting.** The formulas' constants (the processor's 40, the 256 items per GB, the server bonus's 0.05,
the efficiencies) live in the code, not in the settings: changing them on one server would unbalance the whole
catalogue. Whoever wants a faster or slower network has the keys that exist (the disks' waits, the programs' clock, the
setting that turns the energy draw off). The keys of security come with it.
The lists of items (the 3D Printer's and the AI's) are in the server's settings, not in data packs; models in loot come
in through a loot function ([Artificial intelligence](ai.md)); the hardware's recipes follow J's Computers' easy chain,
and J's Industrial's with it installed ([Survival](survival.md)).

## Compatibility

| Mod | Dependency | What it does |
| --- | --- | --- |
| J's Core | required | the series' library |
| GeckoLib | required | the animated models (Mainframes, racks); to be replaced by a native format of J's Core |
| JEI | optional | item and part information |
| Mekanism | optional | chemicals as the third kind of data ([Storage](storage.md)) |
| CC: Tweaked | optional | the Network Gateway ([Peripherals](peripherals.md)) |
| FTB Teams | optional | owners and teams, through J's Core |

J's Core also has the bridges for EMI, Jade, Curios and Accessories. Every optional mod stays behind a guard isolated in
an adapter: without it, nothing in the mod names it.

J's Computers works with any mod without an integration of its own: the buses and the External Storage Bus use any
inventory, the Crafting Interface feeds any machine with slots and the usual capabilities, and chemicals come in through
the bridge. J's Core's Space Persistor makes Chicken Chunks unnecessary ([The network](network.md)). New specific
integrations are decided when there is a concrete reason, always behind a guard.

**Create**, behind a guard and isolated in an adapter like every optional mod:

- **On Create's contraptions** (lifts, bearings, trains), whose blocks leave the world: a computer rides running, as
  if it were not carried. J's Core carries every block of the series a contraption takes in its yard, standing where
  the contraption has it, so its system, programs and windows go on, a network aboard works through its own cables
  and power, a monitor aboard shows its screen, and its Wi-Fi reaches from where the contraption is; set down, each
  block comes down where Create lays its own, still running. Out of every player's reach, a train far away, it waits
  as in a chunk not loaded, and goes on as the contraption comes back. It refuses to be assembled while it does what
  it cannot lose (a copy, an install): the contraption doesn't assemble; Create says the block cannot be moved, and
  the computer's screens say why. The big machines (the Mainframe, the Server Rack, the Mining Computer, the WAN
  Gateway) ride whole and running: their parts keep their origin relative to themselves and turn with the
  contraption, as they do on J's Core's moving structures.
- **On Create Aeronautics' ships**, whose blocks stay real on Sable's sub-levels, the computers and the peripherals
  aboard keep working in flight.
- **To the ground** a ship talks by wireless: an Access Point aboard reaches one on the ground within its reach, and a
  data cable never crosses between them ([Wireless](wireless.md)).
- **Create's machines:** items and fluids already go through the buses. With J's Industrial installed, its industrial
  control cable reads a kinetic network for SELECT (its speed, stress and capacity, as the `create_kinetics` table) and
  an UPDATE sets a Rotation Speed Controller's target speed; clutches and gearshifts stay the Redstone Interface's.
- **Versions:** Create 6.0, Create Aeronautics and Sable are pinned at their stable versions, with GameTests on them;
  outside the tested range the integration turns itself off with a warning in the log, never a crash.

## Saving

- **World state** (J's Core's saved states, on 1.21.1's saved data, each with the version of its format): the network
  registry, the disks' volumes ([Storage devices](storage-devices.md)) and the chunks loaded per owner.
- **Block entities:** the installed hardware, the programs and the system state of every computer (the files, the open
  windows, the Σ# processes with their memory and threads), in NBT with the version of what was written. The Mainframe
  also keeps the Operations log and the Operations under way ([Operations](operations.md)). A Mirror Server's
  repositories are files on its computer's disk.
- **Items:** data components, never raw NBT. A disk carries its volume's id and a summary of its use; small media carry
  their contents.
- A save from an older version is read or refused with a message; breaking worlds between alpha versions is acceptable.
- The code is the source of what each block and item keeps: this design doesn't list the fields.

## The keys Carbon brought

**J's Computers' numbers are in its own file.** The disks' latency, the Subframe's share and the time programs may
spend are in `jscomputers-server.toml`'s `[balance]`, no longer in `jstech-balance.toml`; the Operations framework's
keys (how long an Operation waits, how it climbs in priority, how long a saved one may wait) stay in J's Core's file,
which every mod of the series reads. Beside the sections below, the server's file keeps `[power]`, `[boot]`,
`[install_by_hand]`, `[prompt]`, `[programs]`, `[printing]` and `[soundfoundry]`, each described with what it sets.

```toml
# jscomputers-server.toml
[update]
cost = "energy"                          # energy, xp, both, none (Operations)

[hardware]
psu_failures = true                      # power supply failure (Power)
psu_life_multiplier = 1.0

[item_loss]                              # items lost when the network fails (Power)
power_loss = true
network_split = true
network_conflict = true
corruption = true

[teracoin]                               # target_minutes, reward, halving, halving_blocks, floor_days,
                                         # rare_item_chance, rare_items, with their defaults (Teracoin)
[teracoin.printer]                       # prices: the list of what can be printed (Teracoin)

[ai]                                     # the AI's list: the items that can be generated and the tokens of each

[wireless]
lost_device_hours = 72                   # a portable out of every inventory this long is erased (Wireless)

[temperature]                            # ambient_base, biome_factor, nether_extra, restart_below_c (Temperature)

[survival]                               # J's Computers' own chain, the working ruins, the eras by distance
[villagers]                              # the Programmer, the IT Technician and the computer shop in villages
[structures.<building>]                  # each abandoned building: on or off, its spacing, its eras (Survival)

# jscomputers-client.toml
[client]
notifications_on_hud = false             # the network's alerts on the HUD too (Wireless)
```

## The later settings

- **The `[ai]` section** has the AI's list of the items that can be generated and the tokens of each
  ([Artificial intelligence](ai.md)), and its switch for AI Slop (off, failures give nothing).
- **No chunk-loading quota by default**: an off switch with the per owner and server numbers under it
  ([The network](network.md)).
- **Teracoin's difficulty settings** (the adjustment's switch and its fixed difficulty, the most one adjustment moves it,
  every how many blocks, the extra adjustment) and **Ethera's** (the Merge's block height) ([Teracoin](teracoin.md)).
- **The Networked Village's frequency** (about 1 in 10 villages) ([Survival](survival.md)).
- **Item work's numbers** (the disks' items a second and the index memory an item kind costs) ([Operations](operations.md)).
- **A changed default goes in the CHANGELOG with its key**: a configuration file written before keeps its old value, so
  a world made before a change keeps the old behaviour without knowing it; files are never migrated in silence.
- **Integration blocks register only when their mod is present**: a block that belongs to an integration (Create's,
  Mekanism's, ComputerCraft's) does not exist in a game without that mod.
