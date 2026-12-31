---
section: fed_train_parts
order: 612
---
# Knot across a federation

One KnotHub can serve a whole federation. Keep it on the network that has the servers for it, and the players of every other network open its site and push to it as if it were their own.

They reach it by its full name: the server's, a dot, and the name of the network it is on, such as `http://srv-1.old-iron.com`. That is also how the address of a repository begins when it is given to Knot as a remote ([](jsc:knothub_service)).

The port of the KnotHub's network decides what each neighbour may do there, as it does for items ({{table}}).

Table: What a neighbour may do on a KnotHub

| The port lets it | It may |
| --- | --- |
| see | Open the site, clone and pull. |
| see and send | Push as well, to the repositories whose owners let that player write. |
| neither | Nothing: the site does not answer. |

A player's name is the same on every network, so nobody needs a second account.

> [!PROBLEM] The site opens, and the push is refused.
> The port lets your network see and not send. Ask the owner of that network to turn sending on, in their BorderLink. If it is on, ask the owner of the repository to add you.

> [!SEE] jsc:knot_and_knothub, jsc:fed_rights_table
