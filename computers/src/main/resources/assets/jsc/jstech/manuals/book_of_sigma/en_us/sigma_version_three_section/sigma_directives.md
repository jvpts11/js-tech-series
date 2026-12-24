---
section: sigma_version_three_section
order: 431
---
# \#if and the symbols

A directive is a line that starts with # and speaks to the compiler, not to the machine. With #if, a part of a file is compiled only when a symbol is defined. The lines that are left out are not read at all, so they may hold anything. It is how one source file serves two machines, or keeps lines that only help while you look for a mistake. Directives work in Sigma and in Sigma#, from version 3 on.

Say you want a program to tell you what it is doing, but only in the builds you debug:

1. Write a line with #if DEBUG above the lines that tell you.
2. Write a line with #endif below them.
3. Build with sgsc --debug to have those lines in the program, and without it to leave them out ([](jsc:sigma_debugging)).

{{table}} shows the directives:

Table: The directives

| Written as | What it does |
| --- | --- |
| `#if SYMBOL` | Compiles the lines up to the next #elif, #else or #endif when the symbol is defined. A condition joins symbols, true and false with &&, \|\|, !, == and !=, and brackets. |
| `#elif SYMBOL` | Another condition, asked when the ones before it were false. |
| `#else` | The lines compiled when no condition was true. |
| `#endif` | Ends the #if. |
| `#define SYMBOL, #undef SYMBOL` | Defines a symbol, or takes one away, from that line to the end of the file. |
| `#error text, #warning text` | Stops the build with that text, or tells it and goes on. |

The compiler defines some symbols itself, so that one file can be built differently for each machine:

Table: The symbols the compiler defines

| Symbol | When |
| --- | --- |
| The instruction set, in capitals, as X86 for jsc:x86 or X86_64 for jsc:x86_64 | Always: the machine the listing is built for. |
| The era, in capitals, as VINTAGE | When the machine that builds knows its era. |
| `SIGMA_3` | In every build of version 3. |
| `DEBUG` | In a build made for the debugger. |

Your project can define its own symbols too, with a define: line in its project file ([](jsc:sigma_projects)). Each directive stands on a line of its own.

A symbol is defined or it is not: it holds no value. For a number with a name, use a const ([](jsc:sigma_constants_goto)). There is no #include either: a using line, or use in Sigma, brings a library in.

> [!DEFINE] Directive
> A line that starts with #, which tells the compiler which lines to read.

> [!DEFINE] Symbol
> A name a directive asks about, which is defined or is not.

## If something goes wrong

> [!PROBLEM] The compiler says an #if is never closed with an #endif.
> Add the #endif where the part that depends on the symbol ends.

> [!PROBLEM] The compiler says a word is not a directive the language reads.
> Use one of the directives in {{table:-2}}, with nothing after the symbol.

> [!PROBLEM] Lines you want are left out of the program.
> Their symbol is not defined, or is written another way: symbols are in capitals, and capitals count.

> [!SEE] jsc:sigma_version_three
