---
section: sigma_organising
order: 422
---
# Where a program starts: Main and resident programs

Every program has exactly one place to start. When you run a program, the machine runs that place first. There are two kinds of start. A console program runs a method named Main once and ends. A resident program stays up after it starts, and runs code each game tick until it is stopped.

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
| Resident program | A class that implements IScript in Sigma#, the functions on_init and on_tick in Sigma | It calls Program.Exit, or exit in Sigma, or the program is removed. |

A file with no start place is refused, and so is a file with more than one ({{table}}).

Table: The forms of Main

| Form | Version | Meaning |
| --- | --- | --- |
| `static void Main()` | 1 | Runs once, takes nothing and gives nothing back. |
| `static int Main()` | 2 | Gives back an exit code, a whole number, when it ends. |
| `static void Main(string[] args)` | 2 | Receives the arguments that the program was started with. |
| `static int Main(string[] args)` | 2 | Receives the arguments, and gives back an exit code. |

Main must be static, in the class that holds it. A project is held to the version it names, so a form of Main that a later version adds is refused in an earlier project.

A resident program has three methods that the machine calls. OnInit runs once when the program starts. OnTick runs once per game tick, and a new tick waits until the last OnTick has finished, so a slow OnTick never piles up. OnDestroy runs when the program is stopped, if the machine still has time to run it. In Sigma#, write public void for each of them in an IScript class. In Sigma, write the functions on_init, on_tick and on_stop, and leave out the ones you do not need.

A resident program started at a prompt runs in the background and gives the prompt back at once. What it prints with Console.PrintLine comes out at the terminal it was started from, between the lines of whatever else you type there. It keeps running when you close that terminal, and its lines still go onto the terminal's glass, which a monitor in the world shows.

A console program in Sigma is a function called main. It gives back an int, the program's exit code, where 0 means that all went well.

```sg Greeter.sg
use standard;

int main(void) {
    printf("Hello\n");
    return 0;
}
```

A resident program in Sigma writes on_tick, and on_init when it has something to set up. Each game tick, the machine calls on_tick, as the [credits page](jsc:credits_per_tick) explains. The variables written outside the functions keep their values from one tick to the next.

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

## If something goes wrong

> [!PROBLEM] The compiler says the program needs exactly one place to start, and this one has none.
> In Sigma#, add a class with a static method named Main, or a class that implements IScript. In Sigma, write a function called main, or on_init and on_tick.

> [!PROBLEM] The compiler says 'Main' needs version 2; this project is version 1.
> Write the Main that your project's version has, or change the version the project names.

> [!SEE] jsc:sigma_namespaces_using, jsc:sigma_inheritance
