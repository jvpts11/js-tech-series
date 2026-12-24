---
section: bus_settings
order: 126
icon: jsc:export_bus
---
# Filters, tags and matching

A filter is the list of things a bus is told to move. Without one, an Import Bus empties a chest of everything it holds, so the filter is the first thing to set on most buses. It has five cells, and each cell lists one item, one fluid, one gas or one chemical. A filled fluid container lists its fluid, and a full Gas Cylinder its gas ([](jscore:gas_cylinder)).

Filters begin at the Legacy era. A Vintage Export Bus has a single cell, for the one item it sends, and a Vintage Import Bus has none: it takes whatever it finds first ([](jsc:buses_by_era)).

The two options for the list are ONLY THESE and ALL BUT THESE. ONLY THESE moves what the list names. ALL BUT THESE moves everything the list does not name.

## What moves

Table: What moves through a filter

| Filter | What moves |
| --- | --- |
| Empty, ONLY THESE, on an Import Bus | Everything, because an empty list takes everything. |
| Empty, ONLY THESE, on an Export Bus | Nothing. An Export Bus sends only what it lists. |
| Empty, ALL BUT THESE | Everything. |
| Items listed, ONLY THESE | Only the listed items. |
| Items listed, ALL BUT THESE | Everything except the listed items. |

## Setting the filter in the window

1. Right-click the bus to open its window, on the CONFIGURE tab ([](jsc:bus_window)).
2. Pick an item up with the pointer from your inventory, at the foot of the window.
3. Click a filter cell with it. The cell lists the item, and the item stays yours: the bus keeps only its name.
4. To clear a cell, click it with nothing on the pointer.
5. Choose ONLY THESE or ALL BUT THESE.

On a Transition bus, click the + item button with the item instead. It adds a row for that item, with a keep and a max of its own ([](jsc:bus_keep_max_and_priority)).

## Tags

An Advanced or an Exa bus also takes tags. A tag names a group of items, such as c:ores for the ores of every mod, and a tag on the bus stands for every item that carries it. The window takes up to 4 tags. Click + tag, type the tag, with or without the # sign, and press [[Enter]] or click ADD. To take a tag off, click it.

A tag counts as a listed entry for ONLY THESE and ALL BUT THESE, the same way an item does.

## Loose matching

A filter normally matches an item exactly: a sword with one scratch is not the new sword you listed. An Advanced or an Exa bus can match loosely instead. Set MATCH to FUZZY in the window, or back to EXACT.

> [!DEFINE] Fuzzy matching
> Matching an item as the plain item it is, whatever its damage and its components are.

With FUZZY, a damaged or enchanted tool matches the plain tool. A fluid matches its fluid, not its bucket. The window's note reads "Fuzzy: an item matches whatever its damage and its components."

## If something goes wrong

> [!PROBLEM] The Export Bus sends nothing.
> Its filter is empty and set to ONLY THESE, so it lists no item. List the items, or choose ALL BUT THESE.

> [!PROBLEM] The Import Bus takes more than you wanted.
> Its filter is empty, and an empty list takes everything. List the items you want, with ONLY THESE.

> [!PROBLEM] A damaged or enchanted tool does not move.
> Choose FUZZY for MATCH on an Advanced or an Exa bus, so a damaged or enchanted tool matches its plain item.

> [!PROBLEM] The action bar says that what you typed is not a tag.
> A tag is written like c:ores, in small letters and with no spaces. Correct it in the field, which stays open.

> [!SEE] jsc:bus_keep_max_and_priority
