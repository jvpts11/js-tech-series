---
section: par_slurry_parts
order: 610
---
# Jobs in the queue

A supercomputer does nothing on its own. You send it a job, and Slurry, JSC Technologies' job queue, finds it the nodes.

> [!DEFINE] Job
> One piece of work for a supercomputer: its kind, the nodes it takes, and how much there is to do.

A job asks for nodes; Slurry starts it when that many are free, in the order the jobs came. A job that does not fit lets a smaller one behind it go first, so no node stands idle. LINPACK wants the whole machine: it waits for every node, and holds back what comes after it.

You send your jobs in two ways: at the prompt of any Linux computer of the network with the slurry package installed, or in the Cluster Manager. {{table}} shows the commands.

Table: Slurry at a Linux prompt

| Command | What it does |
| --- | --- |
| sbatch weather [days] | Sends a weather forecast. |
| sbatch hpl | Sends LINPACK for the TOP500. |
| sbatch seismic <survey> | Images a seismic survey. |
| sbatch train <model> <dataset> | Trains a model on 16 nodes and their graphics cards ([](jsc:hal_uses_page)). |
| squeue | Lists the queue. |
| scancel <job> | Cancels a job. |

With more than one supercomputer on the network, end a line of sbatch with --on and the name of the one you want.

The Cluster Manager's Jobs tab does the same with buttons: Hold keeps a job's place and progress, Release lets it go on, Cancel ends it.

A job runs as fast as the nodes you give it. Twice the nodes, half the time: that is why the problem is called embarrassingly parallel.

> [!PROBLEM] sbatch says the job was not taken.
> The machine has fewer ready nodes than the job needs, or there is nothing to work on, such as a survey by that number. Type squeue to see what holds the nodes.

> [!SEE] jsc:slurry, jsc:cluster_manager
