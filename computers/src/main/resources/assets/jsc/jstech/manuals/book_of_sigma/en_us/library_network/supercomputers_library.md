---
section: library_network
order: 452
---
# Supercomputers: the TOP500 list and the weather

Your program reads the server's TOP500 list, the supercomputers that ran LINPACK ranked by their speed ([](jsc:top500)), and today's weather as your network's forecast sees it ([](jsc:weather_forecasts)).

Table: Supercomputers members

| Member | What it does |
| --- | --- |
| `Supercomputers.Top500` | The list, first place first, as a list of Top500Entry. Reading it costs for each line. |
| `Supercomputers.WeatherToday` | Today's weather in words, as the network's latest forecast says it; clear when there is none. |

## What a Top500Entry holds

Table: Fields of Top500Entry

| Field | What it holds |
| --- | --- |
| `Top500Entry.Rank` | Its place on the list, from 1. |
| `Top500Entry.System` | The supercomputer's name. |
| `Top500Entry.Owner` | The player whose machine it is. |
| `Top500Entry.Network` | The network it stands on. |
| `Top500Entry.Nodes` | How many nodes ran LINPACK. |
| `Top500Entry.Era` | The era of its nodes. |
| `Top500Entry.Rmax` | The speed LINPACK measured, in petaflops, as 1.25 PF. |
| `Top500Entry.Power` | What it drew while it ran, in kilowatts, as 48 kW. |

## If something goes wrong

> [!PROBLEM] Supercomputers.Top500 is empty.
> No supercomputer on the server has run LINPACK yet. Send one with sbatch hpl.

> [!SEE] jsc:top500, jsc:weather_forecasts
