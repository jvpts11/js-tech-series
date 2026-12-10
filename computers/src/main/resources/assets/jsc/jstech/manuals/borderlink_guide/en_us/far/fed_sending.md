---
section: fed_far_parts
order: 608
---
# Sending from IQL and from Sigma

IQL sends what your network keeps across, naming the network as the Federated tab names it ({{table}}).

Table: Sending with IQL

| Typed | What it sends |
| --- | --- |
| `MOVE ALL TO NETWORK 'Harbour'` | Everything your network keeps. |
| `MOVE ALL iron_ingot TO NETWORK 'Harbour'` | All of one item. |
| `MOVE 64 iron_ingot TO NETWORK 'Harbour'` | That many of it. |

Each item crosses as an Operation of its own, which takes the items out of storage only as it starts across, and puts back what the far network has no room for.

A Sigma program asks the same with Network.SendTo(network, item, amount) and Network.SendAllTo(network), from Sigma# 3 ([](jsc:operations_library)). Channel.Send carries a value to the programs of the networks federated with yours that let it send there, a tick later for each border it crosses ([](jsc:messaging_library)).

> [!SEE] jsc:fed_federated_tab, jsc:fed_messages
