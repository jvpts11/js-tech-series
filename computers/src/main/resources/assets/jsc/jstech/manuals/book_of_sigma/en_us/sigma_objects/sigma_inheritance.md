---
section: sigma_objects
order: 418
---
# Inheritance: virtual, override and abstract

Inheritance lets one class build on another. A class that inherits from a base class has all of the base class's members, and it can add new ones or replace some of them. You write the base class after a colon, as in class Car : Vehicle. A class has one base class at most.

A method that a derived class may replace must be marked virtual in the base class. The derived class replaces it with override, and keeps the same parameters. Without override, a method with the same name and parameters as one above it is refused, so a method never gets hidden by accident.

```sgs Garage.sgs
namespace Garage;

class Vehicle
{
    public virtual string Name() { return "vehicle"; }
}

class Car : Vehicle
{
    public override string Name() { return "car"; }
}
```

Which version runs depends on what the object really is, not on the type of the name that holds it. After Vehicle mine = new Car();, mine.Name() gives "car". That is what inheritance is good for: a program can keep a list of vehicles and ask each one its name, without knowing which kind it is.

Table: Words of inheritance

| Word | What it says |
| --- | --- |
| `virtual` | A class built on this one may replace the method. |
| `override` | The method replaces the base class's own. |
| `abstract` | The method has no body here, and each class built on this one writes one. |

An abstract method has no body. It says that each class deriving from this one must write one. A method marked abstract needs an abstract class, and an abstract class cannot be made with new. Classes, and so inheritance, are Sigma#'s: Sigma has none, and keeps its data in structs ([](jsc:sigma_c_programs)).

When the replacing method needs the work of the one it replaces, it calls it with base, as in base.Describe(). That runs the base class's own method, never the replacement again. A struct cannot have a base class, and a static method cannot be virtual, override or abstract.

## Asking what an object really is

A name of the type Vehicle can hold a Car. Three forms ask which it is, or take it as what it is:

Table: The tests and casts of a type

| Form | What it gives |
| --- | --- |
| `mine is Car` | true when the object is a Car, or of a class built on Car. |
| `mine as Car` | The object as a Car, or null when it is not one. |
| `(Car) mine` | The object as a Car. When it is not one, the program stops. |

> [!DEFINE] Inheritance
> A way for a class to take on the members of another class, and then add to them or replace some of them.

> [!DEFINE] Virtual
> Marks a method that a derived class may replace.

> [!DEFINE] Override
> Marks a method that replaces a virtual method of the base class.

> [!DEFINE] Abstract
> Marks a method with no body, or a class that cannot be made with new, which needs a derived class to finish it.

## If something goes wrong

> [!PROBLEM] The compiler says only a class or an interface can stand behind the colon.
> Name a class as the base class, and only one. After it, or in place of it, you may name interfaces.

> [!PROBLEM] The compiler says 'Name' is already on 'Vehicle', so write it with override to replace it.
> Add override in front of the method.

> [!PROBLEM] The compiler says 'Name' on 'Vehicle' is not virtual, so nothing can replace it.
> Add virtual to the method in the base class, or give the method in the derived class another name.

> [!PROBLEM] The compiler says 'Name' is written with override but nothing above it has it.
> Remove override, or check that the name and the parameters match the method above.

> [!PROBLEM] The compiler says 'Draw' has no body, so 'Shape' has to be declared abstract.
> Declare the class abstract, or give the method a body.

> [!PROBLEM] The compiler says 'Shape' is abstract, so it cannot be made with new.
> Make an object of a class that derives from it, and give that class the bodies it needs.

> [!PROBLEM] The program stops with a message such as "this is not a Car".
> A cast took the object for a class it is not. Test it with is first, or use as and compare the result with null.

> [!SEE] jsc:sigma_entry_points, jsc:sigma_classes
