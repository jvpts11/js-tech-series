---
section: mod_integrations
order: 159
---
# Recipe viewers: JEI, EMI and REI

A recipe viewer is a screen that lists how things are made. JEI, EMI and REI are three of them, and each one is optional. REI shows everything JEI and EMI show of the series. With JEI or EMI installed, you can send a recipe from the viewer to the Pattern Studio, which writes the patterns for autocrafting ([](jsc:pattern_studio)).

In JEI, each recipe you can send has a transfer button, and in EMI a fill button. Pressing it moves the recipe's ingredients into the Pattern Studio. The Studio has two tabs for this, and the recipe goes to the one it fits.

## Where the recipe lands

Table: Where a recipe lands

| Recipe | Lands on | What you see |
| --- | --- | --- |
| A crafting recipe | The Bench tab | Its ingredients fill the grid in the viewer's order. |
| Any other recipe | The Machine tab | One data cell for each input and each output. |

The Bench tab has a grid of nine cells, three by three. The ingredients fill it row by row, in the order the viewer shows them. Any ingredient beyond the ninth is left out.

The Machine tab takes the other recipes, such as the ones of J's Industrial machines. Each input and output becomes a data cell there: an item with its count, or a fluid in millibuckets (mB).

> [!DEFINE] Recipe viewer
> A screen in a mod that lists recipes: which ingredients make which result.

> [!DEFINE] Transfer button
> The button of a recipe viewer that sends a recipe's ingredients to the Pattern Studio.

> [!DEFINE] Ingredient list
> The side panel of a recipe viewer that lists the items you can use as ingredients.

> [!DEFINE] Millibucket (mB)
> The unit of volume for fluids on the network: one thousandth of a bucket.

## Before a transfer works

The Pattern Studio must be the front window of its desktop, or the transfer button refuses and the viewer shows an error.

You can also drag an item from the ingredient list of JEI or EMI onto a cell of the Studio. The cell takes that item, as if you had clicked it with the item on your cursor.

## EMI, REI and Industrial

EMI and REI list the same recipes and can show one of their categories. EMI does all JEI does: it fills the Pattern Studio, takes a drag onto its cells, lists each class of a chip and each installer apart, and says on an installer's page who sells it and where it is found. A recipe does not move from REI into the Pattern Studio, so use JEI or EMI when you want a transfer.

When J's Industrial is installed, its macerating and compressing recipes also appear in JEI, EMI and REI, each in its own category.

## What the viewers show

JEI, EMI and REI draw the machines of the series the same way.

- A machine with a face of its own, as every chain machine of J's Computers has, shows each recipe on that face at work: its loop playing, its RUN lamp lit and its screen saying how long the recipe takes. The recipe's items sit in the face's ports, and its liquids and gases in the face's sight glasses, each saying on its tooltip how much the recipe takes or makes.
- A multiblock that can be shown before it is built has a page of its own, with a preview of it and its materials. Look up a block's uses and you find the multiblocks built of it.
- A wafer's steps have a page each: Lithography, Plasma Etching, Ion Implantation, Deposition and Packaging. Each page shows the step running on its machine's own face. Press U on a wafer in process to see the steps it goes through.
- The Air Separation Unit has its page too, on its face.
- Click the progress arrow on a machine's screen and the viewer opens on the recipes that machine works. The arrow's tooltip says "Show recipes".

## Putting a recipe into a machine

With a machine's screen open, the recipes of that kind of machine have a button that moves a recipe into the machine: the plus in JEI and in REI, the fill button in EMI. It moves one set of the inputs, or a stack's worth when you ask the viewer for more. The inputs appear on the machine's Main tab.

The button is greyed out, and says why, when the machine does not work that kind of recipe, when the machine has too few input slots for the recipe, or when you do not have everything the recipe takes.

## If something goes wrong

> [!PROBLEM] The transfer button shows "Open the Pattern Studio to transfer recipes".
> Open the Studio on the desktop, bring it to the front, and press the button again.

> [!PROBLEM] The recipe lands on the wrong cells.
> The Bench tab fills the grid in the viewer's order. Rearrange the cells in the Bench tab.

> [!PROBLEM] The Machine tab says "The machine draft needs an input and an output."
> A recipe with no items or fluids that could be mapped leaves the draft incomplete. Add the missing input or output in the Machine tab.

> [!PROBLEM] The Studio says "Not a machine recipe: <name>".
> Only recipes that machines make fit the Machine tab. Choose a recipe that a machine makes.

> [!SEE] jsc:pattern_studio, jsc:pattern_encoders
