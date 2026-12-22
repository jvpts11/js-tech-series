---
section: iql_verbs
order: 376
---
# SEND, RECEIVE and the other networks

Each port of a WAN Gateway Computer grants what a federated network may do on this one ([](jsc:wan_gateways)). Each right has a request of its own that you write in IQL.

> [!DEFINE] federated network
> Another network joined to this one through WAN Gateway Computers, by the rights its port grants.

{{table}} shows the requests.

Table: The requests between networks

| Request | The right it needs | An example |
| --- | --- | --- |
| `SEND` | send | `SEND 64 iron_ingot TO NETWORK 'Base B'` |
| `RECEIVE` | take | `RECEIVE 64 iron_ingot FROM NETWORK 'Base B'` |
| `CRAFT ... ON` | craft | `CRAFT 64 torch ON NETWORK 'Base B'` |
| `QUERY ... ON` | see | `QUERY items ON NETWORK 'Base B' WHERE qty > 100` |
| `LOCK ... ON` | take | `LOCK 64 iron_ingot ON NETWORK 'Base B' AS 'rocket' FOR 10m` |

SEND ALL TO NETWORK sends everything this network keeps. What the far network has no room for comes back. RECEIVE puts what comes into this network's storage, or into the server named after TO. FROM ANY NETWORK takes from the first network that holds it, in the order of the ports. A far network serves first what it locked FOR NETWORK for this one ([](jsc:lock_unlock)).

```iql base_b.iql
RECEIVE 16 diamond FROM NETWORK 'Base B' TO 'srv-02'
RECEIVE 64 coal FROM ANY NETWORK
COUNT diamond ON NETWORK 'Base B'
```

Each side logs its half in its Operations log, and a network between them logs the relay.

## Other mods' networks

AE2, RS and CREATE take the place of a network, through the block that joins them. VIA picks the block when more than one joins it: the Logistics Uplink's name for Create, or the bridge's position for AE2 and RS.

```iql other_mods.iql
RECEIVE 64 copper_ingot FROM RS
QUERY items ON AE2 VIA '120, 64, -30'
SEND 64 iron_ingot TO CREATE VIA 'Depot uplink' ADDRESS 'Smeltery'
```

A SEND to Create is packed by the uplink's Packager, out of this network only. ADDRESS is the address the packages carry. With no address, they leave the Packager unaddressed. A RECEIVE from Create is an order, delivered to the uplink's own address.

## If something goes wrong

> [!PROBLEM] The result says the far network did not grant that right.
> Open the port on the far WAN Gateway Computer and give this network the right.

> [!PROBLEM] this network has no server called <name> to receive into
> Check the server's name, or leave out TO to receive into storage.

> [!PROBLEM] <uplink> packed none of <item>
> Check that the Packager stands against the uplink and is linked, and that the network holds that item free.

> [!PROBLEM] ADDRESS is said of a SEND TO CREATE only
> Only packages on their way out carry an address. Remove ADDRESS from the request.

> [!SEE] jsc:wan_gateways, jsc:lock_unlock, jsc:composed_operations
