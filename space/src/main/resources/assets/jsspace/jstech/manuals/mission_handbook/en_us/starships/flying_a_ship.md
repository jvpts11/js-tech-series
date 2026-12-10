---
section: starships
order: 6
icon: jsspace:pilot_seat
---
# Flying a Ship

## What it is

How a small ship flies once it has left its dock. It goes where its nose points, with no drift, and what works on the ground works aboard.

## What it is for

Taking off straight up, crossing the land, climbing to space with no loading screen, docking, and landing on a pad or a runway.

## How to get it

Start a ship built whole in a [shipyard](jsspace:shipyard): it is yours to fly.

## How to use it

1. Use the Pilot Seat to sit at the helm. The HUD lights on the canopy, and over the screen in the view from behind ([[F5]]).
2. Forward ([[W]]) opens the throttle, which stays where you leave it; back ([[S]]) closes it. [[A]] and [[D]] turn. Jump ([[Space]]) pitches the nose up, [[C]] down.
3. Below 10 metres a second the air engines' nozzles turn down and the ship hovers, nose level: jump and [[C]] take it straight up and down. On wheels it comes down at 5 metres a second at most. On feet, landing and taking off fly themselves: hovering within 30 metres of the land, hold [[C]] and the ship sets itself down in about four seconds; standing, hold jump and it lifts straight up 12 metres in three seconds, then hands the helm back hovering. The helm does nothing meanwhile.
4. Faster, the wings hold it up. Hold [[Left Control]] to boost it across an empty stretch, well clear of the land or in space, for as long as you like; while it boosts, its nose turns slowly (`TURN SLOW`).
5. Climb on: seven hundred blocks over the world's build limit, the ship crosses into its system's space.
6. In space, away from the worlds, hold [[B]] for a second and a half: the pulse drive spools and the ship jumps at 3,000 metres a second, level along its nose, barely turning. Hold back ([[S]]) to drop out; it drops out by itself over a world's low orbit, ready to go down. Docked to another ship it does not jump: undock first.
7. [[J]] changes the autopilot: LAND, ORBIT, DOCK, then off. Holding any key of the helm takes the helm back.
8. Get up with sneak ([[Left Shift]]): the throttle closes, and the ship settles and stays parked.

{{table}} shows the HUD.

Table: The HUD

| Where | What it shows |
| --- | --- |
| Top | The heading |
| Middle | The pitch ladder, and the flight path marker in place of the crosshair |
| Left | Speed, `SPD M/S`, and the boost's bar, how far into the boost's speed the ship is, amber with `TURN SLOW` under it while it boosts |
| Right | Altitude, `ALT`, and climb, `VS` |
| Above | The reactor's power, `PWR`, and its deuterium, `D2` |
| Below | The nozzles' angle, `NOZZLES`, and `GEAR UP` or `GEAR DOWN`, amber when down |
| Bottom | The autopilot, `AP`: `LAND`, `ORBIT`, `DOCK`, the one engaged lit |
| Under the heading | The pulse jump: spooling, `PULSE` and the seconds left, with an amber ring filling round the middle; jumping, `PULSE` lit, `S TO EXIT`, `X6` after `D2`, and the nearest world bracketed with how far off and how long away; dropped out, `PULSE OFF` framed, and why |

LAND sets the ship down on the nearest pad you may use within 512 blocks, or, on wheels, a clear runway; its diamond marks the spot. ORBIT opens the throttle and climbs at 55 degrees, boosting where it can; in space it levels the ship out on the plane of the low orbits, then lets go. DOCK, in space, brings its docking collar to the nearest ship's within 200 blocks that would let you aboard, at least as a passenger, its cross on the other collar. Once they touch in line, the two are made one; [[J]] lets the docked ship go.

The reactor's deuterium lasts four hours aloft, and burns six times as fast in a pulse jump. With none left the ship can neither boost nor jump; a dock fills it again.

```card
title: Landing on autopilot 1/2
[ ] Target: a free pad, or a runway on wheels
[ ] Range: within 512 blocks
[ ] Autopilot: J till LAND lights
```

```card
title: Landing on autopilot 2/2
[ ] Hands off: no key of the helm held
[ ] Touchdown: down, stopped, let go
```

```card
title: Landing by hand 1/2
[ ] Speed: throttle back, under 10 m/s
[ ] Hover: nozzles down, GEAR DOWN
[ ] Descent: C, straight down
```

```card
title: Landing by hand 2/2
[ ] On feet: C under 30 m, it sets down
[ ] On wheels: throttle shut, roll to a stop
[ ] Parked: get up from the helm
```

## What can go wrong

> [!PROBLEM] [[J]] skips LAND.
> No free pad you may use is within 512 blocks, and no runway is clear.

> [!PROBLEM] [[Left Control]] does nothing.
> The ship is too near the land, or its reactor has no deuterium left.

> [!CAUTION]
> The air engines breathe air. Where it is too thin, they cannot hold the ship up: its thrusters, which need none, hold what they can, and past them it sinks.

> [!WARNING]
> Come down slowly. Faster than 5 blocks a second, the blocks the ship meets the land with are holed, one more for every 5 blocks a second past that, and faster than 30 its crew are hurt too. Mend the holes in a dock.
