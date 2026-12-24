---
section: wifi_program_uses
order: 525
---
# What a Sigma program reads

A program can tell whether its computer is on the Wi-Fi and how good the link is, to warn you or to wait before it copies something big. Your program reads the machine's Wi-Fi through Wireless, a built-in type of System.Machine that came with Sigma# 3: whether the machine joined, through which access point, at which standard, how fast and how strong ({{table}}).

Table: Wireless members

| Member | What it gives |
| --- | --- |
| `Wireless.Joined` | Yes when the machine is on its network through an access point. |
| `Wireless.AccessPoint` | The access point's name, as its network lists it. |
| `Wireless.Standard` | The standard of the machine's Wi-Fi card, such as 802.11n. |
| `Wireless.Speed` | How many items a tick the link carries. |
| `Wireless.Signal` | How strong the access point is where the machine stands. |

A machine on a data cable has not joined by Wi-Fi, even with a card in it: the cable carries it. The Book of Sigma gives every member in full ([](jsc:wireless_library)).

> [!SEE] jsc:wireless_library, jsc:wifi_reach_and_speed
