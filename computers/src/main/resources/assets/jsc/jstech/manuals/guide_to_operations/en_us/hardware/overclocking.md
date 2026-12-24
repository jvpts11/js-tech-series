---
section: hardware
order: 27
icon: jsc:nitrogen_pot
covers: [jsc:nitrogen_pot, jsc:nitrogen_dewar]
---
# Overclocking

A processor is sold at a clock it always holds. Most of them hold more. Overclocking is running one faster than its maker set it: the computer does more, makes more heat, and crashes if you ask too much of it.

> [!DEFINE] Overclocking
> Running a processor at a faster clock than it was sold at.

You do it in the firmware of a computer you built yourself, on its tuning page: press [[DEL]] while the computer starts, and look for Frequency Setup, Frequency / Voltage Control, Ai Tweaker, OC Explorer or Tune, by the era of the board ([](jsc:setup_utility)). A house's own machines, such as the Sun workstations and the Quinces, keep the settings they came with. You need no part for it but a good cooler: the more heat the computer takes away, the further you get ([](jsc:cooling)).

```drawing jsc:firmware 97 An Advanced board's OC Explorer.
{"look":"advanced","page":"tuning"}
```

You change two things:

- **The clock.** A faster clock does more work and makes more heat.
- **The voltage.** More voltage lets the processor hold a faster clock, but the heat grows much faster than the clock does. Add a little at a time.

Nothing changes until you save. Saving starts the computer over at the new settings.

## A first overclock

1. Raise the clock by a few steps, and save.
2. Work the computer for a while, and read its temperature.
3. If it neither crashes nor slows down from heat, go up again.
4. When it crashes, take the clock down a step, or add 25 mV if the temperature leaves room.

## What a clock holds

{{table}} shows how much faster than its own clock a processor holds at 60 °C, with no extra voltage.

Table: What a processor holds over its own clock

| Era of the processor | Holds |
| --- | --- |
| Vintage | 20% |
| Legacy | 12% |
| Transition and Standard | 18% |
| Advanced | 8% |
| Exa | 5% |

Every 100 mV over its own voltage holds another 7.5%. Every 10 °C colder holds another 1.4%, and every 10 °C hotter holds as much less. The cheapest processors, such as the Celer, hold another 15%: they are the same chip as the dear ones, sold slow.

From the Standard on, Integra locks most of its processors. Only the ones whose number ends in a K or an X are open, and the Pentix G3258 with them; a locked one goes 5% over its own at most. Velocion locks none.

If you go past what the processor holds, one of two things happens. A little past it, the computer starts and its system crashes sooner or later. Far past it, more than 8%, the computer does not start at all: it goes dark, and the board puts the processor back at its own settings.

> [!TIP]
> The board can do it for you. The Standard's Faster button, the Advanced's Game Boost and the Exa's "Find the best for me" choose the fastest clock that holds with a little to spare. Save to run at it.

The Advanced board also keeps one set of settings for another day: "Keep as Profile 1" stores what is on the page, and the Profile line brings it back.

## Liquid nitrogen

The last few hundred megahertz need more cold than any fan gives. A Nitrogen Pot goes over the processor, in the place of its cooler, in a case of the Transition or later, and holds 1,000 mB of liquid nitrogen. While it holds any, the processor sits far under zero.

1. Fill a Nitrogen Dewar at an Air Separation Unit that has made nitrogen: use the Dewar on it ([](jsc:chemistry_machines)). It carries 8,000 mB.
2. Turn the computer off and fit the pot over the processor, on the COOLING face of the assembly window.
3. Take the side off the computer.
4. Use the Dewar on the computer to pour. Pour again before the pot runs dry.
5. Start the computer, open the Setup, and push the clock.

The pot boils off as it works, faster the more watts the computer's parts draw. A full one lasts about seven minutes in a computer of 300 W and about four in one of 600 W, so keep the Dewar at hand. Dry, it is only a copper cup, and the clock that held a moment ago does not hold any more.

```recipes
type: jsc:transition_electronics
making: jsc:nitrogen_pot
```

```recipes
type: jsc:transition_electronics
making: jsc:nitrogen_dewar
```

## If something goes wrong

> [!PROBLEM] The system crashes now and then since you changed the clock.
> The clock is a little past what the processor holds. Take it down a step, add 25 mV, or cool it better.

> [!PROBLEM] The computer went dark, and the clock is back at its own.
> The settings were far past what the processor holds. The board put them back. Try a slower clock.

> [!PROBLEM] The clock went up, but the computer is slower.
> It throttles: the new clock makes more heat than the computer takes away. Cool it better, or take voltage off ([](jsc:cooling)).

> [!PROBLEM] The clock stops at 5% over.
> The processor is locked. Look for one whose number ends in a K or an X ([](jsc:processors)).

> [!PROBLEM] The Dewar does not pour.
> The computer's side is on, there is no Nitrogen Pot over its processor, the pot is full, or the Dewar is empty. The line over your hotbar says which.

> [!SEE] jsc:cooling, jsc:setup_utility, jsc:processors
