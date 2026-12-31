---
section: peripherals
order: 72
icon: jsc:dock_station
shows: [jsc:dock_station]
---
# The Dock Station

The Dock Station reads storage disks and Universal Serial Bus (USB) flash drives for a computer. You join it to a computer like any device ([](jsc:peripheral_cables)), with a cable of any era. It has three bays for disks, and a USB port for one flash drive. Use it to read a disk that came out of another computer without opening a case, to carry files, and to install a system from a flash drive. There is one Dock Station, of the Standard.

```scene
{"balloons": [{"detail": "It takes a hard disk.", "number": 1, "part": {"box": [5, 7, 2, 14, 15, 5], "x": 15, "y": 0, "z": 15}, "text": "The 3.5\" bay"}, {"detail": "It takes a solid-state drive.", "number": 2, "part": {"box": [2, 5, 7, 9, 12, 10], "x": 15, "y": 0, "z": 15}, "text": "The 2.5\" bay"}, {"detail": "It takes a Non-Volatile Memory Express (NVMe) disk.", "number": 3, "part": {"box": [2, 4, 11, 14, 6, 15], "x": 15, "y": 0, "z": 15}, "text": "The M.2 tray"}, {"detail": "It takes one USB flash drive.", "number": 4, "part": {"box": [11, 1, 15, 14, 3, 16], "x": 15, "y": 0, "z": 15}, "text": "The USB port"}, {"number": 5, "part": {"x": 15, "y": 0, "z": 14}, "text": "The Peripheral Cable"}, {"number": 6, "part": {"x": 12, "y": 0, "z": 14}, "text": "The computer"}], "blocks": [{"state": "jsc:personal_computer[facing=south]", "x": 12, "y": 0, "z": 14}, {"data": "{Wires:[{cable:\"jsc:peripheral_cable\"}],Links:[I;0,0,0,4144,0,0,0,0,0]}", "state": "jscore:cable", "x": 13, "y": 0, "z": 14}, {"data": "{Wires:[{cable:\"jsc:peripheral_cable\"}],Links:[I;0,0,0,48,0,0,0,0,0]}", "state": "jscore:cable", "x": 14, "y": 0, "z": 14}, {"data": "{Wires:[{cable:\"jsc:peripheral_cable\"}],Links:[I;0,0,0,2072,0,0,0,0,0]}", "state": "jscore:cable", "x": 15, "y": 0, "z": 14}, {"data": "{LinkedOwner:3298534940672L,MediaSlot:{Size:1,Items:[{Slot:0,id:\"jsc:usb_flash_drive\",count:1}]},Bays:{Size:3,Items:[{Slot:0,id:\"jsc:disk_hdd_500g\",count:1},{Slot:1,id:\"jsc:disk_ssd_500g\",count:1},{Slot:2,id:\"jsc:disk_nvme_500g\",count:1}]}}", "state": "jsc:dock_station[facing=south,loaded=true]", "x": 15, "y": 0, "z": 15}], "caption": "A Dock Station joined to a Personal Computer, with a disk in each of its three bays and a USB flash drive in its port. Drag the scene to see the back.", "height": 120, "view": {"zoom": 1.35}}
```

> [!DEFINE] Bay
> A place of the Dock Station that takes one disk of one size.

The Dock is three steps, with a bay on each. A hard disk and a solid-state drive stand in their slots, and an NVMe disk lies under the clear lid of the lowest step, so you see which disks are in it. When you place the Dock, its front, with the port, turns to face you, and its cable plugs into the middle of its back. It takes no energy cable of its own.

Table: The bays and the port

| Place | Takes | Shown on the Dock |
| --- | --- | --- |
| Bay, the step at the back | A hard disk | 3.5 |
| Bay, the step in the middle | A solid-state drive (SSD) | 2.5 |
| Bay, the step in front | A Non-Volatile Memory Express (NVMe) disk | M.2 |
| Port, at the front | A USB flash drive | nothing |

The front also says what the computer sees. Over each size is the drive letter the computer gives that disk, with a bar under it: green while the disk is in and rests, and blinking while the computer reads or writes it. The lamp at the end of each step does the same. The blue lamp at the right is lit while the Dock is joined to a computer. With that computer off, the Dock's window says so beside its name, "switched off", and the disks wait.

A bay takes one disk, and only a disk of its own size and of the Dock's era, the Standard, or an older one. The Dock takes nothing but disks and flash drives: floppies and discs go in their own drives ([](jsc:drives)).

## Putting things in and out

1. Click the Dock with a disk in your hand to put it in its bay.
2. Click the Dock with a USB flash drive in your hand to plug it into the port.
3. Click a disk or the flash drive with an empty hand to take that one out. A frame shows round it when you look at it.
4. Sneak-click the Dock with an empty hand to take things out one by one: the flash drive first, then the bays from the front.
5. Click anywhere else on the Dock with an empty hand to open its window.

A system's installer can be on a USB flash drive in the Dock, so that you install from the Dock ([](jsc:installing)).

## The window

The window shows each bay and the port, with what they hold. You can put disks in and take them out there too.

Table: Part of the window

| Part | What it shows |
| --- | --- |
| Link line | "Linked to a computer" when a computer reaches the Dock, and "No computer linked" when none does. |
| Bay rows | Each bay, empty, or with its disk and how much of it is used. |
| Port row | The USB port, with the flash drive in it, or empty. |
| Letters | The drive letter the computer gives each disk and the flash drive. |

> [!DEFINE] Drive letter
> The short name a computer gives a drive or a docked disk, so that programs can find it.

The computer sees each disk in the Dock as an external drive, and it can open and copy to it. The Dock works only while a computer is linked to it.

## How to make it

The Dock Station is assembled at the Standard Electronics Workbench, or at a bench of a later era ([](jsc:electronics_workbench)).

```recipes
type: jsc:standard_electronics
making: jsc:dock_station
```

## If something goes wrong

> [!PROBLEM] That tray already holds a disk - click the disk with an empty hand to take it out.
> Each bay holds one disk. Take out the one that is there first.

> [!PROBLEM] The Dock says "Not docked to a computer" or "No computer linked".
> Join the Dock to a computer with a peripheral cable ([](jsc:peripheral_cables)).

> [!PROBLEM] This dock station cannot read that disc.
> A floppy, a CD, a DVD or a Blu-ray disc does not go in the Dock. Put it in a drive that reads it ([](jsc:drives)).

> [!PROBLEM] You click the Dock with something in your hand, and its window opens.
> What you hold is neither a disk nor a flash drive, so the Dock takes the click as any other.

> [!PROBLEM] Too new for this Dock Station: a Standard dock takes disks of its era or older.
> The disk is of the Advanced or the Exa. Put it in a computer of its era instead.

> [!SEE] jsc:drives, jsc:disks, jsc:installing
