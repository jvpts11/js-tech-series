---
section: flight
order: 2
icon: jsspace:heat_shield
---
# Coming down

## What it is

How a [capsule](jsspace:capsule) or a [lander](jsspace:lander) comes down from a world's orbit to its ground, flown by its [flight computer](jsspace:flight_computer). It lands somewhere in an ellipse round the spot marked: 15,400 by 13,200 blocks with the computer alone, half that with a guidance platform in its instrument ring.

## What it is for

Setting a crew down on [the Moon](jsspace:the_moon), on [Mars](jsspace:mars), or back home.

## How to get it

A rocket comes down once it rests in a world's low orbit with a landing on that world set on the LAND page: a spot marked and SET pressed. You may set it before the launch, or in the orbit itself.

## How to use it

{{table}} says what a rocket needs for each world. A capsule brings the heat shield and the parachutes with it, and so does the lander's ascent stage.

Table: What each world asks for

| World | Its air | What the rocket needs |
| --- | --- | --- |
| The Overworld | Thick | A heat shield and parachutes. No legs, no propellant |
| Mars | Thin | A heat shield and parachutes, and legs with propellant for the last 600 m/s |
| The Moon | None | Legs, and propellant for 1,700 m/s |

The computer flies it all, step by step as the cards say. In the thick air of the Overworld, the parachutes set a capsule down. In the thin air of Mars they slow it to 40 blocks over the ground, then its engines brake it down to its legs. With no air, as on the Moon, the engines brake it all the way. A lander lets go the stages under it as it starts down, and lands alone on its descent stage. [Landing platforms](jsspace:landing_platform) take spent stages, not capsules.

```card
title: Coming down 1/3
[ ] Landing: spot marked, SET pressed
[ ] Orbit: at rest over the world
[ ] Deorbit: a burn over the spot
```

```card
title: Coming down 2/3
[ ] Entry: falling, glowing in air
[ ] Parachutes: open 150 blocks up, in air
[ ] Braking: engines lit to the legs
```

```card
title: Coming down 3/3
[ ] Touchdown: legs down, dust rising
[ ] Landed: the mark cleared
```

The cabin you land in is remembered: die on that world with no bed there, and you come back to it while it is whole and has air.

## What can go wrong

> [!WARNING]
> With no heat shield, a rocket coming down through air burns up as it enters and loses its top. The shield counts only while the capsule, or the lander's ascent stage, has lost no block.

> [!WARNING]
> With no parachutes, or no legs and propellant to brake on, it crashes and loses its lowest blocks in the blast.

> [!PROBLEM] The rocket is in orbit and nothing happens.
> No landing is set, or the rocket is in a wide orbit. Mark a spot on LAND and press SET. If LAND says to capture first, do it on XFER ([the flight computer](jsspace:flight_computer)).

> [!PROBLEM] Landing held: the landing was set on another world.
> A rocket can come down only on the world it orbits. Open LAND, which now shows that world, and set the landing again.

> [!PROBLEM] Landing held: the crew may not land.
> The server has "Landing needs the essentials" on: a crew lands only where its team knows the world's atmosphere, temperature, radiation, gravity and relief. Nothing in this release teaches a team those, so the setting starts off, and whoever runs the world has to turn it off again.

> [!PROBLEM] Landing held, and the rocket stays in orbit.
> The world's rules keep in orbit a rocket that would burn up or crash. Bring a heat shield, or legs and propellant, then set the landing again.
