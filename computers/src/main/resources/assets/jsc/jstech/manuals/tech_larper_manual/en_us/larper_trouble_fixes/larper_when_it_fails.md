---
section: larper_trouble_fixes
order: 1
icon: jsc:asic_forge_a2
---
# Problems and what to do

Each problem below is what a miner, a rig, an ASIC or a pool says when it cannot mine, or what you see.

## The miner

> [!PROBLEM] The miner says it has no address to pay.
> Give it one: miner --address and your wallet's address, copied from the wallet's Receive tab. It keeps it from then on.

> [!PROBLEM] The miner says that is not a Teracoin address.
> A letter is missing or wrong. Copy the address from the wallet's Receive tab again: trc1q or trc1z, and 30 letters after it.

> [!PROBLEM] The miner says nothing on the machine hashes.
> Put in a processor, or seat graphics cards on a rig's risers.

> [!PROBLEM] The miner says there is no pool of that name on the network.
> The pool it names is gone or has another name. Check the name in the Mining Panel and give it again with miner --pool, or run miner --pool with no name for the network's first pool.

> [!PROBLEM] The miner says it asked to join and waits.
> The pool takes only the miners its owner accepts. The owner accepts it in the Settings tab of the Mining Panel, at the pool's own server.

> [!PROBLEM] The miner says it mines alone, on no network.
> Its computer is not on a network, so it cannot reach a pool. Bring the access cable of its era to it, and check how long the cable runs ([](jsc:data_cables)).

> [!PROBLEM] The miner stopped while I was away.
> Typed alone, miner mines only while you watch it. Use miner start, or turn on MINE AT START on a rig, to keep it mining.

> [!PROBLEM] It mines, and no TRC come.
> Mining alone, a small machine may wait days for a block: miner status says about how long. Join a pool, or seat more cards.

## The rig

> [!PROBLEM] A card will not seat on a riser.
> Switch the rig off, aim at a free riser, and check the card is of the riser's era or older.

> [!PROBLEM] The action bar says "Switch the rig off first".
> Cards go on and come off only while the rig is off.

> [!PROBLEM] The action bar says "Put a riser here first, at the rig's screen".
> That place has no riser. Open the rig's screen and put a riser in that place.

> [!PROBLEM] A rig of the Standard or later is not placed.
> It stands two blocks wide, and the block on its left, as you face its front, is not clear. Clear it and place the rig again.

> [!PROBLEM] The rig does not start once its cards are on.
> The cards draw more than its power supply gives, or than the line brings. Put in a bigger supply, or bring more energy ([](jsc:power_supplies)).

## The ASIC

> [!PROBLEM] The ASIC's window says NO POWER.
> No energy reaches it, or less than the 1,400 W or 3,200 W it draws. Bring a cable that carries enough energy to any face of it.

> [!PROBLEM] The ASIC's window says NO POOL.
> The pool it chose is not on its network. Press the button under POOL for another pool of the network, or Solo to mine alone.

## The pool

> [!PROBLEM] The Mining Panel says "No Mining Pool on this network".
> No server of the network runs the pool. Install the Mining Pool on a server in one of the network's racks, and check the rack is on the same network as the miners.

> [!PROBLEM] The install says the Mining Pool only installs on a server in a rack.
> You are installing it on another kind of computer. Install it on the server itself, at the rack's monitor ([](jsc:network_services)).

> [!PROBLEM] The pool takes no fee.
> It has no owner's address yet. Set one in the Settings tab of the Mining Panel, at the pool's own server.

> [!SEE] jsc:larper_miner_prompt, jsc:larper_mining_computer, jsc:larper_mining_pool
