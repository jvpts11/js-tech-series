---
section: fab
order: 43
icon: jsc:mould_blank
covers: [jsc:mould_blank]
---
# Cutting a mould

A mould is the steel shape the Injection Moulder presses molten plastic into, one for each part ([](jsc:board_machines)). A mould is never used up: a job lends it to the moulder and takes it back, and one mould serves every copy of its part. The moulder cuts its own moulds, and with them two tools that are not moulds but are cut the same way:

- A mould, for the plastic body of each socket, slot and connector, for the frame of each era's case fan, for the bezel of each case, monitor, mainframe and server rack, and for the pump cover of each liquid cooler.
- An extrusion die, for the jacket of each cable, which is pushed through it.
- A board jig, the steel fixture a motherboard is assembled on. There is one for each form factor (the EATX boards with two processor sockets have their own), and one for each board of Quince, Sun, Prophet and Pakard. It is lent to the job that assembles the board, at the Electronics Assembly Line or the bench, where it stays in its tray.

Each is cut on a Mould Blank, four steel plates and a chromium nugget made into one block of tool steel at the Electronics Workbench.

## A Vintage mould, by the moulder itself

The Vintage's moulds, jigs and dies the moulder cuts by itself, with no computer, there being no era before the Vintage, as a pantograph copies a master:

1. Put a Mould Blank in the moulder's mould slot.
2. Open the moulder's Pantograph tab, the sixth.
3. Choose the family with its arrows, and pick the tool in the list; scroll the list with the mouse wheel.
4. Press Cut. The LCD counts the cutting down, and the mould stands where the blank was.

A mould that stands in the slot is ready to work: bring the plastic. To keep it for later, or to take a jig or a die to where it is used, take it out by hand.

## A later era's mould, from a computer

You cut the mould of every later era from the computer linked to the moulder, with Midsoft Lithography, the program that writes a Lithography Station's masks. The page on masks says where to get it ([](jsc:mask_writing)).

1. Lay a [peripheral cable](jsc:peripheral_cables) from the Peripheral Port behind the moulder's tower to a computer, and install Midsoft Lithography on it.
2. Put a Mould Blank in the moulder's mould slot.
3. Open the program: type litho at the prompt, or open Lithography on the desktop.
4. Pick the family, then the mould: with the arrow keys and [[Tab]] on the text screen, with the tabs and the list in the window.
5. Press [[W]] on the text screen, or Cut Mould in the window.

The moulder cuts the mould in one step's time, 10 seconds, and the computer holds 8 MB of its memory while it cuts. Any running computer cuts any mould, the Vintage's too. The mould then stands where the blank was, and the moulder moulds its body in it.

A moulder cuts no mould while it moulds a part: cut the mould when the part leaves.

```table
{"caption": "The program's lists", "heads": ["List", "Its moulds"], "rows": [[{"words": "Sockets"}, {"words": "the body of each processor socket"}], [{"words": "Slots"}, {"words": "the body of each memory slot and expansion slot"}], [{"words": "Connectors"}, {"words": "the body of each storage and power connector"}], [{"words": "Fans"}, {"words": "each era's fan frame"}], [{"words": "Bezels"}, {"words": "the bezel of each case, Personal Computer, monitor, mainframe and server rack and of the floppy drive, the liquid coolers' pump covers and the robot arm's cover"}], [{"words": "Cables"}, {"words": "the extrusion die of each cable's jacket"}], [{"words": "Jigs"}, {"words": "the jig of each form factor of motherboard and of each board of Quince, Sun, Prophet and Pakard"}]]}
```

```command
id: jsc:command/mc_net/litho
```

A Mould Blank is made at the Vintage Electronics Workbench:

```recipes
type: jsc:vintage_electronics
making: jsc:mould_blank
```

## If something goes wrong

> [!PROBLEM] The program says no Lithography Station is linked to this computer.
> Lay a peripheral cable from the Peripheral Port behind the moulder's tower to this computer: the program shows a linked moulder as it shows a station.

> [!PROBLEM] It says to put a Mould Blank in the moulder.
> The moulder holds no blank to cut. Put a Mould Blank in its mould slot, then cut the mould again.

> [!PROBLEM] It says the moulder is moulding.
> The moulder is moulding a part in the mould it holds. Wait for the part to leave, take the mould out, put a blank in, and cut the new mould.

> [!PROBLEM] The Pantograph tab's LCD says Refused.
> The moulder holds no Mould Blank, or is moulding or cutting already: hold the mouse over Cut to read which.

> [!PROBLEM] The tool I want is not on the Pantograph tab.
> The tab lists only the Vintage's tools. A later era's is cut from a computer linked to the moulder.

> [!SEE] jsc:board_machines, jsc:mask_writing
