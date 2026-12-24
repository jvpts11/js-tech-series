---
section: library_network
order: 446
---
# Iql: the network's language from a program

IQL is the network's query language. One IQL statement asks for something, or changes what the network holds and does. The language itself is in [](jsc:iql), and the book Learning IQL teaches it from zero in [](jsc:what_iql_is).

Iql lets a program send those statements itself, instead of you typing them at a prompt. That makes your program able to do anything the network can do, even what the rest of this library has no call for. It is in System.Network, only Sigma# has it, and every call needs a network with a Mainframe.

```sgs Big.sgs
using System.*;
using System.IO.*;
using System.Collections.*;
using System.Network.*;

namespace Garage;

class Big
{
    static void Main()
    {
        foreach (Map<string, object> row in Iql.Query("QUERY items WHERE qty > 1000"))
        {
            Console.PrintLine(row.Get("name") + ": " + row.Get("quantity"));
        }
        IqlResult asked = Iql.Run("SELECT 64 iron_ingot");
        Console.PrintLine(asked.Message);
    }
}
```

This program prints every item the network holds more than 1,000 of, and then asks for 64 iron ingots and prints the network's answer.

{{table}} shows the members of Iql.

Table: Iql members

| Member | What it does |
| --- | --- |
| `Iql.Run(statement)` | Runs one statement and gives an IqlResult. A refused statement does not stop the program. |
| `Iql.Query(statement)` | Runs a statement and gives its rows as a list of maps. A refused statement stops the program. |
| `Iql.Exec(procedure)` | Runs the procedure of that name and gives an IqlResult. |
| `Iql.Exec(procedure, values)` | The same, with a list of text that holds the value of its parameter. |
| `Iql.RunFile(path)` | Runs each statement in the file and gives an IqlResult. |
| `Iql.Connect(text)` | Opens a connection to one of the network's databases ([](jsc:sigma_iql_connect)). Added in version 3. |

Exec puts EXEC in front of what you give it, so the values can be written there too, as at a prompt: Iql.Exec("restock 64, 'diamond'"). Write them that way when the procedure takes more than one. What a procedure is, and how you save one, is in [](jsc:iql_procedures).

RunFile reads a file as the studio saves it: a semicolon ends a statement, and in a file with none, each line is a statement. It checks the whole file before any of it runs, and stops at the first statement that is refused. What it gives is the answer of the last one it ran. When the file cannot be read, the program stops with the file's message.

Each statement costs 100 instructions, and one more for each row it brings back. A read brings back 4,096 rows at most.

A plain statement needs only the Mainframe. Views and procedures are kept by an engine, so they need one installed on it ([](jsc:iql_engines_overview)), and jobs need the Automation Engine there ([](jsc:iql_jobs)).

## What the results hold

Table: Records of Iql

| Record | Fields | What each field holds |
| --- | --- | --- |
| `IqlResult` | `IqlResult.Ok, IqlResult.Message, IqlResult.Rows` | Ok: yes when the network took the statement. Message: the network's answer, in English. Rows: the result lines. |

Each row is a map, and Get reads a value from it by its key. The short form QUERY items, and any other table named alone, gives rows with three keys: name, quantity and detail. The name is the item or thing the row is about, quantity is its count, and detail says more about it.

A query written out in full, such as QUERY item, qty FROM items, gives rows whose keys are the columns it names, and each value is a text. Turn one into a number with Convert, as Convert.ToLong("" + row.Get("qty")).

> [!DEFINE] Row
> One line of a result, given as a map: a value for each of its keys.

## If something goes wrong

> [!PROBLEM] The program stops and says this computer is not on a network with a Mainframe.
> Build a network with a Mainframe, and check Mainframe.Online before you call Iql.

> [!PROBLEM] Query stops the program with the network's own message.
> The statement was refused, and the message says why. Use Run instead when you would rather go on: it gives Ok false and the message.

> [!PROBLEM] Ok is false, and the message says the statement was refused.
> Read the message. It is the network's answer, and the verbs are explained in [](jsc:iql). Try the same statement at an IQL prompt to see it fail there.

> [!PROBLEM] The message says that the network's engine keeps no views or procedures.
> The engine the Mainframe runs is one that keeps none, or it runs none. Install one that does ([](jsc:iql_engines_overview)).

> [!PROBLEM] RunFile stops the program with the file's message.
> Check the path with File.Exists before you call RunFile.

> [!SEE] jsc:iql, jsc:what_iql_is, jsc:sigma_iql_connect
