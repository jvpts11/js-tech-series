---
section: system_v_software
order: 352
---
# Playing Snake at the terminal

UNIX System V comes with Snake, and there is nothing to install: type snake at the prompt. On a Vintage computer UNIX has no desktop, so the game takes the whole terminal instead of opening a window.

The arena is drawn in characters, with a frame round it. Your snake is green, its head brighter, and the food is red. Eat the food to grow and score: each piece is worth 10 points, and more as the snake gets longer. The game ends when the snake runs into a wall or into itself.

1. Type snake and press [[Enter]].
2. Press an arrow to start. The snake then goes on by itself, and you only turn it.
3. When it says "Game over", press [[N]] for another game, or [[Q]] to leave.

Table: The keys

| Key | What it does |
| --- | --- |
| The arrows, or W, A, S and D | Turn the snake. The first one starts the game. |
| N | Start a new game. |
| Q, F3 or Esc | Leave the game and give the terminal back to the prompt. |

The line above the arena shows your score and your best score since you started the game. The best score is not kept once you leave.

```command
id: jsc:command/unix/snake
```

> [!SEE] jsc:kubiki, jsc:games, jsc:system_v_overview
