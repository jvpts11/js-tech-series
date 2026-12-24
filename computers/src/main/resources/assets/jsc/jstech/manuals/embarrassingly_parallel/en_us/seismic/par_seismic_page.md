---
section: par_seismic_parts
order: 630
---
# A survey from start to map

Tired of digging to find out what is down there? A seismic survey shows you every ore body under a square of ground, down to the bottom of the world, and prints you the map.

> [!DEFINE] Survey
> The echoes of one square of ground, kept as a file on the network, which a supercomputer turns into a picture of the ore.

1. Place the Seismic Survey Station over the ground you want to know, its data cable on your network ([](jsc:seismic_survey_station)). Name it with a name tag or an anvil.
2. Open its window, pick the square and a supercomputer with nodes enough to image it, and press START.
3. Wait: the station strikes the ground 512 times, half a second apart, and its geophones listen to the echoes. It writes them to a survey file on the network, then sends the file to the supercomputer to be imaged: top down, a layer at a time.
4. Open the Seismic Viewer on any computer of the network, and open the station by its name ([](jsc:seismic_viewer)).

{{table}} says how much of a supercomputer each square wants.

Table: The squares

| Square | Nodes to image it |
| --- | --- |
| 32 x 32 | 4 |
| 64 x 64 | 16 |
| 128 x 128 | 48 |
| 256 x 256 | 48, of an Exa machine |

In the viewer, the Volume shows the ore bodies in 3D; the Slices show the ground block by block, from the side and from above; the Ores list each body with its centre, depth, spans, blocks and how sure; the Survey keeps the facts and the saved views.

"Export map..." prints the slice's band as a Seismic Map on the network's printer, and the map shows its picture in your hand and in an item frame ([](jsc:seismic_maps)).

> [!PROBLEM] The station's window says "too small" beside every supercomputer.
> None has the nodes the square needs. Pick a smaller square, or add nodes.

> [!SEE] jsc:seismic_survey_station, jsc:seismic_viewer, jsc:seismic_maps
