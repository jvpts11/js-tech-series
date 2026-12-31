---
section: peripherals
order: 75
icon: jsc:speaker
covers_family: jsc:speakers
---
# Speakers and the subwoofer

A speaker plays a computer's sound somewhere other than the monitor. The Vintage has no speaker; the Legacy and the later eras do. Join a speaker to the computer with a peripheral cable, and not through a hub, which carries no sound ([](jsc:peripheral_cables)).

A speaker needs an audio output on the computer, and each audio output drives two speakers. A sound card has one, and so has every board from the Transition on. A Vintage or Legacy board has none of its own, so there you put in a sound card first ([](jsc:sound_cards)).

```scene
{"blocks": [{"state": "jsc:speaker[facing=south,lit=false]", "x": 0, "y": 0, "z": 0}], "caption": "A speaker. Drag it to turn it.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.4}}
```

Table: The speakers

| Speaker | Era |
| --- | --- |
| Artisan ToneWorks | Legacy |
| Artisan Inspira 2.1 | Transition, a satellite |
| Artisan Inspira 2.1 Subwoofer | Transition, the subwoofer |
| Artisan WattWorks T20 | Standard |
| Artisan Cobble | Advanced |
| Artisan Cobble X | Exa |

A speaker turns its front to you as you place it, and its cable plugs into the middle of its back; or you stand it against the computer. It takes no energy cable of its own, and its power light is lit while its computer runs. Click a speaker to open its window.

> [!DEFINE] Stereo
> A recording with two channels: a left side and a right side.

Two speakers beside a monitor play a stereo recording: the one on the left, as you face the monitor, plays the left side, and the one on the right plays the right side. A speaker on its own, or one right in front of the monitor or behind it, plays both sides. With several monitors, the sides are measured from one of them alone, the lowest: stand the pair on both sides of the whole group.

You set nothing for this: the speaker works its side out from where it stands, and its window shows it as its CHANNEL:

Table: The channel of a speaker

| Channel | What it plays |
| --- | --- |
| Mono, alone | Both sides, as the only speaker of the computer. |
| Mono | Both sides, as one of several speakers. |
| Left, by position | The left side, from its place beside the monitor. |
| Right, by position | The right side, from its place beside the monitor. |
| Off: monitor only | No sound from this speaker: the computer's sound plays only out of the monitor. |
| None | No sound at all, for a speaker that is not linked to the computer, or that the computer has disabled. |

Where the sound goes is a setting of the computer's system. In Settings, on the Sound page, Output is Monitor, Speakers or Both. When only one of the two is joined, the sound goes to that one, whatever the setting.

The speaker's window also shows what it PLAYS. A Legacy speaker plays "22 kHz, bass and treble cut", so the bass and the treble are cut. A Transition satellite plays "Bass cut: no subwoofer". A speaker of the Standard or later plays "The whole range".

> [!DEFINE] Satellite
> The small speaker of the Transition set, which plays everything but the bass.

> [!DEFINE] Subwoofer
> A box, with no cable of its own, that plays the bass the satellites leave out.

Stand a subwoofer against one of the computer's linked Transition speakers, on any of that speaker's six faces. Then the Transition speakers of the computer play the bass too. A computer needs only one subwoofer: a second one adds nothing.

Give each speaker a name of up to 32 characters. Programs find a speaker by its name, so no two speakers of one computer can share a name. Type the name in the NAME field of the speaker's window: it is taken when you close the window, with no button to press. A name another speaker has is not taken, and the speaker keeps the one it had.

## How to make it

The bench of each era assembles its own version ([](jsc:electronics_workbench)). Here is the recipe of each era, oldest first.

```recipes
type: jsc:legacy_electronics
making: jsc:legacy_speaker
```

```recipes
type: jsc:transition_electronics
making: jsc:transition_speaker
```

```recipes
type: jsc:standard_electronics
making: jsc:speaker
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_speaker
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_speaker
```

The subwoofer is made at the Transition bench:

```recipes
type: jsc:transition_electronics
making: jsc:transition_subwoofer
```

## If something goes wrong

> [!PROBLEM] No sound comes out of the speaker.
> Read its CHANNEL. "None" means it is not linked, or is disabled. "Off: monitor only" means the system sends the sound to the monitor alone: change the Output on the Sound page of Settings. If the channel is right, raise the volume, and check that the computer has more than the PC speaker, which only beeps ([](jsc:sound_cards)).

> [!PROBLEM] The system's sounds come out, and the music does not.
> Raise Jukebox/Note Blocks in Minecraft's Music & Sounds options. The music of Soundfoundry, the other players and the games follows that slider, and not the one named Music, which is the game's own.

> [!PROBLEM] The music has no bass.
> Stand a Transition subwoofer against one of the linked Transition speakers.

> [!PROBLEM] The speaker's window says "Not linked".
> Join the speaker to the computer with a peripheral cable ([](jsc:peripheral_cables)).

> [!PROBLEM] Another speaker already has this name.
> Pick another name for this speaker.

> [!SEE] jsc:sound_cards, jsc:peripheral_cables, jsc:monitors
