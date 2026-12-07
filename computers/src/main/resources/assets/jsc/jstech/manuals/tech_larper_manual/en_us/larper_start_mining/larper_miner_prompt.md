---
section: larper_start_mining
order: 2
icon: jsc:mining_computer_transition
---
# The miner at the prompt

Every computer that mines, a Mining Computer included, does it with the Blockwright miner. Install it as you install any program ([](jsc:programs)), then work it from the computer's prompt: Command Prompt or Megashell on Frames, a terminal on Linux, a BSD or UNIX, or over ssh ([](jsc:remote_access)).

## Mining for the first time

1. Give it your address: type miner --address and the address you copied from your wallet.
2. It starts mining in front of you at once, and says what it hashes, whom it mines for and whom it pays.
3. Type Q to stop it.

The computer keeps the address. Run miner again, with no address, and it pays the same one, and says so in full on its first lines. Give miner --address another address whenever you want it to pay a different one.

## Mining while you do something else

Typed alone, miner mines only while it stands in front of you. miner start keeps it mining in the background, whenever the computer is on, and miner stop ends it. miner status says how it goes: its pool, its hashrate, its share of the round, and the last pay.

A miner left mining at the prompt goes on mining in the background when the world is loaded again: miner status shows it, and miner stop ends it.

## Choosing a pool

With no pool named, the miner mines for the first pool of its network, or alone when the network has none. miner --pool and a pool's name mines for that pool; miner --alone mines for you alone, even with pools about. A Mining Computer can also start mining by itself: turn on Mine at start in its screen ([](jsc:larper_mining_computer)).

```command
id: jsc:command/mc_net/miner
```

> [!SEE] jsc:larper_mining_pool, jsc:larper_when_it_fails
