---
section: operations
order: 135
icon: jsc:mainframe
---
# Queues and graphics cards

A queue is one lane that moves items for one Operation at a time, so the number of queues says how many Operations your network works on at once. The Mainframe has one queue for its processors together, and one more for each graphics card in it. A Mainframe with three graphics cards works four queues at the same time.

That is why a graphics card is worth its slot in a Mainframe, even one that draws nothing. If several people, buses and crafts use your network at once, add graphics cards. If one big order is what takes long, a faster processor is what helps ([](jsc:mainframes)).

> [!DEFINE] engine
> The program on the Mainframe that reads IQL and plans the network's work.

Subframes on the same network lend their graphics card queues too, if they run the same engine. A Subframe that runs another engine lends none ([](jsc:subframes)).

> [!DEFINE] Items a tick (it/t)
> How many items a queue or the Mainframe moves in one game tick.

Each queue runs at its own speed, measured in items a tick (it/t). The processor's queue runs at the processor's capacity. A graphics card's queue runs at the lower of the processor's capacity and the card's own speed. A weak card, or a card in an older slot, is slower.

{{table}} shows the speed of each queue.

Table: The speed of each queue

| Queue | Runs at |
| --- | --- |
| The processor's queue | The processor's capacity. |
| Each graphics card's queue | The lower of the processor's capacity and the card's speed. |

The queues do not share their capacity among themselves. A second graphics card gives you a second lane. It does not make the first lane faster.

The pace of the whole Mainframe is the lower of two figures. One is its orchestration capacity: how many items a tick the Mainframe, with its Subframes, can move. The other is its random-access memory (RAM) buffer, the working memory of the Mainframe in items a tick ([](jsc:memory)).

The Operations page of the Network Manager shows each queue and what it is doing, and its Hardware page the orchestration capacity, in items a tick ([](jsc:network_manager)). Some work takes no queue, because the Mainframe only waits for it: a machine step of an autocraft ([](jsc:how_autocrafting_works)), and the training and running of a model ([](jsc:ai_statements)).

You can hot-swap a graphics card without losing work. The number of queues changes in place, and the Operations keep running.

## If something goes wrong

> [!PROBLEM] The network feels slow.
> Look at the Mainframe first. Its graphics cards set how many Operations run at once, and its processors and its memory how fast ([](jsc:mainframes)). If the Processes tab shows Operations queued, you are short of queues. If it shows one that runs for long, you are short of speed.

> [!PROBLEM] You added a graphics card, and nothing got faster.
> A card adds a queue and does not speed up the others. You see the difference only when several Operations run at once.

> [!SEE] jsc:operation_states, jsc:priorities
