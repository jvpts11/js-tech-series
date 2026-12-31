---
section: psg_eras_climb
order: 4
icon: jsc:transition_electronics_workbench
---
# To the Transition and the Standard

Two eras, one station. The ArF Lithography Station prints the Transition's chips and the Standard's, so for the second of these steps you build no new machine: you only put a newer computer on the end of the cable.

## To the Transition

1. Grow calcium fluoride in the Crystal Puller and polish it into lenses in the Optical Polisher.
2. At the Legacy bench, make the ArF Laser. At a crafting table, the lenses and a Clean Room Casing make the Calcium Fluoride Projection Optics.
3. Build the ArF station and give it 16,000 W: two Insulated Copper Cables, or one stronger line. It exposes under water, so bring it ultrapure water and argon besides the photoresist.
4. Link it to a Legacy computer with two processors and 32 MB free, and write the Controller Mask (Transition).
5. The Plasma Etcher now takes chlorine and argon, the Deposition Chamber refined copper, and the Packaging Line lead-free solder.
6. Print the Phototool (Transition). A Transition board takes two laminates.
7. With an LCD Screen from the Display Line, make the Transition Electronics Workbench at the Legacy bench.

```recipes
type: jsc:legacy_electronics
making: jsc:lithography_arf_laser
```

```multiblock
id: jsc:chain/lithography_arf
caption: The ArF Lithography Station, built
height: 160
```

```recipes
type: jsc:legacy_electronics
making: jsc:transition_electronics_workbench
```

> [!TIP] The two-processor rule ends here
> Most Transition processors have two cores or more, so an ordinary Personal Computer of this era runs Midsoft Lithography by itself.

## To the Standard

1. Make a Transition computer with a processor of two cores and more than 256 MB of memory.
2. Take the cable from the Legacy computer and lay it to the new one. The same station now lists the Standard's masks too.
3. Write the Controller Mask (Standard). The station draws 36,000 W for these wafers, and each takes 600 mB of photoresist and as much ultrapure water.
4. The Deposition Chamber asks for tungsten and hafnium besides the copper.
5. Print the Phototool (Standard). A Standard board takes three laminates.
6. Make the Standard Electronics Workbench at the Transition bench, with aluminium plates and two calcium fluoride lenses.

```recipes
type: jsc:transition_electronics
making: jsc:standard_electronics_workbench
```

## If something goes wrong

> [!PROBLEM] The program does not show the Standard's masks.
> The station is linked to a Legacy computer still. It lists the masks its computer can make, and the Standard's need a Transition computer or a later one.

> [!PROBLEM] The station works, and far too slowly.
> Its line brings less than it draws. Lay more cables to its Power Entry, or use a stronger one.

> [!SEE] jsc:psg_climb, jsc:lithography_stations, jsc:silicon_machines
