---
section: sigma_start
order: 410
---
# The editors

You write a Sigma program in a text editor. Six programs open Sigma code: the Editor, vim, Emacs, Virtual Studio, Virtual Studio Code and Exposure. They differ in where they run and how much they help you.

{{table}} shows where each editor runs.

Table: Where each editor runs

| Program | Where it runs | Disk and memory |
| --- | --- | --- |
| Editor | Every desktop | Comes preinstalled |
| vim | The terminal of every system | 8 MB of disk, 4 MB of memory |
| Emacs | The terminal of every system, split so the source and what the compiler said are read together | 24 MB of disk, 12 MB of memory |
| Virtual Studio | Frames only | 512 MB of disk, 256 MB of memory |
| Virtual Studio Code | Frames, Linux, the BSDs, Solarix, PK-UX and Quince's systems | 128 MB of disk, 48 MB of memory |
| Exposure | Frames, Linux, the BSDs, Solarix, PK-UX and Quince's systems | 192 MB of disk, 64 MB of memory |

The memory in the table is what each takes on a Legacy computer; as every program does, it takes twice as much on each era after it.

vim and Emacs take over the terminal they were started from, so they work where there is no desktop, on computers of every era from Vintage on. Each has a page of its own for its keys ([](jsc:vim), [](jsc:emacs)). Virtual Studio, Virtual Studio Code and Exposure are installed like any other program ([](jsc:programs)). All three need a Legacy computer or later. On Frames, they also need Frames XP or later.

Which one should you pick? On a Vintage computer, vim or Emacs. On Frames, Virtual Studio does the whole job alone, projects included. On any other desktop, Virtual Studio Code is the light one to write a program in, and Exposure the one to keep many programs in.

{{table}} shows what each needs beside it to build and run a program.

Table: What each editor needs to build and run

| Program | What you install beside it |
| --- | --- |
| Editor, vim and Emacs | The compiler of your language. You compile and run at the prompt; Emacs also compiles with M-x compile. |
| Virtual Studio | Nothing: it builds by itself, and what it builds runs by its name. |
| Virtual Studio Code and Exposure | The compiler of your language and the Sigma Runtime, as they type their commands at the terminal ([](jsc:sigma_installing)). |

## Virtual Studio

Virtual Studio, by Midsoft, is the whole Sigma# workshop in one window, and it runs on Frames only. It works with projects and solutions, and it is the one editor that says what a call will cost before you write it. You can read about it in [](jsc:virtual_studio).

> [!DEFINE] solution
> A folder that groups several projects, with one file that lists them.

```drawing jsc:desktop 97 Virtual Studio's Start Window on Frames 10.
{"system":"jsc:frames_10","windows":[{"program":"jsc:virtual_studio","x":10,"y":6,"w":360,"h":226}],"zoom":1.3}
```

{{table}} shows the keys of Virtual Studio.

Table: Keys of Virtual Studio

| Key | What it does |
| --- | --- |
| `F5` | Builds the startup project for the debugger and starts debugging, or goes on to the next breakpoint ([](jsc:sigma_debugging)). |
| `Ctrl+F5` | Start without debugging: builds the startup project, then runs it at the terminal. |
| `Ctrl+Shift+B` | Builds, in turn, each project of the solution that makes a program, a package or a system, and shows the output in the Output tab; with no solution, builds the open file. |
| `Ctrl+Shift+N` | Opens the New Project wizard. |
| `Ctrl+S` | Saves the file. |
| `Ctrl+F` | Finds text in the file. |
| `Ctrl+G` | Goes to a line. |
| `Ctrl+W` | Closes the tab. |
| `Ctrl+.` | Implements an interface. |
| `Ctrl+Backtick` | Opens the terminal, ready for typing. |
| `Ctrl+Space` | Shows the completions, if they are turned on. |

The Start Window of Virtual Studio keeps your recent projects between sessions. New Project offers every shape of project in a list that scrolls. In both languages: Console App, Desktop App, Script, Service, Class Library, Package, Operating System and Empty Project. In Sigma# only: Blazar Web App, Blazar Component Library and Phone App. The Properties of a project have the pages Application, Build, Memory, Debug and References. Build writes the program into `bin\Debug` or `bin\Release`, and Clean deletes both. The whole tour is in [](jsc:virtual_studio).

## Virtual Studio Code

Virtual Studio Code, also by Midsoft, is a light editor with the terminal built in, so you can write, compile and run without leaving it.

> [!DEFINE] Virtual Studio Code
> A light editor with a terminal built in, where you write, compile and run a program in one window.

Table: Keys of Virtual Studio Code

| Key | What it does |
| --- | --- |
| `F5` | Start Debugging: builds the open file for the debugger and starts it under the debugger ([](jsc:sigma_debugging)). |
| `Ctrl+F5` | Run File: builds the file, then types sigma run at the terminal, with the listing in the build folder. With a folder open, it builds the folder's program into its bin folder and starts it. |
| `Ctrl+Shift+B` | Build File: saves the file, then types the compiler's command, which writes its listing to the build folder. |
| `Ctrl+Shift+P` | Opens the command palette, which lists every command with its key. |
| `Ctrl+Shift+M` | Switches the bottom panel between Problems and the terminal. |
| `Ctrl+P` | Goes to a file by its name. |
| `Ctrl+G` | Goes to a line. |
| `Ctrl+F` | Finds text in the file. |
| `Ctrl+O` | Picks a folder to open as the workspace. |
| `Ctrl+S` | Saves the file. |
| `Ctrl+,` | Opens the settings. |
| `Ctrl+W` | Closes the tab. |
| `Ctrl+.` | Implements an interface. |
| `Ctrl+Backtick` | Moves to the terminal. |
| `Ctrl+Space` | Shows the completions. |

A folder you open becomes the workspace, and Run builds the folder's program and starts it. Select Language Mode sets the language a file is read in. Click the language in the status bar, press Ctrl+K and then M, or find it in the command palette.

## Exposure

Exposure, by the Daylight Foundation, compiles every program in a folder at once, so a change shows what else it broke. It offers nothing while you type, and that is its trade.

> [!DEFINE] Exposure
> An editor that compiles every program in a folder at once, so you see what else your change broke.

{{table}} shows the keys of Exposure.

Table: Keys of Exposure

| Key | What it does |
| --- | --- |
| `F5` | Surveys the folder: it asks for every program in it at once and lists the problems. |
| `F6` | Saves, compiles and runs the file at the terminal, with the listing written beside the source file. |
| `F11` | Run As: with a project picked in the Package Explorer, builds it into its bin folder and starts it in the Console. |
| `Ctrl+N` | Makes a new file. |
| `Ctrl+O` | Opens a file by its name. |
| `Ctrl+S` | Saves the file. |
| `Ctrl+W` | Closes the tab. |
| `Ctrl+.` | Implements an interface. |

The window of Exposure shows PROBLEMS, a count of the problems the survey found, WHAT THE COMPILER SAID, the compiler's own words about the problem, and CONSOLE, where a program you run writes. The Rebuild all button compiles everything again.

Its New Project wizard shows a tree of the kinds of project in both languages. The workspace holds projects, each with its src, res and bin folders. The Package Explorer lists them, and a project's menu has Run As, Build Project and Clean, which removes the project's bin folder and what was built into it.

## Which program opens a file

Double-click a file, and the first program in its row that is installed opens it.

Table: Which editor opens which file

| File | Opened first by |
| --- | --- |
| `.sgs and .sg` | Virtual Studio Code, then Virtual Studio, Exposure and the Editor |
| `.asm` | The Sigma runtime, which runs it, then Virtual Studio Code and the others |
| `.sgsproj, .sgproj and .sln` | Virtual Studio, then the Editor |
| `.txt, .cfg, .csv, .cmd and .log` | The Editor |

## If something goes wrong

> [!PROBLEM] Virtual Studio Code says the file is not a program to build.
> Open a file that ends in .sg or .sgs, then press [[Ctrl]]+[[Shift]]+[[B]] or [[Ctrl]]+[[F5]].

> [!PROBLEM] The terminal of Virtual Studio Code or Exposure does not know scc, sgsc or sigma.
> The compiler or the runtime is not installed on this computer. Install it ([](jsc:sigma_installing)).

> [!PROBLEM] "No project to start: none builds a listing" appears in Virtual Studio.
> Choose a startup project in the solution, one that builds a program.

> [!PROBLEM] Exposure says the file is not a program to run.
> Open a Sigma source file, which ends in .sg or .sgs.

> [!SEE] jsc:sigma_projects, jsc:sigma_compile
