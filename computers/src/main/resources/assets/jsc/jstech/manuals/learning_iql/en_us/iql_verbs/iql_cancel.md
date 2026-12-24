---
section: iql_verbs
order: 375
---
# CANCEL

CANCEL calls off Operations that are still in flight. A called-off Operation ends as DISCARDED: it hands back what it held and frees what it had reserved. One that has already ended is left as it ended. Use it when you asked for the wrong item, or for far too much of it.

```iql cancel.iql
QUERY operations
CANCEL 3f2a9c1b
CANCEL * WHERE item = piston AND state = waiting
CANCEL * LIMIT 5
CANCEL *
```

- After CANCEL, type the id of one Operation, as QUERY operations shows it in its id column. The first six characters are enough. CANCEL OPERATION and the id is the same.
- With *, CANCEL calls off every Operation in flight that the WHERE keeps. The WHERE reads the columns of the operations table: id, verb, state, item, moved, requested and priority.
- LIMIT stops after that many.
- CANCEL * with no WHERE calls off every Operation in flight, so look at QUERY operations first.
- A script or a job can run CANCEL too, which a job can use to clear Operations that are stuck.

At the prompt, the id is the first word of each line. The columns of your choice come with the longer form, such as QUERY id, item, state FROM operations.

Table: The replies of CANCEL

| Reply | What it means |
| --- | --- |
| `cancelled <verb> <item>` | That Operation is called off. |
| `cancelled <n> operations` | CANCEL * called off that many. |
| `no operation in flight matches; QUERY operations lists them` | CANCEL * found nothing in flight that its WHERE keeps. |
| `no operation <id> in flight (see 'ops')` | No Operation in flight has that id. It may have ended already. |
| `operation <id> has already settled` | The Operation ended before it could be called off. |

## If something goes wrong

> [!PROBLEM] no operation <id> in flight (see 'ops')
> Look at QUERY operations, or at interac ops, and copy the id. An Operation that has ended cannot be called off.

> [!PROBLEM] CANCEL * called off more than you meant.
> Nothing called off comes back by itself. RETRY runs one of them again ([](jsc:operation_life)), and next time try the WHERE on QUERY operations first: it shows the same rows that CANCEL * would take.

> [!SEE] jsc:operation_states, jsc:query_and_select
