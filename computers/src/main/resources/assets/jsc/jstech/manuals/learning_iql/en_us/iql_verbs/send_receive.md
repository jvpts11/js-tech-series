---
section: iql_verbs
order: 376
---
# SEND, RECEIVE and the other networks

Your network can trade items with another one far away, once a WAN Gateway Computer stands at each end of the line between them ([](jsc:wan_gateways)). SEND gives, and RECEIVE takes. Each port of a gateway grants what the network at its far end may do, so each request needs its right switched on at the other side.

> [!DEFINE] federated network
> Another network joined to this one through WAN Gateway Computers, by the rights its port grants.

{{table}} shows the requests.

Table: The requests between networks

| Request | The right it needs | An example |
| --- | --- | --- |
| `SEND` | `send` | `SEND 64 iron_ingot TO NETWORK 'Base B'` |
| `RECEIVE` | `take` | `RECEIVE 64 iron_ingot FROM NETWORK 'Base B'` |
| `CRAFT ... ON` | `craft` | `CRAFT 64 torch ON NETWORK 'Base B'` |
| `QUERY items ON` | `see` | `QUERY items ON NETWORK 'Base B' WHERE qty > 100` |
| `QUERY hosts ON` | `call` | `QUERY hosts ON NETWORK 'Base B' WHERE state = 'running'` |
| `LOCK ... ON` | `take` | `LOCK 64 iron_ingot ON NETWORK 'Base B' AS 'rocket' FOR 10m` |

You name the other network as its players named it, or by its short id when it has no name. The Federated tab of the Network program shows it ([](jsc:network_interactor)).

`QUERY hosts ON NETWORK` lists the other network's computers by their full names, which are what `ping`, `ssh` and a browser take from here ([](jsc:names_and_domains)).

SEND ALL TO NETWORK sends everything this network keeps. What the far network has no room for stays here. With no quantity, a SEND, a RECEIVE and a CRAFT ... ON ask for one item only.

RECEIVE puts what comes into this network's storage, or into the server named after TO. FROM ANY NETWORK takes from the first network that holds it, in the order of the ports. A far network serves first what it locked FOR NETWORK for this one ([](jsc:lock_unlock)). What a CRAFT ... ON makes stays on the other network, so RECEIVE it when it is done.

```iql base_b.iql
RECEIVE 16 diamond FROM NETWORK 'Base B' TO 'srv-02'
RECEIVE 64 coal FROM ANY NETWORK
COUNT diamond ON NETWORK 'Base B'
```

Each side logs its half in its Operations log, and a network between them logs the relay.

## Other mods' networks

AE2, RS and CREATE take the place of a network, through the block that joins them: Applied Energistics 2 and Refined Storage ([](jsc:ae2_and_refined_storage)), and Create ([](jsc:create)). VIA picks the block when more than one joins it: the Logistics Uplink's name for Create, or the bridge's position for AE2 and RS.

```iql other_mods.iql
RECEIVE 64 copper_ingot FROM RS
QUERY items ON AE2 VIA '120, 64, -30'
SEND 64 iron_ingot TO CREATE VIA 'Depot uplink' ADDRESS 'Smeltery'
```

A SEND to Create is packed by the uplink's Packager, out of this network only. ADDRESS is the address the packages carry. With no address, they leave the Packager unaddressed. A RECEIVE from Create is an order, delivered to the uplink's own address.

What comes from another mod's network goes into your network's storage, never into one server. CRAFT ... ON and LOCK ... ON work with federated networks only.

## If something goes wrong

> [!PROBLEM] this network is federated with no network called <name>
> Check the name in the Federated tab, and that the line between the two gateways is up ([](jsc:wan_gateways)).

> [!PROBLEM] Refused: <network> gives <network> no items: its gateway's port <n> does not let it
> The other side has not granted that right. The message ends with the command to type at its gateway, such as borderlink port 2 take on.

> [!PROBLEM] <network> holds no free <item>
> The other network has none, or somebody locked it there. QUERY items ON NETWORK shows what it holds.

> [!PROBLEM] this network has no server called <name> to receive into
> Check the server's name, or leave out TO to receive into storage.

> [!PROBLEM] <uplink> packed none of <item>: its Packager is busy or not linked, or this network holds none free
> Check that the Packager stands against the uplink and is linked, and that the network holds that item free.

> [!PROBLEM] ADDRESS is said of a SEND TO CREATE only, whose packages carry one on their way out
> Only packages on their way out carry an address. Remove ADDRESS from the request.

> [!SEE] jsc:wan_gateways, jsc:lock_unlock, jsc:composed_operations
