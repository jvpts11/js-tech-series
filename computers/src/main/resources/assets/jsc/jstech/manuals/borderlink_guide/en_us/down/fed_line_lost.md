---
section: fed_down_parts
order: 610
---
# A line that goes down

A line goes down when either gateway stops, loses BorderLink, has its port switched off, or loses the cable between them. BorderLink then shows the port DOWN until you bring the line back, and the network's log says so.

What was crossing the line when it went down is lost, while the server's item_loss.network_split setting is on, as it is unless the server changes it: the Operation says The line to its far network went down: interrupted. With the setting off, the Operation waits for the line to come back instead.

An Operation whose far side is not loaded does not fail: it says the far network is not loaded and waits for its chunks. An order that was waiting for items from a network that drops out fails, and says that network is not reached now.

> [!SEE] jsc:fed_borderlink_window, jsc:fed_messages
