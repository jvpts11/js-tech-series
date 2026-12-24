---
section: library_network
order: 449
---
# Operations from a program

An Operation ([](jsc:what_operations_are)) is one job the network does. A SELECT brings an item from the network to this machine, an INSERT sends items the other way, and a CRAFT asks the network to make an item. Operations is the type a program uses to ask for these jobs, and to look at the jobs in flight. With it, your program can craft what runs low or tidy a computer away by itself.

Operations is in System.Operations, and only Sigma# has it. The computer must be on a network with a Mainframe running ([](jsc:first_network)). On no network, every call stops the program, so check Network.Online first when you are not sure. Any other refusal does not stop it: Ok is false, and the message says why. The kinds of Operation are in [](jsc:operations_catalogue).

```sgs Torches.sgs
using System.*;
using System.IO.*;
using System.Network.*;
using System.Operations.*;
using System.Execution.*;

namespace Garage;

class Torches : IScript
{
    public void OnInit()
    {
        if (!Network.Online)
        {
            Console.PrintLine("This computer is on no network");
            Program.Exit(1);
            return;
        }
        AskResult asked = Operations.Craft("torch", 64);
        if (!asked.Ok)
        {
            Console.PrintLine(asked.Message);
            Program.Exit(1);
            return;
        }
        Operations.OnSettled(asked.Id, Done);
    }

    void Done(OperationInfo operation)
    {
        Console.PrintLine("Torches: " + operation.Status + ", " + operation.Moved);
        Program.Exit(0);
    }

    public void OnTick() { }

    public void OnDestroy() { }
}
```

This program asks for 64 torches, waits without spending anything until the craft is over, prints how it ended, and stops. What a craft makes stays in the network's storage: a Pull brings it to this computer.

An item is written as in the game's commands: iron_ingot for Minecraft's own, and with its mod in front for any other, as mymod:steel_ingot. These calls also take the name the game shows, as "Iron Ingot".

{{table}} shows the members of Operations.

Table: Operations members

| Member | What it does |
| --- | --- |
| `Operations.Pull(item, amount)` | Asks the network to bring the item to this machine's storage (SELECT). |
| `Operations.Push(item, amount)` | Sends items from this machine's storage to the network (INSERT). |
| `Operations.Craft(item, amount)` | Asks the network to make the item (CRAFT). |
| `Operations.Cancel(id)` | Cancels the Operation with that id. |
| `Operations.Reprioritise(id, priority)` | Changes how urgently the Operation runs. |
| `Operations.Update(item, action, amount)` | Asks for an UPDATE with the action, such as SMELT. Added in version 2. |
| `Operations.Get(id)` | The OperationInfo of the Operation with that id, or null when it is no longer in flight. |
| `Operations.List()` | Every Operation in flight, as a list of OperationInfo. |
| `Operations.OnSettled(handler)` | Calls the handler with the OperationInfo of each Operation of the network that settles. Added in version 3. |
| `Operations.OnSettled(id, handler)` | Calls the handler once, when the Operation with that id settles. Added in version 3. |
| `Operations.Sample(item, amount, path)` | Takes that many of the item into a dataset at the path (SAMPLE); the items are used up. Added in version 3. |
| `Operations.Train(model, dataset)` | Teaches the model at its path the dataset, on the network's fastest trainer (TRAIN). Added in version 3. |
| `Operations.Infer(item, amount)` | Generates that many of the item with a loaded model (INFER). Added in version 3. |
| `Operations.Load(model, machine)` | Loads the model into the named machine's memory (LOAD). Added in version 3. |
| `Operations.Unload(model, machine)` | Takes the model out of that machine's memory (UNLOAD). Added in version 3. |
| `Operations.Send(network, item, amount)` | Sends that many of the item to the federated network (SEND). Added in version 3. |
| `Operations.Receive(network, item, amount)` | Asks the federated network for that many of the item (RECEIVE); an empty network is the first that has it. Added in version 3. |
| `Operations.Lock(item, amount, name)` | Holds that many of the item, with the name, or none when it is empty (LOCK). Added in version 3. |
| `Operations.Unlock(name)` | Lets go of the lock with that name, or of every lock on an item (UNLOCK). Added in version 3. |
| `Operations.Pause(id)` | Pauses the Operation with that id. Added in version 3. |
| `Operations.Resume(id)` | Lets a paused Operation go on. Added in version 3. |
| `Operations.Retry(id)` | Runs again an Operation that did not go through whole (RETRY). Added in version 3. |
| `Operations.Compose(statement)` | Asks for a composed Operation, written as IQL writes it, such as "LOCK FETCH CRAFT 64 torch". Added in version 3. |

Get gives an OperationInfo, List gives a list of them, and OnSettled gives nothing back. Every other member gives an AskResult. An ask costs 200 instructions. Get costs 50 instructions, and List costs the same and one more for each row ([](jsc:call_costs)).

An amount of 0 means as many as there are, except for Update, Sample and Infer, which need a number of their own to do what you mean. An id is the short one that AskResult.Id gives and every list shows. Update works through a workshop card in this computer ([](jsc:workshop)), and its action is written as IQL writes it after SET, as "ENCHANT OFFER 2". The AI's five need models and machines of their own ([](jsc:ai_statements)). Send, Receive, Lock and Compose are explained in the pages of their statements: [](jsc:send_receive), [](jsc:lock_unlock) and [](jsc:composed_operations).

## What the results hold

Table: Records of Operations

| Record | Fields | What each field holds |
| --- | --- | --- |
| `AskResult` | `AskResult.Ok, AskResult.Message` | Ok: yes when the network took the request. Message: the network's answer, in English. |
| `OperationInfo` | `OperationInfo.Id, OperationInfo.Type, OperationInfo.Item, OperationInfo.Moved, OperationInfo.Requested, OperationInfo.Status, OperationInfo.Priority, OperationInfo.Cause, OperationInfo.Waited, OperationInfo.Ran, OperationInfo.Settled, OperationInfo.By` | Id: the id to use. Type: its verb, as select or craft. Item: the item's name, as the game shows it. Moved and Requested: how much has moved, and how much was asked for. Status: one of the words below. Priority: low, med-, med, med+ or high. Cause: why it fell short or is held up, empty when nothing says. Waited and Ran: the ticks it spent waiting and running. Settled: the game tick it settled at, -1 while it runs. By: who asked for it. The last five were added in version 3. |
| `AskResult` | `AskResult.Id` | The short id of the Operation the request set going, which Operations.OnSettled can wait on; empty when it set none going. Added in version 3. |

Ok only says that the network took the job, not that the job is done. For that, wait for it to settle, as the program above does.

{{table}} shows what Status can say.

Table: The words of OperationInfo.Status

| Status | What it means |
| --- | --- |
| `pending` | It waits in the queue. |
| `running` | It is at work. |
| `waiting` | It waits for something, such as a machine or an item on its way. |
| `locked` | What it needs is held by another Operation. |
| `done` | It moved or made everything that was asked. |
| `partial` | It ended with less than was asked. Cause says why. |
| `failed` | It ended with nothing. Cause says why. |
| `discarded` | It was cancelled. |

The first four are Operations in flight, and the last four are settled ([](jsc:operation_states)).

A request names its priority in one of these ways:

Table: Priorities of an Operation

| Level | Ways to write it |
| --- | --- |
| Low | `low` |
| Medium low | `medium_low` |
| Medium | `medium, or normal` |
| Medium high | `medium_high` |
| High | `high` |

The five Operation levels in the table are not the same scale as a program's priority, which is written as low, medium, high or idle ([](jsc:programs_and_processes)).

## Messages the network answers with

Table: Messages of an AskResult

| Message | What it means |
| --- | --- |
| unknown item: <item> | The name is not an item. Another mod's item needs its mod in front. |
| the network has no running Mainframe | No Mainframe runs on the network. |
| Network Operations Service unavailable | No engine runs on the Mainframe, so it can plan no craft ([](jsc:iql_engines_overview)). |
| this computer holds no <item> | A push of an item this machine does not hold. |
| nothing to push | The push has no items to send. |
| no pattern crafts <item> | No pattern makes that item. |
| no operation <id> in flight (see 'ops') | No Operation with that id is running, so there is nothing to cancel. |
| no operation <id> is still running | The same, from Reprioritise. |
| no such priority: <name> | The priority name is not one of the levels above. |

## Being told when an Operation settles

Operations.OnSettled tells your program when an Operation of the network settles, done or not: its Status says done, partial, failed or discarded. With an id it waits on that one Operation and is told once; Pull, Push and Craft answer with the id in AskResult.Id, so a program can ask for a craft and be told when it is done. Listening costs nothing, and the handlers are kept when the world is saved.

A handler runs only when the program's main thread is free, so listen from a resident program, as the one above ([](jsc:sigma_entry_points)).

## Sending to a federated network

A program can send what its network keeps to a network it is federated with ([](jsc:wan_gateways)). Name the network as the Network Interactor's Federated tab names it. Each call asks what the IQL statement MOVE ... TO NETWORK asks, and gives an AskResult, with no id to wait on. Both were added in version 3. When you want to be told how it ended, use Operations.Send.

Table: Sending across a federation

| Member | What it does |
| --- | --- |
| `Network.SendTo(network, item, amount)` | Sends that many of the item to the network. |
| `Network.SendAllTo(network)` | Sends everything the network keeps to the network. |

## If something goes wrong

> [!PROBLEM] The program stops and says this computer is not on a network.
> Check Network.Online first.

> [!PROBLEM] AskResult says no pattern crafts the item.
> Add a pattern for the item in the Pattern Studio ([](jsc:pattern_studio)).

> [!PROBLEM] AskResult says the network has no running Mainframe.
> Start a Mainframe on the network, then ask again.

> [!PROBLEM] Ok is true, but nothing arrives.
> The job is only queued. Wait for it with OnSettled, and read its Status and its Cause. A full disk in this computer, or a network with no room left, ends it as partial or failed: add storage, such as a storage server ([](jsc:storage_servers)).

> [!PROBLEM] Operations.Get gives null.
> The Operation has settled or was cancelled. Use Operations.List to see what is running.

> [!PROBLEM] The program asks for the same craft again and again.
> OnTick runs 20 times a second, so an ask written there is made 20 times a second. Ask once, and ask again only after OnSettled tells you the first is over.

> [!SEE] jsc:what_operations_are, jsc:operations_catalogue, jsc:network_watches
