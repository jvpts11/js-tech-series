---
section: running_limits
order: 482
---
# The limits of a running program

A running program has limits. They stop one program from taking all of a computer's memory or all of its time, and one computer from slowing the whole server. Most programs never come near them: this page is for the day one of yours does. Most limits are fixed. Two of the time limits can be changed in the server's settings.

Memory is the first limit. Each program has a heap: the memory it holds for the objects it makes, such as text and lists. Every object counts against the memory the program was given, until the program lets it go with dispose ([](jsc:sigma_dispose)). Without --heap, a program gets what its computer gives, from 1 MB on a Vintage to 32 MB on an Exa ([](jsc:sigma_compile)). The most you can give it is 64 MB.

{{table}} shows the limits of memory.

Table: Memory

| Limit | Value | What happens past it |
| --- | --- | --- |
| Memory given to a program with --heap | 1 to 32 MB by default, by the computer's era; 64 MB at most | A larger number is cut down to 64 MB. |
| What a process takes besides its heap | Nothing on a Vintage or Legacy computer; 2 MB on a Transition one, 4 MB on a Standard one, 8 MB on an Advanced one, 16 MB on an Exa one | It counts against the computer's free memory. |
| Memory free on the computer | The computer's memory, less what is in use | It depends on the system, as told below. |
| Text in the heap | 16 bytes, plus 2 bytes for each character | It counts against the heap. |
| Each object in the heap | 16 bytes, plus its fields: 1 byte for a byte, 4 bytes for an int, a float, a bool or a char, 8 bytes for a long, a double or a link to another object | It counts against the heap. |
| A list | 16 bytes, plus 8 bytes for each element | It counts against the heap. |
| A map | 16 bytes, plus 16 bytes for each key | It counts against the heap. |
| A message or a click | 40 bytes, plus its text | It counts against the heap of the program that receives it. |

When a program asks for memory the computer does not have free, what happens is up to the system. MC-DOS, MC-NET and the classic Quince systems refuse the program, and the prompt says it will not fit. A Unix system ends the program that holds the most, until there is room. Quince OS X and the ones after it stop and ask you which program to end. And Frames goes down on its blue screen, so on Frames look at the free memory before you start something big ([](jsc:memory)).

The two time limits a server can change are in jscomputers-server.toml, in the server's config folder, or in a world's serverconfig folder for that world alone: balance.program_machine_micros, for one computer, and balance.program_server_micros, for all the computers together. Both are times in microseconds. The same file holds one limit of memory, programs.player_system_memory_mb, in megabytes: the most an operating system you wrote may hold, 64 unless the server says otherwise. It holds a quarter of its computer's memory, and stops there. Everything it holds is saved with the world, so when your system runs out, look for what it keeps and never lets go.

{{table}} shows the limits of time and turns:

Table: Time and turns

| Limit | Value | What happens past it |
| --- | --- | --- |
| Instructions in one turn of a thread | 64 | The turn passes to the next thread, which is not a failure. |
| Credits in one round of a tick | 64 | The round passes to the next program, which is not a failure. |
| Work between two checks of the clock | 512 instructions | The tick ends early when its time runs out. |
| Time per tick, for one computer | 1,000 microseconds (1 millisecond) by default; from 50 to 1,000,000 microseconds in the settings | The computer stops its programs for the rest of that tick, and the program that went without goes first on the next one. |
| Time per tick, for all computers together | 8,000 microseconds (8 milliseconds) by default; from 100 to 10,000,000 microseconds in the settings | A computer whose turn comes after the time is spent runs nothing in that tick, and is sure of its turn on the next one. |
| Farewell budget per tick | 4,096 instructions, shared | A program over its share is stopped where it is. |
| Calls one inside another | 1,024 | The program halts, and the message says that a method may be calling itself without end. |
| Threads of one program | 64 at once, the main one among them | The program halts, and the message says how many threads a program has at most. |
| Text a call reads or makes, and places of a list it goes over | 64 for each instruction | The call costs more instructions, as many as its text asks for. A call that would do far too much at once halts the program instead. |
| Reads a Regex makes of its text | 256 for each character | The program halts, saying that the pattern read the text too many times. |

The calls and messages that wait for a program, and the lines of a console, have these limits:

Table: Calls, consoles and files

| Limit | Value | What happens past it |
| --- | --- | --- |
| Calls waiting for a program | 256 calls | A new click or alert is dropped, and Program.DroppedEvents counts it. A new message is refused, and its sender is told. Closing a window always gets in. |
| Text of the calls waiting for a program | 64 KB (65,536 bytes) | The same. |
| Things a program watches at once | 64 items and files | The program halts, saying how many things a program watches at most. |
| Lines typed ahead for a program | 16 lines | The typed line is not taken. |
| Lines kept on a console | 200 lines | The oldest lines are dropped. |
| Characters kept on a console | 64,000 characters | The oldest lines are dropped. |
| Length of one console line | 4,096 characters | The line is cut short, and the cut is marked with dots. |
| Files a program holds open with File.Open | 8 on a Vintage computer, 20 on a Legacy one, 64 from the Transition on | File.Open gives null, and Program.LastError says why. |
| Length of a file | 1,048,576 characters | The write fails, and gives false. |
| A value sent on a channel | 32 KB | The program halts, saying what the value weighs at most. |
| Folders a computer shares | 16 folders | The prompt says that the computer already shares that many folders. |

A window your program opens has these limits. Past most of them, the program halts with a message that says the limit:

Table: Windows

| Limit | Most allowed | What happens past it |
| --- | --- | --- |
| Windows a program has open | 8 | The program halts. |
| Widgets in a window, rows and columns counted | 256 | The program halts. |
| Rows in a list, a table, a tree or a choice | 1,024 | The program halts. |
| Columns in a table | 8 | The program halts. |
| Tabs in a tab view | 64 | The program halts. |
| Entries in a menu | 64 | The program halts. |
| Sections in a status bar | 4 | The program halts. |
| Strokes on a canvas | 4,096 | The program halts. Clear the canvas before you draw it again. |
| Points in a chart | 120 | The oldest points go, so you can add one every tick for ever. |
| Lines in a log view | 256 | The oldest lines go. |
| Characters a player types in a text box | 256 | The box takes no more. |
| Characters a player types in a text area | 4,096 | The area takes no more. |
| Size of a window | 640 wide and 360 tall at most; each side at least 60 | The window takes the nearest size allowed. |

> [!DEFINE] Heap
> The memory a running program holds for the objects it makes, such as text and lists. Its size is the memory the program was given.

## If something goes wrong

> [!PROBLEM] The prompt says that the program will not fit in the free memory.
> Close a program or a window, add memory to the computer ([Memory](jsc:memory)), or start the program with a smaller --heap.

> [!PROBLEM] Frames went to its blue screen as you started a program.
> The computer ran out of memory. Start it again, open less, and give the program a smaller --heap, or add memory to the computer.

> [!PROBLEM] The program halts with a message that begins "out of memory:" and names the lines that hold the most memory.
> The program holds too much at once. Make it hold less, dispose what it no longer needs, or give it more with --heap, up to 64 MB.

> [!PROBLEM] A console loses its oldest lines.
> A console keeps 200 lines or 64,000 characters. Print less, or write what matters to a file.

> [!PROBLEM] The program halts, saying that it may have 8 windows open at once.
> Close one of the windows before you open another.

> [!PROBLEM] A program stops for some ticks on a busy server.
> The time allowed per tick is used up. Whoever runs the server can raise the two balance keys in jscomputers-server.toml, if it can spare the time.

> [!SEE] jsc:memory, jsc:credits_per_tick, jsc:sigma_runtime_stops
