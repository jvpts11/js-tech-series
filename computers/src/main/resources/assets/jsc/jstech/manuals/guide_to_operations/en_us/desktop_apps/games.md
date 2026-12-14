---
section: desktop_apps
order: 85
icon: jsc:monitor
---
# Minesweeper, Solitaire, Snake and Kubiki

Four games run on the desktop systems. Minesweeper, Snake and Kubiki are there from the Vintage on; Solitaire comes with the Legacy. Each one is installed like any other program ([](jsc:programs)), and needs 1 megabyte (MB) of memory.

## Minesweeper

Reveal a cell to see how many mines touch it. A number shows that count, in its own colour. An empty cell opens the cells around it. You flag a cell you think holds a mine.

> [!DEFINE] Flag
> A mark you place on a cell that you think holds a mine.

```drawing jsc:desktop 97 Minesweeper on GNOME.
{"system":"jsc:debian","desktop":"jsc:gnome","windows":[{"program":"jsc:minesweeper","x":60,"y":30,"w":190,"h":232}]}
```

Table: Minesweeper levels

| Level | Button | Grid | Mines |
| --- | --- | --- | --- |
| Beginner | `Beg` | 9 by 9 | 10 |
| Intermediate | `Int` | 16 by 16 | 40 |
| Expert | `Exp` | 16 by 30 | 99 |

The game starts on Beginner.

## Solitaire

Solitaire is Klondike. You draw one card at a time from the stock, the face-down pile, into the waste, which holds the cards you drew. The seven columns of cards are the tableau, and the four piles, one for each suit, are the foundations, built from ace up to king.

> [!DEFINE] Tableau
> The seven columns of cards in Solitaire, where the cards are laid out in a row.

> [!DEFINE] Foundation
> One of the four piles in Solitaire, where a suit is built from ace up to king.

```drawing jsc:desktop 97 Solitaire on Frames XP.
{"system":"jsc:frames_xp","windows":[{"program":"jsc:solitaire","x":60,"y":20,"w":240,"h":170}]}
```

Table: Points in Solitaire

| Move | Points |
| --- | --- |
| Waste to tableau | 5 points |
| Turn over a card | 5 points |
| To a foundation | 10 points |
| From a foundation back to the tableau | minus 15 points |
| Waste back to the stock | minus 100 points |

The window shows the score and the moves, and it says "You win" when the game is done. The New button starts another game.

## Snake

Snake runs on a grid of 20 by 12 cells. You eat the food to grow, and each food is worth 10 points. The snake starts at a length of 4. Press an arrow key to start.

The speed sets how many ticks pass between two steps. A tick is the game's beat, and 20 ticks make a second ([](jsc:units_and_ticks)).

```drawing jsc:desktop 97 Snake on Frames 95.
{"system":"jsc:frames_95","windows":[{"program":"jsc:snake","x":60,"y":20,"w":220,"h":170}]}
```

{{table}} shows the speeds of Snake.

Table: Speeds of Snake

| Speed | A step every |
| --- | --- |
| Slow | 6 ticks |
| Normal | 4 ticks |
| Fast | 2 ticks |

With walls on, running into a wall ends the game. With walls off, the grid wraps round, and only running into yourself ends the game. The window shows the score, the best score and the length, and it says "Game over" when you lose.

## Kubiki

Kubiki is the falling blocks. Pieces of four squares, in seven shapes, fall into a well 10 cells wide and 20 deep. You slide and turn each piece as it falls, so the pieces fill rows. A row filled from wall to wall is cleared, and the rows above it drop. The game ends when a new piece has no room at the top. Press an arrow key to start.

```drawing jsc:desktop 97 Kubiki on Frames 10.
{"system":"jsc:frames_10","windows":[{"program":"jsc:kubiki","x":80,"y":10,"w":200,"h":220}]}
```

{{table}} shows the keys of Kubiki:

Table: The keys of Kubiki

| Key | What it does |
| --- | --- |
| Left and right arrows | Slide the piece a cell |
| Up arrow | Turn the piece; Z turns it the other way |
| Down arrow | Push the piece down a row |
| Space | Drop the piece where it lands |
| P, M, N | Pause, music off or on, new game |

Rows cleared together are worth more:

Table: Points in Kubiki

| Rows cleared at once | Points |
| --- | --- |
| 1 | 100 times the level plus 1 |
| 2 | 300 times the level plus 1 |
| 3 | 500 times the level plus 1 |
| 4 | 800 times the level plus 1 |
| A row pushed down | 1 |
| A row dropped | 2 |

Every 10 rows cleared make a level, and each level the pieces fall faster. The Shadow button shows where the piece would land. While a game runs, the computer plays its tune, Korobeiniki: through a sound card in four voices, or beeped by the speaker in the case on a machine without one. The Music button, or M, turns it off.

The tune comes from the computer itself, so it plays while the game is open on a monitor too, and keeps playing when you step away from the screen. It goes quiet when no player is near enough to see the game, and comes back when one is: from where the game has got to, not from the start.

> [!SEE] jsc:programs, jsc:units_and_ticks
