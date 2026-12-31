---
section: sigma_start
order: 409
---
# Running programs

A listing is ready to run, and there are two ways to do it: with the sigma command, or by the program's own name. The sigma command comes with the Sigma Runtime ([](jsc:sigma_installing)). It starts the program, shows you the list of running programs, and lets you stop one again.

{{table}} shows the sigma command.

Table: The sigma command

| Command | What it does |
| --- | --- |
| `sigma run <file> [--heap <n>M] [arguments]` | Starts a program. The word start does the same. |
| `sigma run [folder] [--heap <n>M] [-- arguments]` | Builds every source of a folder as one program and starts it. With no name, the folder you are in. |
| `sigma build <source> [--isa <isa>[,<isa>...]]` | Builds a program for one instruction set, or for several at once ([](jsc:sigma_compile)). |
| `sigma stop <id>` | Stops a running program. The word kill does the same. |
| `sigma log <id>` | Shows the last lines a running program printed, up to 200. |
| `sigma ps` | Lists the running programs. The word list does the same, and so does sigma alone. |

## Running a program

1. Compile the source file, or have a listing ready.
2. Type sigma run hello.asm and press [[Enter]]. What the program prints appears under your line.
3. If it stays up, type sigma ps to see the program in the list.
4. Type `sigma stop` and the id from the list to stop it.

A program that starts at a Main, or at main in Sigma, holds the terminal until it ends: what you type goes to it, and the prompt comes back when it returns. Press [[Ctrl]]+[[C]] to stop one that does not. A program that stays up runs in the background instead, and gives the prompt back at once ([](jsc:sigma_entry_points)).

Table: The files sigma run takes

| File ending | What happens |
| --- | --- |
| `.asm` | A listing. The runtime starts it. |
| `.sgs or .sg` | A source file. The runtime compiles it first, then runs it. |
| Any other ending | Refused: "hello.txt is not a Σ# program". |

When you run a source file, the runtime compiles it first, for this computer's own processor and with the newest language version. It writes no listing, and the settings of a project do not apply to that compile.

## A program in several files

A source file is compiled alone, so one that uses a class of another file does not build by itself, and the runtime says so. Go to the program's folder and type sigma run with nothing after it: every source there is built together, and the program starts. From somewhere else, give the folder's name, as sigma run game. How to split a program into files is in [](jsc:sigma_namespaces_using).

To hand arguments to a program started this way, write them after two dashes: sigma run -- hard night.

## Running a program by its name

A computer also runs a program when you type its name, with no runtime and no sigma command. This is how a Vintage computer runs what scc compiled, and how any computer runs a program that sigma build or Virtual Studio built.

Table: Running hello by its name

| System | What you type |
| --- | --- |
| MC-DOS, MC-NET and Frames | `hello`, for hello.exe or hello.asm in the folder you are in |
| Linux, the BSDs and the other Unix systems | `./hello`, for hello or hello.asm in the folder you are in |
| Quince | `./hello`, for hello.app or hello.asm in the folder you are in |

The words after the name are the program's arguments. It gets the default memory, as only sigma run takes --heap.

## The checks before it starts

Before a listing starts, the computer makes three checks. It checks that the listing fits the computer's instruction set, or that the computer has a translator for it, which runs it more slowly ([](jsc:processors)). It checks the listing's assembly version, which is refused when it is too old or too new. And it checks that the memory of the program fits in the free memory of the computer.

A running program gets its own memory, called the heap. The heap is measured in megabytes, and you set it with --heap.

> [!DEFINE] heap
> The memory a running program is given, measured in megabytes.

```table
{"caption": "The heap", "heads": ["Setting", "Value"], "rows": [[{"words": "Default"}, {"amount": 1, "unit": "MB"}], [{"words": "Largest possible"}, {"words": "64 MB. A larger request is cut to 64 MB, with no message."}], [{"words": "Writing it"}, {"words": "--heap 16M, --heap 16MB and --heap 16 all mean 16 megabytes."}]]}
```

A value that is not a number counts as zero, and zero gives the default. A --heap that is the last word is not a setting: it goes to the program as an argument.

From the Transition era on, each running program also takes a few megabytes of the computer besides its heap: 2 MB on a Transition computer, 4 MB on a Standard one and 8 MB on an Advanced one.

Everything after the file, except --heap and its number, goes to the program. A program reads these words with Program.Args ([](jsc:programs_and_processes)). From version 2, a Sigma# program can also take them as a string array in Main.

## The list of running programs

{{table}} shows what sigma ps shows.

Table: What sigma ps shows

| Column | What it shows |
| --- | --- |
| id | The number that sigma stop takes. |
| name | The name the program gave itself, or its file's, cut to 20 characters, with a ~ when it is cut. |
| state | running, parked (it waits for something outside it), finished, halted (it stopped on a mistake), or input (it waits for the keyboard). |
| memory | The memory the program holds, out of the heap it was given, in KB (or in bytes when it is under 1,024). |

With no program running, the list says so. Here is that answer:

```session
{"lines": [{"prompt": "player@pc:~$ ", "text": "sigma ps", "typed": true}, {"text": "no Σ# programs are running"}], "look": "jsc:guide/terminal/bash", "title": "Ubuntu"}
```

Stopping a program answers stopped with its id, such as "stopped 1000". An id that is not running answers "sigma: nothing is running as 1000".

The full page of the sigma command follows.

```command
id: jsc:command/linux/sigma
```

## If something goes wrong

> [!PROBLEM] "hello.asm: 16 MB will not fit in 8 MB of free memory" appears.
> Lower the --heap value, stop another program with sigma stop, or free memory on the computer.

> [!PROBLEM] "built for x86; this machine is IA-16" appears.
> Write the program in Sigma and build it with scc, or run the listing on a Legacy computer or later.

> [!PROBLEM] A message names the listing's assembly version and the version this runtime reads.
> Compile the source file again, with the compiler that is installed.

> [!PROBLEM] "hello.txt is not a Σ# program" appears.
> Run a file that ends in .asm, .sgs or .sg.

> [!PROBLEM] sigma run hello.sgs answers with an error of the compiler, and says how many more there are.
> The source does not compile. Compile it with sgsc or scc to read every error it has, and fix them.

> [!PROBLEM] The prompt does not find the program, though its file is there.
> On a Unix system, write ./ before the name. Everywhere, go to the program's folder first with cd.

> [!SEE] jsc:sigma_running, jsc:sigma_compile
