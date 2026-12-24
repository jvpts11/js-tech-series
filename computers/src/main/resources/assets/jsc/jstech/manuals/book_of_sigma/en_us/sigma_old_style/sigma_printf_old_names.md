---
section: sigma_old_style
order: 427
---
# printf and the old names

Sigma keeps a set of short names from an older style of programming, such as printf, strlen and puts. You call them with no type in front. In Sigma they are the library itself, and Sigma# has them too, beside the long way of each. The one you meet first is printf, which prints a text with values in it.

> [!DEFINE] Format string
> The text that printf prints, with holes in it where values go.

> [!DEFINE] Hole
> A place in a format string, marked with a percent sign and a letter, where a value is written.

## printf

printf takes a format string and then one value for each hole. It prints the text to the console and gives nothing back. The format string must be written in the call itself, in quotes, so that the compiler can check its holes against the values.

```sg Old.sg
use standard;

int main(void) {
    int n = 42;
    char word[8] = "ok";
    printf("n = %d, text = %s\n", n, word);
    return 0;
}
```

This program prints n = 42, text = ok. The first hole takes the whole number n, and the second takes the text in word. In Sigma, %s takes an array of characters, read up to the zero that ends it, or a text written in quotes.

printf does not end the line by itself: the \n at the end does. Without it, what you print next goes on along the same line.

{{table}} shows the holes of a format string.

Table: The holes of a format string

| Hole | Wants | Version |
| --- | --- | --- |
| `%d, %i` | A whole number, an int or a long | 1 |
| `%u, %x, %X, %o` | A whole number | 2 |
| `%f` | A number | 1 |
| `%e, %E` | A number | 2 |
| `%s` | Text | 1 |
| `%c` | A char | 1 |
| `%%` | Nothing: it writes a percent sign | 1 |
| `l in front, as in %ld` | Nothing: it is accepted and means nothing | 1 |
| `ll, h, hh in front` | Nothing: accepted, and means nothing | 2 |
| `Flags, width, precision` | Flags such as - and 0, and a width or precision up to 999 | 2 |

%x writes a number in hexadecimal and %o in octal, and %e writes one with an exponent. %f writes a number as the language does, so 2.5 comes out as 2.5; ask for a number of decimals with a precision, as in %.2f, which writes "2.50".

Between the percent sign and the letter you may write how wide the value is, which lines up columns. {{table}} shows how 7 comes out:

Table: Widths and flags

| Hole | Writes | What it does |
| --- | --- | --- |
| `%5d` | four spaces, then 7 | At least 5 places, to the right. |
| `%-5d` | 7, then four spaces | At least 5 places, to the left. |
| `%05d` | 00007 | At least 5 places, filled with zeros. |
| `%+d` | +7 | The sign is always written. |

The number of holes must match the number of values. Each hole also wants a kind of value: %d wants a whole number, %s wants text, and %c wants a char. The compiler checks all of this before the program runs.

## sprintf and scanf

sprintf takes the same format and values, and gives back the text instead of printing it. In Sigma it writes the text into the characters you hand it first, as sprintf(line, "%d of %s", n, word), and gives back how many characters it wrote.

In Sigma#, scanf reads one value from the console into a variable. Its format has exactly one hole and nothing else, and the variable is written with out, as in scanf("%d", out n). It gives back 1 when it read a value, and 0 when what was typed was not one. In Sigma you write the variable with & instead, as C does: scanf("%d", &n).

## The old names

Every old name except printf needs version 2 of the project or later. In Sigma#, each old name is one call of the library, and it gives the same value as the long way. strlen(text) gives the same as text.Length. A method or a variable of your own with the same name wins over the old name.

In Sigma, the names that work on text work on characters in memory: strcpy, strcat, strlen, strcmp and strstr, which the [text and memory](jsc:sigma_c_text_memory) page shows.

{{table}} shows some old names and their long way.

Table: Some old names and their long way

| Old name | Long way | Version |
| --- | --- | --- |
| `puts(text)` | `Console.PrintLine(text)` | 2 |
| `putchar(char)` | `Console.Print(char)` | 2 |
| `exit(int)` | `Program.Exit(int)` | 2 |
| `rand()` | `Random.Next(32768)` | 2 |
| `strlen(text)` | `text.Length` | 2 |
| `strcmp(a, b)` | `string.Compare(a, b)` | 2 |
| `atoi(text)` | `Convert.ToInt(text, 0)` | 2 |
| `toupper(char)` | `char.ToUpper(char)` | 2 |
| `fopen(path, mode)` | `File.Open(path, mode)` | 2 |

The [old names in the library](jsc:standard_functions) page lists every old name and the call it makes.

## If something goes wrong

> [!PROBLEM] The compiler says printf's format has to be written out where it is used, in quotes, so its holes can be read.
> Write the format string directly in the call, between double quotes. To print a text you hold in a variable, write printf("%s", text).

> [!PROBLEM] The compiler says printf: the format has 2 holes and the call gives 1 value.
> Give one value for each hole, in the same order.

> [!PROBLEM] The compiler says printf: '%d' takes a whole number, and this is string.
> Use %s for text, or give a whole number to the hole.

> [!PROBLEM] The compiler says '%q' is no hole printf has.
> Use one of the holes in {{table:-3}}.

> [!PROBLEM] The compiler says 'strlen' needs Σ# 2; this project is Σ# 1.
> Use a project that is held to version 2 or later, or use printf, which every version has.

> [!SEE] jsc:sigma_strings_chars, jsc:sigma_library
