---
section: iql_verbs
order: 379
---
# Composed Operations

Some work takes several requests: hold the coal, craft the torches, send them away. A composed Operation asks for all of it in one line, so you follow one Operation, and nobody else takes the items between one step and the next.

> [!DEFINE] composed Operation
> One Operation made of steps: one id, one row in the log, one status and one cancel. What a step brings or makes is held for the next.

You write LOCK, FETCH and CRAFT in front of the verb that acts, in that order. LOCK holds what the step uses, all of it or none ([](jsc:lock_unlock)). FETCH brings what is missing from the federated networks ([](jsc:send_receive)). CRAFT makes what is still missing.

{{table}} shows what each one does.

Table: Composed Operations

| Statement | What it does |
| --- | --- |
| `FETCH CRAFT 64 torch` | brings the missing ingredients, then crafts |
| `LOCK FETCH CRAFT 64 torch FROM NETWORK 'Base B'` | holds everything, brings the rest from Base B, then crafts |
| `CRAFT SEND 64 torch TO NETWORK 'Base B'` | crafts what is missing, then sends all 64 |
| `LOCK SEND 1000 iron_ingot TO NETWORK 'Base B'` | the whole amount goes, or none of it |

The verb that acts is a CRAFT, a SELECT, a MOVE, a SEND or a DELETE. The reply says "composed Operation <id> started", and how many steps it has.

## Steps with THEN

Different items chain with THEN, and it is still one Operation, with at most eight steps. A step may also be a LOCK or a RECEIVE of its own.

```iql chain.iql
LOCK 128 coal THEN CRAFT 64 torch THEN SEND 64 torch TO NETWORK 'Base B'
```

With LOCK in front, everything those steps will use is held before the first step, so nothing starts by halves. When it cannot be held, the Operation waits, or fails at once with NOWAIT ([](jsc:held_items)).

When a step fails, the composed Operation ends FAILED at that step, and names it. What the earlier steps did stays done, and everything it held is let go. A step that ends partial passes on less, and the composed Operation ends COMPLETED_PARTIAL. Its SubOperations name each step and how far it has got.

## Asking before you craft

CHECK CRAFT is a question, not an Operation. It says what a craft would use: what is in stock, what is missing, and which federated network has the rest.

```iql check.iql
CHECK CRAFT 64 torch
```

{{table}} shows its answers.

Table: The answers of CHECK CRAFT

| Answer | What it means |
| --- | --- |
| `<n> <item> can be made now: it takes <items>` | Everything is in stock. |
| `<n> <item> takes <items>, and lacks <items>` | Something is missing. A name in brackets after it is the network that has it, and how much. |
| `nothing on this network makes <item>` | No pattern on your network makes it. |

## If something goes wrong

> [!PROBLEM] step <n> of <m>, <step>, did not go through: <reason>
> The chain stopped at that step, for the reason it gives. The earlier steps stay done, and what the chain held is free again.

> [!PROBLEM] the verbs in front go LOCK, FETCH, CRAFT, each once, and CRAFT is not in front of a CRAFT
> Write them in front of the verb in that order: LOCK, then FETCH, then CRAFT.

> [!PROBLEM] a composed Operation takes at most 8 steps
> Split the chain into two statements, or put them in a procedure ([](jsc:databases_procedures)).

> [!SEE] jsc:held_items, jsc:send_receive, jsc:iql_craft
