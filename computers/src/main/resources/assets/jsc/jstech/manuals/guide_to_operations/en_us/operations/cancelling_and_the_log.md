---
section: operations
order: 137
icon: jsc:mainframe
---
# Cancelling and the log

You can stop an Operation while it runs or waits: a craft of the wrong item, or a SELECT of a million. The log then keeps what every Operation did, so you can see later where your items went. The Operations page of the Network Manager lists the ones in flight ([](jsc:network_manager)). Click a row, and its popup shows the type, the item, the amount, the timing, the parts of its work and a Cancel button.

1. Open the Network Manager, and its Operations page.
2. Click the row of the Operation that you want to stop.
3. Press Cancel in the popup.

Cancelling hands back what the Operation held. The Operation then settles as DISCARDED on the next tick, and the log records it.

The Network Manager runs on the Mainframe only. On any other computer of the network, use the Operations tab of the Network program, where Pause and Cancel are buttons of the Operation you open ([](jsc:network_interactor)), or a prompt.

```table
{"caption": "The commands at a prompt", "rows": [[{"words": "Lists the Operations in flight, with their identifiers (IDs)"}, {"literal": "interac ops"}], [{"words": "Cancels one, by the start of its ID"}, {"literal": "interac cancel <id>"}], [{"words": "Does the same in IQL, which also pauses and retries"}, {"literal": "iql CANCEL OPERATION <id>"}]]}
```

What else you can do to an Operation in IQL, such as pausing it, is in the book Learning IQL ([](jsc:operation_life)).

## The log

The Mainframe keeps a log of the Operations that settled. It holds the last 256 Operations, newest first. The Log page of the Network Manager shows them among what happened to the machines. Press Operations over the list to see them alone, and type a word in Find in the log to look for an item or a player.

Table: What the log shows

| Part | What it tells you |
| --- | --- |
| Time | When the Operation settled. |
| ID | The start of its id, which commands take. |
| WHAT | The kind of Operation, such as SELECT or MOVE, and the item it worked on. |
| STATUS | Its state, such as done, partial or discarded ([](jsc:operation_states)). |
| BY | Who asked for it, or the machine it came from when nobody did. |

Click a row to see how much moved out of how much was asked, the reason when there is one, how long it waited and ran, and the parts of its work.

The Network program lists the same Operations on its Operations tab, on any computer. Open one there to read, under QUERY, the exact statement that set it going, when a statement did. Copy query puts it on your clipboard, and Open in the studio opens it in a query tab of the ISMS, to run it again or change it. In IQL, QUERY operations lists them too, with who asked, the day and the statement.

The Stats page of the Network Manager adds the log up, by kind, over the last hour, day or 7 days. It says "No Operation ran in that time." when none did.

## When the Mainframe stops

When you switch the Mainframe off, or its system is removed, everything in flight ends. Each Operation is settled as DISCARDED and logged, and what it held goes back to storage.

> [!WARNING] A sudden stop is not the same. When the Mainframe loses its power, or two Mainframes claim one network, what the Operations were carrying at that moment is lost ([](jsc:network_identity)). The event log says what and how much. A server can turn this off in its settings.

Leaving the world is not a stop. A save keeps the Operations in flight, and they go on when the world is back. If the Mainframe stays unloaded while the world runs for 24 hours, they are discarded and logged instead, and what they held is given back. The mod's configuration can change that time.

## If something goes wrong

> [!PROBLEM] The Operation is still in the list after I cancelled it.
> The Operation is settled as DISCARDED on the next tick, not at once. Wait one tick, and the list refreshes.

> [!PROBLEM] My Operation vanished after a reload.
> The Mainframe was out of the loaded world for more than 24 hours of play, so it discarded the Operation and logged it. Look for it in the log.

> [!PROBLEM] Items that were on their way are gone.
> The Mainframe lost its power, or met another Mainframe, while an Operation carried them. The Events view of the Log tab says what was lost. A steadier supply prevents it ([](jsc:power_supplies)).

> [!PROBLEM] The log says "No Operations logged yet."
> The log stays empty until an Operation settles. Wait until one finishes.

> [!SEE] jsc:operation_states, jsc:network_identity
