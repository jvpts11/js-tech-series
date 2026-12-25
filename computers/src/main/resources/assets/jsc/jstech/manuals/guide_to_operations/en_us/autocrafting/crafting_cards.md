---
section: autocrafting
order: 141
icon: jsc:crafting_card_pcie3
covers_family: jsc:crafting_cards
---
# Crafting Cards

The Crafting Card is the part that lets a Crafting Computer craft. It goes in an expansion slot, as a graphics card does, and without one the computer does not craft at all ([](jsc:crafting_computers)).

To put a card in, right-click the Crafting Computer, which opens its assembly screen, and place the card in a free expansion slot ([](jsc:assembly_screen)). Keep an eye on the power supply: each card draws some of it, and the table of the expansion cards shows how much ([](jsc:expansion_cards)).

The card decides how large your automation can grow. Two things depend on it: how many Crafting Interfaces the computer drives ([](jsc:crafting_interfaces)), and how many crafting table recipes it keeps, which the game calls bench recipes. Those recipes are written on the card itself, so a card you move to another computer takes them along. The recipes of your machines are not on the card: they stay in the Crafting Interfaces.

> [!DEFINE] ROM
> The memory of a Crafting Card where its bench recipes are kept. It is part of the card, so the recipes move with it.

Table: What one card gives, by era

| Era | Interfaces it drives | Recipes its ROM keeps |
| --- | --- | --- |
| Vintage | 2 | 2 |
| Legacy | 4 | 4 |
| Transition | 5 | 5 |
| Standard | 6 | 6 |
| Advanced | 8 | 8 |

The two numbers are the same in every era, but they are two separate limits: a card whose ROM is full still drives all its interfaces.

If one card is not enough, put in another. The cards of a computer add up, both the interfaces and the recipes. A computer that is switched off drives no interface.

## Speed and threads

A card also decides how fast the computer crafts. Its throughput is a share of the capacity of the processor (CPU), so a faster processor makes the same card faster, and the shares of several cards add up.

What that speed is worth depends on what you make. A part of a newer era is more work: {{table}} says how much one item of its recipe weighs. A computer with a card in every slot makes the parts of its own era at about the same pace whatever the era, and the parts of older eras almost at once. A thing with no era of its own weighs as the newest part in its recipe, and planks and sticks weigh the least. The assembly screen says how many items a second your computer handles of its own era's parts: rest the mouse on its line "CRAFT".

Table: What one item of a recipe weighs

| The part made is of the | An item weighs |
| --- | --- |
| Vintage | 1 |
| Legacy | 12 |
| Transition | 250 |
| Standard | 1,000 |
| Advanced | 5,000 |
| Exa | 25,000 |

Driving a machine is work too, of the same weight. So a computer with many machines, or with many crafts, shares its speed evenly among all of them: when they wait on it, give it more cards, or build more Crafting Computers.

The threads of a card are how many stages of one craft the computer works at the same time, and they add up too.

> [!DEFINE] Stage
> One step of a craft: a bench pattern or a machine pattern, run as many times as the craft needs it.

Table: The Crafting Cards

| Card | Era | Throughput | Threads |
| --- | --- | --- | --- |
| Forge Logic Crafting Card ISA | Vintage | 0.02x CPU | 1 |
| Forge Logic Crafting Card PCI | Legacy | 0.03x CPU | 2 |
| Forge Logic Crafting Card | Transition | 0.05x CPU | 2 |
| Forge Logic Crafting Card T3 | Transition | 0.10x CPU | 4 |
| Forge Logic Crafting Card PCI-e 3.0 | Standard | 0.15x CPU | 6 |
| Forge Logic Crafting Card T4 | Advanced | 0.20x CPU | 8 |

A card goes in a slot of its own bus: ISA in ISA, PCI Express in any PCI Express slot, and an older slot does not slow it. The PCI card also goes in an AGP or a PCI Express board, because the Legacy boards are of those two kinds. The Exa has no Crafting Card of its own, so an Exa Crafting Computer takes the Advanced one.

Hover over a card to read its tooltip. Each line of the tooltip tells you one thing.

{{table}} shows the tooltip of a card.

```table
{"caption": "The tooltip of a card", "heads": ["Line of the tooltip", "What it tells you"], "rows": [[{"words": "Crafting accelerator (FPGA)"}, {"words": "The kind of card: a crafting accelerator, built on a field-programmable gate array (FPGA)."}], [{"words": "Threads  -  N threads"}, {"words": "How many stages the card runs at once."}], [{"words": "Throughput  -  Nx CPU"}, {"words": "The card's speed as a multiple of the computer's processor (CPU) capacity."}], [{"words": "Drives N Crafting Interfaces"}, {"words": "How many interfaces the card drives."}], [{"words": "ROM  -  N of M bench recipes"}, {"words": "How many bench recipes the card keeps, out of how many it can keep."}], [{"words": "Recipe lines, then \"and N more\""}, {"words": "The names of up to 8 bench recipes, then how many are left out."}], [{"words": "The last line, as in T3  -  110 W  -  PCI-e 3.0"}, {"words": "The card's tier, what it draws from the power supply, and the slot it takes."}]]}
```

## Putting recipes on a card

You load a bench recipe with the Load button of the Pattern Studio, or in the Crafting Manager ([](jsc:pattern_studio), [](jsc:crafting_manager)). It goes into the first card with room, counting from the first slot, unless you choose the card in the Crafting Manager. A recipe the computer already keeps is not loaded twice.

## How to make it

The bench of each era assembles its own cards, and those of the eras before it ([](jsc:electronics_workbench)). Here is the recipe of each card, oldest first.

```recipes
type: jsc:vintage_electronics
making: jsc:crafting_card_isa
```

```recipes
type: jsc:legacy_electronics
making: jsc:crafting_card_pci
```

```recipes
type: jsc:transition_electronics
making: jsc:crafting_card_t2
```

```recipes
type: jsc:transition_electronics
making: jsc:crafting_card_t3
```

```recipes
type: jsc:standard_electronics
making: jsc:crafting_card_pcie3
```

```recipes
type: jsc:advanced_electronics
making: jsc:crafting_card_t4
```

## If something goes wrong

> [!PROBLEM] The Crafting Computer crafts nothing.
> It has no Crafting Card, or it is off. Give it a card and switch it on.

> [!PROBLEM] A bench recipe is not on the computer any more.
> The card that kept it went to another computer with the recipe. Take the card back, or load the recipe again.

> [!PROBLEM] The screen says "Only a Crafting Computer loads recipes".
> You pressed Load in the Pattern Studio of another kind of computer. Save the pattern or burn it onto a medium, and load it at the Crafting Computer.

> [!PROBLEM] The screen says "A Crafting Card is required".
> Put a card in the Crafting Computer first.

> [!PROBLEM] The screen says "Not loaded: a card keeps it already, or every card's ROM is full".
> A card keeps the recipe already, so nothing is needed. If every ROM is full, add a card, or remove a recipe in the Crafting Manager.

> [!SEE] jsc:crafting_computers, jsc:crafting_manager, jsc:crafting_interfaces
