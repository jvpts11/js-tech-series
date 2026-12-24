---
section: iql_saved_objects
order: 380
---
# Jobs, EVERY and WHEN

> [!DEFINE] job
> A statement that the network runs on its own, each time its trigger fires.

> [!DEFINE] tick
> One step of the game's clock. 20 ticks make one second.

A job is a statement that the network runs on its own. You give it a trigger: a time interval with EVERY, or a condition with WHEN. Each time the trigger fires, the statement runs again, with nobody at the keyboard. Use one to craft more of an item when it runs low, to empty a chest every few minutes, or to back a server up at night.

Jobs are kept by the Automation Engine, a service that you install on the Mainframe. It comes on a CD, found in abandoned buildings of the Legacy era or sold by a Programmer ([](jsc:automation_engine)). The Mainframe also needs an engine running, to carry the statements out. Any engine will do, NextgreIQL included: jobs do not depend on which one it is ([](jsc:iql_engines_overview)).

```iql jobs.iql
CREATE JOB restock AS SELECT 64 iron_ingot EVERY 30s
CREATE JOB low_gold AS SELECT 64 gold_ingot WHEN qty(gold_ingot) < 100
```

1. Type the statement alone first, after iql at a prompt. If it does what you want by hand, the job does it too.
2. Type CREATE JOB, a name, AS, the statement, then EVERY with a duration or WHEN with a condition.
3. Press [[Enter]]. The reply reads "job restock created".
4. Look at the job in the Automation Manager, which lists every job with its trigger ([](jsc:automation_manager)).

To have a job do several things, write them between braces with a semicolon after each, or save them as a procedure and let the job run that: CREATE JOB nightly AS EXEC restock EVERY 1h ([](jsc:iql_procedures)). They run in order, up to the first one that is refused. A job may also wait halfway: WAIT, WAIT FOR and WAIT UNTIL hold back the statements after them ([](jsc:operation_life)), and the job does not fire again until its last run is over.

```iql torches.iql
CREATE JOB torches AS { CRAFT 64 torch; WAIT FOR OPERATION @last; MOVE 64 torch FROM items TO porch } EVERY 10m
```

That job crafts the torches, waits for them to be made, and then sends them out through a bus called porch. A name is one word of at most 64 characters, and a new job with the name of an old one takes its place. The trigger word is the last EVERY or WHEN that stands outside quotes and braces. What a SELECT in a job brings goes to the Mainframe's own storage, since the job runs there.

## EVERY: a time interval

{{table}} shows how to write an interval.

Table: Writing a duration

| Written as | Means | Ticks |
| --- | --- | --- |
| `30` | 30 seconds, since a bare number counts seconds | 600 |
| `100t` | 100 ticks | 100 |
| `30s` | 30 seconds | 600 |
| `5m` | 5 minutes | 6,000 |
| `1h` | 1 hour | 72,000 |

The network checks the jobs every 10 ticks, so an interval is exact to about 10 ticks. The first check starts the clock, so a job does not fire at once: it waits one whole interval first. The count starts again when the world is loaded, and when you restart a paused job.

## WHEN: a condition

WHEN fires the job once, when its condition turns from false to true. It does not fire again while the condition stays true. A condition that is already true fires at the first check.

{{table}} shows what a condition can read. You compare it with =, !=, <, >, <= or >=, and join conditions with AND, OR and NOT.

Table: What a WHEN can read

| Field | What it holds |
| --- | --- |
| `qty(iron_ingot)` | How many of the item the network holds. Write the item by its id; damaged and enchanted copies are not counted. |
| `clock` | The world's clock, as 'HH:MM', such as '02:00'. |
| `weekday` | The day of the week, by its name, such as 'Sunday'. |
| `forecast(iron_ingot, 2)` | How many of the item a loaded forecasting model expects in that many days ([](jsc:ai_forecasts)). |

A WHEN with any other field never fires.

Instead of a condition, WHEN can wait for something that happens. {{table}} shows those forms, which fire the job once each time.

Table: What a WHEN can wait for

| Written as | When it fires |
| --- | --- |
| `WHEN EVENT mymod:solar_storm COMING` | The network sees that world event coming. A machine on the network has to be the event's instrument. |
| `WHEN EVENT mymod:solar_storm UNDER WAY` | The event begins where the network stands. |
| `WHEN EVENT mymod:solar_storm ENDED` | The event ends. |
| `WHEN ERA standard REACHED` | The team that owns the network reaches that era of hardware. |
| `WHEN TIER t3 REACHED` | The team reaches that industrial tier. |

An event is named by its id, or by the part after the colon. QUERY events lists the ones your network sees now, with their ids.

A CREATE JOB whose statement is SET BUS ... ON, with WHEN TIME BETWEEN two hours, does not make a job. It sets the hours of the bus instead ([](jsc:set_bus)).

## WHEN on the clock, and BACKUP

WHEN clock = '02:00' fires the job at two in the morning by the world's clock, once a day: the clock reads that minute only, so the condition turns true once. Add AND weekday = 'Sunday' to fire it on Sundays only. The days are Monday to Sunday, and the world's day, like its clock, starts at six in the morning.

BACKUP runs one of the Backup Service's jobs now, by its name: BACKUP Nightly. A backup you give an hour in the Backup Console is such a job, which the console makes for you ([](jsc:backups)).

```iql nightly.iql
CREATE JOB backup_Nightly AS BACKUP Nightly WHEN clock = '02:00'
```

## Seeing, pausing and dropping a job

The Automation Manager lists the jobs, pauses them, restarts them and deletes them ([](jsc:automation_manager)). On a Mainframe that runs MC-NET, they stand under the Programs heading of its screen ([](jsc:interactor_screen)), and in the studio, under Automation Agent in the Object Explorer ([](jsc:studio_explorer)). QUERY jobs lists them at any prompt, with their schedule, their state and their statement. A paused job stays in the list and does not fire until you restart it.

Type DROP JOB and the name to remove a job. {{table}} shows the replies.

Table: The replies for jobs

| Reply | What it means |
| --- | --- |
| `job <name> created` | The Automation Engine keeps the job, and fires it from now on. |
| `job <name> dropped` | The job no longer runs. |
| `no job named <name>` | No job has that name. |

A job's work is made of ordinary Operations, so you find it in the log with the rest ([](jsc:cancelling_and_the_log)).

## If something goes wrong

> [!PROBLEM] CREATE JOB needs a trigger: EVERY <duration> or WHEN <condition>
> Add EVERY and a duration, or WHEN and a condition, after the statement.

> [!PROBLEM] CREATE JOB needs a body before its trigger
> Put the statement before EVERY or WHEN.

> [!PROBLEM] CREATE JOB trigger needs a value
> Type the duration or the condition after the trigger word.

> [!PROBLEM] jobs are kept by the Automation Engine; install it on the Mainframe first
> Install the Automation Engine on the Mainframe, then create the job.

> [!PROBLEM] The job never fires, and no error appears.
> CREATE JOB does not check its trigger. An interval of zero, an interval such as 1.5s or 30 seconds, and a WHEN that does not read are all taken, and never fire. Compare yours with the tables of this page, and create the job again.

> [!PROBLEM] The job does not fire at all.
> Check that the Mainframe is on, that the Automation Engine is installed on it, that an engine is running, and that the job is not paused.

> [!PROBLEM] The job fires, and nothing happens.
> One of its statements is refused. The network's event log says which one, and why: "the job <name> stopped at statement <n>", with the reason after it ([](jsc:network_manager)). It is written once for each reason, not every time the job fires. Fix that statement and create the job again.

> [!PROBLEM] A WHEN job fired once and never again.
> Its condition is still true, so it cannot turn true again: a craft that was short of ingredients leaves the stock as low as it was. Use EVERY for work that must be tried again and again.

> [!PROBLEM] DROP JOB needs a name
> Type the name after DROP JOB.

> [!SEE] jsc:automation_engine, jsc:iql_procedures, jsc:set_bus
