---
section: peripherals
order: 71
icon: jsc:vinyl_rw_drive
shows: [jsc:vinyl_rw_drive]
covers_family: jsc:vinyl_rw_drives
---
# The Vinyl RW Drive

The Vinyl RW Drive reads vinyl and cuts it. There is one in each era, and you join it to its computer by a peripheral cable like any device. Soundfoundry drives it: the VNL button on its Legacy and Transition looks, and its Vinyl page from the Standard on.

To record, lay a music disc on its platter, the game's or another mod's, and press Record. The drive plays the song aloud in the room, and Soundfoundry records it, in the song's own time, into an audio file in Music/Vinyl. The recording is kept when the song ends; stopped before, it is lost.

To cut, lay a Blank Vinyl Record on the platter, pick a recording and press Cut. The drive cuts it, again in the song's time, and the cut is the original disc itself: music discs are rare, and they are the one thing a copy may make. Only a song that came from a disc goes onto a vinyl. Blank Vinyl Records are made at the Electronics Workbench, of 2 PVC sheets and 1 paper.

```scene
{"blocks": [{"state": "jsc:vinyl_rw_drive[facing=south]", "x": 0, "y": 0, "z": 0}], "caption": "A Vinyl RW Drive. Drag it to turn it.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.4}}
```

> [!DEFINE] Platter
> The turntable of the drive, where the record lies while it plays or is cut.

Its cable plugs into the middle of its back, or you stand the drive against the computer. The drive has no window of its own: you work it from Soundfoundry, on the computer at the other end of its cable. Click the drive with a music disc or a Blank Vinyl Record to lay it on the platter, and click with an empty hand to take the record off again. While the drive records or cuts, it keeps the record on the platter.

## How to make it

The bench of each era assembles its own version ([](jsc:electronics_workbench)). Here is the recipe of each era, oldest first.

```recipes
type: jsc:vintage_electronics
making: jsc:vintage_vinyl_rw_drive
```

```recipes
type: jsc:legacy_electronics
making: jsc:legacy_vinyl_rw_drive
```

```recipes
type: jsc:transition_electronics
making: jsc:transition_vinyl_rw_drive
```

```recipes
type: jsc:standard_electronics
making: jsc:vinyl_rw_drive
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_vinyl_rw_drive
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_vinyl_rw_drive
```

## If something goes wrong

> [!PROBLEM] Put a music disc on the drive to record it.
> Right-click the drive with a music disc to lay it on the platter.

> [!PROBLEM] Put a blank vinyl in the drive to cut onto it.
> Right-click the drive with a Blank Vinyl Record.

> [!PROBLEM] Only a song that came from a disc goes onto a vinyl.
> Cut a recording the drive made from a disc, or a copy of one.

> [!PROBLEM] The recording could not be kept on the computer's disk.
> Make room on the computer's disk, then record the song again.

> [!PROBLEM] The drive is already at work.
> It is still recording or cutting a song. Wait for the song to end before you start another.

> [!SEE] jsc:soundfoundry, jsc:peripheral_cables
