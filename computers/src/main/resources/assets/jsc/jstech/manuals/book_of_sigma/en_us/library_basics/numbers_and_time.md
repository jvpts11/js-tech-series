---
section: library_basics
order: 441
---
# Math, Convert, Random and Time

Programs compute with numbers, and the library gives you the common sums in Math and the conversions between text and numbers in Convert. Random draws numbers by chance, and Time tells the program what the world's clock says. Calls to these cost nothing.

In Sigma#, all four are in System.Utils. In Sigma, they come with use standard;, with fewer members.

```sgs Dice.sgs
using System.IO.*;
using System.Utils.*;

namespace Games;

class Dice
{
    static void Main()
    {
        Random.Seed(Time.Tick);
        int roll = Random.Next(6) + 1;
        Console.PrintLine("You rolled " + roll);
    }
}
```

This program rolls a die: a number from 1 to 6, and another one each time you run it.

## Math

Table: Math members

| Member | What it does |
| --- | --- |
| `Math.Abs(number)` | The size of a number, without its sign. |
| `Math.Min(a, b)` | The smaller of two numbers. |
| `Math.Max(a, b)` | The larger of two numbers. |
| `Math.Floor(number)` | The whole number at or below a decimal number. |
| `Math.Ceil(number)` | The whole number at or above a decimal number. |
| `Math.Round(number)` | The nearest whole number. Sigma# only. |
| `Math.Sqrt(number)` | The square root of a decimal number. |
| `Math.Pow(number, power)` | A number raised to a power. |
| `Math.Clamp(value, low, high)` | The value, kept between low and high. Sigma# only. |
| `Math.Sin(angle), Math.Cos(angle), Math.Tan(angle)` | The sine, the cosine and the tangent of an angle. Version 3. |
| `Math.Asin(number), Math.Acos(number), Math.Atan(number)` | The angle that has that sine, cosine or tangent. Version 3. |
| `Math.Atan2(y, x)` | The angle of the way from 0, 0 to that point. Version 3. |
| `Math.Exp(number), Math.Log(number), Math.Log10(number)` | The power of e, the natural logarithm and the one of base 10. Version 3. |
| `Math.PI, Math.E` | The two numbers. Sigma# only, version 3. |

Sigma has every member that does not say Sigma# only, and calls it by its old name: sqrt(x), sin(x), atan2(y, x).

Angles are in radians: a whole turn is 2 * Math.PI, and to turn degrees into them you multiply by Math.PI / 180.

Abs, Min, Max and Clamp give an int when you hand them ints, and a double when you hand them doubles. The others always give a double, even Floor, Ceil and Round. To put one of those in an int, write a cast: int whole = (int) Math.Round(2.6); gives 3.

## Convert

Table: Convert members

| Member | What it does |
| --- | --- |
| `Convert.ToInt(text)` | The whole number in the text. Stops the program when the text is not a number. |
| `Convert.ToInt(text, fallback)` | The whole number in the text, or the fallback when the text is not a number. Version 2. |
| `Convert.ToLong(text)` | A long whole number. Sigma# only. |
| `Convert.ToFloat(text)` | A short decimal number. Sigma# only. |
| `Convert.ToDouble(text)` | The decimal number in the text. |
| `Convert.ToBool(text)` | True or false, from the text. |
| `Convert.ToString(value)` | The text of a value. |
| `Convert.ToString(number, base)` | The number as text in a base from 2 to 36. Version 2. |
| `Convert.TryInt(text, out value)` | True and the number when the text is a number. False and 0 otherwise. Sigma# only. |
| `Convert.TryLong, Convert.TryDouble, Convert.TryBool` | The same as TryInt, for the other kinds. Sigma# only. |

Spaces around the number are ignored. Anything else is not: "1,000" and "12 items" are no numbers, and "2.5" is one for ToDouble and none for ToInt.

A base is how many different digits a number is written with. Base 10 is the ordinary way, and base 16 is hexadecimal. Base 10 keeps the minus sign. Every other base writes the 32 bits of the number, so -1 in base 16 is ffffffff.

Convert.ToBool takes true, yes, y, on or 1 for true, and false, no, n, off or 0 for false, in any case.

## Random

Table: Random members

| Member | What it does |
| --- | --- |
| `Random.Next(bound)` | A whole number from 0 up to the bound, not including the bound. |
| `Random.NextDouble()` | A decimal number from 0 up to 1, not including 1. Sigma# only. |
| `Random.Seed(number)` | Starts the sequence again from that number. |

Random is in Sigma# from version 1, and in Sigma from version 2. The numbers of a program are one sequence, its own, and every program starts it at the same place. So a program that never calls Seed draws the same numbers each time it runs. Give Seed a number that changes, as Time.Tick does, once at the start. Give it the same number to get the same sequence again, which helps when you look for a mistake.

## Time

Table: Time members

| Member | What it does |
| --- | --- |
| `Time.Tick` | How many ticks the world has run, as a long whole number. |
| `Time.DayTime` | The time of day in ticks, from 0 up to 23,999. Sigma# only. |
| `Time.Day` | The day number of the world's clock. |
| `Time.Ticks(seconds)` | The number of ticks in that many seconds. Sigma# only. |

A tick is one step of the world's clock, and the game runs 20 ticks each second. Time.Tick only ever counts up, so use it to measure how long something takes. DayTime and Day follow the sun: 0 is six in the morning, 6,000 is noon and 18,000 is midnight, and they jump ahead when players sleep.

Thread.Sleep and the other waits take ticks, so Thread.Sleep(Time.Ticks(5)) waits 5 seconds. For hours, weeks and seasons, version 3 has Calendar ([](jsc:calendar_library)). The credits a program gets each tick are explained in [](jsc:credits_per_tick).

> [!DEFINE] Bound
> The number a whole-number draw stays below. Random.Next(6) gives 0 to 5.

## If something goes wrong

> [!PROBLEM] The program stops and says that 'abc' is not a number.
> Give a fallback as the second value of Convert.ToInt, or check the text first with Convert.TryInt.

> [!PROBLEM] The program stops and says there is no base in that number.
> Use a base from 2 to 36, such as 10 or 16.

> [!PROBLEM] Random draws the same numbers every time the program runs.
> Call Random.Seed(Time.Tick) once, when the program starts.

> [!PROBLEM] Random.Next always gives 0.
> Give a bound of 2 or more. A bound of 6 gives numbers from 0 to 5.

> [!PROBLEM] The compiler says it cannot convert 'double' to 'int'.
> Floor, Round, Sqrt and Pow give a double. Write (int) before the call, or keep the result in a double.

> [!SEE] jsc:sigma_types_variables, jsc:sigma_runtime_stops
