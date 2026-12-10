---
section: mod_integrations
order: 162
covers_family: jsc:ae2_and_refined_storage
---
# AE2 and Refined Storage

Applied Energistics 2 and Refined Storage keep their own storage networks. An interface block joins one of them to yours: the ME Computational Interface for AE2, and the Refined Computational Interface for Refined Storage. Each joins the creative tab only when its mod is installed, from the Vintage era on. You make each at the Vintage Electronics Workbench ([](jsc:electronics_workbench)), from its mod's own interface (AE2's ME Interface, Refined Storage's Interface), a steel plate, an etched board and a controller chip.

## Placing one

One face of the interface belongs to the other mod: its cable meets it there. The face opposite is a data port, where a data cable of your network meets it. The four other faces have the interface's lamps. Place it against the other mod's cable and that face is joined at once. Place it against your own network's cable instead, and the data port meets that cable while the other mod's face looks away from it.

In AE2 the interface takes a channel and a little power, as an ME Interface does. In Refined Storage it takes a little energy, as its own devices do.

## Both ways

The two networks share their storage and their crafts.

- Storage: the other mod's terminals list what your network holds, take it out and put things in it. Your network lists what the other mod holds, and its Operations take from it and store in it after your own storage. Each network fills its own storage first, and the other's only once its own is full.
- Crafts: the other mod can have your network make anything your patterns and machine recipes make. Your network, short of something for an order, has the other mod make it. You can also order from your network something only the other mod makes: it is made there and brought into your network's storage.

Each network sees only what the other holds of its own, so nothing is counted twice. Items and fluids cross. So do Mekanism's chemicals, its gases among them, when both sides keep them: AE2 with Applied Mekanistics, Refined Storage with its Mekanism integration.

## From a program

The two interface blocks are the Network Bridge that a program reaches: the ME Computational Interface for AE2, and the Refined Computational Interface for Refined Storage. The programming pages call the pair a Network Bridge, and `MeNetwork.Nearest()` and `RsNetwork.Nearest()` find the one nearest the machine ([](jsc:storage_mods_library)).

A program asks the bridge for what the other network holds, and moves items between the two networks. To get what only the other mod makes, a program calls `MeNetwork.Craft` or `RsNetwork.Craft`: the other mod makes it, and it comes to your network's storage, as it does when you order it yourself. The calls live in `External.AE2` and `External.RefinedStorage`, and `MeNetwork.Present` and `RsNetwork.Present` say whether the mod is installed.

> [!DEFINE] ME network
> AE2's storage network: its drives, terminals and crafting CPUs, joined by its cables.

## If something goes wrong

> [!PROBLEM] AE2's terminals show nothing of your network.
> The interface needs a channel and power from the ME network, and a data cable of a network with a Mainframe at its back.

> [!PROBLEM] An order of your network waits for something the other mod makes.
> The other mod is making it, or lacks something to make it with. Its own crafting screens say which.

> [!PROBLEM] An order fails, saying Refined Storage has no room of its own.
> What Refined Storage makes for your network is kept on its own disks first. Give it a disk with room, and order again.

> [!SEE] jsc:create, jsc:mekanism
