---
section: network_basics
order: 100
icon: jsc:standard_access_point
shows: [jsc:standard_access_point]
covers_family: jsc:wireless
---
# Wi-Fi: access points and Wi-Fi cards

From the Legacy era on, a small computer can join the network with no cable of its own. You put a Wi-Fi card in it, and set a Wireless Access Point on the network within its reach. The access point gives the network it is cabled to to every computer with a card round it, and to your phones, PDAs and tablets ([](jsc:portables)).

> [!DEFINE] Wireless Access Point
> A network device that gives its network to the computers with a Wi-Fi card within its reach.

> [!DEFINE] Wi-Fi card
> An expansion card that joins a small computer to the network through an access point instead of a cable.

In short, you do this:

1. Set an access point near the computer, and run the access cable to it from a router of the network ([](jsc:routers)). Its two traffic lamps blink once it is on the network.
2. Put a Wi-Fi card in a free slot of the computer.
3. In the computer's system, open the list of Wi-Fi networks and pick yours by name.
4. Look at the network icon: it shows the signal in bars, and the computer is on the network.

```scene
{"balloons": [{"detail": "It stands on a desk; its cable comes in from behind.", "number": 1, "part": {"box": [2, 0, 3, 14, 4, 13], "x": 0, "y": 1, "z": 0}, "text": "The Legacy's"}, {"detail": "Glossy black, with three antennas.", "number": 2, "part": {"box": [2, 0, 3, 14, 4, 13], "x": 1, "y": 1, "z": 0}, "text": "The Transition's"}, {"detail": "It hangs from the ceiling on its plate.", "number": 3, "part": {"box": [3, 13, 3, 13, 16, 13], "x": 2, "y": 1, "z": 0}, "text": "The Standard's"}, {"detail": "It sits on a wall on its plate.", "number": 4, "part": {"box": [2, 2, 0, 14, 14, 3], "x": 3, "y": 1, "z": 1}, "text": "The Advanced's"}], "blocks": [{"state": "minecraft:spruce_planks", "x": 0, "y": 0, "z": 0}, {"state": "jsc:legacy_access_point[facing=south,mount=desk]", "x": 0, "y": 1, "z": 0}, {"state": "minecraft:spruce_planks", "x": 1, "y": 0, "z": 0}, {"state": "jsc:transition_access_point[facing=south,mount=desk]", "x": 1, "y": 1, "z": 0}, {"state": "minecraft:smooth_stone", "x": 2, "y": 2, "z": 0}, {"state": "jsc:standard_access_point[facing=south,mount=ceiling]", "x": 2, "y": 1, "z": 0}, {"state": "minecraft:smooth_stone", "x": 3, "y": 1, "z": 0}, {"state": "jsc:advanced_access_point[facing=south,mount=wall]", "x": 3, "y": 1, "z": 1}], "caption": "Four of the access points: the Legacy's and the Transition's on their desks, the Standard's under a ceiling and the Advanced's on a wall. Drag it to turn them.", "height": 120, "view": {"pitch": -12.0, "yaw": -20.0, "zoom": 1.6}}
```

{{table}} shows the access points.

Table: The access points

| Era | Standard | Reach | Speed |
| --- | --- | --- | --- |
| Legacy | 802.11b/g | 24 blocks | 4 items a tick |
| Transition | 802.11n | 32 blocks | 16 items a tick |
| Standard | 802.11ac | 48 blocks | 64 items a tick |
| Advanced | Wi-Fi 6 | 64 blocks | 128 items a tick |
| Exa | Wi-Fi 8 | 80 blocks | 256 items a tick |

The reach is measured in a straight line, and walls do not shorten it. Nor does the distance slow the link: the signal's bars fall as you walk away, but the speed stays the same up to the edge of the reach.

## Setting up an access point

An access point takes one line, the access cable of its era or an older one, and draws no energy. The cable comes in through one face. The Legacy's and the Transition's stand on a desk, facing you, and take their cables from behind. The Standard's, the Advanced's and the Exa's are fixed to a ceiling or a wall on their mounting plate, and take their cables through the face they are fixed to; take that block away and the access point comes off with it.

So a fixed access point's cables run inside the ceiling or the wall it is fixed to. Lay them in a cable block there: a cable block that brings the access point a line it takes holds it, bare or behind a facade of the wall's own block, which looks like the wall around it and leaves the cables linked through it ([](jscore:saw)).

Its lamps tell how it stands: the power lamp always lit, and the two traffic lamps blinking while it is on a network. Several access points in one place do not conflict: each computer joins the nearest one of a Wi-Fi it knows, and an access point takes any number of computers.

## The network's Wi-Fi

Every access point of a network carries the same Wi-Fi, which the Network Manager on the network's Mainframe sets in its Wireless tab: its name, a password, and whether it asks for that password ([](jsc:network_manager)). Untouched, it is open and named after the network, so anyone in reach joins it. The tab also lists every access point of the network, where it stands, its era, its reach, how many devices are on the network through it, and whether it is on.

A phone, a PDA or a tablet joins only a Wi-Fi you picked for it, as a real one does. Open its settings and its Wi-Fi page: it lists the networks in reach by name, the strongest first, with a lock on those that ask for a password. Tap one to join it, typing the password when it asks. From then on the device joins it by itself whenever it is in reach, until the network's password changes; its settings name the Wi-Fi it is on.

A computer with a Wi-Fi card does the same: it joins only a Wi-Fi you picked in its system. On a desktop you find the list where the real system kept it:

Table: Where each desktop lists the Wi-Fi

| Desktop | Where |
| --- | --- |
| Frames XP | The network icon of the taskbar opens the Wireless Network Connection window |
| Frames 7 | The network icon opens a list over the taskbar |
| Frames 10 and Frames 11 | The network icon opens a flyout |
| GNOME, KDE and Cinnamon | The network menu or applet of the panel |
| Quince OS X and quinceOS | The fan in the menu bar opens the AirPort menu, which the newer systems call Wi-Fi |
| Quince OS 9 | AirPort, in the fruit's menu |

Each asks the password where its system asked it. A box such as Connect automatically or Remember this network, left unticked, joins the network for this time only. Once the computer is on a Wi-Fi, its network icon shows the signal in bars.

At the prompt, the system's own tools do it: nmcli on Linux ([](jsc:wifi_commands)), the wireless tools and wpa_supplicant on the Legacy's Linux, ifconfig and the netif service on FreeBSD ([](jsc:freebsd_wifi)), and netsh on Frames from 7 on ([](jsc:wifi_verbs)). Frames 95, KDE 2, GNOME 1, CDE, MC-DOS and the Quince System had no Wi-Fi of their own, so a card in a computer running them stays unused.

## The cards

Each era has its Wi-Fi card: PCI on the Legacy, PCI Express later. It goes in a Personal Computer, a Crafting Computer or a Cluster Management Computer; the Mainframe and the racks stay on the backbone, by cable. The card draws nothing. A computer that has a cable keeps the cable for its link, card or no card.

Two kinds of computer need no card. Quince's all-in-ones, from the qRusset G3 on, have no slot for one: their logic board carries the Wi-Fi of its era, as the real ones did. A notebook comes with Wi-Fi of its own, from the Legacy on ([](jsc:notebooks)).

A link goes at the speed of the older of its two ends, as real Wi-Fi does: a Standard card through a Legacy access point goes at 4 items a tick. Copies of files and songs over the network go no faster than that. The Network Manager lists each access point as an ACCESS POINT node on its cable, and shows the computer's link as Wi-Fi; pick the computer in the Devices list to read which end sets its speed.

## How to make it

The bench of each era assembles its own version ([](jsc:electronics_workbench)). Here is the recipe of each era's access point, oldest first; its Wi-Fi card is made at the same bench.

```recipes
type: jsc:legacy_electronics
making: jsc:legacy_access_point
```

```recipes
type: jsc:transition_electronics
making: jsc:transition_access_point
```

```recipes
type: jsc:standard_electronics
making: jsc:standard_access_point
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_access_point
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_access_point
```

## If something goes wrong

> [!PROBLEM] A computer with a card does not join the network.
> It joins only a Wi-Fi you picked: click the network icon of its panel and pick the network. If it is in the list but does not join, move it within the access point's reach, or check that the access point has its cable: its traffic lamps blink.

> [!PROBLEM] The access point's traffic lamps do not blink.
> No network reaches it. Bring it the access cable of its era or an older one, through the face it takes it on, and follow that cable to a router ([](jsc:data_cables)).

> [!PROBLEM] A computer's panel shows no Wi-Fi list.
> Its system had no Wi-Fi of its own (Frames 95, KDE 2, GNOME 1, CDE, MC-DOS, the Quince System). Install a later one, or give the computer a cable.

> [!PROBLEM] A phone in reach of an access point is on no network.
> It joins only a Wi-Fi you picked for it: open its settings, then its Wi-Fi page, and tap the network. If it joined before and stopped, the network's password changed: pick it again and type the new one.

> [!PROBLEM] The Wi-Fi card does not go in the computer.
> It goes only in a Personal, Crafting or Cluster Management Computer, in a free slot of its kind: PCI for the Legacy's, PCI Express for the others.

> [!PROBLEM] A fixed access point will not go where you click.
> It says why over your hotbar. It goes under a ceiling or on a wall, never on a floor: for a desk, take the Legacy's or the Transition's. What it is fixed to must be a solid face, or a cable block that brings it a line it takes.

The Wireless Handbook goes through all of it in depth, with every system's list drawn as it shows it ([](jsc:wifi_handbook_overview)).

> [!SEE] jsc:routers, jsc:data_cables, jsc:network_manager
