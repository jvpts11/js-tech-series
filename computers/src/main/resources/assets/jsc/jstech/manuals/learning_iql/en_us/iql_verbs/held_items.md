---
section: iql_verbs
order: 377
---
# When items are held

Another Operation may hold the items a request needs: a lock, or a craft that reserved them. You tell a request what to do then.

{{table}} shows the choices.

Table: What a request does with held items

| Words | What happens | An example |
| --- | --- | --- |
| none | It waits the server's time, then ends RESOURCE_LOCKED. | `SELECT 64 iron_ingot` |
| `WAIT <time>` | It waits that long instead. | `SELECT 64 iron_ingot WAIT 5m` |
| `NOWAIT` | It fails at once. | `CRAFT 16 piston NOWAIT` |
| `SKIP LOCKED` | It takes what is free and ends COMPLETED_PARTIAL. | `SELECT 64 iron_ingot SKIP LOCKED` |

SKIP LOCKED is for the requests that take items a few at a time: SELECT, MOVE, DELETE, DROP and SEND. A CRAFT and a RECEIVE wait for everything, or fail at once.

## Deadlocks

> [!DEFINE] deadlock
> Two Operations that each wait for what the other holds, so neither can go on.

The Mainframe looks for deadlocks every second. When it finds one, the Operation with the lower priority gives way, or the newer one at the same priority. It lets go of what it held and ends RESOURCE_LOCKED, with the other Operation's id as the cause, and the other goes on. The network's event log says so.

## If something goes wrong

> [!PROBLEM] The request ends RESOURCE_LOCKED.
> Something held the items for longer than it waited. See what is locked with QUERY locks, or give it a longer WAIT.

> [!PROBLEM] SKIP LOCKED is refused on a CRAFT or a RECEIVE.
> These take everything or nothing. Use NOWAIT or WAIT instead.

> [!SEE] jsc:lock_unlock, jsc:priorities, jsc:operation_states
