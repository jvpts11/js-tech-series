---
section: sigma_start
order: 407
---
# Your first program

A program starts in one place, and the compiler must find that place. The simplest program prints one line and ends. This page writes it, builds it and runs it, first in Virtual Studio and then at a prompt, which every computer has.

Here is that program in Sigma#. The name Hello is used for the namespace, for the class, and for the text the program prints.

```sgs Hello.sgs
using System.IO.*;

namespace Hello;

class Hello {
    static void Main() {
        Console.PrintLine("Hello from Hello");
    }
}
```

The same program in Sigma looks like this. Sigma is written in functions: the program is a function called main at the top of the file, it prints with printf, and you end the text with a line break yourself, written as a backslash and an n. The line use standard; brings the library in.

```sg Hello.sg
use standard;

int main(void) {
    printf("Hello from Hello\n");
    return 0;
}
```

A program needs exactly one place to start. In Sigma# it is a class that implements IScript, or a class with a static Main. A Main is static, returns void or int, and takes nothing or the arguments as a string array. In Sigma it is a function called main, or the functions on_init and on_tick of a program that stays up ([](jsc:sigma_entry_points)). Each using line, or use line in Sigma, brings a library into the program, so its names can be written short.

> [!DEFINE] Main
> The method where a console program starts.

> [!DEFINE] IScript
> The interface a script implements, with the methods the runtime calls on it: OnInit, OnTick and OnDestroy.

> [!DEFINE] using
> A line at the top of a source file that brings a library into the program.

Returning an int from Main, or taking the arguments, needs Sigma# version 2 or later. Each project holds its own version ([](jsc:sigma_projects)).

## Your first run in Virtual Studio

Virtual Studio is Midsoft's workshop for both languages. It runs on Frames XP or later, on a Legacy computer or later, and builds without any other package installed ([](jsc:virtual_studio)). Its New Project wizard writes the program above for you.

1. Open the New Project wizard with [[Ctrl]]+[[Shift]]+[[N]] in Virtual Studio.
2. Choose the Console App offer for Sigma#, press Next, and type a name, such as Hello. Then press Create.
3. Press [[Ctrl]]+[[F5]] to build the project and run it. [[F5]] alone runs it under the debugger, which prints in the Output tab instead ([](jsc:sigma_debugging)).
4. Read the line the program prints in the terminal, under the code.

The program prints Hello from Hello, and it is gone when Main returns.

The wizard offers every kind of project, most of them in both languages. You pick the kind and the language, then give the project a name. {{table}} shows the four to know first. The others, such as a desktop app, a service or a phone app, are in [](jsc:sigma_projects).

Table: The four kinds of project to know first

| Kind | What it is |
| --- | --- |
| Console App | A program with a Main that runs at the terminal it was started from, prints as it goes, and is gone when it returns. |
| Script | A program that stays up. It is set up once, it is called again and again while it runs, and it is told when it is stopped. |
| Class Library | Classes that other projects share. It has no start of its own, and it compiles into the projects that use it. |
| Empty Project | A project with no files in it, for starting from nothing. |

The name may use only letters, digits and underscores, must not start with a digit, and cannot be a word of the language, such as class. The name becomes the [namespace](jsc:sigma_namespaces_using), the class name, and the text the program prints.

The wizard writes the project file, NAME.sgsproj for Sigma# (NAME.sgproj for Sigma), and the source file, NAME.sgs for Sigma# (NAME.sg for Sigma). When you build, the program goes to `bin\Debug\NAME.exe` in the project's folder, and runs by its name on any computer that takes it, with no runtime.

> [!DEFINE] project file
> The text file in a project folder that names the project and lists its source files and settings.

## Your first run at a prompt

With no Virtual Studio, a text editor and the compiler are enough, on any system.

1. Install the compiler: sgsc for Sigma#, scc for Sigma ([](jsc:sigma_installing)).
2. Write one of the two programs above in a text file called hello.sgs, or hello.sg for the one in Sigma. vim hello.sgs opens the file in vim ([](jsc:vim)).
3. Type sgsc hello.sgs, or scc hello.sg, to compile it. It writes hello.asm beside the source.
4. Type the command its last line shows, such as sigma run hello.asm.

Each step has a page of its own: [](jsc:sigma_compile) and [](jsc:sigma_run).

## If something goes wrong

> [!PROBLEM] "a program needs exactly one place to start" appears, with the count of starts it found.
> Keep one class with a static Main, or one class that implements IScript, and remove the others.

> [!PROBLEM] In Sigma, "a program starts at one main, or at on_init and on_tick in one file" appears.
> Keep one function called main in the program, or write on_init and on_tick in one of its files.

> [!PROBLEM] The build prints an error that names a file and a place in it, such as hello.sgs(3,5): line 3, fifth character.
> Read the error and fix the line it names, then build again ([](jsc:sigma_errors)).

> [!PROBLEM] The wizard does not take the name of the project.
> Write it as one word of letters, digits and underscores that does not start with a digit.

> [!SEE] jsc:sigma_compile, jsc:sigma_projects
