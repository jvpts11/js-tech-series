---
section: supercomputing
order: 10
icon: jsc:supercomputer_rack
---
# Slurry, the job queue

Everything a supercomputer works on is a job in Slurry's queue: a weather forecast, LINPACK for the TOP500, the imaging of a seismic survey, a big query. You send the job; Slurry gives it nodes, starts it when that many are free, and tells you how far it is. So first of all you need a supercomputer on your network, with its nodes switched on ([](jsc:supercomputers)).

> [!DEFINE] Job
> One piece of work for a supercomputer: its kind, the nodes it takes, and how much there is to do.

> [!DEFINE] Backfill
> Starting a small job past a big one that waits for nodes, so no node stands idle.

## Sending a job

Some programs send their own: the Weather program, the Seismic Survey Station and a big query each put a job in the queue for you. You send and follow jobs yourself in two ways:

1. In the Cluster Manager, on a Cluster Management Computer ([](jsc:cluster_manager)). Its Jobs tab lists the queue, holds, releases and cancels a job, and Submit job... sends a new one.
2. At the prompt of any Linux computer of the network with the slurry package installed ([](jsc:programs)). The commands of {{table}} do the same, all but holding a job.

Table: Slurry at the prompt

| Command | What it does |
| --- | --- |
| sbatch weather [days] [--on name] | Sends a weather forecast that many days ahead. With no number it looks five days ahead, on 8 nodes ([](jsc:weather_forecasts)). |
| sbatch hpl [--on name] | Sends LINPACK. |
| sbatch seismic <survey> [--on name] | Images a survey by its number. |
| sbatch train <model> <dataset> [nodes] [--on name] | Trains a model on a dataset, on 16 nodes unless you say how many. The model goes by its name, wherever on the network its file is; the dataset by its file's path on the computer you type at. |
| squeue | Lists every job: its number, kind, nodes, state, time and what it works on. |
| scancel <job> | Cancels a job. |

The name after --on is the supercomputer's, such as SC-1. Without it, the job goes to the first one of the network. sbatch answers "Submitted batch job" and the job's number, and from then on squeue shows it.

## What a job can be

Table: What a job can be

| Kind | What it does | Nodes |
| --- | --- | --- |
| WEATHER | Works out the weather days ahead ([](jsc:weather_forecasts)) | as many as asked, up to 48 |
| HPL | LINPACK, which ranks the machine on the TOP500 ([](jsc:top500)) | the whole machine |
| SEISMIC | Images a seismic survey, layer by layer ([](jsc:seismic_survey_station)) | by the square: 4 to 48 |
| IQL | A query of a million rows or more, split across the nodes ([](jsc:parallel_queries)) | up to 32 |
| TRAIN | Trains an artificial intelligence model across the nodes and their graphics cards ([](jsc:ai_datasets)) | as many as asked |

## How the queue moves

Jobs start in the order they were sent. A job that does not fit lets a smaller one behind it start first. LINPACK takes the whole machine: it waits for every node to be free, and nothing behind it starts until it does.

A job runs as fast as its nodes: the speed of each ready node (its Rpeak, times 0.7 for what it really reaches) times how many it holds. Nodes busy in a job are counted on the HBW Interface; a node that leaves the machine slows the job down. The nodes a job holds work flat out, so their racks heat: without the Supercomputer Rack's liquid cooling a hot rack slows its nodes, and one that overheats switches them off until it cools.

A held job keeps its place and its progress; released, it goes on where it stopped. The queue is kept with the world, and lists the last 20 finished jobs with the others.

## If something goes wrong

When a job is not taken, sbatch says "Batch job submission failed" and why, and the Cluster Manager gives the same reason.

> [!PROBLEM] The reason starts with "Nodes needed".
> The machine has fewer nodes than the job needs, or fewer of them on. The line says how many of each. Send the job to a bigger machine with --on, add nodes, or ask for less: a forecast of fewer days, a TRAIN on fewer nodes.

> [!PROBLEM] The reason is "No node of the machine is up".
> LINPACK measures the machine as it is, and nothing of it is running. Switch its nodes on, with a system on each.

> [!PROBLEM] A TRAIN is not taken.
> There is no model of that name on the network, or no dataset at that path on your computer; or the model learned all of that dataset already, and needs more samples in it. The same model on the same dataset is not taken twice either, while the first job waits or runs.

> [!PROBLEM] The command is not found.
> The computer does not run Linux, or has no slurry package. Install it from the Mirror, or from its USB stick ([](jsc:programs)).

> [!PROBLEM] A job stays waiting, and squeue says how many of its nodes are ready.
> Fewer nodes are up than the job asked for. Switch the others on, or cancel it and send a smaller one.

> [!PROBLEM] A job says FAILED.
> The HBW Interface of its supercomputer was broken. Placed again it is a new machine, so send the job once more.

> [!SEE] jsc:supercomputers, jsc:hbw_interface, jsc:server_groups
