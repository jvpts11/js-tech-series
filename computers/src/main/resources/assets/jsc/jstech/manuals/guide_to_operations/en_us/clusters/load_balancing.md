---
section: clusters
order: 66
---
# Load balancing

Load balancing decides where a new item goes when several servers could take it. Spread your items, and no server fills while the others stand empty; and when a server stops, only its share of them is out of reach.

> [!DEFINE] Load balancing
> Sharing new items among the servers, so that no single server fills first.

You need a Server Router with at least two servers in one of its sections ([](jsc:datacenters)). Each section has its own balancing mode ({{table}}). Racks with no router have none.

Table: Balancing modes

| Mode | Screen label | What a new item does |
| --- | --- | --- |
| Round robin | ROUND-ROBIN | The next server in turn. The start rotates for each face. |
| Least loaded | LEAST-LOADED | Sorts the servers by free space, most free first, and fills in that order. |
| Manual | MANUAL | Fills the servers in the order of the list. |

Every section starts in ROUND-ROBIN. The router keeps its place per face, so each new write takes the next server in turn. A write is also split into even shares, one for each server of the section, so a stack you put away is spread over them.

ROUND-ROBIN suits a section of servers that are alike. Use LEAST-LOADED when some are much larger or fuller than others, and MANUAL when you want one server filled before the next.

## Changing a section's mode

Open the Server Router and click the mode at the end of that section's row ([](jsc:server_router)). Each click moves it on, from ROUND-ROBIN to LEAST-LOADED, then MANUAL, and back to ROUND-ROBIN. The BALANCE button of the Cluster Manager does the same ([](jsc:cluster_manager)).

The mode is for new items: what is already stored stays where it is.

## Inside one server

The modes choose the server. Inside it, the items fill the drives of its bay one after another. The Load Balancer service changes that: with it, each write goes to the emptiest drive first. Install it on the server itself, as any service ([](jsc:network_services)).

## If something goes wrong

> [!PROBLEM] All the items go to one server.
> If the section is in MANUAL, it fills the first server in the list. Press the button until it reads ROUND-ROBIN or LEAST-LOADED.

> [!PROBLEM] The bay's drives fill one after another.
> Run the Load Balancer service on that server.

> [!SEE] jsc:server_router, jsc:network_services, jsc:programs
