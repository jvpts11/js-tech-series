---
section: iql_verbs
order: 378
---
# An Operation's life

An Operation in flight can be paused, resumed, given another priority and cancelled. One that did not go through whole can run again. The Network Interactor's detail does the same with its buttons.

```iql life.iql
PAUSE OPERATION 3f2a
RESUME OPERATION 3f2a
SET PRIORITY HIGH FOR OPERATION 3f2a
CANCEL OPERATION 3f2a
RETRY OPERATION 3f2a
```

The id is the short one that every list shows. @last names the last Operation that you started.

A paused Operation gives up its queue and keeps what it holds, until it is resumed. What moves items here, a craft, a composed Operation, a LOCK warming its copy, a MIGRATE and a SCRUB can be paused. What crosses to a federated network is on the line, and cannot.

RETRY runs again the statement of an Operation that failed, was locked out, was cancelled or ended partial. The new Operation is linked to the old one in the log. Only RETRY makes a new row: the others are written in the Operation's own history.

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

With TIMEOUT, a body whose wait does not come stops there, and the network's event log says so. With no TIMEOUT, it waits as long as it takes. WAIT FOR and WAIT UNTIL work only in a body, as WAIT does.

## If something goes wrong

> [!PROBLEM] no Operation in flight has that id
> It settled already. Look for it in the Operations log.

> [!PROBLEM] The body stops at a WAIT, and the event log says it ran out of time.
> What it waited for did not come by its TIMEOUT. Give it a longer TIMEOUT, or check what it waits for.

> [!SEE] jsc:cancelling_and_the_log, jsc:priorities, jsc:databases_procedures
