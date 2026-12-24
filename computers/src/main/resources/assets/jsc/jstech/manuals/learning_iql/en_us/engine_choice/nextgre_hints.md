---
section: engine_choice
order: 397
icon: jsc:mainframe
---
# Hints: changing NextgreIQL's plan

A hint changes how NextgreIQL plans a CRAFT. When you add one, you choose where the raw materials come from, how many steps run at once, and whether a step is made on a machine or at a bench. You need none in everyday use: the engine picks the cheapest plan by itself. Use one when you know something it does not, such as a server you want left alone.

Write the hints after the CRAFT, one after another. The engine reads them at the end of the statement.

> [!DEFINE] Source
> A storage server that holds raw materials for a craft.

{{table}} shows the hints.

Table: The hints

| Hint | Takes | What it does |
| --- | --- | --- |
| `PREFER SOURCE 'server'` | The name of a server | Takes the raw materials from the named server first. |
| `AVOID SOURCE 'server'` | The name of a server | Takes nothing from the named server while another server has them. |
| `MAX PARALLEL n` | A whole number | Runs at most that many steps of the craft at once. |
| `PREFER MACHINE` | Nothing | Makes on a machine whatever a machine and a bench both make. |
| `PREFER BENCH` | Nothing | Makes at a bench whatever a machine and a bench both make. |

A craft with two hints looks like this. The server named Storage B must be on the network.

```iql hints_example.iql
CRAFT 64 iron_ingot PREFER SOURCE 'Storage B' MAX PARALLEL 2
```

1. Type it in the Nextgre Planner Studio ([](jsc:nextgre_planner_studio)).
2. Press Explain to see the plan the hints give, with each hint marked on the steps it changed.
3. Press Explain Analyze to run the craft with that plan.

The iql command at the prompt refuses a hint as an unexpected word, so the Studio is the place for them. A Sigma program can send them too, with Iql.Run ([](jsc:iql_library)).

Capitals do not matter. MAX PARALLEL takes a whole number above zero. Hints go after a CRAFT only, because the other statements refuse them. Other mods can add hints of their own, and the Rules tab of the Studio lists every one.

## If something goes wrong

> [!PROBLEM] The answer is "syntax: unexpected token: PREFER".
> You typed the hint after iql at a prompt, or the network runs another engine. Type it in the Nextgre Planner Studio, on a network that runs NextgreIQL.

> [!PROBLEM] The answer is "no server on the network is called" and the name you typed.
> Write the server's name as the network shows it.

> [!PROBLEM] The answer is "MAX PARALLEL takes a whole number above nought".
> Write a whole number of 1 or more after MAX PARALLEL.

> [!PROBLEM] The answer is "hints change the plan of a CRAFT".
> Remove the hint, or make the statement a CRAFT.

> [!SEE] jsc:nextgre_iql, jsc:engine_problems
