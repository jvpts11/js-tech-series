---
section: mod_integrations
order: 162
covers_family: jsc:ae2_and_refined_storage
---
# AE2 and Refined Storage

Applied Energistics 2 and Refined Storage keep their own storage networks. If you play with one of them, you need not choose between it and yours: an interface block joins the two, so each lists what the other holds and has it make things. The block is the ME Computational Interface for AE2, and the Refined Computational Interface for Refined Storage. Each is in the game only when its mod is installed.

You make each at the Vintage Electronics Workbench ([](jsc:electronics_workbench)), from its mod's own interface (AE2's ME Interface, Refined Storage's Interface), a steel plate, an etched board and a controller chip.

## Joining the two networks

1. Place the interface against a cable of the other mod. The face that meets it belongs to that mod, and is joined at once.
2. Bring a data cable of your network to the opposite face, which is a data port. It takes the access and the backbone lines of every era ([](jsc:data_cables)).
3. Open a terminal of the other mod, or the Network window of yours ([](jsc:network_interactor)): what the other network holds is on the list.

You can do it the other way round. Placed against your own network's cable, the interface turns its data port to that cable, and the other mod's face looks away from it. The four other faces have the interface's lamps, and take no cable.

In AE2 the interface takes a channel and a little power, as an ME Interface does. In Refined Storage it takes a little energy, as its own devices do.

## Both ways

The two networks share their storage and their crafts.

- Storage: the other mod's terminals list what your network holds, take it out and put things in it. Your network lists what the other mod holds, and its Operations take from it and store in it after your own storage. Each network fills its own storage first, and the other's only once its own is full. When it takes out, AE2 draws on your network's storage before its own, and Refined Storage on its own first.
- Crafts: the other mod can have your network make anything your patterns and machine recipes make. Your network, short of something for an order, has the other mod make it. You can also order from your network something only the other mod makes: it is made there and brought into your network's storage.

Each network sees only what the other holds of its own, so nothing is counted twice. Items and fluids cross. So do Mekanism's chemicals, its gases among them, when both sides keep them: AE2 with Applied Mekanistics, Refined Storage with its Mekanism integration.

## From a program

The programming pages call the two interface blocks a Network Bridge, and `MeNetwork.Nearest()` and `RsNetwork.Nearest()` find the one nearest the machine ([](jsc:storage_mods_library)).

A program asks the bridge for what the other network holds, and moves items between the two networks. To get what only the other mod makes, a program calls `MeNetwork.Craft` or `RsNetwork.Craft`: the other mod makes it, and it comes to your network's storage, as it does when you order it yourself. The calls live in `External.AE2` and `External.RefinedStorage`, and `MeNetwork.Present` and `RsNetwork.Present` say whether the mod is installed.

> [!DEFINE] ME network
> AE2's storage network: its drives, terminals and crafting CPUs, joined by its cables.

## If something goes wrong

> [!PROBLEM] The other mod's terminals show nothing of your network.
> In AE2 the interface needs a channel and power from the ME network. In both, it needs a data cable at its back, of a network with a running Mainframe.

> [!PROBLEM] An order of your network waits for something the other mod makes.
> The other mod is making it, or lacks something to make it with. Its own crafting screens say which.

> [!PROBLEM] An order fails, saying Refined Storage has no room of its own.
> What Refined Storage makes for your network is kept on its own disks first. Give it a disk with room, and order again.

> [!SEE] jsc:create, jsc:mekanism
