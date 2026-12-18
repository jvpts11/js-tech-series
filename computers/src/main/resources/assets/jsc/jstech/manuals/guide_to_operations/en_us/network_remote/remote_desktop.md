---
section: network_remote
order: 111
icon: jsc:personal_computer
---
# Remote desktop: using another computer's screen

A remote desktop shows another computer's desktop on your screen, and what you click and type goes to it. You reach a computer of your network, or of a network federated with yours, by its given name, its hostname, its full name or its address. The other computer must be running, show a desktop, and let you in.

## Letting others in

On Frames, System Properties has a Remote tab; on Frames XP and later, the Remote Desktop... button of the network settings opens it too. Tick Allow remote connections, and choose who may connect: anyone on your network, or only the players you list. The VNC box lets VNC viewers share the screen as well. Nothing changes until you press OK. A server lets others in from the start; a desktop or a notebook does not.

On the other systems the same settings are lines of `/etc/remote-desktop.conf`: `allow=yes`, `users=` and the players' names with commas between, and `vnc=yes`.

A computer of a federated network is reached through its gateway: the gateway must forward port 3389 for Remote Desktop, or 5900 for VNC, to it ([](jsc:ports_and_forwarding)).

## The viewers

Table: The programs that reach another screen

| Program | System | How it reaches |
| --- | --- | --- |
| Remote Desktop Connection | Frames, from the Legacy era | RDP |
| PC Elsewhere | Frames, installed | its own calls, over the network or the telephone |
| Connections | GNOME | VNC or RDP |
| KRDC | KDE | VNC or RDP, each in its own tab |
| VNC Viewer | UNIX, Solarix, PK-UX | VNC |
| Screen Sharing | Quince OS X and later | VNC, both of you at once |

> [!DEFINE] Remote Desktop Connection
> Frames' program that opens another computer's desktop over RDP, by its name or address.

> [!DEFINE] PC Elsewhere
> The program that calls a host waiting for calls, over the network or a modem, and shows its screen.

> [!DEFINE] Connections
> GNOME's program that opens another computer's screen over VNC or RDP.

> [!DEFINE] KRDC
> KDE's remote desktop client, a tab for each computer it reaches over VNC or RDP.

> [!DEFINE] VNC Viewer
> The UNIX viewer of another computer's screen over VNC, with its menu on F8.

> [!DEFINE] Screen Sharing
> Quince's program that shows another Quince's screen, used by both of you at once.

## Connecting with Remote Desktop Connection

1. Type the computer's name in the Computer field, or pick it from the list under it: your recent connections, the computers of your network, and those of the federated networks.
2. Press Show Options to set more. General keeps the computer and your user name. Display chooses whether the remote desktop fills the screen or shows in a window. Local Resources shares the clipboard both ways and your disk C, which the other computer sees as C on your computer. Experience says how good the picture will be.
3. Press Connect.

Full screen, a bar at the top names the computer, the line and its delay; fold it to a tab, or press its x to disconnect. In a window, closing the window disconnects. RDP locks the other computer's own monitor while you use it: whoever sits there sees who is connected, from where and since when, and Sign in there ends your session. VNC locks nothing: both screens show the same desktop.

The picture depends on the way between the two computers:

Table: The picture by the way

| Way | Picture |
| --- | --- |
| Fibre or high bandwidth cable, same network | full picture, 60 frames a second |
| Ethernet, same network | full picture, 30 frames a second |
| Federated, through the WAN | fewer colours, 15 frames a second |
| A telephone line, or many networks away | grey picture, 2 frames a second |

A session takes about 4% of a processor core on the computer it reaches.

## PC Elsewhere

PC Elsewhere reaches only a host that waits for calls: the program must be installed on it. Add the host with Add host..., by its name on the network, its address across the WAN, or its telephone number for a modem, and press Call. Over the telephone the picture is grey and slow.

## The others

Connections, KRDC, VNC Viewer and Screen Sharing take an address: type it, as `vnc://name` or `rdp://name` where both are offered, and press Connect. In VNC Viewer, F8 opens its menu: Full screen, the clipboard each way, Send ctrl-alt-del, Send F8 and Quit viewer.

## If something goes wrong

> [!PROBLEM] It says the computer does not let you connect.
> Its owner allows it in System Properties, Remote, or in /etc/remote-desktop.conf.

> [!PROBLEM] It says the computer answers nothing on the port.
> Its remote services are switched off. Turn them on in its services.

> [!PROBLEM] A computer of another network cannot be reached.
> Its gateway must forward port 3389, or 5900 for VNC, to it. Ask its owner.

> [!PROBLEM] It says the computer is in use remotely.
> Someone is connected to it over RDP. Wait, or sign in at its own monitor to end that session.

> [!PROBLEM] PC Elsewhere says the host is not waiting for calls.
> Install PC Elsewhere on the host first.

> [!SEE] jsc:remote_access, jsc:teampeeker, jsc:ports_and_forwarding, jsc:dial_up
