---
section: clusters
order: 60
---
# Subframes

A Subframe is a second Mainframe that helps the Mainframe of its network carry the work. When your Mainframe is alone, it does all the work itself, with its own capacity and queues. You add a Subframe when the queue keeps growing though every server answers ([](jsc:states_and_queues)).

A Subframe lends a share of its capacity. By default that share is 60%, set by the Subframe share in the mod's config. It lends its queues too, which are its graphics cards, so a Subframe without graphics cards lends capacity only.

A Subframe works only for a Mainframe that runs the same engine as it does ([](jsc:engines)). A Subframe without a Mainframe lends nothing.

There is no Subframe to craft. You make one out of a Mainframe by giving its engine the Subframe's role: tick Subframe on the Services tab of its Network Manager, or type iqlengine role subframe at its prompt. It then counts for no network conflict, keeps no index of its own and lends to the network's orchestrator.

> [!DEFINE] Orchestrator
> The Mainframe that runs its network: its index, its Operations and its engine.

## Adding a Subframe

1. Build a second Mainframe and give it a system, as on its own page ([](jsc:mainframes)). It comes with Midsoft IQL Server; if your orchestrator runs another engine, install that one ([](jsc:engine_services)).
2. Set its role before you join it to your network: tick Subframe on its Services tab, or type iqlengine role subframe at its prompt, which answers "this Mainframe's engine now plays subframe".
3. Join it to your network with backbone cable, as your first Mainframe ([](jsc:data_cables)).
4. Keep it switched on, running the same engine as your orchestrator. A Subframe that is off, or whose engine is stopped, lends nothing.

You know it works by the Services tab of your orchestrator's Network Manager: it lists the Subframes with what each lends, as "lends 120 it/t and 2 queues". It marks one that runs another engine as a reserve, and says who takes the network over if the orchestrator falls. Typed with no word after it, iqlengine role tells you which role this Mainframe's engine plays now.

Tick Orchestrator, or type iqlengine role orchestrator, to make it run the network again; if the network already has an orchestrator, that is a network conflict.

## When the orchestrator falls

When the orchestrator falls and nobody runs the network for 60 ticks, which is 3 seconds, the network is taken over. A Mainframe in failover goes first if there is one ([](jsc:failover)); otherwise a Subframe that runs the same engine, then one that runs another. Between two alike, the one that stands farthest west takes over.

The network's engine becomes the engine of the one that took over, and the Operations the fallen orchestrator was carrying are lost. The network's event log says who stopped, who took over, which engine runs now and how many Operations were lost.

## If something goes wrong

> [!PROBLEM] The screen says "No Subframes on this network."
> The network has no Subframe, so the Mainframe does all the work by itself.

> [!PROBLEM] The screen says a Subframe will take no work until it runs the same engine too.
> Make it run the same engine as its Mainframe ([](jsc:engines)).

> [!PROBLEM] The network goes into conflict when you join the second Mainframe.
> Its engine still plays the orchestrator. Set its role to Subframe, as in the steps above, and the conflict ends.

> [!PROBLEM] The Services tab says a Subframe "takes no work".
> Its own engine is stopped, or no orchestrator runs the network for it to lend to. Start its engine ([](jsc:engines)), and check that your orchestrator is switched on.

> [!SEE] jsc:states_and_queues, jsc:engines, jsc:failover, jsc:mainframes
