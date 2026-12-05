---
section: sigma_old_style
order: 425
---
# Sigma, a language of functions

Sigma is written as the languages of the first machines were: in functions. You write a program as a set of .sg files, and scc builds them into one listing. A file holds functions, the structs and other types they work on, and the variables they share, all at the top of the file and in any order: a function may call one written further down.

> [!DEFINE] Function
> A named piece of a Sigma program that takes values and may give one back, written at the top of a file.

```sg Report.sg
use standard;

struct stock {
    char name[32];
    int amount;
};

int count(struct stock *list, int n) {
    int total = 0;
    for (int i = 0; i < n; i++)
        total += list[i].amount;
    return total;
}

int main(void) {
    struct stock list[64];
    int n = bus_items(list, 64);
    printf("%d items\n", count(list, n));
    return 0;
}
```

This program reads what the network holds into an array of its own struct, and prints how many items there are. The parts it is made of are below.

## use

A use line brings a library into the program. Every program that prints writes use standard;. The other libraries reach blocks and other mods, and are brought in the same way.

Table: The libraries a use line brings in

| Line | What it brings in |
| --- | --- |
| `use standard;` | printf, the text and memory functions, files, the network and the machine. |
| `use kernel;` | What the parts of a system of your own talk to: ports, interrupts and system calls ([](jsc:player_os_parts)). |
| `use create;` | The Create blocks of the machine's network. |
| `use ae2;` | An Applied Energistics 2 network, through a Network Bridge. |
| `use refined;` | A Refined Storage network, through a Network Bridge. |
| `use cc;` | The ComputerCraft computers a Gateway reaches. |

## Functions, and where a program starts

A function names what it gives back, its name, and the values it takes: int count(struct stock *list, int n). One that takes nothing says void in its brackets, and one that gives nothing back says void before its name. A program starts at a function called main, which gives back the program's exit code. A program that stays up writes on_init, on_tick and on_stop instead, which the machine calls when it starts, each game tick, and when it is stopped ([](jsc:sigma_entry_points)).

A function or a variable written at the top of a file is seen by every file of the program. One written static is the file's own, and another file can have one of the same name.

> [!DEFINE] static
> Written before a function or a variable at the top of a file, it keeps the name to that file.

## Structs, enums and typedefs

A struct groups values under one name, and is written struct and its name wherever it is used: struct stock *list. A field is read with a dot on a struct, and with an arrow on the address of one: list[0].amount, or p->amount. A field can be an array of its own, as char name[32]; a struct that holds one lives in memory, in an array of it or in memory from calloc, and never as a value on its own.

An enum gives names to whole numbers: enum state { READY, WAITING, ENDED }; makes READY 0, WAITING 1 and ENDED 2. A typedef gives a type a second name. Written with a star and brackets, it names the shape of a function, so a function can be handed to another by its name.

```sg Pick.sg
use standard;

typedef int (*rule)(int value);

int twice(int value) {
    return value * 2;
}

int apply(rule how, int value) {
    return how(value);
}

int main(void) {
    printf("%d\n", apply(twice, 21));
    return 0;
}
```

> [!DEFINE] Function pointer
> A value that names a function, so that a program can call whichever function it was given.

## What Sigma leaves to Sigma#

Sigma has no classes, no objects made with new, no text of its own and no exceptions. A function says it failed with what it gives back, and the function last_error() says why the last call of the library that answered no did so. The [text and memory](jsc:sigma_c_text_memory) page shows how text and memory are worked.

## If something goes wrong

> [!PROBLEM] The compiler says "'class' is Σ#, not Σ" and what to write instead.
> Sigma has functions and structs. Write a function, and keep its data in a struct, or write the program in Sigma#.

> [!PROBLEM] The compiler says there is no library called this name.
> Use one of the libraries in the table above, written in lower case.

> [!PROBLEM] The compiler says a struct holds an array, so it lives in memory.
> Declare an array of the struct, as struct stock list[4];, or get one from calloc, instead of a single value of it.

> [!SEE] jsc:sigma_c_text_memory, jsc:sigma_two_languages, jsc:sigma_pointers
