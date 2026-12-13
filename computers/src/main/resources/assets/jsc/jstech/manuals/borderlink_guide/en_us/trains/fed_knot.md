---
section: fed_train_parts
order: 612
---
# Knot across a federation

A network that has no KnotHub of its own uses one on a network it is federated with. The port of the KnotHub's network decides, as it does for items: to read the repository, the port must let your network see; to push to it, the port must let your network send.

So you can keep one KnotHub for a whole federation, on the network that has the servers for it, and let each neighbour read or push as its port allows ([](jsc:knot_and_knothub)).

> [!SEE] jsc:knot_and_knothub, jsc:fed_rights_table
