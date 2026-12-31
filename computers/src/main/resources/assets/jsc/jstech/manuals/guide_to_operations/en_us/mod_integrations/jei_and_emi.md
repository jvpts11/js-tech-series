---
section: mod_integrations
order: 159
---
# Recipe viewers: JEI, EMI and REI

A recipe viewer is a mod with a screen that lists how things are made. JEI, EMI and REI are three of them, and each one is optional: install the one you like, and every recipe of the series is in it. They also save you work. With JEI or EMI, a recipe goes from the viewer into the Pattern Studio at a click, and there it becomes a pattern for autocrafting ([](jsc:pattern_studio)).

> [!DEFINE] Recipe viewer
> A screen in a mod that lists recipes: which ingredients make which result.

> [!DEFINE] Transfer button
> The button of a recipe viewer that sends a recipe's ingredients to the Pattern Studio.

> [!DEFINE] Ingredient list
> The side panel of a recipe viewer that lists the items you can use as ingredients.

> [!DEFINE] Millibucket (mB)
> The unit of volume for fluids on the network: one thousandth of a bucket.

## Sending a recipe to the Pattern Studio

1. On the desktop of your computer, open the Pattern Studio, and leave it as the front window.
2. Look up the recipe in the viewer.
3. Press its transfer button, the plus, in JEI, or its fill button in EMI. The Studio turns to the tab the recipe fits, with the recipe in it.
4. Check the draft, and load it or save it.

Point at the button before you press it, and the ingredients your network can already craft are marked green.

Table: Where a recipe lands

| Recipe | Lands on | What you see |
| --- | --- | --- |
| A crafting recipe | The Bench tab | Its ingredients fill the grid in the viewer's order. |
| Any other recipe | The Machine tab | One data cell for each input and each output. |

The Bench tab has a grid of nine cells, three by three. The ingredients fill it row by row, in the order the viewer shows them. Any ingredient beyond the ninth is left out. Where the recipe takes any item of a kind, such as any planks, the cell takes them too.

The Machine tab takes the other recipes, whatever mod their machine is from. Each input and output becomes a data cell there: an item with its count, or a fluid in millibuckets (mB). A byproduct keeps its chance.

You can also drag an item from the ingredient list of JEI or EMI onto a cell of the Studio. The cell takes that item, as if you had clicked it with the item on your cursor.

The viewer's keys also work on what the computer's windows show. Point at an item in the Network window or in the Craft Planner, and press the key for its recipes or for its uses.

With a plan of Visual Paradox in front instead of the Studio, the same button adds the recipe to the plan as a step ([](jsc:production_plans)).

## Which viewer does what

JEI and EMI do the same things: they fill the Pattern Studio, take a drag onto its cells, list each class of a chip and each installer apart, and say on an installer's page who sells it and where it is found. REI shows the same recipes, but a recipe does not move from it into the Pattern Studio, so use JEI or EMI when you want a transfer.

When J's Industrial is installed, its macerating and compressing recipes also appear in JEI, EMI and REI, each in its own category.

## What the viewers show

JEI, EMI and REI draw the machines of the series the same way.

- A machine with a face of its own, as every chain machine of J's Computers has, shows each recipe on that face at work: its loop playing, its RUN lamp lit and its screen saying how long the recipe takes. The recipe's items sit in the face's ports, and its liquids and gases in the face's sight glasses, each saying on its tooltip how much the recipe takes or makes.
- A multiblock that can be shown before it is built has a page of its own, with a preview of it and its materials. Look up a block's uses and you find the multiblocks built of it.
- A wafer's steps have a page each: Lithography, Plasma Etching, Ion Implantation, Deposition and Packaging. Each page shows the step running on its machine's own face. Look up the uses of a wafer in process to see the steps it goes through.
- The Air Separation Unit has its page too, on its face.
- Click the progress arrow on a machine's screen and the viewer opens on the recipes that machine works.

## Putting a recipe into a machine

With a machine's screen open, the recipes of that kind of machine have a button that moves a recipe into the machine: the plus in JEI and in REI, the fill button in EMI. It moves one set of the inputs, or a stack's worth when you ask the viewer for more. The inputs appear on the machine's Main tab.

The button is greyed out, and says why, when the machine does not work that kind of recipe, when the machine has too few input slots for the recipe, or when you do not have everything the recipe takes.

## If something goes wrong

> [!PROBLEM] The transfer button shows "Open the Pattern Studio to transfer recipes".
> Open the Studio on the desktop, bring it to the front, and press the button again.

> [!PROBLEM] The recipe lands on the wrong cells.
> The Bench tab fills the grid in the viewer's order. Rearrange the cells in the Bench tab.

> [!PROBLEM] The Studio says "The machine draft needs an input and an output".
> A recipe whose items or fluids the Studio does not know leaves the draft incomplete. Add the missing input or output in the Machine tab.

> [!PROBLEM] A recipe of the series is not in the viewer.
> A viewer shows the recipes of the mods you have installed. Check that the mod it belongs to is there, and that no modpack took the recipe out.

> [!SEE] jsc:pattern_studio, jsc:pattern_encoders
