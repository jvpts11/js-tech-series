---
section: examples_intro
order: 501
---
# Running the examples

Every example in this chapter is a whole program in Sigma#, the full language. Each one shows a part of the library at work, in a single file you can type in, build and run on a computer of the mod. They are made to be read and taken apart: each goes through most of what its subject has, and a table under it says what each line does. Take the lines you need into a program of your own.

An example starts with using lines, which bring the library's names into the file. Its class has a method called Main, and the program starts there. The two examples with windows are scripts instead, which start at OnInit and stay up, since a window goes when its program ends ([](jsc:sigma_entry_points)).

You need a computer with the Σ# Compiler and the Sigma Runtime ([](jsc:sigma_installing)), so a Legacy computer or a newer one, and an editor to type the program in ([](jsc:sigma_editors)).

## Building and running an example

1. Save the program as a file that ends in .sgs, such as Values.sgs.
2. Type sgsc Values.sgs at the prompt and press [[Enter]].
3. Read the answer. When it says wrote Values.asm, the program is built.
4. Type sigma run Values.asm and press [[Enter]] to start the program.

The compiler writes the built program beside the source file, with the ending .asm. After a good build it tells you what to type to run it. The compiler is explained in [](jsc:sigma_compile). Start with Values or Steps, which need nothing but the computer:

```session
{"lines": [{"prompt": "player@pc:~$ ", "text": "sgsc Values.sgs", "typed": true}, {"text": "Σ# Compiler 3.0"}, {"text": "sgsc: wrote Values.asm"}, {"text": "run it with: sigma run Values.asm"}, {"prompt": "player@pc:~$ ", "text": "sigma run Values.asm", "typed": true}, {"text": "19"}, {"text": "121"}], "look": "jsc:guide/terminal/bash", "title": "Ubuntu"}
```

The rest of its lines follow, and the page of each example says what it prints. The examples join their values with +, with nothing between them, so "19" is the number 1 and the number 9. In a program of your own, put words between them, as in "iron: " + total.

{{table}} says what each example needs beside the computer. Most look for a thing by its name, and skip it when it is not there, so give your own things those names, or change the names in the program.

Table: The examples

| Example | Source file | Version needed | What it needs beside the computer |
| --- | --- | --- | --- |
| [Values](jsc:sigma_example_values) | `Values.sgs` | 1 | Nothing. |
| [Steps](jsc:sigma_example_steps) | `Steps.sgs` | 1 | Nothing. |
| [Old names](jsc:sigma_example_old_names) | `OldNames.sgs` | 2 | Nothing: it asks you for a few numbers. |
| [Programs](jsc:sigma_example_programs) | `Programs.sgs` | 1 | Another built program, called tool.asm, on drive C:. |
| [Machine](jsc:sigma_example_machine) | `Machine.sgs` | 1 | Nothing. |
| [Windows](jsc:sigma_example_windows) | `Ui.sgs` | 1 | A desktop. |
| [Widgets](jsc:sigma_example_widgets) | `Widgets.sgs` | 2 | A desktop. |
| [Network](jsc:sigma_example_network) | `Network.sgs` | 1 | A network with a running Mainframe. |
| [Buses](jsc:sigma_example_buses) | `Buses.sgs` | 2 | A network, and buses with those names. |
| [Crafting](jsc:sigma_example_crafting) | `Crafting.sgs` | 2 | A network, and crafting parts with those names. |
| [Redstone](jsc:sigma_example_redstone) | `Redstone.sgs` | 2 | A Redstone Interface linked to the computer. |
| [Sound](jsc:sigma_example_sound) | `Sound.sgs` | 2 | A linked monitor, and music on the disk. |
| [Gateway](jsc:sigma_example_gateway) | `Gateway.sgs` | 1 | ComputerCraft, and a Network Gateway linked to the computer. |

The version decides which names a program may use: one that uses a name from version 2 needs a compiler of version 2 or later. The compiler you install today knows version 3, so all of them build.

## The options of the compiler

Table: Options of sgsc

| Option | What it does |
| --- | --- |
| `-o <out.asm>` | Names the built file, in place of the source's name with .asm. |
| `--arch <isa>` | Chooses the instruction set. Without it, x86 is used. |
| `--lang <version>` | Chooses the language version the program is held to, from 1 to 3. |
| `--debug` | Builds for the debugger, so you can run the example a line at a time ([](jsc:sigma_debugging)). |

> [!DEFINE] Language version
> A numbered stage of Sigma#. A later stage adds names, and a program that uses one of them needs that stage.

## If something goes wrong

> [!PROBLEM] The compiler prints an error and says nothing was written.
> Fix the first error it prints, then build the file again. A file with an error gets no .asm file. The likeliest one is a typing mistake: a semicolon, a quote or a bracket left out.

> [!PROBLEM] The message reads "'abc' is not a version of Σ#; there are 1 to 3", because the text after --lang is not a version.
> Type 1, 2 or 3 after --lang.

> [!PROBLEM] The compiler refuses a name that the chosen version does not have, with code S3057.
> Build with the version the name needs, or take the name out of the program.

> [!PROBLEM] The compiler says a name is in a namespace and asks for a using line, with code S3040.
> Add the using line it asks for above the namespace line, then build again.

> [!PROBLEM] The program builds, and stops with a message as it runs.
> It looked for something your computer or your network does not have. Find the message in [](jsc:sigma_runtime_stops), and what the example needs on its own page.

> [!SEE] jsc:sigma_compile, jsc:sigma_run, jsc:sigma_errors
