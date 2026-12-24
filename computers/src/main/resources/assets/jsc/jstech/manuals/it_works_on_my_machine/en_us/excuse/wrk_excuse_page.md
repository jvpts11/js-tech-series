---
section: wrk_excuse_parts
order: 751
---
# Four ways to keep two programs apart

You have one good server and two things for it to do. They want the same port, or two different systems, or one of them eats the memory the other was sitting on. You could buy a second server. Everybody who sells servers agrees with that plan.

Or you split the one you have. There are three ways, each cheaper and thinner than the last.

> [!DEFINE] Host
> The machine that carries the others. It keeps a little of itself for itself, as every landlord does.

> [!DEFINE] Guest
> A virtual machine: a whole system that runs inside the host, on the processors and the memory it was given.

> [!DEFINE] Container
> A program in a box with all it needs. The box has walls and no foundations: it stands on the host's own system.

Table: What each way costs

| Way | What each one has of its own | What you pay |
| --- | --- | --- |
| Another server | Everything | A server, its energy, and its place in the rack |
| A virtual machine | A system, a name, an address, files | Its memory, and 2% to 8% of its processors |
| A zone, on Solarix | A name, an address, files, services | 128 MB, since it shares the system |
| A container | Its program and its limits | What the program holds |

Read it from the top for safety and from the bottom for thrift. Different systems need virtual machines. Two sites that both insist on port 80 need two addresses, so virtual machines or zones. Ten copies of the same thing want containers.

> [!NOTE] None of this makes the server any bigger. A server cut into eight gives you eight eighths, less the crumbs.

> [!PROBLEM] You split the server, and everything got slower.
> It was doing all it could already. Give each part less to do, or find the money for the second server after all.

> [!SEE] jsc:virtual_machines, jsc:containers_and_helmsman, jsc:server_racks
