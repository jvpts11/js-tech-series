---
section: launch_operations
order: 5
icon: jsspace:landing_leg
covers: [jsspace:lander_ladder, jsspace:lander_leg, jsspace:landing_leg, jsspace:leg_actuator, jsspace:leg_mount, jsspace:descent_foil]
---
# Lander and Landing Legs

## What it is

What a rocket stands on when it comes down. Landing Legs is a part one layer tall, three or five blocks across: a Landing Leg at each corner with Leg Actuators beside it, and on the large one a Leg Mount in the middle of each side.

The lunar lander is two parts, each five blocks across and three tall. Its Descent Stage has its Descent Engine under two layers of Descent Foil, a Lander Leg in the middle of each side and the Lander Ladder on one; its Ascent Stage, the cabin, stands on it and seats one. Both the legs and the lander fold their legs on the way up and spread them to land.

## What it is for

Landing where the air is too thin for parachutes alone, as on [the Moon](jsspace:the_moon) and [Mars](jsspace:mars), with propellant left to brake. A spent stage with legs and an engine can come back to a [landing platform](jsspace:landing_platform).

On the ground, the ascent stage lifts off and leaves the descent stage behind as its launch platform, as the Apollo lunar modules did. Unlike them, it brings its crew all the way home: it carries a heat shield to brake in the Overworld's air and parachutes to come down under, and propellant for the climb off the Moon and the burn home.

## How to get it

From the creative menu, J's Space tab.

## How to use it

1. On the Rocket Design screen, put Landing Legs over a stage's engine, under its tanks; folded, they lie along the tank.
2. Stand the lander's descent stage on a five-block Instrument Ring at the top of the rocket, its ascent stage on that. As the landing begins, the lander lets go every stage under it, which is gone in space, and comes down alone.
3. Set the landing on the [flight computer](jsspace:flight_computer), and keep propellant to brake.
4. Landed, use the hatch at the cabin's front to step out, and climb back in by the ladder. The hatch swings into the cabin, and shuts by itself as the lander lifts off.

### A rocket for the Moon

The lander keeps its own two stages for the Moon: the climb off the pad and the burn to the Moon come from the stages under it alone. Those must give 13,500 m/s between them, 9,400 to reach orbit and 4,100 to reach the Moon. On the Rocket Design screen, add up the stages under the lander yourself, because the bar under Destinations counts the lander's own too.

{{table}} gives them about 14,000. Its parts are five blocks across, and four boosters hang beside its first engine, each a Sea-Level Engine under a Tank of 12 layers.

Table: A rocket for the Moon, from the top down, and how many blocks tall each part is

| Part | Blocks |
| --- | --- |
| Lunar Lander Ascent Stage | 3 |
| Lunar Lander Descent Stage | 3 |
| Instrument Ring | 1 |
| Separation Ring | 1 |
| Tank, 5 layers | 5 |
| Vacuum Engine | 4 |
| Separation Ring | 1 |
| Tank, 12 layers | 12 |
| Vacuum Engine | 4 |
| Separation Ring | 1 |
| Tank, 28 layers | 28 |
| Sea-Level Engine | 3 |

The ascent stage has just enough to get home, 2,600 m/s, and its propellant boils off on the Moon's ground. Look at AVAIL on the XFER page while you are there: the way home takes 900 m/s, and with less the lander climbs to orbit and stays in it. EXEC lifts it off at once, as there is no window to wait for, so be back in your seat before you press it, and keep the walk short.

## What can go wrong

> [!WARNING]
> A lander with no legs, or with no propellant left to slow down, crashes.

> [!PROBLEM] The landing will not begin.
> The rocket has no legs, or no propellant to brake on them, and the server has turned crash landings off: it stays in orbit.

> [!PROBLEM] The lander is told Lift-off held.
> No stage over the descent stage has an engine and propellant to climb on. Mend the ascent stage: a holed engine does not light, and a holed tank leaks.

> [!PROBLEM] The screen says a part does not fit.
> Its foot is not as wide as the top of the part under it. The lander is five blocks across: build the rocket under it at five.
