---
section: drawing_diagrams
order: 700
---
# Visual Paradox

Visual Paradox is a program for drawing diagrams: a factory, a database, a network, a server room, jobs, or the classes of a program. It is more than paper, because it compares a drawing with what your network has and can send it there to work.

> [!DEFINE] Visual Paradox
> The program that draws diagrams, compares them with what there is and sends them to the network.

> [!DEFINE] Diagram
> A drawing of how things connect: boxes for the things, lines for what goes from one to the next.

```drawing jsc:desktop 97 The first page: what you can draw, and the diagrams opened last.
{"system":"jsc:frames_11","windows":[{"program":"jsc:visual_paradox","x":4,"y":3,"w":504,"h":311,"example":"start"}]}
```

## Getting it

It runs on any computer with windows, from the Legacy era on. You get it as any program ([](jsc:programs)). To compare a drawing with your network or to send it, the computer has to be on that network. To draw, it needs nothing.

{{table}} shows the kinds of diagram.

Table: What each diagram is for

| Diagram | What you draw | Where it is explained |
| --- | --- | --- |
| Production | What you want made, how fast, and the machines that takes | [](jsc:production_plans) |
| Automation | When something happens, what the network does | [](jsc:automation_diagrams) |
| Network | Machines and cables, or the racks of a server room | [](jsc:network_diagrams) |
| Database | Tables and how they are joined | [](jsc:database_and_class_diagrams) |
| Classes | The classes of a Sigma# program | [](jsc:database_and_class_diagrams) |

What is there reads something that exists already and draws it for you: your network, its server room, a database or a program's project.

## The window

The drawing is in the middle and the panel at its right is about what you picked. With nothing picked, the panel is about the whole drawing.

{{table}} lists how to move about.

Table: Working on a drawing

| To | Do this |
| --- | --- |
| Pick a shape | Press it. |
| Move it | Drag it. |
| Join two shapes | Press Link, then the first shape, then the second. |
| Slide the canvas | Drag where nothing is drawn. |
| See it larger or smaller | Hold [[Ctrl]] and turn the mouse wheel. |
| Take a shape off | Pick it and press [[Delete]]. |
| Go back on a change | Press Undo, or [[Ctrl]] and [[Z]]. |
| Tidy it up | Diagram, then Arrange. |

A plan keeps itself tidy: a step you add finds its own place. That ends when you drag something in it, since from then on it stays as you put it, and it starts again with Arrange.

Each drawing opens in a tab. An asterisk before its name means it has changes that are not saved. A drawing you leave open is still there when you or somebody else sits down at the computer again.

## Keeping and sharing

A drawing is saved as a .vpx file. File, then Export, hands it over in other ways, which {{table}} lists.

Table: What Export makes

| Choice | What you get |
| --- | --- |
| A picture | A PNG of the whole drawing, in the screenshots folder of your game. |
| A code to share | The whole drawing as letters and digits, copied. Another player pastes it at From a code, on the first page. |
| A list, on paper | What the drawing comes to, on the printer ([](jsc:printers)). |
| A drawing | For a plan and a server room, the machines side by side for AutodeckCAD and the Structure Projector ([](jsc:autodeckcad)). |
| A table | For a plan, its numbers in the database called plans. |

## If something goes wrong

> [!PROBLEM] It says this computer is on no network.
> Join the computer to the network ([](jsc:first_network)), and check that the Mainframe is on.

> [!PROBLEM] The words are no drawing's code.
> The code was cut. It begins with VPX1- and has no spaces. Ask for it again, whole.

> [!SEE] jsc:production_plans, jsc:automation_diagrams, jsc:network_diagrams, jsc:database_and_class_diagrams
