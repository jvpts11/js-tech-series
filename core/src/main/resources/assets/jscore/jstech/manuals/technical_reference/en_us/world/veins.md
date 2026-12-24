---
section: world
order: 20
icon: minecraft:raw_iron
---
# Veins

## What it is

The ores of the series, and how they lie in the ground. They lie one of two ways, as the world's owner chooses: scattered, as a world comes, or in veins.

Scattered, they lie as the game's own ores and other mods' do: knots of some nine blocks of one ore, each kind between its own heights ({{table}} and {{table:+3}}). The metals of J's Computers' first era lie at some thirty-five blocks of each a chunk, near the surface; cobalt, silver and lithium at some twenty, deeper; zirconium, tungsten, molybdenum and ruthenium at some nine, and ilmenite and magnesium at some five, in the deepslate; tin at some fifty. The game's own iron, copper and gold lie as the game lays them.

In veins, each ore lies in great bodies, dense at the middle and thinning to nothing at the edge, so one place holds nothing and the next holds hundreds of blocks of ore. Between the veins a little of each ore lies loose, in small knots of a handful of blocks: digging anywhere turns up some of every kind at its heights, enough to start with, never enough to live on.

> [!NOTE]
> The world's owner turns veins on in J's Core's settings, in the Mods list: "Ores lie in veins", under Veins (`veins.enabled` in `jstech-balance.toml`). Only the land made from then on changes.

Over a vein, a few pieces of its ore lie on the ground, as loose stones do: two to four small pieces together, about eight such spots over a vein, on solid ground and never in water. Broken by hand they give one of the ore, raw iron for iron.

> [!DEFINE] Zone
> A square of the world three chunks a side. A zone holds one vein at most, and most hold none.

## What it is for

Telling where to dig: at what heights each ore lies, scattered or not, and in a world of veins, where a vein is worth the tunnel. A vein of iron near the surface feeds a furnace for a long time.

## How to get it

Scattered, dig at the heights the tables give. In veins, they lie where the world's seed says, the same on every server with that seed. A modpack or a mod may change them and add others.

{{table}} shows the veins of J's Core, which are in the game with any mod of the series.

Table: The veins of the series

| Vein | Its middle lies | Found | Across, up and down |
| --- | --- | --- | --- |
| Iron | from y -48 to 96 | in the Overworld, about one zone in six | 20 blocks, 6 |
| Copper | from y -16 to 112 | in the Overworld, about one zone in eight | 22 blocks, 7 |
| Gold | from y -64 to 32 | in the Overworld, about one zone in twenty | 16 blocks, 5 |
| Gold of the Nether | from y 10 to 117 | in the Nether, about one zone in five | 18 blocks, 6 |
| Tin | from y -16 to 80 | in the Overworld, about one zone in twelve | 18 blocks, 6 |

With J's Industrial installed, its own deposits take the place of the four Overworld veins above. Each brings together the minerals that form together in nature, and with them a share of the plain ore of their metal. {{table}} shows them.

Table: The deposits of J's Industrial

| Deposit | Its ores | Its middle lies | Found |
| --- | --- | --- | --- |
| Banded iron | Hematite, magnetite | from y -48 to 64 | about one zone in ten |
| Sedimentary iron | Siderite, hematite, pyrite | from y 0 to 80 | about one zone in seventeen |
| Porphyry copper | Chalcopyrite, pyrite, magnetite | from y -32 to 48 | about one zone in seventeen |
| Oxidised zone | Malachite, cuprite | from y 40 to 96, more in dry land | about one zone in seventeen |
| Skarn | Magnetite, chalcopyrite, malachite on top | from y -16 to 48 | about one zone in twenty |
| Massive sulfide | Pyrite, chalcopyrite | from y -48 to 32 | about one zone in twenty |
| Tin greisen | Cassiterite | from y 0 to 64 | about one zone in seventeen |
| Epithermal gold | Electrum | from y 16 to 96 | about one zone in twenty-five |

J's Computers adds the veins of its chain's metals, all in the Overworld. Those in the first three rows lie in the stone and the deepslate, fluorspar in the granite, the andesite and the tuff as well, and those in the last two rows in the deepslate only. A server can switch them off with `survival.own_chain` in `jscomputers-server.toml`, in the chunks made afterwards. {{table}} shows them.

Table: The veins of J's Computers' chain

| Vein | Its middle lies | Found | Across, up and down |
| --- | --- | --- | --- |
| Lead, zinc, nickel, aluminium, tantalum, chromium, manganese, mercury | from y 0 to 80 | about one zone in sixteen | 18 blocks, 6 |
| Fluorspar | from y -32 to 80 | about one zone in sixteen | 18 blocks, 6 |
| Cobalt, silver, lithium | from y -16 to 40 | about one zone in twenty-eight | 18 blocks, 6 |
| Zirconium, tungsten, molybdenum, ruthenium | from y -64 to 0, in the deepslate only | about one zone in sixty-four | 18 blocks, 6 |
| Ilmenite, magnesium | from y -64 to 0, in the deepslate only | about one zone in a hundred and fourteen | 18 blocks, 6 |

## How to use it

In a world of scattered ores, dig a tunnel at the height of the ore you want, or look on the walls of caves at that height. In a world of veins, find the vein first:

1. Walking the land, look for pieces of ore on the ground: a vein of that ore lies under them, somewhere down the column and round it, and where several lie its middle is near.
2. With a tablet or a phone of J's Computers, open its Prospecting app: it points to the veins within 64 blocks and says how strongly each shows ([the apps of a portable](jsc:portable_apps)).
3. Look where ore shows on a cave's wall or a cliff: a vein is far larger than what shows, so dig round it.
4. Follow it the way its ore grows thicker: that way lies its middle. The same vein goes on from rock to rock, iron ore in the stone and deepslate iron ore in the deepslate.
5. When a vein is mined out, look a few chunks on: the next is at least a zone away.

## What can go wrong

> [!PROBLEM] No ore anywhere, for chunks on end.
> Each kind lies between its own heights: dig at them, deeper for the later eras' metals. Land made before you installed the mod holds none: go on into land not yet visited. With veins, most zones hold no vein, and between them only small knots lie: go on a few chunks. The world's owner sets how much ore lies loose between veins (`veins.loose` in `jstech-balance.toml`, 0 for none).

> [!PROBLEM] The game's iron is gone from where it used to lie.
> While ores lie in veins, the game's scattered iron, copper and gold are not laid. Turning veins off brings them back, in the chunks made afterwards.

> [!PROBLEM] A vein holds its ore in one rock and not in another.
> An ore lies only in a rock a mod has it in: a block of a vein whose material has no ore in that rock is left as it was.

> [!PROBLEM] The Prospecting app says that there are no veins near.
> There is none within 64 blocks, or the ores of this world lie scattered: the app finds veins alone.
