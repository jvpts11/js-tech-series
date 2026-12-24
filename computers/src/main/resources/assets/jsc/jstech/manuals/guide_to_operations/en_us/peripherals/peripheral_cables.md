---
section: peripherals
order: 68
icon: jsc:peripheral_cable
shows: [jsc:peripheral_cable]
covers_family: jsc:peripheral_cables
---
# Peripheral cables and hubs

A peripheral cable joins a computer to its devices: monitors, speakers, drives, printers, scanners and Redstone Interfaces. It is not a data cable, and it carries no network and no energy. A device placed right against its computer needs no cable at all, and a hub gives a computer more places to plug devices into.

```scene
{"balloons": [{"number": 1, "part": {"x": 9, "y": 0, "z": 11}, "text": "The computer"}, {"detail": "It joins the computer to its devices and carries no network.", "number": 2, "part": {"x": 10, "y": 0, "z": 11}, "text": "The Peripheral Cable"}, {"detail": "Join speakers to the computer's own cable, before the Hub: they do not pass through a Hub.", "number": 3, "part": {"x": 11, "y": 0, "z": 12}, "text": "A speaker"}, {"detail": "It takes one port of the computer and offers more ports of its own.", "number": 4, "part": {"x": 13, "y": 0, "z": 11}, "text": "The Hub"}, {"number": 5, "part": {"x": 13, "y": 0, "z": 12}, "text": "A Floppy Drive"}, {"detail": "Press the eject button beside a drive to bring its tray out.", "number": 6, "part": {"x": 14, "y": 0, "z": 12}, "text": "A CD Drive"}, {"number": 7, "part": {"x": 15, "y": 0, "z": 12}, "text": "The Printer"}], "blocks": [{"state": "jsc:personal_computer[facing=south]", "x": 9, "y": 0, "z": 11}, {"data": "{Wires:[{cable:\"jsc:peripheral_cable\"}],Links:[I;0,0,0,4144,0,0,0,0,0]}", "state": "jscore:cable", "x": 10, "y": 0, "z": 11}, {"data": "{Wires:[{cable:\"jsc:peripheral_cable\"}],Links:[I;0,0,0,2104,0,0,0,0,0]}", "state": "jscore:cable", "x": 11, "y": 0, "z": 11}, {"data": "{Wires:[{cable:\"jsc:peripheral_cable\"}],Links:[I;0,0,0,10296,0,0,0,0,0]}", "state": "jscore:cable", "x": 12, "y": 0, "z": 11}, {"data": "{LinkedOwner:2473901207552L}", "state": "jsc:standard_hub", "x": 13, "y": 0, "z": 11}, {"data": "{Wires:[{cable:\"jsc:peripheral_cable\"}],Links:[I;0,0,0,6200,0,0,0,0,0]}", "state": "jscore:cable", "x": 14, "y": 0, "z": 11}, {"data": "{Wires:[{cable:\"jsc:peripheral_cable\"}],Links:[I;0,0,0,2072,0,0,0,0,0]}", "state": "jscore:cable", "x": 15, "y": 0, "z": 11}, {"data": "{LinkedOwner:2473901207552L,Powered:1b}", "state": "jsc:speaker[facing=south,lit=true]", "x": 11, "y": 0, "z": 12}, {"data": "{LinkedOwner:2473901207552L,Powered:1b}", "state": "jsc:speaker[facing=south,lit=true]", "x": 12, "y": 0, "z": 12}, {"data": "{LinkedOwner:2473901207552L,MediaSlot:{Size:1,Items:[{Slot:0,id:\"jsc:floppy_disk\",count:1}]}}", "state": "jsc:floppy_drive[facing=south,loaded=true]", "x": 13, "y": 0, "z": 12}, {"data": "{LinkedOwner:2473901207552L,TrayOpen:1b,MediaSlot:{Size:1,Items:[{Slot:0,id:\"jsc:cd_rom\",count:1}]}}", "state": "jsc:cd_drive[facing=south,loaded=true]", "x": 14, "y": 0, "z": 12}, {"data": "{LinkedOwner:2473901207552L}", "state": "jsc:printer[facing=south]", "x": 15, "y": 0, "z": 12}], "caption": "A Personal Computer with its devices on a Peripheral Cable: two speakers, a Hub, a Floppy Drive, a CD Drive and a Printer. Drag the scene to see the back.", "height": 130, "view": {"zoom": 1.35}}
```

Each era has its own peripheral cable, and each one reaches a fixed number of cables from its computer. A device further away than that is not seen. A computer's port takes the cable of its own era and of every earlier era, never a newer one. A device takes the cable of every era, so an old device works on a newer computer, joined with that computer's own cable: a Floppy Drive reads its floppies on a Standard computer.

> [!DEFINE] Port
> A socket on a computer, a hub or a device. Each socket has a kind: device, video or audio.

```table
source: jsc:peripheral_reach
caption: How far each cable reaches, in cables
heads: Era | Cable | Reach
```

## Laying the cable

Right-click with the cable to lay it, block by block, from the computer to the device. Click a cable block that already carries other lines, and your cable goes inside it, beside them; sneak as you click to lay a new block of cable against the face you clicked instead.

A cable joins only the cables of its own era, so lay each run in one era's cable from end to end. Click a cable with a dye to colour it: two cables of different colours lying side by side do not join, so the cables of two computers can run beside each other, and an undyed cable joins every colour. A cable plugs into a block only on a face that takes it:

Table: Where the cable plugs in

| Block | Faces that take the cable |
| --- | --- |
| Personal Computer | Every face |
| Hub | Every face, cables of every era |
| Monitor | The middle of its back, behind its glass |
| Drive, Dock Station, printer, scanner, speaker | The middle of its back |
| Redstone Interface | The middle of its back, which faces you as you place it |

A device turns its front to you as you place it, so its back faces away from you. Some computers take the cable on their back alone. Lay a cable against a face that does not take it, and the game tells you which face does.

When a device finds its computer, the line over your hotbar says so: the device, the computer, where the computer stands, and how many blocks of cable lie between them, or that the device stands against it. A device loses its link the moment you cut its cable, and finds its computer again once you lay the cable back.

Each kind of port takes its own kind of device. A drive, a printer, a Redstone Interface or a hub takes a device port. A monitor takes a video output of a graphics card. A speaker takes an audio output, and each audio output drives two speakers. The number of ports depends on the era of the board and of the card. The ports come with the board, so a computer whose parts do not yet make a computer has none, and no device links to it.

{{table}} shows the device ports of each board era:

Table: Device ports by board era

| Board era | Device ports |
| --- | --- |
| Vintage | 2 ports |
| Legacy | 4 ports |
| Transition | 6 ports |
| Standard | 8 ports |
| Advanced | 10 ports |
| Exa | 12 ports |

A monitor takes a video output instead, and each graphics card has this many:

Table: Video outputs by graphics card era

| Card era | Video outputs |
| --- | --- |
| Vintage | 1 output |
| Legacy | 2 outputs |
| Transition | 2 outputs |
| Standard | 4 outputs |
| Advanced | 4 outputs |
| Exa | 4 outputs |

A compute card, made only to calculate, has no output. A server board adds one console output of its own. A processor with built-in graphics adds one output to the board. The audio outputs come from the sound card, and from the board itself from the Transition on ([](jsc:sound_cards)).

When the board runs out of device ports, a hub takes one port and offers ports of its own. A hub is a device, and each device cabled to it takes one of the hub's ports.

> [!DEFINE] Hub
> A device that takes one port and offers more ports of its kind, so that more devices can join one computer.

{{table}} shows the hubs and the ports they offer.

Table: Hubs and the ports they offer

| Hub | Ports it offers |
| --- | --- |
| Vintage Hub | 2 ports |
| Legacy Hub | 4 ports |
| Transition Hub | 4 ports |
| Standard Hub | 7 ports |
| Advanced Hub | 7 ports |
| Exa Hub | 10 ports |

A cable after a hub reaches as far again as the cable before it, and a hub can hang from another hub. Only device links pass through a hub. Screens and speakers do not, so join them to the computer. If you break a hub, the devices behind it lose their link.

The Device Manager, the Frames tool that lists the hardware, shows what is on every port ([](jsc:device_manager)).

## How to make it

The bench of each era assembles its own cable, and its own hub by another recipe ([](jsc:electronics_workbench)). Here is the cable of each era, oldest first.

```recipes
type: jsc:vintage_electronics
making: jsc:vintage_peripheral_cable
```

```recipes
type: jsc:legacy_electronics
making: jsc:legacy_peripheral_cable
```

```recipes
type: jsc:transition_electronics
making: jsc:transition_peripheral_cable
```

```recipes
type: jsc:standard_electronics
making: jsc:peripheral_cable
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_peripheral_cable
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_peripheral_cable
```

## If something goes wrong

> [!PROBLEM] The device is not seen.
> Check that the cable is within the reach of its era, and that it is not newer than the computer.

> [!PROBLEM] The cable is right, and the device still does not link.
> Every port of its kind is taken, or the computer's parts do not make a computer yet. Add a hub, or take a device away: the Device Manager counts the ports in use.

> [!PROBLEM] A monitor joined through a hub stays dark.
> Screens and speakers do not pass through a hub. Join them to the computer.

> [!PROBLEM] The game says the block "does not take this cable on this side".
> Lay the cable against the face the message names: the back of a device or of a monitor, and the back of a computer that takes the cable there alone.

> [!PROBLEM] Two cables lie side by side and do not join.
> Cables of different eras never join, and neither do two cables dyed different colours. Lay the whole run in one era's cable, in one colour or undyed. For a device that passes through a hub, a Hub between the two cables joins them, since it takes the cable of every era on every face.

> [!SEE] jsc:monitors, jsc:drives, jsc:device_manager
