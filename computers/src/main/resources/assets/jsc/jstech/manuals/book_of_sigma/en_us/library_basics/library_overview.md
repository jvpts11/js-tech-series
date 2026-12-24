---
section: library_basics
order: 437
---
# The library, and the two languages

A program reaches the machine through the library. The library is a set of named types, and each type has members you call or read: Console prints on the terminal, File works on the disks, Time tells what the world's clock says, and Network reads what your network holds. You install nothing for it: it comes with the language, and this chapter explains it page by page.

Sigma and Sigma# share the library, but they do not reach the same part of it. Sigma# reaches all of it, sorted in namespaces such as System.IO and System.Sound, which a using line brings in ([](jsc:sigma_namespaces_using)). Sigma reaches a smaller part, called Standard, which the line use standard; brings in. Most of Standard is called by functions with short names, such as printf and fopen ([](jsc:standard_functions)).

Every type in Standard is one Sigma# also has, under its own namespace. So Console.PrintLine("hi") is the same call in both languages.

## Calling a member

Most types are used by their own name: you write the type, a dot and the member, such as Console.PrintLine("hi") or Time.Tick. A member with brackets is a call, which does something. One without them is a value, which you read.

Other members belong to an object, such as a file you opened or a bus you found. There you write the name of your variable instead of the type's: file.Close() closes the file held in the variable file. In the tables of this chapter, a member like that is written with its type's name in front, as FILE.Close().

{{table}} shows where to read about each part of the library.

Table: What is in the library

| To work with | Types | Read |
| --- | --- | --- |
| The terminal | `Console` | [](jsc:sigma_console) |
| Files and folders | `File, FILE, Path, Directory` | [](jsc:files_and_file_handles), [](jsc:folders_library) |
| Numbers, chance and time | `Math, Convert, Random, Time, Calendar, Stopwatch` | [](jsc:numbers_and_time), [](jsc:calendar_library) |
| Text and data | `StringBuilder, Regex, Json, Csv, Hash, Base64` | [](jsc:text_tools_library), [](jsc:data_library) |
| Collections | `List, Map, Queue, Stack, Set` | [](jsc:sigma_list_map), [](jsc:more_collections_library) |
| The computer itself | `Computer, Power, Thermal, Settings and others` | [](jsc:computer_info), [](jsc:library_readings) |
| Other programs, and threads | `Program, Process, Thread` | [](jsc:programs_and_processes), [](jsc:threads_and_locks) |
| The network | `Network, Operations, Iql, Mainframe, RemoteComputer, Port, Http` | [](jsc:library_network) |
| Devices and other mods | `Redstone, Speaker, Bus, CraftInterface, Gateway and others` | [](jsc:library_machine) |
| Windows | `Window, Button, Table and others` | [](jsc:library_windows) |
| Messages, flying and Teracoin | `EventLog, Channel, Navigation, Wallet, Miner` | [](jsc:library_reach) |

## Bringing names into a program

1. In Sigma, write use standard; at the top of the file. In Sigma#, write a using line for each namespace, such as using System.IO.\*;.
2. In Sigma#, below the using lines, write namespace, then a name of your own and a semicolon, such as namespace MyProgram;.
3. Write the entry point of your kind of program, as {{table}} shows.

{{table}} shows where a program starts:

Table: Where a program starts

| Kind of program | In Sigma | In Sigma# |
| --- | --- | --- |
| A console program | `int main(void)` | `static void Main()` |
| A resident program | The functions on_init, on_tick and on_stop | A class that implements IScript, with OnInit, OnTick and OnDestroy. |

The page [](jsc:sigma_entry_points) says which of the two you want. The two languages reach different names and are built by different compilers:

Table: The two languages

| Language | Names it reaches | Compiler | Source file |
| --- | --- | --- | --- |
| Sigma | Standard | `scc` | `.sg` |
| Sigma# | Every System and External namespace | `sgsc` | `.sgs` |

Beside Standard, Sigma has a library for each mod it can reach, brought in with use create;, use ae2;, use refined; and use cc;, and one for writing a system of your own, use kernel; ([](jsc:sigma_c_programs)). In Sigma#, those mods are the External namespaces.

## Versions

A version is the level of the language a build is held to. There are three, 1, 2 and 3, and 3 is the newest. A build that asks for no version is held to the one of your installed compiler, which is the newest unless the compiler is an old one.

The library grew with the versions, so this chapter says which names came in version 2 and which in version 3. A name with nothing said has been there since version 1. A build held to an older version refuses a newer name where it is written. The page [](jsc:sigma_projects) shows how to choose the version of a project.

## Names Sigma refuses

Sigma refuses some names that Sigma# has. The compiler says what to write instead.

Table: Names Sigma refuses

| Name | What to use instead |
| --- | --- |
| `List` | An array, and a count of your own beside it. |
| `Map` | Two arrays, or one array you search for the key. |
| `Thread` | Nothing: these machines run one thing at a time. |

A member that Sigma does not offer is refused too. The compiler lists the members the type does have, in alphabetical order, so you can pick one of them.

A member that fills in a variable of yours is written with the word out, as in Convert.TryInt(text, out n). Only Sigma# has that word, so no member that needs it can be called from Sigma.

> [!DEFINE] Namespace
> A group of types with a dotted name, such as System.IO. A using line brings it in, so its types can be written by bare name.

> [!DEFINE] Library
> The set of types and their members that a program can call, such as Console, File and Network.

> [!DEFINE] Member
> A method, value or event that belongs to a type.

> [!DEFINE] Version
> The level of the language a build is held to: 1 is the first level, and 3 is the newest.

> [!DEFINE] Standard
> The part of the library Sigma reaches, which offers fewer names than Sigma# has.

## If something goes wrong

> [!PROBLEM] The compiler says a name is in a namespace you did not bring in, and it asks for a using line.
> Add the using line it names at the top of the file: using System.IO.\*; for everything in the namespace, or using System.IO.Console; for one type. If the file is in Sigma, the type is one only Sigma# has.

> [!PROBLEM] The compiler says that 'System.IO' names a namespace.
> Write .\* after the namespace to bring in everything in it.

> [!PROBLEM] The compiler says that Sigma has no 'System' library, and that everything Sigma has is in Standard.
> Write the type by its bare name, as Console.PrintLine("hi"), with use standard; at the top. Or write the program in Sigma#.

> [!PROBLEM] The compiler refuses List, Map or Thread.
> Use the replacement in {{table:-1}}, or write the program in Sigma#, which has all of them. Threads have their own page ([](jsc:threads_and_locks)).

> [!PROBLEM] The compiler refuses a member that Sigma does not offer.
> Use one of the members the compiler lists in its message.

> [!PROBLEM] The compiler says that a name needs Σ# 2, or Σ# 3, and that this project is an older one.
> Hold the project to the newest version in its settings, or write the program without that name. When the compiler itself is older, update its package ([](jsc:sigma_installing)).

> [!SEE] jsc:sigma_first_program, jsc:sigma_reading_an_error
