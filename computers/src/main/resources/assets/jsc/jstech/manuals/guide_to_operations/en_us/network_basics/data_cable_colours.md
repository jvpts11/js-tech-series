---
section: network_basics
order: 98
icon: jsc:gigabit_cable
---
# Colours and lanes of the cables

Every block of cable holds up to nine wires, and you can dye each one. Lanes let several lines share one block; colours keep two runs of the same line apart when they pass side by side.

Each wire sits in one of nine lanes, laid out three across and three up. Each line has its own lane, so a data cable, a peripheral cable and a crafting cable can share one block without joining ({{table}}).

Table: The lane of each line

| Line | Lane |
| --- | --- |
| Access | Top left |
| Backbone | Top middle |
| High compute | Middle |
| Long distance | Middle, alone in its block |
| Crafting | Right |
| Peripheral | Middle left |

A line has one lane whatever its era, so one block never holds two access cables, or two backbones.

You can dye a wire. Use a dye on the wire you are looking at, and that wire takes its colour. The sixteen colours of the game are all there. Each dyeing uses up one dye, and the other wires of the block keep their own colours.

A wire keeps its colour until you take it out. Break it out of its block, and the cable comes back to you bare: lay it again, and it is a wire with no colour.

Two wires of one line and era join when their colours agree: the same colour, or either of them with no colour. So an uncoloured wire joins every colour, and two wires of different colours stop at each other. Wires of different lines or eras never join, whatever their colour. A router or a repeater takes a wire of any colour, so two colours that touch the same one are on one network.

When is that of use? When the cables of two networks run through the same wall, for example. Dye every wire of one red and every wire of the other blue, and they pass block against block without becoming one network.

> [!DEFINE] Lane
> The place a wire takes inside a cable block. The lanes let several lines share one block.

## If something goes wrong

> [!PROBLEM] Two cables side by side do not join.
> They are of different lines or eras, or they are dyed in colours that do not agree. Check both: dye one to match the other, or leave both without dye.

> [!PROBLEM] Two runs you dyed apart are still one network.
> A wire with no colour joins them somewhere, or both reach the same router or repeater. Dye every wire of both runs, and give each run a router of its own.
