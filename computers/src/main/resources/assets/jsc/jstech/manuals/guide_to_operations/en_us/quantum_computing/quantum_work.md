---
section: quantum_computing
order: 20
icon: jsc:qpu_chandelier
---
# What a network asks of it

You never write a program for a quantum computer. Join one to your network, get it cold ([](jsc:quantum_computer)), and the Mainframe sends it the searches too big for its own planners, by itself. Each is an **OPTIMIZE** Operation: you see it in the log and in the terminal like any other, and it holds none of the Mainframe's queues.

> [!DEFINE] OPTIMIZE
> An Operation a quantum computer answers: out of many choices, the best one.

Table: What it is asked

| Problem | What it chooses | When it is asked |
| --- | --- | --- |
| Craft plan | Which recipe makes each thing a craft goes through | When there are five recipes or more to choose among |
| Bus routes | Which server each raw material is drawn from | When what the craft takes stands on five servers or more |
| Schedule | The order the waiting Operations run in | When five or more wait and there are not queues for them all |

## What you get from it

**A craft that takes less.** The network's own planner takes the first recipe of each thing. With planks of eight trees and bamboo that all make sticks, it takes whichever pattern came first, even the one that costs eight times as much. The quantum computer weighs them all together, all the way down the tree, and the craft takes the least out of your storage. With NextgreIQL as the network's engine, the answer is one more plan beside its own, and it runs the quickest ([](jsc:engines)).

**Items from where they come soonest.** Each raw material is drawn from the server that gives the whole of it first.

**A line that moves.** The Operations that wait are put in the order that leaves the shortest wait: the ones with the least left to do go first. Your priorities stay above it, and an Operation that has waited long still rises.

## What it costs you

A search takes the processor three to eight seconds, by its size, and the craft starts after it. A problem that does not fit the processor stays with the Mainframe's planner, as it always did.

If the machine warms in the middle, the search waits for it 20 seconds. Then the craft goes on without the answer, with the plan the network makes alone. A quantum computer never stops a craft.

> [!TIP]
> Give the network the recipes. A quantum computer only chooses among the patterns your Crafting Computers hold: with one pattern for each thing there is nothing to choose.

To see it at work, ask for a craft with many recipes in its way, such as one of sticks with a pattern for each kind of planks, and open the Operations tab of the Network window: an OPTIMIZE shows there beside the CRAFT ([](jsc:network_interactor)).

## If something goes wrong

> [!PROBLEM] No OPTIMIZE ever appears.
> The machine is not ONLINE, its Data Port is not joined to the network, or no craft of yours has five recipes to choose among.

> [!PROBLEM] An OPTIMIZE failed, saying the computer was not cold and calibrated again in time.
> It warmed during the search. The craft was made anyway; see what stopped the machine ([](jsc:quantum_computer)).

> [!SEE] jsc:quantum_computer, jsc:quizkit, jsc:engines
