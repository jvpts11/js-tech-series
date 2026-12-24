---
section: flight
order: 1
icon: jsspace:flight_computer
covers: [jsspace:flight_computer]
---
# Flight Computer

## What it is

The computer built into every [capsule](jsspace:capsule) and into the cabin of every [lander](jsspace:lander): a flat display with keys along its top and down each side. It plans a flight, then flies it.

## What it is for

Getting from one world to another: the transfer, the landing, the way back, and where each spent stage goes.

## How to get it

It is a block of the capsule's kit, and of the lander's cabin, so a rocket built in [the hangar](jsspace:hangar) has one. It is also in the creative menu, J's Space tab.

## How to use it

Use it with an empty hand to open its screen, then click a key or the words beside it. The keys along the top open its pages; SYS and COMM open nothing yet, and LNCH opens only while the rocket stands on a launcher, where the computer opens on it.

Table: Its pages

| Page | Its keys |
| --- | --- |
| LNCH | The pad's count, the very one the [launch panel](jsspace:launch_panel) shows. Left: MSTR, the MASTER key; IGN, the IGNITION switch, its guard lifted with it; DLG, the deluge; CLMP, the clamps; HOLD. Right: COUNT starts the count or runs it on, RECYCLE takes a hold under T-10 back to T-10, SCRUB calls it off, and LAUNCH, lit from T-10, launches by T-6. |
| XFER | Left: the world to go to; WIN - and WIN +, the window to leave in, from now to the fourth ahead. Right: DV spends more delta-v for a shorter trip and TOF less; ASSIST swings past a world, spending less and taking longer; AERO brakes in the air on arrival instead of burning; EXEC sets the plan. |
| LAND | Click the map to mark a spot. Left: ZOOM +, ZOOM -, MARK, CLEAR. Right: HAZARD shows ground too steep to land on, GRID, and SET, which sets the landing at the mark. GUIDE is lit while a guidance platform guides the rocket. The grey is ground your team has not seen. |
| STG | Left: the stage. Right: ANY, ZONE, PLAT, PLAT + and RAD +, where it goes once spent. The top stage has nowhere to be set: the computer flies in it. |

1. On the ground, set where each spent stage goes on STG, the transfer on XFER with EXEC and the landing on LAND with SET. PLAN SET says the transfer is taken.
2. Launch from the [launch panel](jsspace:launch_panel), or from LNCH inside with no panel at all. The computer lets each burnt-out stage go, and past the top of the sky the rocket comes to rest in the world's low orbit, having spent the climb to it the hangar counts: 9,400 m/s from the Overworld, 1,700 from the Moon, 4,100 from Mars. A rocket short of it falls back.
3. When the window comes, it burns and sets out; between the Overworld and the Moon there is no window. The trip to the Moon takes about a minute and the one to Mars about eight, or less with DV. If everyone aboard sleeps, the cruise passes at once: sit in a crew seat and press [[Z]].
4. In the other world's orbit, it [comes down](jsspace:coming_down).
5. Landed, set a new plan with EXEC: it lifts off when its window comes, which between the Moon and the Overworld is at once.

{{table}} is what each leg of a journey costs.

Table: The price of a journey, in m/s of delta-v

| Leg | m/s |
| --- | --- |
| Low orbit of the Overworld to the Moon | 4,100 |
| Low orbit of the Overworld to Mars, in the window | 3,600 |
| Capture at Mars without AERO | 2,000 |
| Down to the Moon's ground | 1,700 |
| Down to Mars' ground, after the parachutes | 600 |
| Moon's orbit home | 900 |
| Capture at the Overworld without AERO | 3,100 |

> [!SEE] jsspace:landing_platform, jsspace:rocket_wreckage

## What can go wrong

> [!CAUTION]
> Choosing another world on XFER clears the plan, the mark and the landing.

> [!PROBLEM] XFER reads NO TRANSFER FROM HERE.
> It plans from a world's ground and from a world's orbit, and only to another world. Choose a world you are not at, or wait until the rocket is over one.

> [!PROBLEM] XFER reads NOT ENOUGH DV.
> The stages left cannot pay for the burn and the capture, so the rocket will not set out. Spend less with TOF, turn on AERO or ASSIST, or wait for a window rather than leaving now. A lander's own two stages are kept for its landing and its way home, and never count here.

> [!PROBLEM] LAND reads WIDE ORBIT, CAPTURE ON XFER FIRST.
> The rocket reached the world too short of delta-v to slow into its low orbit, and no landing begins from the wide one. On XFER, press CAPT, the first key on the left, then EXEC. With AERO on and a whole heat shield, the capture costs nothing.

> [!PROBLEM] STG reads NO ROCKET PLAN.
> The computer takes its rocket's plan when the rocket leaves its hangar on [the crawler](jsspace:crawler).

> [!PROBLEM] On the way, the hull is holed or a part burns through.
> Micrometeoroids, failures and solar storms come now and then unless the server turns them off. Use a Suit Patch on a hole before the air runs out, put a lost block back in its place, and in a storm keep behind the tanks and the cargo.
