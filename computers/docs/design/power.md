# Power

Power supplies, energy, what happens when a power supply fails or the power goes, and the UPS.

## Power supplies

Every part draws watts: processors, expansion cards, memory modules and disks. A computer's draw is the sum of its
parts, and its power supply has to give at least that: if the parts ask for more than the supply's rating, the assembly
is refused and the computer doesn't start, with the message "PSU insufficient". A power supply has to be sized for the
hardware it feeds.

A power supply has a rating in watts and an efficiency. Power supplies of any era go in any computer: a power supply is
just power ([Eras](eras.md)). The mod has twelve, from the MF PowerBasic 200 to the MF ServerPSU 3000P, all in
[the catalogue](catalogue.md).

A power supply can be declared self-sizing (it never refuses, and its rating is only a label). None of the mod's own
power supplies is; the option is there for add-ons ([The API](api.md)).

## Shutting down

A computer that is shut down cleanly (its button, the system's `shutdown`) loses nothing:

- every Operation running on it is abandoned: what it held goes back where it came from (a craft's pool goes back to
  storage, for example), and it is logged as DISCARDED with whatever it had left;
- the locks those Operations held are released.

On a Mainframe, the network's index lives in memory: it is cleared when the Mainframe stops and rebuilt when it starts
(ANALYZE), before the persistent Operations resume. Unloading the chunk or leaving the world doesn't discard persistent
Operations: they are saved on the Mainframe and resume when it loads again, unless they outlive the time an orphaned
Operation is kept ([Operations](operations.md)).

## Energy

Computers draw **J's Energy**, J's Core's energy, which is measured in real units: a computer draws, in watts, what its
parts draw, through its power supply.

```
watts drawn from the grid = watts of the parts / efficiency of the power supply
```

- The power supply connects in J's Core's **low voltage class**, as a real one plugs into a socket. J's Industrial
  makes, carries and stores that energy, and so do the generators of other mods of the series, such as J's Space's,
  through J's Core's basic cable and battery; any other mod's FE reaches a computer through J's Core's converters, or
  directly when J's Core's setting accepts FE.
- J's Computers has no generator of its own: its computers, and the machines of its chain ([Survival](survival.md)),
  run on the energy other mods make.
- A server setting turns the draw off, so computers and machines run free for whoever plays with no energy source at
  all.
- The rule for starting compares the parts' watts with the supply's **rating** (real power supplies are rated by what
  they give out); the efficiency only weighs on what is drawn from the grid.
- Without energy a computer doesn't start; losing the energy while it runs is a power loss (below).

## Power supply failure

A power supply wears out and in the end fails. Failure is a consequence of the player's choices (a power supply too
small, a hot rack), not bad luck: whoever sizes power supplies well almost never sees it.

- **Wear** goes from 0 to 100%. It is kept on the item (it goes with the power supply from machine to machine) and only
  grows while the supply is on. How fast depends on the **load** (the parts' watts over the rating): up to 50%, the
  supply lives 8 times its base life; from 50 to 80%, 3 times; from 80 to 100%, its base life. In a rack over its
  thermal budget the life is halved ([Servers and racks](servers-and-racks.md)); with temperature, in block computers
  too ([Temperature](temperature.md)).
- **Base life**, at full load, by line (estimates; a game day is 20 real minutes):

  | Line | Base life | At 50% load or less |
  | --- | ---: | ---: |
  | PowerBasic | 60 game days | 480 |
  | PowerGold | 100 game days | 800 |
  | PowerPlat | 150 game days | 1,200 |
  | ServerPSU | 250 game days | 2,000 |

  Each power supply's life varies by ±20%, drawn once, the first time it is turned on: nobody knows the exact minute,
  and there is no roll per tick.
- **Warnings:** from 80% wear the power supply is **degraded**. The assembly window and the tooltip say so, the Device
  Manager marks it, the POST writes a warning at every boot, the Network Manager's log records it, and the supply starts
  a coil whine.
- **Failure:** at 100% the power supply **fails**. The computer shuts down suddenly, the way it does on a power loss
  (below), and doesn't start again ("PSU failure") until the supply is replaced. The item becomes "Failed" and can't be
  repaired. Crushed in the chain's Crusher it gives part of its metal back: iron dust from its case, copper from its
  windings and, now and then, aluminium and tin. A supply with two units gives twice as much.
- **Redundancy:** the MF ServerPSU 3000P (Redundant) has two units, each with its own wear, sharing the load. When one
  fails, the other takes the whole load without shutting anything down, and wears faster for it; the Device Manager and
  the window show "1 of 2 units failed". The server only shuts down with both failed. Redundancy protects against a
  power supply failing, not against the power going: for that there is the UPS.
- **Settings** (`jscomputers-server.toml`, `[hardware]`): `psu_failures = true` turns failures on or off (off, there is
  no wear and no warnings); `psu_life_multiplier = 1.0` (from 0.1 to 10) stretches or shortens every life.
- **Cost:** wear is worked out from the time on and the load when the machine changes state, or once a game minute;
  nothing per tick.

## Shutting down suddenly

A computer also shuts down **suddenly**: on a **power loss** (the energy source goes away, a generator runs out of fuel,
an energy cable breaks) or a **power supply failure**. The Operations running stop and their locks are released as on a
clean shutdown, but the items they were carrying (in the memory buffer, on their way to a disk or to an inventory) **are
lost**, and the log says how many and of what. Windows close and Σ# programs stop.

At the next boot, the system checks the partitions that were in use, each in its own way: ScanDisk on Frames 95,
chkdsk from Frames XP on, fsck on Linux, FreeBSD, OpenBSD and UNIX. MC-DOS checks nothing, as the real one
didn't: its CHKDSK is run by hand. How long depends on the file system: a long check
without a journal (FAT, exFAT, ext2, UFS), seconds with one (NTFS, ext3, ext4, XFS), none on copy-on-write (btrfs, ZFS)
([Storage devices](storage-devices.md)). It erases nothing. A clean shutdown skips the check.

## Items lost when the network fails

A player who lets the network fail pays for it. When the network goes down in the middle of work, the items in transit
are lost, in each situation the settings turn on:

- a power loss or a power supply failure (above);
- the network splitting in the middle of an Operation (a cable pulled between the Mainframe and a server, a router that
  disappears);
- a network conflict (two active Mainframes, [The network](network.md));
- storage corruption ([Storage](storage.md)).

There is one key per situation (`jscomputers-server.toml`, `[item_loss]`: `power_loss`, `network_split`,
`network_conflict`, `corruption`), all on by default. With a key off, that situation gives the items back like a clean
shutdown. What protects against the loss is what real life uses: the UPS, the redundant power supply and failover
between Mainframes ([Computers](computers.md)).

## The UPS

A UPS block per era, the MF PowerGuard, and the Rack UPS (1U) for a whole rack. The PowerGuard is a whole block, as
real tower UPSes are: the energy cable plugs into the inlet in the middle of its back or of either side, its outlets
are on top, and its front shows how full the battery is, in the way of its age: a needle on the Vintage's meter, a
column of lights on the Legacy's, a row of them on the Transition's, and glass with the percent on it from the Standard
on. The next light blinks while the battery charges.

- It stands against the computer it protects: the energy cable goes into the UPS, the computer draws from it through
  the face they share, and it charges its battery while energy flows. Whether FE reaches a computer directly stays J's
  Core's setting (above); no machine has a switch of its own.
- On a power loss, the machine keeps running from the battery, and the system shows it in its own way (the battery icon
  and "On battery" on Frames, a notification on Linux, a line on MC-DOS).
- At 10% battery, the system shuts itself down cleanly, as real UPS software does: no item is lost, and the next boot
  doesn't check the disk.
- The battery holds joules, J's Energy's unit; how long it lasts is the battery divided by the draw. Estimates:

  | UPS | Battery | Most it carries | Lasts |
  | --- | ---: | ---: | --- |
  | MF PowerGuard 300 (Vintage, Legacy) | 90 kJ | 300 W | 5 game minutes at 300 W |
  | MF PowerGuard 500 (Transition) | 240 kJ | 500 W | 8 minutes at 500 W |
  | MF PowerGuard 800 (Standard) | 480 kJ | 800 W | 10 minutes at 800 W |
  | MF PowerGuard 1500 (Advanced) | 1.35 MJ | 1,500 W | 15 minutes at 1,500 W |
  | MF PowerGuard 1500 Li (Exa), on lithium-ion | 2.7 MJ | 1,500 W | 30 minutes at 1,500 W |
  | Rack UPS | 2.7 MJ | 3 kW | 15 minutes at 3 kW |

- Every UPS Battery Expansion in the rack adds another 2.7 MJ, as real battery packs do; only the rack's room limits
  them ([Servers and racks](servers-and-racks.md)).
- An empty battery charges in 10 game minutes, and what it takes is drawn on top of the load.
- Above what it carries, the UPS goes into **bypass**, as a real one does: the computer runs straight from the line,
  unprotected.
- Its red "replace battery" lamp lights when the battery is near its end.
- Right-clicked, it opens a **window**, as the software of a real one shows: the battery, the way the power takes from
  the line through the UPS to the load, the load of the most it carries, how long the battery lasts at it, what comes
  in and what charges the battery, and every computer it protects with what each draws. The window is kept by the
  block, so everyone at it sees the same.
- Its **alarm** can be switched off there; its lamps and the systems' own notices go on.
- **Test battery** runs the load on the battery for five seconds with the line there to take it back, and says whether
  it passed. The computers are not told: no notice is shown and none shuts itself down. A battery that cannot carry
  the load fails, and the line takes the load back at once.
- A supply of the wrong voltage class reaching the UPS is its to take.
- **A computer protects itself as a real power supply does:** it connects in J's Core's low voltage class, and
  on a higher class it does not start; nothing of it burns.

## The notebooks' power

- **A notebook's battery** is a seat on every notebook, one battery item an era that fits every notebook of its era: its
  capacity is the notebook's, its wear its own, by cycles, as a power supply's. The item shows two bars, its wear and
  its charge. Its draw comes from the notebook's parts; its life rises by era, from an hour or two in the Vintage to
  fifteen and more in the Advanced, with the neural processor's efficiency ([Computers](computers.md)).
- **Its power mode** says how the notebook spends its battery: Saver works at 60% of its clock on 45% of its power,
  Balanced at its clock, Best at 110% on 130%, and hotter. It is chosen in the pane that opens from the battery beside
  the clock, in the settings or with `config powermode`, and it holds on the charger too. The pane also tells how full
  the battery is and how long it lasts at what is being spent.
- **The charger** is a brick on the desk, a power line's cable into its back and its cord, taken in hand, plugged into
  one notebook within three blocks, on a desk or a dock: nothing charges by being near. It runs an awake notebook and
  charges its battery, awake or asleep, and lets go of a notebook picked up or gone. One an era: 45, 72, 90, 65, 100
  and 140 W from the Vintage to the Exa.
- **A dock** charges the notebook and joins it to power, the network and external monitors at once
  ([Peripherals](peripherals.md)).

## To build

- **The bypass beep and a power supply's coil whine**, with the sound pass.

