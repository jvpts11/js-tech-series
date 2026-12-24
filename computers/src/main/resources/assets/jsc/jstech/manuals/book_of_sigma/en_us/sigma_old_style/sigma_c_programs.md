---
section: sigma_old_style
order: 425
---
# Sigma, a language of functions

Sigma is written as the languages of the first machines were: in functions. If you have seen C, you will feel at home. It is the only language a Vintage computer builds, and what it builds runs on every newer computer of the x86 line.

You write a program as a set of .sg files, and scc builds them into one listing ([](jsc:sigma_compile)). A file holds functions, the structs and other types they work on, and the variables they share, all at the top of the file and in any order: a function may call one written further down.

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
| `use ae2;` | An Applied Energistics 2 network, through an ME Computational Interface ([](jsc:storage_mods_library)). |
| `use refined;` | A Refined Storage network, through a Refined Computational Interface. |
| `use cc;` | The ComputerCraft computers a Gateway reaches. |

## Functions, and where a program starts

A function names what it gives back, its name, and the values it takes: int count(struct stock *list, int n). One that takes nothing says void in its brackets, and one that gives nothing back says void before its name. A program starts at a function called main, which gives back the program's exit code. A program that stays up writes on_init, on_tick and on_stop instead, which the machine calls when it starts, each game tick, and when it is stopped ([](jsc:sigma_entry_points)).

A function or a variable written at the top of a file is seen by every file of the program. One written static is the file's own, and another file can have one of the same name.

> [!DEFINE] static
> Written before a function or a variable at the top of a file, it keeps the name to that file.

A value that never changes is written const, as const int MAX = 64;, and may stand for the length of an array ([](jsc:sigma_constants_goto)).

## Arrays

An array is a row of values of one type, declared with its length after its name: int marks[4]; has the places marks[0] to marks[3]. It can be given its values at once, as int marks[] = {1, 2, 3};. An array does not know its own length, so keep the count in a variable and hand it over beside the array, as count does with n.

A read or a write past the end of an array stops the program, unless it lands inside another array, which it then spoils. So check the index yourself.

An array holds int, long, byte or char values, or structs. For a row of double, float or bool values, make a struct with one such field and declare an array of it. Arrays have one row of places: there are no arrays of arrays.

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

This program prints "42".

> [!DEFINE] Function pointer
> A value that names a function, so that a program can call whichever function it was given.

## What Sigma leaves to Sigma#

Sigma has no classes, no objects made with new, no text of its own, no windows and no exceptions. A function says it failed with what it gives back, and the function last_error() says why the last call of the library failed. The [text and memory](jsc:sigma_c_text_memory) page shows how text and memory are worked.

## If you know C

Most of what you know holds. These are the differences you meet first:

Table: What differs from C

| In C | In Sigma |
| --- | --- |
| `#include <stdio.h>` | `use standard;` |
| `#define MAX 64` | `const int MAX = 64;` since a symbol holds no value here |
| `int main(int argc, char **argv)` | `int main(void)`, with the arguments in Program.Args |
| `static int n;` inside a function | A static variable outside it |
| `short`, `long long` and arrays of arrays | `int`, `long` and one array |
| `double rates[4];` | An array of a struct with a double in it |
| `struct point p = {1, 2};` | Its fields given one by one: p.x = 1; p.y = 2; |

## If something goes wrong

> [!PROBLEM] The compiler says "'class' is Σ#, not Σ" and what to write instead.
> Sigma has functions and structs. Write a function, and keep its data in a struct, or write the program in Sigma#.

> [!PROBLEM] The compiler says there is no library called this name.
> Use one of the libraries in {{table:-2}}, written in lower case.

> [!PROBLEM] The compiler says a struct holds an array, so it lives in memory.
> Declare an array of the struct, as struct stock list[4];, or get one from calloc, instead of a single value of it.

> [!PROBLEM] The compiler says "'#include <stdio.h>' is not a directive the language reads".
> Write use standard; in its place.

> [!PROBLEM] The compiler says 'pointers' needs Σ 3; this project is Σ 2.
> Arrays and pointers came with version 3. Take the --lang option out, or set the project's Language version to Default ([](jsc:sigma_projects)).

> [!SEE] jsc:sigma_c_text_memory, jsc:sigma_two_languages, jsc:sigma_pointers
