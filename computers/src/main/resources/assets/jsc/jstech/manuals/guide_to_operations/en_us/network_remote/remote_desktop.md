---
section: network_remote
order: 111
icon: jsc:personal_computer
---
# Remote desktop: using another computer's screen

A remote desktop shows another computer's desktop on your screen, and what you click and type goes to it. Use it to work on a computer far away as if you sat at it. You reach a computer of your network, or of a network federated with yours, by its given name, its hostname, its full name or its address.

Three things have to be true of the other computer: it is on, it shows a desktop, and it lets you in. A system with no desktop, such as MC-DOS or MC-NET, is reached with ssh instead ([](jsc:remote_access)).

## Letting others in

From Frames XP on, System Properties has a Remote tab; the Remote Desktop... button on the Network page of Settings opens it too. Tick Allow remote connections to this computer, and choose who may connect: anyone on your network, or only the players you list. The VNC box lets VNC viewers share the screen as well. Nothing changes until you press OK. A Personal Computer or a notebook lets nobody in until you tick it; a server, a Mainframe and the other computers let others in from the start.

On the other systems the same settings are lines of `/etc/remote-desktop.conf`: `allow=yes`, `users=` and the players' names with commas between, and `vnc=yes`. Frames 95 has no Remote tab: use PC Elsewhere there, below.

A computer of a federated network is reached through its gateway, which must let your network call it. Unless both computers have an IPv6 address, it must also forward a port to the computer: port 3389 for Remote Desktop, port 5900 for VNC, or port 5631 for PC Elsewhere ([](jsc:ports_and_forwarding)).

## The viewers

Each system has its own program for this, already installed. Only PC Elsewhere is bought or found: Semantic's program comes on a CD, in the abandoned buildings of the Legacy era ([](jsc:abandoned_buildings)) or from a Programmer ([](jsc:computer_villagers)).

Table: The programs that reach another screen

| Program | System | How it reaches |
| --- | --- | --- |
| Remote Desktop Connection | Frames XP and later | RDP |
| PC Elsewhere | Frames, installed | its own calls, over the network or the telephone |
| Connections | GNOME | VNC or RDP |
| KRDC | KDE | VNC or RDP |
| VNC Viewer | UNIX, Solarix, PK-UX | VNC |
| Screen Sharing | Quince OS X and later | VNC, both of you at once |

The two ways differ in who sees what. RDP takes the other computer over and locks its own monitor while you use it: whoever sits there sees who is connected, from where and since when, and Sign in there ends your session. VNC locks nothing: both screens show the same desktop, and both of you can use it.

> [!DEFINE] Remote Desktop Connection
> Frames' program that opens another computer's desktop over RDP, by its name or address.

> [!DEFINE] PC Elsewhere
> The program that calls a host waiting for calls, over the network or a modem, and shows its screen.

> [!DEFINE] Connections
> GNOME's program that opens another computer's screen over VNC or RDP.

> [!DEFINE] KRDC
> KDE's program that opens another computer's screen over VNC or RDP.

> [!DEFINE] VNC Viewer
> The UNIX viewer of another computer's screen over VNC, with its menu on F8.

> [!DEFINE] Screen Sharing
> Quince's program that shows another Quince's screen, used by both of you at once.

## Connecting with Remote Desktop Connection

1. Type the computer's name in the Computer field, or pick it from the list under it: your recent connections, the computers of your network, and those of the federated networks.
2. Press Show Options to set more. General keeps the computer and your user name. Display chooses whether the remote desktop fills the screen or shows in a window. Local Resources shares the clipboard both ways and your disk C, which the other computer sees as C on your computer. Experience lists the picture each kind of line gives.
3. Press Connect. The other computer's desktop comes up, and you are in.

Full screen, a bar at the top names the computer, the line and its delay; fold it to a tab, or press its x to disconnect. In a window, closing the window disconnects.

The picture depends on the worst line between the two computers:

Table: The picture by the way

| Way | Picture |
| --- | --- |
| Fibre or a high compute cable, same network | full picture, 60 frames a second |
| Ethernet, same network | full picture, 30 frames a second |
| Federated, through the WAN | fewer colours, 15 frames a second |
| A telephone line | grey picture, 2 frames a second |

A session is a process on the computer it reaches, and takes about 4% of one processor core there. End it in that computer's task manager, and the session ends.

## PC Elsewhere

PC Elsewhere reaches only a host that waits for calls, and a computer waits for calls when PC Elsewhere is installed on it. So install it on both. The list shows the computers you can call, each with the way to it: LAN for your network, WAN for a federated one. Pick one and press Call, or press Add host... and type a name.

Over the telephone, type the number of the other modem and press Call: that dials it ([](jsc:dial_up)). Once the call is up, press Call again to reach the computer whose modem answered, if its Dial-Up Server takes calls. While the call lasts, the computers of that network stand in the list as Modem and the number you dialled. The picture over a telephone line is poor and slow.

## The others

Connections, KRDC, VNC Viewer and Screen Sharing take an address: type it, as `vnc://name` or `rdp://name` where both are offered, and press Connect. KRDC also has a button beside the address that changes between the two. In VNC Viewer, F8 opens its menu: Full screen, the clipboard each way, Send ctrl-alt-del, Send F8 and Quit viewer.

## If something goes wrong

> [!PROBLEM] It says the computer does not let you connect.
> Its owner allows it in System Properties, Remote, or in /etc/remote-desktop.conf. For VNC, the VNC box has to be ticked too.

> [!PROBLEM] It says the computer answers nothing on the port.
> Its remote services are switched off. Type config remote on at its prompt ([](jsc:remote_access)).

> [!PROBLEM] It says the computer shows no desktop to reach.
> It has no system yet, or its system has no desktop. A desktop installed a moment ago comes up only when the computer restarts. Until then, reach it with ssh ([](jsc:remote_access)).

> [!PROBLEM] A computer of another network cannot be reached.
> Its gateway must let your network call, and forward port 3389, port 5900 for VNC or port 5631 for PC Elsewhere to it. Ask its owner.

> [!PROBLEM] It says the computer is in use remotely.
> Someone is connected to it over RDP. Wait, or sign in at its own monitor to end that session.

> [!PROBLEM] It says the computer stands in another dimension.
> A screen reaches no further than its own dimension. If the computer is on your own network, ssh still reaches it.

> [!PROBLEM] PC Elsewhere says the host is not waiting for calls.
> Install PC Elsewhere on the host first.

> [!SEE] jsc:remote_access, jsc:teampeeker, jsc:ports_and_forwarding, jsc:dial_up
