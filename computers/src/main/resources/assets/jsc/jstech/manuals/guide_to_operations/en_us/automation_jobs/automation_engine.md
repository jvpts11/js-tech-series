---
section: automation_jobs
order: 152
icon: jsc:mainframe
---
# The Automation Engine and jobs

Some work should happen by itself, so you do not have to watch it: restock an item when the network runs short, or move items every hour. A job is a saved statement of IQL, the network's query language, with a trigger that says when the statement runs. The Automation Engine is the service that keeps the network's jobs and fires them on time, or when a condition holds.

> [!DEFINE] Job
> A saved IQL statement that the network runs by itself, at a set time or when a condition holds.

> [!DEFINE] Automation Engine
> The Mainframe's service that keeps the jobs and fires them. It has no window of its own.

You need three things: a Mainframe with a system, an engine running on it, which every new Mainframe has ([](jsc:engines)), and the Automation Engine. The Automation Engine is made by Red Cap and comes on a CD. You find it in the chests of abandoned buildings of the Legacy era ([](jsc:abandoned_buildings)), or a Programmer sells it ([](jsc:computer_villagers)).

Install the Automation Engine on the Mainframe, as you install any service ([](jsc:mainframe_services)). It has no on or off switch of its own. It fires jobs while it is installed and the Mainframe is running, with a valid build and power on. If you prefer a window to a prompt, the Automation Manager writes the jobs for you ([](jsc:automation_manager)).

If the Mainframe is off, the jobs stay in the list and none of them fires. Turn the Mainframe back on, and they fire again.

## Triggers

You give a trigger after EVERY, with an interval, or after WHEN, with a condition. The Automation Engine checks the jobs every 10 ticks, which is half a second.

> [!DEFINE] Trigger
> The part of a job that says when it fires: an interval after EVERY, or a condition after WHEN.

EVERY fires the job again after each interval. The first check only starts the count, so a new EVERY job waits one full interval before its first run.

WHEN fires the job on the rising edge of its condition: the moment the condition turns from false to true. It does not fire again while the condition stays true. A condition that is already true at the first check fires the job once, at that check.

> [!DEFINE] Rising edge
> The moment a condition turns from false to true. A WHEN job fires once for each such moment.

{{table}} shows what a WHEN condition can test.

Table: What a WHEN can test

| Condition | It is true while |
| --- | --- |
| `qty(iron_ingot) < 64` | The network holds fewer than 64 of the item. |
| `clock = '02:00'` | The world's clock reads that minute, so the job runs once a day. |
| `weekday = 'Sunday'` | It is that day of the world's week. Join it to a clock with AND. |
| `forecast(iron_ingot, 2) < 64` | A loaded forecasting model expects fewer than 64 of the item in that many days ([](jsc:ai_forecasts)). |

The operators are =, ==, !=, <, >, <=, and >=. An item name without a colon means minecraft:, so iron_ingot is minecraft:iron_ingot. A modded item needs its full name, with its mod's name before the colon.

WHEN EVENT waits for a world event the network sees: WHEN EVENT mymod:solar_storm COMING fires as the network first sees it coming, which needs a machine on the network that is the event's instrument; UNDER WAY fires as it begins where the network stands; ENDED fires as it ends. Name the event by its id, or by the part after the colon. WHEN ERA standard REACHED and WHEN TIER t3 REACHED fire once, as the team that owns the network reaches that era of hardware or that industrial tier.

```iql storm_shelter.iql
CREATE JOB shelter AS SET BUS 'Ore in' OFF WHEN EVENT mymod:solar_storm COMING
```

Table: Forms of a duration

| Form | Meaning | Ticks |
| --- | --- | --- |
| `30s` | 30 seconds | 600 |
| `5m` | 5 minutes | 6,000 |
| `1h` | 1 hour | 72,000 |
| `100t` | 100 ticks | 100 |
| `30` | 30 seconds, a bare number | 600 |

The unit letters are s for seconds, m for minutes, h for hours and t for ticks. A number with no letter counts seconds. There are 20 ticks in a second.

## Writing a job

1. Install the Automation Engine on the Mainframe.
2. At the prompt of a computer on the network, type a CREATE JOB line, as the listing shows.
3. Press [[Enter]]. The answer ends with "created" and names the job.
4. Check the job in the Automation Manager, or under the Programs heading of a Mainframe on MC-NET.

```iql keep_iron.iql
CREATE JOB keep_iron AS CRAFT 64 iron_ingot EVERY 5m
```

Write the name, then AS and the statement the job runs, then EVERY with a duration or WHEN with a condition. Names are up to 64 characters long. Type the statement alone first, after iql: if it does what you want by hand, the job does it too. DROP JOB followed by the name removes a job. The IQL book explains the job statements in full ([](jsc:iql_jobs)).

## Watching the jobs

On a computer with a desktop, the Automation Manager lists the jobs, and you pause and resume them there ([](jsc:automation_manager)). On a Mainframe that runs MC-NET, the Programs heading of the screen lists the network's engine first, then each job with its trigger and its state ([](jsc:interactor_screen)). {{table}} shows the states.

Table: States of a job

| State | What it means |
| --- | --- |
| `active` | The Automation Engine is running, so the job can fire. |
| `idle` | The Automation Engine is not running, so the job does not fire. |
| `paused` | The job is paused, and it does not fire until it is restarted. |

Under that heading, select a row and use the buttons over the list. Stop and Start act on the network's engine. On a job, End pauses it and Restart sets it going again.

## Pausing and restarting

Pausing a job keeps it in the list and stops it from firing. Restarting a job resumes it, and an EVERY job counts its interval again from now. DROP JOB removes the job and its pause with it.

## Timed backups

A backup you give an hour in the Backup Console is a job here too, named backup_ and the backup's name, such as backup_Nightly: it runs BACKUP Nightly WHEN clock = '02:00'. The console makes it, changes it and drops it with the backup, so change the hour in the console rather than here ([](jsc:backups)).

## If something goes wrong

> [!PROBLEM] It says "jobs are kept by the Automation Engine; install it on the Mainframe first".
> Install the Automation Engine on the Mainframe, then type the job again.

> [!PROBLEM] The job is active, and nothing happens when it should fire.
> The Mainframe has no engine running to carry out the statement. Start one in the Services tab of the Network Manager ([](jsc:engine_services)). If an engine runs, type the job's statement yourself, after iql: the prompt says what is wrong with it.

> [!PROBLEM] It says "CREATE JOB needs a trigger: EVERY <duration> or WHEN <condition>".
> Add EVERY with a duration, or WHEN with a condition, at the end of the line.

> [!PROBLEM] It says "CREATE JOB needs a body before its trigger".
> Write the statement between AS and EVERY or WHEN.

> [!PROBLEM] It says "CREATE JOB trigger needs a value".
> Write the duration or the condition after EVERY or WHEN.

> [!PROBLEM] It lists what CREATE makes: a DATABASE, a TABLE, a VIEW, a PROCEDURE, a JOB and more.
> The word after CREATE is none of them. For a job, write JOB.

> [!PROBLEM] It says that CREATE JOB needs a name and an AS body, or "expected AS after the job name".
> Write CREATE JOB, the name, then AS and the statement. The name is one word.

> [!PROBLEM] It says "a name is at most 64 characters long".
> Choose a shorter name, of no more than 64 characters.

> [!PROBLEM] A job made in IQL with a bad interval never fires.
> IQL does not check an EVERY duration when you type the job, so a bad one never fires. Write a number with an optional unit: s, m, h or t, such as 30s or 100t.

> [!PROBLEM] A job is listed as paused.
> Restart it with the > control in the Automation Manager, or with Restart under the Programs heading of MC-NET.

> [!PROBLEM] A WHEN job fired once and never again.
> It fires as its condition turns true. If the job did not change that, such as a craft that was short of ingredients, the condition stays true and nothing fires. Use EVERY for work that must be tried again and again.

> [!PROBLEM] The job fires, but nothing moves.
> The job runs as ordinary Operations. Look at the Operations it started ([](jsc:operations)), where each one shows its status.

> [!SEE] jsc:automation_manager, jsc:engines, jsc:operations
