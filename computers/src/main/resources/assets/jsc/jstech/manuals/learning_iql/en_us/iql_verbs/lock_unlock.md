---
section: iql_verbs
order: 371
---
# LOCK and UNLOCK

LOCK holds items where they are. Another Operation that asks for the same items then waits, instead of taking them. UNLOCK lets them go again. Use LOCK to keep stock in place while you need it, such as the iron for a machine you are about to build.

```iql hold.iql
LOCK 64 iron_ingot
UNLOCK iron_ingot
```

With no quantity, or with ALL, LOCK holds every free item of that kind. UNLOCK with an item lets go of every lock on it. When the network has fewer free than you asked for, LOCK holds what there is, and the reply says how many.

## A lock with a name and a time

> [!DEFINE] named lock
> A lock you give a name with AS. You let go of it by its name, and a request can spend what it holds.

AS gives a lock a name, and FOR gives it a time. When the time runs out, the lock lets go by itself, and the network's event log says so. UNLOCK with the name lets go of that lock alone.

```iql rails.iql
LOCK 64 iron_ingot AS 'rails' FOR 30m
CRAFT 16 rail USING LOCK 'rails'
UNLOCK 'rails'
```

USING LOCK lets a request spend what a named lock holds, and only a request that names the lock may. What it spends leaves the lock, and a lock spent to nothing is gone. Locks are saved with the world, and they come back after a power loss with their names, owners and times.

## A copy kept in memory

> [!DEFINE] hot copy
> A copy of a lock's items kept in a machine's memory, so that a request reads them without waiting for the disks.

IN MEMORY keeps a hot copy of what the lock holds in the Mainframe's memory, or in the memory of the machine named after ON. The items stay on their disks. Each item takes 4 MB of that machine's memory, and the machine's Task Manager shows it as the process lockcache ([](jsc:system_monitor_and_task_manager)).

```iql export.iql
LOCK 256 iron_ingot IN MEMORY AS 'export'
LOCK 256 iron_ingot IN MEMORY ON 'srv-02' AS 'export2' FOR NETWORK 'Base A'
```

Warming the copy reads the disks at their speed, so this LOCK takes its time, with a SubOperation for each server. What the memory has no room for stays cold, and the LOCK ends partial. A power loss empties the copy, and it warms again after the boot. FOR NETWORK sets the lock aside for a federated network, whose RECEIVE takes it first ([](jsc:send_receive)).

## What is locked

QUERY locks lists every lock taken by hand, a row each. Its columns say the item and how many, the lock's name, its owner and the time it has left. They also say how many are warm in memory, and the network it is set aside for. A WHERE and an ORDER BY work on it as on QUERY items, so QUERY locks WHERE owner = 'Alex' shows one player's locks.

In the Management Studio, the locks are in the Object Explorer, under Management, Locks ([](jsc:studio_explorer)). When no engine is running, IQL is refused, but interac lock, interac unlock and interac locks still work at the prompt.

Table: The replies of LOCK and UNLOCK

| Reply | What it means |
| --- | --- |
| `LOCK held <quantity> <item> (concurrent operations will wait)` | The items are held, and other Operations wait for them. |
| `holding <quantity> of <item>, warming a copy in the memory of <machine>` | The items are held, and the copy warms. |
| `<name> is already locked` | A lock with that name, or an unnamed lock on that item, is held already. |
| `nothing to lock: the network holds no free <item>` | Every copy is in use, or none is on the network. |
| `UNLOCK released <quantity> <item>` | The hold is gone. |
| `<item> is not locked` | There was no hold to release. |

## If something goes wrong

> [!PROBLEM] <name> is already locked
> Give the new lock another name, or UNLOCK the old one first.

> [!PROBLEM] nothing to lock: the network holds no free <item>
> Wait until the network has free stock, then lock it again.

> [!PROBLEM] no lock called <name> holds anything on this network
> You named a lock after USING LOCK that is gone: spent, let go or out of time. QUERY locks lists the ones there are.

> [!PROBLEM] this network has no machine called <name> to keep the copy in its memory
> Check the machine's name in the Network Manager, or leave out ON to use the Mainframe's memory.

> [!PROBLEM] the memory of <machine> filled up
> The rest is read from the disks. Free some memory on that machine, or keep the copy on another one.

> [!SEE] jsc:held_items, jsc:operation_states, jsc:states_and_queues
