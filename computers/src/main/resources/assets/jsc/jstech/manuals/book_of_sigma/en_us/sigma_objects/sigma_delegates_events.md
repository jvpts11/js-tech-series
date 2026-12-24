---
section: sigma_objects
order: 420
---
# Properties, events, delegates and lambdas

These four let the parts of a program talk to each other without knowing much about one another: a button calls your code when it is clicked, a list sorts itself by the rule you hand it. Sigma has none of the features on this page, and Sigma# has all of them. In Sigma, a typedef names the shape of a function, and you hand a function over by its name ([](jsc:sigma_c_programs)).

## Properties

A property is a named value of an object, written with get and set, as in public int Size { get; set; }. You read and write it as a field: till.Size = 3; or int n = till.Size;. With private set, only the class itself changes it, and with get alone only its constructor does. The library's types have many, such as the Text of a label.

get and set are written with no body: a property of your own runs no code. For a value worked out each time, write a method, such as int Total(). Write both words, since a property with get alone can never be given a value.

## Delegates

A delegate is a named shape of method. A value of a delegate type can hold any method of that shape, and you call the value as if it were a method. The line delegate int Pick(int a, int b); declares a shape that takes two ints and gives back an int.

The System namespace has three ready-made delegates:

Table: The delegates of System

| Delegate | Takes | Gives back |
| --- | --- | --- |
| `Action` | Nothing | Nothing |
| `Action<T>` | One value, of the type T | Nothing |
| `Func<T, R>` | One value, of the type T | A value of the type R |

```sgs Pick.sgs
using System.*;
using System.IO.*;

namespace Shop;

delegate int Pick(int a, int b);

class Chooser
{
    static void Main()
    {
        Pick biggest = (int a, int b) => a > b ? a : b;
        Console.PrintLine("" + biggest(3, 9));
    }
}
```

This program prints "9". The value biggest holds a lambda, which is the next thing on this page. It could hold a method just as well, by its name alone: Pick biggest = Largest;.

## Lambdas

A lambda is a short method written in place. x => x \* 2 takes one value, and () => { statements } takes none, with a block of statements for its body. The shape comes from the delegate that the lambda is given to, so its parameters and its result must match that delegate. A lambda can use the local variables of the method it sits in, and it can use this.

```sgs Count.sgs
using System.*;
using System.IO.*;

namespace Shop;

class Till
{
    static void Main()
    {
        int kept = 0;
        Action count = () => {
            kept++;
            Console.PrintLine("" + kept);
        };
        count();
    }
}
```

This program prints "1". The lambda works on the variable kept itself, not on a copy: after the call, kept holds the number 1 in Main as well.

## Events

An event lets an object announce that something happened, to whoever asked to be told. A class declares one with the word event and a delegate type, as in public event Action Changed;. The type is Action, one with values such as Action<int>, or a delegate you declared yourself.

Other code subscribes with +=, handing over a method or a lambda, and unsubscribes with -=. Only the class that declares the event can raise it, by calling it. An event nobody subscribed to holds nothing, and raising it then stops the program, so test it first: if (Changed != null) Changed();

> [!DEFINE] Event
> A way for an object to announce that something happened. Other code subscribes to it with += and unsubscribes with -=.

> [!DEFINE] Lambda
> A short method written in place, which takes its shape from the delegate it is given to.

## If something goes wrong

> [!PROBLEM] The compiler says an event's type must be a delegate.
> Give the event the type Action, or a delegate of your own, such as delegate void Heard(string text);. Action<T> is not taken there.

> [!PROBLEM] The compiler says an event can only be raised inside the type that declares it.
> Call a method of the class that declares the event, and let that method raise it.

> [!PROBLEM] The program stops with "there is nothing here to reach into" where an event is raised, or a delegate is called.
> Nobody subscribed to the event, or the delegate holds no method. Test it against null before you call it.

> [!PROBLEM] The compiler says this lambda does not have the shape 'Pick' takes.
> Give the lambda the same parameters and the same result as the delegate.

> [!PROBLEM] The compiler says a lambda that keeps a variable a loop declares is not built yet.
> Write a method that takes the value and gives back the lambda, and call it in the loop: each lambda then keeps a value of its own. Declared before the loop, one variable is shared by them all.

> [!PROBLEM] The compiler says 'Ring' is a method: call it, or hand it over where a delegate of its shape is wanted.
> Write Ring() with its brackets, or hand the method to a delegate of its shape.

> [!PROBLEM] The compiler stops at the { after get or set.
> A property of your own has no code behind it. Leave the bodies out, or write a method.

> [!SEE] jsc:sigma_methods_out_ref, jsc:sigma_namespaces_using
