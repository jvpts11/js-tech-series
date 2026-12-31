---
section: supercomputing
order: 20
icon: jsc:supercomputer_rack
---
# Weather forecasts

The Weather program shows you the world's weather days ahead: each day's sky, when the rain or the thunder comes and goes, and how sure the forecast is of it. How far it sees depends on the computer that works it out, and a supercomputer sees the furthest.

> [!DEFINE] Forecast
> The weather the world will have, worked out ahead from what drives it. It is right: what changes is how sure it is.

> [!DEFINE] Sure
> How likely a day comes as forecast. Each day a little of what is far ahead can still change, so the further a day, the less sure.

Table: How far it sees

| Worked out on | Reach |
| --- | --- |
| A computer alone | 6 hours ahead |
| A server | 1 day ahead |
| A supercomputer, 8 nodes | 5 days ahead |
| A supercomputer, 48 nodes | 10 days ahead |

Other numbers of nodes fall between these, and more than 48 nodes see no further.

## Getting the program

Weather comes with no system. Find its DVD in the abandoned buildings of the Standard era ([](jsc:abandoned_buildings)), buy it from a Programmer ([](jsc:computer_villagers)), or install it from the Mirror of the network by its name, weather ([](jsc:programs)). It runs on Frames 7 and later, and on the desktops of the other systems. Open it, and it shows what your computer sees by itself: nothing more is needed for a day or less.

## The window

The Forecast tab shows a card for each day: its number, the sky's picture, what it does ("Rain 09:00 to 16:40") and how sure. Under them, the reach table marks the computer that worked this one out; a supercomputer's run on another number of nodes gets a row of its own there. The Today tab lists today's spells and the world events the forecast sees coming.

The Settings tab says how the network works it out. To see days ahead:

1. Have a supercomputer on the network, with its nodes on ([](jsc:supercomputers)).
2. In Settings, type how many nodes it may take. Leave the supercomputer's name empty for the first one.
3. Press Run now. It sends a WEATHER job, which takes about five minutes, less on faster nodes ([](jsc:slurry)). Under the buttons you read the job's number, or why it was not taken.
4. To have it always fresh, turn Run on its own on, choose every how many minutes, and press Save.

A forecast made by a supercomputer is kept by the network: every computer on it shows the same forecast until it runs out, and a site can show today's weather from it ([](jsc:top500)).

Thunder is when tridents with Channeling call lightning and creepers get charged: the forecast tells you the day.

## If something goes wrong

> [!PROBLEM] The window says "The weather is held still".
> The world's weather cycle is off: the weather stays as it is, and the forecast says so.

> [!PROBLEM] The window says "Computed on this computer alone", though you have a supercomputer.
> No forecast of it is kept, or the last one ran out. Press Run now in Settings, and give it no more nodes than the machine has.

> [!PROBLEM] A day came different from the forecast.
> It was far ahead when you read it, and its sureness was low. Look again each day: the nearer the day, the surer.

> [!SEE] jsc:slurry, jsc:supercomputers
