---
section: supercomputing
order: 40
icon: jsc:seismic_survey_station
shows: [jsc:seismic_survey_station, jsc:geophone]
covers: [jsc:seismic_survey_station, jsc:geophone]
---
# The Seismic Survey Station

The Seismic Survey Station finds the ore under the ground. It strikes the ground again and again; its geophones listen to the echoes from the rock and the ores below, and it writes them to a survey file on the network. A supercomputer then images the file into a picture of the ore bodies.

> [!DEFINE] Survey
> The echoes of one square of ground, from the highest ground down to the bottom of the world, kept as a file on the network.

> [!DEFINE] Imaging
> The supercomputer's work that turns a survey's echoes into the ore bodies, top down, a layer at a time.

The station stands two blocks long. It joins the network through the data port on the back of its rear block, as any machine does, and goes by the name it was given with a name tag or an anvil.

Table: How wide a survey reaches

| Square | Nodes to image it |
| --- | --- |
| 32 x 32 | 4 |
| 64 x 64 | 16 |
| 128 x 128 | 48 |
| 256 x 256 | 48, of an Exa supercomputer |

Its window shows the station's name and address, the square you pick, the supercomputers that can image it (enough or too small) and the survey under way. START records 512 strikes, half a second apart; then the station sends the file to be imaged and shows the imaging as it goes. Open the result in the Seismic Viewer ([](jsc:seismic_viewer)).

A Geophone is a steel spike under a coil on a ferrite magnet; the station's line takes eight of them.

> [!PROBLEM] The window says "too small" beside every supercomputer.
> None has the nodes the square needs. Pick a smaller square, or add nodes.

> [!SEE] jsc:seismic_viewer, jsc:seismic_maps, jsc:slurry
