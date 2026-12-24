---
section: errors_compile
order: 487
---
# How the compiler reads a file

The compiler does not check a file all at once. It goes through a few steps in order, and each step can find mistakes. A mistake in one step can hide the mistakes of the steps after it, so the list can change as you fix things. That is normal, and it does not mean you broke something.

{{table}} shows the steps of a build.

Table: The steps of a build

| Step | What it checks | Its codes |
| --- | --- | --- |
| Reading the text | The characters and the words of each file, one piece at a time, and the lines that start with #. | `S1001 to S1012` |
| Grammar | The shape of each line: its brackets, its keywords and its punctuation. | `S2001 to S2015` |
| Language rules | Whether the language and the version of the project have every feature the file uses. | `S3052, S3057, S3202` |
| Meaning | What the names and the types in the file stand for. | `S3001 to S3211` |
| Listing | Nothing is left to check: the listing is written, unless the program uses a form that is not built yet. | `S4011` |

The compiler checks meaning only when the earlier steps found no mistake at all, in any file of the program. So a file with a syntax error shows its syntax errors first, and its meaning errors appear after you have fixed them. The editors run this same compiler as you type, so they do the same: one missing semicolon hides the meaning errors until you put it back.

{{table}} shows the two language levels.

Table: The two language levels

| Level | Mark | Source file ends in | Compiler | What it has |
| --- | --- | --- | --- | --- |
| Sigma | Σ | `sg` | `scc` | The smaller language, written in functions and structs, which the oldest machines take. |
| Sigma# | Σ# | `sgs` | `sgsc` | Everything the language has. |

The compiler also builds for one kind of processor. Unless you choose another, a Sigma program is built for IA-16 and a Sigma# program for x86, the oldest instruction set each one can use, so it runs on as many computers as it can. You choose with --arch, or with --isa in sigma build ([](jsc:sigma_compile)).

The compiler reads at most 128 levels of nesting, which means blocks inside blocks inside blocks. Deeper than that, it reports code S2013 and does not read the rest of the file.

> [!DEFINE] syntax error
> A mistake in the shape of the text: a missing bracket, a word where a symbol belongs, or a line that is not finished.

> [!DEFINE] build
> One run of the compiler over a program: it gives a listing, or the messages when the program has mistakes.

> [!DEFINE] meaning
> What the names and the types of a program stand for, checked once its shape is right.

> [!DEFINE] instruction set
> The machine instructions a computer's processor runs. Each computer has one, and a program is built for one.

## If something goes wrong

> [!PROBLEM] The list changed after you fixed one line, and new mistakes appeared.
> That is expected: the steps hide each other's mistakes. Fix the first line of the new list, then compile again.

> [!PROBLEM] The compiler gives you a list of mistakes and no listing.
> The listing is written only when no mistake is left. Fix every line in the list, then compile again.

> [!SEE] jsc:sigma_syntax_errors, jsc:sigma_semantic_errors, jsc:sigma_build_errors
