---
section: sigma_version_three_section
order: 429
---
# const, labels and goto

Both of these work in Sigma and in Sigma#, from version 3 on.

## const

const declares a value the compiler knows, which never changes. Use one for a number you would otherwise write in several places, such as the size of a row: change it once, and it changes everywhere.

You write const before the type of a local or a field, and give it its value at once: const int Size = 16;. The value is made of literals, other consts, enum values and operators. A const field is static, and every place that reads it is written with the value itself. In Sigma, a const may also stand at the top of a file, outside the functions.

A value the program works out while it runs cannot be a const. In Sigma#, keep it in a readonly field instead ([](jsc:sigma_classes)).

## Labels and goto

A label names a statement. You write a name and a colon in front of it, as in done:. Then goto done; jumps to that statement. A jump may leave blocks and loops, but it never goes into a block, and nothing jumps out of a finally.

Most of the time a loop, with break and continue, says the same more clearly ([](jsc:sigma_control_flow)). goto earns its place when you want to leave several loops at once.

In Sigma#, goto case 3; and goto default; jump to an arm of the switch around them.

```sg Retry.sg
use standard;

int main(void) {
    const int tries = 3;
    int left = tries;
again:
    left--;
    printf("%d left\n", left);
    if (left > 0)
        goto again;
    return 0;
}
```

This program prints 2 left, 1 left and 0 left. A goto costs what a jump of a loop costs, and a const costs nothing at all: the listing holds its value.

> [!DEFINE] Label
> A name and a colon in front of a statement, which a goto jumps to.

## If something goes wrong

> [!PROBLEM] The compiler says the const's value is one known when compiling.
> Give the const a value made of literals, other consts and operators, with no call and no variable in it.

> [!PROBLEM] The compiler says a name is a const, so its value never changes.
> Something in the program writes to it. Take that line out, or make it a plain variable.

> [!PROBLEM] The compiler says a jump may leave a block, never enter one.
> Move the label out of the block, to the block the goto stands in or one around it.

> [!SEE] jsc:sigma_intercal_words, jsc:sigma_control_flow
