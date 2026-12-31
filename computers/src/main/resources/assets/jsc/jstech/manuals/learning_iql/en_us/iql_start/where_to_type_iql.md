---
section: iql_start
order: 363
---
# Where you type IQL

You can type IQL in five places. Each one needs the network to be ready first, and each one reads its statements a little differently. The list below names the five places, and the parts after it show how to use each. If you are new to IQL, start with the first one, the iql command: it is already on every computer of the network.

> [!DEFINE] script
> A file of IQL statements that the network runs one after another.

Table: The five places

| Place | How you reach it | What it is for |
| --- | --- | --- |
| The iql command | Type iql at the prompt, then a statement | A statement, or a few on one line |
| IQL Server Management Studio (ISMS) | Open the program | Writing and running whole scripts |
| `run` | Type run and a file name at the prompt | Running a file of statements |
| The Iql class of Sigma | Write a Sigma program that calls it | Programs that ask the network |
| Automation Manager | Open the program and fill in its form | Work the network repeats for you |

All five send what you write to the engine on the Mainframe, so an engine has to be running there ([](jsc:iql_engines_overview)). Any engine will do, except for the ISMS, which works only with the Midsoft IQL Server. You start and stop engines in the Services tab of the Network Manager ([](jsc:engine_services)). The Midsoft IQL Server also has a command, iqlengine, which only the Mainframe itself has: iqlengine status says how it stands.

## The iql command at the prompt

Type iql, a space, then one statement, and press [[Enter]]. The command also answers to the names operation, op and sql, so op SELECT 64 iron_ingot does the same. You can put the whole statement in quotes too, after -Q, -e or -c if you are used to writing one of them: iql -Q "SELECT 64 iron_ingot" is the same line. A line holds at most 256 characters at a prompt that fills the screen, and 511 characters in a prompt window of a desktop.

Only a computer on a network has the command. On any other, the prompt answers that it does not know the word iql.

You can put several statements on the line, with a semicolon between them, and each one is answered in turn.

A read answers with rows, 64 of them unless your statement has a LIMIT of its own. A write answers with one line, such as "SELECT queued: 64 Iron Ingot -> local storage". The item is named as the game shows it, such as Iron Ingot, not by its id.

> [!DEFINE] local storage
> This computer's own storage, where the items you take out of the network go.

## IQL Server Management Studio (ISMS)

The IQL Server Management Studio (ISMS) is the program for writing scripts. A script is several statements in one file, with room to edit them. ISMS opens and saves files that end in .iql. It is made by Midsoft and comes on a DVD: look in the chests of abandoned buildings of the Standard era ([](jsc:abandoned_buildings)), or buy it from a Programmer ([](jsc:computer_villagers)). It needs a system with windows, and the Midsoft IQL Server in its version 2000 or newer on the Mainframe ([](jsc:studio_overview)).

In ISMS, each statement ends with a semicolon. A comment starts with two dashes and runs to the end of the line. Press the keys below to run what you wrote.

Table: The keys of ISMS

| Key | The command, as the menu writes it |
| --- | --- |
| `F5` | Execute |
| `Ctrl+E` | Execute Selection |
| `Alt+Break` | Cancel Executing Query |
| `F1` | IQL Reference |

A script can ask for values first. Its parameters are written in angle brackets with a type and a default, and the dialog "Specify Values for Template Parameters" lists each one as name (type).

The other engines have programs of their own that take statements: the Nextgre Planner Studio ([](jsc:nextgre_planner_studio)), the Prophet Reactive Console ([](jsc:prophet_console)) and Prophet IQL Developer ([](jsc:prophet_developer)).

## run, for a file

The run command runs a file of IQL from the computer's own disk. MC-DOS, Frames, Linux, UNIX and MC-NET all have it ([](jsc:mc_net)). Type run, a space and the file's name. The computer needs a disk, and run takes only files that end in .iql.

run takes every statement the prompt takes, reads and tables included, and prints the answer of each. A file the ISMS saved runs as it is: a semicolon ends a statement, which may be spread over as many lines as you like. In a file with no semicolons, each line is a statement of its own. Comments and empty lines are skipped.

run checks the whole file before anything runs, so a mistake anywhere in it moves nothing. If a statement is refused later, as the file runs, the file stops there, and the statements before it have already run. Unlike the ISMS, run does not ask for the values of a script's parameters.

## The Iql class in Sigma

Sigma#, one of the programming languages of the computers, can ask the network too. {{table}} shows the members of its class Iql, in the namespace System.Network.

Table: The members of the Iql class

| Member | What it gives back |
| --- | --- |
| `Run` | An IqlResult, with Ok, Message and Rows |
| `Query` | The rows of a read |
| `Exec` | An IqlResult, from a procedure. It also takes a list of strings, the values of its parameters. |
| `RunFile` | An IqlResult, from a file |
| `Connect` | A connection to one of the network's databases ([](jsc:sigma_iql_connect)) |

The exact way to call it is in [Iql](jsc:iql_library), in the Book of Sigma.

## Automation Manager

The Automation Manager ([](jsc:automation_manager)) does not take typed IQL. Its form makes work that repeats, called jobs, in five types: Restock below, Batch Craft, Move, IQL and Forecast. For the IQL type, you pick a .iql file from the Mainframe's system disk, and you set how often it runs in the field Every (30s). Jobs also need the Automation Engine installed on the Mainframe ([](jsc:automation_engine)). You can write a job in IQL instead, at any of the other places ([](jsc:iql_jobs)).

## If something goes wrong

> [!PROBLEM] You type iql alone, and the reply shows a usage line with an example.
> Type a statement after iql.

> [!PROBLEM] The prompt does not know the word iql.
> The computer is on no network. Join it with a data cable ([](jsc:data_cables)).

> [!PROBLEM] The prompt does not know the word iqlengine.
> Only the Mainframe has that command, and only with the Midsoft IQL Server installed. Go to the Mainframe, or use the Services tab of the Network Manager ([](jsc:engine_services)).

> [!PROBLEM] run says "only .iql files can be run".
> Rename the file so that it ends in .iql, or write the statements in a new .iql file.

> [!PROBLEM] run says "syntax error in", followed by a statement.
> The whole file is checked first, so nothing ran. Fix the statement that the message names, then run the file again. If the statement is right and spread over several lines, put a semicolon at its end.

> [!PROBLEM] ISMS says "No compatible Midsoft IQL Server was found on this network."
> Make sure the Mainframe is on, and that the Midsoft IQL Server is installed and running ([](jsc:engine_services)).

> [!PROBLEM] ISMS says the Midsoft IQL Server is not installed.
> Install it from the Network Manager, in its Network Services, as the message says ([](jsc:network_manager)).

> [!PROBLEM] A statement answers "Network Operations Service unavailable".
> No engine is running on the Mainframe. Start one in the Services tab of the Network Manager ([](jsc:engine_services)).

> [!PROBLEM] The Automation Manager says "No engine - install the Automation Engine on the Mainframe".
> Install the Automation Engine on the Mainframe, then try again.

> [!PROBLEM] The reply says "jobs are kept by the Automation Engine".
> Install the Automation Engine on the Mainframe first.

> [!SEE] jsc:isms_studio, jsc:automation_manager, jsc:iql_engines_overview
