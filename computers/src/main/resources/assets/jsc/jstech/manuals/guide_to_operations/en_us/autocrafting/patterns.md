---
section: autocrafting
order: 142
---
# Patterns

A pattern is a recipe written down for the network, so that it can make the thing without you. There are three kinds, each for a different job, and you write each one in its own tab of the Pattern Studio ([](jsc:pattern_studio)).

A pattern works once it is loaded. A bench pattern goes into the ROM of a Crafting Card ([](jsc:crafting_cards)), and a machine or a multi-stage pattern goes into a Crafting Interface ([](jsc:crafting_interfaces)). Until then it is only a file, with .craft at the end of its name, on a disk or on a medium.

## Bench patterns

A bench pattern is a 3x3 grid of nine cells and a result. The grid must make something at a crafting table of the game, and a cell that the recipe leaves empty stays empty. You can give the pattern a name of up to 64 characters and a note of up to 256 characters, or leave both out: an unnamed pattern goes by the name of its result.

A cell can accept an item tag, such as any kind of planks, instead of one exact item. When a craft is planned, the network uses the item of that tag it holds the most of, and with none in stock it falls back on the item you drew. In the Pattern Studio you right-click the cell to choose the tag, as the hint "Right-click a cell: the tag it accepts" says.

A bench pattern holds items only. You put fluids and chemicals into machine patterns.

## Machine patterns

A machine pattern says what goes into a machine and what comes out. You write its inputs and its outputs, and each one has an amount per run: an input of 1 means one of that item each time the machine runs. It does not name a machine: it runs wherever a Crafting Interface that holds it stands.

{{table}} shows the parts of a machine pattern.

Table: Parts of a machine pattern

| Part | What it holds |
| --- | --- |
| Input | An item, a fluid or a chemical, with the amount it takes per run (at least 1). |
| Output | An item, a fluid or a chemical, with the amount it gives per run and a chance in percent. The first output is what the pattern is for. |
| Timeout | How long the craft waits while nothing moves on the interface, in ticks (the default is 200, which is 10 seconds). |

The chance of an output is between 1 and 100 percent. An output of 100 always comes out. A smaller chance makes a byproduct that may or may not come out. The network counts a byproduct at its expected amount when it plans the craft, but a byproduct never blocks a craft: the real amount is counted when the machine runs.

Anything else that comes out of the machine is an unexpected output. It goes to the network, and it never fails a craft.

An input can be marked as estimated when its amount came from a meter that measures per tick, and not from the author of the pattern. The Pattern Studio then shows "per run (estimated)" after the amount, and the recipe still runs. Check the amount against what the machine really takes, and type the right one.

An input can also last several runs. A recipe's tool, such as a Lithography Station's mask, is one: a pattern made from the recipe keeps it in the machine for every run. Shift-click any input and set "One lasts this many runs": at 8 the cell shows "/8" in its top left corner, as an output shows its chance. Such an input is kept in the machine. While a job runs, the Crafting Interface puts more in only when the machine holds less than the amount, so one you put in by hand is used too. When the network plans a craft, it counts one for every eight runs over all the steps that use it.

> [!DEFINE] Kept input
> An input of a machine pattern that lasts several runs: the interface keeps it in the machine and tops it up when the machine runs out.

## Multi-stage patterns

A multi-stage pattern is a pipeline: an ordered list of stages, and each stage is exactly one bench pattern or one machine pattern. Stage 1 takes its inputs from the network. Each later stage takes the output of the stage before it, and it starts only when that stage has made its result.

> [!DEFINE] Pipeline
> A multi-stage pattern: an ordered list of stages that the network runs in turn.

You do not need one for most things: with a pattern for each step, the network already works out a chain of recipes on its own. A pipeline is for a line you want run in one fixed order. Its stages need no loading of their own, as the pipeline carries their recipes. Load it into the interface of the machine that its machine stages run on: that interface takes all of them, so they must all be for that machine. When the steps need different machines, write a pattern for each machine instead, and let the network chain them.

Fluids work only inside machine stages. A pipeline cannot hold another pipeline, and it holds up to 16 stages.

The network works out how much each stage must make, starting from the last stage and going back. For example, a stage that makes one iron block needs nine ingots from the stage before it, and a stage that makes one ingot needs nine nuggets from the stage before it.

## Ordering by a pattern's name

A pattern's name is also a way to order it. `CRAFT n PATTERN 'name'` in IQL orders what the network's pattern of that name makes, which is how you ask for one kind of an item when its id names several. The name matches whatever its case. It is refused when no pattern has that name, or when patterns of that name make different things ([](jsc:iql_craft)).

## If something goes wrong

> [!PROBLEM] The pipeline has no stages.
> Add a bench or a machine pattern as a stage.

> [!PROBLEM] The screen says "A pipeline cannot hold another pipeline".
> Put the stages of the inner pipeline in directly, one bench or machine pattern each.

> [!PROBLEM] The screen says "A pipeline holds at most 16 stages".
> Remove a stage before you add one, or split the work into two patterns.

> [!SEE] jsc:pattern_studio, jsc:pattern_encoders, jsc:crafting_interfaces, jsc:fluids, jsc:when_a_craft_goes_wrong
