---
section: other_mods
order: 4
icon: minecraft:comparator
---
# Worn items, maps, voices and shaders

## What it is

How J's Core meets the mods that carry worn items, draw maps, carry voices and change how the game is drawn: Curios, Accessories, JourneyMap, Xaero's Minimap and World Map, FTB Chunks, Simple Voice Chat, Iris, Oculus, Sodium and Embeddium. All of them are optional.

## What it is for

Playing the series next to the mods you already use, with each thing done once and by the mod best placed to do it.

## How to get it

Install the mod you want. The series finds it as the game starts: there is nothing to set up.

## How to use it

1. Wear an item of the series, such as the AR glasses of J's Computers ([their page](jsc:ar_glasses)), in a slot of Curios or Accessories. It counts as worn for every mod of the series. With both installed, Accessories is the one asked, because it carries the Curios slots too, so nothing is counted twice.
2. Open the map you use. Markers show on JourneyMap, on Xaero's Minimap and World Map, on FTB Chunks and on the series' own maps: your own and your team's, in layers, the landmarks you have discovered among them.
3. Talk with Simple Voice Chat. A voice from a player or from a place comes muffled through walls and weaker in thin air, and it is silent through a vacuum, like every other sound. A voice from no place, such as a group or a radio, is left as it is. What you hear is changed on your own game.
4. Play with a shader mod. Coloured light looks the same with Sodium, Embeddium and Iris as without them. Under a shader pack in Iris or Oculus, moving structures are handed to the pack as entities, so the pack draws them as its own.

{{table}} shows how a marker appears.

Table: How a marker appears

| Map | How it looks |
| --- | --- |
| JourneyMap | A point is a mark in the marker's colour, with its label. An area is its chunks shaded in its colour. Each layer is a group of its own. |
| Xaero's Minimap and World Map | A waypoint of the Core's own, which you cannot edit or lose, with the first two letters of the label, in the minimap colour nearest the marker's. |
| FTB Chunks | A small framed square in the marker's colour, on the map and the minimap, with the label in its tooltip. An area shows at its middle. |

Some systems of the series step aside for a mod that does the same thing, each with its switch in J's Core's settings (`jstech-step-aside.toml` in the config folder): the echoes of places and the muffling through walls for Sound Physics Remastered and Dynamic Surroundings, the soundscapes of places for Dynamic Surroundings and AmbientSounds, footsteps by material for Presence Footsteps, textures that join from block to block for Continuity and CTM, and coloured light and the glow of bright things for Shimmer. Dynamic light steps aside for LambDynamicLights and Sodium Dynamic Lights. The recipe chooser steps aside for Polymorph. The log says, as the game finishes loading, which system steps aside for which mod.

## What can go wrong

> [!PROBLEM] A worn item does not count.
> Check that it sits in a slot of Curios or Accessories, and that one of them is installed.

> [!PROBLEM] No marker shows on the map.
> Markers are drawn on your own game. Xaero's Minimap opens its world a moment after yours, so wait a moment and look again.

> [!PROBLEM] The glow of lamps looks doubled.
> The glow of bright things steps aside for Shimmer unless your lighting setting keeps the Core's on as well. Turn that setting off, or the switch in `jstech-step-aside.toml`.

> [!SEE] jscore:claims_and_permissions, jscore:create_and_sable
