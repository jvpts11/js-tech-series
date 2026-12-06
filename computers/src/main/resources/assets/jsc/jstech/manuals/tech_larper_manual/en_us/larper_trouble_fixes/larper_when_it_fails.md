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

> [!PROBLEM] The miner says nothing on the machine hashes.
> Put in a processor, or seat graphics cards on a rig's risers.

> [!PROBLEM] The miner says its pool is not on the network.
> The pool it names is gone or has another name. Check the name in the Mining Panel and give it again with miner --pool, or run miner --pool with no name for the network's first pool.

> [!PROBLEM] The miner says it waits for the owner.
> The pool takes only the miners its owner accepts. The owner accepts it in the Settings tab of the Mining Panel, at the pool's own server.

> [!PROBLEM] The miner says it mines alone, on no network.
> Its computer is not on a network, so it cannot reach a pool. Bring the access cable of its era to it, and check how long the cable runs.

> [!PROBLEM] The miner stopped while I was away.
> Typed alone, miner mines only while you watch it. Use miner start, or turn on Mine at start on a rig, to keep it mining.

## The rig

> [!PROBLEM] A card will not seat on a riser.
> Switch the rig off, aim at a free riser, and check the card is of the riser's era or older.

> [!PROBLEM] The action bar says "Switch the rig off first".
> Cards go on and come off only while the rig is off.

> [!PROBLEM] The action bar says "Put a riser here first, at the rig's screen".
> That place has no riser. Open the rig's screen and put a riser in that place.

> [!PROBLEM] A Standard or Advanced rig is not placed.
> It stands two blocks wide, and the block on its left, as you face its front, is not clear. Clear it and place the rig again.

## The ASIC

> [!PROBLEM] The ASIC's window says NO POWER.
> No energy reaches it. Bring a cable that carries energy to any face of it.

> [!PROBLEM] The ASIC's window says NO POOL.
> The pool it chose is not on its network. Press the button under POOL for another pool of the network, or Solo to mine alone.

## The pool

> [!PROBLEM] The Mining Panel says "No Mining Pool on this network".
> No server of the network runs the pool. Install the Mining Pool on a server in one of the network's racks, and check the rack is on the same network as the miners.

> [!PROBLEM] The pool takes no fee.
> It has no owner's address yet. Set one in the Settings tab of the Mining Panel, at the pool's own server.

> [!SEE] jsc:larper_miner_prompt, jsc:larper_mining_computer, jsc:larper_mining_pool
