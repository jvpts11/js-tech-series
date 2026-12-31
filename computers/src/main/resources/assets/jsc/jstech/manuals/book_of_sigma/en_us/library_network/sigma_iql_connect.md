---
section: library_network
order: 446
---
# Iql.Connect: a database from a program

A database is a set of tables of your own, which the network's engine keeps beside the items it holds: prices, orders, the players of your shop ([](jsc:databases_tables)). Iql.Connect opens a connection to one of them, as a program connects to a database server with a connection string. Every statement you run on the connection runs in that database, and you give a statement its values apart from its words.

It came in version 3, and only Sigma# has it. You need a network whose Mainframe runs an engine that keeps databases, and the database must be there already ([](jsc:databases_master)).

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

This program opens the database shop, reads the price of a diamond from its table prices, and runs its procedure restock with two values.

1. Call Iql.Connect with a connection string: keys and values separated by semicolons.
2. Run statements on the connection with Run, Query and Exec, as you do with Iql ([](jsc:iql_library)).
3. Give values in a map, each key a parameter's name, with or without its at sign; the statement names the parameter where the value goes.

{{table}} shows the keys a connection string takes.

Table: Keys of a connection string

| Key | Also written | What it says |
| --- | --- | --- |
| `Server` | `Data Source`, `Host` | The network's Mainframe: the word mainframe, its host name or its address, with :port or ,port after it. This key is the only one you must write. |
| `Port` | | The port, a number from 1 to 65535. |
| `Database` | `Initial Catalog` | The database the statements run in; master when it is left out. |
| `User` | `User Id`, `UID` | A name for whoever connects, which the connection keeps. |

`Server=mainframe` means the Mainframe of the network the program runs on, whatever its host name is, so one program works on every network. If a computer of your network truly has the host name mainframe, the word means that computer.

Keys go in any case and any order. The network has one engine, so the port and the user change nothing: they are there so that a connection string reads as a real one does.

A connection reaches the engine of the network your computer is on: a Server that names another network's Mainframe is refused, and so is a Database that does not exist.

{{table}} shows the members of a connection.

Table: Members of IqlConnection

| Member | What it does |
| --- | --- |
| `IqlConnection.Server`, `IqlConnection.Database`, `IqlConnection.User` | What the connection string named. |
| `IqlConnection.Run(statement)`, `IqlConnection.Run(statement, values)` | Runs a statement in the database and gives an IqlResult. |
| `IqlConnection.Query(statement)`, `IqlConnection.Query(statement, values)` | Runs a QUERY and gives its rows, a map for each, by the table's own columns. A refused statement stops the program. |
| `IqlConnection.Exec(name)`, `IqlConnection.Exec(name, values)` | Runs the procedure of that name, each value given by its parameter's name. |

A value goes in as a value, never as words of the statement: a text holding a quote stays one text, so no value can change what a statement does. So never build a statement by joining to it something a player typed: give it as a value.

A connection has nothing to close: it costs nothing while you hold it. Opening one costs 10 instructions, and each statement costs 100 and one more for each row. What a prompt uses is not changed by it.

## If something goes wrong

> [!PROBLEM] Iql.Connect stops the program, saying the server is not this network's Mainframe.
> Write Server=mainframe, or the host name the message gives, which is the Mainframe of the network your computer is on. Network.Computers lists it too, with the type Mainframe ([](jsc:remote_computers)).

> [!PROBLEM] Iql.Connect stops the program, saying it cannot read a piece of the string.
> Write each piece as Key=value, separated by semicolons.

> [!PROBLEM] Iql.Connect stops the program, saying the database does not exist.
> Check its name, or create it first at an IQL prompt ([](jsc:databases_master)).

> [!PROBLEM] A statement is refused because a parameter has no value.
> Put every parameter the statement names in the map, each key written exactly as the parameter is.

> [!SEE] jsc:iql_library, jsc:databases_procedures, jsc:databases_tables
