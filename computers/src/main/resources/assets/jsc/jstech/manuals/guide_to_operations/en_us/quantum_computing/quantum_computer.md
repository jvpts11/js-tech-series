---
section: quantum_computing
order: 10
icon: jsc:quantum_computer
covers: [jsc:quantum_computer, jsc:qpu_chandelier, jsc:qpu_dilution_refrigerator, jsc:qpu_control_electronics]
---
# The quantum computer

A quantum computer tries every choice of a problem at once, where a processor tries them one after another. On your network it finds the cheapest way to make a big craft, the soonest server to draw from and the best order for what waits ([](jsc:quantum_work)), and it can find the key of a wallet ([](jsc:quizkit)). It comes with the Exa, and everything works without one: it makes a big network better, not possible.

Yours is a machine of blocks, 3 wide, 4 tall and 3 deep: a gold chandelier in a glass case, with IMB's processor hanging at its foot and the cold machinery round it.

> [!DEFINE] Logical qubit
> A quantum bit a program can count on. Each is made of many real qubits that check one another, so its errors are mended as it runs. A processor's logical qubits say how big a problem it takes.

> [!DEFINE] Gate budget
> How many steps a processor runs before the errors it could not mend spoil the answer. A problem that needs more of them does not fit.

```multiblock
id: jsc:quantum_computer
caption: The quantum computer, built
height: 180
```

## Building it

You need its blocks, a processor module, energy, cold water with somewhere to send it back hot, 60 mB of helium, and a data cable. The blocks and the modules are made at the Exa Electronics Workbench ([](jsc:electronics_workbench)), the console at a crafting table; the ports are the ones the machines of the chain use ([](jsc:building_chain_machines)).

1. Build it from its blocks, any glass for the case, and stand its Quantum Computer block, the console, at the foot of the front. It forms by itself once every block is in place. The Structure Projector shows you where each goes ([](jscore:structure_projector)).
2. Join its five ports, on its back, as below.
3. Hold an IMB processor module and right-click the console to hang it in the chandelier.
4. Press POWER on the console, and wait about six minutes for ONLINE.

To take the module out again, switch the machine off, sneak and right-click with an empty hand. Opening the cryostat warms it whole, so the next one starts from the room's temperature.

```table
{"caption": "IMB's processors and the most choices each weighs in one problem", "heads": ["Module", "Logical qubits", "Choices", "Draw"], "rows": [[{"words": "IMB Kookaburra"}, {"words": "24"}, {"words": "7"}, {"amount": 25000, "unit": "W"}], [{"words": "IMB Cockatoo"}, {"words": "48"}, {"words": "10"}, {"amount": 30000, "unit": "W"}], [{"words": "IMB Starling"}, {"words": "200"}, {"words": "21"}, {"amount": 60000, "unit": "W"}], [{"words": "IMB Kestrel"}, {"words": "630"}, {"words": "38"}, {"amount": 90000, "unit": "W"}], [{"words": "IMB Blue Jay"}, {"words": "2,000"}, {"words": "69"}, {"amount": 150000, "unit": "W"}], [{"words": "IMB Peregrine"}, {"words": "4,000"}, {"words": "92"}, {"amount": 220000, "unit": "W"}], [{"words": "IMB Albatross"}, {"words": "8,000"}, {"words": "124"}, {"amount": 320000, "unit": "W"}]]}
```

## Its ports

They are all on its back: cold water in, energy and hot water out along the foot, the data cable and the helium a block higher.

Table: What goes to each port

| Port | What it takes |
| --- | --- |
| Liquid Inlet | Cold Water, a millibucket a second for each kilowatt it draws; a water bucket used on it puts the first in |
| Liquid Outlet | Gives that water back as Hot Water: a Dry Cooler or a Cooling Tower makes it cold again, and the bigger processors take more than one ([](jsc:liquid_cooling)) |
| Power Entry | Energy |
| Gas Inlet | 60 mB of helium, once: its refrigerator's mixture, which stays in it. The Air Separation Unit makes it, slowly ([](jsc:chemistry_machines)), and a pipe or a Gas Cylinder brings it: sneak and use the cylinder on the port to empty it there |
| Data Port | An HBW Cable or a fibre cable of your network |

## Getting it cold

A quantum processor works at about 10 thousandths of a degree above absolute zero. Press POWER and the Dilution Refrigerator takes it there in five minutes; its processor is then calibrated for one more. Until both are done it takes no problem.

It draws nearly all its energy as it cools, six tenths of it to stay cold, and all of it while it solves something.

Without energy, without cold water or with nowhere to send the hot water, it warms, ten minutes from cold to the room's temperature. It has to cool down again by as much as it warmed, and to be calibrated from the start: a single second without one of them costs the whole calibration. What it was asked waits meanwhile.

## Its console

Right-click it to see the cryostat with every plate's temperature, the processor's qubits and gates, how much helium the mixture has and what the machine draws. Under them are the problems it is on. CALIBRATE starts the calibration over. The lamps light for the cold, the control electronics and the network; on the machine itself, a cyan lamp means ready and an amber one cooling.

> [!NOTE]
> The HELIUM LINE switch is greyed: liquid helium, to cool down faster on less energy, comes with J's Industrial.

## Making it

The three blocks of its own are made at the Exa Electronics Workbench, and the console from one of them and a Machine Terminal:

```recipes
type: jsc:exa_electronics
making: jsc:qpu_chandelier
```

```recipes
type: jsc:exa_electronics
making: jsc:qpu_dilution_refrigerator
```

```recipes
type: jsc:exa_electronics
making: jsc:qpu_control_electronics
```

```recipes
type: minecraft:crafting
making: jsc:quantum_computer
```

## If something goes wrong

> [!PROBLEM] The console says NO HELIUM.
> Its mixture is not whole. It takes 60 mB of helium through the Gas Inlet once; check that a gas pipe brings it from the machine that makes it.

> [!PROBLEM] It says NO WATER, though cold water comes in.
> The hot water has nowhere to go. Join the Liquid Outlet to a Dry Cooler or a Cooling Tower.

> [!PROBLEM] It says NOT BUILT or NO QPU.
> NOT BUILT means a block is missing or out of its place: hold the shape against the Structure Projector's. NO QPU means no module hangs in the chandelier.

> [!PROBLEM] It says VOLTAGE, FUSE BLOWN, DAMAGED or REDSTONE.
> Something keeps its energy from it, and the line under the title says what it wants: a low voltage line, a new fuse, a repair kit, or the redstone signal that holds it taken away.

> [!PROBLEM] It never gets to ONLINE.
> Something stops it for a moment now and then, and each time it is calibrated again. Look at your energy first: a line that falls short for a second is enough.

> [!SEE] jsc:quantum_work, jsc:quizkit, jsc:liquid_cooling, jsc:chemistry_machines
