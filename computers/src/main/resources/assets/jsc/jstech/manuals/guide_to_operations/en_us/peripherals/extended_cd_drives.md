---
section: peripherals
order: 70
icon: jsc:legacy_extended_cd_drive
covers_family: jsc:extended_cd_drives
---
# The Extended CD Drive

The Extended CD Drive is a duplicator tower, two blocks tall: one tray that reads and seven trays that write, as the real towers copied discs by the dozen. It works on its own, with no computer, through its own screen.

```scene
{"blocks": [{"state": "jsc:legacy_extended_cd_drive[facing=south,half=lower]", "x": 0, "y": 0, "z": 0}, {"state": "jsc:legacy_extended_cd_drive[facing=south,half=upper]", "x": 0, "y": 1, "z": 0}], "caption": "A Legacy Extended CD Drive. Drag it to turn it.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.4}}
```

{{table}} shows the towers.

Table: The towers

| Tower | Era | Copies |
| --- | --- | --- |
| Extended CD Drive (Legacy) | Legacy | CDs |
| Extended CD Drive (Transition) | Transition | DVDs and CDs |
| Extended CD Drive (Advanced) | Advanced | Blu-ray discs, DVDs and CDs |
| Extended CD Drive (Exa) | Exa | Blu-ray discs, DVDs and CDs |

Place the tower where the block above it is free, since it stands in both blocks. Click either of its blocks to open its screen. It takes no cable and no energy.

1. Put the disc to copy in the READ tray of its screen.
2. Put a blank disc of the same format, or a larger one, in each writing tray you want a copy in.
3. Press COPY. The tower reads the disc, then writes every blank, its lamps blinking while they write and staying lit once their copy is done.
4. Take the copies out of their trays, or press EJECT.

In the screen, shift-click a disc to move it between its tray and your inventory.

It copies at the write speed of the medium, and copies what Easy Disc Creator copies ([](jsc:easy_disc_creator)): install discs too, but never a disc that holds the network's storage.

## If something goes wrong

> [!PROBLEM] The screen says NOTHING TO READ.
> Put a disc with something on it in the READ tray.

> [!PROBLEM] The screen says HOLDS STORAGE.
> The disc holds the network's storage, and the tower does not copy items.

> [!PROBLEM] The screen says NO BLANKS.
> Put blank discs of a format the tower writes in its writing trays. A blank must hold at least as much as the disc you copy, so a DVD never goes onto a blank CD.

> [!SEE] jsc:drives, jsc:easy_disc_creator
