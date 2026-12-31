---
section: supercomputing
order: 70
icon: jsc:supercomputer_rack
---
# Big queries on the supercomputer

An IQL query that works through a million rows or more is a job for a supercomputer. The rows of every table it reads count, and so do the rows its joins make of them: three tables of 100 rows joined with nothing to match them make a million. When your network has one, the query is split across up to 32 of its nodes, which work at the same time, and you get in seconds an answer that one machine takes minutes over. This is a massively parallel plan, MPP. You do nothing for it: write the query as always ([](jsc:iql)).

While it runs, your prompt waits and says on which supercomputer it is, over how many nodes, as which job, and about how long it takes. It is an IQL job in Slurry's queue, like any other ([](jsc:slurry)).

Table: What a big query does

| Your network | What happens |
| --- | --- |
| Has a supercomputer with a node ready | The query runs across its nodes, on the supercomputer with the most free. It may read up to a million rows of joined tables. |
| Has none | The machine that runs it works it out alone, which takes much longer. It reads at most 100,000 rows of joined tables. |

A smaller query answers at once, on any network.

To see where a query would run, put EXPLAIN before it, as in `iql EXPLAIN QUERY COUNT(*) FROM shop.sales`. NextgreIQL and the Prophet Database have the word, at the prompt and in their studios; the Midsoft IQL Server and Prophet YourIQL do not. The plan names the supercomputer and the nodes, and says how long the query takes there against the Mainframe alone.

## If something goes wrong

> [!PROBLEM] A big query says it scans the rows on this machine alone.
> No supercomputer of the network has a node ready. Switch its nodes on, each with a system ([](jsc:supercomputers)).

> [!PROBLEM] The prompt waits longer than it said.
> Other jobs hold the nodes, and the query waits its turn. Type squeue to see them, or cancel one ([](jsc:slurry)).

> [!SEE] jsc:slurry
