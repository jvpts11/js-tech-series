# AE2 and Refined Storage

[Applied Energistics 2](https://modrinth.com/mod/ae2) and [Refined Storage](https://modrinth.com/mod/refined-storage)
keep their own storage networks. J's Computers joins one of them to its own network with an interface block: the
**ME Computational Interface** for AE2 and the **Refined Computational Interface** for Refined Storage. Each is shown in
the creative tab and made only when its mod is installed, from the Vintage era on; without it nothing here is there.
Each is made at the Vintage Electronics Workbench from its mod's own interface (AE2's ME Interface, Refined Storage's
Interface), a steel plate, an etched board and a controller chip.

## Placing one

One face of the interface is that mod's: its cable meets it there. The face opposite is a data port, where a data
cable of our network meets it (the access and backbone lines of every era). The other four faces are the casing with
its lamps. Placed against a block, the mod's face looks at it, so placed on the other mod's cable it is joined at once.
Placed against a cable of our own network, the data port is the face that meets it, and the mod's face looks away.

In AE2 the interface is a device that takes a channel and draws a little power from the ME network, as an ME Interface
does. In Refined Storage it draws a little energy from the network, as its own devices do.

## What each network sees of the other

The two networks share their storage and their crafts both ways:

- **Storage.** The other mod's terminals list what our network holds, take it out and put things in it, as with any of
  their own storage. Our network lists what the other mod holds, its Operations take from it and store in it, after our
  own storage. Each network fills its own storage first and the other's last: our network sits at the lowest priority
  in the other mod's network. AE2 takes first from its lowest priority, so an ME network draws on ours before its own
  cells, as on any storage it overflows into; Refined Storage draws on ours last. Each sees only what the other holds
  of its own, so nothing is counted twice.
- **Crafts.** The other mod can have our network make anything our patterns and machine recipes make. In AE2 they are
  offered as a Level Emitter offers what it makes: AE2 plans them without a pattern of its own and waits while our
  network makes them. In Refined Storage they are offered as processing patterns, with our recipes' ingredients: its
  task sends the ingredients to our network, which makes the result and hands it back. Our network, short of something
  for an order, has the other mod make it: an AE2 crafting job or a Refined Storage task brings it into the order.
  An order of something neither our network nor a network it is federated with makes, `CRAFT 6 cobblestone_slab` with
  the slabs' pattern only in AE2, is made there whole and brought into our storage: an Operation of its own in the
  log, waiting on the other mod's job (added 2026-12-03). What a Refined Storage task makes for our network goes to
  Refined Storage's own storage first, ours keeping nothing an order waits for; with no room there for half a minute,
  the task is stopped and the order fails, saying so, rather than wait for ever.

Items and fluids cross both ways. So do the chemicals of [Mekanism](https://modrinth.com/mod/mekanism), its gases
among them, wherever both sides keep them: our network with Mekanism, AE2 with
[Applied Mekanistics](https://modrinth.com/mod/applied-mekanistics), Refined Storage with its Mekanism
integration. Anything a side has no kind for stays where it is.
