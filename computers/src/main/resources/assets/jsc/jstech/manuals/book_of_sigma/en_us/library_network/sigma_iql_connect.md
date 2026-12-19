---
section: library_network
order: 446
---
# Iql.Connect: a database from a program

Iql.Connect opens a connection to a database of the network's engine, as a program connects to a database server with a connection string. Every statement you run on it runs in that database, and you give a statement its values apart from its words.

```sgs Shop.sgs
using System.*;
using System.Collections.*;
using System.Network.*;
namespace Corpus;
class Shop {
    static void Main() {
        IqlConnection shop = Iql.Connect("Server=mainframe;Database=shop;User=clerk");
        Map<string, object> values = new Map<string, object>();
        values.Put("@item", "diamond");
        values.Put("@min", 64);
        List<Map<string, object>> rows = shop.Query("QUERY item, price FROM prices WHERE item = @item", values);
        IqlResult done = shop.Exec("restock", values);
        Console.PrintLine("" + rows.Count + done.Ok + shop.Database);
    }
}
```

1. Call Iql.Connect with a connection string: keys and values separated by semicolons.
2. Run statements on the connection with Run, Query and Exec, as you do with Iql.
3. Give values in a map, each key a parameter's name with its at sign; the statement names the parameter where the value goes.

{{table}} shows the keys a connection string takes.

Table: Keys of a connection string

| Key | Also written | What it says |
| --- | --- | --- |
| `Server` | `Data Source`, `Host` | The network's Mainframe, by its name or its address, with :port or ,port after it. |
| `Port` | | The port, a number from 1 to 65535. |
| `Database` | `Initial Catalog` | The database the statements run in; master when it is left out. |
| `User` | `User Id`, `UID` | Who the connection runs for, as the engine's log names it. |

A connection reaches the engine of the network your computer is on: a Server that names another network's Mainframe is refused, and so is a Database that does not exist.

{{table}} shows the members of a connection.

Table: Members of IqlConnection

| Member | What it does |
| --- | --- |
| `IqlConnection.Server`, `IqlConnection.Database`, `IqlConnection.User` | What the connection string named. |
| `IqlConnection.Run(statement)`, `IqlConnection.Run(statement, values)` | Runs a statement in the database and gives an IqlResult. |
| `IqlConnection.Query(statement)`, `IqlConnection.Query(statement, values)` | Runs a QUERY and gives its rows, a map for each, by the table's own columns. |
| `IqlConnection.Exec(name)`, `IqlConnection.Exec(name, values)` | Runs the procedure of that name, each value given by its parameter's name. |

A value goes in as a value, never as words of the statement: a text holding a quote stays one text, so no value can change what a statement does.

> [!PROBLEM] Iql.Connect stops the program, saying the server is not this network's Mainframe.
> Write the name or address of the Mainframe of the network your computer is on.

> [!PROBLEM] Iql.Connect stops the program, saying it cannot read a piece of the string.
> Write each piece as Key=value, separated by semicolons.

> [!SEE] jsc:iql_library, jsc:databases_procedures
