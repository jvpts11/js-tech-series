---
section: larper_pools_pool
order: 2
icon: jsc:monitor
---
# Reading the Mining Panel

The Mining Panel is a desktop program, from the Transition on, that shows you the pools of your network: how much they hash, who mines for them, and the blocks they found. Install it on any computer of the network as you install any program ([](jsc:programs)). On the pool's own server it also has the tab where you change the pool.

With more than one pool on the network, pick the one to look at from the list at the top. {{table}} shows what each tab tells you.

Table: The Mining Panel's tabs

| Tab | What it shows |
| --- | --- |
| Pool | The pool's hashrate, what it pays an hour, a day and a week, the blocks it found and the difficulty. |
| Miners | Each miner, its kind, the address it pays, its hashrate and its share. |
| Blocks | The blocks the pool found, and who found each. |
| Settings | Only at the pool's own server: its name, its fee, its owner's address, who may join, and the miners asking to. |

## Who may join

On the Settings tab, Who may join is either "Any miner on the network", as a new pool starts, or "Miners I accept". With the second, a miner that offers itself waits in the list under "Asking to join", and says it is waiting: pick it, and press Accept or Refuse.

> [!PROBLEM] There is no Settings tab.
> You opened the panel on another computer. Open it on the server that runs the pool, at the rack's own monitor ([](jsc:kvm_switch)).

> [!SEE] jsc:larper_mining_pool, jsc:larper_when_it_fails
