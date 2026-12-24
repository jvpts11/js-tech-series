---
section: sigma_data
order: 423
---
# Text and characters

Text is a string: a row of characters between double quotes. A string is a reference type, so it can be null. A char is one character, written between single quotes, and inside the machine it is its number. This page is Sigma#'s text; Sigma keeps text in arrays of characters, as the [text and memory](jsc:sigma_c_text_memory) page shows.

You join text with +. When one side is text, the result is text, so "n = " + 5 gives n = 5. That is also how a number becomes text: "" + n. For more than a few pieces, write the values inside the text: with a dollar sign before the quotes, $"{count} of {name}" puts each value where its name stands.

Two texts are equal with == when they hold the same characters. Text cannot be compared with < or >: to put texts in order, use string.Compare, which needs version 2 of the project or later. It gives back a number below zero, zero or above zero.

A text never changes. Each member below that alters one gives you a new text, and leaves the old one as it was: write name = name.Trim(); to keep the result.

{{table}} shows the members of text.

Table: Members of text

| Member | Gives back | What it does |
| --- | --- | --- |
| `Length` | An int | How many characters the text holds. It is a property, so write no brackets. |
| `Substring(start)` | Text | The text from the place start to the end. |
| `Substring(start, length)` | Text | A piece of the text, of the length you give. |
| `IndexOf(text)` | An int | The place of the first match, counted from 0, or -1 when there is none. |
| `Contains, StartsWith, EndsWith` | A bool | Whether the text holds, starts with or ends with the piece you give. |
| `ToUpper(), ToLower(), Trim()` | Text | A new text in capitals, in small letters, or without spaces at the ends. |
| `Replace(old, new)` | Text | A new text with every old piece changed to new. |
| `Split(char)` | A List of text | The pieces between the character you give, as in "a,b".Split(','). |
| `string.Format(format, value)` | Text | Builds a text from a format and one or two values: string.Format("{0} of {1}", 3, 4) gives 3 of 4. |
| `string.Compare(a, b)` | An int | Puts two texts in order: below zero, zero or above zero. |

Text cannot be indexed like an array: text[0] is refused. To take the first character as text, use Substring(0, 1). A piece past the end of the text stops the program, so check Length first.

To turn text into a number, use Convert: Convert.ToInt("42") gives the number 42, and stops the program when the text is no number. Convert.TryInt tells you instead ([](jsc:sigma_no_exceptions)).

A char has its own tests: char.IsDigit(c), char.IsLetter(c), char.IsWhiteSpace(c), char.ToUpper(c) and char.ToLower(c). They need version 2 of the project or later. The older names, such as toupper, are on the [old names page](jsc:sigma_printf_old_names).

A char in arithmetic becomes a number. 'A' + 1 is an int, 66, not a character. Turn it back with a cast: (char) ('A' + 1) is 'B'.

```sgs Names.sgs
string name = "Ada Lovelace";
int first = name.IndexOf(" ");
string given = name.Substring(0, first);     // "Ada"
bool long_name = name.Length > 8;
string shout = given.ToUpper();              // "ADA"
int order = string.Compare("apple", "banana"); // below zero
```

These lines go inside a method. To build a long text from many pieces, or to look for a pattern in one, version 3 of the language has StringBuilder and Regex ([](jsc:text_tools_library)).

> [!DEFINE] Index
> The place of an item in a row, counted from 0, so the first item is at place 0.

## If something goes wrong

> [!PROBLEM] The compiler says 'string' cannot be indexed by 'int'.
> Use Substring to take a piece of the text instead.

> [!PROBLEM] The compiler says cannot convert 'char' to 'string'.
> Join it to an empty text, as in "" + c, or write it between double quotes.

> [!PROBLEM] The program stops and says "there are no 5 characters from place 1 in a string of 3".
> Substring asked for more than the text has. Compare what you ask for with Length first.

> [!PROBLEM] The program stops and says there is nothing here to reach into, on a text.
> The text is null. Give the variable a text, even an empty one, or test it with text != null.

> [!SEE] jsc:sigma_list_map, jsc:sigma_printf_old_names
