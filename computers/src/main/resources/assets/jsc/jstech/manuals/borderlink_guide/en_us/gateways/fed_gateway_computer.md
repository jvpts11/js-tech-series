---
section: fed_gateway_parts
order: 601
icon: jsc:wan_gateway
---
# The cabinet

A gateway is a computer like any other: it takes a board, processors, memory, a power supply and disks, and it runs a system. There is one for each era, from the Vintage to the Advanced, each taking an MTX board of its own era, as a Mainframe does.

```scene
{"balloons": [{"detail": "One for each WAN Interface Card, its line's lamps down its front.", "number": 1, "part": {"box": [0, 6, 11, 13, 16, 13], "x": 18, "y": 0, "z": 16}, "text": "Line modules"}, {"detail": "Click it to switch the gateway on or off.", "number": 2, "part": {"box": [7, 3, 14, 9, 6, 16], "x": 16, "y": 0, "z": 16}, "text": "Power button"}, {"detail": "They show that it runs, that it is on a network, and when it has a fault.", "number": 3, "part": {"box": [0, 9, 14, 11, 11, 16], "x": 17, "y": 1, "z": 16}, "text": "Status lamps"}], "blocks": [{"data": "{VisualSystems:0,VisualFlags:15,Lines:37}", "state": "jsc:wan_gateway[facing=south,optical=false]", "x": 16, "y": 0, "z": 16}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 18, "y": 0, "z": 16}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 17, "y": 0, "z": 16}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 15, "y": 0, "z": 16}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=1]", "x": 18, "y": 0, "z": 15}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=2]", "x": 17, "y": 0, "z": 15}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=3]", "x": 16, "y": 0, "z": 15}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=4]", "x": 15, "y": 0, "z": 15}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 18, "y": 1, "z": 16}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 17, "y": 1, "z": 16}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 16, "y": 1, "z": 16}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 15, "y": 1, "z": 16}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 18, "y": 1, "z": 15}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 17, "y": 1, "z": 15}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 16, "y": 1, "z": 15}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 15, "y": 1, "z": 15}], "caption": "A Standard WAN Gateway Computer, running, with three WAN Interface Cards: two lines up and one down. Drag it to turn it.", "height": 130}
```

It is a cabinet four blocks wide, two tall and two deep. Place it on the bottom front row, second from the left as you face it; if the whole space is clear, the cabinet forms, and if not, particles outline the blocked spaces. It joins the network it stands on through the backbone, on any face, as a Mainframe does, and every block of it takes energy from any cable that carries energy.

> [!DEFINE] WAN Interface Card
> The card that works one port of a WAN Gateway Computer, for the long-distance line of its era and the older ones.

It holds up to six expansion cards, up to four of them WAN Interface Cards. A monitor on a peripheral cable, or standing right against it, is where you run BorderLink ([](jsc:fed_borderlink_window)).

> [!SEE] jsc:fed_wan_lines, jsc:wan_gateways
