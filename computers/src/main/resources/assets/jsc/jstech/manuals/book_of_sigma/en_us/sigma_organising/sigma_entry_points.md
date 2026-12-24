---
section: sigma_organising
order: 422
---
# Where a program starts: Main and resident programs

Every program has exactly one place to start. When you run a program, the machine runs that place first. There are two kinds of start. A console program runs a method named Main once and ends. A resident program stays up after it starts, and runs code each game tick until it is stopped.

Which one do you want? A console program does one job when you ask: it counts something, prints it and is gone. A resident program keeps an eye on something: it watches the network and reacts, or keeps a window open.

> [!DEFINE] Entry point
> The place where a program starts running.

> [!DEFINE] Console program
> A program that runs its Main method once, and ends when Main returns.

> [!DEFINE] Resident program
> A program that starts and then stays up, running its methods each game tick until it is stopped.

{{table}} shows the two kinds of program.

Table: The two kinds of program

| Kind | Starts with | Ends when |
| --- | --- | --- |
| Console program | `static void Main()` in Sigma#, `int main(void)` in Sigma | Main returns. |
| Resident program | A class that implements IScript in Sigma#, the functions on_init and on_tick in Sigma | It calls Program.Exit, or exit in Sigma, or you stop it. |

A program with no start place is refused when you compile it, and so is one with more than one.

## A console program

In Sigma#, Main must be static, and it stands in any class of yours. It takes one of four forms.

Table: The forms of Main

| Form | Version | Meaning |
| --- | --- | --- |
| `static void Main()` | 1 | Runs once, takes nothing and gives nothing back. |
| `static int Main()` | 2 | Gives back an exit code, a whole number, when it ends. |
| `static void Main(string[] args)` | 2 | Receives the arguments that the program was started with. |
| `static int Main(string[] args)` | 2 | Receives the arguments, and gives back an exit code. |

A project is held to the version it names, so a form of Main that a later version adds is refused in an earlier project ([](jsc:sigma_projects)).

A console program in Sigma is a function called main. It gives back an int, the program's exit code, where 0 means that all went well. It takes no arguments: read them with Program.Args, as Program.Args.Get(0) ([](jsc:programs_and_processes)).

```sg Greeter.sg
use standard;

int main(void) {
    printf("Hello\n");
    return 0;
}
```

The exit code is for the program that started this one, which reads it from Process.ExitCode.

## A resident program

A resident program has three methods that the machine calls.

Table: What the machine calls on a resident program

| In Sigma# | In Sigma | When |
| --- | --- | --- |
| `OnInit` | `on_init` | Once, when the program starts. |
| `OnTick` | `on_tick` | Once per game tick, 20 times a second. A new tick waits until the last one has finished, so a slow OnTick never piles up. |
| `OnDestroy` | `on_stop` | When the program is stopped, if the machine still has time to run it. |

In Sigma#, a class that implements IScript writes all three, with public void in front of each, even the ones it leaves empty. A class that stands on the class Script instead writes only the ones it needs, with public override void. In Sigma, leave out the functions you do not need. The variables written outside the functions keep their values from one tick to the next.

```sg Light.sg
use standard;

static int ticks = 0;

void on_init(void) {
    printf("the light is on\n");
}

void on_tick(void) {
    ticks++;
}
```

Each tick, the computer gives the program so many instructions, as the [credits page](jsc:credits_per_tick) explains. A text made in on_tick takes memory every tick, so keep an eye on what you make there ([](jsc:sigma_dispose)).

A resident program started at a prompt runs in the background and gives the prompt back at once. What it prints with Console.PrintLine, or printf, comes out at the terminal it was started from, between the lines of whatever else you type there. It keeps running when you close that terminal, and its lines still go onto the terminal's glass, which a monitor in the world shows. It comes back with the world, too ([](jsc:saved_with_world)). Stop it with sigma stop and its number ([](jsc:sigma_run)).

## If something goes wrong

> [!PROBLEM] The compiler says the program needs exactly one place to start, and this one has none.
> In Sigma#, add a class with a static method named Main, or a class that implements IScript. In Sigma, write a function called main, or on_init and on_tick.

> [!PROBLEM] The compiler says a class says it is a 'IScript' but does not have 'OnInit()'.
> Write all three methods, OnInit, OnTick and OnDestroy, with empty braces for the ones you do not need.

> [!PROBLEM] The compiler says 'int Main()' or 'Main(string[])' needs version 2; this project is version 1.
> Write the Main that your project's version has, or change the version the project names.

> [!SEE] jsc:sigma_namespaces_using, jsc:sigma_inheritance, jsc:sigma_run
