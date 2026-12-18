---
section: racks
order: 62
icon: jsc:server_rack
---
# A server's remote access controller

Every server in a rack has a controller of its own on its management port, which answers even while the server is switched off, on the rack's standby power. From any computer of the server's network, open a browser and type the server's name with -mgmt after it, as `web01-mgmt` ([](jsc:browsers)). The page is the Dwell Remote Access Controller.

> [!DEFINE] Remote access controller
> A server's own small computer on its management port, which shows its state and turns it on and off even while the server is switched off.

## What the page shows

Overview has four facts: the system, the power, the hardware and the health. The power says whether the server is on and what runs on it, is starting its power-on self-test, has no system installed, or is off. The hardware gives its processors, its memory and its disks.

Table: The controller's buttons

| Button | What it does |
| --- | --- |
| Power on | Switches the server on, as its bay's switch would. |
| Power off | Switches it off. |
| Reset | Switches it off and on again. |
| Virtual Console | Shows the server's screen: its power-on self-test, then the system it boots. |

The Virtual Console shows the firmware's lines (the processors, the memory, the disks, the management port and the keys for Setup, the boot menu and the network boot), then the system starting. With the server off it says No signal. The page refreshes itself every two seconds.

## If something goes wrong

> [!PROBLEM] No server answers to that name on this network.
> Check the server's name in the rack's screen, and that your computer is on the same network as the rack.

> [!PROBLEM] The Virtual Console says No signal.
> The server is off. Press Power on.

> [!SEE] jsc:server_racks, jsc:browsers, jsc:firmware
