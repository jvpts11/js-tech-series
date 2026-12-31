---
section: sigma_start
order: 411
---
# Projects and versions

A project keeps the files of one program together, with the settings that build it. You need one when a program grows past a single file, uses a library of your own, or is meant to be packed for others. Virtual Studio makes projects and builds them ([](jsc:virtual_studio)). A single file needs none: sgsc or scc builds it as it is.

When you make a project, its settings live in the project file, a text file in the project folder. The file of Sigma# is named NAME.sgsproj, and the file of Sigma is named NAME.sgproj.

Each line of the file holds one setting, as a key, a colon and a value. A line written in another way is skipped. Virtual Studio writes them for you, from the New Project wizard and the project's Properties.

Table: What a project file holds

| Key | What it holds |
| --- | --- |
| `name` | The project's name. |
| `kind` | One of console, script, library, empty, desktop, service, package, system, web_app or phone_app. |
| `language` | jsc:sigma for Sigma, jsc:sigma_sharp for Sigma#, or jsc:blazar for a Blazar site. |
| `source` | One line for each source file, relative to the project folder. |
| `reference` | One line for each library project it uses. |
| `entry` | The listing it builds, such as build/NAME.asm. Empty for a library. |
| `platform` | The instruction set it builds for, such as jsc:x86. |
| `langversion` | The language version it is held to. Written only when set. Without it, the project follows the installed compiler. |
| `define` | One line for each symbol the project defines for its directives ([](jsc:sigma_directives)). The Debug build defines DEBUG by itself. |
| `heap` | The memory the program asks for, in megabytes. Written only when set. |
| `icon` | The picture a program of the project wears. Written only when set. |

## The kinds of project

The kind tells Virtual Studio what to build. The New Project wizard shows them by name.

Table: The kinds of project

| In the wizard | In the file | What it makes |
| --- | --- | --- |
| Console App | `console` | A program that runs at the terminal and returns. |
| Script | `script` | A program that stays up, called every game tick. |
| Desktop App | `desktop` | A program with a window of its own, on a desktop. |
| Service | `service` | A program that runs in the background from boot, with no window. |
| Class Library | `library` | Classes shared by other projects, with no start of its own. |
| Blazar Web App | `web_app` | A site a server serves to the browsers of its network, in Sigma# only ([](jsc:blazar_sites)). |
| Blazar Component Library | `library` | Components shared by Blazar sites, in Sigma# only. |
| HTTP Service | `service` | A service that answers requests on a port, for other programs and other networks, in Sigma# only ([](jsc:http_library)). |
| Game | `desktop` | A window that draws itself many times a second, with something in it to click, in Sigma# only. |
| Phone App | `phone_app` | A portable's app, in Sigma# only ([](jsc:sigma_phone_apps)). |
| Package | `package` | One package of the projects it references ([](jsc:sigma_sharing)). |
| Operating System | `system` | A system image of your own ([](jsc:system_os_library)). |
| Empty Project | `empty` | Nothing yet: a project with no files in it. |

Sigma draws no windows, so a Desktop App written in it prints at a terminal, as a console program does.

A solution keeps its projects together, one folder for each project. Its file, which ends in .sln, lists each project by its path, and it names the startup project, the one that Start runs. When it names none, Start uses the first project that can run.

A project builds for one instruction set, which you choose in the popup named Platform target, on the Build page of its Properties. The other pages are Application, with the kind, the output, the output folder, the memory and the icon; Memory; Debug; and References ([](jsc:virtual_studio)).

The program a build makes goes to `bin\Debug` or `bin\Release` in the project folder, by the box beside Start. A Debug build carries what the debugger reads ([](jsc:sigma_debugging)), and a Release build is the one to give to others.

## Language versions

> [!DEFINE] langversion
> The language version a project is held to. Version 1 is the first language, and version 3 is the newest.

> [!DEFINE] held
> The version a build really uses: the lower of the project's langversion and the version of the installed compiler.

Sigma and Sigma# share their version numbers. Sigma 3 and Sigma# 3 came together, so a project has a single number for both.

Table: What each version brought

| Version | What it brought |
| --- | --- |
| 1 | The first release. |
| 2 | The types for the buses, the crafting network, redstone and sound, such as Bus and CraftInterface; more widgets, such as Table and Chart; most of the old names; a Main that returns an int and takes the arguments; and Random in Sigma. |
| 3 | const, goto, the directives and pointers in both languages, and with pointers Sigma's arrays and its text; exceptions, tuples and more forms in Sigma#; and a much larger library ([](jsc:sigma_version_three)). |

A version only adds: a program written for an older one builds the same in a newer one. Hold a project to an older version only when it has to build on a computer whose compiler is older.

## Setting the language version

1. Open the Properties popup of the project in Virtual Studio, and choose the Build page.
2. Find the row Language version.
3. Press the Default button to follow the installed compiler, or press a numbered button to hold the project to that version.

Under the buttons, Virtual Studio explains the choice. "Default follows the installed compiler (sgsc 3.0)." is the first hint. "A lower version refuses what came after it:" is the second. After you choose a number, the popup says "Written to the project as langversion" with that number.

Choosing Default removes the langversion line from the project file. Your build then uses the installed compiler's version. With a number, your build uses the lower of that number and the installed compiler's version.

On the command line the project file is not read. The option --lang sets the version for one compile ([](jsc:sigma_compile)). The sigma run command on a source file uses the newest version, not the project's.

## If something goes wrong

> [!PROBLEM] "'puts' needs Σ# 2; this project is Σ# 1" appears.
> Set the project's Language version to Default, or to version 2 or later.

> [!PROBLEM] "'pointers' needs Σ 3; this project is Σ 2" appears, on an array or a text of a Sigma program.
> Sigma's arrays live in memory, which came with version 3. Set the Language version to Default, or to version 3.

> [!PROBLEM] "this compiler knows Σ# 1 at most; Σ# 2 needs a newer one" appears.
> Update the compiler package, or use a lower version after --lang.

> [!PROBLEM] "'4' is not a version of Σ#; there are 1 to 3" appears.
> Use 1, 2 or 3 after --lang.

> [!SEE] jsc:sigma_sharing, jsc:sigma_compile
