# Σ and Σ#

The design of the mod's programming languages. The full reference of the language, its library and every API object is
the public [Σ# guide](../SIGMA.md); this page keeps the design behind it.

## Why they exist

Other computer mods tend to turn a building and automation game into a session of debugging Lua: the player isn't
playing, they are in a text editor, and when it works, they have rebuilt something the visual interface does in two
clicks.

Σ# exists for the few players who really want to program. Scripts are welcome, but this is how they are written, and
whoever writes them knows well what they are doing. Whoever stays with Σ# stays because they enjoy it. Nothing in the
mod needs a program: everything the network does has its window ([Interface](interface.md)).

## Names and files

| Name | What it is |
| --- | --- |
| Σ# | The language. Source in `.sgs` files. |
| Σ | The subset for the oldest machines. `.sg` files. |
| `sgsc` | The Σ# compiler (`.sgs` to `.asm`). From the Legacy on. |
| `scc` | The Σ compiler (`.sg` to `.asm`). From the Vintage on. |
| Assembly | The listing the machine runs, readable text, in `.asm`. |
| Sigma Runtime | The `sigma` package: runs listings with `sigma run`, stops and lists programs. From the Legacy on. |
| `sgpack` | The packager for the Mirror. |
| Sigma Foundation | The house of the compiler and the runtime. |

## The two languages

- **Σ#** is the full language, with C# syntax: classes with single inheritance, interfaces, `virtual`, `override` and
  `abstract`, structs (copied by value), records, enums, properties, delegates, lambdas, events, `foreach`, `List` and
  `Map`, `var`, `out`, `lock` and threads, windows. It is object-oriented **by rule**: all code lives inside a class. It
  is statically typed. Every file starts with the namespaces it uses (`using System.IO.*;`) and its own
  (`namespace Mine;`).
- **Σ** is the other language of the family, written in functions, not classes: functions at the top of the file,
  structs, arrays, pointers, enums, the loops and calls, and text kept in arrays of characters. It has no classes,
  interfaces, records, delegates, events, properties, lambdas, `foreach`, `List`, `Map`, generics, `lock`, threads or
  windows. Its files end in `.sg` and its compiler is `scc`; Σ#'s end in `.sgs` and its compiler is `sgsc`, and each
  compiler refuses the other's files and says which one builds them. The two share a library and a runtime, and their
  listings run on the same machines. Σ prints with `printf` and has C's old names (`puts`, `gets`, `atoi`,
  `fopen`...); a system's kernel, drivers and init are written in it. The Σ with classes of the first releases is Σ#
  now.
- There is no garbage collector: `new` allocates, `dispose x;` frees.
- **Errors:** an error (dividing by zero, reaching nothing, using what was freed, running out of memory, more than 1,024
  nested calls) stops the program where it is, and the message goes to the console. What can fail in normal use answers
  instead of stopping (`File.Write` returns false on a full disk; `Convert.TryInt`).
- **Σ will never have exceptions or generics defined by the player.** That is the right philosophy for the language of
  the oldest machines, which answers or stops.

**Language versions.** Σ and Σ# share a version number. A version only adds: what version 1
accepts, version 2 accepts and compiles to the same listing. The version a machine compiles is that of its installed
compiler; a build can be held to an older version (`sgsc --lang 1`, or `langversion: 1` in the project), never a newer
one, and what came later is refused where it was written. The editors follow the machine's compiler.

## The two forms of a program

- A class with `static void Main()` (or `static int Main(string[] args)`) runs in the terminal that launched it, holds
  the prompt, prints as it goes and ends when `Main` returns or calls `Program.Exit`.
- A class that implements `IScript` (or extends `Script`, the Σ form) **stays**: `OnInit` once, `OnTick` every tick,
  `OnDestroy` when it is stopped. It keeps running after the world is saved and loaded again.

## What the player does

1. Install `sgsc` and `sigma` (from the Mirror or from a medium). On a Vintage machine, `scc` is the whole toolchain.
2. Write `Low.sgs` on a disk of their computer, in one of the editors (below).
3. `sgsc Low.sgs` gives `Low.asm`. Errors come with file, line, column and code (`Low.sgs(4,5): error S3057: ...`).
   A project in Virtual Studio builds `bin\Debug\Low.exe` or `bin\Release\Low.exe` instead (the bare name on a Unix,
   `.app` on Quince), which runs by its own name at the prompt, as any program of the system does.
   A build **takes time**, one second to twenty: by how much source there is, how good the processor is, and longer for
   a release. The compiler is a process meanwhile, with memory of its own, and the terminal is its own: a line to each
   source over a bar, and Ctrl+C ends it with nothing written. Virtual Studio takes the same time, ticks each source as
   the compiler is through with it and can be told to stop. A project, or a library of one, with nothing changed since
   its last good build there is kept and costs nothing.
4. `sigma run Low.asm`, or the built program by its name. The program is a **process** of that computer: it shows in the
   Task Manager and the System
   Monitor, takes memory, spends credits every tick, writes to its console, and stops with `sigma stop`, from the Task
   Manager, or when it crashes. On a Vintage machine, which never has the runtime, the listing runs by its own name at
   the prompt, like a program of its time.
5. `sgpack` packs it and publishes it to the Mirror; any computer on the network installs it.

Nothing runs on the Mainframe unless the program is run **on** the Mainframe. A program talks to the network through the
same Operations any window uses; it never goes around the dispatcher.

A script that warns when logs drop under 100:

```csharp
using System.IO.*;
using System.Network.*;
namespace Mine;

class Low : IScript {
    public void OnInit() {
        Network.WatchBelow("minecraft:oak_log", 100, Told);
    }
    public void OnTick() { }
    public void Told(StockEvent e) {
        Console.PrintLine("low: " + e.Previous + " -> " + e.Total);
    }
    public void OnDestroy() { }
}
```

## The assembly

The compiler doesn't put out an opaque binary: it puts out **assembly**, a stack machine listing in text, one
instruction per line, which the player opens in the Editor and follows. The first line is the format's version
(`.asm 3`, or `.asm 4` for a program that needs it, above); a machine refuses a newer version with a clear
message.

The instructions: constants (`ldc.i4 ldc.i8 ldc.r4 ldc.r8 ldstr ldnull`), locals and fields
(`ldloc stloc ldfld stfld ldsfld stsfld ldthis`), arithmetic and logic
(`add sub mul div rem neg and or xor not shl shr`), conversions (`conv.i4 conv.i8 conv.r4 conv.r8`), comparing and
jumping (`ceq clt cgt br brtrue brfalse beq bne blt ble bgt bge`), objects
(`newobj newarr ldelem stelem ldlen dispose castclass isinst copy`), locks (`monitor.enter monitor.exit`), calls
(`call callvirt ldfn ret sys`) and the stack (`pop dup`).

Three choices of form that the listing makes visible:

- **Parameters and locals share one set of numbered places**, parameters first, and a method's header says how many it
  needs. `ldloc` and `stloc` are enough. `this` has its own `ldthis`.
- **An out parameter comes back on the stack**, after the return value, and the caller stores it with an ordinary
  `stloc` or `stfld`.
- **A property is a field** in the listing; the rule of who may write it was checked before the listing existed.

A listing longer than 32,767 characters is kept **packed**, as the tools that pack an executable do: the line
`.packed`, and the listing compressed under it. Whatever reads a listing opens it, so it runs and is debugged as any
other. The packages of the telephones' apps keep their program so, whatever its length, as an `.apk` does.

**Instruction sets.** A listing is compiled for an instruction set: IA-16 (16 bits, Vintage), x86 (32 bits, Legacy) and
x86-64 (64 bits, from the Transition on). Each also runs the programs of the ones before (x86-64 runs x86 and IA-16).
`scc` compiles for IA-16 by default, so what it writes runs on every machine; `sgsc` doesn't compile for 16-bit
machines. An add-on can bring its own instruction set ([The API](api.md), [Hardware](hardware.md)).

## How programs run: credits and the clock

- A program never blocks the game. Every tick, a machine is worth a number of instructions, its **credits**: the cores
  of its processors times their MHz, divided by 8, never under 32 and with no ceiling. A faster machine gets further
  through a program in the same second.
- Credits are handed out in rounds of at most 64 instructions, across every program of the machine and every thread of
  each, so none finishes its share before another starts. A low-priority program skips one round in two.
- What protects the server is the **clock**, not a ceiling on credits. Two limits in `jscomputers-server.toml`: the real
  time a machine may spend on its programs per tick (`program_machine_micros`, 1,000) and what they may all spend
  together (`program_server_micros`, 8,000). A machine that finds the server's time spent runs nothing that tick and
  goes first on the next: a busy server slows every computer evenly and never stops one.
- The interpreter can **resume**: a long loop crosses ticks. A script still inside `OnTick` when the next tick starts
  doesn't get another `OnTick`.
- The world only changes on the main thread. Calls that move data submit Operations and return handles; `Wait()` parks
  the program until the Operation settles, and the others keep their credits.
- **Leaving the program costs:** looking at something the computer knows about itself, 5; something the network knows,
  10; gathering a list from the computer, 30; a read, 50; a write, 100; asking the network to do something, 200. A call
  that brings back rows costs one more per row. Virtual Studio shows a line's price while it is written.
- **A call pays for what it reads.** Searching, joining or copying text and lists costs one instruction more for every 64
  letters or places it looks at, so one call can't do the work of a million. A call that would still do too much at once
  is refused, and the program halts saying so.
- **Threads** (`System.Threading`) take turns a few instructions at a time over the same memory, so nothing runs at the
  same instant and an expression is never torn; `lock` keeps a sequence together. Threads, waits and locks come back
  from a save where they were. A program has at most 64 threads at once.
- Time is in ticks (`Time.Tick`, `Time.DayTime`, `Time.Day`); there is no wall clock.
- A computer runs several programs, each with its own memory and console. A program starts others (`Program.Start`),
  reads what they printed and their exit code, and trades lines with them; and it starts programs on other computers of
  the network (`RemoteComputer.Start`), with **that** machine's credits.

## Memory

- Every program has a **memory** of its own: 1 MB if it asks for no other, up to 64 MB (`sigma run Low.asm --heap 16M`).
  It is an entry in the machine's memory ledger ([Hardware](hardware.md)), with the bytes it holds, next to the system,
  the services and the windows; the Task Manager and the System Monitor show it in the same list.
- `new` allocates: an object costs a 16 B header plus its fields (each reference, 8 B). The count is exact.
- `dispose x;` frees the object; using a reference already freed is a runtime error with the line. Freeing a `List`
  doesn't free its elements: being explicit is the point of the language.
- Running out of memory stops the program, and the console says how much was alive and which lines allocated the most.
  What leaked is freed when the program dies; a computer never needs a reboot for memory.

## Events

Besides the program's own events (`event`, `+=`, `-=`, fired in order of subscription, synchronously), the API offers
these sources, delivered on the program's main thread, taking turns with the rest:

- `Network.Watch(id, handler)`, `WatchBelow(id, threshold, handler)` and `WatchAbove(...)`: an item's total on the
  network changed, or crossed the threshold (it fires on crossing, not while it stays crossed). They return a
  `Subscription`; freeing it stops it.
- `Program.OnMessage`: lines other programs send it.
- Window handlers (clicks, text) and `Gateway.OnMessage`.

At most 256 calls wait their turn, with 64 KB between them; a click that finds no room is dropped and counted in
`Program.DroppedEvents`; closing a window always gets in, at the front. There are no timers and no process events:
`OnTick`, `Thread.Sleep` and `Process.Wait` cover them.

## The library

| Namespace | What it has |
| --- | --- |
| `System` | `IScript`, `Action`, `Action<T>`, `Func<T, R>` |
| `System.IO` | `Console`, `File` (the machine's disks and the shares) |
| `System.Collections` | `List<T>`, `Map<K, V>` |
| `System.Utils` | `Math`, `Convert`, `Random`, `Time` |
| `System.Machine` | `Computer`, `Redstone` |
| `System.Network` | `Network`, `Mainframe`, `RemoteComputer`, `Iql`, `Bus`, `BusItem`, `CraftInterface`, `CraftRouter` |
| `System.Operations` | `Operations`: `Pull`, `Push`, `Craft`, `Update`, `Cancel`, `Get`, `Send`, `Receive`, `Lock`, `Unlock`, `Pause`, `Resume`, `Retry`, `Compose` |
| `System.Execution` | `Program`, `Process`, `ProcessMessage` |
| `System.Threading` | `Thread` and `lock`; `Gpu` (Σ# 3) |
| `System.Sound` | `Sound` (beeps, melodies, songs), `Speaker` |
| `System.UI` | windows and their widgets |

`Console` also reads: `ReadLine`, one character, or one value at a time; a program waiting for a line asks with what it
left open. It reads a key as it is pressed too, puts the cursor where it likes, chooses its colours and knows how large
the glass is, so a game may be written at the prompt; Σ has the same under the names of `conio.h`. `File` works on the machine's disks with the shell's paths (`C:\logs\stock.log` on Frames,
`/home/logs/stock.log` on Linux) and on the network's **shares** (`config share C:\pub`; `\\host\pub` or `//host/pub`,
read only or also write); what is written weighs like any file, and files from another machine are copied, never moved.
Σ 2 reads files the way C's stdio does (`fopen` and the rest), with a limit of open files by era (8, 20, 64).

### What a program reaches

- `Network`: queries to the index, the network's computers, the watches.
- `Operations`: Pull, Push, Craft, Update (a Personal Computer's personal-use card changes an item: smelt, enchant,
  repair, combine, rename), Cancel and Get, with the eight states ([Operations](operations.md)). Send and Receive
  (network, item, amount; an empty network is the first that has it), Lock (item, amount, name) and Unlock (a lock's name
  or an item), Pause, Resume and Retry (an Operation's Id), and Compose (a composed statement as IQL writes it, THEN and
  all), each answering as an ask does. Everything submitted goes through the same entry points on the Mainframe that
  the Interactor uses, with the program's provenance.
- `Mainframe`: Online, today's peak and the statistics per Operation type.
- `Computer`: name, processor, system, free memory, disks, programs and processes.
- `Iql`: an IQL statement as from the prompt, on the program's behalf; views, procedures and jobs need an engine that
  has them.
- `Bus`, `CraftInterface`, `CraftRouter` and `Redstone`: the network's buses ([Storage](storage.md)), the crafting parts
  ([Autocrafting](autocrafting.md)) and the machine's Redstone Interfaces ([Peripherals](peripherals.md)), each by name,
  set up as their window sets them up; what a program set is marked with the program's name.
- `RemoteComputer`: running a program on another machine, a line at its prompt, sending lines to its programs.
- `System.UI`: the program opens windows on the machine's desktop, and the machine's **system** draws them (the same
  program looks like Frames 95 on Frames 95 and like KDE on Linux). Widgets are objects in the program's memory and are
  saved with it: a machine loaded again reopens the same windows. On a terminal-only machine, windows are drawn in
  characters, like the full-screen dialogs of the time. A `GenericComponent` is a widget of a type another mod adds.
  A window hears the keyboard (Escape and what Control or Alt go with stay the desktop's), asks how much room there is
  and is told when it changes, and scrolls when it is taller than the screen. A `TextGrid` is a sheet of coloured
  letters that costs little to redraw, `Monospaced` gives letters of one width, and `Present` shows a picture only once
  it is whole.
- `Gpu`: the machine's graphics card works out many cells at once (`Run`, `Start`), from the Transition's cards on. The
  card's 32 cores count as one of a processor (an estimate), the work shows on the card, and a machine without one is
  told by `Available`.
- `Sound` and `Speaker` ([Sound](sound.md)).
- `Gateway`: the bridge to ComputerCraft ([Peripherals](peripherals.md)): its peripherals and its computers' power
  switch, never their files or their prompt.

A computer with no network gets `null` or empty on network reads, and a stop on any request to the network.

## Players' packages

`sgpack init` writes the package's manifest; `sgpack build` makes the package; `sgpack publish` sends it to the
network's Mirror, which keeps it next to the mod's catalogue. From then on, the package manager of any computer on the
network with the runtime installs it: every package unpacks into a folder with its name, so two never write over each
other and removing one takes exactly its files. `sgpack unpublish` takes it back.

## Editors

| Editor | Where | What sets it apart |
| --- | --- | --- |
| Editor (the system's) | every desktop | syntax highlighting, nothing more |
| Virtual Studio | Frames XP and newer | the whole workshop: projects (`.sgsproj`, `.sgproj`), properties, language version, completion, and the price of every call as it is written |
| Virtual Studio Code | desktops but CDE | light, with the console welded to the bottom, and completion |
| Exposure | desktops but CDE | compiles every program on the disk at once: a change shows what else broke; it suggests nothing |
| Vim | every system | takes over the terminal; it is what programs a rack server with no graphics |
| Emacs | every system | splits the terminal: the code and what the compiler said, together |
| vi, ee | FreeBSD, UNIX | come with the system |

Highlighting, checking as you type and completion come from the language registry (below): on a machine that runs them,
the editors treat a `.sg` like a `.sgs`, and only offer what the machine's compiler version has. Knot keeps the
network's code revision by revision ([Programs](programs.md)).

## The language registry

Σ# is the language the mod delivers, and the only one. Nothing in the mod assumes another, and nothing about Σ#'s nature
is negotiable through settings: required object orientation, manual memory and credits per tick **are** the language.

J's Core exposes a **language registry** (with no gameplay). A language says its id, its name, its source and binary
extensions; it compiles (for an instruction set and a version, with complaints as
`file(line,column): error CODE: message`), splits text into tokens for the editors, and, if it has a binary of its own,
starts and saves its processes (with a version of what it saves, to read old saves). The registry has `register`,
`unregister`, `reserve` (an extension), `get`, `byExtension`, `runnerOf`, `sourceOf` and `all`, and closes after
startup. Σ# registers from J's Computers. A language that compiles to the machines' listing needs no runtime: the
machine runs it. The editors, highlighting, `run` and the package managers resolve everything through the registry, by
extension, without knowing it is Σ#. An add-on can register its own language, or take Σ# out and live with the
consequences.

**A program's calls are fixed.** The language's functions (`Console.PrintLine`, `Math.Floor`, the API objects) are not a
registry add-ons extend: a call is part of what the language means, and a listing compiled on one machine has to mean
the same on every machine of its line and in every world. What an add-on adds instead is a **language** of its own,
which brings whatever it wants and compiles to the listing the machines already run, an **instruction set** (a new kind
of machine), or a **component type** for programs' windows ([The API](api.md)).

## Version 3 and what came with it

- **Version 3 of Σ and Σ#** (`sgsc` 3.0 and `scc` 3.0, updated from the Mirror like any
  package). Since Boron, its words are kept: each is refused at the word with S2014 and what to write until then, and
  none can be a name; version 3 accepts them, and `--lang 2` still refuses them.
  - **Exceptions in Σ#:** `try`, `catch (Type name)`, a `catch` with no type, `finally` and `throw` (with no `when`
    filters and no `throw` expressions). A small hierarchy after C#'s: `Exception` (`Message`, `File`, `Line`,
    `Trace` with up to 16 calls, `Inner`), `NullReferenceException` (reaching nothing), `ObjectDisposedException`
    (using what was freed), `DivideByZeroException`, `IndexOutOfRangeException`, `ArgumentException` and
    `ArgumentOutOfRangeException`, `InvalidOperationException`, `FormatException` (`Convert.Int` on text that isn't a
    number), `IOException` and `FileNotFoundException`, `NetworkException` (asking a network there isn't), and
    `AccessViolationException` (below): thirteen in all. A player makes their own by extending `Exception`.
  - **The errors that used to stop a program throw these instead.** Uncaught, they stop it as before, with the message
    and now the trace, so an old program behaves exactly the same. What answered keeps answering (`File.Write` returns
    false, `Convert.TryInt`). Running out of memory and more than 1,024 nested calls still stop the program
    with no exception, as .NET's stack overflow does: catching the lack of memory would need memory.
  - **The price:** entering a `try` costs nothing; a `throw` costs 50 instructions, and 5 more for every call it
    unwinds.
  - **`finally`** runs as the calls unwind, as in C#, so the `dispose` calls of a block that leaves halfway still run. A
    program stopped by `sigma stop`, the Task Manager or `kill` with TERM runs its pending `finally` blocks, within one
    tick's credits, and then `OnDestroy`; `kill -9` and a machine losing power run nothing, not even `OnDestroy`, as
    SIGKILL does.
  - **`goto`:** in Σ#, C#'s whole form (labels, `goto case`, `goto default`), with its rules: a jump may leave a
    block, never enter one. In Σ, only `goto` to a label, as in C.
  - **`const`**, as in C#, on fields and locals, for values known when compiling (numbers, `bool`, `char`, strings,
    enums, `null`), folded into the listing: whoever changes a library's `const` compiles again whoever uses it.
  - **`comefrom`, `abstainfrom` and `reinstate`**, after INTERCAL, in Σ and Σ#:
    - `comefrom label;` is INTERCAL's COME FROM: when the statement marked `label:` ends normally, control jumps to
      just after the `comefrom`; not when that statement throws or leaves by `return`, `break` or `goto`. It sits in
      the label's method, in a block that holds the label (`goto`'s rule backwards: it may leave a block, never enter
      one), and two `comefrom` for one label are an error. In the listing it is what it really is: a `br` placed at
      the end of the marked statement.
    - `abstainfrom label;` switches off the code from the marked statement to the end of the block the label is in.
      It acts while running, as INTERCAL's ABSTAIN does: from then on, every time execution reaches the label it
      skips the whole region. The state is the process's: it holds across later calls of the method, threads share
      it, it is saved with the process, and it starts clean when the program starts. It sits in the label's method;
      the compiler counts on the region being skipped (a variable read after it needs a value from before the label,
      and a method that returns a value needs a `return` after it). Switching off twice is the same as once. A
      `comefrom` inside a switched-off region doesn't fire, and neither does one whose label lies in such a region.
    - `reinstate label;` switches the region on again; switching on what is on does nothing.
    - Each costs 1 instruction. The listing gains `abstain`, `reinstate` and `brabst` (jump past the region while it
      is switched off), in format 3. Boron keeps the three words as it keeps the others.
  - **New words are contextual.** Every word version 3 brings that Boron did not keep (`sealed`, `params`,
    `nameof`, `operator`, `unsafe`, `stackalloc`, `byte`, `ignore`, `remember` and the rest) is a word only where
    the language expects it, as C# did with `var`: a version 2 program that uses one as a name still compiles.
  - **Small forms of C#:** `sealed` (a class nobody stands on; an `override` that goes no further), `static class`
    (only static members, never made with `new`), `params T[]` as the last parameter, local functions inside a
    method (reading the method's locals, as lambdas already do) and `nameof`.
  - **Tuples:** `(int count, string name)`, up to eight places, copied by value as structs are and never disposed;
    `var (n, s) = Find();` and `(a, b) = (b, a);`.
  - **Extension methods:** in a `static class`, a first parameter written `this T`; reached through the `using` of
    their namespace; an instance method of the same name wins, as in C#.
  - **Operators and indexers** on the player's types: the arithmetic, unary and comparison operators, the
    comparisons in pairs (`==` with `!=`, `<` with `>`) as C# asks; `this[...]` with `get` and `set`. No
    conversion operators.
  - **Pointers**, as C#'s unsafe code, only inside `unsafe` (a block or a method) in Σ#; a `.sg` file is unsafe
    throughout, as C was. `int*`, `long*`, `byte*`, `void*` and pointers to structs that hold only values; `&` of a
    local or of a parameter taken by value, `*`, `->`, `p[i]`, `p + n`, `p - q` and the comparisons, `sizeof(T)` for a
    type's size; `stackalloc`, freed when the method returns (Σ# only: Σ has none and uses `malloc`). A field of a
    pointer type exists only in Σ. No pointer reaches an object of a class, so there is no `fixed`. The type `byte`
    comes with them. Raw memory is `Memory.Alloc`, `AllocZeroed`, `Resize`, `Free`, `Copy`, `Fill` and `Compare`; Σ
    writes them with C's old names (`malloc`, `calloc`, `realloc`, `free`, `memcpy`, `memset`, `memcmp`). Every block
    knows its size: reading outside a live block, a freed one or `null` is an `AccessViolationException` in Σ#, and in Σ
    the process dies with its system's own words (`Segmentation fault (core dumped)` on Linux, the BSDs, UNIX and Quince
    OS X, "has performed an illegal operation" on Frames 95 and 98, the bomb on the classic Quince systems, and a plain
    line on Frames NT, MC-DOS and MC-NET). The bytes count exactly in the program's memory. A read or a write through a
    pointer costs 1 instruction, `Alloc` and `Free` cost what `new` and `dispose` cost, `Copy` and `Fill` 1 for every 64
    bytes. The listing gains the instructions in format 4, written only for a program that uses them.
  - **`#if`, `#elif`, `#else`, `#endif`, `#define`, `#undef`, `#error` and `#warning`**, in Σ and Σ#, with symbols
    the compiler defines: the instruction set (as `--isa` names it), the era, `SIGMA_3`, and `DEBUG` in a build
    for the debugger; a project defines its own.
  - **`ignore` and `remember`**, after INTERCAL's IGNORE and REMEMBER, in Σ and Σ#: `ignore x;` makes every later
    write to `x` vanish silently (it still costs its instructions) until `remember x;`. They work on fields (for
    that object), static fields and the locals of the running call; the state is the process's and is saved with
    it; each costs 1 instruction.
  - **Σ 3** gets what C has, `goto` to a label, `const`, pointers with the memory calls and `#if`, plus the
    INTERCAL words above; Σ still never has exceptions.
  - **The listing:** exceptions need handler tables and new instructions (`throw`, `rethrow`, `leave`, `endfinally`).
    The listing is written in format 3, and in format 4 only for a program that uses exceptions, pointers or the
    debugger's lines: a version 3 program with no `try` runs on an older runtime. `goto` uses the `br` that exists, and
    `const` adds no instruction.
  - **The library of version 3** (each new look, read or write priced as the rest: 5, 10, 50, 100, 200):
    - `System.Machine`: `Power` (the machine's draw in W, its power supply, the UPS and its charge), `Thermal`
      (temperature, thermal budget, throttling), `Wireless` (the signal as the reach left, 100 beside the access point
      and 0 at the edge of its reach, the access point, the speed), `DiskHealth`, a type of its own since `Disk` is
      `System.OS`'s (health, corruption, bad sectors, the last Defrag, as the Defrag kept it), `Sensors` (the J's Core
      sensor in front of a Redstone Interface linked to the machine, by the interface's name: thermometers, Geiger
      counters, pressure, tachometers, J's Energy meters), `Signals` (J's Core's signals by frequency, through a
      Redstone Interface: a radio read, a transmitter sent through, every frequency heard) and `Settings` (a
      program's own settings, kept the system's way: Frames' registry, in the `SOFTWARE` hive under
      `HKEY_LOCAL_MACHINE\SOFTWARE`; an INI file on MC-DOS; `~/.config/<program>/settings` on Linux and the BSDs, or
      `/etc/<program>.conf` for a service; `~/Library/Preferences/<program>.plist` on Quince OS X and the System
      Folder's Preferences on the classic Quince systems). A server in a rack reads its own supply, and the rack's UPS
      and heat.
    - `System.Text`: `StringBuilder`, `Regex` (priced by the text it reads), `Json` (a tree of `JsonValue` read
      with indexers) and `Csv` (rows of `List<string>`), `Hash` (SHA-256, CRC32) and `Base64`.
    - `System.Collections`: `Queue<T>`, `Stack<T>`, `Set<T>`, `List.Sort` and `List.Find` with lambdas, the sort an
      insertion sort that keeps equal elements in order. `Func` with two arguments is allowed in any version;
      `List.Sort` and `List.Find`, which use it, need version 3.
    - `System.IO`: `Directory` and `Path`, a file's size and the tick it last changed, and `File.Watch(path,
      handler)` as a source of events.
    - `System.Utils`: `Calendar` (the world's day, week, season and year from J's Core) and `Stopwatch` (ticks and
      credits spent over a stretch).
    - `System.Network`: `EventLog.Write(level, text)` into the network's event log, read by others through
      `Network.OnEvent`; `Channel`, named ports between programs on different computers, over the network, the
      federation and wireless: a message carries text or a copied value of up to 32 KB (as `GenericComponent`'s
      `Data`), sending costs 200, and a value takes a tick for every hop: its network, one more from a computer on
      Wi-Fi, and one for each border it crosses.
    - `System.Navigation`: the autopilot of the J's Core moving structure the computer stands on (`GoTo`,
      `HoldAltitude`, `FollowRoute`, `Dock`, `Release`) and the readings a flight sensor gives where it stands
      (altitude, pressure, speed, climb, pitch, roll, heading, the ground below and what is ahead).
    - `System.Teracoin`: `Wallet` (balance, send, address, by the wallet's file), `Chain` (height, difficulty,
      reward), `Miner` (read and set as the `miner` command does) and `Pool`.
  - **A debugger:** breakpoints on a line, stepping, the locals and the call stack, in Virtual Studio, Virtual
    Studio Code and at the terminal with `sgdb`, which takes gdb's commands and `info credits`. A build with
    `sgsc --debug` carries the debugger's lines and defines `DEBUG`. Each step spends credits as running does, and
    the spend shows in the Diagnostic Tools and on the status bar, orange while debugging. A program under the
    debugger belongs to it: it is not saved with the world and ends when the debugging stops; a player has one session
    at a time, and a breakpoint on a line with no code stops at the next.
- **Two more event sources:**
  - `Operations.OnSettled(handler)`, or `OnSettled(operation, handler)` for just one: an Operation settled ("tell me
    when this craft is done");
  - `Network.OnEvent(handler)`: the network's event log ([Operations](operations.md)), with the level (info, warn or
    error) and the machine, so a program can react to a UPS on battery, a degraded power supply or a conflict.
    `OnSettled` hears only the Operations the network's log records, neither nested nor silent ones. An
    `OperationInfo` carries what the log keeps of one, for a program that keeps a log of its own: its id, type, item,
    what it moved of what was requested, its status and priority, and, from Σ# 3, why it fell short (`Cause`), the
    ticks it waited and ran, the tick it settled at (-1 while it runs) and who asked for it (`By`).
- **The language reference in the game:** a section of the Guide to Operations ([Manuals](manuals.md)) with the files
  and forms of a program, the library by namespace, every API object with its price in credits, the errors and the
  versions. It is read in the book and on every system through its help (`man sigma`, `info sigma`, Help Topics, Get
  Help; [Operating systems](operating-systems.md)), written once for both: the Guide's last chapter, a page for every
  namespace, its tables read from the library itself.
- **Building for Quince's instruction sets** (68k, PowerPC, ARM64) with `sigma build --isa`, and **universal** builds
  that carry several at once; Champollion runs a program across a switch ([Quince](quince.md)).
- **`System.OS`**, the namespace an operating system or a desktop environment written by a player is made with, in Σ#
  only; `sigma build --os` and `sigma build --desktop` write them out
  ([Systems written by players](player-systems.md)).

### Apps for the telephones

A program that says `using Phone.*;` is an app ([Wireless](wireless.md)). It is made of **pages**: a class that stands
on `Page` says in `Build(Screen s)` what its screen shows, and `Rebuild()` asks it again when something changed; `Open`
puts another page over it and `Back` takes it away. The app opens on `MainPage`. A `Screen` takes a title, text,
sections, rows, buttons, fields, switches, sliders, choices, meters, pictures, items, charts and a `Canvas` to draw on
freely, for a game. `Location`, `Veins`, `Camera`, `Notifications`, `Storage` and `Device` are the telephone's own, and
the first three ask its owner's leave the first time. `App.Every` does something while the app is open and
`App.InBackground` now and then while it is closed.

The library is written in Σ# on the same windows and widgets every program has, so an app is drawn by each system in its
own look and also runs in a window on a computer, which is what Virtual Studio's emulator shows. A project of the
**Phone app** kind builds one package per family (`.apk`, `.qpa`, `.cab`) with its listing in 32-bit ARM and in ARM64,
from the studio or from the prompt with `sigma build --app <folder> --target droidix|qos|frames_pocket`, and
`sgpack publish` puts it in the Mirror. Its `app.manifest` has the app's name, version, maker, whether it is a game,
what it does, its icon's colour and drawing, and why it wants what it asks for.

## Ports, the web and databases

- **Ports**: a program opens a port, and others connect to it by address and port, with connections both ways and
  single messages, the same on one machine, on a network, across networks and across dimensions; `Process.Send` and
  `Channel` stay as shortcuts on top ([The Internet of the world](internet.md)).
- **`Http` and `Json`**: `Http.Serve(port)` with its routes in every method, `Http.Get`, `Http.Post` and the rest,
  `Json.Parse` and `Json.Stringify`; HTTPS with the network's certificate authority. Calls never hold the machine's
  tick ([The Internet of the world](internet.md)).
- **Midsoft Blazar**, `.blz` components mixing the browser's simple HTML with Σ#, run on the server; a "Blazar Web App"
  template in Virtual Studio, built by `sigma build` and installed as a service; it joins the language registry
  ([The Internet of the world](internet.md)).
- **`Iql.Connect`** with a connection string (`Server=mainframe.mesa-works.com;Database=shop`), `@parameters` against
  injection ([Databases](databases.md)).

## To build

- **Generics defined by the player** (classes and methods with type parameters), in version 4, with no cycle set.
  Σ# only has the built-in collections as generics. Σ, written in functions, has none.
- **`System.Robots`**, commanding J's Core's robots (queued tasks, with loops, conditions and sensing written in the
  program), designed now and built when J's Robotics exists.
