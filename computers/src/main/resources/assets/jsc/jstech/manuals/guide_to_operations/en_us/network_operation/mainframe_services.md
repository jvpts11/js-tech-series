---
section: network_operation
order: 107
icon: jsc:mainframe
---
# Services on the Mainframe

The Mainframe carries two kinds of software for its network: an engine that decides the network's work, and the Automation Engine that runs saved jobs. A new Mainframe ships with the Midsoft IQL Server installed and running, in the version of its age, so a first network needs nothing more.

The services of a Mainframe are on or off. They serve only while the Mainframe is powered, and they are removed when its disk is formatted.

## The engines

{{table}} shows the engines of the Mainframe.

Table: The engines of the Mainframe

| Engine | What it does |
| --- | --- |
| Midsoft IQL Server | Plans the network's work and answers it in IQL. The ISMS is its studio. ([](jsc:engines)) |
| NextgreIQL | Shows how it plans the network's work, and lets you take part in the planning. |
| Prophet YourIQL | The light and popular engine: plain IQL, fast and light on memory. |
| Prophet Database | You tell it which state the network is to keep, and it works out how to get there and stay there. |

NextgreIQL and Prophet YourIQL need a Mainframe of the Legacy era or later. The book Learning IQL says when each is worth it ([](jsc:iql_engines_overview)).

Only one engine plans the network's work at a time. An engine that you install becomes the active one when the network has none. Activating an installed engine makes it the one that plans, and the work the previous engine planned carries on, since an Operation belongs to the network once it is made.

Replacing an engine takes from 2 seconds to 2 minutes, longer the more kinds of item the network stores, and the network has no engine until the replacement is over. The window of the replacement shows the network going through these steps, in order:

1. Stop taking new plans.
2. Keep the Operations in flight on their plans.
3. Stop the old engine.
4. Start the new engine.
5. Discover the storage and the machines.
6. Build the indexes.
7. Publish the capabilities.
8. Ready: the new engine plans from now on.

## The Automation Engine

The Automation Engine keeps the network's jobs and fires them on time. You write and supervise those jobs in the Automation Manager ([](jsc:automation_engine)).

## Installing and working them

Every service but the first engine is one you install on the Mainframe yourself. Install an engine or the Automation Engine as you install any program, from its medium in a drive joined to the Mainframe ([](jsc:programs)). You find the discs in abandoned buildings, and a Programmer sells them ([](jsc:computer_villagers)).

You work the engines from the Services tab of the Network Manager ([](jsc:network_manager)). Its card names the active engine and says how it stands, Running, Stopped or Replacing, with the buttons Configure..., Stop, Start... and Replace... under it. Start... and Replace... open a list of the engines installed on the Mainframe: choose one, and confirm with Start or Replace. Every button is explained on its own page ([](jsc:engine_services)).

Under the engines, the tab lists the network's Subframes and says who takes the network over if this Mainframe falls ([](jsc:subframes)). OTHER SERVICES lists the Automation Engine and the network's Mirror Server, which can be on any of its computers ([](jsc:mirror)), each running or not installed.

A Mainframe with no desktop, such as one on MC-NET, has no Network Manager. There the Midsoft IQL Server answers to the iqlengine command at the prompt: iqlengine status, iqlengine stop, iqlengine start.

## If something goes wrong

> [!PROBLEM] The Services tab says No Network Operations Engine is running.
> Install an engine, or start the installed one. Until then the storage works, but crafts and queries are refused.

> [!PROBLEM] A replacement will not start.
> Another replacement is under way, the engine is not installed, the Mainframe is off, or the engine is already the running one.

> [!PROBLEM] The Services tab says no engine is installed on this Mainframe.
> Put the engine's install medium in a drive joined to the Mainframe, and install it there ([](jsc:engine_services)). It happens after its disk was formatted, which takes every service off.

> [!SEE] jsc:network_manager, jsc:engines, jsc:automation_engine
