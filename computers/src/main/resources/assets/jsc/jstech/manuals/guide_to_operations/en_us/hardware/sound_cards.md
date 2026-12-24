---
section: hardware
order: 28
icon: jsc:sound_card_tone_blaster
covers_family: jsc:sound_cards
---
# Sound cards

Sound comes from the board or from a sound card. A Vintage or Legacy board has no sound of its own, so it needs a sound card for anything more than a beep: a system's sounds, a program's notes, a song in the Media Player ([](jsc:media_player)). From the Transition on, a board has sound of its own, and the card is no longer needed.

You tell them apart by the tooltip of the case: "Sound on the board: plays everything" from the Transition on, and "PC speaker: beeps only" before it.

> [!DEFINE] PC speaker
> The small beeper of the computer. On a Vintage or Legacy board with no sound card, it is the only sound.

The Artisan Tone Blaster family gives you the sound cards. Each one fits one era and one bus.

{{table}} shows the sound cards.

Table: The sound cards

| Sound card | Era | Bus | Recordings |
| --- | --- | --- | --- |
| Artisan Tone Blaster | Vintage | ISA | 8 bits, mono, 22 kHz |
| Artisan Tone Blaster 128 | Vintage | PCI | 8 bits, mono, 22 kHz |
| Artisan Tone Blaster Live | Legacy | PCI | 16 bits, stereo, 44.1 kHz |
| Artisan Tone Blaster Audigy | Legacy | PCI | 16 bits, stereo, 44.1 kHz |
| Artisan Tone Blaster Hi-Fi | Transition | PCI-e 1.0 | 16 bits, stereo, 44.1 kHz |

The cards of one era sound the same; they differ in the slot they take. The Vintage ones are lo-fi, and the Legacy ones play at the quality of a CD.

## Putting one in

1. Make the card at the Electronics Workbench of its era ([](jsc:electronics_workbench)), or find one in an abandoned building ([](jsc:abandoned_buildings)).
2. Put it in an expansion slot of its bus. A computer takes one sound card, of its board's era ([the bus family](jsc:build_refusals)).
3. Link a monitor or a speaker to the computer, for the sound to come out of.

The sound you hear comes out through the monitors linked to the computer, and through speakers joined to it by peripheral cable ([the speakers](jsc:speakers)). With no monitor and no speaker linked, the sound goes to the PC speaker. Otherwise the sound card plays if there is one, then the board's own sound if it has any, and otherwise the PC speaker.

## If something goes wrong

> [!PROBLEM] The card does not go in, and the window says "A sound card goes only on a board of its own era".
> Use a sound card of the board's era. No card is made for the Standard and later: their boards have sound of their own.

> [!PROBLEM] The window says "The machine already has a sound card".
> A computer takes one. Take the other one out first.

> [!PROBLEM] A Vintage or Legacy computer only beeps.
> It has no sound card, or no monitor or speaker is linked to carry its sound. Put in a sound card of the board's era, and link a monitor or speakers.

> [!SEE] jsc:speakers, jsc:monitors, jsc:motherboards
