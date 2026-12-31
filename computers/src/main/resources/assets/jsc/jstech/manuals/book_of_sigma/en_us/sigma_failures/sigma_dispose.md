---
section: sigma_failures
order: 426
---
# Freeing objects with dispose

A program makes objects with new, and each object takes some of the memory the program may use: from 1 MB on a Vintage computer to 32 MB on an Exa, unless you start it with more ([](jsc:sigma_run)). This language has no garbage collector. Here, an object stays until your program disposes of it, or until the program ends.

> [!DEFINE] Garbage collector
> A part of a machine that finds objects nothing uses any more, and frees them. This language has none.

A program that does its work and ends rarely has to think about it: everything goes when it ends. It matters in a program that stays up, or that makes objects over and over in a loop.

The dispose statement says that you have finished with an object. You write the word, then the name of the object, as in dispose scratch;. The name must hold an object: dispose of an enum value or a number is refused.

```sgs Work.sgs
namespace Work;

class Scratch
{
    public int Size;
    public Scratch(int size) { Size = size; }
}

class Work
{
    static void Main()
    {
        Scratch scratch = new Scratch(4096);
        dispose scratch;
    }
}
```

After dispose, the name holds nothing, and the object cannot be used again. Using that name stops the program with "there is nothing here to reach into". If another name still points to the same object, using it stops the program with "this was disposed and cannot be used".

dispose frees that one object. What the object holds in its fields, such as a List of its own, stays, so dispose of those first.

## Memory in a program that stays up

Memory is counted to the byte: each new takes bytes from the memory your program may use, and a program that asks for more stops with an out of memory message, which names the lines that hold the most.

Text counts as well. A text written in quotes takes memory again each time its line runs, and so does each text that + makes. In a loop or in OnTick, which runs 20 times a second, even a short text adds up: one made every tick fills 1 MB in less than an hour. To keep a program going for days:

1. Keep the objects and texts it needs over and over in fields, made once.
2. Make a new text only when something changed, not every tick.
3. Dispose of what you made for a moment, as soon as you are done with it.
4. Give the program more memory with --heap when it still needs it.

In Sigma, memory you took with malloc or calloc goes back with free, and an array of characters is written over in place ([](jsc:sigma_c_text_memory)). A text in quotes takes memory each time its line runs there too, and so do printf and sprintf.

## If something goes wrong

> [!PROBLEM] The compiler says only an object can be disposed, not 'Level'.
> Dispose only objects made with new. A value of an enum is not an object.

> [!PROBLEM] The program stops and says this was disposed and cannot be used.
> Make a new object with new when you need one again.

> [!PROBLEM] The program stops and says there is nothing here to reach into, after a dispose.
> The name you disposed holds nothing any more. Give it a new object first.

> [!PROBLEM] The program stops with an out of memory message.
> Look at the lines the message names, and dispose of what they make once you no longer need it. Or start the program with more memory.

> [!SEE] jsc:sigma_no_exceptions, jsc:sigma_runtime_stops, jsc:sigma_limits
