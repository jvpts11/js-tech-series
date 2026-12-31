---
section: iql_recipe_list
order: 415
---
# Throw the excess away

A quarry never asks whether you want more cobblestone. Left alone, it fills every server you have, and then nothing else fits: each thing that tries to come in is refused, and the log of the network keeps one line for all those refusals, with how many there were. A job that destroys what is over a level keeps the room for what you care about.

> [!WARNING] DROP destroys items for good. Nobody is asked, and there is nowhere to get them back from.

```table
{"caption": "Lines that throw the excess away", "rows": [[{"words": "Every 5 minutes, destroy 1,000 while above 10,000"}, {"literal": "CREATE JOB tidy AS DROP 1000 cobblestone IF qty > 10000 EVERY 5m"}], [{"words": "Destroy 2,000 each time the stock passes 10,000"}, {"literal": "CREATE JOB tidy AS DROP 2000 cobblestone WHEN qty(cobblestone) > 10000"}]]}
```

1. Install the Automation Engine on the Mainframe, which keeps the jobs ([](jsc:automation_engine)).
2. Type the statement alone first, with a small number, as in `iql DROP 1 cobblestone`. The reply says what was destroyed.
3. Type the job, with iql in front. The reply reads "job tidy created".

The first line is the one for a quarry: it looks at the stock again and again, and destroys a little each time until the level is reached. Give it a number larger than what comes in during those minutes, or the stock goes on growing. The second fires once, as the stock passes the level, and not again until it has fallen below and passed it once more.

Before you destroy anything, see whether the items have another use. A job may craft them into something smaller, or send them out through a bus to a machine that wants them ([](jsc:iql_jobs)).

## If something goes wrong

> [!PROBLEM] The stock goes on growing with the job running.
> More comes in than the job destroys. Raise the number after DROP, or run it more often.

> [!PROBLEM] The network says it has no room, and the job runs.
> Another item fills it. Type `iql QUERY items ORDER BY qty DESC` to see what there is most of.

> [!SEE] jsc:insert_delete_move_drop, jsc:iql_jobs, jsc:recipe_keep_stock
