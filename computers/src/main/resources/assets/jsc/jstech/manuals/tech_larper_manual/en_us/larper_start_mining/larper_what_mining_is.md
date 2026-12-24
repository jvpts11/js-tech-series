---
section: larper_start_mining
order: 1
icon: jsc:tech_larper_manual
---
# What mining is, and what you need

Teracoin, TRC for short, is the cryptocurrency of the world: one chain of blocks for the whole server. Mining is how TRC are made. A miner spends its hashrate trying to find the next block of the chain, and whoever finds it is paid the block's reward at the address the miner was told to pay.

What do you do with TRC? You print items with them on a 3D printer ([](jsc:printers_3d)), buy from the shops and websites of other players ([](jsc:opensouk)), or send them to a friend.

> [!DEFINE] Hashrate
> How many tries a second a miner makes at the next block, in hashes a second (H/s). More hashrate finds blocks more often.

> [!DEFINE] Payout address
> The address of your wallet, which a miner pays what it earns. It starts with trc1q, or trc1z.

## What you need

1. A wallet. Install the Crypto Wallet on any computer of the Transition or later whose system has a desktop, let it make a wallet, and copy the wallet's address from its Receive tab ([](jsc:teracoin)).
2. Something that hashes: any computer of the Transition or later with the Blockwright miner installed ([](jsc:larper_miner_prompt)), a Mining Computer with graphics cards on its risers ([](jsc:larper_mining_computer)), or an ASIC ([](jsc:larper_asics)).
3. Energy for it. Mining costs the watts of everything that hashes, all the time it runs ([](jsc:power_supplies)).
4. For a pool, a network: the miner, and the rack server that runs the pool, joined by data cables ([](jsc:larper_mining_pool)). Mining alone needs no network.

The Crypto Wallet, the Blockwright miner, the Mining Pool and the Mining Panel are programs of the Transition, all by Blockwright. You find their discs in the abandoned buildings of that era ([](jsc:abandoned_buildings)), you buy them from a Programmer who reached level 3 ([](jsc:computer_villagers)), or you install them by name once your network's Mirror has them ([](jsc:mirror)).

## Alone or in a pool

Mining alone, a block's whole reward is yours, but only when your machine finds the block itself, and a small machine may take days to. In a pool, every block the pool finds is shared out by the work each miner gave since the last one: less each time, but every time. Mining alone, miner status says how long a block should take you, so you can choose.

{{table}} compares the machines you can mine with.

Table: Who mines how much

| Miner | Hashrate | Draws |
| --- | --- | --- |
| A computer's processor | its capacity | the computer's watts |
| A Transition rig of four cards | about 13,600 H/s | its parts' watts |
| A Standard rig of six GTX 1060s | about 157,000 H/s | its parts' watts |
| An Advanced rig of eight RX 6600s | about 467,000 H/s | its parts' watts |
| Forge S1 ASIC (Standard) | 1,000,000 H/s | 1,400 W |
| Forge A2 ASIC (Advanced) | 10,000,000 H/s | 3,200 W |

A rig makes what its cards make together, so the same rig makes more or less with other cards: eight RX 580s make about 233,000 H/s. A graphics card hashes ten times its power, the number on its own page ([](jsc:graphics_cards)).

A block comes about every two minutes, however many of you mine: the chain grows harder as more hashrate joins it, so the same machine earns less on a busy server ([](jsc:teracoin)).

> [!SEE] jsc:teracoin, jsc:larper_miner_prompt, jsc:larper_mining_pool
