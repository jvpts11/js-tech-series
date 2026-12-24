---
section: network_tools
order: 87
icon: jsc:monitor
---
# Remote Control

Remote Control takes over another machine of the network, and puts its screen on this monitor. It is the point-and-click twin of [ssh](jsc:remote_access), the secure shell. It matters most for a server in a rack, which has no screen of its own ([](jsc:server_racks)). It shows whatever the machine shows, its firmware included, so you can even install a system from here.

It is a program of Midsoft's, and not on a new desktop. Find its DVD in the abandoned buildings of the Standard era ([](jsc:abandoned_buildings)), buy it from a Programmer ([](jsc:computer_villagers)), or install it from the Mirror of the network, where it is called remotectl ([](jsc:programs)). It runs on Frames XP and later, and on the desktops of Linux, the BSDs, UNIX and Quince OS X.

## Taking over a machine

1. Open Remote Control on a computer of the network. The window lists the machines on this network, each by its name, with its full name, its address, its kind and its system under it, and whether it is up or off.
2. Click a machine that is up, and press Take over.

Taking over puts the machine's session on this monitor: its power-on self-test, its firmware, its terminal, or its full desktop ([](jsc:monitors)).

The monitor shows the machine you took over until you sit at the monitor again. Close the screen, use the monitor as you do to sit at your own computer, and it shows that computer once more: the remote session ends there.

{{table}} shows the parts of Remote Control.

Table: Parts of Remote Control

| Part | What it shows |
| --- | --- |
| Heading | Machines on this network. |
| Rows | The machine's name, address, kind and system, and whether it is up or off. |
| Button | Take over, or Select a machine when no row is chosen. |

A rack is one row, under the name of the server its monitor shows. When it holds two servers or more, the channel bar comes up first, and you pick the server there; for that the rack needs a KVM Switch ([](jsc:kvm_switch)). Crafting Computers and Cluster Management Computers are not listed: reach those with ssh or a [remote desktop](jsc:remote_desktop).

## If something goes wrong

> [!PROBLEM] A machine is listed as off.
> Switch the machine on before you can take it over.

> [!PROBLEM] The list says No other machine is reachable.
> Check that this computer is on the network whose machines you want to reach.

> [!PROBLEM] A machine of the network is not on the list.
> It refuses other computers. Type config remote on at that machine ([](jsc:remote_access)). A server may also stand behind its rack's row.

> [!PROBLEM] The Take over button does nothing.
> No row is chosen, or the machine you chose is off. Click the row of a machine that is up, then press Take over.

> [!PROBLEM] The window closes, and a message says the rack needs a KVM Switch.
> The rack holds more than one server, and the monitor cannot tell which you mean. Put a KVM Switch in it ([](jsc:kvm_switch)), or reach the server with ssh.

> [!PROBLEM] The monitor still shows the other machine.
> Its remote session lasts until you sit at the monitor again. Use the monitor, and it goes back to its own computer.

> [!SEE] jsc:mainframes, jsc:remote_access, jsc:monitors
