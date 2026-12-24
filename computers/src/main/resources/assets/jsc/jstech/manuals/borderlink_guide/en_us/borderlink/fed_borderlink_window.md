---
section: fed_program_parts
order: 603
---
# The BorderLink window

Nouvell BorderLink is the gateway's own service, with a version for each era; without it, the gateway's lines stay down. It installs on a WAN Gateway Computer only, on any system, as you install any program ([](jsc:programs)). On a Frames desktop it is a window. On MC-NET it fills the screen, with Ports, Log and Console down its rail.

```drawing jsc:desktop 97 BorderLink on a Standard gateway: a federation up, an extension up, a line down, and a port with no card.
{"system":"jsc:frames_xp","windows":[{"program":"jsc:borderlink","x":6,"y":6,"w":330,"h":200,"example":"ports"}],"zoom":1.5,"zoom_x":0,"zoom_y":0}
```

The window lists the four ports: the line in each, the gateway at the far end, what the line does (Extension or Federation) and whether it is UP or DOWN. Pick a port, and under the list you see what the far side may do here, whether the port relays for other networks, and whether it is on. Your changes reach the gateway when you press Apply or OK.

A line comes up when the gateways at both of its ends run BorderLink, both ports are on, and each card takes the line between them.

> [!PROBLEM] The install says it only installs on a WAN Gateway Computer.
> You are at another computer. Install it at the gateway's own monitor, or over Remote Control ([](jsc:remote_control)).

> [!SEE] jsc:fed_borderlink_command, jsc:fed_rights_table
