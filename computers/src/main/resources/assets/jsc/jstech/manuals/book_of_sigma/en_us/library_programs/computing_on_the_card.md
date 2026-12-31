---
section: library_programs
order: 445
---
# Computing on the graphics card

A graphics card does the same small sum for thousands of cells at a time. When your program has work of that shape, such as the colour of every dot of a picture or the height of every place of a map, it can hand it to the card, and the processor is free for the rest.

The work goes in as a method that is given the number of one cell and does its sum. The card calls it for each number from 0 up to the last one.

```sgs Hills.sgs
using System.IO.*;
using System.Threading.*;

namespace Garage;

class Hills
{
    static int[] heights = new int[10000];

    static void Raise(int cell)
    {
        heights[cell] = cell * 2;
    }

    static void Main()
    {
        if (Gpu.Available)
        {
            Console.PrintLine("On the " + Gpu.Name);
            Gpu.Run(heights.Length, Raise);
        }
        else
        {
            for (int cell = 0; cell < heights.Length; cell++)
            {
                Raise(cell);
            }
        }
        Console.PrintLine("" + heights[10]);
    }
}
```

The program prints "20" on every computer, since each height is twice the number of its cell. With a card that computes it prints the card's name first and is done sooner.

{{table}} shows the members of Gpu, which is in System.Threading and exists only in Sigma#, from version 3.

Table: Gpu members

| Member | What it does |
| --- | --- |
| `Gpu.Available` | Yes when this computer has a card that computes. |
| `Gpu.Name` | The name of the card. |
| `Gpu.Api` | What the card computes with, such as CUDA. |
| `Gpu.Cores` | How many cores the card has. |
| `Gpu.Run(cells, method)` | Runs the method once for each cell, and waits until all are done. |
| `Gpu.Start(cells, method)` | Does the same beside your program, and gives a Thread to wait for with Join. |

Ask Gpu.Available first, and keep a loop for the computers with no card, as the program above does. The cards that compute begin with the Transition era ([](jsc:graphics_cards)).

## What may run there

The card computes and nothing else. The method may read and write the fields, the arrays and the objects of your program, use Math, and call other methods of yours. It cannot print, open a file, ask the network or draw in a window: do that before or after.

Each cell stands on its own. The card takes them in any order, so a cell must not need what another one worked out in the same run.

> [!TIP] Hand over many cells at a time
> Putting work on the card costs about as much as starting a thread. For a hundred cells, a loop is as good.

A picture that changes many times a second goes well with this: work out the dots with Gpu.Run, draw them on a Canvas, and show them with Present ([](jsc:widgets_pictures_and_data)).

## If something goes wrong

> [!PROBLEM] The program stops with "this machine has no graphics card that computes (ask Gpu.Available first)".
> The computer has no graphics card, or one from before the Transition era. Ask Gpu.Available, and use a loop when it says no.

> [!PROBLEM] The program stops with "a graphics card only computes", and the name of a call.
> The method you handed over, or one it calls, does something besides a sum. Take that call out, and do it after Gpu.Run.

> [!PROBLEM] The figures come out wrong, and differently each time.
> A cell reads what another cell wrote in the same run. Read from one array and write into another.

> [!SEE] jsc:threads_and_locks, jsc:credits_per_tick, jsc:graphics_cards
