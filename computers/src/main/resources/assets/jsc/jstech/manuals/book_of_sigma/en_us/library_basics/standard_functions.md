---
section: library_basics
order: 438
---
# The old names: printf, rand and the rest

The languages of the first machines called their library by short names, with no type in front: printf, rand, strlen. Sigma is written with them, and Sigma# accepts them beside the long way of writing each call. This page lists them all, with the member of the library each one stands for, so you can read about it on its own page. The page [](jsc:sigma_printf_old_names) teaches printf from the start.

In Sigma#, an old name is only another way to write a call: puts(s) and Console.PrintLine(s) compile to the same thing. If your program has a method or a variable with one of these names, yours is the one called.

In Sigma, the names that write text work on arrays of characters in memory instead: strcpy, strcat, strlen, strstr, sprintf and fgets. The table of those is below, and [](jsc:sigma_c_text_memory) shows how they are used.

printf is version 1, the calls of raw memory and the Create blocks are version 3, and every other name on this page is version 2, so an older build refuses it.

{{table}} shows the old names for printing and reading:

Table: Printing and reading

| Old name | Library call |
| --- | --- |
| `printf(format, ...)` | Console.Print, with the format filled from the values after it. |
| `sprintf(format, ...)` | Gives the text back instead of printing it. |
| `puts(text)` | Console.PrintLine: prints and ends the line. |
| `putchar(char)` | Console.Print for one character. |
| `gets()` | Console.ReadLine: waits for a line. |
| `getchar()` | Console.Read: the next character as a number. |
| `scanf(format, out value)` | Console.Scan: one value a call, so a format of one hole and nothing else. In Sigma you write the variable with &, as C does: scanf("%d", &n). |

The old names that work with numbers and text are these:

Table: Numbers and text

| Old name | Library call |
| --- | --- |
| `exit(status)` | Program.Exit: ends the program with the status. |
| `abs, min, max` | Math.Abs, Math.Min and Math.Max. |
| `floor, sqrt, pow` | Math.Floor, Math.Sqrt and Math.Pow. |
| `atoi(text)` | Convert.ToInt(text, 0): 0 when the text is not a number. |
| `atof(text)` | Convert.ToDouble, which stops the program when the text is not a number. |
| `itoa(value, base)` | Convert.ToString(number, base). Without a base, it is base 10. |
| `srand(seed)` | Random.Seed: starts the sequence again. |
| `rand()` | Random.Next(32768): a number from 0 to 32767. |
| `strlen(text)` | The length of the text, as text.Length. |
| `strstr(text, part)` | The place of the part inside the text, as text.IndexOf, or -1. |
| `strcmp(a, b)` | string.Compare: the order of two texts. |
| `strcpy(out dest, src)` | Puts the text into dest. |
| `strcat(ref dest, src)` | Adds the text to the end of dest. |
| `toupper, tolower` | char.ToUpper and char.ToLower: one character in upper or lower case. |
| `isdigit, isalpha, isspace` | char.IsDigit, char.IsLetter and char.IsWhiteSpace. |

The old names for files and for devices are these:

Table: Files and devices

| Old name | Library call |
| --- | --- |
| `remove(path)` | File.Delete: gives true or false. |
| `rename(from, to)` | File.Move: gives true or false. |
| `fopen(path, mode)` | File.Open: gives a FILE, or null. |
| `fclose(file)` | FILE.Close(). |
| `fgets(out line, file)` | FILE.ReadLine: gives false at the end of the file. |
| `fputs(text, file)` | FILE.Write with the text. |
| `fprintf(file, format, ...)` | FILE.Write with the formatted text. |
| `fscanf(file, format, out value)` | FILE.Scan: one value a call. In Sigma, with & in place of out. |
| `fgetc(file)` | FILE.Read(), the next character as a number. |
| `fputc(char, file)` | FILE.Write with one character. |
| `feof(file)` | FILE.AtEnd. |
| `rewind(file)` | FILE.Seek(0): back to the start. |
| `fseek(file, place)` | FILE.Seek with the place. |
| `ftell(file)` | FILE.Position: the place now. |
| `bus(name)` | Bus.Named: the network's bus with that name ([](jsc:buses_library)). |
| `redstone(name)` | Redstone.Named: the Redstone Interface with that name ([](jsc:redstone_library)). |
| `craftInterface(name)` | CraftInterface.Named ([](jsc:crafting_library)). |
| `craftRouter(name)` | CraftRouter.Named. |
| `rotation, scanner, train, uplink` | Rotation.Named, Scanner.Named, Train.Named and Uplink.Named: the blocks for Create ([](jsc:create_library)). |

The calls of raw memory came with pointers, and they are written alike in both languages:

Table: Raw memory, in version 3

| Old name | Library call |
| --- | --- |
| `malloc(bytes)` | Memory.Alloc: a new block of raw memory. |
| `calloc(count, size)` | Memory.AllocZeroed: a block for count values of that size. |
| `realloc(p, bytes)` | Memory.Resize: the block at a new size. |
| `free(p)` | Memory.Free: gives the block back. |
| `memcpy(dest, src, bytes)` | Memory.Copy, in the same order. |
| `memset(p, value, bytes)` | Memory.Fill, in the same order. |
| `memcmp(a, b, bytes)` | Memory.Compare: below zero, zero or above zero. |

In Sigma#, they are written in unsafe code ([](jsc:sigma_pointers)).

{{table}} shows the names that only Sigma has, and those that work on characters there:

Table: Sigma's own

| Name | What it does |
| --- | --- |
| `strcpy(dest, src), strcat(dest, src)` | Copies the text into the characters at dest, or joins it onto the text there. |
| `strncpy(dest, src, n)` | Copies at most n characters. |
| `strlen(s)` | How many characters come before the zero. |
| `strstr(s, part)` | The address of the part inside s, or NULL. |
| `sprintf(dest, format, ...)` | Writes the text into the characters at dest, and gives back how many it wrote. |
| `fgets(s, n, file)` | The next line of the file into s, cut to fit in n, or NULL at the end of the file. |
| `bus_items(list, most)` | Writes what the network holds into an array of your own struct, and gives back how many rows. |
| `last_error()` | Why the last call of the library that answered no did so. |

## The holes of a format

The formats of printf, sprintf, scanf, fprintf and fscanf work the same way. A hole starts with a percent sign and a letter: %d for a whole number, %f for a decimal number, %s for text, %c for a character and %% for a percent sign.

The compiler knows %d, %i, %u, %x, %X, %o, %f, %e, %E, %s, %c and %%. A version 1 hole takes only the plain letters d, i, f, s and c, and the letter l before them. Flags, widths and precisions came in version 2, and so did the other letters. scanf and fscanf read %d, %i, %u, %f, %e, %s and %c, with no width.

> [!DEFINE] Bare function
> An old-style name, such as printf or rand, that the library answers with a member you can also call by its full name.

> [!DEFINE] Hole
> A place in a format text, starting with a percent sign, that is filled with a value.

> [!DEFINE] FILE
> A file the program has opened, which it works on a piece at a time.

> [!DEFINE] Null
> No value at all: the program holds nothing, and a call that gives null answers with nothing.

## If something goes wrong

> [!PROBLEM] The compiler says a hole is not one printf has.
> Use one of the holes printf knows, such as %d for a whole number or %s for text.

> [!PROBLEM] The compiler says a width or a precision cannot come from a value here.
> Write the number into the format, as in %5d, instead of a star.

> [!PROBLEM] The compiler says the format has to be written out where it is used, in quotes.
> Put the format between quotes in the call, not in a variable.

> [!PROBLEM] The compiler says "one value a call" at a scanf.
> Give scanf a format with one hole and nothing around it, and the variable with out, as scanf("%d", out n), or with & in Sigma, as scanf("%d", &n). Read a second value with a second call.

> [!PROBLEM] The compiler refuses the word after out, in Sigma.
> Sigma has no out, so scanf and fscanf cannot be called there. Read a line and turn it into a number, as atoi(gets()).

> [!PROBLEM] The program always draws the same numbers from rand().
> Every program starts its sequence at the same place. Call srand(Time.Tick) once, when the program starts.

> [!SEE] jsc:sigma_printf_old_names, jsc:sigma_c_text_memory, jsc:sigma_methods_out_ref
