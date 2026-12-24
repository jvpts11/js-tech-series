---
section: library_toolkit
order: 462
---
# StringBuilder and Regex: building and matching text

Joining texts with + makes a new text every time. When you build a long text a piece at a time, use a StringBuilder: each piece is added at the same cost, however long the text already is. When you look for a text by its shape rather than its letters, use Regex. Both live in System.Text: write using System.Text.\*; at the top of the file. They came with Sigma# 3 ([](jsc:sigma_version_three)).

{{table}} shows the members of StringBuilder.

Table: StringBuilder members

| Member | What it does |
| --- | --- |
| `new StringBuilder(), StringBuilder.new()` | An empty builder. |
| `StringBuilder.Append(text)` | Adds the text at the end, and gives the builder back, so calls can follow one another. |
| `StringBuilder.AppendLine(text)` | Adds the text and a line break, and gives the builder back. |
| `StringBuilder.Clear()` | Empties the builder, and gives it back. |
| `StringBuilder.ToString()` | Everything added, as one text. |
| `StringBuilder.Length` | How many characters it holds. |

A pattern finds text by its shape: \\d+ is one or more digits. Regex matches a pattern written as Java and C# write them. {{table}} shows its members:

Table: Regex members

| Member | What it gives |
| --- | --- |
| `Regex.IsMatch(text, pattern)` | True when the pattern is found anywhere in the text. |
| `Regex.Match(text, pattern)` | A List of texts: the first match, then each of its groups, or an empty list when there is none. |
| `Regex.Matches(text, pattern)` | A List with every match, in order. |
| `Regex.Replace(text, pattern, with)` | The text with every match replaced. $1 in the replacement stands for the first group. |
| `Regex.Split(text, pattern)` | A List with the pieces between the matches. |

These are the pieces of a pattern you use most:

Table: The pieces of a pattern

| Piece | What it finds |
| --- | --- |
| `^`, `$` | The start and the end of the text. |
| `.` | Any one character. |
| `\d`, `\w`, `\s` | A digit; a letter, a digit or an underscore; a space. |
| `[abc]` | One of the characters in the brackets. |
| `+`, `*`, `?` | One or more, none or more, and none or one of what stands before it. |
| `(...)` | A group: a part of the match you want on its own. |

A pattern costs a credit for every 4096 characters it reads. Some patterns read the same text many times over: a pattern that would read it more than 256 times over stops the program instead.

These lines pick the lines of a file that start with iron, and put them in one text:

```sgs Builder.sgs
StringBuilder report = new StringBuilder();
foreach (string line in File.Read("stock.txt").Split('\n')) {
    if (Regex.IsMatch(line, "^iron")) {
        report.AppendLine(line);
    }
}
Console.PrintLine(report.ToString());
```

> [!DEFINE] Pattern
> A text that describes the shape of the text to find, such as \\d+ for a run of digits.

## If something goes wrong

> [!PROBLEM] The program stops and says the text is not a pattern.
> Check the pattern's brackets and backslashes. In a text, write a backslash twice: "\\\\d".

> [!PROBLEM] The program stops and says the pattern read the text too many times over.
> Write a simpler pattern: a group repeated inside a repeated group is what reads without end.

> [!PROBLEM] The compiler says "'\\d' is not an escape the language knows".
> The pattern's backslash is written once in the text. Write it twice: "\\\\d".

> [!SEE] jsc:sigma_strings_chars, jsc:numbers_and_time, jsc:data_library
