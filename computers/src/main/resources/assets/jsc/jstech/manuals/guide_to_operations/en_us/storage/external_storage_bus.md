---
section: storage
order: 121
icon: jsc:external_storage_bus
shows: [jsc:external_storage_bus]
---
# The External Storage Bus

An External Storage Bus lets the network use a chest, a tank or a machine as storage, with no disk in it. You put the bus on a data cable beside the inventory, and the network counts what the inventory holds as its own storage. It is the quick way to bring the chests you already have onto the network ([](jsc:first_network)): nothing moves, and you go on opening them by hand.

> [!DEFINE] Inventory
> Any chest, tank or machine that holds items or fluid, and that a bus can face.

Its tooltip reads "Right-click a data cable beside an inventory; the network uses the inventory as its storage". A bus mounts on cables of its own era or an earlier one.

1. Run a data cable of your network to the chest, tank or machine.
2. Hold the bus and right-click the cable on the face that touches the inventory ([](jsc:buses)).
3. Right-click the bus to open its window, and set its access and its filter there ([](jsc:bus_window)).

You know it worked when the items of the inventory show in the Network program, among the network's own ([](jsc:network_interactor)).

The bus sees only what the inventory gives out through the face it touches. A chest gives out everything through any face, but a machine may keep some of its slots to other faces. Two buses on the same inventory count it once.

Its storage is much slower than the network's own disks. The speed below shows by how much.

The Vintage, Legacy, Transition, Advanced and Exa versions carry their era in their names, such as "Vintage External Storage Bus". The Standard version has the plain name.

## What each era can do

Table: The External Storage Bus by era

| Era | Filter and access | Priority | Tags and looser matching |
| --- | --- | --- | --- |
| Vintage | none | no | no |
| Legacy and Transition | yes | no | no |
| Standard | yes | yes | no |
| Advanced and Exa | yes | yes | yes |

The External Storage Bus has no conditions in any era. Conditions belong to the Import Bus and the Export Bus ([](jsc:bus_conditions)).

## Access and filter

Access sets what the network may do with the inventory. It starts at the Legacy era, and a Vintage bus always reads and writes.

{{table}} shows the access of the bus.

Table: Access of the bus

| Setting | What the network does |
| --- | --- |
| READ AND WRITE | Takes items out of the inventory and puts items into it (the default). |
| READ ONLY | Only takes items out, and never fills the inventory. |
| WRITE ONLY | Only puts items in; what is in the inventory is never taken or seen. |

To change the access, click the setting you want on the ACCESS row of the bus window.

The filter decides which items the bus lets through. With no item listed, the bus lets everything through. With items listed, only those pass, or with "ALL BUT THESE" everything except them. You list the items as on the other buses ([](jsc:bus_filters_and_tags)).

The bus window shows what the inventory holds on its HOLDS row, as slots and how many of them are used. A Vintage bus has nothing to set, and its window says so: "The network sees and uses all of it. 10x slower than its own storage."

## Speed

The bus moves a tenth of what its cable carries each tick, and at least one item. Its read latency is 100 ticks, which is 5 seconds: ten times the 10 ticks of a hard disk (HDD). A solid-state drive (SSD) answers about 33 times faster than the bus, and an NVMe disk 100 times faster.

The bus window says "10x slower than the network's own storage." That holds against a hard disk only. A server of solid-state or NVMe disks is faster still.

The network looks at the inventory again every 10 ticks. So a change in the inventory can reach the network's list of items up to 10 ticks late.

## Room and refusals

The room the bus offers is the inventory's free room. A READ ONLY bus offers none. An INSERT skips the bus when it is READ ONLY, or when its filter does not let the item through.

## How to make it

The bench of each era assembles its own version ([](jsc:electronics_workbench)). Here is the recipe of each era, oldest first.

```recipes
type: jsc:vintage_electronics
making: jsc:vintage_external_storage_bus
```

```recipes
type: jsc:legacy_electronics
making: jsc:legacy_external_storage_bus
```

```recipes
type: jsc:transition_electronics
making: jsc:transition_external_storage_bus
```

```recipes
type: jsc:standard_electronics
making: jsc:external_storage_bus
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_external_storage_bus
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_external_storage_bus
```

## If something goes wrong

> [!PROBLEM] The window says "no inventory before it".
> The bus faces nothing. Put it on a data cable beside an inventory.

> [!PROBLEM] The window says "on no network".
> Join the bus's cable to a network ([](jsc:data_cables)).

> [!PROBLEM] The window says "the chest is full".
> The inventory has no free room. Take items out of it.

> [!PROBLEM] The network never puts items into the bus.
> The bus is READ ONLY, or its filter does not list the items. Set it to READ AND WRITE, or change the filter. With room on the network's own disks, a bus of priority 0 also waits its turn: the faster disks fill first ([](jsc:storage_priority)).

> [!PROBLEM] The network never takes items from the bus, and never sees them.
> The bus is WRITE ONLY. Set it to READ AND WRITE or READ ONLY.

> [!PROBLEM] The bus has no READ ONLY setting.
> Access starts at the Legacy era. Use a Legacy or newer External Storage Bus.

> [!SEE] jsc:buses, jsc:storage_priority, jsc:storage_trouble
