---
section: storage
order: 122
icon: minecraft:water_bucket
---
# Fluids and chemicals

The network keeps fluids the way it keeps items: as data, counted in millibuckets (mB). A bucket holds 1,000 millibuckets, so a full bucket takes exactly as much room as one item ([](jsc:items_as_data)).

> [!DEFINE] Millibucket (mB)
> One thousandth of a bucket. Fluids and chemicals are counted in these, and each one takes one thousandth of an item's room.

An External Storage Bus can face a tank of any mod. The network then uses the tank's fluid as storage, as it does with items ([](jsc:external_storage_bus)). An Import Bus and an Export Bus move fluid between a tank and the network on their own ([](jsc:buses)). For any other fluid, the network needs disks with room, the same disks that hold your items ([](jsc:storage_servers)).

You can also move fluid by hand, in containers. You can use a bucket or a tank for it, and each behaves its own way.

{{table}} shows the containers and the network.

Table: Containers and the network

| Container | What happens |
| --- | --- |
| Bucket | Gives up its whole 1,000 mB, or nothing. The empty bucket comes back. |
| Tank item | Gives up as much as fits, up to what the item allows at once. The emptied tank comes back. |

Taking fluid out works the other way: a bucket is filled only when the network holds a whole bucket's worth. Fluid the network has no room for stays in the container.

You do both by hand in the Network program ([](jsc:network_interactor)):

1. To put fluid in, pick the full bucket or tank up on your cursor and click the grid of items with it. Its fluid goes in, and the emptied container comes back to you.
2. To take fluid out, pick an empty bucket or tank up on your cursor and right-click the fluid's entry in the grid.

A shift-click on a bucket in your inventory stores the bucket itself, as an item with its fluid inside, not the fluid.

## Gases

The gases of J's Core, the chlorine of an Electrolytic Cell or the nitrogen of an Air Separation Unit, are kept the same way, in millibuckets. A Gas Cylinder carries one by hand ([](jscore:gas_cylinder)). Put a full one into the network and its gas goes in. A full one also names its gas wherever you choose a thing, in a bus's filter or on a Pattern Studio cell, as a bucket names its fluid.

## Chemicals

> [!DEFINE] Chemical
> A substance that a mod such as Mekanism keeps in its own tanks.

> [!DEFINE] Bridge
> The piece of this mod that teaches the network how to read a chemical mod's tanks.

Chemicals take room in millibuckets, like a fluid. They need Mekanism: install it, and a chemical bridge lets the network read its chemical tanks ([](jsc:mekanism)).

## If something goes wrong

> [!PROBLEM] The fluid does not go in.
> The network's storage has no room left, or less room than a whole bucket. Add disks or servers ([](jsc:storage_trouble)).

> [!PROBLEM] No chemical shows in the network's storage.
> Install Mekanism. The network reads chemicals only through it.

> [!PROBLEM] A bucket of water went into storage as a bucket, not as water.
> You shift-clicked it in from your inventory, which stores whole stacks as items. Take it back out, hold it on your cursor, and click the grid with it.

> [!SEE] jsc:items_as_data, jsc:external_storage_bus, jsc:mekanism
