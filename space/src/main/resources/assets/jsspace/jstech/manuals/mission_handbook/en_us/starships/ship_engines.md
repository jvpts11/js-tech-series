---
section: starships
order: 3
icon: jsspace:bell_segment
covers: [jsspace:bell_segment, jsspace:thrust_chamber, jsspace:ship_engine_mount, jsspace:compressor_stage, jsspace:intake_fan, jsspace:intake_lip, jsspace:swivel_duct, jsspace:nozzle_vane, jsspace:magnetic_coil, jsspace:propellant_feed, jsspace:fuel_tank, jsspace:valve_pack, jsspace:thruster_block, jsspace:fusion_core, jsspace:reactor_shield, jsspace:coolant_pump, jsspace:radiator_panel]
---
# Ship Engines

## What it is

The blocks of a ship's engines and its fusion reactor. A ship has engines for the air, engines for space, thrusters to hold it and turn it, and one reactor that feeds them all.

- Main engines: the Twin Bells or the four-bell Cluster at the tail, or a Magnetic Nozzle on each nacelle. They are built of the Ship Engine Mount, Propellant Feed, Fuel Tank, Valve Pack, Thrust Chamber and Bell Segment.
- Air engines: the Side Intakes along the sides, or a Nacelle Intake in each nacelle. They are built of the Intake Lip, Intake Fan, Compressor Stage, Swivel Duct and Nozzle Vane.
- Thrusters: Blisters or Quads at the nose and the tail, of Thruster Blocks and Valve Packs.
- The reactor, a section of the spine: a Fusion Core within its Reactor Shield, with Magnetic Coils, Coolant Pumps and Radiator Panels, flush with the hull or as fins.

## What it is for

The air engines push in the air, and turn their nozzles down to lift the ship straight up and hover. The main engines push as the air thins, in the climb and in space. The thrusters need no air: they hold the ship up on the Moon and in Mars' thin air, and drift it as DOCK brings it to another ship. The reactor powers the ship's parts and its boost. It burns deuterium as the ship flies: a full load lasts four hours aloft.

## How to get it

From the creative menu, J's Space tab. The deuterium comes with the ship: the reactor is full as it leaves the dock, and only a dock fills it again.

## How to use it

1. In the Starship Design, set a reactor in the spine and a main engine at its end, or on the nacelles of Stub Wings. The flight check asks for both.
2. Add air engines to take off straight up. With a VTOL TWR, their lift against the ship's weight, above one, they lift it off the land.
3. Add thrusters if you mean to land on the Moon or on Mars, where the nozzles find no air to push.
4. Keep what the parts take within what the reactor makes, 24 MW with flush radiators and 30 MW with fins: the Starship Design shows it as Power.
5. Build the parts of their kit in a [shipyard](jsspace:shipyard).
6. In flight, read PWR and D2 at the top of the HUD ([flying a ship](jsspace:flying_a_ship)).

{{table}} gives the figures the Starship Design adds up.

Table: The engines: what each does, its force in kN, and the power it takes in MW

| Part | Does | kN | MW |
| --- | --- | --- | --- |
| Twin Bells | Pushes | 420 | 1 |
| Cluster | Pushes | 520 | 1.2 |
| Magnetic Nozzle | Pushes | 360 | 9 |
| Side Intakes | Lifts | 420 | 12.8 |
| Nacelle Intake | Lifts | 480 | 14 |
| Thruster Blisters | Holds | 240 | 1.4 |
| Thruster Quads | Holds | 210 | 1.2 |

## What can go wrong

> [!PROBLEM] The ship will not lift off straight up.
> It has no air engines, or it is too heavy for them. Where the air is thin they lift less.

> [!PROBLEM] "Too little air here for the nozzles, and no thrusters to hold the ship up: no landing"
> LAND will not bring down a ship that cannot hover there. Go back to a dock and give it thrusters.

> [!PROBLEM] The ship will not boost.
> The deuterium is spent, D2 at 0%. A dock fills the reactor again as it takes the ship back.

> [!CAUTION]
> No main engine goes behind a Ramp Hold at the tail: set a Magnetic Nozzle on Stub Wings instead.
