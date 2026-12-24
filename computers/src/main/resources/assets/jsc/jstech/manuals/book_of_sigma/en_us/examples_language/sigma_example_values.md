---
section: examples_language
order: 509
---
# Values

A struct is a value. When you store one, or hand it to a method, you get a copy of it, and changing the copy leaves the first one alone. This example shows that with a struct called Vec, and it puts the struct into a field, a static field, an array and a list.

A class is a reference type: two names can point at one object, and both see every change made to it. The class Held in this example holds a struct in a field, and its static field is shared by the whole program.

## The program

```sgs Values.sgs
using System.*;
using System.Collections.*;
namespace Corpus;
struct Vec {
    public int X;
    public int Y;
}
class Held {
    public Vec Spot;
    public static Vec Origin;
}
class ValuesCorpus {
    static Vec Kept;

    static void Main() {
        Vec one = new Vec();
        one.X = 1;
        one.Y = 2;

        Vec copy = one;
        copy.X = 9;
        Console.PrintLine("" + one.X + copy.X);

        Kept = one;
        Held held = new Held();
        held.Spot = one;
        Held.Origin = one;
        Console.PrintLine("" + Kept.X + held.Spot.Y + Held.Origin.X);

        Vec given = Same(one);
        Console.PrintLine("" + given.X + given.Y);

        Vec[] spots = new Vec[3];
        spots[0] = one;
        spots[1] = copy;
        spots[2] = new Vec();
        Console.PrintLine("" + spots[0].X + spots[1].X);

        List<Vec> many = new List<Vec>();
        many.Add(one);
        many.Add(copy);
        Console.PrintLine("" + many.Count);

        int total = 0;
        foreach (Vec spot in spots) {
            total = total + spot.X;
        }
        foreach (Vec spot in many) {
            total = total + spot.Y;
        }
        Console.PrintLine("" + total);

        int[] numbers = new int[4];
        numbers[0] = 5;
        numbers[3] = 7;
        int sum = 0;
        foreach (int number in numbers) {
            sum = sum + number;
        }
        Console.PrintLine("" + sum);

        string[] words = new string[2];
        words[0] = "a";
        words[1] = "b";
        string joined = "";
        foreach (string word in words) {
            joined = joined + word;
        }
        Console.PrintLine(joined);

        List<string> names = new List<string>();
        names.Add("x");
        foreach (string name in names) {
            Console.PrintLine(name);
        }
    }

    static Vec Same(Vec spot) {
        Vec back = spot;
        return back;
    }
}
```

It needs nothing but the computer. Run it, and it prints these lines:

```session
{"lines": [{"prompt": "player@pc:~$ ", "text": "sigma run Values.asm", "typed": true}, {"text": "19"}, {"text": "121"}, {"text": "12"}, {"text": "19"}, {"text": "2"}, {"text": "14"}, {"text": "12"}, {"text": "ab"}, {"text": "x"}], "look": "jsc:guide/terminal/bash", "title": "Ubuntu"}
```

The first line is the whole lesson: X of the first struct still has the value 1, and X of its copy has the value 9.

## What the lines do

Table: Lines of the program

| Line | What it does |
| --- | --- |
| `struct Vec` | Declares Vec, a struct with two fields, X and Y, both of type int. |
| `class Held` | Declares a class with a struct field called Spot and a static field called Origin. |
| `Vec copy = one; copy.X = 9;` | Stores a copy of the struct one in copy. Changing the copy leaves one as it was. |
| `Kept = one; held.Spot = one; Held.Origin = one;` | Each store makes its own copy, so the three places hold separate values. |
| `Same(one)` | Hands the struct one to a method, which gives back a copy of it. |
| `spots[0] = one;` | Stores a copy in an element of the array. |
| `spots[2] = new Vec();` | Puts a new empty struct in the last element, as one element is given a value. |
| `many.Add(one);` | Adds a copy to the list. |
| `foreach (Vec spot in spots)` | Goes over the array, one struct at a time. The next one does the same with the list. |
| `foreach (int number in numbers)` | Adds up the numbers of an array. The ones never set are 0, so the sum is 12. |
| `joined = joined + word;` | Joins the texts of an array into one. |

> [!DEFINE] Value type
> A type whose values are copied when they are stored or handed over, such as a struct.

> [!DEFINE] Reference type
> A type whose values are one shared object: every name for it sees the same object, as with a class.

> [!DEFINE] Static
> Belongs to the type, not to one object: every part of the program sees the same value.

> [!DEFINE] Array
> A row of values of one type with a fixed length, made with new and the length, such as new Vec[3].

A variable or a field you did not give a value starts as an empty struct, its numbers at 0, so a struct in a field is never nothing. An array is the same: new Vec[3] makes 3 places, each with an empty struct of its own. The places of an array of numbers start at the number 0.

## If something goes wrong

> [!PROBLEM] You change a struct, and the one you took it from stays as it was.
> A struct is copied each time you hand it over, so you changed the copy. Write the copy back in its place, as in spots[0] = copy;, or use a class, which is never copied.

> [!PROBLEM] You change a struct you took out of a list, and the list still has the old one.
> What you took out is a copy. Put the changed one back, as in many[0] = copy;.

> [!PROBLEM] A struct declares a base class, and the compiler refuses it with code S3041.
> A struct can implement interfaces, but it cannot have a base class. Remove the base class from the struct.

> [!SEE] jsc:sigma_classes, jsc:sigma_library
