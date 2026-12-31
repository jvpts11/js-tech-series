---
section: supercomputing
order: 50
icon: jsc:seismic_survey_station
---
# The Seismic Viewer

The Seismic Viewer shows you what a survey found: every body of ore under a Seismic Survey Station, in 3D, in slices and in a list with its coordinates ([](jsc:seismic_survey_station)). It opens a station of the network by the name it goes by, and shows its last survey. A station of a federated network opens too, when that network lets yours call it.

It is a program of its own, on no system from the start. Find its DVD in the abandoned buildings of the Standard era ([](jsc:abandoned_buildings)), buy it from a Programmer ([](jsc:computer_villagers)), or install it from the Mirror of the network, where it is called seisview ([](jsc:programs)). It runs on Frames 7 and later, and on the desktops of the other systems. It opens on the list of the stations: pick one and press Open. "Open station...", along the bottom, takes you to another one later.

Table: The tabs

| Tab | What it shows |
| --- | --- |
| Volume | The ore bodies in 3D, in the box of ground they lie in, its edges named by their coordinates and north marked. Drag to turn it, the wheel to come closer. While it is imaged: the ground's outside, a yellow line at the layer reached, and the ground below it hatched. |
| Slices | The ground as the survey found it, the blocks shrunk: from the side through one z, and from above at one height. The slider sets the depth; the ticks show or hide each ore. A click on one slice moves the other's cut there; the status line says what lies under the pointer. |
| Ores | Each ore body: its ore, centre, depth, spans, blocks and how sure. "Show in the volume" points the camera at it, "Mark on the map" puts it on the maps of a map mod, such as JourneyMap or Xaero's, and "Copy coordinates" copies its centre. |
| Survey | The survey's facts: the station, the area, the depth, when it was recorded, the grid and the imaging; and the views saved of it. |

So to dig up what you found, open the Ores tab, pick the biggest body, copy its centre, and go there.

> [!DEFINE] View
> A .svw file that keeps the survey a Seismic Viewer looks at, the tab, the camera or the slice, the depth and the ores shown.

"Save view..." writes a view to a file; "Open view..." opens one on any of your computers that reaches the survey. "Export map..." prints the slice's band as a Seismic Map on the printer linked to the computer ([](jsc:seismic_maps)).

The survey shows the ground as it was on the day it was recorded: ore you dug since is still in it. The number of blocks of each body is an estimate from the echoes: more nodes make it surer.

## If something goes wrong

> [!PROBLEM] It says "No survey station on the network yet."
> No station of your network is loaded. Check the station's data cable, and that its chunk is loaded.

> [!PROBLEM] Open does not open the station, and says it "has no survey yet".
> Go to the station, pick a square and press START ([](jsc:seismic_survey_station)).

> [!PROBLEM] Open says the station "is recording its first survey".
> Wait the four minutes of the strikes. The list tells you by itself when the survey is recorded.

> [!PROBLEM] Half of the ground is hatched.
> The supercomputer has not reached it yet: it images from the top down. The window says how long is left.

> [!PROBLEM] It says there is no printer to print the map.
> Link a printer to this computer, with paper in it ([](jsc:printers)).

> [!SEE] jsc:seismic_survey_station, jsc:seismic_maps
