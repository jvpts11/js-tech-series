---
section: racks
order: 62
icon: jsc:server_rack
---
# A server's remote access controller

A server's remote access controller lets you switch the server on and off, and see how it stands, from any computer of its network. Every server in a rack has one on its management port, and so has every Floor Server. There is nothing to install or to wire: it comes with the server, and answers even while the server is switched off, on the rack's standby power.

> [!DEFINE] Remote access controller
> A server's own small computer on its management port, which shows its state and turns it on and off even while the server is switched off.

## Opening it

1. Sit down at a computer of the same network, and open a web browser ([](jsc:browsers)).
2. Type the server's hostname with -mgmt after it, as `web01-mgmt`, and press [[Enter]]. The Addressing tab of the Network Manager lists the hostnames ([](jsc:network_manager)), and [Addresses and hostnames](jsc:addresses) tells how to give a server a name you will remember.

The page is the Dwell Remote Access Controller. It refreshes itself every two seconds.

## What the page shows

Overview has four facts, and the buttons under them.

Table: The four facts

| Fact | What it says |
| --- | --- |
| System | Whether the server is on and which system runs on it, is on with no system installed, is starting its power-on self-test, or is off. |
| Power | Whether it runs from the rack's power, or stands by. |
| Hardware | Its processors and their clock, its memory and its disks. |
| Health | Its fans. |

The buttons switch the server and show its screen.

Table: The controller's buttons

| Button | What it does |
| --- | --- |
| Power on | Switches the server on, as its bay's switch would, and opens the Virtual Console. |
| Power off | Switches it off. |
| Reset | Cuts its power and gives it back at once. |
| Virtual Console | Shows the server's screen: its power-on self-test, then the system it boots. |

The Virtual Console shows the firmware's lines (the processors, the memory, the disks and the management port), then the system starting. It is there to look at, not to type in: to work on the server use ssh, Remote Control or a monitor ([](jsc:remote_access)).

Down the side of the page, Overview and Virtual Console open. The other names, Power, Sensors, Logs and Firmware, are greyed and open nothing.

> [!CAUTION] Reset and Power off do not wait for the server's programs. Shut the system down from inside when you can.

## If something goes wrong

> [!PROBLEM] No server answers to that name on this network.
> Check the server's hostname, and that your computer is on the same network as the rack. A server that has never been switched on in that rack is on no network yet, so nothing answers for it.

> [!PROBLEM] The Virtual Console says "No signal: the server is off."
> Press Power on.

> [!PROBLEM] Power on does nothing.
> The rack has no energy for the server, its power supply has failed, or the rack is still too hot from a trip ([](jsc:server_racks)).

> [!SEE] jsc:server_racks, jsc:remote_access, jsc:browsers, jsc:firmware
