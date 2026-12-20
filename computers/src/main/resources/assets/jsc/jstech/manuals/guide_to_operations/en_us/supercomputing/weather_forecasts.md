---
section: supercomputing
order: 20
icon: jsc:supercomputer_rack
---
# Weather forecasts

The Weather program shows the world's weather days ahead: each day's sky, when the rain or the thunder comes and goes, and how sure the forecast is of it. How far it sees depends on the computer that works it out.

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

The Forecast tab shows a card for each day: its number, the sky's picture, what it does ("Rain 09:00 to 16:40") and how sure. Under them, the reach table marks the one you have now. The Today tab lists today's spells and the world events the forecast sees coming. The Settings tab says which supercomputer works it out, with how many nodes, and whether it runs on its own every few minutes; "Run now" sends a WEATHER job at once.

A forecast made by a supercomputer is kept by the network: every computer on it shows the same forecast until it runs out, and a site can show today's weather from it ([](jsc:top500)).

Thunder is when tridents with Channeling call lightning and creepers get charged: the forecast tells you the day.

> [!PROBLEM] The window says "The weather is held still".
> The world's weather cycle is off: the weather stays as it is, and the forecast says so.

> [!SEE] jsc:slurry, jsc:supercomputers
