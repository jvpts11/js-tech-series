---
section: clusters
order: 64
---
# Datacenters

When you have many Server Racks, you group them into a datacenter. A Server Router does the grouping: it splits the racks into sections ([](jsc:server_router)).

Do you need one? Not to store items: racks joined straight to the backbone do that by themselves. You need one to share new items out among the servers of a group ([](jsc:load_balancing)), to give each group a name and watch how it is doing, and to install systems and programs on all of its servers from one desk ([](jsc:cluster_manager)).

A section is the racks that one output face of a Server Router reaches, without crossing back through the router. The face joining the router to the network is its uplink. It is always the router's front, the face toward you as you place it, which carries the IN tag. Up to five sections hang off one router, one for each other face.

> [!DEFINE] Uplink
> The face of a Server Router that joins it to the network.

> [!DEFINE] Datacenter section
> The Server Racks that one output face of a Server Router reaches.

```scene
{"balloons": [{"detail": "Each of its other faces leads to a section of racks.", "number": 1, "part": {"x": 16, "y": 0, "z": 16}, "text": "Server Router"}, {"detail": "The face that joins the router to the network.", "number": 2, "part": {"x": 16, "y": 0, "z": 17}, "text": "Uplink"}, {"number": 3, "part": {"x": 11, "y": 1, "z": 16}, "text": "A section of racks"}, {"number": 4, "part": {"x": 21, "y": 1, "z": 16}, "text": "A section of racks"}, {"number": 5, "part": {"x": 16, "y": 1, "z": 12}, "text": "A section of racks"}, {"number": 6, "part": {"x": 18, "y": 0, "z": 16}, "text": "Data cable"}, {"number": 7, "part": {"x": 16, "y": 0, "z": 18}, "text": "The network"}], "blocks": [{"state": "jsc:server_router[facing=south]", "x": 16, "y": 0, "z": 16}, {"data": "{Wires:[{cable:\"jsc:cx4_cable\"}],Links:[I;0,3084,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 16, "y": 0, "z": 17}, {"state": "jsc:standard_router", "x": 16, "y": 0, "z": 18}, {"data": "{Wires:[{cable:\"jsc:cx4_cable\"}],Links:[I;0,8240,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 15, "y": 0, "z": 16}, {"data": "{Wires:[{cable:\"jsc:cx4_cable\"}],Links:[I;0,48,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 14, "y": 0, "z": 16}, {"data": "{Wires:[{cable:\"jsc:cx4_cable\"}],Links:[I;0,4144,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 13, "y": 0, "z": 16}, {"data": "{Units:[B;1b,1b,1b,1b,1b,1b,12b,11b],DisplayEra:3,BayPowerOff:0,ServicePanelOff:0b}", "state": "jsc:server_rack[facing=west]", "x": 11, "y": 0, "z": 16}, {"state": "jsc:server_rack_part[facing=west,top=false,front=false,compute=false]", "x": 12, "y": 0, "z": 16}, {"state": "jsc:server_rack_part[facing=west,top=false,front=true,compute=false]", "x": 11, "y": 0, "z": 15}, {"state": "jsc:server_rack_part[facing=west,top=false,front=false,compute=false]", "x": 12, "y": 0, "z": 15}, {"state": "jsc:server_rack_part[facing=west,top=false,front=true,compute=false]", "x": 11, "y": 1, "z": 16}, {"state": "jsc:server_rack_part[facing=west,top=false,front=false,compute=false]", "x": 12, "y": 1, "z": 16}, {"state": "jsc:server_rack_part[facing=west,top=false,front=true,compute=false]", "x": 11, "y": 1, "z": 15}, {"state": "jsc:server_rack_part[facing=west,top=false,front=false,compute=false]", "x": 12, "y": 1, "z": 15}, {"state": "jsc:server_rack_part[facing=west,top=true,front=false,compute=false]", "x": 11, "y": 2, "z": 16}, {"state": "jsc:server_rack_part[facing=west,top=true,front=false,compute=false]", "x": 12, "y": 2, "z": 16}, {"state": "jsc:server_rack_part[facing=west,top=true,front=false,compute=false]", "x": 11, "y": 2, "z": 15}, {"state": "jsc:server_rack_part[facing=west,top=true,front=false,compute=false]", "x": 12, "y": 2, "z": 15}, {"data": "{Wires:[{cable:\"jsc:cx4_cable\"}],Links:[I;0,4144,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 17, "y": 0, "z": 16}, {"data": "{Wires:[{cable:\"jsc:cx4_cable\"}],Links:[I;0,48,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 18, "y": 0, "z": 16}, {"data": "{Wires:[{cable:\"jsc:cx4_cable\"}],Links:[I;0,8240,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 19, "y": 0, "z": 16}, {"data": "{Units:[B;1b,10b,0b,4b,0b,1b,12b,11b],DisplayEra:3,BayPowerOff:0,ServicePanelOff:0b}", "state": "jsc:server_rack[facing=east]", "x": 21, "y": 0, "z": 16}, {"state": "jsc:server_rack_part[facing=east,top=false,front=false,compute=false]", "x": 20, "y": 0, "z": 16}, {"state": "jsc:server_rack_part[facing=east,top=false,front=true,compute=false]", "x": 21, "y": 0, "z": 17}, {"state": "jsc:server_rack_part[facing=east,top=false,front=false,compute=false]", "x": 20, "y": 0, "z": 17}, {"state": "jsc:server_rack_part[facing=east,top=false,front=true,compute=false]", "x": 21, "y": 1, "z": 16}, {"state": "jsc:server_rack_part[facing=east,top=false,front=false,compute=false]", "x": 20, "y": 1, "z": 16}, {"state": "jsc:server_rack_part[facing=east,top=false,front=true,compute=false]", "x": 21, "y": 1, "z": 17}, {"state": "jsc:server_rack_part[facing=east,top=false,front=false,compute=false]", "x": 20, "y": 1, "z": 17}, {"state": "jsc:server_rack_part[facing=east,top=true,front=false,compute=false]", "x": 21, "y": 2, "z": 16}, {"state": "jsc:server_rack_part[facing=east,top=true,front=false,compute=false]", "x": 20, "y": 2, "z": 16}, {"state": "jsc:server_rack_part[facing=east,top=true,front=false,compute=false]", "x": 21, "y": 2, "z": 17}, {"state": "jsc:server_rack_part[facing=east,top=true,front=false,compute=false]", "x": 20, "y": 2, "z": 17}, {"data": "{Wires:[{cable:\"jsc:cx4_cable\"}],Links:[I;0,2060,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 16, "y": 0, "z": 15}, {"data": "{Wires:[{cable:\"jsc:cx4_cable\"}],Links:[I;0,1036,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 16, "y": 0, "z": 14}, {"data": "{Units:[B;1b,1b,1b,1b,1b,1b,12b,11b],DisplayEra:3,BayPowerOff:0,ServicePanelOff:0b}", "state": "jsc:server_rack[facing=north]", "x": 16, "y": 0, "z": 12}, {"state": "jsc:server_rack_part[facing=north,top=false,front=false,compute=false]", "x": 16, "y": 0, "z": 13}, {"state": "jsc:server_rack_part[facing=north,top=false,front=true,compute=false]", "x": 17, "y": 0, "z": 12}, {"state": "jsc:server_rack_part[facing=north,top=false,front=false,compute=false]", "x": 17, "y": 0, "z": 13}, {"state": "jsc:server_rack_part[facing=north,top=false,front=true,compute=false]", "x": 16, "y": 1, "z": 12}, {"state": "jsc:server_rack_part[facing=north,top=false,front=false,compute=false]", "x": 16, "y": 1, "z": 13}, {"state": "jsc:server_rack_part[facing=north,top=false,front=true,compute=false]", "x": 17, "y": 1, "z": 12}, {"state": "jsc:server_rack_part[facing=north,top=false,front=false,compute=false]", "x": 17, "y": 1, "z": 13}, {"state": "jsc:server_rack_part[facing=north,top=true,front=false,compute=false]", "x": 16, "y": 2, "z": 12}, {"state": "jsc:server_rack_part[facing=north,top=true,front=false,compute=false]", "x": 16, "y": 2, "z": 13}, {"state": "jsc:server_rack_part[facing=north,top=true,front=false,compute=false]", "x": 17, "y": 2, "z": 12}, {"state": "jsc:server_rack_part[facing=north,top=true,front=false,compute=false]", "x": 17, "y": 2, "z": 13}], "caption": "A datacenter: a Server Router with a section of racks behind each of three faces, and its uplink to the network on the fourth. Drag it to look at each section.", "height": 130, "view": {"zoom": 1.35}}
```

## Making one

1. Start from a network with its Mainframe running, and racks with servers in them ([](jsc:server_racks)).
2. Place a Server Router between the network and the racks, its front toward the network's cable, and join that face to the network.
3. Join the backs of the racks of one section to another of its faces, with one run of backbone cable that touches each of them.
4. Do the same with another face for each other section.
5. Open the router: it lists the sections. Rename the router there, and each section in the Cluster Manager.

The uplink never holds a section, and neither does a face whose cable leads back to the Mainframe: racks there stay on the network, and in no section. A Supercomputer Rack never joins a section: it belongs to its supercomputer ([](jsc:supercomputers)).

The label of a section shows its racks (R) and its servers (S). A section's default name is the router's name and the number on the tag of its face, DC1 to DC5, such as Router · DC2.

## How many racks

A Server Router has one budget for all its sections together, and its era sets it: 4 Server Racks for the Legacy's, 8 for the Transition's, 16 for the Standard's, 32 for the Advanced's and 64 for the Exa's, counted section by section. Racks past the budget are counted as unmanaged, and the router shows its rack count in red when it goes over. The Vintage has no Server Router: its racks join the backbone directly.

More faces do not add budget. To manage more racks, use a second Server Router, which has a budget of its own, or one of a newer era.

## If something goes wrong

> [!PROBLEM] The rack count shows in red.
> The router manages as many racks as its era allows. Use a second Server Router, or one of a newer era, for the others.

> [!PROBLEM] A section has racks that are unmanaged.
> Take racks off that router, or put some on a second Server Router ([](jsc:server_router)).

> [!PROBLEM] Racks on one face of the router form no section.
> That face is the router's front, its uplink, or its cable leads back to the Mainframe. Join those racks to another face, on a cable that does not reach the Mainframe.

> [!PROBLEM] A rack is missing from its section.
> Its back does not touch the section's cable, or the cable is fibre and the rack has no Fibre Optic Interface ([](jsc:rack_equipment)).

> [!SEE] jsc:server_router, jsc:load_balancing, jsc:cluster_manager
