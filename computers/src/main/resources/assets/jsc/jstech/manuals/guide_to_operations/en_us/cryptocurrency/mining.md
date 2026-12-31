---
section: cryptocurrency
order: 115
icon: jsc:mining_computer_standard
shows: [jsc:mining_computer_standard]
covers: [jsc:mining_computer_transition, jsc:mining_computer_standard, jsc:mining_computer_advanced, jsc:mining_computer_exa, jsc:motherboard_mng_exa, jsc:mining_riser_exa, jsc:motherboard_mng_transition, jsc:motherboard_mng_standard, jsc:motherboard_mng_advanced, jsc:mining_riser_transition, jsc:mining_riser_standard, jsc:mining_riser_advanced, jsc:asic_forge_s1, jsc:asic_forge_a2]
---
# Mining: the miner, the Mining Computer and the ASICs

Mining is how TRC are made. A miner spends its hashrate on finding the next block, and the block's reward goes to the miner's payout address: the address of your wallet, from its Receive tab. Mining draws the watts of the parts that mine, which is its real cost.

You can mine with three things: any computer of the Transition or later with the miner installed, a Mining Computer built to carry many graphics cards, or an ASIC, a block that does nothing else. So you need a wallet first ([](jsc:teracoin)), then one of the three.

> [!DEFINE] Hashrate
> How many hashes a second a miner tries. A processor mines at its capacity, a graphics card at ten times its power.

> [!DEFINE] Blockwright miner
> The program that mines on a computer, at its prompt or in the background.

## The miner at the prompt

The Blockwright miner is a program of the Transition that runs on every system. You get it as you get the Crypto Wallet: on a DVD found in the abandoned buildings of the era, from a Programmer, or from a Mirror ([](jsc:programs)).

Install it, then give it your address: miner --address and the address. Type miner to watch it mine, and Q to stop. miner start mines in the background, whenever the computer is on, and miner stop ends it; miner status says how it goes. miner --pool and a pool's name mines for that pool, and miner --alone for you alone. Told neither, it mines for the network's first pool ([](jsc:mining_pools)), or alone when there is none. To mine alone the computer needs no network at all.

The computer keeps the address: run miner again and it pays the same one, and says so in full; miner --address gives another. A miner left mining at the prompt goes on in the background when the world is loaded again, and miner stop ends it.

miner --coin eta mines Ethera instead, on the graphics cards alone, until Ethera's Merge, and miner --coin trc goes back to Teracoin; each coin keeps its own address ([](jsc:ethera)).

```command
id: jsc:command/mc_net/miner
```

## The Mining Computer

The Mining Computer is a mining rig: an open frame of three decks, all in view. The lowest holds its power supplies, up to four; the middle one its mining board, with the processor and the memory, and its disk; and the graphics cards stand over them on risers. The Transition's stands in one block and takes 4 cards; the Standard's, the Advanced's and the Exa's are two blocks wide and take 6, 8 and 8. It is a real computer, with no monitor needed: you reach it by ssh ([](jsc:remote_access)) or watch it in the Mining Panel.

```scene
{"blocks": [{"state": "jsc:mining_computer_transition[facing=south]", "x": 0, "y": 0, "z": 0}, {"state": "jsc:mining_computer_standard[facing=south]", "x": 3, "y": 0, "z": 0}, {"state": "jsc:mining_computer_advanced[facing=south]", "x": 6, "y": 0, "z": 0}, {"state": "jsc:mining_computer_exa[facing=south]", "x": 9, "y": 0, "z": 0}], "caption": "The Mining Computers of the Transition, the Standard, the Advanced and the Exa. Drag them to turn them.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.4}}
```

The rig turns its front to you as you place it. The second block of a rig from the Standard on stands on your left as you face its front, so leave that block clear: with anything in the way, nothing is placed, and particles show what blocks it. Every block of the rig takes energy, the access cable of its era or an older one, and a peripheral cable, on any face ([](jsc:power_supplies)).

1. Place the Mining Computer and open it.
2. Put in the mining board of its era, a processor, memory, a disk, a riser of its era for each card it will carry, and a power supply in the first place, on the left. Add more supplies if the cards need them.
3. Switch it off. With a graphics card in your hand, aim at a free riser and use it to seat the card. Sneak with an empty hand to take a card out.
4. Switch it on, with a monitor and the drive you install from on its peripheral cable, and install a system and the miner ([](jsc:installing)).
5. Set the payout address at its prompt, with miner --address.
6. On the assembly screen turn on MINE AT START, so it mines whenever it comes on, and AUTO START, so it comes on by itself.

It worked when the screen says MINING where it said it was on, and HASHRATE shows what its cards make. After that, take the monitor away if you like.

A riser takes the cards of its era or older. On a riser a card mines at its full power: mining ignores the slot's cut.

Other work does not. A rig with an AI framework installed trains models for its network ([](jsc:ai_statements)), but a riser is a single lane, so there each card gives an eighth of what it gives in an x16 slot. To train in earnest, move the cards to a computer with x16 slots or to an AI Server ([](jsc:ai_racks)).

### Its four power supplies

A rig works with one supply, and takes three more beside it when its cards ask for more watts than one gives. Their watts add up. The rig shares its cards among the supplies in it, in order from the left: with four supplies and eight cards, the first feeds cards 1 and 2, the second cards 3 and 4, and so on. The first supply also feeds the board, with the processor, the memory and the disk.

Each supply has a colour: orange, blue, red and green, from the left. The cables to its cards wear that colour, on the rig and on the assembly screen, and so do the lamps of their risers.

Table: What happens to the cards

| When | What stops |
| --- | --- |
| A supply is taken out or fails | The cards it feeds, and no others |
| The cards ask a supply for more watts than it gives | The cards it feeds, and no others |
| The first supply is taken out, fails or cannot hold its load | The whole rig |
| You put a supply back in its place | Nothing: its cards start again |

A supply you take out of a running rig does not pass its cards to the others, so none of them is overloaded. Switch the rig off, and it shares the cards again among the supplies that are left.

The assembly screen shows under each supply its watts and how much of them it gives, and SUPPLIES says how many of the four work. Rest the mouse on it to read what each one gives. When one gives nothing, the word at the top right names it, as in SUPPLY 3; the small screen of the Standard's, the Advanced's and the Exa's rigs says so too.

Supplies wear out one by one, each by the watts it gives ([](jsc:power_supplies)).

## The ASICs

An ASIC is a block made only to mine, by Blockwright. It has no system: its window sets its payout address and its pool. Give it energy and put it on the network with a data cable; it mines while it has its watts.

```scene
{"blocks": [{"state": "jsc:asic_forge_s1[facing=south]", "x": 0, "y": 0, "z": 0}, {"state": "jsc:asic_forge_a2[facing=south]", "x": 2, "y": 0, "z": 0}], "caption": "The Blockwright Forge S1 and Forge A2. Drag them to turn them.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.3}}
```

1. Place the ASIC, and bring energy and the access cable of its era, or of an older era, to any of its faces.
2. Click it to open its window.
3. Type your wallet's address in the field under PAYS TO, and press SET.
4. Press the button under POOL to move the ASIC to the next pool of its network, or press Solo to mine alone ([](jsc:mining_pools)). A new ASIC looks for the network's pool, so on a network with none it does nothing until you press Solo.

The top of the window says what the ASIC does: MINING, or why it does not. NO POWER means no energy reaches it, NO ADDRESS that it has no payout address, NO POOL that its pool is not on its network, and WAITING that the pool's owner has not accepted it yet.

Table: What mines how much

| Miner | Hashrate | Draws |
| --- | --- | --- |
| A Transition rig of four cards | about 13,600 H/s | its parts' watts |
| A Standard rig of six GTX 1060s | about 157,000 H/s | its parts' watts |
| An Advanced rig of eight RX 6600s | about 467,000 H/s | its parts' watts |
| Forge S1 (Standard) | 1,000,000 H/s | 1,400 W |
| Forge A2 (Advanced) | 10,000,000 H/s | 3,200 W |

A rig makes what its cards make together, so the same rig makes more or less with other cards: eight RX 580s make about 233,000 H/s.

## How to make it

The bench of each era assembles its own Mining Computer ([](jsc:electronics_workbench)), and the MF Mining Board and the Mining Risers that go in it. Here is the recipe of each era, oldest first.

```recipes
type: jsc:transition_electronics
making: jsc:mining_computer_transition
```

```recipes
type: jsc:standard_electronics
making: jsc:mining_computer_standard
```

```recipes
type: jsc:advanced_electronics
making: jsc:mining_computer_advanced
```

```recipes
type: jsc:exa_electronics
making: jsc:mining_computer_exa
```

The ASICs are made at the benches of the Standard and the Advanced:

```recipes
type: jsc:standard_electronics
making: jsc:asic_forge_s1
```

```recipes
type: jsc:advanced_electronics
making: jsc:asic_forge_a2
```

## If something goes wrong

> [!PROBLEM] A card will not seat on a riser.
> Switch the rig off, aim at a free riser, and check the card is of the riser's era or older.

> [!PROBLEM] The rig's screen says SUPPLY 2, and some cards are off.
> That supply is out, has failed, or its cards ask for more watts than it gives. Rest the mouse on SUPPLIES to see which. Put a new supply in its place, or take off a card it feeds.

> [!PROBLEM] The rig does not start, and its draw is over what its supply gives.
> The first supply feeds the board and its share of the cards. Put in another supply, so that it has fewer cards to feed, or a stronger one in the first place.

> [!PROBLEM] The miner says it has no address to pay.
> Give it one: miner --address and your wallet's address, or the address in the ASIC's window.

> [!PROBLEM] The miner says nothing on the machine hashes.
> Put in a processor, or seat graphics cards on the rig's risers.

> [!PROBLEM] The action bar says "Switch the rig off first".
> Cards go on and come off only while the rig is off. Switch it off, then seat or take off the card.

> [!PROBLEM] The action bar says "Put a riser here first, at the rig's screen".
> That place has no riser. Open the rig's assembly screen and put a riser in that place.

> [!PROBLEM] A rig of the Standard or later is not placed.
> It stands two blocks wide, and the block on its left, as you face its front, is not clear. Clear it, and place the rig again.

> [!PROBLEM] An ASIC's window says NO POWER.
> No energy reaches it. Bring a cable that carries energy to any face of it.

> [!PROBLEM] An ASIC's window says NO POOL.
> The pool it chose is not on its network. Press the button under POOL for another pool of the network, or Solo to mine alone. A new ASIC says this too on a network with no pool.

> [!SEE] jsc:teracoin, jsc:mining_pools
