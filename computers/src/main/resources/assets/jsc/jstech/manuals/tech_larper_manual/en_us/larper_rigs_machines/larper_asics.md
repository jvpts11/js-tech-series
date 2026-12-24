---
section: larper_rigs_machines
order: 2
icon: jsc:asic_forge_s1
---
# The ASICs

An ASIC (application-specific integrated circuit) is a block made only to mine, by Blockwright. It has no system and no prompt: its window sets the address it pays and the pool it mines for, and it mines whenever it has its watts. The Forge S1 of the Standard hashes 1,000,000 H/s on 1,400 W, the Forge A2 of the Advanced 10,000,000 H/s on 3,200 W. You make each at the Electronics Workbench of its era ([](jsc:electronics_workbench)).

1. Place the ASIC, and bring energy to any of its faces.
2. To mine for a pool, bring the access cable of its era, or of an older era, to any of its faces too. An ASIC that mines alone needs no network.
3. Click it to open its window.
4. Type your wallet's address in the field under PAYS TO, and press SET.
5. Press the button under POOL to move it to the next pool of its network, or press Solo to mine alone ([](jsc:larper_mining_pool)).

The top of the window says what the ASIC is doing. {{table}} shows each word and what you do about it.

Table: What the top of the window says

| It says | What it means |
| --- | --- |
| MINING | It mines. Its fans turn, and each hashboard shows its heat. |
| NO POWER | No energy reaches it, or too little. |
| NO ADDRESS | It has no address to pay. Type one and press SET. |
| NO POOL | The pool it is set to is not on its network. |
| WAITING | The pool's owner has not accepted it yet. |

An ASIC mines Teracoin alone: Ethera is for graphics cards ([](jsc:ethera)).

> [!SEE] jsc:larper_mining_computer, jsc:larper_when_it_fails
