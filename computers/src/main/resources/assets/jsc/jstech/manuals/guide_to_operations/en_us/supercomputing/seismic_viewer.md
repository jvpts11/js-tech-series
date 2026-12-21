---
section: supercomputing
order: 50
icon: jsc:seismic_survey_station
---
# The Seismic Viewer

The Seismic Viewer opens a survey station of the network by the name it goes by, its own network's or a federated one's reached by the call right, and shows its last survey.

Table: The tabs

| Tab | What it shows |
| --- | --- |
| Volume | The ore bodies in 3D, in the box of ground they lie in, its edges named by their coordinates and north marked. Drag to turn it, the wheel to come closer. While it is imaged: the ground's outside, a yellow line at the layer reached, and the ground below it hatched. |
| Slices | The ground as the survey found it, the blocks shrunk: from the side through one z, and from above at one height. The slider sets the depth; the ticks show or hide each ore. A click on one slice moves the other's cut there; the status line says what lies under the pointer. |
| Ores | Each ore body: its ore, centre, depth, spans, blocks and how sure. "Show in the volume" points the camera at it, "Mark on the map" puts it on your maps, "Copy coordinates" copies its centre. |
| Survey | The survey's facts: the station, the area, the depth, when it was recorded, the grid and the imaging; and the views saved of it. |

> [!DEFINE] View
> A .svw file that keeps the survey a Seismic Viewer looks at, the tab, the camera or the slice, the depth and the ores shown.

"Save view..." writes a view to a file; "Open view..." opens one on any of your computers that reaches the survey. "Export map..." prints the slice's band as a Seismic Map on the network's printer ([](jsc:seismic_maps)).

The number of blocks of each body is an estimate from the echoes: more nodes make it surer.

> [!SEE] jsc:seismic_survey_station, jsc:seismic_maps
