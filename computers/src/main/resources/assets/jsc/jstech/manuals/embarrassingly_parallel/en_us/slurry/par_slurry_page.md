---
section: par_slurry_parts
order: 610
---
# Jobs in the queue

A job asks for nodes; Slurry starts it when that many are free, in the order the jobs came. A job that does not fit lets a smaller one behind it go first, so no node stands idle. LINPACK wants the whole machine: it waits for every node, and holds back what comes after it.

Table: Slurry at a Linux prompt

| Command | What it does |
| --- | --- |
| sbatch weather [days] | Sends a weather forecast. |
| sbatch hpl | Sends LINPACK for the TOP500. |
| sbatch seismic <survey> | Images a seismic survey. |
| squeue | Lists the queue. |
| scancel <job> | Cancels a job. |

The Cluster Manager's Jobs tab does the same with buttons: Hold keeps a job's place and progress, Release lets it go on, Cancel ends it.

A job runs as fast as the nodes you give it. Twice the nodes, half the time: that is why the problem is called embarrassingly parallel.
