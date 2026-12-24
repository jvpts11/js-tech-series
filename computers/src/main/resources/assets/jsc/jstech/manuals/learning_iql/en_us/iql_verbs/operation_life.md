---
section: iql_verbs
order: 378
---
# An Operation's life

An Operation in flight can be paused, resumed, given another priority and cancelled. One that did not go through whole can run again. The Operations tab of the Network program does the same with buttons ([](jsc:network_interactor)).

```iql life.iql
PAUSE OPERATION 3f2a9c
RESUME OPERATION 3f2a9c
SET PRIORITY HIGH FOR OPERATION 3f2a9c
CANCEL OPERATION 3f2a9c
RETRY OPERATION 3f2a9c
```

The id is the short one that every list shows, six characters long: type interac ops or iql QUERY operations at the prompt, or look at the id column of the Management Studio. A longer piece of the id does as well, but never a shorter one. In place of an id, @last means the last Operation you started on this network, so CRAFT 64 piston and then PAUSE OPERATION @last pauses that craft.

Pause a big job when something urgent needs the queues. A paused Operation gives up its queue and keeps what it holds, until it is resumed. What moves items here, a craft, a composed Operation, a LOCK warming its copy, a MIGRATE and a SCRUB can be paused. What crosses to a federated network is on the line, and cannot.

RETRY runs again the statement of an Operation that failed, was locked out, was cancelled or ended partial. The new Operation is linked to the old one in the log. Only RETRY makes a new row: the others are written in the Operation's own history.

{{table}} shows the replies.

Table: The replies about one Operation

| Reply | What it means |
| --- | --- |
| `<kind> <id> paused` | It has stopped, and waits for a RESUME. |
| `<kind> <id> resumed` | It goes on, once it gets a queue again. |
| `<kind> <id> now at <level>` | It has its new priority. |
| `<kind> <id> run again: <reply>` | The statement ran again, and answered that. |

## Waiting in a body

> [!DEFINE] body
> The statements of a procedure, a trigger or a job, run one after another.

A body can wait without holding the tick. WAIT FOR OPERATION waits until an Operation settles, and @last is the last one the body started. WAIT UNTIL STOCK waits until the network keeps an amount of an item. The comparison may be >=, >, <=, < or =.

```iql nightly.iql
CRAFT 64 torch
WAIT FOR OPERATION @last
SEND 64 torch TO NETWORK 'Base B'
WAIT UNTIL STOCK iron_ingot >= 64 TIMEOUT 10m
CRAFT 16 piston
```

You write lines like these between the braces of a procedure, with a semicolon after each ([](jsc:databases_procedures)). With TIMEOUT, a body whose wait does not come stops there, and the network's event log says so. With no TIMEOUT, it waits as long as it takes. WAIT FOR and WAIT UNTIL work only in a body, as WAIT does.

## If something goes wrong

> [!PROBLEM] no Operation in flight has the id <id>
> It settled already, or you typed fewer than its six characters. Look for it in the Operations log ([](jsc:cancelling_and_the_log)).

> [!PROBLEM] <kind> <id> cannot be paused: it settles in a moment or is another machine's work
> Let it end, or CANCEL it.

> [!PROBLEM] the log holds no failed, locked or discarded Operation with the id <id>
> RETRY is for one that did not go through whole, and the log keeps the last 256 Operations. Type its statement again.

> [!PROBLEM] The body stops at a WAIT, and the event log says it ran out of time.
> What it waited for did not come by its TIMEOUT. Give it a longer TIMEOUT, or check what it waits for.

> [!SEE] jsc:cancelling_and_the_log, jsc:priorities, jsc:databases_procedures
