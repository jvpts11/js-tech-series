---
section: cryptocurrency
order: 116
icon: jsc:server
---
# Mining Pools and the Mining Panel

Mining alone, you find a block now and then. A Mining Pool gathers the miners of a network that choose it and mines with all of them together; when it finds a block, it pays each miner its share. That is a steady income instead of a block now and then. Pools are Teracoin's: Ethera is always mined alone ([](jsc:ethera)).

> [!DEFINE] Mining Pool
> A service on a rack server that mines with its miners together and shares each block's reward by the work each gave.

> [!DEFINE] Mining Panel
> A desktop program that shows the pools of a network: their hashrate, their miners and the blocks they found.

Install the Mining Pool on a server in a rack of the network, from the Transition on ([](jsc:network_services)). A miner chooses it by its name, with miner --pool and the name, or with the pool button of an ASIC's window.

Installed, it works at once, with nothing to set: it takes every miner of the network, and a miner that names no pool mines for the network's first one. Its owner is whoever sits at the pool's own server: the Mining Panel shows its Settings tab there and nowhere else, so install the panel on that server too when you want to change something. There you set its name, its fee, who may join, and the owner's address, which the fee goes to; until that address is set, the pool takes no fee.

When the pool finds a block, it shares the reward by the work each miner gave since its last block, the miner's hashrate times the time it mined, less the pool's fee. The fee goes to the owner's address; the owner sets it from 0 to 100%, and it starts at 1%. Each payment shows in your wallet's Transactions tab as a pool payout ([](jsc:teracoin)).

{{table}} shows the Mining Panel's tabs.

Table: The Mining Panel's tabs

| Tab | What it shows |
| --- | --- |
| Pool | The pool's hashrate, what it pays an hour, a day and a week, the blocks it found and the difficulty. |
| Miners | Each miner, its kind, the address it pays, its hashrate and its share. |
| Blocks | The blocks the pool found, and who found each. |
| Settings | Only at the pool's own server: its name, its fee, its owner's address, who may join, and the miners asking to. |

The Mining Panel is a desktop program by Blockwright, of the Transition on, which you install on any computer of the network as you install any program ([](jsc:programs)).

On the Settings tab, Who may join is either "Any miner on the network" or "Miners I accept". With the second, each miner that asks to join waits in the list under "Asking to join": pick one, and press Accept or Refuse.

## If something goes wrong

> [!PROBLEM] A miner says its pool is not on the network.
> Check the pool's name in the Mining Panel, and give it again with miner --pool.

> [!PROBLEM] A miner says it waits for the owner.
> The pool takes only the miners its owner accepts. The owner accepts it in the Settings tab, at the pool's own server.

> [!PROBLEM] The Mining Panel has no Settings tab.
> You opened it on another computer. Open it on the pool's own server, through the rack's monitor or by Remote Control ([](jsc:network_services)).

> [!PROBLEM] The Mining Panel says "No Mining Pool on this network".
> No server of the network runs the pool. Install the Mining Pool on a server in one of the network's racks.

> [!SEE] jsc:mining, jsc:network_services
