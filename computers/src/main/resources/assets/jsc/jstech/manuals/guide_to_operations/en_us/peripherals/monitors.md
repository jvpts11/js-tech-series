---
section: peripherals
order: 67
icon: jsc:monitor
shows: [jsc:monitor, jsc:touch_monitor]
covers_family: jsc:monitors
---
# Monitors

The monitor is the screen of a computer. Everything you do with its programs, you do at the monitor: the computer is the case, and the monitor is where you sit. A monitor is a peripheral, and you join it to its computer with a peripheral cable, or you place it right against the computer.

> [!DEFINE] Peripheral
> A device, such as a monitor, a drive or a printer, that a computer reaches through its own cable.

> [!DEFINE] Peripheral Cable
> The cable that joins a computer to its devices. It carries no network: the network has its own data cables.

For a picture you need three things: a computer that is switched on ([](jsc:turning_on)), a video output on it, from a graphics card or from a processor with built-in graphics ([](jsc:graphics_cards)), and the monitor joined to it.

When you place a monitor, its glass turns to face you, and the port for its cable sits in the middle of its back. Lay the peripheral cable against that back, or stand the monitor against any face of the computer. A Mainframe and a WAN Gateway Computer are the exception: you see them on a Console Module at their side ([](jsc:mainframe_modules)), and only Quince's, which take no modules, have a monitor put against them. A monitor takes no energy cable of its own. Once it finds its computer, the line over your hotbar names that computer, where it stands, and how many blocks of cable lie between them, or says that the monitor stands against it.

Thirteen monitors come in six eras. The Vintage has four: the Mono I with paper-white, the Mono II with green, the Amber, and the CGA with sixteen colours. The Legacy is the first full colour tube. The Transition, Standard, Advanced and Exa monitors are flat colour panels, and the Standard, the Advanced and the Exa also come as touch monitors. The Exa has one more, the Holographic Monitor, which projects its picture over its plinth. Beside these thirteen, Quince makes a display of its own for each era from the Legacy to the Advanced, which works as a monitor of its era ([](jsc:quince_computers)).

Table: The monitors

| Monitor | Era | Picture | Joins others |
| --- | --- | --- | --- |
| Mono I Monitor | Vintage | Paper-white, every system in white | No |
| Mono II Monitor | Vintage | Green | No |
| Amber Monitor | Vintage | Amber | No |
| CGA Monitor | Vintage | Sixteen colours | No |
| Legacy Monitor | Legacy | Colour picture tube | No |
| Transition Monitor | Transition | Colour flat panel | Yes |
| Monitor | Standard | Colour flat panel | Yes |
| Color Monitor | Advanced | Colour flat panel | Yes |
| Touch Monitor | Standard | Colour flat panel, touch screen | Yes, touch monitors |
| Advanced Touch Monitor | Advanced | Colour flat panel, touch screen | Yes, touch monitors |
| Exa Monitor | Exa | Colour flat panel | Yes |
| Exa Touch Monitor | Exa | Colour flat panel, touch screen | Yes, touch monitors |
| Holographic Monitor | Exa | A projection over its plinth | No |

> [!DEFINE] Flat panel
> A monitor that can join others into one big screen: the Transition, Standard, Advanced and Exa monitors.

A flat panel joins its neighbours into one big screen. Put monitors of the same kind side by side, touching, in one wall and facing the same way, and they become one screen. Together they must fill a whole rectangle: a gap, a step in the wall or a missing corner leaves them as separate monitors. The game's tooltip reads "Joins the same monitors beside it into one screen, up to 8 wide and 6 tall", so one screen holds 48 monitors at most. Vintage and Legacy monitors do not join.

The big screen has the shape of the wall you built. Monitors side by side make a wide desktop, up to 21:9: more windows fit beside one another, a terminal has more columns, and the wallpaper is painted that wide. A square of monitors, such as two by two, makes everything bigger and keeps the shape of one. MC-DOS, the firmware and the installers keep the size they have, in the middle, with black at the sides. When you take a monitor away, the desktop goes back to the shape that is left.

```scene
{"balloons": [{"detail": "Monitors of one kind, touching and facing the same way, make one screen.", "number": 1, "part": {"x": 15, "y": 0, "z": 14}, "text": "A flat Monitor"}, {"detail": "Click it to switch the whole screen on or off.", "number": 2, "part": {"box": [13, 1, 15, 15, 3, 16], "x": 16, "y": 0, "z": 14}, "text": "Power button"}], "blocks": [{"state": "jsc:monitor[facing=north,button=false,lit=true]", "x": 14, "y": 0, "z": 14}, {"state": "jsc:monitor[facing=north,button=false,lit=true]", "x": 15, "y": 0, "z": 14}, {"state": "jsc:monitor[facing=north,button=true,lit=true]", "x": 16, "y": 0, "z": 14}], "caption": "Three flat Monitors side by side in one wall, switched on. Only the corner monitor shows its power button. Drag the scene to see the back.", "height": 110}
```

Each monitor takes one video output of its computer. A video output is a connector on a graphics card, or on a board, and you can use it for one monitor only ([](jsc:graphics_cards)). A big screen counts as one monitor: it takes one output, and one cable to any of its monitors is enough for all of them.

> [!DEFINE] Video output
> A connector on a graphics card, or on a board, that drives one monitor.

A lit monitor also takes video memory, one share for each block of its screen, so a big screen three monitors wide takes three. The newer the monitor's era, the more memory a block takes:

```table
{"caption": "Video memory per block", "heads": ["Monitor", "Memory per block"], "rows": [[{"words": "Vintage, monochrome"}, {"amount": 64, "unit": "KB"}], [{"words": "Vintage, sixteen colours"}, {"amount": 256, "unit": "KB"}], [{"words": "Legacy"}, {"amount": 4, "unit": "MB"}], [{"words": "Transition"}, {"amount": 16, "unit": "MB"}], [{"words": "Standard"}, {"amount": 64, "unit": "MB"}], [{"words": "Advanced"}, {"amount": 256, "unit": "MB"}], [{"words": "Exa"}, {"amount": 1, "unit": "GB"}]]}
```

The computer gives its video memory first to its graphics windows, then to the monitors in the order you linked them. A monitor that does not fit stays dark.

A monitor goes on showing its computer after you step away from it. The windows you left open work there too: a manager asks its network again every five seconds for whoever can see the glass, so a wall of monitors makes a control room. What is yours alone stays as you left it until you sit down again: a wallet, the Messenger, the password of a Wi-Fi network.

Every monitor has a power button on its bezel. Click the button to switch that monitor on or off. It switches the monitor alone: the computer behind it keeps running, and you switch the computer at its case. On a big screen, the button in the corner switches the whole screen. Every monitor starts switched on.

To sit at a monitor, right-click its glass anywhere but on the power button. The computer's screen opens over the game, and what you click and type goes to the computer. On a big screen, a click on any of its monitors opens the same screen.

From the Legacy on, a monitor that is switched on with no picture sleeps, and its lamp glows amber. A Vintage monitor keeps its lamp lit. A switched-off monitor opens nothing: a click on its face says "The monitor is off".

The monitor shows what its computer is doing at each stage: the self-test when the computer powers up, the Boot Menu, the Setup, the installer and the progress of an install. On a rack with a [KVM Switch](jsc:kvm_switch), it also shows the picker of the channels.

One player at a time sits at a monitor. If someone else is at it, the line over your hotbar tells you who is using it.

A monitor also plays the sound of its computer. With speakers joined too, both play, until you choose one of them in the sound settings of the computer's system ([](jsc:speakers)).

Everyone near enough sees what the glass shows, windows included: Settings, the Task Manager, the Network Manager, BorderLink and the Network window show on the face what the computer last told them, and ask it again every few seconds while a player is in sight. The Network window's face shows only the 64 items the network holds most of, and its status line. Its whole list is for the player at the monitor.

> [!DEFINE] KVM
> Keyboard, video and mouse: one monitor and keyboard that reach several machines.

A picture tube, in the Vintage or the Legacy, makes a sound when it switches on or off. A flat panel goes dark without a sound.

A touch monitor is used where it stands, without sitting down at it. Its glass is flush with its bezel, and its chin carries the touch mark. Aim at the glass and right click to tap; hold the button and move to drag; hold still for a second for the right button. The first touch wakes it: the computer's screen comes up on the glass, and every touch after that reaches it. Sneak to use the block as usual, and click the bezel to sit down at it.

A touch on something that takes typing, a text field, a document or a prompt, brings up the typing line where the chat's line is. What you type goes to the screen as you type it; Enter sends Enter, and Escape puts the line away. While the line is up, the mouse still aims and the right button still touches. Frames 10 and Frames 11 also put up their touch keyboard on the glass: Frames 10 along the foot of the desktop, Frames 11 floating in the middle. Hide puts it away until the next field you touch. The other systems take the text through the line alone.

Touch monitors join only touch monitors of their own kind, into one big touch screen, one surface.

> [!DEFINE] Touch monitor
> A flat monitor you use by touching its glass in the world: the Touch Monitor of the Standard, the Advanced Touch Monitor and the Exa Touch Monitor.

The Holographic Monitor shows no glass: its picture floats over its plinth, lit in the Exa's cyan, and from behind you see it mirrored. It is never quite still: a line of light goes down it, it sways a little, and now and then a strip of it slips aside. Use the plinth while you sneak to make the projection a block wider, up to four blocks, and once more to bring it back to one; the line over your hotbar says how wide it is. It joins no other monitor. Sit at it as at any monitor, by using it.

When the Network Manager's window is left on its Map, the Holographic Monitor shows the network as a volume instead of a flat picture. Every machine stands in it as the block it is, on one of three floors: what leads out of the network at the top, the Mainframe in the middle among the Subframes and the servers, and the computers people sit at below. Each has its name under it and a line of light to what it is joined to, with pulses running along the lines of the machines at work. A machine busy or down has an amber frame. A wider projection shows more of each name.

From the Map's side panel, "Its parts, on a hologram" shows the machine you picked in the middle, with its parts drawn out to its sides in groups (the board, the processors, the memory, the cards, the disks, the power supply), each named and counted. "The Map on a hologram" opens the Map and brings the network back ([](jsc:network_manager)).

You can sit at the computer by using the picture itself, as you would use the plinth.

A projection is heavy work for its computer. It holds a picture for every way it is seen from: four monitors' video memory for each block of its width, so 4 GB one block wide and 16 GB four blocks wide. And while it is lit it keeps its computer working, at least fifteen hundredths of all the computer can do for each block of its width, so the computer draws more power and runs hotter, as at any other work.

> [!DEFINE] Holographic Monitor
> The Exa's monitor without glass: a picture projected over its plinth, one to four blocks wide.

## How to make it

The bench of each era assembles its own monitors ([](jsc:electronics_workbench)). Here is one monitor of each era, oldest first. The others of an era, the touch monitors and the Holographic Monitor among them, are made at the same bench, each by a recipe of its own.

```recipes
type: jsc:vintage_electronics
making: jsc:vintage_monitor
```

```recipes
type: jsc:legacy_electronics
making: jsc:legacy_monitor
```

```recipes
type: jsc:transition_electronics
making: jsc:transition_monitor
```

```recipes
type: jsc:standard_electronics
making: jsc:monitor
```

```recipes
type: jsc:advanced_electronics
making: jsc:color_monitor
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_monitor
```

## If something goes wrong

> [!PROBLEM] No computer found in range over a Peripheral Cable
> Run the peripheral cable all the way to the computer, within the reach of its era ([](jsc:peripheral_cables)), or stand the monitor right against the computer.

> [!PROBLEM] The computer has no video output: install a graphics card
> Put a graphics card in the computer, or use a processor with built-in graphics ([](jsc:graphics_cards)).

> [!PROBLEM] The computer's video outputs are all in use
> Each graphics card has its own number of outputs. Add a card, or take a monitor away.

> [!PROBLEM] The monitor says "Not enough video memory" and names how much it needs.
> Use a graphics card with more video memory, or fewer monitors, or smaller ones in a joined screen.

> [!PROBLEM] No signal - the computer is powered off
> Switch the computer on at its case.

> [!PROBLEM] No signal - the computer is on, but its parts do not make a computer: its assembly screen lists why
> Open the computer and fix what its CHECKS list names ([](jsc:build_refusals)).

> [!PROBLEM] No signal - the computer is on, but its motherboard has no firmware: a Preinstaller writes it
> Write the firmware onto the board with a Preinstaller ([](jsc:firmware)).

> [!PROBLEM] The game says the monitor "does not take this cable on this side".
> Lay the cable against the back of the monitor, the face behind its glass.

> [!PROBLEM] No signal - the computer has disabled this monitor
> Enable the monitor again ([](jsc:disable_device)).

> [!PROBLEM] The monitor is off
> Click the power button on its bezel.

> [!PROBLEM] This rack holds several computers - mount a KVM Switch to pick one
> Mount a KVM Switch in the rack ([](jsc:kvm_switch)).

> [!PROBLEM] The rack holds no computer to show
> Put a computer in the rack.

> [!PROBLEM] No computer linked
> Join the monitor to a computer with a peripheral cable ([](jsc:peripheral_cables)).

> [!PROBLEM] The monitor says that another player is using it.
> The other player keeps the screen until they leave it.

> [!SEE] jsc:peripheral_cables, jsc:graphics_cards, jsc:kvm_switch
