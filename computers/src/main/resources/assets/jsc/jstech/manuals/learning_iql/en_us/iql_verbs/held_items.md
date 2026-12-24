---
section: iql_verbs
order: 377
---
# When items are held

Another Operation may hold the items a request needs: a lock ([](jsc:lock_unlock)), or a craft that reserved them. The items are on your network, but they are spoken for. You tell a request what to do then, with a word at its end.

{{table}} shows the choices.

Table: What a request does with held items

| Words | What happens | An example |
| --- | --- | --- |
| none | It waits the server's time, then ends RESOURCE_LOCKED. | `SELECT 64 iron_ingot` |
| `WAIT <time>` | It waits that long instead. | `SELECT 64 iron_ingot WAIT 5m` |
| `NOWAIT` | It fails at once. | `CRAFT 16 piston NOWAIT` |
| `SKIP LOCKED` | It takes what is free and ends COMPLETED_PARTIAL. | `SELECT 64 iron_ingot SKIP LOCKED` |

The server's time is 60 seconds, unless whoever runs the server changed it. You write a time as a number and a letter: 30s, 10m or 2h for seconds, minutes and hours. A number with no letter counts seconds.

SKIP LOCKED is for the requests that take items a few at a time: SELECT, MOVE, DELETE, DROP and SEND. A CRAFT and a RECEIVE wait for everything, or fail at once.

## Deadlocks

> [!DEFINE] deadlock
> Two Operations that each wait for what the other holds, so neither can go on.

The Mainframe looks for deadlocks every second. When it finds one, the Operation with the lower priority gives way, or the newer one at the same priority. It lets go of what it held and ends RESOURCE_LOCKED, with the other Operation's id as the cause, and the other goes on. The network's event log says so.

## If something goes wrong

> [!PROBLEM] The request ends RESOURCE_LOCKED.
> Something held the items for longer than it waited. See what is locked with QUERY locks, or give it a longer WAIT.

> [!PROBLEM] SKIP LOCKED is said of a request that takes items only
> You wrote it on a CRAFT or a RECEIVE, which take everything or nothing. Use NOWAIT or WAIT instead.

> [!SEE] jsc:lock_unlock, jsc:priorities, jsc:operation_states
