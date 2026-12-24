---
section: launch_operations
order: 3
icon: jsspace:combustion_chamber
covers: [jsspace:turbopump, jsspace:combustion_chamber, jsspace:nozzle_extension, jsspace:nozzle_wall, jsspace:gimbal_actuator, jsspace:cooling_louvres, jsspace:ullage_motor, jsspace:engine_mount, jsspace:ascent_engine, jsspace:descent_engine, jsspace:thruster_quad, jsspace:retro_rocket]
---
# Rocket Engines

## What it is

The blocks of a rocket's engines, which lift it, and of the smaller motors on its other parts. An engine is three or five blocks across. Its top layer is the Engine Mount, the Combustion Chamber in the middle, the Turbopump and the Gimbal Actuators in its ring; below are the Nozzle Walls of its bell, and on a vacuum engine a Nozzle Extension under them.

Ullage Motors and Retro Rockets stand round a Separation Ring, Cooling Louvres on the Instrument Ring, Thruster Quads round a capsule's docking port and on the lander's cabin. The lunar lander's Descent Engine is at the foot of its descent stage, its Ascent Engine in its cabin.

## What it is for

Lifting the rocket. Both engines burn methalox, liquid methane with liquid oxygen. The Sea-Level Engine's small nozzle does well in the air; the Vacuum Engine's large one gives more up high and does badly on the ground.

Table: The engines: thrust in a vacuum in kN, and specific impulse in seconds, at sea level and in a vacuum

| Engine | Thrust | Sea | Vacuum |
| --- | --- | --- | --- |
| Sea-Level Engine, three blocks | 1,800 | 327 | 350 |
| Vacuum Engine, three blocks | 1,900 | 200 | 380 |
| Sea-Level Engine, five blocks | 4,500 | 330 | 355 |
| Vacuum Engine, five blocks | 4,800 | 220 | 382 |

> [!DEFINE] Specific impulse
> How well an engine uses its propellant, in seconds: the higher it is, the more delta-v the same tank gives.

## How to get it

From the creative menu, J's Space tab.

## How to use it

1. On the Rocket Design screen, drag an engine under each stage's tanks. Its spec sheet gives its thrust and specific impulse at sea level and in a vacuum.
2. Fit a Sea-Level Engine to the first stage and Vacuum Engines above it: the screen counts every stage's delta-v in a vacuum, as the flight does, but the first stage must lift the rocket off in air, where a Vacuum Engine pushes far less.
3. Read each stage's delta-v and thrust against weight (TWR) before you build. The first stage needs a TWR over 1 to leave the ground.

## What can go wrong

> [!PROBLEM] The screen says Too weak to lift off.
> The first stage pushes no harder than the rocket weighs on this world. Fit a larger engine, hang boosters beside it, or make the rocket lighter.

> [!PROBLEM] The screen says a stage has no propellant.
> It has an engine and nothing to burn. Put tanks over the engine.

> [!PROBLEM] An engine gives no thrust in flight.
> It has lost a block, and a holed engine does not light. Put the right block back in its place.
