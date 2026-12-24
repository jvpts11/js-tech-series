---
section: system_v_software
order: 353
---
# Playing Kubiki at the terminal

UNIX System V comes with Kubiki, the falling blocks, and there is nothing to install: type kubiki at the prompt. On a Vintage computer UNIX has no desktop, so the game takes the whole terminal instead of opening a window.

Pieces of four squares fall into a well ten cells wide and twenty deep. Slide and turn each one as it falls, so the pieces fill rows. A row filled from wall to wall is cleared, and everything above it drops a row. Clear several rows with one piece to score far more: one row is worth 100 points, four at once 800 points, and the higher your level, the more they are worth. Every ten rows bring you a level up, and the pieces fall faster.

The game ends when a new piece has no room at the top. Faint squares under the falling piece show where it would land if you dropped it.

{{table}} shows the keys.

Table: The keys

| Key | What it does |
| --- | --- |
| Left and right arrows, or A and D | Slide the piece a cell. The first key starts the game. |
| Up arrow, or W | Turn the piece. Z turns it the other way. |
| Down arrow, or S | Push the piece down a row. |
| Space | Drop the piece where it lands. |
| P | Pause the game, and go on. |
| M | Turn the music off, and on again. |
| N | Start a new game. |
| Q, F3 or Esc | Leave the game and give the terminal back to the prompt. |

Beside the well you see the next piece, your score, the rows you cleared, the level and your best score since you started the game. The best score is not kept once you leave.

While you play, the computer plays the game's tune, Korobeiniki. With a sound card it plays all four voices. With no sound card, the speaker in the case beeps the melody alone.

```command
id: jsc:command/unix/kubiki
```

> [!SEE] jsc:snake, jsc:games, jsc:system_v_overview
