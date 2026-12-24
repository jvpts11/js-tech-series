---
section: library_toolkit
order: 466
---
# Calendar and Stopwatch

Calendar reads the world's calendar where the machine stands, so your program can do something at noon, once a week or only in winter. A Stopwatch times a stretch of your program. Both live in System.Utils: write using System.Utils.\*; at the top of the file. They came with Sigma# 3 ([](jsc:sigma_version_three)).

{{table}} shows the members of Calendar:

Table: Calendar members

| Member | What it gives |
| --- | --- |
| `Calendar.Hour, Calendar.Minute` | The time the clock shows, the hours from 0 to 23. A day starts at six in the morning. |
| `Calendar.Day, Calendar.Week, Calendar.Year` | Which day, week and year of the world it is, counted from 0. |
| `Calendar.DayOfWeek, Calendar.DayOfSeason` | The day within the week, from 0 to 6, and within the season, from 0. |
| `Calendar.Season` | spring, summer, autumn or winter, as text. |

A season lasts 28 days unless the server says otherwise.

A Stopwatch times a stretch of your program with these members:

Table: Stopwatch members

| Member | What it gives |
| --- | --- |
| `Stopwatch.Start()` | A stopwatch started now. |
| `Stopwatch.Ticks` | The world ticks gone by since it started. A second is 20 ticks. |
| `Stopwatch.Credits` | The credits your program spent since it started. |
| `Stopwatch.Restart()` | Starts it again from now. |

These lines find out what a method of your own costs. Report stands for that method:

```sgs Timing.sgs
Stopwatch watch = Stopwatch.Start();
Report();
Console.PrintLine("The report cost " + watch.Credits + " credits");
```

> [!DEFINE] Credit
> A unit of a program's work: an instruction costs one, and asking the machine costs more.

## If something goes wrong

> [!PROBLEM] Stopwatch.Ticks stays at 0 ticks.
> Your program has not let a tick go by: the clock moves between ticks, not inside one.

> [!PROBLEM] The hour is not the one you see in the sky.
> The calendar is the one of the place the machine stands in: another dimension may keep a clock of its own.

> [!SEE] jsc:numbers_and_time, jsc:credits_per_tick
