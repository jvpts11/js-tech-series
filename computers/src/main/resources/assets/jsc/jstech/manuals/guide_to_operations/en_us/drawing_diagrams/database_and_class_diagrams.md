---
section: drawing_diagrams
order: 704
---
# Diagrams of databases and programs

Two kinds of diagram in Visual Paradox ([](jsc:visual_paradox)) are for people who write: one draws the tables of a database, the other the classes of a program in Sigma#. Both read what you have, and write back only what you changed.

> [!DEFINE] Link
> A line between two tables that says whose rows go with whose ([](jsc:databases_tables)).

> [!DEFINE] Class
> The description of a kind of object in a program: what it keeps and what it can do.

## A database

```drawing jsc:desktop 97 A shop's database. One table is new, one has a column the server lacks, and goods holds real items.
{"system":"jsc:frames_11","windows":[{"program":"jsc:visual_paradox","x":4,"y":3,"w":504,"h":311,"example":"shop,pick.4,column.2"}]}
```

1. On the first page, press Database, then Read server to draw one you have. To start a new one, press Table.
2. Pick a table to name it and add its columns. Press a column to change it in the panel.
3. Press Link, then the table with many rows, then the one it takes its values from. A line you only want to see goes between any two.
4. Press Send to server. The window shows what changes, and the IQL that does it.
5. Press Send.

A green mark on a table says the server does not have it yet, and an orange one that it lacks a column. Sending makes what is missing. It never drops a table or changes a column that is there, so no row is lost. A link you draw between two columns the server already has is sent too; the server refuses it while a row holds a value the other table lacks, and says which. Copy the database first keeps a copy under the same name with _before at its end.

Item table draws a table that holds the network's real items ([](jsc:databases_items)). View draws a question whose answer is read like a table.

It works with any of the IQL engines, on a network that runs one ([](jsc:engine_services)).

## A program

```drawing jsc:desktop 97 The classes of a program that looks after a greenhouse, and the source of the one picked.
{"system":"jsc:frames_11","windows":[{"program":"jsc:visual_paradox","x":4,"y":3,"w":504,"h":311,"example":"greenhouse,files,pick.2"}]}
```

1. On the first page, press Classes, then Read project, and pick the project's folder.
2. Pick a class. Code shows its source, and Members its fields and methods in lines you can change.
3. Press Class, Interface or Enum to draw a new one.
4. Press Link to say that one extends another, or that it has one or many of it.
5. Press Write project.

{{table}} shows what the signs mean.

Table: The signs of a diagram of classes

| Sign | Meaning |
| --- | --- |
| A green plus | Everybody can use that member. |
| An orange hash | Only the class and those that extend it can. |
| A red minus | Only the class itself can. |
| A line that ends in a triangle | It extends the one at the triangle. A dashed one does what an interface says. |
| A line that begins in a diamond | The class at the diamond has the other. 0..* means any number of them. |

What you wrote inside a method stays as it is. In the source, those lines are on a green ground. A method you add in the diagram is written empty, for you to fill in Virtual Studio ([](jsc:virtual_studio)).

## If something goes wrong

> [!PROBLEM] Read server says no server was found.
> The network's Mainframe runs no IQL engine, or no database has a table yet ([](jsc:engine_services)).

> [!PROBLEM] A table is marked in red.
> It has a column of another kind than the server's. The program does not change it for you. Change it with ALTER TABLE, or draw it as it is there.

> [!PROBLEM] The folder has no source of Sigma#.
> Pick the folder that has the .sgs files, not the one above it.

> [!SEE] jsc:visual_paradox, jsc:databases_tables, jsc:virtual_studio
