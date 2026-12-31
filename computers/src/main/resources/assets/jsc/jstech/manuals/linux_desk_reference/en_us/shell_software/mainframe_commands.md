---
section: shell_software
order: 260
---
# Looking after the network from the prompt

A few commands work on the network itself: its engine, its index, its Mirror and its lines to other networks. With them you run a network from a terminal, or over ssh from another room ([](jsc:remote_access)). The prompt offers each one only on the computer that keeps that part of the network. Type one anywhere else, and the prompt says it does not know the command.

{{table}} shows where each command is offered.

Table: Where each command is offered

| Command | Offered on |
| --- | --- |
| `iqlengine`, `services` | The network's Mainframe, with the Midsoft IQL Server installed |
| `analyze`, `reindex`, `vacuum` | The network's Mainframe |
| `mirror` | Any computer that runs the Mirror Server |
| `cluster` | A Cluster Management Computer |
| `gateway` | A computer with ports, for its Network Gateways |
| `borderlink` | A WAN Gateway Computer with Nouvell BorderLink |
| `msgsvc` | A server running the Messenger Service |
| `miningpool`, `stakingpool` | A server running that pool |

The Mainframe is the computer that coordinates a network ([](jsc:mainframes)). Its commands are there only while it is on a network.

## The engine and the services

iqlengine starts and stops the Midsoft IQL Server, the engine that plans the network's work ([](jsc:midsoft_iql_server)). Type iqlengine start, iqlengine stop or iqlengine status. At a Mainframe's own prompt, iqlengine role subframe or iqlengine role orchestrator gives its engine that role ([](jsc:subframes)). services lists the network's services, each with its state.

```command
id: jsc:command/linux/iqlengine
```

```command
id: jsc:command/linux/services
```

## The storage index

The Mainframe keeps the storage index: its list of which disks hold which items, so the network finds an item without reading every disk. Three commands look after it.

> [!DEFINE] Storage index
> The Mainframe's list of which disks of the network hold which items.

> [!DEFINE] Ghost entry
> An item the storage index still lists, though no disk holds it any more.

{{table}} shows how you look after the index.

Table: Looking after the index

| Command | What it does | What it says |
| --- | --- | --- |
| `analyze` | Checks the index against the disks. | `ANALYZE complete - 12 types reconciled` |
| `reindex` | Reads every disk again and builds the index anew. The new index takes over a tick or two later. | `REINDEX started - rebuilding the catalog from disks` |
| `vacuum` | Clears the ghost entries. | `VACUUM freed 3 ghost entries` |

When you pull a drive out of a running bay that has no Integrity Monitor, the index stops trusting that bay until you type reindex ([](jsc:network_services)). Learning IQL explains the same three jobs as statements ([](jsc:maintenance_analyze_vacuum_reindex)).

```command
id: jsc:command/linux/analyze
```

```command
id: jsc:command/linux/reindex
```

```command
id: jsc:command/linux/vacuum
```

## The Mirror

mirror looks after the Mirror Server of the computer you type it on, once the program is installed there ([](jsc:mirror)). mirror alone shows what it holds, mirror upload lists what the disc in the drive can bring, and mirror upload with a repository, such as mirror upload debian, brings it.

```command
id: jsc:command/linux/mirror
```

## Clusters and gateways

cluster does at the prompt what the Cluster Manager does in its window ([](jsc:cluster_management_computers)). cluster list names the network's supercomputers and datacenters, cluster nodes and a name shows the servers of one, cluster power turns them on or off, and cluster install puts a system or a program on them.

gateway does what the Gateway Manager does for the Network Gateways on this computer's ports, the bridge to ComputerCraft ([](jsc:network_gateway)). It lists them, shows the status, permissions, computers and log of one, and changes its settings.

borderlink does on a WAN Gateway Computer what Nouvell BorderLink does in its window ([](jsc:wan_gateways)). It lists the four ports, shows one, sets what the far side may do here, and shows the gateway's log: borderlink port 2 relay on, for example, lets the network at port 2 pass through yours to the others.

```command
id: jsc:command/linux/cluster
```

```command
id: jsc:command/linux/gateway
```

```command
id: jsc:command/linux/borderlink
```

## The Messenger Service's conversations

msgsvc, at the prompt of the server that runs the Messenger Service, looks after the conversations it keeps ([](jsc:messenger)). msgsvc list numbers them, msgsvc delete 2 deletes the second, msgsvc delete --all deletes every one, and msgsvc status says what the service keeps and weighs. A deleted conversation leaves every Messenger at once.

```command
id: jsc:command/linux/msgsvc
```

## A server's pools

A server that runs a Mining Pool or a Staking Pool is looked after from its own prompt, so it needs no desktop ([](jsc:mining_pools), [](jsc:staking)). miningpool alone says how the pool stands: its hashrate, its miners, its blocks and who asks to join. With a word after it, it changes the pool.

Table: The words of miningpool

| Type | What it does |
| --- | --- |
| `miningpool fee 2` | Sets the fee to 2 percent of each block. |
| `miningpool owner <address>` | Pays the fee to that address. |
| `miningpool name <name>` | Gives the pool another name. |
| `miningpool open`, `miningpool closed` | Lets anybody in, or only those you accept. |
| `miningpool accept <miner>`, `miningpool refuse <miner>` | Answers a miner that asks to join. |

stakingpool takes status, fee, owner and name in the same way.

```command
id: jsc:command/linux/miningpool
```

```command
id: jsc:command/linux/stakingpool
```

## If something goes wrong

> [!PROBLEM] The prompt says it does not know the command.
> Type it at the prompt of the computer the first table names for it. On a Mainframe, check that it is on a network: type net.

> [!PROBLEM] iqlengine and services are not found on the Mainframe.
> Its engine is another one, or it has none. Install the Midsoft IQL Server there ([](jsc:engines)).

> [!PROBLEM] iqlengine says the Midsoft IQL Server is already running, or already stopped.
> It is the way you asked for. Type iqlengine status to check it.

> [!PROBLEM] mirror says the Mirror Server is not serving.
> Join the computer to a network, or start the service again if it was stopped.

> [!SEE] jsc:mainframes, jsc:engine_services, jsc:mirror
