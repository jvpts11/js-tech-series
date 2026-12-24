---
section: errors_reading
order: 486
---
# Reading an error line

When you compile a Sigma program, the compiler checks every file of the program and lists each mistake it finds. A compile is one run of the compiler over your files, and the result is either a listing the machine can run or a list of mistakes. Each mistake takes one line, and that line tells you where it is, what kind it is and what it is about.

Table: Parts of an error line

| Part | What it tells you |
| --- | --- |
| The file name | The source file that holds the mistake, under the name you saved it. |
| (12,9) | The line and the column, both counted from 1 at the top left of the file. |
| error | How much it matters. An error stops the build; a warning, shown in dim text, does not. |
| `S2001` | The error code. It names the kind of mistake, and it is the same in every language. |
| The message | What the mistake is, in words, with the names it found in it. |

For example, a mistake in a file called Monitor.sgs can read like this: "Monitor.sgs(12,9): error S2001: expected ';' but found '}'". The compiler expected a semicolon at line 12, column 9, and found a closing brace instead. The place is where the compiler noticed the mistake, so when nothing looks wrong there, look at the end of the line above it.

After the list, the compiler says how many errors there were: "sgsc: 1 error, nothing was written". Nothing was written, so a listing you had from before is still the old one.

Almost everything the compiler tells you is an error. Only two things give a warning: a #warning line in the source, and a system of your own whose kernel leaves a call out (`S4108`). At the prompt, sgsc and scc show the warnings; sigma build and the editors leave them out of a build that worked.

A mistake in a listing has the same shape, only the file name comes with a colon after it: "Monitor.asm: (4,1): error A4003: 'nonsense' is not an instruction". Read it the same way. The listing errors have their own page: [listing errors](jsc:sigma_listing_errors).

## Working through the list

Read the list from the top and fix the first line first. A mistake early in a file can cause the lines after it, so the rest of the list can change when you fix it. The list is sorted by file, then by line, then by column.

1. Go to the file, the line and the column of the first error.
2. Read its message, and look its code up in this chapter if the message is not enough.
3. Fix it, save the file and compile again.

The compiler stops at 100 errors in one build, counting every file together, and it does not say that it left some out. So when the count at the end is exactly 100 errors, fix the ones you see and compile again.

The first letters of the code tell you where to look it up ({{table}}).

Table: Where each code is explained

| Codes | Where they come from | Where to read about them |
| --- | --- | --- |
| `S1001 to S2015` | The shape of the text | [](jsc:sigma_syntax_errors), and [](jsc:sigma_semantic_errors) for S2012 |
| `S3001 to S3211` | The names, the types and the rules of the language | [](jsc:sigma_semantic_errors) |
| `S4011 to S4111` | The build itself | [](jsc:sigma_build_errors) |
| `A4001 to A4019` | A listing, when the machine reads it | [](jsc:sigma_listing_errors) |
| No code | A program that stopped while it ran | [](jsc:sigma_runtime_stops) |

You do not have to go to the prompt to see the errors. The editors run the same compiler as you type, and show the same lines beside your code. The problem list of [the editors](jsc:sigma_editors) groups them by file. The file with the most problems comes first, so the list starts with the file that needs the most work.

> [!DEFINE] compile
> Turning the source text of a program into a listing that a machine can run.

> [!DEFINE] listing
> The text file the compiler writes from a program, with the steps the machine runs. Its file name ends in asm.

## If something goes wrong

> [!PROBLEM] You run a source file, and the prompt answers with one error line and "(and 3 more)".
> The file does not compile, so there is nothing to run, and sigma run shows its first error only. Compile it with sgsc or scc to see them all, and fix them from the top.

> [!PROBLEM] The error points at a line that looks right.
> The mistake is often before that place: a semicolon, a quote or a bracket missing at the end of the line above.

> [!SEE] jsc:sigma_compile_errors
