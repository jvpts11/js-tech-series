---
section: library_programs
order: 443
---
# Programs, processes and messages

A program can start other programs, wait for them, read what they printed, and send them lines of text. That lets you split a big job into small programs, or have one program watch over the others. A program you start becomes a process ([](jsc:running_programs)), with its own number, its own memory and its own work to do.

In Sigma#, Program and Process are in System.Execution. Program is the program itself, and what starts others. Process is a handle: a value that refers to a running program by its number.

```sgs Parent.sgs
using System.IO.*;
using System.Collections.*;
using System.Execution.*;

namespace Garage;

class Parent
{
    static void Main()
    {
        List<string> args = new List<string>();
        args.Add("iron_ingot");
        Process child = Program.Start("C:/tools/count.asm", args);
        child.Wait();
        foreach (string line in child.Output())
        {
            Console.PrintLine(line);
        }
        Console.PrintLine("It ended with " + child.ExitCode);
    }
}
```

This program starts another one with one argument, waits until it ends, and prints what it printed. A program started this way does not take the terminal: what it prints is kept for the program that started it.

{{table}} shows the members of Program.

Table: Program members

| Member | What it does |
| --- | --- |
| `Program.SetName(name)` | Names the program. The machine's process list shows that name. A program without one is listed as sigma. Sigma# only. |
| `Program.Name` | The name the program has, as text. |
| `Program.Args` | The arguments the program was started with, as a list of text. |
| `Program.Exit(status)` | Ends the program with that status, every thread with it. |
| `Program.LastError()` | Why the last call of the library that answered no did so, or empty text; in Sigma it is `last_error()`. |
| `Program.DroppedEvents` | How many events the program lost, because its queue was full. Sigma# only. |
| `Program.Start(path)` | Starts the program at the path and gives a Process. After the path it also takes a list of arguments, and after that a priority. Sigma# only. |
| `Program.Current` | The program itself, as a Process. Sigma# only. |
| `Program.Shell(line)` | Runs one line at this machine's own prompt, waits for it to end, and gives back the lines it printed. Sigma# only. |
| `Program.OnMessage(handler)` | Sets the handler that runs for each message other programs send this one. Sigma# only. |

Program.Start compiles a file of source (.sg or .sgs) before it starts it. A compiled file runs as it is: a listing (.asm), or a program Virtual Studio built.

Start takes the path, then optional arguments, then an optional priority, as in Program.Start(path, args, "low"). The priority is a name: low, medium, high or idle, in any case. Any other name, or none, gives medium. A low program gets a turn only every other round, an idle one runs only when every other program waits, and a high one runs like a medium one.

A program started from another program gets 1 megabyte (MB) of memory, its heap. A program started at the prompt can ask for more, up to 64 MB ([](jsc:sigma_run)).

## Process

A Process is a handle to a program on a machine. You get one from Start, from Current, and from the Processes of another machine ([](jsc:remote_computers)).

{{table}} shows the members of Process. All but Process.Send are written after the name of your variable, as child.Wait().

Table: Process members

| Member | What it does |
| --- | --- |
| `Process.Id` | The number of the process. |
| `Process.Name` | The name of the process, as text: for one you started, its file's name. |
| `Process.Host` | Empty on this machine, and the host name of a machine on the network for a remote one. |
| `Process.Running` | Yes while the process runs. |
| `Process.ExitCode` | The status the process ended with: 0 when all went well, 1 when an error stopped it, or the number it gave. |
| `Process.Wait()` | Waits until the process ends. |
| `Process.Wait(ticks)` | Waits at most that many ticks. Gives yes when the process ended in that time. |
| `Process.Kill()` | Stops the process, which may run its farewell first. |
| `Process.Output()` | The lines the process printed, as a list: the last 200 at most. |
| `Process.Send(id, text)` | Sends a message to the program with that number on this machine. Gives false when it did not take it. |

A program that ended keeps its output and its exit code until the program that started it ends too. After that, both read as nothing: an empty list, and an exit code of 0. A program you started goes on running when yours ends, unless you kill it.

Times are in ticks, and a tick is explained in [](jsc:credits_per_tick).

## Messages and events

A message is text one program sends to another. The receiver gets it as a ProcessMessage, with the number of the sender (ProcessMessage.From), the text (ProcessMessage.Text) and the tick it was sent (ProcessMessage.Tick).

```sgs Listener.sgs
using System.*;
using System.IO.*;
using System.Execution.*;

namespace Garage;

class Listener : IScript
{
    public void OnInit()
    {
        Program.SetName("listener");
        Program.OnMessage(m => Console.PrintLine(m.From + ": " + m.Text));
    }

    public void OnTick() { }

    public void OnDestroy() { }
}
```

This program stays up and prints each message it gets. Another program sends it one with Process.Send(id, "hello"), where id is the number the process list shows for listener.

A program does not act on a message at the moment it arrives. Each message, each click, and each change to a watched total waits in a queue as an event. The program runs the handlers one at a time, in the order the events arrived, when its main thread has nothing else to do. That is why the listener is a resident program ([](jsc:sigma_entry_points)): a console program is busy with its Main until it ends, so its handlers would hear nothing in time.

A program keeps at most 256 waiting calls, holding at most 64 KB. An event that finds no room is dropped and counted in Program.DroppedEvents. A message is the exception: it is refused, and its sender is told. Closing a window always gets in.

{{table}} shows the states a process can be in, as Computer.Processes ([](jsc:computer_info)) and sigma ps name them.

Table: Process states

| State | What it means |
| --- | --- |
| `running` | The process has turns to run. |
| `parked` | The process waits for something outside itself. |
| `input` | The process waits for a line typed at the terminal. |
| `finished` | The process ended. |
| `halted` | An error stopped the process. |

> [!DEFINE] Handle
> A value that refers to a process by its number.

> [!DEFINE] Heap
> The memory a program has for its own values. 1 MB by default when another program starts it.

> [!DEFINE] Handler
> The part of your program that runs when an event arrives.

> [!DEFINE] Event
> Something the program is told about: a message, a click, or a change it watches.

## If something goes wrong

> [!PROBLEM] Program.Start stops the program: nothing installed runs a program of this kind.
> The path does not lead to a program. Start a listing (.asm), a built program or a source file (.sg or .sgs).

> [!PROBLEM] Program.Start stops the program: file not found.
> Check the path, and write it whole, with the drive in front. Ask first with File.Exists when the file may be missing.

> [!PROBLEM] Program.Start stops the program: it will not fit in the free memory.
> Close a program to free memory, then start it again.

> [!PROBLEM] The start stops with the compiler's text, because the source file does not compile.
> Read the error the compiler gives, and fix the line it names. The errors are explained in [](jsc:sigma_reading_an_error).

> [!PROBLEM] The program stops and says there is no process here.
> The variable holds null, because no program was started into it. Give it the value Program.Start gives back.

> [!PROBLEM] Process.Output gives an empty list.
> The program has not printed yet, so wait for it first. If it was started by a program that has ended, its lines are gone.

> [!PROBLEM] A program you started ends at once when it asks for a line.
> Only the program in front of the terminal can be typed at, so the computer stops it. Hand it what it needs as arguments.

> [!PROBLEM] Process.Send gives false.
> No running program has that number, or its queue has no room. Look at the number again, or send later.

> [!SEE] jsc:running_programs, jsc:threads_and_locks, jsc:program_messages, jsc:sigma_runtime_stops
