---
section: library_network
order: 449
---
# Operations from a program

An Operation ([](jsc:what_operations_are)) is one job the network does. A SELECT brings an item from the network to this machine, an INSERT sends items the other way, and a CRAFT asks the network to make an item. Operations is the type a program uses to ask for these jobs, and to look at the jobs in flight.

Every Operations call needs a network, so check Network.Online first when you are not sure. A request the network cannot take does not stop the program: Ok is false, and the message says why. The kinds of Operation are in [](jsc:operations_catalogue).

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
| `Operations.Get(id)` | The OperationInfo of the Operation with that id, or nothing when it is no longer in flight. |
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

Pull, Push, Craft, Cancel, Reprioritise, Update, the AI's five and the eight after them give an AskResult. An amount of 0 for Send, Receive or Lock means all of it. Get and List give OperationInfo. Cancel accepts the start of an id, provided that start is at least as long as the short form of the id. Get needs the whole id, and ignores case.

## What the results hold

Table: Records of Operations

| Record | Fields | What each field holds |
| --- | --- | --- |
| `AskResult` | `AskResult.Ok, AskResult.Message` | Ok: yes when the network took the request. Message: the network's answer, in English. |
| `OperationInfo` | `OperationInfo.Id, OperationInfo.Type, OperationInfo.Item, OperationInfo.Moved, OperationInfo.Requested, OperationInfo.Status, OperationInfo.Priority, OperationInfo.Cause, OperationInfo.Waited, OperationInfo.Ran, OperationInfo.Settled, OperationInfo.By` | Id: the id to use. Type and Status: lower-case text. Item: the item. Moved and Requested: how much has moved, and how much was asked for. Cause: why it fell short or is held up, empty when nothing says. Waited and Ran: the ticks it spent waiting and running. Settled: the game tick it settled at, -1 while it runs. By: who asked for it. The last five were added in version 3. |
| `AskResult` | `AskResult.Id` | The short id of the Operation the request set going, which Operations.OnSettled can wait on; empty when it set none going. Added in version 3. |

A request names its priority in one of these ways:

Table: Priorities of an Operation

| Level | Ways to write it |
| --- | --- |
| Low | `low` |
| Medium low | `medium_low` |
| Medium | `medium, or normal` |
| Medium high | `medium_high` |
| High | `high` |

The five Operation levels in the table are not the same scale as a program's priority, which is written as low, medium or high.

## Messages the network answers with

Table: Messages of an AskResult

| Message | What it means |
| --- | --- |
| unknown item: <item> | The network does not know the item. |
| the network has no running Mainframe | No Mainframe runs on the network. |
| this computer holds no <item> | A push of an item this machine does not hold. |
| nothing to push | The push has no items to send. |
| no pattern crafts <item> | No pattern makes that item. |
| the network has no room for <item> | The network's storage has no room for the item. |
| no operation <id> in flight (see 'ops') | No Operation with that id is running. |
| no such priority: <name> | The priority name is not one of the levels above. |

## Being told when an Operation settles

Operations.OnSettled tells your program when an Operation of the network settles, done or not: its Status says done, partial, failed or discarded. With an id it waits on that one Operation and is told once; Pull, Push and Craft answer with the id in AskResult.Id, so a program can ask for a craft and be told when it is done. Listening costs nothing, and the handlers are kept when the world is saved.

## Sending to a federated network

A program can send what its network keeps to a network it is federated with ([](jsc:wan_gateways)). Name the network as the Network Interactor's Federated tab names it. Each call asks what the IQL statement MOVE ... TO NETWORK asks, and gives an AskResult. Both were added in version 3.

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

> [!PROBLEM] AskResult says the network has no room for the item.
> Add storage to the network, such as a storage server ([](jsc:storage_servers)).

> [!PROBLEM] Operations.Get gives nothing.
> The Operation has finished or was cancelled. Use Operations.List to see what is running.

> [!SEE] jsc:what_operations_are, jsc:operations_catalogue, jsc:states_and_queues
