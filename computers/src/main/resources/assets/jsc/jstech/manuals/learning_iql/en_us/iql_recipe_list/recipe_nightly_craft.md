---
section: iql_recipe_list
order: 412
icon: jsc:mainframe
---
# Craft on an interval, or every night

This recipe has the network craft an item again and again, without you. You choose when: with a gap between each craft, such as every hour, or at a time of the world's day, such as two in the morning. Either way it is a job, a statement the network runs by itself ([](jsc:iql_jobs)).

Table: What the recipe needs

| Need | What it takes |
| --- | --- |
| Program | The Automation Engine installed on the Mainframe, and the Mainframe on |
| Engine | An engine running on the Mainframe, whichever it is |
| Pattern | A pattern for the item on the network, and a Crafting Computer that can make it |

1. Install the Automation Engine on the Mainframe ([](jsc:automation_engine)).
2. Make sure the network holds a pattern for the item ([](jsc:patterns)).
3. Type the craft alone at a prompt, such as iql CRAFT 64 torch, to see that the network can make it.
4. Type the job at the prompt, with iql in front and its number and its trigger.
5. Look for it in the Automation Manager, or with iql QUERY jobs.

```table
{"caption": "Lines for a job", "rows": [[{"words": "Craft 64 torches every hour"}, {"literal": "CREATE JOB torch_hourly AS CRAFT 64 torch EVERY 1h"}], [{"words": "Craft 64 torches every night at two"}, {"literal": "CREATE JOB torch_nightly AS CRAFT 64 torch WHEN clock = '02:00'"}]]}
```

EVERY counts game ticks, so it measures time played with the world loaded, not the time of day. The first run comes one interval after you make the job. WHEN clock reads the world's clock, as 'HH:MM', and fires once a day. If players sleep through that minute, the clock never shows it, and that night has no craft. Choose an hour outside the night when that matters, or use EVERY.

A job fires only while the Automation Engine is installed and the Mainframe is on. What it missed while the Mainframe was off is not made up for later.

The Automation Manager makes the first kind of job with a form, called Batch Craft. Its field is labelled Every (30s), and it takes a duration such as 30s or 5m ([](jsc:automation_manager)).

Table: Forms of a duration

| Written | Ticks | Seconds |
| --- | --- | --- |
| `100t` | 100 | 5 |
| `30s` | 600 | 30 |
| `5m` | 6,000 | 300 |
| `1h` | 72,000 | 3,600 |

A bare number counts seconds. A letter after the number changes the unit: s for seconds, m for minutes, h for hours and t for ticks. There are 20 ticks in a second.

Always write the number of items. A CRAFT with no number asks the network for as much as it can make, every time the job runs. To stop crafting once there is enough, add an IF, as in CRAFT 64 torch IF qty < 1000 ([](jsc:recipe_keep_stock)).

## If something goes wrong

> [!PROBLEM] The reply reads "no pattern crafts Torch".
> The network holds no pattern for the item. Give it one first ([](jsc:patterns)).

> [!PROBLEM] The reply reads "unknown item: torches".
> Use the item's id, such as torch, or its name in quotes, "Torch".

> [!PROBLEM] The reply reads "the network has no running Mainframe".
> Turn the Mainframe on. The job's craft cannot start without it.

> [!PROBLEM] The reply reads "jobs are kept by the Automation Engine; install it on the Mainframe first".
> Install the Automation Engine on the Mainframe ([](jsc:automation_engine)).

> [!PROBLEM] The Automation Manager says "Batch Craft needs an item and a valid interval (e.g. 30s, 5m)."
> Fill in the item, and an interval above zero such as 30s or 5m.

> [!PROBLEM] The job is in the list, and it never crafts.
> The interval or the clock may be written wrong: a job is saved without a check of its trigger. Compare it with the lines of this page, with a clock of two digits on each side, such as 02:00.

> [!SEE] jsc:iql_jobs, jsc:automation_manager, jsc:how_autocrafting_works, jsc:asking_for_a_craft
