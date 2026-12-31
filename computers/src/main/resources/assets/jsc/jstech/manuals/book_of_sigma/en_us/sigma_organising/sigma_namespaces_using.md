---
section: sigma_organising
order: 421
---
# Namespaces and using

Every type of a Sigma# program belongs to a namespace, which is a name that groups types. A file declares its namespace with one line before its types, such as namespace Shop;. Every type in the file then belongs to that namespace, so two programs can each have a type called Till without a clash. When you write a program, the first lines tell the compiler where the types it uses come from.

A program written in Sigma has no namespaces or using lines: it writes use standard; to reach the library of Sigma ([](jsc:sigma_c_programs)).

The library is grouped into namespaces as well. A program that wants a library type writes a using line at the top of the file, before the namespace line. A line for a whole namespace ends in a star, and one for a single type does not: using System.IO.\*; brings in everything in System.IO, and using System.IO.Console; brings in one type only. A star reaches the namespaces under it too, so using System.\*; alone brings in the whole of System.

```sgs Ping.sgs
using System.IO.*;

namespace Garage.Tools;

class Ping
{
    static void Main() { Console.PrintLine("up"); }
}
```

{{table}} shows the namespaces you will meet.

Table: Namespaces you will meet

| Namespace | Holds |
| --- | --- |
| `Standard` | The library of Sigma, which Sigma# also has: Console, File, Math, Script and more. |
| `System` | Action, Func, IScript and the exceptions. |
| `System.IO` | Console, File, Path and Directory. |
| `System.Utils` | Math, Convert, Random, Time, Calendar and Stopwatch. |
| `System.Text` | StringBuilder, Regex, Json and other tools for text. |
| `System.Collections` | List, Map, Queue, Stack and Set. |
| `System.Machine` | Computer, Redstone and what the machine reads of itself. |
| `System.Network`, `System.Operations` | The network, its other computers, its buses and its Operations. |
| `System.Execution`, `System.Threading` | Program, Process and Thread. |
| `System.UI`, `System.Sound` | Windows and their widgets; beeps, tunes and songs. |
| `External.Create` and the other `External` names | What other mods add, each only with its mod installed. |

The [library chapter](jsc:sigma_library) describes them all. You need not learn them by heart: when a type is not brought in, the compiler names the line to add.

A type that the program declares itself wins over a library type with the same name. A full name, such as System.IO.Console.PrintLine("hi"), works in Sigma# without a using line, and Sigma refuses full names.

When your own program has several namespaces, a file brings in another one of yours with using as well, as in using Tools.\*;.

Table: The start of a new project

| Project | Header lines |
| --- | --- |
| Sigma# console program | `using System.IO.*; then namespace, then the class` |
| Sigma# script | `using System.*; and using System.IO.*; then namespace, then the class` |
| Sigma console program | `use standard; then int main(void)` |
| Sigma script | `use standard; then on_init and on_tick` |

## A program in several files

When a program grows, split it. Put each class in a file of its own, named after the class, so that Map.sgs holds Map and Player.sgs holds Player. There is nothing to import or include from one file to another: the files that declare the same namespace see each other's classes as if they were one file. What one class uses of another has to be public, since a member written with no word of access is private. Only one of the files has a Main.

Then build the files together. {{table}} shows the ways.

Table: Building several files into one program

| Command | What it builds |
| --- | --- |
| `sigma build` | Every source of the folder you are in, or of its src folder. |
| `sgsc Main.sgs Map.sgs Player.sgs` | The files you name. |
| Virtual Studio | Every file of the project ([](jsc:sigma_projects)). |

The command sigma run compiles only the file you name. For a program of several files, build it first, and run the program that the build made ([](jsc:sigma_run)). And since sigma build takes every source it finds in the folder, keep your trials in another folder.

## If something goes wrong

> [!PROBLEM] The compiler does not know a class that stands in another file.
> The files were not built together, or they are in different namespaces. Build the folder with sigma build, and look at the namespace line of both files.

> [!PROBLEM] The compiler says 'Console' is in System.IO; add 'using System.IO.\*;' or 'using System.IO.Console;' at the top of the file.
> Add that using line at the top of the file.

> [!PROBLEM] The compiler says 'System.IO' names a namespace.
> Write 'using System.IO.\*;' to bring in everything in it, or name one of its types.

> [!PROBLEM] The compiler says every type is in a namespace.
> Write a namespace line above your first type, such as namespace Shop;.

> [!PROBLEM] The compiler says a using has to come before the namespace and the types.
> Move the using line above the namespace line.

> [!PROBLEM] The compiler refuses using in Sigma, and calls the file the old Σ.
> Write use standard; instead, which brings in everything that Sigma has. Or, if the file is written in classes, rename it to end in .sgs and build it with sgsc.

> [!SEE] jsc:sigma_entry_points, jsc:sigma_library
