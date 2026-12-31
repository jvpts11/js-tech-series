---
section: sigma_old_style
order: 426
---
# Text and memory in Sigma

Sigma has no type of its own for text. A text is an array of characters, ended by a zero. You give the array room for the longest text it will hold and one more for the zero, and the library's functions copy text into it, join it, measure it and compare it.

> [!DEFINE] Array of characters
> A row of char values in memory, which holds a text up to the zero that ends it.

```sg Names.sg
use standard;

int main(void) {
    char name[32] = "Ada";
    char line[64];
    strcat(name, " Lovelace");
    sprintf(line, "%s has %d letters", name, strlen(name));
    puts(line);
    if (strstr(name, "Love") != NULL)
        puts("found");
    return 0;
}
```

This program prints "Ada Lovelace has 12 letters", and then "found".

A text written in quotes fits anywhere a text is wanted. Written where an array is declared, as char name[32] = "Ada";, it is copied into the array. An array is never given a new text with =; copy one in with strcpy instead.

{{table}} shows the functions on text.

Table: The functions on text

| Function | What it does |
| --- | --- |
| `strcpy(dest, src)` | Copies src into dest, with its zero. |
| `strncpy(dest, src, n)` | Copies at most n characters, and the zero only when src was shorter. |
| `strcat(dest, src)` | Joins src onto the end of the text in dest. |
| `strlen(s)` | How many characters come before the zero. |
| `strcmp(a, b)` | Below zero when a comes first, zero when they are the same, above zero otherwise. |
| `strstr(s, part)` | The address of part inside s, or NULL when it is not there. |
| `sprintf(dest, format, ...)` | Writes what printf would print into dest, and gives back how many characters. |
| `atoi(s)` | The whole number written in s, or 0 when it is not one. |

None of them checks the room in dest. A text longer than its array runs past the end, and the program dies there, so give every array room to spare. When a text comes from outside, such as a line of a file, cut it with strncpy(name, line, 31) and then name[31] = '\0';, so it always ends in a zero.

To compare two texts, use strcmp(a, b) == 0. With ==, you would ask whether they lie at the same address.

Each of these is a call of the library underneath, which a Sigma# program in unsafe code can make too, and which the listing names.

Table: What Sigma's text comes down to

| In Sigma | In the library |
| --- | --- |
| a text in quotes where a char * is wanted | `Memory.PutText` |
| a char * read where a text is wanted, as by printf's %s | `Memory.ReadText` |
| `char name[32] = "Ada";` | `Memory.CopyText` |
| `strcpy`, `strncpy`, `strcat` | `Memory.TextCopy`, `Memory.TextCopyN`, `Memory.TextJoin` |
| `strlen`, `strstr` | `Memory.TextLength`, `Memory.TextFind` |
| `sprintf` | `Memory.WriteText` |
| `fgets` | `Memory.ReadLineInto` |
| `bus_items` | `Memory.PutStock` |

> [!DEFINE] NULL
> The address of nothing. A function that finds nothing gives it back, and 0 written where an address is wanted means the same.

## Reading what the player types

gets() gives back the next line typed, and atoi(gets()) reads it as a number. getchar() gives back the next character typed, as its number. While your program waits for a line, the question you printed without a line break stands where the prompt was, and the answer is typed after it.

## Memory

An array declared in a function lives as long as the function runs, so never give its address back with return. Memory that must outlive it, or whose size is known only while the program runs, comes from calloc or malloc, and goes back with free. sizeof gives how many bytes a type takes, so calloc(64, sizeof(struct stock)) gives room for 64 of them, all zero. It takes a type, not a variable.

Table: The functions on memory

| Function | What it does |
| --- | --- |
| `malloc(size)` | Gives size bytes of memory, all zero. |
| `calloc(count, size)` | Gives count times size bytes, all zero. |
| `realloc(p, size)` | Makes the memory at p size bytes long, keeping what it held. |
| `free(p)` | Gives the memory at p back. |
| `memcpy(dest, src, size)` | Copies size bytes. |
| `memset(p, value, size)` | Sets size bytes to value. |
| `memcmp(a, b, size)` | Compares size bytes, as strcmp compares text. |

When the program has no memory left, malloc and calloc stop it with an out of memory message instead of giving NULL. A program has from 1 MB on a Vintage computer to 32 MB on an Exa, unless you start it with more ([](jsc:sigma_run)).

## Files, the network and errors

A file is opened with fopen, which gives back a FILE *, or NULL when it cannot be opened. Its second value says what for: "r" to read, "w" to write from nothing, "a" to add at the end. fgets reads its next line into an array of characters, without the line's end, and gives back NULL at the end of the file. What does not fit in the array is left out. fputs and fprintf write to it, and fclose writes what was written back to the disk.

Sigma has no exceptions. A function that fails says so with what it gives back, NULL, 0 or -1, and last_error() gives the text of why the last call of the library failed.

```sg Notes.sg
use standard;

int main(void) {
    char line[80];
    FILE *f = fopen("notes.txt", "r");
    if (f == NULL) {
        printf("no notes: %s\n", last_error());
        return 1;
    }
    while (fgets(line, 80, f) != NULL)
        puts(line);
    fclose(f);
    return 0;
}
```

bus_items(list, most) reads what the network holds into an array of your own struct. The struct needs a field char name[N] for each item's name, cut to fit, and a field int amount or long amount for how many there are. It writes at most most rows, and gives back how many it wrote. Your computer must be on a network ([](jsc:what_a_network_is)).

## If something goes wrong

> [!PROBLEM] The compiler says a field is an array inside its struct.
> An array is not given a value with =. Copy text into it with strcpy, or give its elements values one by one.

> [!PROBLEM] The compiler says bus_items fills an array of a struct with a char array called name and an int or a long called amount.
> Give the struct those two fields, with those names, and hand bus_items an array of it.

> [!PROBLEM] The program dies with "attempted to read or write protected memory", or "Segmentation fault (core dumped)", at a strcpy, a strcat or a sprintf.
> The array has less room than the text. Declare it longer, with room for the zero as well.

> [!PROBLEM] The program dies the same way when it prints a text copied with strncpy.
> The text was cut and got no zero. Put one in the last place of the array yourself.

> [!PROBLEM] The program prints only the start of a long line of a file.
> The array handed to fgets has less room than the line. Declare it longer.

> [!SEE] jsc:sigma_c_programs, jsc:sigma_pointers, jsc:sigma_printf_old_names
