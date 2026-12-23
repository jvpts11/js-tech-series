---
section: network_basics
order: 101
icon: jsc:qphone
covers_family: jsc:portables
---
# Portables: PDAs, smartphones and tablets

A portable is a computer you carry: a PDA in the Legacy and the Transition, a smartphone from the Transition on, a tablet from the Standard on. It joins the network of the nearest access point that reaches you, at the speed of the older of the two, as a computer with a Wi-Fi card does ([](jsc:wireless)). Use it to hold it up: its own face frames its screen, and you press its screen and its buttons with the mouse.

> [!DEFINE] Portable
> A PDA, a smartphone or a tablet: a computer you carry, with its own system from the factory.

> [!DEFINE] Mobile Device Charging Dock
> The dock of an era that holds one portable of its era and charges its battery.

{{table}} shows the portables.

Table: The portables

| Device | Era | System |
| --- | --- | --- |
| Hightide Pocket | Legacy | Frames Pocket |
| Hightide Pocket Pro | Transition | Frames Pocket |
| qPhone | Transition | qOS |
| Motoroller Landmark | Transition | Droidix |
| qPhone 5, qPad Air | Standard | qOS |
| Hightide Wave, Sunsung Nebula Tab | Standard | Droidix |
| qPhone X, qPad Pro | Advanced | qOS |
| Sunsung Nebula S10, Nebula Tab S7 | Advanced | Droidix |

## Its system

Each portable runs its system from the factory, in the look of its years: Frames Pocket on the PDAs, qOS on Quince's qPhones and qPads, Droidix on the others. Switched on, it shows its maker's mark, then its system starting, then its lock. You let the lock go with its slider, a swipe up, or the Unlock key, as your system has it, and with the passcode or the pattern if you set one ([](jsc:portable_settings)). Its screen shows the world's time and the day as Day N.

The network's alerts reach your portable and wait where its system keeps them: on Frames Pocket's Today and in a balloon, on the lock and in the Notification Center you pull down on qOS, on the lock and in the shade you pull down on Droidix; the Alerts icon counts the ones you have not seen, and each is heard at the volume the portable is set to.

Its apps come from its store, the Frames Marketplace, the Quince Store or the Droidix Store, which the network's Mirror serves; everything in it is free. The network app, the alerts, a clock, a calculator, notes, a browser and music come with every portable, and the camera, the gallery and Maps with the smartphones and the tablets; the Crypto Wallet installs from the Transition on, the Messenger and prospecting from the Standard on. The stores list the apps players made too ([](jsc:phone_apps_made)).

## Its apps

The network app is a smaller Network Interactor. Stock lists the network's items; pick one and Request puts it into your portable's own storage, never straight into your inventory. Device shows what that storage holds: Take brings it to your inventory, Return gives it back, and Deposit lists your inventory row by row. Craft makes what the network can make, plans it first if you like, and shows the jobs running. A portable holds what its storage holds over the item size of its era's disk, less its system: 4 items on the Hightide Pocket, 112 items on the Standard's qPhone, about a thousand items on the qPad Pro.

The Alerts app chooses which of the network's six kinds of alert reach your portable, and the items it watches, each with the level below which it tells you. Turn on Alerts on the HUD in your client settings to see them on your screen too.

{{table}} shows the six kinds of alert.

Table: The six kinds of alert

| Kind | What it tells you |
| --- | --- |
| Items below a level | An item you watch has fallen below the level you set for it. |
| Failed operations | An Operation on the network failed. |
| Degraded supply | The network's power supply is degraded. |
| UPS on battery | A UPS on the network is running on its battery. |
| Network conflicts | The network has a conflict. |
| Other systems | What a system of another mod on the network has to say, such as a reactor whose coolant is low. |

Each kind can be switched on or off. The app watches up to 12 items, each with its own level. A watched item is announced once when it falls below its level, and not again until it has come back up.

The camera takes a picture of what you see, without the HUD, at its era's resolution; the gallery keeps it in the portable's storage and sends it to a personal computer of the network as a PNG file in its pictures folder. Maps draws the land round you with the network's Mainframe, its access points and their reach; prospecting shows which way the veins near you lie and how strongly, never where. The Messenger talks to the network's own Messenger service. How to use each, and the gestures of qOS and Droidix, are in [](jsc:portable_apps).

While you carry a portable on a network, you build from that network's storage too: a building tool takes from it what your inventory lacks, and the Multiblock Builder takes from it when you choose Network storage as its source. The Builder's display then shows what the network holds of each block. A block that cannot stay goes back to the network, or to you when the network has no room. With no access point in reach, the network is no source.

## Its screen

Closing a portable's screen does not lock it: it keeps the app you had open, and opens on it again. Its glass shows the same wherever it is seen: in either of your hands, the second one too, in its dock, and to the players behind or beside you while you hold it up, your arm lifting it before your chest, a tablet in both hands. It locks when you press the Lock button on the strip beside its held-up screen, when it is switched off, or when its screen has been closed longer than its auto-lock time, counted by the server's clock; then it opens on its lock, which lets go onto the app you had open.

You set the auto-lock time in its system's settings, as a real one's: qOS's Auto-Lock, from 1 to 5 minutes or Never, a minute as it comes (30 seconds too from the qOS of 2017, which comes set to it); Droidix's Screen timeout, from 15 seconds to 30 minutes, 30 seconds as it comes; Frames Pocket's Power, from 1 to 5 minutes or Never, 3 minutes as it comes.

## Its battery

A portable runs on its battery while you carry it: about two game days on a smartphone or a tablet, a day and a half on a PDA. Its battery is the bar under its icon, and its tooltip says its share. Flat, it switches off and leaves the network.

A portable can be lost. If its item is destroyed, by lava, fire, the void or despawning, the server lets go of what was on it at once: its apps, its alerts, its storage and its pictures. A portable that lies out of every inventory and every dock is let go too, after the number of hours of the server running that the server's `lost_device_hours` setting in `[wireless]` sets. It is 72 hours unless the server changes it. A portable in your inventory or in a dock is never lost this way.

Stand it in the Mobile Device Charging Dock of its era with a right click; the dock has no window. A right click with an empty hand uses the portable where it stands, still charging, and a right click sneaking takes it out. The dock takes its energy from behind and charges the battery at its charger's watts, using only what it gives the battery, and its lamp is lit while it does. A portable switched on stays on in the dock, its lock showing how full it is with a bolt while it charges; one off shows its battery filling, and starts again out of the dock. The Advanced dock charges AR glasses too ([](jsc:ar_glasses)).

## If something goes wrong

> [!PROBLEM] Your portable says No access point in reach.
> Walk within an access point's reach, or set one on the network near you.

> [!PROBLEM] Its store installs nothing.
> The network needs a Mirror ([](jsc:mirror)); a portable off the network cannot reach it.

> [!PROBLEM] The dock will not take your portable.
> A dock holds a portable of its own era alone: use the dock of the portable's era.

> [!PROBLEM] A portable lost its apps and its pictures.
> Its item was destroyed, or it lay out of every inventory and dock longer than the server allows: what was on it is gone. Keep a portable in your inventory or in its dock, and ask the server's owner what `lost_device_hours` is set to.

> [!SEE] jsc:wireless, jsc:network_manager, jsc:portable_apps, jsc:portable_settings, jsc:portable_video, jsc:portable_settings, jsc:portable_video
