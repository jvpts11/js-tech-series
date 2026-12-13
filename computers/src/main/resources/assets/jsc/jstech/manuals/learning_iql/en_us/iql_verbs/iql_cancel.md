---
section: iql_verbs
order: 375
---
# CANCEL

CANCEL calls off Operations that are still in flight. A called-off Operation ends as DISCARDED: it hands back what it held and frees what it had reserved. One that has already ended is left as it ended.

```iql cancel.iql
QUERY operations
CANCEL 3f2a9c1b
CANCEL * WHERE item = piston AND state = waiting
CANCEL * LIMIT 5
CANCEL *
```

- After CANCEL, type the id of one Operation, as QUERY operations shows it in its id column.
- With *, CANCEL calls off every Operation in flight that the WHERE keeps. The WHERE reads the columns of the operations table: id, verb, state, item, moved, requested and priority.
- LIMIT stops after that many.
- CANCEL * with no WHERE calls off every Operation in flight, so look at QUERY operations first.
- A script or a job can run CANCEL too, which a job can use to clear Operations that are stuck.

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
> Type QUERY operations and copy the id from its id column. An Operation that has ended cannot be called off.

> [!PROBLEM] CANCEL * called off more than you meant.
> Nothing called off comes back by itself. Type again the statements that started them, and next time try the WHERE on QUERY operations first: it shows the same rows that CANCEL * would take.

> [!SEE] jsc:operation_states, jsc:query_and_select
