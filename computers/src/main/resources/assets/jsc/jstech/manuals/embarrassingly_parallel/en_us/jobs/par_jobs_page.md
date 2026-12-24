---
section: par_jobs_parts
order: 620
---
# What jobs do

A supercomputer is only as useful as what you ask of it. Here is what there is to ask.

## The weather

A WEATHER job works out the world's weather days ahead: five on eight nodes, ten on forty-eight. The forecast is right; what falls with the days is how sure it is. The network keeps it, and the Weather program of every computer shows it. Its Settings tab has a "Run now", and can send the job by itself every few minutes ([](jsc:weather_forecasts)).

{{table}} shows what a supercomputer adds.

Table: How far it sees

| Worked out on | Reach |
| --- | --- |
| A computer alone | 6 hours |
| A server | 1 day |
| 8 nodes | 5 days |
| 48 nodes | 10 days |

## LINPACK

An HPL job runs LINPACK for three minutes on the whole machine and puts it on the server's TOP500 list by its Rmax. It makes nothing and crafts nothing: it is how you find out whether yours is bigger than your neighbour's. First place earns you the advancement "Number One" ([](jsc:top500)).

## Big queries

An IQL query of a million rows or more runs as a job split across up to 32 nodes, by itself: you type the query as ever, and your prompt says how long it takes. EXPLAIN shows the plan and how long it takes here against the Mainframe alone ([](jsc:parallel_queries)).

> [!SEE] jsc:weather_forecasts, jsc:top500, jsc:parallel_queries
