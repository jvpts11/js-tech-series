---
section: network_operation
order: 106
icon: jsc:server
---
# Services on a server bay

A server in a rack gets its role from the services installed on it. Its hardware decides how much a server can hold; the services decide what job it does. You choose the services each server runs, and a server with none still holds the network's items on its disks.

A service answers only while its machine is up. Stop the server, and its services stop with it. Each server keeps its own list of services ([](jsc:server_racks)).

{{table}} shows them.

Table: The services of a server bay

| Service | What it does | Era |
| --- | --- | --- |
| Load Balancer | Spreads writes across the bay's drives instead of filling them one after another. | Legacy |
| Backup Service | Backs the network up to a Tape Library or another server's drive, and puts it back ([](jsc:backups)). | Legacy |
| Mining Pool | Mines Teracoin with the network's miners together, and shares each block by the work each gave ([](jsc:mining_pools)). | Transition |
| Staking Pool | Pools the Ethera of those with less than 32 ETA into validators, and shares their rewards ([](jsc:staking)). | Transition |
| Predictive Cache | Keeps the bay's most-wanted items staged in memory, cutting read latency by 15%, or 20% with a forecasting model loaded. | Standard |
| Integrity Monitor | Re-reads the bay after a hot swap, so the network index does not doubt it. | Standard |
| Data Compressor | Packs the bay's items tighter: its drives hold a fifth more, and every read waits two ticks longer. | Standard |
| Messenger Service | Keeps the accounts, rooms and conversations of Messenger ([](jsc:messenger)). | Standard |
| KnotHub | Keeps the source this network is still working on, revision by revision ([](jsc:knot_and_knothub)). | Standard |
| Soundfoundry Server | Streams the music catalogue to every Soundfoundry on the network ([](jsc:soundfoundry)). | Standard |
| OpenSouk | A marketplace website: items and files sold for Teracoin ([](jsc:opensouk)). | Standard |

Other services run on a server as on any computer of their system: the Mirror Server ([](jsc:mirror)), the websites ([](jsc:websites)) and the containers ([](jsc:containers_and_helmsman)) among them.

## Installing one

The services of the table install only on a server mounted in a rack, never on a Personal Computer or the Mainframe. The server needs a system first, as any computer does ([](jsc:installing)).

1. Reach the server's screen: through a monitor joined to the rack, whose KVM Switch picks the server when the rack holds several ([](jsc:kvm_switch)), or with Remote Control from a desktop of the network ([](jsc:remote_control)).
2. Install the service there as you install any program ([](jsc:programs)): from its disc in a drive joined to the rack, or by name from the network's Mirror.
3. Leave the server on. The service runs from then on, each time the server is up.

Table: Who makes each service, and its name at the prompt

| Service | Maker | Name |
| --- | --- | --- |
| Load Balancer | JSC Technologies | `loadbal` |
| Backup Service | Vaultis | `backupsvc` |
| Mining Pool | Blockwright | `miningpool` |
| Staking Pool | Blockwright | `stakingpool` |
| Predictive Cache | Vaultis | `predcache` |
| Integrity Monitor | Vaultis | `integrity` |
| Data Compressor | Vaultis | `datacomp` |
| Messenger Service | Midsoft | `msgsvc` |
| KnotHub | Daylight Foundation | `knothub` |
| Soundfoundry Server | Voidsoft | `sfserver` |
| OpenSouk | none | `opensouk` |

## The services of the storage

Four of them change how the server keeps your items.

Predictive Cache cuts the read latency of its bay by 15%, or by 20% with a forecasting model it is given in its Properties loaded on its machine ([](jsc:ai_forecasts)), and a read never takes less than one tick. A read cache card in the same server adds its own cut on top of it.

> [!DEFINE] Predictive Cache
> A service of a server bay that keeps the bay's most-wanted items ready in memory, so you read them 15% sooner.

Integrity Monitor matters when you pull a drive out of a running bay. Without it, the index stops trusting that bay until somebody rebuilds the index with the reindex command. With it, the bay is re-read after the swap, and the index is not left in doubt.

> [!DEFINE] Integrity Monitor
> A service of a server bay that re-reads the bay after you swap a drive, so the network's index keeps trusting it.

Load Balancer changes where your new items land in its bay. Without it, the server fills its disks one after another. With it, each write goes to the emptiest disk first, so no single disk fills up while the others stand empty.

> [!DEFINE] Load Balancer
> A service of a server bay that sends each write to the bay's emptiest disk, instead of filling the disks in turn.

Data Compressor packs the items of its bay tighter, so its drives hold a fifth more. The price is time: every read from the bay waits two ticks longer. On a hard disk that is a small part of the wait and worth it; on NVMe, whose reads are quick, it triples the wait. The drives' labels do not change: the room comes from what each item takes on them, so a compressed drive taken out of its bay can show more than full.

> [!DEFINE] Data Compressor
> A service of a server bay that fits a fifth more items on its drives, at two ticks more on every read.

## If something goes wrong

> [!PROBLEM] A service does not answer.
> Its server is off. Turn the server on.

> [!PROBLEM] The index says a bay is unconfirmed after a hot swap.
> The bay has no Integrity Monitor. Install it on that bay, or rebuild the index by hand with the reindex command.

> [!PROBLEM] The install says a service only installs on a server in a rack.
> You are installing it on a computer that is not a rack server. Take over a server of the rack with Remote Control, or reach it through the rack's monitor, and install it there.

> [!SEE] jsc:server_racks, jsc:mainframe_services, jsc:programs
