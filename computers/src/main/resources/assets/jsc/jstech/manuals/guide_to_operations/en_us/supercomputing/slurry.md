---
section: supercomputing
order: 10
icon: jsc:supercomputer_rack
---
# Slurry, the job queue

Everything a supercomputer works on is a job in Slurry's queue: a weather forecast, LINPACK for the TOP500, the imaging of a seismic survey, a big query. Each job asks for some nodes; Slurry starts it when that many are free.

> [!DEFINE] Job
> One piece of work for a supercomputer: its kind, the nodes it takes, and how much there is to do.

> [!DEFINE] Backfill
> Starting a small job past a big one that waits for nodes, so no node stands idle.

Jobs start in the order they were sent. A job that does not fit lets a smaller one behind it start first. LINPACK takes the whole machine: it waits for every node to be free, and nothing behind it starts until it does.

A job runs as fast as its nodes: the speed of each ready node (its Rpeak, times 0.7 for what it really reaches) times how many it holds. Nodes busy in a job are counted on the HBW Interface; a node that leaves the machine slows the job down. The nodes a job holds work flat out, so their racks heat: without the Supercomputer Rack's liquid cooling a hot rack slows its nodes, and one that overheats switches them off until it cools.

Table: What a job can be

| Kind | What it does | Nodes |
| --- | --- | --- |
| WEATHER | Works out the weather days ahead ([](jsc:weather_forecasts)) | as many as asked |
| HPL | LINPACK, which ranks the machine on the TOP500 ([](jsc:top500)) | the whole machine |
| SEISMIC | Images a seismic survey, layer by layer ([](jsc:seismic_survey_station)) | by the square: 4 to 48 |
| IQL | A query of a million rows or more, split across the nodes ([](jsc:parallel_queries)) | up to 32 |

You send and follow jobs in two ways. In the Cluster Manager, the Jobs tab lists the queue, holds, releases and cancels a job, and sends a new one ([](jsc:server_groups)). At a Linux prompt with the slurry package installed, the commands below do the same.

Table: Slurry at the prompt

| Command | What it does |
| --- | --- |
| sbatch weather [days] [--on name] | Sends a weather forecast. |
| sbatch hpl [--on name] | Sends LINPACK. |
| sbatch seismic <survey> [--on name] | Images a survey by its number. |
| squeue | Lists every job: its number, kind, nodes, state, time and what it works on. |
| scancel <job> | Cancels a job. |

A held job keeps its place and its progress; released, it goes on where it stopped.

> [!PROBLEM] sbatch says "the job was not taken".
> The machine has fewer ready nodes than the job needs, or there is nothing to work on (no such survey).

> [!SEE] jsc:supercomputers, jsc:hbw_interface, jsc:server_groups
