---
section: library_basics
order: 439
---
# Console: reading and writing the terminal

The console is a program's line to the terminal: the screen the program is started in. Whatever you print appears there, and whatever you read is a line the player typed there. Most programs start by printing a question and reading the answer.

In Sigma#, Console is in System.IO. In Sigma, it comes with use standard;, and most programs use the short names instead: printf, puts and gets ([](jsc:standard_functions)).

```sgs Ingots.sgs
using System.IO.*;
using System.Utils.*;

namespace Garage;

class Ingots
{
    static void Main()
    {
        Console.Print("How many ingots? ");
        int n = Convert.ToInt(Console.ReadLine(), 0);
        if (n > 0)
        {
            Console.PrintLine("You asked for " + n);
        }
        else
        {
            Console.PrintLine("That is no number of ingots");
        }
    }
}
```

This program asks, waits for a line, and answers it. If you type "16", it says "You asked for 16". What you type stands after the question, on the same line, since Print left that line open.

Console calls cost nothing. Printing does not end the line, but PrintLine does. Both take text, so join a number to a text with + to print it, as "" + n. A read waits until a line is typed, and a program that waits is parked.

{{table}} shows the members of Console.

Table: Console members

| Member | What it does | Language |
| --- | --- | --- |
| `Console.Print(text)` | Writes the text and leaves the line open. | Sigma and Sigma# |
| `Console.Print(char)` | Writes one character. | Sigma and Sigma#, version 2 |
| `Console.PrintLine(text)` | Writes the text and ends the line. | Sigma and Sigma# |
| `Console.Clear()` | Clears the lines the console holds. | Sigma and Sigma# |
| `Console.ReadLine()` | Waits for a line and gives it back as text. | Sigma and Sigma# |
| `Console.HasLine()` | Yes or no: is a typed line waiting? It never waits. | Sigma# only |
| `Console.Read()` | The next character as a number, the line break included. | Sigma and Sigma#, version 2 |
| `Console.Scan(out value)` | Reads a value of the variable's type, giving 1 when it works and 0 when the text is not one. In Sigma you write scanf, with & before the variable. | Sigma# only, version 2 |
| `Console.ReadInt()` | Reads the whole line as a whole number. | Sigma and Sigma# |
| `Console.ReadLong()` | Reads the whole line as a long whole number. | Sigma# only |
| `Console.ReadDouble()` | Reads the whole line as a decimal number. | Sigma# only |
| `Console.ReadBool()` | Reads the whole line as true or false. | Sigma and Sigma# |

ReadInt, ReadLong, ReadDouble and ReadBool stop the program when the line is not what they ask for. ReadLine and Scan never do.

Scan reads into an int, a long, a double, a string or a char, and skips the spaces before the value, except for a char. A string takes one word. After Read or Scan, the rest of the line waits for the next read. When Scan finds no value, it lets the whole line go, so the next read takes the next line typed. A string variable is then left with empty text.

ReadBool takes true, yes, y, on or 1 for true, and false, no, n, off or 0 for false. It ignores case and the spaces around the word, so you can type Yes or OFF.

The terminal keeps at most 16 typed lines waiting. Output is kept too: the last 200 lines, 4,096 characters at most for each line, and 64,000 characters in all. Older lines go first, and a line that is cut ends with three dots.

## Keys, colours and the whole screen

A program can also read one key at a time, and write on the terminal wherever it likes, in the colours it likes. A game at the prompt is made that way, and so is a menu. All of this needs version 3 of either language.

```sgs Walk.sgs
using System.IO.*;
using System.OS.*;

namespace Garage;

class Walk
{
    static void Main()
    {
        int x = 40;
        Console.CursorVisible = false;
        Console.ForegroundColor = ConsoleColor.Yellow;
        while (true)
        {
            Console.SetCursorPosition(x, 12);
            Console.Print("@");
            int key = Console.ReadKey();
            if (key == Keys.Escape) { return; }
            Console.SetCursorPosition(x, 12);
            Console.Print(" ");
            if (key == Keys.Left && x > 0) { x = x - 1; }
            if (key == Keys.Right && x < Console.WindowWidth - 1) { x = x + 1; }
        }
    }
}
```

This program walks an @ across the terminal with the arrows, until you press [[Esc]].

Table: Keys, the cursor and colours

| Member | What it does | Language |
| --- | --- | --- |
| `Console.ReadKey()` | Waits for a key and gives its number: a letter's own code, or one of Keys. In Sigma, getch. | Sigma and Sigma# |
| `Console.HasKey()` | Yes or no: is a key waiting? It never waits. In Sigma, kbhit. | Sigma and Sigma# |
| `Console.KeyAvailable` | The same as HasKey, without the brackets. | Sigma# only |
| `Console.SetCursorPosition(column, row)` | Puts the cursor there, counted from 0 at the top left. | Sigma# only |
| `Console.CursorLeft, Console.CursorTop` | The column and the row the cursor is at. | Sigma# only |
| `Console.WindowWidth, Console.WindowHeight` | How many columns and rows there are: 80 and 25. | Sigma# only |
| `Console.CursorVisible` | Whether the cursor shows. | Sigma# only |
| `Console.ForegroundColor, Console.BackgroundColor` | The colour of what is written next, and the colour behind it: one of ConsoleColor, or any colour as "#12AB34". | Sigma# only |
| `Console.ResetColor()` | Goes back to the colours the program began with. | Sigma and Sigma# |
| `Console.GotoXY(column, row)` | Puts the cursor there, counted from 1. In Sigma, gotoxy. | Sigma and Sigma# |
| `Console.TextColor(number), Console.TextBackground(number)` | The same two colours by their old numbers, 0 to 15. In Sigma, textcolor and textbackground. | Sigma and Sigma# |

The names of the other keys are in [](jsc:system_screen_library). {{table}} shows the names of the colours, each dark one beside its bright one.

Table: The sixteen colours of a terminal

| Dark | Bright |
| --- | --- |
| `ConsoleColor.Black` | `ConsoleColor.DarkGray` |
| `ConsoleColor.DarkBlue` | `ConsoleColor.Blue` |
| `ConsoleColor.DarkGreen` | `ConsoleColor.Green` |
| `ConsoleColor.DarkCyan` | `ConsoleColor.Cyan` |
| `ConsoleColor.DarkRed` | `ConsoleColor.Red` |
| `ConsoleColor.DarkMagenta` | `ConsoleColor.Magenta` |
| `ConsoleColor.DarkYellow` | `ConsoleColor.Yellow` |
| `ConsoleColor.Gray` | `ConsoleColor.White` |

The first time a program moves the cursor, chooses a colour or hides the cursor, the whole terminal becomes its own until it ends. It begins with the last lines the program printed, and what is on it at the end stays among the terminal's lines. ReadLine works there as well. At most 32 keys wait for the program, and [[Ctrl+C]] always stops it.

## Which program hears you

Only the program in front of the terminal gets what is typed: the console program you started there. A resident program runs in the background, so it prints at the terminal but hears nothing, and a read in it waits for ever ([](jsc:sigma_entry_points)). A program that another program started has no terminal at all: if it asks for a line, the computer stops it, since nothing could ever answer.

> [!DEFINE] Terminal
> The screen a program is started in: the machine's prompt or a window.

> [!DEFINE] Parked
> A program waiting on something outside itself. A parked program spends no credits while it waits.

## If something goes wrong

> [!PROBLEM] The program stops and says that 'abc' is not a number.
> The line typed was not a whole number. To keep going on bad input, read a line with ReadLine and convert it with Convert.ToInt(text, fallback), as the program above does.

> [!PROBLEM] The program stops and says that the text is not true or false.
> ReadBool takes only true, yes, y, on or 1 for true, and false, no, n, off or 0 for false. Type one of those.

> [!PROBLEM] The program waits and nothing shows.
> It waits for a line. Type one in the terminal the program is in front of. A resident program never gets one: hand it what it needs as arguments when you start it, or give it a window.

> [!PROBLEM] The compiler says it cannot convert 'int' to 'string', at a PrintLine.
> PrintLine takes text. Join the value to a text, as Console.PrintLine("" + n).

> [!PROBLEM] Old lines of output are gone.
> The console keeps only the last 200 lines. Print less, or write what you need to a file ([](jsc:files_and_file_handles)).

> [!PROBLEM] A line of output ends in three dots.
> A line keeps 4,096 characters. Split long text into several lines.

> [!SEE] jsc:standard_functions, jsc:sigma_runtime_stops
