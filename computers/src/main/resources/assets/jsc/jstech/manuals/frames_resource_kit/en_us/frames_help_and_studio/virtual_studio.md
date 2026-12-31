---
section: frames_help_and_studio
order: 226
---
# Virtual Studio

Virtual Studio is the workshop for Sigma# programs, in one window. You open a solution or a folder, write the sources, build them, and start the program. It writes Sigma too. The languages themselves are in the Book of Sigma ([](jsc:book_of_sigma)).

It is an installable program, by Midsoft, for Frames XP or newer. It comes on a DVD: you find the disc in the abandoned buildings of the Standard era ([](jsc:abandoned_buildings)), or buy it from an Expert Programmer ([](jsc:computer_villagers)). With a Mirror that holds it, pckmgr install virtualstudio does as well ([](jsc:programs)). It needs 512 MB of free disk space, and on a Legacy computer it holds 256 MB of memory while it is open, and more on each newer era.

Either way its installer asks which kinds of work you want: programs in Sigma#, network jobs, Blazar sites, HTTP services, phone apps, games. Tick the ones you will use. The New Project window offers only what you ticked, and running the installer again adds the rest ([](jsc:programs)).

It needs nothing else: it builds by itself, with no compiler installed, and a program it built runs by its name.

## Opening your work

Virtual Studio opens on its Start Window. {{table}} shows its cards.

Table: The Start Window cards

| Card | What it opens |
| --- | --- |
| Open a project or solution | A .sln file on this machine. |
| Open a local folder | Any folder of programs. |
| Open a file | One .sgs or .sg file, with no project. |

Virtual Studio opens .sln, .sgproj, .sgsproj, .sg, .sgs and .asm files.

The Start Window keeps your recent projects between sessions. It groups them by when you opened them: Today, Yesterday, Earlier this week and Older.

## Starting a project

Create a new project, or press [[Ctrl]]+[[Shift]]+[[N]], to open the New Project wizard. It lists every shape of program in both languages, Sigma# and Sigma, in a list that scrolls. You can search the list, and filter it by language, platform and kind.

Table: The shapes of project

| Shape | What it is |
| --- | --- |
| Console App | A program with a Main that runs at the terminal it was started from, prints as it goes, and is gone when it returns. |
| Script | A program that stays up: it is set up once, called every tick, and told when it is stopped. |
| Blazar Web App | A site this computer serves, made of Sigma# components ([](jsc:blazar_sites)). |
| Blazar Component Library | Components shared by Blazar sites. |
| Class Library | Classes shared by other projects. It has no entry point of its own and compiles into theirs. |
| Desktop App | A program with its own window, buttons and lists, started from the Start menu or the desktop. |
| Service | A program that runs in the background from boot, with no window, started and stopped from Services. |
| Phone App | An app for telephones and tablets, which you try here in an emulator ([](jsc:sigma_phone_apps)). |
| Package | Wraps other projects into one package that the package manager installs, with its icon and shortcuts. |
| Operating System | A system of your own: it builds a system image and the files that install it. |
| Empty Project | A project with no files in it, for starting from nothing. |

## Properties

Open the Properties of a project from the Solution Explorer. It has five pages: Application, Build, Memory, Debug and References.

Table: The pages of Properties

| Page | What it holds |
| --- | --- |
| Application | The project's Kind, what its Output is, the Output folder, the memory it asks for, and its Icon. |
| Build | The platform target, and the language version the project is held to. A library has no platform of its own, so it shows neither. |
| Memory | The most the program may take of the free memory: the machine's default, or one of the sizes the buttons offer. |
| Debug | What the Debug build defines, and the symbols of the project's own. The box beside Start chooses Debug or Release. |
| References | The projects this one uses. |

## Building and starting

1. Press [[Ctrl]]+[[Shift]]+[[B]] to build the solution.
2. Read the result: it says Build succeeded, or Build failed with the number of errors.
3. Press Start to run the startup project with the memory it asks for. [[Ctrl]]+[[F5]] starts it without the debugger. [[F5]] starts it under the debugger ([](jsc:sigma_debugging)).

Build writes each program into the folder `bin\Debug` or `bin\Release` of its project, by the box beside Start. A build takes the time the computer's processors need ([](jsc:sigma_compile)). Meanwhile the bar at the foot turns violet and fills, the Solution Explorer ticks each source the compiler is through with and marks the one it is on, and Cancel build stands where Start was.

A project with nothing changed since its last build is kept as it is, and so is a library that others use, which makes the next build shorter. Clean Solution deletes what every project built, in both folders, and Rebuild Solution builds every one again, changed or not. When a Package project builds, it packs each project it references. If it references none, Virtual Studio says that it wraps no project and asks you to add a reference.

An Empty Project builds only a library of its sources, so Start has nothing to run. When the project has a Main, a bar over the editor says so and offers Make it a Console App. Press it, and the project becomes a program Start can run.

In a Blazar project, opening a style sheet such as Site.css shows a preview beside the code: one of the site's pages, as a browser would draw it with the sheet as you write it. Words of its own stand where the site would put your data. The preview takes the page you looked at last, and the wheel scrolls it ([](jsc:styling_a_site)).

```table
{"caption": "Keys in Virtual Studio", "heads": ["Key", "What it does"], "rows": [[{"literal": "Ctrl+Shift+N"}, {"words": "Opens the New Project wizard."}], [{"literal": "Ctrl+Shift+B"}, {"words": "Builds the solution."}], [{"literal": "Ctrl+S"}, {"words": "Saves the file."}], [{"literal": "Ctrl+F"}, {"words": "Finds text."}], [{"literal": "Ctrl+G"}, {"words": "Goes to a line."}], [{"literal": "F5"}, {"words": "Builds the startup project and starts it under the debugger, or goes on from a breakpoint."}], [{"literal": "Ctrl+F5"}, {"words": "Builds the startup project and runs it without the debugger."}], [{"literal": "Ctrl+W"}, {"words": "Closes the current tab."}], [{"literal": "Ctrl+."}, {"words": "Implements an interface."}], [{"literal": "Ctrl+`"}, {"words": "Opens the terminal, ready for typing."}], [{"literal": "Ctrl+Space"}, {"words": "Shows the completions, if they are turned on."}]]}
```

The list of what can follow a name says what each call costs the program, before you write the line. The Book of Sigma explains the editors ([](jsc:sigma_editors)).

> [!DEFINE] Solution
> A folder that groups projects. It has a file that ends in .sln.

> [!DEFINE] Project
> One program's source files, and the project file that says what to build.

> [!DEFINE] Template
> A starting point for a new project, offered by the New Project wizard.

> [!DEFINE] Build
> Turning the sources into a program. Start builds the startup project, then runs it.

## If something goes wrong

> [!PROBLEM] Virtual Studio cannot be installed on Frames 95.
> It needs Frames XP or newer ([](jsc:frames_xp)).

> [!PROBLEM] The disk has less than 512 MB of free space when you install it.
> Free up room for 512 MB, or put in a bigger disk ([](jsc:disks)), then install it.

> [!PROBLEM] A balloon says "Low on memory".
> The memory is past nine tenths. Close other programs, or add memory, before the system runs out and goes down ([](jsc:frames_memory)).

> [!PROBLEM] The result says Build failed.
> Fix the errors the build reports, then press [[Ctrl]]+[[Shift]]+[[B]] again.

> [!SEE] jsc:book_of_sigma, jsc:sigma_editors
