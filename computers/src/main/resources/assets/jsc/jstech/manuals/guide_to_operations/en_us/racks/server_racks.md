---
section: racks
order: 54
icon: jsc:server_rack
shows: [jsc:server_rack]
covers_family: jsc:server_racks
---
# Server racks and servers

Your items have to live somewhere. In J's Computers they live on the disks of servers, and the servers live in racks.

> [!DEFINE] Server
> A computer built to sit in a Server Rack.

A Server Rack gives eight rack units of room. A machine's height is counted in those units: most servers take one, the bigger ones take two.

> [!DEFINE] Server Rack
> A cabinet, two blocks wide, three tall and two deep, that holds machines in rows.

> [!DEFINE] Rack unit (U)
> The height a machine takes in a rack, counted in units. Each cabinet has eight.

```scene
{"balloons": [{"detail": "Click the front of the rack with a server in your hand to mount it.", "number": 1, "part": {"box": [6, 9, 14, 16, 14, 16], "x": 15, "y": 2, "z": 16}, "text": "Server"}, {"detail": "It lets one monitor reach every machine in the rack.", "number": 2, "part": {"box": [6, 4, 14, 16, 8, 16], "x": 15, "y": 2, "z": 16}, "text": "KVM Switch"}, {"detail": "It takes two rack units, and its ten drive bays hold the disks.", "number": 3, "part": {"box": [6, 4, 14, 16, 13, 16], "x": 15, "y": 1, "z": 16}, "text": "Storage Server"}, {"detail": "This Standard one adds 1,500 W to the heat the rack can carry.", "number": 4, "part": {"box": [6, 8, 14, 16, 13, 16], "x": 15, "y": 0, "z": 16}, "text": "Cooling Unit"}, {"number": 5, "part": {"box": [6, 3, 14, 16, 7, 16], "x": 15, "y": 0, "z": 16}, "text": "Rack UPS"}], "blocks": [{"data": "{Units:[B;1b,10b,0b,4b,0b,1b,12b,11b],DisplayEra:3,BayPowerOff:0,ServicePanelOff:0b}", "state": "jsc:server_rack[facing=south]", "x": 16, "y": 0, "z": 16}, {"state": "jsc:server_rack_part[facing=south,top=false,front=false,compute=false]", "x": 16, "y": 0, "z": 15}, {"state": "jsc:server_rack_part[facing=south,top=false,front=true,compute=false]", "x": 15, "y": 0, "z": 16}, {"state": "jsc:server_rack_part[facing=south,top=false,front=false,compute=false]", "x": 15, "y": 0, "z": 15}, {"state": "jsc:server_rack_part[facing=south,top=false,front=true,compute=false]", "x": 16, "y": 1, "z": 16}, {"state": "jsc:server_rack_part[facing=south,top=false,front=false,compute=false]", "x": 16, "y": 1, "z": 15}, {"state": "jsc:server_rack_part[facing=south,top=false,front=true,compute=false]", "x": 15, "y": 1, "z": 16}, {"state": "jsc:server_rack_part[facing=south,top=false,front=false,compute=false]", "x": 15, "y": 1, "z": 15}, {"state": "jsc:server_rack_part[facing=south,top=true,front=false,compute=false]", "x": 16, "y": 2, "z": 16}, {"state": "jsc:server_rack_part[facing=south,top=true,front=false,compute=false]", "x": 16, "y": 2, "z": 15}, {"state": "jsc:server_rack_part[facing=south,top=true,front=false,compute=false]", "x": 15, "y": 2, "z": 16}, {"state": "jsc:server_rack_part[facing=south,top=true,front=false,compute=false]", "x": 15, "y": 2, "z": 15}], "caption": "A Server Rack with its rack units filled: a server, a KVM Switch, a Storage Server, another server, a Cooling Unit and a Rack UPS. Drag it to turn it.", "height": 130}
```

The Supercomputer Rack holds supercomputer nodes only, and comes in the Standard and the Advanced ([](jsc:supercomputers)).

> [!DEFINE] Supercomputer
> Many computers that work as one large machine, joined by high compute cable.

A rack seats servers of its own era or older. Each server has drive bays, which show at the front of the rack. The [server types](jsc:server_types) list how many a server has.

To mount a server by hand, hold it and click the front of the cabinet. It goes into the row under the crosshair, counted from the top. Aim elsewhere, and it takes the first row that fits, from the top down. A rack unit mounts the same way.

Click the cabinet with an empty hand to open the rack screen. On a Supercomputer Rack, sneak-click to take the livery panel off.

Each rack unit has a power switch for its bay, and a new rack switches every bay on. The switch of a bay is the power button of the machine in it. The machine still runs its self-test and stops at its boot menu.

The disks in the bays are the storage. A server item carries no disks of its own: its drives are the disks you put in its bays. Join the rack's back port to the backbone cable, which the rack takes up to its era ([](jsc:data_cables)). From the Standard on, the backbone is fibre, and the rack takes it only through a Fibre Optic Interface mounted in one of its rows ([](jsc:rack_equipment)).

## Placing a rack

You place a rack whole, from its one item. The block you place becomes the cabinet's bottom front corner on your right, its front facing you, and the cabinet grows one block to your left, one block away from you and two blocks up. When something stands in that room, nothing is placed, and particles mark the blocks in the way.

The rack draws energy for the machines in its switched-on bays, each through its own power supply, as a computer does ([](jsc:power_supplies)). A cable on any face of any of its blocks feeds it.

A monitor joins the rack as it joins a computer, by peripheral cable on any face ([](jsc:monitors)). With one computer in the rack, the monitor shows that one. With two or more, mount a KVM Switch and pick one on its channel bar ([](jsc:kvm_switch)).

## Building a server

A server is a whole computer in one item. Hold it and right-click the air to open its Server Assembly window, and fit its board, processors, memory, power supply and cards there, as in a computer's case ([](jsc:assembly_screen)). Its disks do not go there: they go in the rack's drive bays ([](jsc:rack_drive_bays)). Then mount it in the rack.

## The rack screen

The header shows how many of the rack's eight rack units are in use, then the rack's state. Each row holds one machine: you can put a server or a rack unit into a row on the screen, or take it out, as well as by hand. Click a machine's faceplate to read its card, and click the power button on a computer's faceplate to switch its bay on or off. The front slots of a computer's rows are its drive bays.

{{table}} shows the rack's state, in the header:

Table: The rack's state, in the header

| State | What it means |
| --- | --- |
| LINKED | The rack's back is on a network. |
| OFFLINE | The rack's back reaches no network. |
| THROTTLED | The rack is too hot, and its machines slow down. |
| ON BATTERY | The Rack UPS carries the rack. |
| BYPASS | The rack draws more than its Rack UPS carries, so the UPS protects nothing. |

Each computer's card shows its own state, one of these:

Table: The STATE of a computer, on its card

| State | What it means |
| --- | --- |
| INCOMPLETE | Its build is not a whole computer yet. |
| OFF | Its bay is switched off. |
| READY | Its bay is on, and the rack is on no network. |
| ONLINE | Its bay is on, and the rack is on a network. |
| THROTTLED | The rack is too hot, and the computer slows down. |

The card of a computer also gives the disk it boots from (BOOT), its system (SYSTEM), whether the rack is on the network (NETWORK), its array (RAID) and which machine your monitor shows (KVM). Hold the pointer over the rest of its faceplate for its summary.

## How to make it

The bench of each era assembles its own version ([](jsc:electronics_workbench)). Here is the recipe of each era, oldest first.

```recipes
type: jsc:vintage_electronics
making: jsc:vintage_server_rack
```

```recipes
type: jsc:legacy_electronics
making: jsc:legacy_server_rack
```

```recipes
type: jsc:transition_electronics
making: jsc:transition_server_rack
```

```recipes
type: jsc:standard_electronics
making: jsc:server_rack
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_server_rack
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_server_rack
```

## If something goes wrong

> [!PROBLEM] The fibre does not join the rack.
> Mount a Fibre Optic Interface in the rack: the Standard one for the Fibre Optic Cable, the Advanced one for the OM5 Fibre Cable too ([](jsc:rack_equipment)).

> [!PROBLEM] A server does not go in.
> It is from a newer era than the rack, or the rows it needs are taken or too small for it. Use a rack of its era or a newer one, or free those rows.

> [!PROBLEM] The message names another kind of rack, such as "This chassis belongs in a Server Rack".
> Put it in the rack the message names.

> [!PROBLEM] The message says "This chassis is of a later era than this rack".
> Put it in a rack of its own era or a later one.

> [!PROBLEM] Nothing is placed, and particles show where the rack would go.
> Something stands in the room the cabinet needs, two blocks wide, three tall and two deep. Clear the blocks the particles mark, or place it elsewhere.

> [!PROBLEM] The rack screen says OFFLINE, and a faceplate says "Rack cable not on a network".
> Run the backbone cable from the network to the back of the rack ([](jsc:data_cables)). From the Standard on, mount a Fibre Optic Interface first ([](jsc:rack_equipment)).

> [!PROBLEM] A computer's card says INCOMPLETE, and its faceplate says "Incomplete - needs a board + PSU".
> Take the server out, right-click the air with it, and fit at least a board and a power supply in its Server Assembly window ([](jsc:build_refusals)).

> [!PROBLEM] A bay does not switch on.
> The rack has no energy for its machine, the machine's power supply has failed, or the rack is still too hot from a trip. Bring energy to the rack, put in a new supply, or wait until it has cooled below 60 °C ([](jsc:rack_cooling_and_heat)).

> [!SEE] jsc:rack_drive_bays, jsc:data_cables
