---
section: world
order: 20
icon: minecraft:raw_iron
---
# Veins

## What it is

Ores lie one of two ways, as the server chooses. As a world comes, they lie scattered through the rock, as the game's own ores and other mods' do: knots of some nine blocks of one ore, each kind between its own heights ({{table}} and {{table:+2}}). The metals of J's Computers' first era lie at some thirty-five blocks of each a chunk, near the surface; cobalt, silver and lithium at some twenty, deeper; the four of the deepslate at some nine; tin at some fifty. The game's own iron, copper and gold lie as the game lays them.

A server can choose veins instead (`veins.enabled` in `jstech-balance.toml`). A vein is a body of ore dense at its middle and thinning to nothing at its edge, so one place holds nothing and the next holds hundreds of blocks of ore. Between the veins a little of each ore lies loose, in small knots of a handful of blocks: digging anywhere turns up some of every kind at its heights, enough to start with, never enough to live on.

Over a vein, a few pieces of its ore lie on the ground, as loose stones do: two to four small pieces of the vein's own ore together, about eight such spots over a vein, on solid ground and never in water. Broken by hand they give one of the ore, raw iron for iron.

> [!DEFINE] Zone
> A square of the world three chunks a side. A zone holds one vein at most, and most hold none.

## What it is for

Telling where to dig. A vein of iron near the surface feeds a furnace for a long time; a vein of gold deep down is worth a long tunnel.

## How to get it

Every world has them, and they lie where the world's seed says, the same on every server with that seed. These are the veins of the series; a modpack or a mod may change them and add others.

{{table}} shows the veins of the series.

Table: The veins of the series

| Vein | Its middle lies | Found | Across, up and down |
| --- | --- | --- | --- |
| Iron | from y -48 to 96 | in the Overworld, about one zone in six | 20 blocks, 6 |
| Copper | from y -16 to 112 | in the Overworld, about one zone in eight | 22 blocks, 7 |
| Gold | from y -64 to 32 | in the Overworld, about one zone in twenty | 16 blocks, 5 |
| Gold of the Nether | from y 10 to 117 | in the Nether, about one zone in five | 18 blocks, 6 |
| Tin | from y -16 to 80 | in the Overworld, about one zone in twelve, in every world | 18 blocks, 6 |

J's Computers adds the veins of its chain's metals, all in the Overworld, each in the stone and the deepslate, except fluorspar, which lies in the stone, the deepslate, the granite, the andesite and the tuff, and the last row, which lies in the deepslate only. A server can switch them off with `survival.own_chain` in `jscomputers-server.toml`, in the chunks made afterwards.

Table: The veins of J's Computers' chain

| Vein | Its middle lies | Found | Across, up and down |
| --- | --- | --- | --- |
| Lead, zinc, nickel, aluminium, tantalum, chromium, manganese, mercury | from y 0 to 80 | about one zone in sixteen | 18 blocks, 6 |
| Fluorspar | from y -32 to 80 | about one zone in sixteen | 18 blocks, 6 |
| Cobalt, silver, lithium | from y -16 to 40 | about one zone in twenty-eight | 18 blocks, 6 |
| Zirconium, tungsten, molybdenum, ruthenium | from y -64 to 0, in the deepslate only | about one zone in sixty-four | 18 blocks, 6 |

## How to use it

1. Walking the land, look for pieces of ore on the ground: a vein of that ore lies under them, somewhere down the column and round it, and where several lie its middle is near.
2. Look where ore shows on a cave's wall or a cliff: a vein is far larger than what shows, so dig round it.
3. Follow it the way its ore grows thicker: that way lies its middle.
4. Follow it from rock to rock: the same vein lays iron ore in the stone and deepslate iron ore in the deepslate.
5. With a mod's prospecting instrument, learn which way the nearest veins lie and how strongly each shows; standing in one, what it holds and about how much.
6. When a vein is mined out, look a few chunks on: the next is at least a zone away.

## What can go wrong

> [!PROBLEM] No ore anywhere, for chunks on end.
> Each kind lies between its own heights: dig at them, deeper for the later eras' metals. Land made before the world laid the series' ores scattered may hold none: go on into land not yet visited. With veins, most zones hold no vein, and between them only small knots lie: go on a few chunks. A server sets how much ore lies loose between veins in `jstech-balance.toml` (`veins.loose`, 0 for none).

> [!PROBLEM] The game's iron is gone from where it used to lie.
> While ores lie in veins, the game's scattered iron, copper and gold are not laid. A server turns veins off in `jstech-balance.toml` (`veins.enabled`); only chunks made afterwards change.

> [!PROBLEM] A vein holds its ore in one rock and not in another.
> An ore lies only in a rock a mod has it in: a block of a vein whose material has no ore in that rock is left as it was.
