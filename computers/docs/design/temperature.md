# Temperature

Every computer makes heat, and what it can take away from itself decides how hard it can work.

## The rack's thermal budget

A rack is a cabinet with a **thermal budget** in watts: the heat it can take away. Every machine turned on in it puts
its draw in watts into the cabinet ([Power](power.md)). The cabinet takes away 1,000 W on its own, and every Cooling
Unit mounted in it adds 1,500 W.

Over the budget, **every** machine in the cabinet loses the same fraction (the budget over the load), never going below
25%: a hot rack slows down, it doesn't shut down. The cut applies to the machines' capacity and to the index's
throughput ceiling, and the rack's window shows "THROTTLED x%". The numbers are estimates.

A rack over its budget also halves the life of its power supplies once they wear ([Power](power.md)).

## The thermal budget of every computer

Every computer, a block or in a rack, gets a thermal budget in watts: the heat it can take away from itself. The heat it
makes is the watts of its parts. Every number here is an estimate.

- **A block computer** adds up what its case, its case fans and its processors' coolers take away. The case takes some
  away on its own and has slots for fans:

  | Case | Takes away | Fan slots | Rear, top, front |
  | --- | ---: | ---: | --- |
  | Vintage AT minitower | 60 W | 1 | 0, 0, 1 |
  | Legacy ATX tower | 100 W | 2 | 1, 0, 1 |
  | Transition mid tower | 150 W | 3 | 1, 0, 2 |
  | Neutral (Standard to Exa) | 200 W | 3 | 1, 0, 2 |
  | High Performance, a mesh front (Standard to Exa) | 300 W | 6 | 1, 2, 3 |
  | Aesthetic, glass panels: handsome and hotter (Standard to Exa) | 150 W | 4 | 1, 1, 2 |

- **The cooling parts**, in the watts each takes away:

  | Part | Vintage | Legacy | Transition | Standard | Advanced | Exa |
  | --- | ---: | ---: | ---: | ---: | ---: | ---: |
  | Stock processor cooler (a bare heatsink in the Vintage) | 20 | 60 | 100 | 150 | 200 | 250 |
  | Tower cooler | | | | 250 | 300 | 350 |
  | All-in-one water cooler, the MF AquaLoop 240 or 360 | | | | 300 | 400 | 500 |
  | Case fan (80, 80, 92, 120, 120 and 140 mm) | 20 | 30 | 40 | 50 | 60 | 80 |

  Every processor has a cooler slot over its socket. A water cooler takes the cooler slot and two of the case's fan
  slots for its radiator: the two on top when the case has them, otherwise the two at the front; the 360 mm one
  takes two as well. In the cases with a 5.25-inch bay, the drive there runs across the upper front fan, as it does
  in the High Performance and Aesthetic cases. A processor with no cooler adds nothing to the budget.
- **Quince's all-in-ones** have the budget of their era's case, fixed: their insides are closed
  ([Quince](quince.md)).
- **A Mainframe's** cabinet takes away 1,500 W, plus its processors' coolers, one over each socket.
- **A server in a rack** has no cooler of its own: the rack cools it, and the rack's budget counts no coolers.
- **A rack** has 1,000 W, plus 1,500 W for every Cooling Unit, and every Vent Panel adds 500 W
  ([Servers and racks](servers-and-racks.md)). The rack has one temperature for the whole cabinet, shared by every
  machine in it as the budget is, and follows the same thresholds as every other computer: its cut (the budget over
  the load, down to 25%) is exactly what the throttling at 90 °C does.
- **Portable devices** (PDAs, smartphones, tablets) have no temperature.

An example: a Standard gaming PC (a 95 W processor, a 250 W graphics card and 50 W for the rest) in a Neutral case with
three fans and the stock cooler has a 500 W budget, and sits at about 68 °C.

**Where the player fits it:** the assembly window has two faces, BOARD and COOLING, in tabs under its lamps. COOLING
shows the case's fan slots where they are (rear, top and front) and a cooler slot over each processor; the tab's lamp
lights when the machine lacks cooling for what it holds. The Standard and Advanced towers always have a second row of
seats, for a second processor and memory modules 5 to 8, shown only when a two-socket board is in
([Hardware](hardware.md)).

All of this is in J's Computers, without J's Industrial. J's Industrial's machines (heat pipes, chillers, towers) can
join later, trading heat through a heat capability of J's Core.

## Liquid cooling

A datacenter that outgrows its air cools its racks with water, through J's Core's fluid pipes. Two liquids of J's
Computers go round two loops: **Cold Water**, going out to what it cools, and **Hot Water**, coming back. The heat rides
the water: **1 mB a second carries 1 kW**. Every number here is an estimate.

- **The Supercomputer Rack** (and the AI Rack when it comes) takes Cold Water in at the top block at its back right, as
  one faces its front, and gives Hot Water out at the top block at its front left. Once a second it turns as many mB of
  cold water into hot as its heat over its air budget needs, up to **8 mB/s**, and its budget grows by **1,000 W** for
  each: up to **+8,000 W**. Short of cold water, or with its hot water's way out full, it gets the share that went
  through. Its window shows a drop before its state while water cools it: blue while it gets all it asks, amber when
  short; the drop's tooltip gives the watts and the flow, and, when short, where the water goes in. A rack hotter than
  its air sheds with no water coming says NO WATER in place of its state.
- **The CDU** (placed whole, the Supercomputer Rack's own cabinet, 2 wide, 3 high, 2 deep) stands between the racks
  and the plant: its pumps take the racks' Hot Water back and send them Cold Water, up to **64 mB/s** (eight racks),
  and its plate exchanger turns a mB of the plant's Cold Water into Hot Water, for the Chiller, for every mB it cools;
  its pumps draw up to **1.5 kW**. Its four water ports are in its roof: as one faces its front, the racks' pair on
  the left (COLD out at the front, HOT in at the back), the plant's on the right (COLD in at the front, HOT out at the
  back); its energy at the bottom of its back left. Its window says in one line what it waits for, the first thing a
  player has to see to first: no energy, no water in the racks' loop, no cold water from the plant, an outlet that is
  full, or the racks, which send no heat, so it rests; and while it works, the water it moves and the kilowatts. Each of
  its sight glasses names its port.
- **The Chiller** (3 long, 2 high, 2 deep) cools the CDUs' Hot Water into Cold Water, up to **120 mB/s** (120 kW), for
  its compressor's **30 kW** at full load; for every 20 mB it cools it turns **25 mB** of the tower's Cold Water into
  Hot Water (150 kW at full load: the racks' heat and its own). Without the tower's water it cools nothing. Its water
  box is four ports, one a block: the racks' pair on its end (COLD out, HOT in), the tower's pair above them on its
  front and back (COLD in, HOT out).
- **The Cooling Tower** (3 wide, 4 high, 3 deep) cools the Chiller's Hot Water into Cold Water, up to **200 mB/s**
  (200 kW), evaporating **1 mB** of plain water from its FILL inlet for every **10 mB** it cools (20 mB/s at full load);
  its fan draws up to **2 kW**. Its inputs, HOT and FILL, are on its left side, its COLD output on its right, its
  power at its back.
- **The Dry Cooler** (3 wide, 2 deep, 2 tall) cools Hot Water into Cold Water with the outside air alone, spending no
  water: up to **100 mB/s** (100 kW) in cold air, its fans drawing up to **3 kW** at full load. It cools as much as
  the air round it lets: all of it at 0 °C and below, falling straight to a tenth at 35 °C and above (about half at
  17 °C, a tenth in a desert or the Nether), as a real dry cooler's capacity falls with the air's temperature, so the
  Chiller and the Cooling Tower stay needed where it is warm. It is how an immersion tank's or a Cooling Module's water
  is often cooled.
- **The immersion tank** ([Servers and racks](servers-and-racks.md)) stands its servers in a dielectric fluid, their
  fans stopped, and the facility's water takes the heat from its heat exchanger: Cold Water in at the low port on its
  end clockwise of its front, Hot Water out at the high one. Once a second its pump moves as much water as its heat
  asks, **1 mB/s a kilowatt**, up to what its fluid carries, and what could go through is its thermal budget: about
  **100,000 W** in the **single-phase** synthetic oil, which never boils, and about **200,000 W** in the **two-phase**
  fluorinated fluid, which boils on the hot chips and condenses on the tank's coil but boils off a millibucket a minute
  for every 20 kW it takes away and must be topped up (the real problem: fluorinated fluids such as Novec left the
  market in 2025). Below three quarters full the servers' tops stand out of the fluid and the budget falls in
  proportion; below nine tenths its FLUID lamp asks for topping up. With its PUMP switch off, no water or no fluid, its
  budget is nothing: the fluid heats and the servers slow and trip, as in any rack.
- **The Mainframe's Cooling Module** (Advanced and Exa) is a coolant distribution unit against its side
  ([Computers](computers.md)): the facility's Cold Water in on the roof of its front block and Hot Water out on the
  roof of its back block, through the series' liquid ports; it carries the Mainframe's heat into the water, 1 mB/s a
  kilowatt, up to **16 kW**, and the Mainframe's budget grows by what it carries.
- **Filling a loop**: the liquid is plain water, poured in with a **bucket**. Used on any block of a CDU, as a real
  one's fill port charges its loops, the first bucket fills the racks' loop, at their COLD outlet, the second the
  plant's, at its COLD inlet, and from then on each goes where there is less; the line over the hotbar says which loop
  it filled and what each holds, or that both are full. The same bucket fills the COLD inlet of a Supercomputer Rack, an
  AI Rack, an immersion tank or a Mainframe's Cooling Module, used on any of its blocks. In creative the bucket stays
  full. Plain water piped into any COLD inlet counts as Cold Water too, and joins the Cold Water already there; the
  tower makes its own from FILL.
- **Telling the ports apart**: the item of the CDU, of a rack cooled by water and of a Cooling Module lists its ports,
  and whoever looks at one of them in the world, with Jade, reads which it is. The ports of the CDU and of a Cooling
  Module stand side by side, so their pipes are dyed apart where they touch, or they join.

The Chiller, the Cooling Tower and the Dry Cooler are built of the chain's kit (Machine Casing, Liquid Inlets and
Outlets, a Power Entry and the machine's terminal) and parts of their own (the tower's Basin, Louvres, Fills and Fan;
the Chiller's Evaporator, Condenser and Compressor; the Dry Cooler's three Coils, three Fans and two Headers), and work
like any chain machine; each has its own screen.

## Temperature and its thresholds

The **temperature** is the surroundings' temperature plus the rise the load causes: the surroundings + 60 × (the load ÷
the budget). With the surroundings at 20 °C and the load equal to the budget, the machine is at 80 °C.

The **surroundings** come from the biome: 20 + 15 × (the biome's vanilla temperature − 0.8), and the Nether adds 10.
That gives about 20 °C in the plains, 38 °C in the desert and 8 °C in the snow: a closed PC in the Nether really heats
up.

The thresholds follow a real PC's:

| Temperature | What happens |
| --- | --- |
| up to 80 °C | full performance |
| 80 to 90 °C | performance drops little by little, like a processor that stops holding its boost (down to about -15% at 90 °C) |
| 90 °C | **thermal throttling**: the machine cuts its clock so as not to go past 90 °C; its capacity and its programs' credits drop by whatever fraction is needed, down to a floor of 25% |
| 100 °C | **thermal trip**: if not even 25% holds the temperature, it shuts down suddenly, like a real processor's emergency cut-off |

A thermal trip is a sudden shutdown ([Power](power.md)): the items in transit are lost (if the settings say so), and
each disk has a 25% chance of being corrupted, in 5% of what it holds (estimates, [Storage](storage.md)). The machine
only starts again once it has cooled below 60 °C, or below its surroundings plus 5 °C where they are hotter than 55 °C,
and the POST shows the real warning, "CPU over temperature". This only happens to whoever gets it wrong (a processor
with no cooler, a closed case in the Nether, too few fans for what is inside): a machine sized well stays under 80 °C.

## Overclocking

A computer the player builds can run its processors faster than their maker set them, or slower, from the firmware's
tuning page ([Operating systems](operating-systems.md)). A house's own machines (the workstations of Sun and Pakard, the
Quinces) keep theirs. Every number here is an estimate.

- **Two settings:** the **clock**, from 50% under the processor's own to 120% over it, and the **voltage**, from 0.15 V
  under its own 1.25 V to 0.6 V over it, a step of 25 mV at a time. The machine's capacity goes with the clock; the watts
  go with the clock and with the **square** of the voltage, and the heat with the watts.
- **Who can be pushed:** before the Standard, every processor, by the bus itself. From the Standard on, Integra locks
  every processor whose number does not end in a K or an X (a few old favourites aside), and a locked one goes only 5%
  over its own, by its base clock; Velocion locks none.
- **What a clock holds** depends on the chip, on its voltage and on how cold it is kept. Its maker leaves less over it
  the later it is: 20% in the Vintage, 12% in the Legacy, 18% in the Transition and the Standard, 8% in the Advanced and
  5% in the Exa. The bottom of a maker's line (the Celer, the Duro, the Semper) holds 15% more: it is the same die, sold
  slow. Every 100 mV over its own holds 7.5% more, and every 10 °C under 60 °C holds 1.4% more.
- **Past what it holds**, up to 8% over, the machine starts and its system crashes sooner or later, one chance in 300 a
  second for every 1% over; past that it never comes up: it goes dark, the board puts the processors back at their own
  settings, and the next self-test says so.
- **The Nitrogen Pot**, a copper pot over the processor with its liquid nitrogen poured from a **Nitrogen Dewar** (8,000
  mB, filled at an Air Separation Unit), holds 1,000 mB and keeps the processor some 170 °C under what it would be: it
  takes away 1,500 W while it holds any and 15 W dry, and boils off 0.4 mB a second and another for every 160 W. A record
  lasts minutes, as the real ones do. The pot is poured into with the computer's side off.
- **Profile 1** keeps the settings on the page for another day, on the Advanced's firmware.
- **By itself:** the Standard's *Faster*, the Advanced's *Game Boost* and the Exa's *Find the best for me* set the
  fastest clock that holds as warm as the processor is now, 2% short of it, on no more than 150 mV and nine tenths of
  what its cooler takes away.

### Measuring it

Three programs tell what an overclock is worth, each working the machine as it is, so its watts and its heat rise while
one runs:

- **Nerdbench** (Gibbon Labs, every desktop from the Transition on): a score of one core, of all of them and of the
  graphics, each test beside the same machine at its maker's settings, and a **stress test** of 30 minutes, 2 or 8
  hours of the world's clock. Each processor has a weakest core, always the same one: near the edge of what the clock
  holds, within 3% of it, that core gets sums wrong long before the system falls, and the test says how many millivolts
  or how much less clock would settle it. A score falls with the heat.
- **3DMarc** (Futuremarc, Frames from the Legacy on): four scenes played as fast as the card draws them.
- **Morton SysInfo** (MC-DOS and Frames' prompt, from the 486 on): how many times an IMB PC XT the machine is.

A player may send a machine's last score to the server's list, one a player; nobody enters it by themselves
(*added 2026-12-29*).

## Where it shows, and what else it weighs on

- The temperature shows in the Local header, in the Task Manager's graph ([Interface](interface.md)), in the Device
  Manager, in the rack's window ("THROTTLED x%" with the degrees) and in the firmware, whose setup shows the
  processor's temperature, the case fans that turn and the power supply's wear, as real BIOSes do. The POST's warnings
  (a degraded power supply, a thermal trip at the last shutdown) never stop the boot.
- A machine slowing down from heat wears its power supply twice as fast ([Power](power.md)).
- **Cost:** everything is worked out from the draw kept when the machine changes state; nothing looks at the neighbours
  every tick.
- There is no switch to turn temperature off ([Overview](overview.md)); the surroundings and the restart are in the
  settings:

  ```toml
  [temperature]
  ambient_base = 20                        # the surroundings in a biome of vanilla temperature 0.8, in °C
  biome_factor = 15                        # °C for every point of the biome's vanilla temperature
  nether_extra = 10                        # °C added in the Nether
  restart_below_c = 60                     # a machine that tripped starts again under this
  ```

## In a notebook

- **A notebook's small thermal budget**: a gaming notebook heats and slows down fast ([Computers](computers.md)).

## To build

- **The immersion tank's heat to J's Industrial**: with J's Industrial installed, the tank's heat goes out through
  J's Core's HEAT line to warm the industry's machines, as real datacenters reuse their heat, by pipe and never by
  radius; its window's HEAT LINE switch, greyed until then, chooses it.
