---
section: isms_studio
order: 405
---
# The Activity Monitor

The Activity Monitor shows the Operations in flight on the network: the work that the network is doing right now. Look at it when a craft or a move takes longer than you expect. Open it from the Tools menu, or with a right-click on the Operations Log in the Object Explorer, and you see the list refresh by itself while it stays open.

The top line reads "Craft slots <used> / <total>": the crafts that the network's supercomputers work on now, out of the most they can work on at once. On a network with no supercomputer it reads 0 / 0, and your Crafting Computers craft all the same. On the right it reads "<n> running". When nothing runs, the list says "No Operations in flight."

Each row is one Operation: its kind, its priority when it is not the usual one, its item, a bar that fills as the items move, and its status. {{table}} explains the status words.

Table: The status of each Operation

| Status word | Group |
| --- | --- |
| done, running | going |
| partial, waiting, queued | held up |
| failed, locked, discarded | stopped |

Each group has a colour of its own, so you can see at a glance which Operations go on and which are held up or stopped. The statuses are explained in [the Operation states](jsc:operation_states).

Click an Operation row to open a menu with one item, Cancel Operation. The item works only for an Operation that has an id. Cancel Operation asks the network to stop that Operation: what it had already moved stays where it went ([](jsc:cancelling_and_the_log)).

An Operation that has ended leaves the list. To see it again, right-click the Operations Log and pick Query the Log, which reads the last 100 Operations.

## If something goes wrong

> [!PROBLEM] The list says "No Operations in flight."
> Start a query or a craft. Its Operation appears in this list. A QUERY starts none: it only reads.

> [!PROBLEM] Cancel Operation cannot be chosen on a row.
> That Operation has no id yet. Wait for it to get one, or press [[Alt]]+[[Break]] in the query tab that started it.

> [!PROBLEM] A craft stays queued.
> It waits for its turn, for a Crafting Computer, or for something it needs. Read how a craft can wait or fail ([](jsc:when_a_craft_goes_wrong)).

> [!SEE] jsc:operations_catalogue, jsc:cancelling_and_the_log
