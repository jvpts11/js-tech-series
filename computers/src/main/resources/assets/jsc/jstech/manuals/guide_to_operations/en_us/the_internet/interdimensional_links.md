---
section: the_internet
order: 180
icon: jsc:ici_card
shows: [jsc:ici_card]
---
# Links between dimensions

A long-distance line ends in its own dimension. To federate a network with one in another dimension, such as your base in the Overworld with your farm in the Nether, you link their gateways instead. Both networks need a WAN Gateway Computer with an Interdimensional Communication Interface, an Exa card that takes a gateway's port. An older gateway takes it too, with its slot cut to its own speed ([](jsc:wan_gateways)).

> [!DEFINE] Interdimensional Communication Interface
> A WAN Gateway's card that links its port, by address, to a gateway in another dimension and federates the two networks.

## Linking two networks

Each side needs a network of its own, with its Mainframe, and a WAN Gateway Computer with the card, running BorderLink ([](jsc:fed_borderlink_window)).

1. Put the card in an expansion slot of each gateway.
2. On one of the two, open BorderLink and pick the card's port.
3. In Link to, type the other network's address: its public IPv4, its domain, or its name, as `nether-works.com`.
4. Press Link. The figures of the link appear, with Linked to and the name of the other network.

The far gateway's interdimensional port answers when it is on and links nowhere else, or links back to this network, so only one of the two has to dial. Once the link is up, the two networks are federated in both dimensions, as a line federates them: BorderLink's rights hold on each side, items cross, and programs call each other's servers.

Table: A link between dimensions

| Speed | Wait on every call | Power while linked |
| --- | --- | --- |
| 512 items a tick, or the gateway's own speed if slower | 20 ticks | 1.6 kW at each end |

Both gateways must be loaded. A gateway in a chunk that is not loaded is a link down: BorderLink says so, the event log writes it, and the link comes back when the chunk loads, which a Network Anchor Card keeps. Unlink, or an empty address, leaves the port to answer whoever dials it.

Some dimensions are marked against such links: no link reaches them nor leaves them. J's Space marks the Moon, Mars and space; a modpack may mark others.

## How to make it

The Exa bench makes the card ([](jsc:electronics_workbench)).

```recipes
type: jsc:exa_electronics
making: jsc:ici_card
```

## If something goes wrong

> [!PROBLEM] BorderLink says nothing answers to the address.
> No network goes by that address. Check the name, or use the network's public IPv4 from its Addressing tab.

> [!PROBLEM] The port says NO LINK, and the far dimension is marked against them.
> No link between dimensions reaches that dimension. Use a dimension that is not marked.

> [!PROBLEM] The link is down: the far gateway's chunk is not loaded.
> Keep that chunk loaded with a Network Anchor Card in the far gateway, or visit it.

> [!PROBLEM] The link is down: the far gateway does not answer.
> Its interdimensional port is off or linked elsewhere, or BorderLink is not running there. Go and see.

> [!PROBLEM] It says the other network is in this dimension.
> A link of this card crosses dimensions only. Join the two with a long-distance line instead.

> [!SEE] jsc:wan_gateways, jsc:addresses
