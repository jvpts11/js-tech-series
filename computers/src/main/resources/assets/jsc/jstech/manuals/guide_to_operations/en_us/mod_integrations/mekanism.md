---
section: mod_integrations
order: 160
---
# Mekanism

Mekanism is a mod with its own machines and its own chemicals: gases and other substances that its machines handle. When Mekanism is installed, J's Computers reads those chemicals and handles them as data, the way it handles fluids. There is nothing to turn on, and nothing changes if you play without Mekanism.

> [!DEFINE] Chemical (Mekanism)
> A gas or similar substance that Mekanism handles like a fluid.

A chemical moves through the network and sits on disks, counted in millibuckets (mB), the same unit as a fluid. So you store a chemical the way you store a fluid ([](jsc:fluids)): point an Import Bus at a chemical tank and the network takes what is in it, or point an External Storage Bus at it and the network uses the tank as storage.

## In autocrafting

J's Computers adds no Mekanism recipe and no Mekanism machine of its own. Autocrafting works with any machine that offers the usual item, fluid, energy and chemical access, from any mod, so it works with Mekanism's ([](jsc:how_autocrafting_works)). Write the recipe in the Machine tab of the Pattern Studio, or send it there from JEI or EMI, and a chemical goes in as one of its inputs or outputs ([](jsc:pattern_studio)).

## Outside the network

Chemicals also cross an ME Computational Interface or a Refined Computational Interface, but only when both sides keep them: AE2 needs Applied Mekanistics, and Refined Storage needs its Mekanism integration ([](jsc:ae2_and_refined_storage)).

The gases of J's Core and Mekanism's also meet: the Core's gas lines fill and empty Mekanism's tanks. Of Mekanism's four kinds of chemical, only its gases travel on the Core's gas lines; its slurries, infusions and pigments do not ([](jscore:mekanism_and_gas_lines)).

A ComputerCraft program that works through a Network Gateway names a chemical by its registry id, with chemical/ before it. The buffer of a Network Gateway takes items only, so a chemical pulled through a Gateway moves nothing into its buffer ([](jsc:computercraft_peripheral)).

{{table}} shows the names a ComputerCraft program uses.

Table: Chemical names in a ComputerCraft program

| Name | What it names |
| --- | --- |
| `chemical/mekanism:oxygen` | The oxygen chemical of Mekanism. |
| `chemical/<registry id>` | Any other chemical, by its registry id, from the mod that adds it. |

## If something goes wrong

> [!PROBLEM] A ComputerCraft program gets "unknown chemical:" followed by a name.
> The name is not a chemical the game knows. Check that Mekanism is installed, and that the name is chemical/ followed by the chemical's registry id.

> [!PROBLEM] A chemical does not move.
> Check that Mekanism is installed, and that the network has room for it: a chemical takes room on the disks as a fluid does. What the network stored stays there if you take Mekanism out, but nothing can use it until the mod is back.

> [!SEE] jsc:items_as_data, jsc:how_autocrafting_works
