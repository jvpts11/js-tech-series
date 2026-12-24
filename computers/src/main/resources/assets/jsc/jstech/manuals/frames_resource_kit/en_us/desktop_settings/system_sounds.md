---
section: desktop_settings
order: 216
icon: jsc:monitor
---
# System sounds

Frames plays short sounds for the events of the machine: startup, shutdown, an error, a notice, a beep, and a device that you plug in or take out. Each edition has its own chimes, so a Frames 95 startup sounds different from a Frames 11 startup. Each sound has a subtitle: the caption that names it when the game's subtitles are on, such as "Frames 95 chimes".

To hear them, the computer needs something that plays sound: a sound card, or a motherboard with sound of its own ([](jsc:sound_cards)). It also needs a monitor or speakers for it to come out of ([](jsc:speakers)). A computer with neither card nor board sound has only the speaker in its case, which beeps.

{{table}} shows the startup chime and the error sound.

Table: The startup chime and the error sound

| Edition | Startup and shutdown | Error |
| --- | --- | --- |
| Frames 95 | Frames 95 chimes | Frames 95 error |
| Frames XP | Frames XP chimes | Frames XP error |
| Frames 7 | Frames 7 chimes | Frames XP error, borrowed |
| Frames 10 | Frames 10 chimes | Frames 11 error, borrowed |
| Frames 11 | Frames 11 chimes | Frames 11 error |

Frames 7 has no error sound of its own, so it uses the one of Frames XP. Frames 10 uses the one of Frames 11. A shutdown plays the startup chime of the same edition again. Frames 12 and the editions for servers have no sounds of their own, so they start in silence.

## Sounds that the editions share

{{table}} shows the ones Frames 95 to Frames 11 have in common.

Table: Sounds shared by the editions

| Sound | When you hear it |
| --- | --- |
| Notice | "Frames chimes a notice", when a balloon appears, unless Quiet hours is on. |
| Beep | "Frames dings", when you click beside a dialog that waits for an answer. |
| Device connects | When you plug a device in. Frames 95 has no such sound. |
| Device disconnects | When you take a device out. Frames 95 has no such sound. |

## Where the sound goes

The machine plays the sound through its monitor, its speakers, or both. The Output setting on the Sound page of [Settings](jsc:frames_settings) chooses: Monitor, Speakers or Both. If you choose speakers and none is linked, the monitor plays, and the other way round.

The same Sound page holds the Volume, which changes in steps of 10 percent from 0 to 100 percent, and the Mute switch, which shows On or Off. Its Test button plays a sound, so you hear at once how it is set. On Frames 10, Quiet hours also stops the notice sound, as the [notices](jsc:notices) entry explains.

## If something goes wrong

> [!PROBLEM] You hear no sound at all.
> Open the Sound page of Settings. Mute must be Off, the Volume above 0 percent, and a monitor or a speaker linked. Frames 12 has no system sounds at all.

> [!PROBLEM] The Sound page says "No speakers linked".
> Link speakers to the computer ([](jsc:speakers)). Without them the monitor plays the sound.

> [!PROBLEM] The Sound page says "PC speaker: beeps only", and the Test button is grey.
> The computer has no sound card, and its board has no sound of its own, so it can only beep. Put in a sound card ([](jsc:sound_cards)).

> [!DEFINE] chime
> A short tune that the machine plays at startup and at shutdown.

> [!DEFINE] subtitle
> The caption that shows the name of a sound, such as the name of its chime.

> [!SEE] jsc:frames_settings, jsc:speakers, jsc:sound_cards
