---
section: iql_limits_and_errors
order: 392
---
# Error messages and their fixes

A refusal is an error message that stops a statement before it runs, so nothing has moved when you read one. You read it from the start: the first words say what went wrong, and the words in angle brackets show where your own text goes. Most start with "syntax:", which means the engine could not read the statement; the reason comes after it.

1. Read what comes after "syntax:", or the whole line when that word is not there.
2. Find it in the tables below, which stand in the order of a statement: its form, its missing parts, what the network answers, then the statements of one kind each.
3. Read the fix beside it, change that part, and type the statement again.

In the studio, a refusal also underlines the word where the engine stopped reading ([](jsc:studio_queries)).

## The form of a statement

These refusals speak of how a statement is written.

Table: Refusals of the form

| The message | What it means, and the fix |
| --- | --- |
| `empty statement` | The line holds nothing. Type a statement. |
| `unknown verb: <word>` | The first word is not a verb. Check its spelling against the verbs in this book. |
| `unexpected token: <text>` | A word or sign stands where the statement does not take it. Remove it, or use a verb that takes it. |
| `<WORD> is said twice` | A clause is there two times, such as two WHERE. Join the conditions with AND, or remove one. |
| `percentage quantities are not supported yet: <quantity>` | Type a whole number, or ALL. |
| `LIMIT takes a row count, not a percentage: <quantity>` | Type a whole number of rows after LIMIT. |
| `unknown priority level: <word> (expected LOW, MEDIUM_LOW, MEDIUM, MEDIUM_HIGH or HIGH)` | Type one of the five levels. |
| `DELETE exports out of the network and needs a TO destination` | Add TO and the name of a bus. |
| `MOVE is internal and needs both FROM and TO` | Add FROM and TO. |
| `<VERB> has no TO destination` | Remove TO. SELECT, INSERT, DROP and UPDATE take none. |
| `Only INSERT takes FROM INVENTORY: what you carry goes into the network` | Use INSERT to put in what you carry. |
| `Only MOVE takes TO INVENTORY: what this computer holds comes to you` | SELECT the items to the computer first, then MOVE them TO INVENTORY. |
| `MOVE ... TO INVENTORY takes from this computer, with no FROM: a SELECT brings things here first` | Remove FROM, and bring the items with a SELECT before. |
| `<WORD> is not valid on a read` | A QUERY refuses FROM, TO, IF and PRIORITY. Put the server into WHERE instead, or write the query in full, as QUERY * FROM items. |
| `UPDATE needs SET and what the card is to do, after the item` | Add SET, then the action word. |
| `unknown action: <word> (expected SMELT, ENCHANT, REPAIR, COMBINE or NAME)` | Use one of the five action words. |
| `an offer is 1, 2 or 3, not <n>` | Type 1, 2 or 3. |
| `a name is at most 50 characters long` | Shorten the new name of the anvil to 50 characters or fewer. |
| `<ACTION> takes no WITH` | Only REPAIR and COMBINE take WITH, so remove it. |
| `COMBINE needs WITH and the item it adds` | Add WITH and the second item. |
| `a condition nests at most 64 NOTs and brackets deep` | Remove some NOT or brackets. |
| `a condition compares at most 256 things` | Shorten the condition. |
| `unknown operator: <text>` | Use one of the operators of WHERE ([](jsc:query_and_select)). |

A statement that is missing a part is refused with one of these messages. When something else stands in its place, the message ends with "got:" and what you typed.

Table: Missing parts: expected

| The message | What it means, and the fix |
| --- | --- |
| `expected a verb` | Type a verb at the start, such as QUERY. |
| `expected an item` | Type the item's id after the verb, or its name in quotes. |
| `expected an object to query` | Type the table after QUERY, such as items. |
| `expected a quantity, got: -5` | A quantity is a whole number of 1 or more. For all of an item, type ALL. |
| `expected a location after FROM` | Type the server's or the bus's name, in quotes when it has spaces. |
| `expected a location after TO` | Type the bus's or the server's name, in quotes when it has spaces. |
| `expected BY` | Type BY after ORDER. |
| `expected a sort field after ORDER BY` | Type a field name after ORDER BY. |
| `expected a level after PRIORITY (LOW, MEDIUM_LOW, MEDIUM, MEDIUM_HIGH, HIGH)` | Type one of the five levels after PRIORITY. |
| `expected a row count after LIMIT` | Type a whole number of 1 or more after LIMIT. |
| `expected a field name` | Type a field name, such as qty. |
| `expected a comparison operator` | Type an operator, such as = or >. |
| `expected a value` | Type a value after the operator. |
| `expected an action after SET (SMELT, ENCHANT, REPAIR, COMBINE, NAME)` | Type one action word after SET. |
| `expected an offer after OFFER (1, 2 or 3)` | Type 1, 2 or 3. |
| `expected a name in quotes after NAME` | Put the new name in quotes. |
| `expected a pattern's name in quotes after PATTERN` | Put the pattern's name in quotes. |
| `expected the name of a backup job` | Type the job's name after BACKUP. |
| `expected an Operation's id, as QUERY operations shows it, or *` | Type the id after CANCEL, PAUSE, RESUME or RETRY. |
| `expected a network's name` | Type the other network's name after NETWORK, in quotes. |
| `expected a lock's name` | Type the hold's name after AS or USING LOCK. |
| `expected a time, as 30s, 10m or 2h` | Type a duration. |
| `expected the pattern's name` | Type the pattern's name. |
| `expected one of the pattern's inputs` | Type one of the pattern's inputs. |
| `expected the router's name` | Type the router's name. |
| `expected a list of items` | Type at least one item or tag. |
| `expected a count` | Type a whole number. |

## The network's answers

These come from the network itself: the statement reads well, and something it names or needs is not there.

Table: Refusals from the network

| The message | What it means, and the fix |
| --- | --- |
| `Network Operations Service unavailable` | No engine runs on the Mainframe. Start one ([](jsc:engine_services)). |
| `the network has no running Mainframe` | A Mainframe must run on the network ([](jsc:mainframes)). |
| `No table is named <name>` | The word after QUERY is no table and no view. Use one of the tables ([](jsc:query_and_select)). |
| `More than one table is named <name>: write its id, one of <ids>` | Two other mods have a table of that name. Write one of the ids the message lists. |
| `unknown item: <name>` | The name is not an item, or the WHERE kept no row for it. Check the spelling and the WHERE. A semicolon at the end of a line of the prompt is read as part of the name: remove it. |
| `several things go by the name <name>: write the id of the one you mean, one of <ids>` | Write one of the ids the message lists. |
| `nothing to select` | The network holds nothing, or the WHERE kept no item. |
| `no server named '<server>'` | The server does not exist. Check its name. |
| `no server or bus named '<name>'` | Neither a server nor a bus has that name. |
| `no bus named '<bus>'` | No bus has that name on the network. |
| `the bus '<bus>' touches no inventory` | The bus has no chest or machine beside it. |
| `only the player typing at a prompt has an inventory to take from or hand to; a script or a job has none` | Type the statement at a prompt, not in the studio, a file or a job. |
| `this computer holds no <item>` | An INSERT or a MOVE TO INVENTORY takes from this computer's own storage, which has none of it. |
| `the network holds no <item>` | No copy of the item is on the network. |
| `no pattern crafts <item>` | No recipe on the network makes the item. |
| `this computer has no <card name>` | Put that card into this Personal Computer. |
| `only a Personal Computer's own cards change items for the network` | Run the statement on a Personal Computer. |
| `somebody has to ask for it: the card works it for them, as they would at the block` | Run the statement from a player's terminal. |
| `the <item> does not smelt` | Pick an item that smelts. |
| `the <item> takes no enchantment` | Pick an item that takes an enchantment. |
| `the <item> is not worn` | REPAIR needs a damaged copy. |
| `the network holds nothing that mends the <item>` | Put a material on the network, or name one after WITH. |
| `maintenance runs on the Mainframe only` | Type the command at the Mainframe itself. |
| `the network's engine keeps no views or procedures` | Use an engine that keeps them, such as the [Midsoft IQL Server](jsc:midsoft_iql_server). |
| `jobs are kept by the Automation Engine; install it on the Mainframe first` | Install the Automation Engine on the Mainframe. |
| `the destination server is unavailable` | The destination cannot take items now. |
| `could not start the SELECT` | The network did not start the work. Try again, and look at its log if it goes on ([](jsc:cancelling_and_the_log)). MOVE and UPDATE say the same of themselves. |
| `nothing to lock: the network holds no free <item>` | Wait for free stock, then lock it. |
| `<item> is already locked` | The hold is already in place. |
| `<item> is not locked` | There was no hold to release. |
| `no lock called <name> holds anything on this network` | The name after USING LOCK is wrong, or that hold is over. QUERY locks lists them. |
| `no operation in flight matches; QUERY operations lists them` | A CANCEL found nothing to stop. The Operation may have ended. |

## Holds, other networks and composed Operations

{{table}} lists what some clauses say when they stand on a verb that does not take them ([](jsc:clauses_priority_if_with), [](jsc:send_receive), [](jsc:composed_operations)).

Table: Refusals of clauses and of steps

| The message | What it means, and the fix |
| --- | --- |
| `<WORD> is said of a LOCK only` | AS, FOR and IN MEMORY belong to LOCK. Remove the word. |
| `<WORD> is said of a request that takes items only` | WAIT, NOWAIT and SKIP LOCKED need a verb that takes items. CRAFT and RECEIVE take no SKIP LOCKED. |
| `USING LOCK is said of a request that takes items only` | The same, for USING LOCK. |
| `ON a machine and FOR NETWORK are said of a LOCK IN MEMORY only` | Add IN MEMORY, or remove them. |
| `ON names another network as ON NETWORK '<name>'; a machine after ON is said of a LOCK IN MEMORY only` | Write NETWORK before the name. |
| `<VERB> reaches no network beyond its own` | Only SEND, RECEIVE, CRAFT ... ON, QUERY ... ON and COUNT ... ON name another network. |
| `SEND needs where to: TO NETWORK 'name', or TO AE2, RS or CREATE` | Add TO and the network. |
| `RECEIVE needs where from: FROM NETWORK 'name', FROM ANY NETWORK, or FROM AE2, RS or CREATE` | Add FROM and the network. |
| `another mod's network takes SEND, RECEIVE and QUERY only` | Move the items with SEND or RECEIVE instead. |
| `ADDRESS is said of a SEND TO CREATE only, whose packages carry one on their way out` | Remove ADDRESS. |
| `a network beyond this one is read as its items, QUERY items ON ..., and a federated one as its computers too, QUERY hosts ON NETWORK 'name'` | Of another network you can read its items, and of a federated one its computers. |
| `a composed Operation takes at most 8 steps` | Split it into two. |
| `the verbs in front go LOCK, FETCH, CRAFT, each once, and CRAFT is not in front of a CRAFT` | Put them in that order. |
| `FETCH brings what the request after it lacks, so it goes in front of one: FETCH CRAFT 64 torch` | Write the request after FETCH, or use RECEIVE to bring items by themselves. |
| `<VERB> is not a step: ...` | The message lists the verbs a step may be. |
| `<word> is no kind of disk: hdd, ssd or nvme` | Type one of the three after TIER. |

## Settings of buses, interfaces and redstone

Each of these statements has its own page: [SET BUS](jsc:set_bus), [SET INTERFACE](jsc:set_interface) and [SET REDSTONE](jsc:set_redstone).

Table: Refusals of the settings

| The message | What it means, and the fix |
| --- | --- |
| `SET BUS needs the bus's name, in quotes when it has spaces` | Type the bus's name after BUS. |
| `SET BUS needs a setting: ON, OFF, MODE, FILTER, MATCH, KEEP, MAX, PRIORITY, WHEN, AFTER BUS or ACCESS` | Add one setting word after the name. |
| `a bus has no setting <word>` | Use a setting from the table of SET BUS. |
| `the bus <name> cannot be set so: its era or its kind has no such setting` | Use a bus of a newer era, or set it another way. |
| `not an hour of the day: <text>` | Type a whole hour from 0 to 23. |
| `SET INTERFACE needs the interface's name, in quotes when it has spaces` | Type the interface's name after INTERFACE. |
| `SET ROUTER needs the router's name, in quotes when it has spaces` | Type the router's name after ROUTER. |
| `SET INTERFACE needs a setting: EXCLUSIVE, MAX JOBS or ROUTE` | Add one of those three settings after the name. |
| `an interface has no setting <word>` | Use EXCLUSIVE, MAX JOBS or ROUTE. |
| `RENAME needs TO and the new name` | Write TO and the new name after the old name. |
| `SET REDSTONE needs the interface's name, in quotes when it has spaces` | Type the interface's name after REDSTONE. |
| `SET REDSTONE needs IN, or OUT and a strength from 0 to 15` | Add IN, or OUT followed by a number. |
| `not a redstone strength, which runs from 0 to 15: <text>` | Type a whole number from 0 to 15. |

## Saved statements, durations and files

A view, a procedure or a job can be refused when you save it or when you run it, and a file when run reads it.

Table: Messages of saved statements, durations and files

| The message | What it means, and the fix |
| --- | --- |
| `CREATE makes a DATABASE, a TABLE, a VIEW, ...` | The word after CREATE is none of those the message lists. A model is made in the Neural Manager, or trained. |
| `CREATE <TYPE> needs a name and an AS body` | Type a name, then AS and the body, in that order. TYPE is VIEW, PROCEDURE or JOB. |
| `expected AS after the <TYPE> name` | Type AS after the name. |
| `CREATE <TYPE> needs a body after AS` | Type the body after AS. |
| `a name is at most 64 characters long` | Shorten the name. |
| `CREATE JOB needs a trigger: EVERY <duration> or WHEN <condition>` | Add EVERY and a duration, or WHEN and a condition. |
| `CREATE JOB needs a body before its trigger` | Put the statement before EVERY or WHEN. |
| `CREATE JOB trigger needs a value` | Type the duration or the condition after the trigger word. |
| `DROP <TYPE> needs a name` | Type the name after the kind. |
| `EXEC needs a procedure name` | Type the name after EXEC. |
| `cannot read the parameter <text>: write @name and its type, as @min INT` | Declare each parameter with an at sign, a name and a type. |
| `the parameter <name> is declared twice` | Give each parameter its own name. |
| `the procedure needs a value for <name>` | Give the value after EXEC. |
| `the procedure has no parameter <name>` | Check the name after the at sign. |
| `the procedure takes <n> values, not more` | Give fewer values. |
| `<text> is not a value of type <TYPE> for <name>` | Give a value the type takes, such as a whole number for INT. |
| `WAIT needs how long, as WAIT 30 (seconds), WAIT 100t (ticks) or WAIT 5m` | Type the time after WAIT. |
| `WAIT pauses a procedure, a trigger or a job: here it has nothing to pause` | Put the WAIT inside a procedure. |
| `too many procedures are waiting on this Mainframe already` | 256 procedures wait there. Let some end first. |
| `empty duration` | Type a duration, such as 30s. |
| `not a duration: <text>` | Type a whole number, with t, s, m or h after it. A decimal such as 1.5s is refused. |
| `unknown duration unit '<unit>' in: <text>` | Use t, s, m or h as the unit, or none for seconds. |
| `duration must be >= 0: <text>` | Type a duration of 0 or more. |
| `no view named <name>` | No view has that name. |
| `no procedure named <name>` | No procedure has that name. |
| `no job named <name>` | No job has that name. |
| `procedure <name> stopped at statement <n>: <error>` | Fix the statement that failed, then run EXEC again. |
| `IQL recursion too deep (a procedure, a view or a trigger running itself?)` | A saved statement runs itself. Remove the loop. |
| `IQL stopped after 4096 statements for one request (procedures running others too many times?)` | Give the procedures fewer statements to run. |
| `the IF did not hold, so the <VERB> was not run` | Not a failure: the IF was false. Check the value of the field it compares. |
| `<file>: syntax error in '<statement>': <reason>` | A statement of the file cannot be read. Nothing runs until it is fixed. |
| `<file>: only .iql files can be run (got .<ext>)` | Only a file that ends in .iql runs. Rename the file. |
| `<file>: nothing to run` | The file holds no statement. |

The run command reads a file as the ISMS does: a semicolon ends a statement, and in a file with none, each line is a statement. Blank lines and what follows two dashes are left out. The file stops at the first statement that fails, and the statements above it have already run. The whole file is read first, so a syntax error anywhere in it means nothing runs.

## Queries written in full

A query with FROM, such as QUERY item, price FROM prices, is read by rules of its own ([](jsc:databases_tables)). {{table}} lists what they refuse.

Table: Refusals of a query in full

| The message | What it means, and the fix |
| --- | --- |
| `expected <what>, found <text>` | The query stops making sense at that text. Look just before it: a comma or a word is missing, or a bracket is left open. |
| `a quoted text is left open` | Close the quote. |
| `there is no table <name>` | No table and no view of that name is in the database you use. |
| `the view <name> runs a statement that reads no rows, so it cannot stand after FROM` | Read the view of a QUERY there. A view that crafts or moves gives no table. |
| `there is no column <name>` | Check the column's name. A text needs quotes, or it is read as a column. |
| `column <name> is in more than one table: name it with its table, as t.<name>` | Write the table's name, or the letter you gave it, before the column. |
| `there is no function <name>` | Use one of the functions of a QUERY. |
| `<FUNCTION> sums a group: it goes in the columns or in HAVING, not in WHERE` | Move that condition from WHERE to HAVING. |
| `TOP is the Midsoft IQL Server's; this engine limits with LIMIT` | Write LIMIT and the number at the end. |
| `FETCH FIRST is the Prophet Database's; this engine limits with LIMIT` | Write LIMIT and the number at the end. |
| `a subquery used as a value gave more than one row` | Give the subquery a LIMIT 1, or use IN. |
| `a division by zero` | A row has nought where you divide. Leave it out with WHERE. |
| `the query reads more than <n> rows: narrow it with WHERE` | The tables you join make too many rows. Narrow them, or join on a column that tells the rows apart. |
| `the query compares too much, stopped after <n> steps: narrow it with WHERE, or join on fewer rows` | The same, counted in comparisons. |
| `subqueries go no deeper than 16` | Put fewer queries one inside another. |

The other sizes a query may not pass are in [Limits](jsc:iql_limits).

## Databases, tables and rows

Refusals about databases come numbered, as the engine that runs numbers them: Msg 208 on the Midsoft IQL Server, ERROR 1146 on Prophet YourIQL, ORA-00942 on the Prophet Database, and a plain ERROR on NextgreIQL. {{table}} gives the three numbers in that order.

Table: Refusals of databases

| The message | Numbers | What it means, and the fix |
| --- | --- | --- |
| `Database '<name>' does not exist. Make sure that the name is entered correctly.` | 911, 1049, 1918 | Check the name. QUERY tables lists the databases with their tables. |
| `Database '<name>' already exists. Choose a different database name.` | 1801, 1007, 1543 | Use another name. |
| `<server> is no running server of this network.` | 5009, 1105, 1119 | Check the name, and turn the server on. |
| `<server> is the last server master writes on: it cannot be given to a database.` | 5014, 1105, 1119 | Add a server to the network first. |
| `Database '<name>' could not write its files: <server> <why>.` | none | It names each server that failed and what it lacks. Mend that, or name other servers after ON. |
| `<server> has no system installed, so it keeps no files: install one on it, or name another server.` | none | A server with no system keeps nothing new, neither items nor files. Do as it says. |
| `No server of this network has a system installed to keep the database's files: install one on a server.` | none | Install a system on one of the servers. |
| `Database '<name>' cannot be opened: its file on <server> is away, and it is Recovery Pending until that is back.` | 945, 1812, 1157 | Turn that server on, or put it back. |
| `Cannot drop the database 'master' because it is a system database.` | 3708, 1044, 1031 | master stays. So do its system tables. |
| `<name> holds <n> items in <tables>. ...` | 3730, 3730, 2449 | Move the items out as the message writes it, or add WITH ITEMS to destroy them. |
| `Invalid object name '<table>'.` | 208, 1146, 942 | Check the name, and the database you use. |
| `There is already an object named '<name>' in the database.` | 2714, 1050, 955 | Use another name, or DROP the old one. |
| `<table> is a system table: it changes only by the world.` | 4405, 1288, 1031 | Nothing writes it. Make a table of your own. |
| `<table> holds items: its rows change only by INSERT, MOVE, SELECT and DROP of items.` | 4406, 1471, 1732 | Use the item verbs ([](jsc:databases_items)). |
| `Invalid column name '<column>'.` | 207, 1054, 904 | Check the column's name. |
| `<column> is part of the primary key and cannot be dropped.` | 5074, 1829, 12992 | Keep the column, or make the table again. |
| `Column name or number of supplied values does not match the table's <n> columns.` | 213, 1136, 947 | Give a value for each column, or name the columns you give. |
| `Conversion failed for a value given for column <column>.` | 245, 1366, 1722 | Give a value of the column's type. |
| `Cannot insert the value NULL into column '<column>'; column does not allow nulls.` | 515, 1048, 1400 | Give that column a value. |
| `Violation of PRIMARY KEY constraint (<value>). Cannot insert duplicate key.` | 2627, 1062, 1 | A row has that key already. UPDATE it instead. |
| `Violation of UNIQUE KEY constraint (<value>). Cannot insert duplicate key.` | 2627, 1062, 1 | Another row has that value. Use another. |
| `SELECT takes items out of the network; to read rows, use QUERY.` | 4100, 1064, 900 | Write QUERY in place of SELECT. |
| `The request has no corresponding BEGIN TRANSACTION.` | 3902, 1399, 1086 | Type BEGIN TRANSACTION first. |
| `A transaction is open already: COMMIT or ROLLBACK it first.` | 3903, 1400, 1453 | End the one you have. |
| `<VERB> moves items for real and cannot be rolled back: no item verb inside a transaction.` | 3910, 1568, 1453 | COMMIT or ROLLBACK, then ask for the items. |
| `<STATEMENT> statement not allowed within a transaction: COMMIT or ROLLBACK it first.` | 226, 1568, 1453 | The same, for that statement. |
| `Cannot drop the trigger '<name>', because it does not exist.` | 3701, 1360, 4080 | Check the trigger's name. |
| `The statement was undone, as <reason>` | 3609, 1442, 4088 | A trigger of the table failed. Fix the trigger, or drop it. |

## Statements that show their own shape

A few statements have a shape of their own, and their refusal writes it out: type the statement again as the message shows it. They are RUN for another mod's Operations ([](jsc:iql_run)), UPDATE power for a rack's bays, SET ROTATION, SET UPLINK, ORDER and the UPDATE of create_trains, create_schedule and create_kinetics for the Create mod ([](jsc:create)), and SAMPLE, TRAIN, INFER, LOAD and UNLOAD for artificial intelligence ([](jsc:ai_statements)).

## If something goes wrong

> [!PROBLEM] The message you got is not in these tables.
> Look at the part before the first quote or colon: the rest is your own text. If it comes from an Operation that ended, and not from the prompt, read how a craft or a move can fail instead ([](jsc:when_a_craft_goes_wrong), [](jsc:operation_states)).

> [!PROBLEM] unknown item: <name>
> Check the spelling, then check that the WHERE keeps the row you want.

> [!SEE] jsc:iql_limits, jsc:query_and_select, jsc:iql_engines_overview
