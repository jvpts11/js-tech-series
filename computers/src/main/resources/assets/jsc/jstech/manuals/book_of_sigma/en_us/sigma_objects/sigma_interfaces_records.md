---
section: sigma_objects
order: 419
---
# Interfaces and records

This page describes Sigma#. Sigma has neither interfaces nor records: it has functions, and structs to keep their data in ([](jsc:sigma_c_programs)).

## Interfaces

An interface lists the methods that a class must write. It is a promise: code that works with an IShape can ask any shape its area, whatever class the shape is. It holds method signatures only: a result type, a name and parameters, ending in a semicolon, with no body.

A class says that it writes an interface with a colon, and then writes every method of it as a public method. It may name several, parted by commas, after its base class if it has one. A struct can write interfaces too, and an interface can stand behind another interface after a colon.

```sgs Shapes.sgs
namespace Shapes;

interface IShape
{
    int Area();
}

class Square : IShape
{
    public int Side;
    public int Area() { return Side * Side; }
}
```

With these, IShape shape = new Square(); holds a square under the name of the interface, and shape.Area() runs the square's method. A List<IShape> holds shapes of every kind.

In Virtual Studio, Virtual Studio Code and Exposure, [[Ctrl]]+[[.]] writes the methods an interface asks for, empty, for you to fill in.

IScript is a built-in interface that makes a program stay up. The [entry points page](jsc:sigma_entry_points) explains it.

## Records

A record is a class-like type made of readonly fields, for values that belong together and do not change. You write its fields in brackets after its name. record Point(int X, int Y); declares a Point with two fields, X and Y, and new Point(1, 2) makes one.

Each field is public and readonly, and the record gets one constructor that takes the fields in order. The record also writes ToString for you, which prints its fields by name, as Point { X = 1, Y = 2 }. Two records with the same fields are equal, because a record is compared by its values.

Table: Records and interfaces, in short

| Kind | What it holds | Copied when stored |
| --- | --- | --- |
| Interface | Method signatures only, with no fields. | Not applicable: it holds no values. |
| Record | readonly fields, set by the constructor. | No: it is shared, as every class is. |

## If something goes wrong

> [!PROBLEM] The compiler says 'Square' says it is a 'IShape' but does not have 'Area'.
> Write every method the interface lists, as a public method.

> [!PROBLEM] The compiler says 'IShape' cannot be made with new.
> An interface has no code of its own. Make an object of a class that writes it.

> [!PROBLEM] The compiler says 'X' is readonly, so it can only be written where it is declared or in a constructor.
> A record's fields do not change. Make a new record with the values you want.

> [!PROBLEM] Sigma says 'interface' is Σ#, not Σ.
> Write functions, and keep their data in a struct, or write the program in Sigma#.

> [!SEE] jsc:sigma_inheritance, jsc:sigma_delegates_events
