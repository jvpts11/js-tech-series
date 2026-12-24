---
section: autocrafting
order: 144
icon: jsc:pattern_encoder
shows: [jsc:pattern_encoder]
covers_family: jsc:pattern_encoders
---
# The Pattern Encoder

A pattern on one computer is no use to another, so a pattern must travel. The Pattern Encoder is the device that burns patterns onto media, such as floppy disks, discs and USB sticks, and you carry the medium from one computer to another. If you write your patterns at the Crafting Computer itself, you can do without one: the Load button of the Pattern Studio puts them in place at once ([](jsc:pattern_studio)).

The encoder joins to the computer that runs the Pattern Studio with a Peripheral Cable, which plugs into the middle of its back, or by standing right against it ([](jsc:peripheral_cables)). Right-click the encoder with a medium to put the medium in its bay, and sneak-right-click the encoder to take the medium out. A right-click with an empty hand opens the small panel of the bay.

1. Write the pattern in the Pattern Studio.
2. Put a medium that can be written in the encoder. You make the media at the Electronics Workbench of their era ([](jsc:electronics_workbench)).
3. Press Burn in the Studio, and wait until the encoder's panel says "Done".
4. Take the medium out, and put it in a drive joined to the Crafting Computer, one that reads that kind of medium ([](jsc:drives)).
5. At the Crafting Computer, open the Crafting Manager and load the pattern from the medium ([](jsc:crafting_manager)).

A bench pattern goes into a card, and a machine pattern goes into the interface of its machine. The medium keeps its file, so one medium can teach several computers.

Each era has its own encoder, and the one named plainly Pattern Encoder is the Standard's. {{table}} shows the media each encoder writes:

Table: Media each encoder writes

| Encoder era | Media it writes |
| --- | --- |
| Vintage | Floppy Disk |
| Legacy | CD-RW |
| Transition | DVD-RW and CD-RW |
| Standard | DVD-RW, CD-RW and USB Flash Drive |
| Advanced and Exa | BD-RE and USB Flash Drive |

Not every medium can hold a pattern; this is what an encoder writes:

Table: The media of patterns

| Medium | Era | Can the encoder write it? |
| --- | --- | --- |
| Floppy Disk | Vintage | yes |
| CD-RW | Legacy | yes |
| CD-ROM | Legacy | no |
| DVD-RW | Transition | yes |
| DVD-ROM | Transition | no |
| USB Flash Drive | Standard | yes |
| BD-RE | Advanced | yes |
| BD-ROM | Advanced | no |

A read-only medium, marked no, is refused, because a pattern needs a medium the encoder can write. The USB flash drives are Vaultis's, and the game calls them Vaultis Pocket.

## The disc tray

From the Legacy on, the encoder burns discs, and the discs lie on a tray. Press the eject button to bring it out, put the disc on it, and press the button again, or push the tray in with an empty hand. Nothing is burned while the tray is out, and the tray stays shut while a pattern is written. A floppy disk or a USB stick does not use the tray: it goes into its slot whatever the tray does.

```scene
{"balloons": [{"number": 1, "part": {"x": 1, "y": 0, "z": 1}, "text": "The Pattern Encoder"}, {"detail": "Press the eject button to bring it out or to take it in.", "number": 2, "part": {"box": [2, 11, 12, 12, 13, 16], "x": 1, "y": 0, "z": 1}, "text": "The disc tray"}, {"number": 3, "part": {"box": [12, 9, 15, 14, 11, 16], "x": 1, "y": 0, "z": 1}, "text": "The eject button"}], "blocks": [{"data": "{Media:{Size:1,Items:[{Slot:0,id:\"jsc:dvd_rw\",count:1}]},TrayOpen:1b}", "state": "jsc:pattern_encoder[facing=south]", "x": 1, "y": 0, "z": 1}], "caption": "A Pattern Encoder with its tray out and a DVD-RW lying on it. Drag it to see the other sides.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.2}}
```

## A burn, step by step

A burn runs in three phases: seeking, writing and verifying. The display shows "Seeking", then "Writing" and the file's name, then "Verifying" and the name, and last "Done:" and the name.

Table: How fast a pattern is burned

| Medium | Writing speed | Seek | Verify |
| --- | --- | --- | --- |
| Floppy Disk | 250 bytes a tick | 20 ticks | 10 ticks |
| CD | 1,024 bytes a tick | 30 ticks | 10 ticks |
| DVD | 4,096 bytes a tick | 15 ticks | 5 ticks |
| Blu-ray | 16,384 bytes a tick | 12 ticks | 4 ticks |
| USB Flash Drive | no limit | 4 ticks | 2 ticks |

Seek is the time to find the place on the medium, and verify is the read-back check. A tick is a twentieth of a second, so 20 ticks make one second.

The queue holds up to 8 burns. A burn is refused when the queue is full. The file is named after the pattern, with .craft at its end, and its name is made unique on the medium. When the write ends, the encoder reads the medium back and compares it. A mismatch shows "Verify failed" and the file's name.

The bay is locked while a burn runs, so you cannot take the disc out until the burn has finished. The panel reads "Not linked" when no computer is joined, and "Linked to" with the computer's name when one is.

{{table}} shows the panel of the encoder:

Table: The panel of the encoder

| Line on the panel | What it means |
| --- | --- |
| Ready | The encoder waits for a job. |
| Insert media | No medium to write is in the bay. |
| Tray open | The tray is out, so nothing is burned until it is shut. |
| Seeking | The encoder is finding the place on the medium. |
| Writing, then the file's name | The pattern file is being written. |
| Verifying, then the file's name | The written file is being read back and compared. |
| Done, then the file's name | The file is on the medium. |
| Cancelled | The burn was stopped before it finished. |
| Write failed, with the reason | The write did not finish: the medium is full, or there is no medium. |

When the encoder refuses what you do, it says so with one of these messages:

Table: Messages of the encoder

| Message | What it means |
| --- | --- |
| The tray is closed - press the eject button to open it. | The tray does not open or take a disc until you press the eject button. |
| The bay already holds a disc - sneak-click to eject it. | The bay holds one disc, so take it out first. |
| The encoder is writing - wait for it to finish. | A burn is running, so the bay and the eject button are locked. |

## How to make it

The bench of each era assembles its own version ([](jsc:electronics_workbench)). Here is the recipe of each era, oldest first.

```recipes
type: jsc:vintage_electronics
making: jsc:vintage_pattern_encoder
```

```recipes
type: jsc:legacy_electronics
making: jsc:legacy_pattern_encoder
```

```recipes
type: jsc:transition_electronics
making: jsc:transition_pattern_encoder
```

```recipes
type: jsc:standard_electronics
making: jsc:pattern_encoder
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_pattern_encoder
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_pattern_encoder
```

## If something goes wrong

> [!PROBLEM] The Pattern Studio sees no encoder.
> It is not joined to that computer. Join it with a Peripheral Cable, into the middle of its back.

> [!PROBLEM] The Pattern Studio says "The encoder's bay is empty".
> Put a medium that the encoder writes into its bay, and press Burn again.

> [!PROBLEM] The panel says "Write failed: medium full".
> The medium has no room left for the file. Put in an empty medium that the encoder writes, and burn the pattern again.

> [!PROBLEM] The burn does not start, and the panel says "Tray open".
> The disc lies on an open tray. Close the tray with the eject button, or push it in with an empty hand.

> [!PROBLEM] The encoder says "A Vintage encoder writes floppy disks only."
> Put in a medium that {{table:-5}} lists for this encoder.

> [!PROBLEM] The encoder says "A Legacy encoder writes CDs only."
> Put in a medium that {{table:-5}} lists for this encoder.

> [!PROBLEM] The encoder says "A Transition encoder writes DVDs and CDs only."
> Put in a medium that {{table:-5}} lists for this encoder.

> [!PROBLEM] The encoder says "This encoder writes DVDs, CDs and USB sticks, not that."
> Put in a medium that {{table:-5}} lists for this encoder.

> [!PROBLEM] The encoder says "An Advanced encoder writes Blu-ray discs and USB sticks only."
> Put in a medium that {{table:-5}} lists for this encoder. The Exa's encoder says the same.

> [!PROBLEM] The encoder says "That disc is read-only and cannot be written."
> Use a disc that can be written, as {{table:-4}} shows.

> [!SEE] jsc:peripheral_cables, jsc:drives, jsc:pattern_studio, jsc:crafting_manager
