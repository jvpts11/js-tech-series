---
section: sigma_reference_overview
order: 183
---
# Sigma and Sigma#

Sigma and Sigma# are the languages the programs of your computers are written in, by you or by other players. This chapter is their reference: each page after this one is a namespace of the library, with every type and call in it. For each call it says what it gives back, what it costs in credits beyond the instruction that makes it, and the version of the language it came in.

It is a place to look things up, not to learn from. The Book of Sigma teaches the languages, and it is where to start if you have never written a program ([](jsc:sigma_two_languages)). It shows how to install the compilers ([](jsc:sigma_installing)), and the files a program is made of and the forms it takes ([](jsc:sigma_first_program), [](jsc:sigma_entry_points)). Then come every error the compiler gives ([](jsc:sigma_reading_an_error)), the costs of running ([](jsc:call_costs)), the debugger ([](jsc:sigma_debugging)) and what each version brought ([](jsc:sigma_version_three)).

You can read this chapter in the binder or on any of your computers, through the system's help: info sigma on a Linux, the Help of a desktop, or the manuals of the terminal ([](jsc:help_on_a_computer)). The pages are written from the library itself, so they say what your machines run.

## How to read a page

Each page has a table with a row for each call. A call is written as you type it: `Console.PrintLine(string)` takes a text, `Time.Tick` has no brackets because it is a value you read, and `new Label(string)` makes a new object. To use a namespace in Sigma#, start your file with its using line, which each page gives.

> [!DEFINE] Namespace
> A named part of the library. A using line at the top of a Sigma# file brings in everything it holds.

The lists, maps and other collections of System.Collections have their pages in the Book of Sigma instead ([](jsc:sigma_list_map), [](jsc:more_collections_library)).

## If something goes wrong

> [!PROBLEM] The compiler says a name is in a namespace, and to add a using line.
> Copy the line it gives to the top of your file. It is the using line of the page that type is on.

> [!PROBLEM] The compiler refuses a call that is in the table.
> Look at its Since column: your compiler may be of an older version. Bring it up to date, or do without the call.

> [!SEE] jsc:sigma_first_program, jsc:call_costs, jsc:sigma_debugging
