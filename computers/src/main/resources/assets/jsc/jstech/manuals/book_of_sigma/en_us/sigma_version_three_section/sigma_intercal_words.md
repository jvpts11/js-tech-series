---
section: sigma_version_three_section
order: 430
---
# comefrom, abstainfrom, reinstate, ignore and remember

These five words come from INTERCAL, a language written to be strange. You never need them: they are a curiosity, and comefrom is a goto seen from its other end. You can use them in Sigma and in Sigma#, from version 3 on, and each costs one instruction. A label is a name and a colon in front of a statement ([](jsc:sigma_constants_goto)).

{{table}} shows the five words.

Table: The five words

| Written as | What it does |
| --- | --- |
| `comefrom label;` | When the statement the label marks ends, the program goes on after the comefrom instead. A label takes one comefrom. |
| `abstainfrom label;` | Switches off the code from the statement the label marks to the end of its block: from then on it is skipped. Switching off twice is the same as once. |
| `reinstate label;` | Switches that code on again. |
| `ignore x;` | Every later write to x vanishes, though it still costs its instructions. x is a local, a field or a static field. |
| `remember x;` | Writes to x count again. |

What is switched off and what is ignored belongs to the running program, and is saved with it when the world is put away. Both start clean each time the program starts.

abstainfrom has one honest use: it switches off a noisy part of a program that stays up, and reinstate brings it back.

```sg Odd.sg
use standard;

int main(void) {
    int count = 1;
    ignore count;
    count = 99;
    remember count;
    abstainfrom loud;
    {
    loud:
        printf("never printed\n");
    }
    printf("%d\n", count);
    return 0;
}
```

This program prints "1": the write of 99 vanished, and the block from the label loud to its end was switched off before it was reached.

## If something goes wrong

> [!PROBLEM] The compiler says the label already has a comefrom.
> Keep one comefrom for each label.

> [!PROBLEM] The compiler says a comefrom stands in a block that holds its label.
> Move the comefrom to the block the label is in, or to one around it.

> [!PROBLEM] The compiler says only a local, a field or a static field can be ignored.
> Ignore a variable or a field, not an element of an array or a value.

> [!SEE] jsc:sigma_constants_goto
