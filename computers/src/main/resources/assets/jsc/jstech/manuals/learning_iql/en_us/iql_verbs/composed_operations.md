---
section: iql_verbs
order: 379
---
# Composed Operations

> [!DEFINE] composed Operation
> One Operation made of steps: one id, one row in the log, one status and one cancel. What a step brings or makes is held for the next.

You write LOCK, FETCH and CRAFT in front of the verb that acts, in that order. LOCK holds what the step uses, all of it or none. FETCH brings what is missing from the federated networks. CRAFT makes what is still missing.

{{table}} shows what each one does.

Table: Composed Operations

| Statement | What it does |
| --- | --- |
| `FETCH CRAFT 64 torch` | brings the missing ingredients, then crafts |
| `LOCK FETCH CRAFT 64 torch FROM NETWORK 'Base B'` | holds everything, brings the rest from Base B, then crafts |
| `CRAFT SEND 64 torch TO NETWORK 'Base B'` | crafts what is missing, then sends all 64 |
| `LOCK SEND 1000 iron_ingot TO NETWORK 'Base B'` | the whole amount goes, or none of it |

Different items chain with THEN, and it is still one Operation, with at most eight steps.

```iql chain.iql
LOCK 128 coal THEN CRAFT 64 torch THEN SEND 64 torch TO NETWORK 'Base B'
```

With LOCK in front, everything those steps will use is held before the first step, so nothing starts by halves. When it cannot be held, the Operation waits, or fails at once with NOWAIT.

When a step fails, the composed Operation ends FAILED at that step, and names it. What the earlier steps did stays done, and everything it held is let go. A step that ends partial passes on less, and the composed Operation ends COMPLETED_PARTIAL. Its SubOperations name each step and how far it has got.

## Asking before you craft

CHECK CRAFT is a question, not an Operation. It says what a craft would use: what is in stock, what is missing, and which federated network has the rest.

```iql check.iql
CHECK CRAFT 64 torch
```

## If something goes wrong

> [!PROBLEM] step <n> of <m>, <step>, did not go through
> The step's own row in the log says why. The earlier steps stay done.

> [!PROBLEM] LOCK, FETCH and CRAFT are in the wrong order.
> Write them in front of the verb in that order: LOCK, then FETCH, then CRAFT.

> [!SEE] jsc:held_items, jsc:send_receive, jsc:iql_craft
