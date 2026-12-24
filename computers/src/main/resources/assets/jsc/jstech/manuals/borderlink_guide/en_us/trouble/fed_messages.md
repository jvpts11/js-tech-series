---
section: fed_trouble_parts
order: 613
---
# Every message, and what to do

An Operation that crosses a line says why it stopped in its details on the Operations tab, and BorderLink's log says when a line came up or went down. Here is each message, and what you do about it.

Table: What an Operation across the line says

| Message | What to do |
| --- | --- |
| `... does not let this network ...` | The far network's port does not allow it. On that gateway, turn the right on for the port your network comes in by. |
| `Refused: ... its gateway's port ... does not let it. On ...'s gateway: borderlink port ... on` | The same, and the end of the message is the very command to type at the far gateway's prompt. |
| `Refused: ... has no room for ... (its storage is full). Nothing was moved; ...` | The far network is full. Free room there, or send less. |
| `this network is federated with no network called ...` | Name the network as the Federated tab names it. |
| `this network has no Mainframe running ...` | Your own Mainframe is off. Switch it on. |
| `... is not loaded: waits for its chunks` | It goes on by itself when the far side's chunks load. If they are loaded, that network's Mainframe is off: switch it on. |
| `The line to ... went down: interrupted` | Bring the line back up ([](jsc:fed_line_lost)). |
| `The line fell: ... items in transit were lost` | They are gone. Bring the line back up, and send again. |
| `... is not reached now: what the order needed from it did not come` | The far network dropped out; run the order again once the line is up. |

> [!PROBLEM] A line stays down.
> Check that both gateways run, with BorderLink, that the cable is in the port of a card, and that each card is as new as the line. Both ports must be on.

> [!PROBLEM] The line is up, but neither network sees the other's items.
> They federate only with a Mainframe on each side. Then check, in the far gateway's BorderLink, what its port lets your network do.

> [!PROBLEM] An order short of items does not draw on the other network.
> The far gateway decides: turn on fill for your port there, and craftfor to let it craft for your orders.

> [!PROBLEM] Your overflow is not kept on the other network.
> Turn on store for your port on the far gateway; the far network also needs room for it.

> [!PROBLEM] A website, a remote desktop or a program of the other network refuses yours.
> Turn on call for your port on the far gateway.

> [!PROBLEM] Items cross slowly, though the line is fast.
> A gateway passes no more in a tick than its processors can handle. Give the weaker one more, or better, processors ([](jsc:fed_gateway_computer)).

> [!SEE] jsc:fed_rights_table, jsc:wan_gateways
