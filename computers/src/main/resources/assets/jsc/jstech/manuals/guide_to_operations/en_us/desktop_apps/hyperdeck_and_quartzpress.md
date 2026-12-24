---
section: desktop_apps
order: 86
icon: jsc:monitor
---
# HyperDeck, QuartzPress and AltiVec

Three things of Quince's older machines: HyperDeck keeps cards about your items and orders more of them, QuartzPress lays out books and pages for the printer, and AltiVec makes the media programs lighter on a PowerPC.

HyperDeck and QuartzPress are Quince's own programs, and run on Quince's systems only ([](jsc:quince_computers)). Neither comes with a system. You find their discs in the abandoned buildings of their era ([](jsc:abandoned_buildings)), or buy them from a Programmer ([](jsc:computer_villagers)): HyperDeck on a floppy disk of the Vintage era, QuartzPress on a CD of the Legacy era.

## HyperDeck

HyperDeck keeps stacks of cards. Home shows the stacks and the user level; the Item Catalog has a card for each item the network holds, with how many there are and a note you type for it. The arrows go from card to card, Find... looks for an item by its name. So the computer has to be on a network that holds something ([](jsc:first_network)).

The Order more button runs a script. As it comes, it reads how many of the card's item the network holds and, below 64 items, asks the network to craft what is short. That works only for an item the network can craft ([](jsc:asking_for_a_craft)). At the Scripting user level, the Objects menu opens the button's script to be written, in HyperDeck's own language:

```
on mouseUp
  put field "Item" into what
  put the count of what in the network into n
  if n < 64 then
    craft 64 - n of what
  end if
  go to next card
end mouseUp
```

Table: What a script can say

| Line | What it does |
| --- | --- |
| `put 5 into n` | Keeps a value under a name. |
| `if n < 64 then`, `else`, `end if` | Does the lines between only when the test holds. A test uses <, >, =, <= or >=. |
| `craft 10 of what` | Asks the network to craft that many. |
| `answer "Done"` | Shows words in a dialog. |
| `go to next card`, `go to previous card`, `go home` | Goes to another card, or to Home. |

A value is a number, words in quotes, a name you put something into, `field "Item"`, or `the count of what in the network`; two of them join with &, + or -.

What you write in HyperDeck, the button's script and the note of each card, is kept in the file hyperdeck.cfg at the top of the computer's disk, a second after your last key and when the window closes. It is a text file. Copy it to the top of another Quince's disk, and the cards there have your notes and your script.

> [!DEFINE] Stack
> A set of cards, each with its fields and buttons, that HyperDeck goes through one at a time.

## QuartzPress

QuartzPress lays out a publication of up to 100 pages. Each page comes from a master: A puts a picture over a headline and two columns, B a headline over the text alone. The Page menu puts in a page from either.

With the content tool you type into the box you choose; the picture box tool changes its picture; the Measurements palette shows the chosen box and turns its bold, italic and underline. The Layout palette lists the pages: one opens a page, a master applies itself to the page open.

File, Print... opens the print sheet. On a Large Scale Printer the publication prints as a bound book, its masthead the book's title, as many copies as asked, 99 at most ([](jsc:large_scale_printer)); on a printer of pages it prints as words ([](jsc:printers)).

## AltiVec

A PowerPC from the G4 on has AltiVec. The media programs (qTunes, the picture and film editors) do their sums on it four at a time. So they ask a quarter of the processor, and qTunes imports a song four times as fast. There is nothing to switch on. To see whether your Quince has it, open the Quince System Profiler.

> [!DEFINE] Quince System Profiler
> Quince's window of the machine's hardware: its processor, its memory, and whether it has AltiVec.

## If something goes wrong

> [!PROBLEM] The Item Catalog says the network holds nothing yet, or this computer is on no network.
> Join the computer's network cable to a router, and store something in the network.

> [!PROBLEM] HyperDeck says the scripts open to be written at the Scripting level.
> Go to Home and pick Scripting under User Level, then open the Objects menu again.

> [!PROBLEM] HyperDeck says "Can't understand:" and a line.
> That line of the script is not one it knows. Compare it with the table above.

> [!PROBLEM] QuartzPress says no printer is connected to this computer.
> Join a printer to it with a peripheral cable ([](jsc:printers)).

> [!SEE] jsc:programs
