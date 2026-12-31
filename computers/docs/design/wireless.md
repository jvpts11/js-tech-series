# Wireless

Wireless is an essential part of the mod, like the cables: it can't be turned off ([Overview](overview.md)). It starts
in the Legacy, when Wi-Fi arrives; the Vintage has no wireless.

## Access points

The **Wireless Access Point** (WAP) is a network device, linked by a data cable, that gives the
wireless network to the portable devices and to the computers with a Wi-Fi card around it. There is one per era, each
slower than the access cable of its era (estimates):

| Era | Standard | Reach (blocks) | Speed (items per tick) |
| --- | --- | ---: | ---: |
| Legacy | 802.11b/g | 24 | 4 |
| Transition | 802.11n | 32 | 16 |
| Standard | 802.11ac | 48 | 64 |
| Advanced | Wi-Fi 6 | 64 | 128 |
| Exa | Wi-Fi 8 | 80 | 256 |

An access point of any era draws no energy for now: it takes only its data line, and its power lamp is always lit.
Its draw comes back with the energy J's Industrial brings.

Several access points in the same area don't conflict: each device joins the nearest one, and an access point has no
limit of devices.

The Legacy's (a blue and black box with two antennas) and the Transition's (glossy black, three antennas) stand on a
desk and take their cables from behind, each line showing its socket where it meets the face ([Quince](quince.md)); the
Standard's (a white disc with a blue ring) and the Advanced's (a rounded square with a light bar) go on a ceiling or a
wall on their mounting plate, never on a floor, and take their cables through that face; their ring and their light
  bar are always lit. Only the data line comes in; there is no energy line, nor Power over Ethernet. The Network
Manager shows each as an ACCESS POINT node, and its tooltip gives its reach and its speed.

A fixed one's cables run inside the ceiling or the wall: a cable block there, its face under the access point closed by
a facade of the wall's block, holds it as a solid face does and leaves the lines linked through the facade; a bare
cable holds none. Placed on a floor, or where nothing holds it, it says why over the hotbar and names the desk ones
for a desk. The manual explains it ([Guide to Operations](manuals.md)).

## Wi-Fi cards

An expansion card per era (PCI in the Legacy, PCI Express x1 later) that joins a computer to the network through an
access point instead of a cable, at the speed of the older of the two, the card or the access point, as real Wi-Fi
does. The Legacy's has one antenna, the Transition's and the Standard's three, and the Advanced's two, with
Bluetooth on the same card; the antennas stand out of the computer's back. A card draws nothing of its own. Only
the small computers take one (the Personal Computer, the Crafting Computer, the Cluster Management Computer): the
Mainframe and the racks stay on the backbone, by cable ([The network](network.md)).

## Portable devices

The PDA, the Smartphone and the Tablet follow real history, each per era: the PDA in the Legacy and the Transition (the
Pocket PC with Wi-Fi), the Smartphone from the Transition on (2007) and the Tablet from the Standard on (2010). Each has
its own hardware (the system on a chip, the memory, the storage) of its era, shown in the item's window (a Legacy PDA:
400 MHz, 64 MB of memory, 64 MB of storage), and joins the network through an access point. Its chip is its
maker's die of its era (Hightide's, Quince's qA, Motoroller's MX, Sunsung's Exo; the qPad Pro the Quince Q1),
and its battery lithium-ion cells ([Recipes](recipes.md)).

| Device | Eras | Systems |
| --- | --- | --- |
| PDA | Legacy, Transition | **Frames Pocket**, Midsoft's, after the Pocket PC |
| Smartphone | Transition on | **qOS** on Quince's **qPhone** ([Quince](quince.md)); **Droidix**, open, on the Linux kernel, on the other makers' phones, after Android |
| Tablet | Standard on | qOS on Quince's **qPad**; Droidix on the other makers' tablets |

The twelve devices, each with its system as it was in its years:

| Device | Kind | Era | System |
| --- | --- | --- | --- |
| Hightide Pocket | PDA | Legacy | Frames Pocket of 2002 |
| Hightide Pocket Pro | PDA, with a 2 GB memory card | Transition | Frames Pocket of 2007 |
| qPhone | smartphone | Transition | qOS of 2007 |
| Motoroller Landmark | smartphone | Transition | Droidix of 2009 |
| qPhone 5 | smartphone | Standard | qOS of 2013 |
| Hightide Wave | smartphone | Standard | Droidix of 2014 |
| qPad Air | tablet | Standard | qOS of 2013 |
| Sunsung Nebula Tab | tablet | Standard | Droidix of 2014 |
| qPhone X | smartphone | Advanced | qOS of 2017 |
| Sunsung Nebula S10 | smartphone | Advanced | Droidix of 2019 |
| qPad Pro, with the Quince Q1 | tablet | Advanced | qOS of 2017 |
| Sunsung Nebula Tab S7 | tablet | Advanced | Droidix of 2019 |

The tablets wear the look of their family's phone of the same era.

- **The mobile system** is a real system, from the factory, with no installer: parodies of the real ones
  ([Operating systems](operating-systems.md)). **Apps** are entries of the mobile systems' own catalogue, served by the
  Mirror like an app store ([Programs](programs.md)). From the factory a device has the network (a simpler version of
  the Network Interactor, to request, deposit, see the stock and craft anywhere an access point reaches) and the
  alerts (below), a Clock, a Calculator, Notes and its family's browser ([The Internet of the world](internet.md)),
  and the smartphones and tablets the camera, the gallery and Maps, Droidix a file manager too; the Crypto Wallet
  ([Teracoin](teracoin.md)), the Messenger, prospecting, Soundfoundry and the Weather install from the store.
- Portable devices have no "tabs": they run their mobile system and its apps.
- **In play:** in the hand a device is held as the game holds an item, its screen lit; in use it rises to the middle
  of the view over the blurred world, its own face framing its screen. Its battery is the item's bar, always in
  view, with the percentage in its tooltip. It joins at the speed of the older of the two, the device or the access
  point, as a Wi-Fi card does.
- **The systems:** each shows the world's time and the date as Day N. A device starts with its maker's mark, then its
  system's start, then the lock screen, which slides or takes a tap on Unlock, and asks for a passcode or a pattern
  when its owner has set one (below). Alerts arrive in each system's own place (Frames Pocket's balloon and Today
  page, qOS's lock screen and Notification Center, Droidix's lock screen and shade) and as a badge on the app's
  icon.
- **The apps by era:** the Crypto Wallet from the Transition, the Messenger from the Standard (the account of the
  computers, its talks, people and rooms, pictures shown and files left for a computer), the camera, the gallery
  and Maps only on the smartphones and tablets, prospecting from the Standard. A photo is the view cut to 4:3, and the
  gallery keeps 60. The stores (the Frames Marketplace,
  the Quince Store and the Droidix Store) are served by the Mirror, and everything in them is free. The **Clock**
  counts the world's own time: alarms (twelve at most), which ring at their hour of the day, a timer, and a stopwatch
  with its laps. The **Weather** app shows the forecast an Earth-2 Weather Forecast gave the network
  ([Servers and racks](servers-and-racks.md)).
- **The network app** has three tabs, Stock, Device and Craft, in the Network Interactor's words. A request puts the
  items into the device's own storage, never straight into the inventory; the Device tab takes them to the inventory
  (Take) or back to the network (Return), and its Deposit lists the player's inventory row by row. A device holds what
  its storage holds over the item size of its era's disk, less its system ([Storage devices](storage-devices.md)): 4
  items on the Hightide Pocket, 8 on the Pocket Pro with its card, 112 on the qPhone 5, 480 on the Nebula S10, about a
  thousand on the qPad Pro.
- **Hardware:** the camera and GPS come from the factory on the smartphones and tablets of their era, as on the real
  ones. The **camera** takes a picture of what the player sees, without the HUD, at the resolution of the device's era
  (640 by 480 in the Transition, 1280 by 960 in the Standard, 4032 by 3024 in the Advanced): the game draws the view
  once more at that size, so a picture is sharper than the window it was taken from. It is kept as an image in its
  gallery, which sends it to a computer of the network as a PNG file, for Paint to open. The **GPS** gives the Maps
  app, drawn on J's Core's map with its markers and the reach of the access points. **Prospecting** is an app on the
  smartphones and tablets from the Standard on: it asks J's Core's world kit for the direction and the strength of the
  veins nearby, never their coordinates, and shows them as a compass and bars ([Survival](survival.md)). There is no
  extra reach: another access point, on its cable, is how wireless goes further.
- **The battery:** a portable runs on its battery, charged in the **Mobile Device Charging Dock** of its era on any
  energy; a charge lasts about two game days of use on a smartphone or a tablet and a day and a half on a PDA, and the
  docks charge at 5, 5, 10 and 15 W by era (estimates). The dock holds a device of its era by
  the device's own model (a cradle in the Legacy, a white base in the Transition, an aluminium stand in the Standard,
  a wireless stand in the Advanced), the dock's lamp lit. It has no window: a right click puts a device in, a device
  in it stays on and is used where it stands with an empty hand, still charging, and sneaking takes it out; on and
  idle, its lock screen shows how full it is, with a bolt while it charges. Its energy comes from behind.
- **Its screen in the world:** closing a device's screen does not lock it; it keeps the app last open and opens on it
  again, and its glass shows the same in either hand, in first and third person, in its dock and to the players near,
  until it is locked by the Lock button on a strip beside the held-up screen, by switching off, or by its auto-lock
  time running out with its screen closed: each system's own setting, qOS's Auto-Lock, Droidix's Screen timeout and
  Frames Pocket's Power. Held up, a device is lifted before the chest, a tablet in both hands.
- **A device's state** lives on the server, kept by the id the item carries. **Whoever loses the device loses what was
  on it:** when the item is destroyed (lava, fire, the void, despawning), the server erases its state and frees the
  room; and the state of a device that hasn't been in any inventory for 72 hours of the server running is erased too
  (`[wireless] lost_device_hours`), unless it was last in the inventory of a player who is away, whose inventory it is
  still in; a device holding a wallet is never erased, so its key is never lost.

With the portables comes the third family of systems and hardware, next to Frames and Linux: **Quince**, with its
computers, servers and Mainframe as well ([Quince](quince.md)).

## Notifications

The network sends **alerts** to the players' portable devices: an item below a threshold, an Operation that failed, a
degraded power supply ([Power](power.md)), a UPS running on battery, a network conflict, and what another mod's system
has to say ([The API](api.md)). Each player turns the six kinds on or off in the Alerts app, and watches the items they
choose, with a level for each, on their own device; a watched item warns once until it is back above its level. Alerts only reach a device on the network, within an access
point's reach. A rule for the whole network belongs to the automation. By default alerts only reach the device; a
setting of each player (`jscomputers-client.toml`, `notifications_on_hud`) shows them on the HUD too, as J's Core
notifications at the attention level, naming the device they came from. Who can see which alerts is decided with
security ([Security](security.md)).

Inside the desktops, the system's own notifications (the Action Center, the balloons) and the advancement toasts carry
on as they are.

## Cost

One index of access points per network, checked on a timer, never per player and per tick. Reach through space (the
Communication Satellites) belongs to J's Space ([The series](series.md)).

## Building from the network

A player carrying a portable joined to an access point builds from the network's storage: J's Core's building tools and
its Multiblock Builder take the blocks they place from the network, and give back what is left, as they take from the
player's inventory. Until security comes, a network lets anyone's portable take from it.

## The phones in depth

### Settings

Each family has its real settings, in its own place and its own words: the brightness (over half of it, it spends more
battery), dark mode on the systems of 2019, the size and the weight of the letters, the wallpaper, which may be a photo
of the gallery, sounds, the auto-lock, the low power mode, the battery each app has used, the storage each app takes
(and deleting it from there), notifications app by app, privacy with the permissions of the apps made by players, date
and time, what the device is, and erasing everything. Pressing the build number seven times turns the Developer options
on, as on a real Droidix.

A lock asks for a passcode of four digits, or six from 2017 on, or on Droidix a pattern over nine dots. The server
keeps only what the passcode proves, and checks each try itself; five wrong ones make it wait a minute before the next,
and only the player whose device it is may then ask to be let in without it. A device with items or coins in it
is not erased until they are taken out.

Its speaker is heard by whoever carries it: an alert, the alarm of its clock, the clicks of its keys and its camera,
at the volume it is set to, the alerts and the clicks each turned off apart.

### How they move

On **qOS** the icons fly in at the unlock, an app opens out of its icon and shrinks back into it, the home pages drag
and bounce at their ends, the control centre pulls over them, the app switcher fans the open apps' cards, a held icon
sets them all jiggling to be moved or deleted, and the ring closes as it charges. On **Droidix** every touch ripples,
the drawer slides up, the recents turn as a carousel, the shade brings the quick settings with their tiles, the maker's
start plays, and the device of 2019 fills with its wave as it charges. **Frames Pocket** barely moves: the busy wheel
turns and the stylus leaves its circle. The low power mode stills them.

### Video

The camera films what the player sees, at 60 frames a second while the game runs at 60 or more, at 30 from there to 30,
then 24, 15 and 10 as the game slows; the era caps it: none on the qPhone of 2007, 480p at 30 from 2009, 1080p at 30 in
2013 and 2014, 4K at 60, and slow motion, in the Advanced. A video is never sharper than the game's window. It is
written off the game's thread, on the player's own computer, in J's Core's own video format, and goes to the server in
the background at a rate the server caps, its thumbnail saying how far it has got. What sounded near the device is kept
with it as the sounds the game played, not as a recording, so whoever watches hears the same. The gallery plays it,
seeks in it, cuts it and likes it; sent to a computer it is an MP4 in Videos, which the Media Player plays. From the
Advanced on a device films its own screen as well. A server caps the size of a video
(`media.max_video_megabytes`, 128 by default).

### Apps made by players

A player writes an app in Σ# with the `Phone` library ([Σ and Σ#](sigma.md)): its pages, lists, buttons, fields,
switches, pictures and a free canvas for games, drawn on each telephone in its own system's look, and the location,
the veins around, the camera, the notifications and storage of its own. One Virtual Studio project makes the package of
each family, Droidix's `.apk`, qOS's `.qpa` and Frames Pocket's `.cab`; the telephone's emulator runs it in the studio's
window, and Run on device sends it to the player's own telephone over the Wi-Fi.

A network's **Mirror** publishes an app into the stores of its family's telephones, which list what players made, the
games apart, by how many devices installed them. Droidix also installs an `.apk` from its files once Developer options
allow it; qOS takes one only from its store or from Virtual Studio. An app asks for the camera, the location and the
notifications the first time it wants each, giving its own reason, and the settings take the leave back. It runs while
it is open, three at once on a device, within its processor and its memory, and what it does while closed is limited to
once in a while. Its icon is a drawing of twelve squares by twelve in the project's `app.manifest`. A device holds 24.

### Soundfoundry

The telephones play Soundfoundry: the network's Soundfoundry Server streams to them, and the songs a player keeps on the
telephone play without a network ([Sound](sound.md)).

### Their processors

The portables are ARM machines, as the real ones are: 32-bit ARM until the Transition and on the Droidix devices of
2014, ARM64 on the qPhone 5, the qPad Air and all that came after, each saying which on its About page and its tooltip
([Hardware](hardware.md)). An app's package carries both.

## To build

- **Who can see what**, by the network's roles, when security reaches the portables ([Security](security.md)).
