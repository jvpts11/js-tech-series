---
section: cryptocurrency
order: 114
icon: jsc:monitor
covers: [jsc:vaultis_coldkey]
---
# Teracoin and the Crypto Wallet

Teracoin, TRC for short, is the cryptocurrency of the world: one chain of blocks for the whole server, owned by nobody. Miners find its blocks and are paid in TRC. You keep yours in a wallet, send them to other players, and turn them into items on a 3D printer.

> [!DEFINE] Teracoin
> The world's cryptocurrency, TRC. A TRC divides into eight decimal places.

> [!DEFINE] Wallet
> A file on a computer's disk that keeps the key of one address. Whoever has the file can spend what the address holds.

> [!DEFINE] Crypto Wallet
> Blockwright's program that makes wallets, shows their balance and their history, sends TRC and prints with them.

## Your first wallet

The Crypto Wallet is a program of the Transition, by Blockwright. Its DVD turns up in the chests of the abandoned buildings of that era ([](jsc:abandoned_buildings)), a Programmer sells it ([](jsc:computer_villagers)), and a Mirror that has it installs it by name ([](jsc:mirror)). Install it on a computer of the Transition or later, as you install any program ([](jsc:programs)). It needs a system with a desktop, so it does not run on MC-DOS or MC-NET.

The first time you open it, it offers to make a wallet: give it a name, and it saves the wallet's file in the Wallets folder of the computer's documents. With a USB stick in the computer, tick the box to save a copy on it as well. The wallet starts empty. TRC come into it when you mine ([](jsc:mining)), when you sell something ([](jsc:opensouk)) or when another player sends you some: give them the address on its Receive tab.

The same wallet keeps Ethera, the second chain ([](jsc:ethera)): the TRC and ETA buttons at the top right switch it between the two, and the first switch to ETA gives the wallet its Ethera address. The coins live on the chain, at the wallet's address, not in its file. Copying the file copies the access, not the coins: whoever has a copy spends the same balance. Lose every copy and the TRC are gone for good, so keep a copy somewhere safe.

Table: The wallet's tabs

| Tab | What it does |
| --- | --- |
| Overview | The balance, what waits for the next block, and the latest moves. |
| Send | Sends TRC to an address. A send has no fee: it waits for the next block, or ten minutes when no block comes. |
| Receive | The wallet's address, to copy, also drawn as a square of blocks to show across a room. |
| Transactions | Every move of the wallet: received, sent, paid by a pool and printed. |
| Staking | On Ethera, the wallet's validators and the staking pools of the network ([](jsc:staking)). |
| Print | Prints items on the 3D printers linked to the computer ([](jsc:printers_3d)). |
| Wallets | The wallets on this computer, to open one or make another, and how each one's key stands against a quantum computer. |

## The Vaultis Coldkey

The Vaultis Coldkey is a cold wallet, from the Transition on: a small device with a screen and two buttons whose Teracoin key never leaves it. Plug it into a USB port of a computer's case, or of a Mainframe's I/O Module, as a stick; the Crypto Wallet lists it with the computer's wallets, as cold, in USB and the port's number, and the first computer that sees it gives it its address. Give it another name at an anvil.

> [!DEFINE] Cold wallet
> A wallet whose key lives on a device of its own and is never copied to a computer. Whoever has the device spends the coins; a copy of a computer's files does not.

To send from it, open it on the Wallets tab, fill the Send tab and press Send. The wallet shows the Coldkey and what its own screen says it signs: the amount and the address. Press its right button to sign, or its left to reject; nothing leaves it until you press the right one. In the hand, its screen shows its address and the balance it last saw. It keeps Teracoin alone: switched to ETA, the wallet does not list it. Nor does it pay for a print: the 3D printers take TRC from a wallet's file only.

```recipes
type: jsc:transition_electronics
making: jsc:vaultis_coldkey
```

## Paying a website

A website that sells for TRC, as OpenSouk ([](jsc:opensouk)), never sees your wallet's key. Paying there opens your Crypto Wallet on its Pay window instead: who asks and the certificate that vouches for its name, what for, the amount, the wallet that pays and its balance after, where the TRC go and how long they are held. Type the wallet's PIN and press Pay, or Reject. The wallet's first payment asks you to choose its PIN, four characters at least. A Coldkey signs on its right button instead.

> [!DEFINE] PIN
> A wallet's own code, chosen at its first payment to a website. The wallet's file keeps a hash of it, never the PIN; every payment after asks for it.

## Quantum computers and your wallet

A wallet's address does not show its public key. The first thing the wallet spends, a send, a print or a stake, puts that key on the chain for anybody to read. From it, a quantum computer of 2,330 logical qubits finds the key that spends ([](jsc:quizkit)). Such machines come at the very end of the Exa, and not many networks have one. When one does, a wallet that has spent is not safe.

Table: The Key column of the Wallets tab

| It says | What it means |
| --- | --- |
| Not shown yet | The wallet never spent. Nobody can start from it. |
| Exposed | It has spent. Send what is left to a new wallet. |
| ML-DSA | It signs in a way no quantum computer forges, whatever it spends. |

> [!DEFINE] ML-DSA
> A way to sign made to stand against quantum computers. A wallet's address says it has it: it starts with trc1z, or eta1z on Ethera, instead of trc1q and eta1q.

An Exa computer makes wallets that sign with ML-DSA: New wallet has a box for it, ticked at first. Older computers do not know how, and an ML-DSA wallet made on an Exa computer works on them all the same.

## Blocks, the difficulty and the reward

A block comes about every two minutes: once enough mine to keep that pace, the whole world earns about 1,500 TRC an hour, shared by whoever finds the blocks. Each second, each miner's chance of finding it is its hashrate divided by the difficulty, which changes every ten blocks to keep that pace. A block pays 50 TRC, halving every 2,100 blocks, and one block in twenty also brings a rare item, such as a diamond, into the network storage of the machine that found it. With no network, or no room left in its storage, the item drops at the machine. Your server's settings may give other numbers.

## The server's settings

The server's operator sets the chain in the [teracoin] section of jscomputers-server.toml. {{table}} shows each setting and what it does to the TRC a server earns an hour.

Table: Teracoin's settings

| Setting | What it does | Its TRC an hour |
| --- | --- | --- |
| `target_minutes` (2) | A block's target time. | Shorter brings more blocks an hour, so more TRC. |
| `reward` (50) | What a block pays, in TRC, before any halving. | More per block, more an hour. |
| `halving` (true), `halving_blocks` (2,100) | Whether the reward halves, and every how many blocks. | Off, it never falls. |
| `floor_days` (100) | The difficulty never falls below a floor: its start, plus its start again every this many world days. | A higher floor slows a server whose miners went quiet. |
| `adjust_difficulty` (true) | Whether the difficulty follows the miners. | Off, TRC an hour grows with every card mined on, without limit. |
| `fixed_difficulty` (0) | The difficulty kept with the adjustment off; 0 keeps the start, 8,000,000. | Lower is richer, higher is poorer. |
| `most_adjustment` (4) | The most one adjustment moves the difficulty, from 1.1 to 16. | Higher catches up faster, and swings further. |
| `adjust_blocks` (10) | Every how many blocks the difficulty is adjusted, from 1 to 2,016. | Fewer follow the miners sooner. |
| `rare_item_chance` (0.05) | The share of blocks that also bring a rare item. | Items, not TRC. |
| `rare_items` | The rare items a block may bring: a diamond, an emerald, a netherite scrap, an ancient debris or an enchanted golden apple, at first. | Items, not TRC. |
| `quantum_attacks` (true) | Whether a quantum computer finds the key of a wallet that has spent. | None: off, every wallet is safe. |

When a window of blocks runs four times its expected time without its blocks, the difficulty falls at once by the time gone, four times at most. So a server that lost its big miners does not wait hours for its next block.

An operator puts the reward back to its first value with the command /jstech crypto halving reset, and the halvings count again from there. The prices of the 3D printers have a section of their own ([](jsc:printers_3d)).

## If something goes wrong

> [!PROBLEM] The wallet says to sign it on the Coldkey.
> The send comes from a Coldkey. Press the right button of the Coldkey drawn in the wallet.

> [!PROBLEM] The Coldkey is not in the wallet's list.
> Plug it into a USB port on the case's front, and switch the wallet to TRC: the Coldkey keeps Teracoin alone.

> [!PROBLEM] The wallet says its file no longer holds its key.
> The file is gone or was changed. Open another wallet in the Wallets tab, or copy the file back from where you kept it.

> [!PROBLEM] A send says that is not a Teracoin address.
> Copy the address again from the other wallet's Receive tab: it starts with trc1q, or trc1z when it signs with ML-DSA.

> [!PROBLEM] TRC left the wallet and you did not send them.
> Somebody has its key: a copy of its file, or a quantum computer, if the Wallets tab says Exposed. Move what is left to a new wallet at once.

> [!PROBLEM] A send waits a long time.
> It waits for the next block. When none comes for ten minutes, it goes through on its own.

> [!PROBLEM] The Crypto Wallet will not install.
> It needs a computer of the Transition or a later era, running a system with a desktop. Install it on Frames, Linux, a BSD, UNIX or a Quince system, not on MC-DOS or MC-NET.

> [!PROBLEM] The Pay window says the payment is gone.
> It waited too long, or what it paid for was sold meanwhile. Press Pay on the website again.

> [!SEE] jsc:mining, jsc:mining_pools, jsc:printers_3d, jsc:opensouk, jsc:quizkit
