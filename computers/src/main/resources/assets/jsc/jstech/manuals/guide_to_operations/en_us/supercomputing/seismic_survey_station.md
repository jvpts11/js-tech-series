---
section: supercomputing
order: 40
icon: jsc:seismic_survey_station
shows: [jsc:seismic_survey_station, jsc:geophone]
covers: [jsc:seismic_survey_station, jsc:geophone]
---
# The Seismic Survey Station

The Seismic Survey Station finds the ore under the ground, so you dig where it is. It strikes the ground again and again; its geophones listen to the echoes from the rock and the ores below, and it writes them to a survey file on the network. A supercomputer then images the file into a picture of the ore bodies.

> [!DEFINE] Survey
> The echoes of one square of ground, from the highest ground down to the bottom of the world, kept as a file on the network.

> [!DEFINE] Imaging
> The supercomputer's work that turns a survey's echoes into the ore bodies, top down, a layer at a time.

You need the station, a network, a supercomputer on it with nodes enough for the square ([](jsc:supercomputers)), and the Seismic Viewer to look at the result ([](jsc:seismic_viewer)). The station itself draws no energy.

Table: How wide a survey reaches

| Square | Nodes to image it |
| --- | --- |
| 32 x 32 | 4 |
| 64 x 64 | 16 |
| 128 x 128 | 48 |
| 256 x 256 | 48, of an Exa supercomputer |

The station stands in the middle of the square it surveys. It finds every block the game counts as an ore, those of other mods too, and counts an ore as one whatever rock it lies in: iron in deepslate is iron.

## Making a survey

1. Place the station over the ground you want to know. It is two blocks long.
2. Join a data cable to the port on the back of its rear block, an access or a backbone cable up to the Standard's ([](jsc:data_cables)).
3. Open its window. It shows the station's name and address, the square, the supercomputers that can image it (enough or too small) and the survey under way.
4. Pick the square, and the supercomputer if you have more than one. Until you pick one, the square is the largest your supercomputers can image. If none can image the one you picked, the window says so in amber: START still records it, and the file waits for a bigger supercomputer.
5. Press START. It records 512 strikes, half a second apart, which takes a little over four minutes. STOP lets go of what it has.
6. Wait for the imaging. The station sends the file by itself, as a SEISMIC job ([](jsc:slurry)), and shows how far it is. A square of 64 x 64 takes about 12 minutes on ordinary Standard nodes.
7. When the window says "Imaged whole: open it in the Seismic Viewer", do so.

The station goes by the name you give it with a name tag or an anvil, and its surveys with it. A network keeps its last 12 surveys; a new one takes the place of the oldest.

## Making one

A Geophone is a steel spike under a coil on a ferrite magnet; the station is made with eight of them. Both are made at the Standard Electronics Workbench ([](jsc:electronics_workbench)).

```recipes
type: jsc:standard_electronics
making: jsc:geophone
```

```recipes
type: jsc:standard_electronics
making: jsc:seismic_survey_station
```

## If something goes wrong

> [!PROBLEM] The window says "too small" beside every supercomputer.
> None has the nodes the square needs, switched on and with a system. Pick a smaller square, or add nodes.

> [!PROBLEM] The window says "Recorded; waiting for a supercomputer enough".
> The survey is safe on the network. It is sent as soon as a supercomputer has the nodes: switch them on, or pick another machine.

> [!PROBLEM] START does nothing, and the window says "No network: lay a data cable".
> The station is on no network. Join the cable to the back of the rear block, and to no other face.

> [!SEE] jsc:seismic_viewer, jsc:seismic_maps, jsc:slurry
