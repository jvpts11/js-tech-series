---
section: fed_down_parts
order: 610
---
# A line that goes down

A line goes down when either gateway stops, loses BorderLink, has its port switched off, or loses the cable between them. BorderLink then shows the port DOWN until you bring the line back, and the network's log says so.

What was crossing the line when it went down is lost, while the server's item_loss.network_split setting is on, as it is unless the server changes it: the Operation says the line to the far network went down, interrupted. With the setting off, the Operation waits for the line to come back instead.

An Operation whose far side is not loaded does not fail: it says the far network is not loaded and waits for its chunks. It says and does the same while the far network's Mainframe is switched off, for that takes no line down: the port stays UP, and the Operation goes on when the Mainframe runs again. An order that was waiting for items from a network that drops out fails, and says that network is not reached now.

Before you move a lot, see to it that neither end switches off halfway: give both gateways a UPS ([](jsc:upses)), and keep the far one loaded with a Network Anchor Card ([](jsc:expansion_cards)).

> [!SEE] jsc:fed_borderlink_window, jsc:fed_messages
