# Teracoin

Teracoin (TRC) is the cryptocurrency of the world.

## The coin

Teracoin is one chain of blocks per world, owned by nobody, with one difficulty and one halving for the whole server,
never per network (making new networks escapes nothing). Single player has its own the same way. The chain is saved as
the world's state.

A **wallet** is a file on a disk, made by the Crypto Wallet, that keeps the key of an **address** (`trc1q8f3...`). The
address belongs to the wallet, not to the machine: taking the file to another computer takes the address, and two
wallets on the same machine are two addresses. TRC live on the chain, at the address. Copying the file copies the
access, not the coins (whoever has a copy spends the same balance); losing every copy loses the TRC for good. A TRC
divides into eight decimal places, as a bitcoin does.

## Mining

Mining is software: a **miner program** runs on a computer and spends its hashrate, which comes from the formulas that
already exist, the processors' capacity and the graphics cards' power ([Hardware](hardware.md)). It follows real
history: graphics cards take over from the processors in the Transition, and ASICs arrive from the Standard on.

- **The hashrate**, in hashes per second: a processor mines at its capacity, a graphics card at its power × 10. On a
  rig's risers mining ignores the slot cut, as real mining does. A Transition processor gives about 1,000 H/s, a
  Transition graphics card about 3,000, a Standard one about 26,000 and an Advanced one about 58,000; a Transition rig
  of four cards mines about 13,600 H/s, a Standard one of six about 157,000, an Advanced one of eight about 467,000,
  and the ASICs pass them all.
- **The Mining Computer** is the mining **rig**, the cheap option. A computer with no case, an open frame with mounting
  points that hold everything: a motherboard, a processor, memory, up to four power supplies, one disk and graphics
  cards on risers (4 in the Transition, 6 in the Standard, 8 in the Advanced and the Exa), all in view on the model:
  the supplies on the lowest of its three decks, the board on the middle one, the cards over it. It is a real computer:
  it runs a system and the miner, with no monitor needed, reached by ssh or the Mining Panel. It exists per era, from
  the Transition on: the Transition's in one block, the others two blocks wide. Its motherboard is the mining board of
  its era, with 4, 6 or 8 x1 slots, and each slot a riser of its era; both are items. The risers go in at the assembly
  window; the graphics cards are seated in the world: with a card in hand, the player aims at a free riser and seats it,
  and takes one out sneaking with an empty hand, only with the rig switched off. A riser takes cards of its era or
  older.
- **Its supplies add their watts** and share its cards in order, from the left; the first feeds the board too. The
  cards are shared among the supplies in it as it is switched on, and one put in later joins them. A supply that comes
  out, fails or is asked for more than it gives turns off the cards it feeds and no others: they do not pass to the
  other supplies until the rig is switched off. Without its first supply the whole rig stops. Each wears by what it
  gives ([Power](power.md)), and each has a colour, on its cables, on its cards' lamps and on the assembly window. A rig
  works with one supply, as every rig did before; its recipe is the same.
- **An ASIC** is a block made only to mine, per era, by Blockwright: the Standard's Forge S1 mines 1,000,000 H/s at
  1,400 W, the Advanced's Forge A2 10,000,000 at 3,200 W. It has no system: its window sets its payout address.
  Much more expensive in resources and in energy, but it earns much more.
- **The payout address:** every miner (the program on a rig, or an ASIC) has a payout address, set in its window or at
  the prompt (`miner --address trc1...`); the Crypto Wallet shows a wallet's address on its Receive button. Two players
  on the same network each put their own wallet's address on their machines.
- **Energy** is the real cost: mining draws the parts' watts ([Power](power.md)).

## Pools, the panel and the wallet

- **The Mining Pool:** a service on a rack server, from the Transition on ([Servers and racks](servers-and-racks.md)).
  It gathers the network's miners that choose it and pays each address its share of the work: a steady income instead
  of a block now and then. The pool mines with its miners' hashrate together; when it finds a block, the reward is
  shared in proportion to the work each miner gave (its hashrate × the time it mined) since the pool's last block,
  less the pool's fee, set by its owner from 0 to 100% (1% by default) and paid to the owner's address. The owner may
  take only the miners they accept: the requests wait in the pool's settings, which are set on the pool's own server
  alone.
- **The Mining Panel:** a desktop program that runs on any computer on the network and connects to its pools (the same
  pattern as the Messenger and the Messenger Service): the hashrate, TRC per hour, day and week, the blocks found, each
  miner, each address's share, the difficulty and the projection. TRC per hour is the hashrate ÷ the difficulty × 3,600
  × the reward. Without a pool, each miner shows its own figures in the miner program, like a real miner's console.
- **The Crypto Wallet:** a program, from the Transition on. It makes wallets, shows the balance and the history, sends
  to an address and shows its own (Receive). A send has no fee: it is pending until the next block confirms it, or for
  10 minutes when no block comes, so the coin never stalls on a server where nobody mines. Its tabs are Overview,
  Send, Receive (the address, also drawn as a square of blocks to show across a room), Transactions, Print and
  Wallets, a list with New wallet and Open. On Frames the wallets are files in `Users/Public/Documents/Wallets`. A
  portable's Crypto Wallet keeps one wallet on the device itself, and reaches the chain only through a network
  ([Wireless](wireless.md)).
- **The `miner` at the prompt** mines in front of the terminal, or in the background with `miner start` until
  `miner stop`; `miner status` shows how it stands, and `--alone`, `--pool` and `--address` set it.

- **A wallet's key against a quantum computer.** An address is a hash of its wallet's public key, as a bitcoin's of the
  bech32 kind is, so the key is not known until the wallet signs something: the first send, print or deposit puts it on
  the chain, and from then on a quantum computer of 2,330 logical qubits finds the key that spends ([Quantum
  computing](quantum.md)). The Wallets tab has a Key column (Not shown yet, Exposed, ML-DSA) and says what the picked
  wallet's means. **A post-quantum wallet** signs with ML-DSA, NIST's standard: its address starts with `trc1z`, or
  `eta1z` on Ethera, as bitcoin's own proposal gives such addresses a version of their own; it costs nothing more and
  is never cracked. Only an Exa computer makes one, New wallet's box for it ticked at first; every computer uses one.
  The escrow of an OpenSouk site is one, since it pays out every day from an address nobody can change.

Managing a fleet of rigs is this software, not a computer of its own ([Computers](computers.md)).

## Blocks

- A block comes out every **target time** (an estimate: 2 minutes, 2,400 ticks, so the whole world earns about
  1,500 TRC an hour once the difficulty has caught up with its miners). Each second, each miner's chance of finding it
  is its hashrate divided by the difficulty.
- The difficulty adjusts every 10 blocks to keep the target time: it is multiplied by the time those blocks should have
  taken over the time they took, never by more than 4 or less than a quarter at once, as the real one is (both
  settings). When a window has run four times its expected time without its blocks, it is lowered at once, judged on
  the time gone and four times at most, so the difficulty follows a hashrate that fell. A switch turns the adjustment
  off, the chain keeping one fixed difficulty. It starts at
  8,000,000 (one Transition rig of four cards, a block every ten minutes) and has a **floor** that grows with the
  world's days, the start × (1 + days / 100): turning everything off for days and coming back doesn't give easy blocks.
- The **reward** is 50 TRC a block, halving every 2,100 blocks (about two weeks of a server running), for the whole
  server: 210,000 TRC ever exist, a nod to bitcoin's 21 million. One block in twenty also brings a rare item, from a
  list in the settings (by default diamonds, emeralds, netherite scrap, ancient debris and an enchanted golden apple),
  into the network storage of the machine whose work found the block (the rig or the ASIC); with no Mainframe on its
  network, or no room, the item drops beside the machine.
- It is worked out once a second per miner that is on; a miner that is off costs nothing.

## The 3D Printer

A peripheral per era, linked by the peripheral cable, that turns TRC into items: the **Prosa i3 MK3** of the Standard,
an open frame, and the **Rattan Lab X1** of the Advanced, closed, its bed a belt; like the mod's printers, the block is
named by its model. The **prices** are in a section of the server's settings: every line is an item and its price in
TRC, and the list **is** the list of what can be printed ([Overview](overview.md)). The 3D Printer doesn't replace
crafting: it turns digital wealth into rare items. An item takes 30 seconds to print, half that on the Advanced printer.

- **It prints the real item**, one row of texels at a time from the bottom: the item's own model rises from the bed, cut
  at the height printed so far; a block item rises as its cube. Done, the printer puts the item into its output by
  itself (the Prosa slides it off its bed into the tray of its base, the Rattan's belt carries it into the slot of its
  floor), so the queue runs on; the output holds three stacks, and a full output makes it wait.
- **Paying:** each item is paid when it starts, from the wallet that sent the job, at once and without waiting for a
  block (the history shows it as a send). A wallet without the price makes the printer wait (WAITING FOR TRC) until it
  has it; cancelling pays nothing more. The TRC paid leave circulation: fewer than 210,000 will exist. TRC is its only
  cost: it draws no energy and uses no filament (its spools are how it looks).
- **Its window** shows the item at work and its layer, the queue with the wallet that pays each job, and the output.
- **The Crypto Wallet's Print tab** picks a printer among those linked to the computer, shows the server's list with
  each item's price, and takes the copies and their total. **Auto print**, a setting of the wallet, takes one item,
  one printer and a balance to keep, which starts at the wallet's balance when Auto print is first turned on:
  whenever the balance passes what it keeps by the price of one, one is printed. It runs while the computer holding
  the wallet's file is on, its window open or not.

The mod's starting list, in TRC:

| Item | TRC | Item | TRC |
| --- | ---: | --- | ---: |
| Emerald | 5 | Totem of Undying | 60 |
| Diamond | 10 | Heart of the Sea | 100 |
| Music disc | 15 | Enchanted golden apple | 120 |
| Shulker shell | 20 | Trident | 150 |
| Ancient debris | 30 | Elytra | 400 |
| Netherite ingot | 80 | Nether star | 800 |

## Settings

In `jscomputers-server.toml`:

```toml
[teracoin]
target_minutes = 2                       # a block's target time
reward = 50                              # TRC a block, before any halving
halving = true
halving_blocks = 2100
floor_days = 100                         # the difficulty floor grows by its start every this many world days
adjust_difficulty = true                 # off, the chain keeps one fixed difficulty, and TRC an hour grows with
                                         # every card mined on, without limit
fixed_difficulty = 0                     # the difficulty kept with the adjustment off; 0 keeps the start
most_adjustment = 4.0                    # the most one adjustment moves it, 1.1 to 16
adjust_blocks = 10                       # every how many blocks it is adjusted, 1 to 2,016
rare_item_chance = 0.05                  # the share of blocks that bring a rare item
rare_items = ["minecraft:diamond", "minecraft:emerald", "minecraft:netherite_scrap", "minecraft:ancient_debris",
              "minecraft:enchanted_golden_apple"]
quantum_attacks = true                   # whether a quantum computer finds the key of a wallet that has spent

[teracoin.printer]
prices = ["minecraft:emerald=5", "minecraft:diamond=10", "..."]   # the list is what can be printed
```

An operator restarts the halving with `/jstech crypto halving reset`, which puts the reward back to its first value.
The numbers are estimates.

## Ethera

Ethera (ETA) is the world's second chain, as Ethereum is, in the same Crypto Wallet: a switch at its top right between
TRC and ETA, the first switch giving the wallet its Ethera address (`eta1q`), written into its file beside the
Teracoin one; a Staking tab; amounts in its violet, with its coin, a cut crystal. Its chain keeps balances and sends
as Teracoin's does, 2 ETA a mined block, no halving, no rare items.

- **Mined first, on graphics cards alone.** `miner --coin eta` (each coin keeps its own address; Ethera is mined alone,
  the Mining Pools are Teracoin's): memory-hard, its DAG must fit in a card's video memory, 1.77 GB at the first block
  and 8 MB more every DAG epoch of 60 blocks, which retires the small cards one size after another: 2 GB at epoch 30,
  3 GB at 158, 4 GB at 286 (block 17,160, before the Merge with the first settings). Processors are no use to it and
  ASICs cannot mine it. A card hashes its power times 7,650 a second, a GTX 1060 about 24.6 MH/s; a block every 15
  seconds, the difficulty following its miners as Teracoin's, starting at 1.5 G (a rig of four Transition cards). The
  miner lists each card, whether the DAG fits, and warns of a card the DAG outgrows within 100 epochs.
- **The Merge** at the block the server sets (20,000 by default, 0 merges at once): from it on nothing is mined, every
  miner on Ethera saying so (the block and the day it merged, and that its cards still mine Teracoin), and the
  validators make a block each slot whose proposer is signing.
- **Proof of stake.** Slots of twelve seconds, epochs of 32 slots, about six minutes, counted from the world's start;
  the beacon chain runs from the first day, as the real one ran before its Merge: validators earn before the Merge
  too, and make the blocks from it on. A validator is 32 ETA staked from a wallet (the Staking tab's New validator),
  its key file `validator_N.key` written beside the wallet. It waits in the activation queue, four an epoch; active,
  every epoch its client signed it earns by its stake (counted to 32 ETA at most), and every epoch it did not it loses
  as much; the yearly rate (a year of 365 world days) is 470 over the square root of the ETA actively staked, in
  percent, between 1% and 20%; each slot's proposer, drawn evenly among the active validators, earns an eighth of what
  the epoch's validators earn together, shared over its slots. Every four epochs what a validator holds above 32 ETA is
  swept to its wallet (a staking reward). The same key signing from two machines in one epoch is slashed: one ETA (a
  thirty-second of the stake) burnt, it stops earning, and it leaves the chain 36 world days later with what is left.
  Leaving on purpose (Exit validator) goes through the exit queue, four an epoch, signing until it is out, and the
  stake comes back a world day later.
- **Lightkeep**, the validator client (the Lighthouse of the parody; the name Beacon was the network monitor's
  already): a program at the prompt of every system, from the Transition on, `lightkeep validator start | stop |
  status`, signing once a second in the background, the computer on, for every validator key file the computer holds
  where it holds its wallets (its wallets folder, the top of or a Wallets folder on any other drive). Its status: the
  chain's epoch, slot, the finalised epoch (two behind) and its peers, each key's balance, status, last duty and
  uptime, the next proposal, the last epoch's rewards and penalties, and the warning about two signers.
- **The Staking Pool**, Blockwright's service on a rack server, kept on the chain as a contract is, by its server's
  node: stakers with less than 32 ETA pool theirs from the wallet's Staking tab (Join a staking pool), every 32 ETA
  pooled becomes a validator its server signs for while it is up, and the rewards its validators sweep are shared by
  stake less the owner's fee, from 0 to 100% (10% by default), paid to the address the owner names (none, no fee).
  Leaving pays back from what is pooled and not staked yet, or sends the pool's newest active validator to the exit
  queue and pays when its stake comes back. The **Staking Panel**, Blockwright's desktop program, shows a network's
  pools: Pool (its server, staked, validators active, pooled, fees), Stakers (each one's stake, share and earnings, by
  the player who staked when known), Validators, and on the pool's own server Settings (its name, its fee and where
  the fee goes); at its foot the epoch, the slot, the validators on the chain and the yearly rate before the fee.
- **Settings**, in the `[ethera]` section: `target_seconds` (15), `reward` (2 ETA), `merge_height` (20,000).

## The cold wallet

The **Vaultis Coldkey** (from the Transition), a cold wallet the size of a USB stick: a graphite device with a dark
screen, two buttons on its top edge, Vaultis' cyan band and its plug. It goes into a USB port of a computer's case as
a stick does; the Crypto Wallet lists it with the computer's wallets, as `cold` (or the name an anvil gave it), in USB
and its port's number. The first computer that sees it gives it its Teracoin address; its key stays on the device,
never in a computer's files. A send from it opens, in the wallet, the Coldkey drawn with what its own screen says it
signs (the amount and the address, "L: no R: yes"): its right button signs and the send goes, its left rejects it,
and until it is signed nothing leaves it. In the hand its screen shows its name, its address and the balance it last
saw. It keeps Teracoin alone: on Ethera it is no wallet. Its recipe at the Transition's electronics bench: an LCD
screen, a Transition etched board, a Transition controller chip, a polycarbonate sheet and copper foil.

## The Crypto Shop Terminal

The **Crypto Shop Terminal** (from the Standard) is a kiosk two blocks tall: a tilted screen and its camera, a
contactless pad and a PIN pad on a shelf, the receipt and stick slots, a tray behind a glass flap, gold trim, and its
name on a little screen on its top. A data cable on the back of its lower block puts it on the network the cable
reaches, and that network's storage is its stock. Shops of emeralds or money stay J's Economy's.

- **Its window** has three tabs. **Buy** lists what the shop sells, each with its price in TRC and how many the storage
  keeps ("SOLD OUT" at none); a click adds one to the basket, and paying moves the items out of the storage into the
  tray's three slots, as items reach a player through a machine, the TRC sent at once to the shop's payout address.
  **Sell to us** takes what the player puts in the tray at the shop's buying prices, into the storage, paid into the
  player's wallet from the shop's buying wallet. **Collect** hands out the OpenSouk orders that wait at this terminal
  for the wallet that paid them.
- **Paying**: with a USB stick in the stick slot, the first wallet file on it (at its root or in its Wallets folder)
  pays; with a Vaultis Coldkey there, its right button signs; with the slot empty, the Crypto Wallet of the phone in
  the player's hand pays, the tap on the pad.
- **Names**: a terminal is "terminal" when placed, then "terminal 2" and on, each name unique on its network and shown
  on its topper; Shop Manager renames them, and OpenSouk's buyers pick a terminal by its name.
- **Shop Manager**, Blockwright's desktop program, runs the network's shop: **Listings** (each item, its price, how many
  the storage keeps, how many it sold, on which terminals; amber under 16), **We buy** (the buying prices), **Sales**
  (the log, the newest on top: when, the terminal, what, the TRC and the wallet, and today's totals), **Terminals**
  (where each stands, what it sells, its TRC today, online or out of stock, and its name) and **Settings** (the shop's
  name, the wallet its sales are paid into and the one it buys with, both picked from the computer's wallets; the shop
  keeps the first one's address and the second one's key, so the terminals pay sellers by themselves).
- **Recipes**, at the Standard's electronics bench: the **Payment Terminal** (an LCD screen, a Standard etched board,
  a Standard controller chip, a copper coil and a polycarbonate sheet), its card reader; the terminal itself from six
  steel plates, a touch monitor, a Payment Terminal, a Standard etched board, a Standard controller chip and two gold
  nuggets.

## OpenSouk

**OpenSouk** (from the Standard) is a marketplace website, a service installed on a server and reached across
federations as every site. It answers on ports 80 and 443 of its server's name; the browser draws its pages as the
site's own, and curl gets them as plain HTML.

- **Accounts**: one account buys and sells, with its name, its password (the site keeps a hash) and the wallet its
  sales are paid into. More wallets are added on the account's Wallets page by picking one of the computer's; the site
  keeps their addresses only. The account named **admin** is the site's admin, and it is made only from the site's
  own network; the site's fee, free from 0 to 100% (2% at first), is paid into the admin's wallet.
- **Listings** of three kinds, each with a title, a price in TRC and words: **items**, picked from the seller's
  network's storage and sent into the site network's storage when listed, by a federation's send when the networks
  are others (refused where the site's network does not let the seller's send); **files** of 64 KB at most, read from
  the seller's documents, each sale a copy, with an optional limit of copies; **anything else**, in words.
- **Buying**: the check-out shows the listing, its price with the site's fee included, the account's wallets on this
  computer and, for items, where they go: the buyer's own network (at once when it is the site's, else by the
  federation where it lets the site send) or one of the site network's Crypto Shop Terminals, where the wallet that
  paid collects them. Paying opens that computer's Crypto Wallet on its **Pay** window: who asks and the certificate
  that vouches for its name, what for, the amount, the wallet that pays and its balance after, the network's fee
  (none: Teracoin has none), the site's escrow, how long it is held and where a refund goes. The wallet's PIN confirms
  it, chosen at the wallet's first payment (four characters at least, its hash kept in the wallet's file); a Coldkey
  signs on its right button instead. The TRC go to the site's escrow at once.
- **The escrow**: items are held until delivered, and those sent to another network are delivered once all of them are
  in it, not once they leave: what found no room there, or was turned back on the way, goes home to the site and is
  sent again, the rest alone, until the last of it is there or the order is refunded. Only then is the seller paid, and
  once. What a refund or a listing taken down gives back to its seller's network is sent the same way until it is
  there. A file is the buyer's at once, saved into the computer's Downloads
  and downloaded again from the orders; anything else is held until the buyer confirms it was done, or three game days
  pass. Then the seller is paid, less the fee, as soon as the escrow's TRC have arrived; a refund goes back to the
  wallet that paid. Before an order is released its buyer may open a dispute, and the admin pays the seller or refunds
  the buyer.
- **The pages**: the home page's cards (the kind, the picture, the title, the price, the seller's stars and name, the
  sales), Items, Files and Anything else, the search, a listing (with its seller's rating and a message to them), the
  check-out, My orders (each one's state, with Download, Confirm, Dispute, and a rating of 1 to 5 stars once
  released), Sell something, the account (Profile, Wallets, Selling, Buying, Security and Messages), Join, Sign in and
  the admin's page (the fee's slider, what the site holds, the disputes).

## To build

- **Teracoin as J's Economy's currency**, when both mods are installed; how is designed with J's Economy
  ([The series](series.md)).
