---
section: larper_start_mining
order: 2
icon: jsc:mining_computer_transition
---
# The miner at the prompt

Every computer that mines, a Mining Computer included, does it with the Blockwright miner. It runs on every system, from the Transition on. Install it as you install any program ([](jsc:programs)), then work it from the computer's prompt: Command Prompt or Megashell on Frames, a terminal on Linux, a BSD or UNIX, or over ssh ([](jsc:remote_access)).

## Mining for the first time

1. Give it your address: type miner --address and the address you copied from your wallet.
2. It starts mining in front of you at once, and says what it hashes, whom it mines for and whom it pays.
3. Type Q to stop it.

How do you know it works? Each new block of the chain prints a line with its number, its difficulty and its reward. When your own machine finds one, the miner says so in green, and the reward shows in your wallet.

The computer keeps the address. Run miner again, with no address, and it pays the same one, and says so in full on its first lines. Give miner --address another address whenever you want it to pay a different one.

## Mining while you do something else

Typed alone, miner mines only while it stands in front of you. miner start keeps it mining in the background, whenever the computer is on, and miner stop ends it. miner status says how it goes: its pool, its hashrate, its share of the round, and the last pay.

A miner left mining at the prompt goes on mining in the background when the world is loaded again: miner status shows it, and miner stop ends it.

## Choosing a pool

With no pool named, the miner mines for the first pool of its network, or alone when the network has none. miner --pool and a pool's name mines for that pool; miner --alone mines for you alone, even with pools about. A Mining Computer can also start mining by itself: turn on MINE AT START in its screen ([](jsc:larper_mining_computer)).

## Another coin

miner --coin eta mines Ethera, the world's second coin, on your graphics cards alone, and only until the day it stops being mined ([](jsc:ethera)). Ethera has an address of its own, from the same wallet, and no pools. miner --coin trc goes back to Teracoin.

```command
id: jsc:command/mc_net/miner
```

> [!SEE] jsc:larper_mining_pool, jsc:larper_when_it_fails
