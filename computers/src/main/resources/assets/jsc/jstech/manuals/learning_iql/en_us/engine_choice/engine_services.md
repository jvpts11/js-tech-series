---
section: engine_choice
order: 394
icon: jsc:mainframe
---
# Starting, stopping and replacing an engine

You start, stop and replace engines in the Services tab of the Network Manager, on the Mainframe itself ([](jsc:network_manager)). The tab's header card shows the engine and the state it is in, in one word: Running or Replacing. When none runs, the card says so instead. The buttons under it depend on that state.

```drawing jsc:desktop 97 The Services tab: the Midsoft IQL Server running on its Mainframe, two Subframes lending their share.
{"system":"jsc:frames_10","windows":[{"program":"jsc:network_manager","x":6,"y":6,"w":340,"h":210,"example":"services"}],"zoom":1.5,"zoom_x":0,"zoom_y":0}
```

## The buttons

{{table}} shows which buttons you see, and which of them you can press.

Table: The buttons of the Services tab

| State | Buttons | What you can press |
| --- | --- | --- |
| Running | Configure..., Stop, Replace... | Stop and Replace are available; Configure... is always greyed out. |
| Replacing | Configure..., Stop, Replace... | Nothing: all three are greyed out. |
| Stopped, or none chosen | Start... | Start..., when any engine is installed. |

A button does what it says or nothing at all. If the server refuses a press, nothing happens and the tab shows the true state again.

## Stopping an engine

Stop asks nothing. It stops the active engine, which stays installed and chosen. Until you start an engine again, the network has no engine running.

The tab then says "No Network Operations Engine is running". Storage stays, and the Operations in flight carry on. You can still take and store items, but crafts and everything typed in IQL are refused until an engine runs.

An engine runs only while its Mainframe is on. When the Mainframe is turned off, the engine stops with it, and when you turn it on again the engine starts by itself.

## Starting an engine

1. Press Start... in the Services tab.
2. Choose the engine in the list titled "Start a Network Operations Engine".
3. Press Start to confirm.

The list starts with the first stopped engine selected. Its note says "The engine starts at once and plans every new request."

If you choose an installed engine that is not the active one, the network switches to it at once. The timed steps of a replacement do not run then.

## Replacing an engine

A replacement switches the network from the running engine to another installed one. It takes time, and the tab shows Replacing until it ends. The new engine starts at the end.

> [!DEFINE] Replacement
> The timed switch from one installed engine to another, during which no engine plans.

1. Install the new engine, as below, if it is not in the tab's list yet.
2. Press Replace... in the Services tab.
3. Choose the engine in the list titled "Replace the Network Operations Engine".
4. Read what the dialog says, then press Replace to confirm.

It worked when the card names the new engine and says Running. In the dialog, the Replace button is greyed out when the engine you chose is the one already active ({{table}}).

Table: What the Replace dialog says

| Line of the dialog | What it tells you |
| --- | --- |
| New requests go to <new engine>. | Every request from now on is planned by the new engine. |
| The <number> Operations in flight finish on the plans they started with. | Work already running is not planned again. |
| Scripts written in <maker of the old engine>'s own statements may stop working; the IQL core works on every engine. | Statements that use the old engine's extras may fail, but core IQL still works. |
| <Subframe> will take no work until it runs <new engine> too. | A Subframe takes work only when it runs the same engine as the Mainframe. |
| No other engine is installed on this Mainframe. Install one from its disc to replace this one. | There is nothing to switch to yet. |

> [!DEFINE] Subframe
> A second Mainframe on the network, which lends its power to the first when both run the same engine.

## How long a replacement takes

A replacement takes 40 ticks, plus one tick for every four item types the network stores, up to 2,400 ticks. A tick is the game's basic time step: 20 ticks make a second.

> [!DEFINE] Tick
> One twentieth of a second in the game.

> [!DEFINE] Item type
> One kind of item the network stores, such as an iron ingot.

Table: How long a replacement takes

| Item types stored | Time |
| --- | --- |
| 0 | 40 ticks, 2 seconds |
| 400 | 140 ticks, 7 seconds |
| 9,440 or more | 2,400 ticks, 2 minutes |

The progress window moves through the steps of the replacement in turn. N in the Keep step is the number of Operations still running.

Table: The steps of a replacement

| Step on the progress window | Share of the time |
| --- | --- |
| Stop taking new plans | 2% |
| Keep N Operations in flight on their plans | 2% |
| Stop <old engine>, or Nothing to stop when the network had none | 2% |
| Start <new engine> | 2% |
| Discover storage and machines | 22% |
| Build indexes | 60% |
| Publish capabilities | 10% |

Building indexes takes the most time, because the network indexes each item type it stores. The window then says Ready.

While a replacement runs, no engine plans. The Operations already in flight carry on, but a new request that needs planning is refused until the new engine is ready. When the time ends, the new engine becomes the active one and starts.

## Installing an engine

An engine is a program, and you install it on the Mainframe as you install any other ([](jsc:programs)). Its disc lies in the chests of abandoned buildings of its era, and a Programmer sells it ([](jsc:abandoned_buildings), [](jsc:computer_villagers)). Put the disc in a drive joined to the Mainframe, then type the command at the Mainframe's prompt. The Mirror installs an engine by the same name, if your network has one ([](jsc:mirror)).

{{table}} shows the disc of each engine and what you type.

Table: Installing each engine

| Engine | Its disc | At the prompt |
| --- | --- | --- |
| Midsoft IQL Server | Legacy era, a CD | `install iqlengine` |
| NextgreIQL | Legacy era, a CD | `install nextgreiql` |
| Prophet YourIQL | Legacy era, a CD | `install youriql` |
| Prophet Database | Vintage era, a floppy | `install prophetdb` |

The install puts the engine in the Mainframe's list, at the version for the Mainframe's era. If no engine is chosen yet, the new one becomes the active engine and starts at once. If one is, the new engine waits in the list until you press Replace... or Start...

An install is refused when the engine is already installed, or when it was not made for the Mainframe's era.

> [!WARNING] Formatting the disk of the Mainframe removes every engine installed on it.

Removing the engine that runs leaves the network with no engine, as a stop does.

## The iqlengine command

The Midsoft IQL Server also has a command of its own, typed at the Mainframe's prompt: iqlengine. The engine runs on the Mainframe, so the command is there and nowhere else: on a PC, the prompt answers that it does not know the word. A Mainframe without the Midsoft IQL Server installed does not know it either.

{{table}} shows the iqlengine verbs.

Table: The iqlengine verbs

| Verb | What it does |
| --- | --- |
| `start` | Starts the Midsoft IQL Server, and switches the network to it at once if another engine is active. |
| `stop` | Stops the Midsoft IQL Server, but only while it is the active engine and running. |
| `status` | Shows whether the Midsoft IQL Server is running or stopped. |
| `role` | Shows the part this Mainframe's engine plays. With orchestrator or subframe after it, changes the part ([](jsc:subframes)). |

On a network that runs NextgreIQL, iqlengine stop answers that the Midsoft IQL Server is already stopped, because the Midsoft is not the active engine.

## If something goes wrong

> [!PROBLEM] You press Replace, and nothing happens.
> Replace is greyed out while a replacement runs, when the chosen engine already runs, or when the Mainframe is off. Read the state word first.

> [!PROBLEM] You press Start, and the tab still says no engine is running.
> The Mainframe ran out of memory, and its system ended the engine. Stop some of its programs or give it more memory, then press Start again.

> [!PROBLEM] The Replace dialog says no other engine is installed.
> Install another engine from its disc in a drive linked to the Mainframe.

> [!PROBLEM] The Services tab says no engine is installed.
> Put the engine's disc in a drive linked to the Mainframe, then install it.

> [!PROBLEM] A replacement takes longer than you expected.
> The time grows with the item types the network stores, up to 2 minutes.

> [!SEE] jsc:engine_problems, jsc:midsoft_iql_server
