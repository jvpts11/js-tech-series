---
section: desktop_apps
order: 86
icon: jsc:monitor
---
# HyperDeck, QuartzPress and AltiVec

Three things of Quince's older machines.

## HyperDeck

HyperDeck keeps stacks of cards. Home shows the stacks and the user level; the Item Catalog has a card for each item the network holds, with how many there are and a note you type for it. The arrows go from card to card, Find... looks for an item by its name.

The Order more button runs a script. As it comes, it reads how many of the card's item the network holds and, below 64 items, asks the network to craft what is short. At the Scripting user level, the Objects menu opens the button's script to be written, in HyperDeck's own language:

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

> [!DEFINE] Stack
> A set of cards, each with its fields and buttons, that HyperDeck goes through one at a time.

## QuartzPress

QuartzPress lays out a publication. Each page comes from a master: A puts a picture over a headline and two columns, B a headline over the text alone. With the content tool you type into the box you choose; the picture box tool changes its picture; the Measurements palette shows the chosen box and turns its bold, italic and underline. The Layout palette lists the pages: one opens a page, a master applies itself to the page open.

File, Print... opens the print sheet. On a Large Scale Printer the publication prints as a bound book, its masthead the book's title, as many copies as asked; on a printer of pages it prints as words.

## AltiVec

A PowerPC from the G4 on has AltiVec: the media programs, qTunes, the picture and film editors, do their sums on it four at a time, so they ask a quarter of the processor, and qTunes imports a song four times as fast.

> [!DEFINE] Quince System Profiler
> Quince's window of the machine's hardware: its processor, its memory, and whether it has AltiVec.

> [!SEE] jsc:programs
