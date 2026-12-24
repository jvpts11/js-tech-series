---
section: cryptocurrency
order: 119
icon: jsc:gpu_vertex_gtx_1060
---
# Ethera and its Merge

Ethera (ETA) is the world's second cryptocurrency, on a chain of its own, and the same Crypto Wallet keeps it ([](jsc:teracoin)). You send it to other players, and stake it to earn more. At first you mine it, as you mine Teracoin, but only on graphics cards: its proof of work reads a large table, the DAG, at random for every hash, so a card mines it only while its video memory holds the whole DAG. Processors are of no use to it, and ASICs cannot mine it at all. Then, at a block the server sets, comes the Merge: from it on nothing is mined, and the blocks are made by validators, who stake 32 ETA each ([](jsc:staking)).

> [!DEFINE] DAG
> The table Ethera's proof of work reads. It grows by 8 MB every DAG epoch, a run of 60 blocks, so a card that holds it today stops mining some day.

> [!DEFINE] The Merge
> The block at which Ethera stops being mined and becomes proof of stake. The server's setting merge_height says which, 20,000 at first.

## Mining Ethera

Ethera is mined with the same Blockwright miner as Teracoin ([](jsc:mining)), told the coin with --coin. You need a computer with that miner installed and a graphics card of 2 GB of video memory or more. Each coin keeps its own address, so set an Ethera one once:

1. Open the Crypto Wallet and press ETA at the top right: the wallet makes its Ethera address the first time, an address that starts with eta1q.
2. Copy it from the Receive tab.
3. At the computer's prompt, type miner --coin eta --address and the address.

The miner lists each card, how much of its memory the DAG takes, and what it hashes; a card the DAG will outgrow soon is warned of in red. Ethera is mined alone: the Mining Pools are Teracoin's. With miner start it goes on in the background, as for Teracoin.

{{table}} shows when the DAG outgrows each size of card, with the server's first settings.

Table: When the DAG outgrows a card

| Video memory | The DAG outgrows it at | That is about block |
| --- | --- | --- |
| 2 GB | epoch 30 | 1,800 |
| 3 GB | epoch 158 | 9,480 |
| 4 GB | epoch 286 | 17,160 |
| 6 GB and more | after the Merge | never mined out |

The first block's DAG takes 1.77 GB, so a card of less memory never mines Ethera. A block comes about every fifteen seconds and pays 2 ETA; the difficulty follows the miners every ten blocks, as Teracoin's does.

## After the Merge

At the Merge's block the miners stop, each saying that Ethera merged and on which day, and that its cards still mine Teracoin: miner --coin trc. From then on, the validators make a block every twelve-second slot. The Crypto Wallet's foot says when the Merge came.

The server's operator sets Ethera in the [ethera] section of jscomputers-server.toml: target_seconds (15), the target time of a mined block; reward (2), what it pays in ETA, which never halves; and merge_height (20,000), the Merge's block, 0 to merge at once.

## If something goes wrong

> [!PROBLEM] The miner says no graphics card here holds Ethera's DAG.
> The DAG outgrew every card's memory. Put in a card with more video memory, or mine Teracoin with miner --coin trc.

> [!PROBLEM] The miner says it has no Ethera address to pay.
> Switch the Crypto Wallet to ETA, copy its eta1q address, and give it with miner --address.

> [!PROBLEM] The miner says there is nothing left to mine.
> Ethera has merged. Stake it instead ([](jsc:staking)), and mine Teracoin with the same cards.

> [!SEE] jsc:teracoin, jsc:mining, jsc:staking
