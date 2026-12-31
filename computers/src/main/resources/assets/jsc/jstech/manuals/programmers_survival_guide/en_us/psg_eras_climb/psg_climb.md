---
section: psg_eras_climb
order: 1
icon: jsc:legacy_electronics_workbench
---
# One era up

Your Vintage bench makes the parts of the Vintage and no others. To make a newer computer you climb to the next era, and then to the one after it. Every step of that climb is the same five moves, so once you have done them for the Legacy you know the road to the Exa.

## Why you cannot skip an era

The next era's bench is made at the bench you have, but it takes a controller chip of its own era. Only that era's Lithography Station makes that chip, and from the Legacy on a station works only linked to a computer of the era before. So each era needs three things from the one below it: its bench, its light and its computer.

> [!DEFINE] The light
> The lamp or the laser a Lithography Station draws with. Each era's draws finer lines than the last, which is what makes its chips newer.

## The five moves

1. **The station.** At the bench you have, make the light of the next station, and build the station round it ([](jsc:building_chain_machines)).
2. **The computer.** Lay a peripheral cable from the station's Peripheral Port to a computer of the era you are in, with Midsoft Lithography installed on it ([](jsc:psg_litho)).
3. **The drawings.** With that program, write the next era's Controller Mask on a Mask Blank, and print its phototool on a Blank Film.
4. **The chip and the board.** Take a wafer through the station and the chip factory for the controller chips ([](jsc:psg_silicon)), and etch a board through the phototool.
5. **The bench.** The controller chip, the etched board and your old bench make the next era's Electronics Workbench.

From there you make its computers. Their memory and processors have masks of their own, and their sockets, slots and bezels have moulds of their own, all from the same program.

## The whole climb

{{table}} shows what each step up takes. The computer has to be switched on, with that much memory free.

Table: What each step up takes

| To reach | The light, and the bench that makes it | The computer linked | Its memory |
| --- | --- | --- | --- |
| Legacy | KrF Laser, at the Vintage bench | a Vintage one | 2 MB |
| Transition | ArF Laser, at the Legacy bench | a Legacy one | 32 MB |
| Standard | the ArF station you have | a Transition one | 256 MB |
| Advanced | EUV Source, at the Standard bench | a Standard one | 2,048 MB |
| Exa | EUV Source, with High-NA Optics | an Advanced one | 16,384 MB |

## Good to know

- A new bench also makes the parts of every era before it, so you lose nothing when it takes your old bench in.
- Keep your old stations. Each one exposes only the wafers of its own era, and newer parts still ask for older chips now and then.
- The computer may be newer than the table asks. One you find in an abandoned building or buy from a villager can serve for several steps, and one two eras newer works twice as fast ([](jsc:psg_shortcuts)).
- Every station draws more energy than the last: 9,000 W in the Legacy and 120,000 W in the Exa. One Insulated Copper Cable carries 10,000 W, so from the Transition on bring several lines ([](jsc:psg_power)).

## If something goes wrong

> [!PROBLEM] The next bench asks for a chip that none of my machines makes.
> It is the controller chip of its own era. Build that era's station first, with the bench you have.

> [!PROBLEM] The new station stands whole and exposes nothing.
> Look at its computer first: switched on, of the era in the table or a later one, linked to the Peripheral Port, with the memory free. Then look at what the station holds ([](jsc:lithography_stations)).

> [!SEE] jsc:psg_litho, jsc:psg_era_legacy, jsc:electronics_workbench
