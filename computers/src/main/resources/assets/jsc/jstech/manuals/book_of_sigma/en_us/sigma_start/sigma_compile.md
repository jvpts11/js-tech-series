---
section: sigma_start
order: 408
---
# Compiling with sgsc and scc

Compiling turns your source file into a listing that a computer can run. You compile on the command line with the compiler of your language: sgsc for Sigma#, and scc for Sigma. Each comes in a package of its own name, which you install first ([](jsc:sigma_installing)).

{{table}} shows the two compilers.

Table: The two compilers

| Command | Language | Instruction set by default |
| --- | --- | --- |
| `sgsc` | Sigma# | `x86` |
| `scc` | Sigma | `IA-16` |

Both commands take the same options. Type the command with no file, and it shows its usage line.

```session
{"lines": [{"prompt": "player@pc:~$ ", "text": "sgsc", "typed": true}, {"text": "usage: sgsc <file.sgs> [more.sgs ...] [-o <out.asm>] [--arch <isa>] [--lang <version>]"}], "look": "jsc:guide/terminal/bash", "title": "Ubuntu"}
```

Name several files after the command, and they are built together, as one program.

{{table}} shows the options of sgsc and scc.

Table: The options of sgsc and scc

| Option | What it does |
| --- | --- |
| `-o <file>` | Names the listing it writes; without it, the listing takes the first source file's name with .asm in place of its ending. |
| `--arch <isa>` | Builds for an instruction set, named as the page on processors names it, such as IA-16, x86, x86-64, PowerPC or ARM64, in any letter case; without it, the language's default applies. |
| `--lang <version>` | Holds the build to a language version, from 1 to 3; without it, the newest version the installed compiler knows is used. |
| `--debug` | Builds for the debugger: the listing carries the lines it reads, and DEBUG is defined ([](jsc:sigma_debugging)). |

The full page of each compiler follows.

```command
id: jsc:command/linux/sgsc
```

```command
id: jsc:command/linux/scc
```

A successful compile prints the compiler's name and version first, then how the build goes, and at last what it wrote. Here it compiles a file called hello.sgs:

```session
{"lines": [{"prompt": "player@pc:~$ ", "text": "sgsc hello.sgs", "typed": true}, {"text": "Σ# Compiler 3.0"}, {"text": "Building on 8 cores at 4.0 GHz"}, {"text": "[1/1] hello.sgs               1.0 s"}, {"text": "[####################] 100%"}, {"text": ""}, {"text": "sgsc: wrote hello.asm"}, {"text": "run it with: sigma run hello.asm"}], "look": "jsc:guide/terminal/bash", "title": "Ubuntu"}
```

The number in the first line is the version of the compiler installed on your computer, and its first digit is the newest version of the language it builds. The newest package is version 3.0.

Compiling does not run the program. The last line says how to run it: with the sigma command, or by its name on a Vintage computer ([](jsc:sigma_run)).

A listing is text, so you can open it and read it a line at a time. One longer than 32,767 characters is kept packed instead: it runs the same, but there is nothing to read in it.

## How long a build takes

A build takes time, as any work of the computer does: from one second to twenty. More source takes longer, a faster processor takes less, and a build for release, which is worked over to run fast, takes longer than one for the debugger. The studios take the same time as the prompt for the same sources on the same computer.

While it lasts the compiler holds the terminal and some of the computer's memory. Each source has its line, with the second it was done at, over a bar that says how much is left. [[Ctrl]]+[[C]] stops it, and nothing is written.

## When the source has an error

The compiler prints each error on a line of its own, such as hello.sgs(3,5): error S2001: expected ';' but found 'x'.

Table: How an error reads

| Part | What it means |
| --- | --- |
| hello.sgs | The source file that has the error. |
| (3,5) | The line and the column where the problem is. |
| error CODE: message | The kind of message, a code that names the problem, and its words. |

A warning looks the same, but it says warning instead of error, and it is shown in dim text. When the build fails, the compiler prints the number of errors last, such as "sgsc: 1 error, nothing was written". You get no listing from a failed build. The first error is the one to fix first: the ones after it often come from it. Each code is explained in [](jsc:sigma_errors).

## Building with sigma build

The runtime has a build command of its own, sigma build, which does more than a compiler. The source's ending names the language, and with no source it builds the sources of the folder you are in, or of its src folder.

It writes a program, not a listing: `bin\Debug\hello.exe` on MC-DOS and Frames, `bin/Debug/hello` on Linux and the other Unix systems, `hello.app` on Quince. A program runs by its name and needs no runtime.

Table: The sigma build command

| Command | What it does |
| --- | --- |
| `sigma build <source> [-o <out.asm>] [--isa <isa>[,<isa>...]] [--lang <version>]` | Builds a source file for the instruction sets named, or for its language's default with no --isa. The source's ending names the language. |
| `sigma build --release` | Writes the program into `bin/Release`, the folder for the build you hand to others. |
| `sigma build --listing` | Writes the listing too, into the obj folder, to read. |
| `sigma build --start` | Starts the program as soon as it is built. |
| `sigma build --heap <n>M` | Asks for that much memory for what the program holds, from 1 to 64 megabytes (MB), as in `--heap 8M`. |
| `sigma package` | Builds the folder's program and packs it for a package manager ([](jsc:sigma_sharing)). |

With -o, it writes a listing under the name you give instead, as sgsc and scc do.

A program that asks for no memory of its own gets what its machine gives by default: 1 megabyte (MB) on a Vintage or a Legacy computer, 4 on a Transition one, 8 on a Standard, 16 on an Advanced and 32 on an Exa. One that holds more than it has stops, and the terminal says so. Give it more here with --heap, or just for one run with `sigma run hello.exe --heap 8M`. A finished program may be long too: its file, like any other, holds up to 1,048,576 characters, and it is packed, so the listing in it can be longer than that.

Without --isa a Sigma# program is built for x86, the oldest set that runs it, so that it opens on every PC from the Legacy era on, 64-bit ones too.

## Building for several instruction sets

A program runs only on the line of processors it was built for. Quince's machines have lines of their own (68k, PowerPC and ARM64), so a program for them and for the others is built with sigma build. With several instruction sets after --isa, it makes a universal build: one listing for each, in one file, and every machine runs the listing for its own processor. The file is as big as all of them together. Here one is written to hello.asm:

```session
{"lines": [{"prompt": "player@pc:~$ ", "text": "sigma build hello.sgs --isa powerpc,x86-64 -o hello.asm", "typed": true}, {"text": "sigma: wrote hello.asm"}, {"text": "a universal build for PowerPC, x86-64, which runs on each"}, {"text": "run it with: sigma run hello.asm"}], "look": "jsc:guide/terminal/bash", "title": "Ubuntu"}
```

## If something goes wrong

> [!PROBLEM] "sgsc: 1 error, nothing was written" appears, or the same with more errors.
> Read each error above it, fix the line it names, and compile again.

> [!PROBLEM] The compiler prints the command's name and a read error when a source file is missing.
> Check the file's name, and that the file is in the folder you named.

> [!PROBLEM] The usage line appears, with the options listed.
> Give at least one source file.

> [!PROBLEM] "hello.sg is a Σ file; sgsc builds Σ# only: build it with scc" appears.
> Use the compiler it names: scc for a file that ends in .sg, sgsc for one that ends in .sgs.

> [!PROBLEM] "IA-16 runs Σ only; write it in Σ and build it with scc" appears.
> Build the Sigma program with scc, or choose x86 or x86-64 with --arch.

> [!PROBLEM] "no instruction set is called" appears, followed by the names there are.
> Use one of the names it lists, such as IA-16, x86, x86-64, 68k, PowerPC or ARM64.

> [!PROBLEM] "'4' is not a version of Σ#; there are 1 to 3" appears.
> Use 1, 2 or 3 after --lang.

> [!PROBLEM] "this compiler knows Σ# 1 at most; Σ# 2 needs a newer one" appears.
> Update the compiler package, or use a lower version after --lang.

> [!SEE] jsc:sigma_errors, jsc:sigma_run
