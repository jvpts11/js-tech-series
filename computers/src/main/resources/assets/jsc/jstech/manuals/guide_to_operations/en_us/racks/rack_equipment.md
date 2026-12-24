---
section: racks
order: 58
icon: jsc:kvm_switch
covers_family: jsc:rack_equipment
---
# Rack equipment

Not everything in a rack computes. Some units serve the rack: they bring it the fibre, cool it, keep it running through an outage, or let one monitor reach every machine in it. Each takes rack units, as a server does, so a rack's eight units are shared between the machines and what serves them.

{{table}} shows the rack units that are not computers.

Table: Rack units that are not computers

| Unit | Takes | What it does |
| --- | --- | --- |
| KVM Switch | 1 U | Lets one monitor reach every machine in the rack |
| Rack UPS | 1 U | Carries the rack on its battery when the power goes: 2.7 MJ, up to 3 kW |
| UPS Battery Expansion | 1 U | Adds 2.7 MJ to the Rack UPS's battery; they stack |
| Cooling Unit | 1 U | Adds to the heat budget, more in each newer era |
| Vent Panel | 1 U | Adds 500 W to the heat budget, in a rack of any era |
| Fibre Optic Interface | 1 U | Lets the rack's back take the Fibre Optic Cable |
| Advanced Fibre Optic Interface | 1 U | Lets the rack's back take the Fibre Optic Cable and the OM5 Fibre Cable |
| Exa 800G Fibre Optic Interface | 1 U | Lets an Exa rack's back take every fibre up to the CPO Fibre Cable |
| PDU | 1 U | Measures each bay's draw, and lets IQL and jobs switch the bays |
| Drive Shelf | 2 U | Ten more drive bays for the server right above it |
| Tape Library | 2 U | Ten tapes of its era, where the Backup Service keeps its backups |
| CXL Switch, CXL Memory Pool, Accelerator Pool | 1 U, 2 U, 2 U | Memory and cards lent to the rack's servers, in the Exa's racks ([](jsc:cxl)) |

## Mounting them

You mount each of them as you mount a server: hold it and click the front of the rack, or put it in a row on the rack screen ([](jsc:server_racks)). Click a unit's faceplate there to read its card.

A rack seats the units of its own era and of the earlier ones, as it does servers: a Vintage KVM Switch goes in a Standard rack, a Standard one never in a Vintage rack. The KVM Switch, the Rack UPS and its battery expansion, the Cooling Unit, the PDU and the Tape Library come in every era. The Vent Panel is one for all of them, and takes the colour of the rack it is in. The Drive Shelf is of the Standard, so it needs a rack of the Standard or later.

The kind of rack counts too. A Supercomputer Rack takes them all but the Fibre Optic Interfaces, since the fibre never meets it. An AI Rack takes only the Vent Panel, the PDU, the CXL units and units of its own ([](jsc:ai_racks)). The immersion tank takes none.

## A monitor for the whole rack

The KVM Switch (keyboard, video, mouse) lets one monitor reach every machine in the rack, so you do not need a screen for each. A rack with two or more computers needs one to choose between them ([](jsc:kvm_switch)).

## Cooling

The Cooling Unit raises the heat the rack can carry, a newer era's more than an older one's, up to 4,000 W for the Exa's. The Vent Panel is a perforated blank that adds 500 W. When the machines slow down, one of these is what you need ([](jsc:rack_cooling_and_heat)).

## The fibre

From the Standard on, the backbone is fibre, and a rack takes it only through a Fibre Optic Interface. The Standard one takes the Fibre Optic Cable. The Advanced one, which only an Advanced or an Exa rack seats, takes the OM5 Fibre Cable as well. One in any row of the rack is enough, and the servers in it need no network card ([](jsc:data_cables)). The copper backbone of the earlier eras needs no interface at all.

## Power

The Rack UPS (uninterruptible power supply) carries the whole rack when the power goes: every one mounted holds 2.7 MJ and carries 3 kW, and every UPS Battery Expansion adds 2.7 MJ more, as many as the rack has room for. While the line brings enough, it charges on top of what the machines draw. On the battery, the rack's screen says ON BATTERY, each server's system says so, and at 10% they shut themselves down cleanly. Above what it carries the UPS is in bypass and protects nothing.

The Rack UPS's card gives its state, its charge, what it holds, the load, how long it lasts at that load, and that it shuts the servers down at 10%. One of 2.7 MJ carries 1,500 W for almost half an hour. A UPS Battery Expansion adds only to a Rack UPS in the same rack: without one it holds nothing, and its card says none under UPS.

The PDU (power distribution unit) measures what each bay draws, and its card lists it. The Exa's is the Exa Power Shelf. It lays the bays' power open to the network: QUERY power lists every server of a rack with a PDU, with its watts and whether it is on, and UPDATE power SET on = no WHERE server = 'VAULT-01' switches it off, from a prompt or from a job ([](jsc:iql_jobs)).

## More room for disks and tapes

A Drive Shelf adds its ten bays to the server mounted right above it: their drives join the server's storage and its array. A shelf with no server right above it does nothing.

A Tape Library holds ten tapes of its own era, and a drive that winds them: cold storage for the network's backups, huge and slow ([](jsc:backups)). It serves the network of the servers in its rack. Its card lists the tapes, what they hold and what the drive is doing: idle, winding, reading or writing.

A server's storage cards go in its expansion slots, not in the rack ([](jsc:raid_arrays)).

## How to make it

The bench of each era assembles its own units ([](jsc:electronics_workbench)). Here are the Standard's, as an example of each kind. The other eras' are made in the same way, out of parts of their own. The Vent Panel is made at a crafting table.

```recipes
type: jsc:standard_electronics
making: jsc:rack_ups
```

```recipes
type: jsc:standard_electronics
making: jsc:ups_battery_expansion
```

```recipes
type: jsc:standard_electronics
making: jsc:cooling_unit
```

```recipes
type: jsc:standard_electronics
making: jsc:fibre_optic_interface
```

```recipes
type: jsc:standard_electronics
making: jsc:pdu
```

```recipes
type: jsc:standard_electronics
making: jsc:drive_shelf
```

```recipes
type: jsc:standard_electronics
making: jsc:tape_library
```

```recipes
type: minecraft:crafting
making: jsc:vent_panel
```

## If something goes wrong

> [!PROBLEM] A rack with several computers has no way to pick one on the monitor.
> Mount a KVM Switch in the rack. It takes one rack unit.

> [!PROBLEM] A unit does not go in: "This unit belongs in a newer rack, or in another kind of rack".
> The unit is of a newer era than the rack, or the rack is of a kind that does not take it. Use a unit of the rack's own era or an older one.

> [!PROBLEM] The OM5 Fibre Cable does not join the rack.
> The rack holds the Standard Fibre Optic Interface, which takes only the Fibre Optic Cable. Mount the Advanced one, in an Advanced or an Exa rack.

> [!PROBLEM] The drives in a Drive Shelf do not show on any server.
> The shelf extends only the server right above it. Mount it in the row under the server.

> [!PROBLEM] The servers shut themselves down while the power was out.
> The Rack UPS's battery fell to 10%. Add UPS Battery Expansions to last longer.

> [!PROBLEM] The rack says BYPASS.
> Its machines draw more than the Rack UPS carries. Mount a second Rack UPS, which carries 3 kW more.

> [!PROBLEM] A UPS Battery Expansion's card says none under UPS.
> It adds only to a Rack UPS. Mount a Rack UPS in the same rack.

> [!PROBLEM] UPDATE power answers "no bay of a rack with a PDU on this network is so".
> The rack needs a PDU, and the server has to be on the network. Check the server's name too.

> [!PROBLEM] A tape does not go into the Tape Library.
> The library takes only the tapes of its own era: the Tape Reel in the Vintage's, the DLT in the Legacy's, the LTO-3 in the Transition's, the LTO-6 in the Standard's, the LTO-9 in the Advanced's and the LTO-10 in the Exa's.

> [!SEE] jsc:server_racks, jsc:rack_cooling_and_heat, jsc:upses, jsc:cxl
