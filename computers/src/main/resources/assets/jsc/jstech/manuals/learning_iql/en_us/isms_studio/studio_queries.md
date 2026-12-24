---
section: isms_studio
order: 404
---
# Writing and running queries

A query tab is where you work in the studio: you write your statements at the top, run them, and read the results below. Each tab holds one script and the results of its last run. The tabs are named Query 1, Query 2 and so on. [[Ctrl]]+[[Tab]] moves to the next tab.

## Your first run

1. Press [[Ctrl]]+[[N]] to open a new query tab.
2. Type a statement and end it with a semicolon, for example QUERY items LIMIT 10;
3. Press [[F5]] to run the whole script.
4. Read the results under the script. Press [[Ctrl]]+[[D]] before a run to have them as a grid.

It worked when the status bar says "Query executed successfully". A script may hold as many statements as you like, each over several lines, and two dashes start a comment. Statements run one at a time. The studio sends the next one only when the last one has come back.

Each Operation that a run starts is listed in the Messages tab, as "Operation #<id> started - Cancel Executing Query stops it". Press [[Alt]]+[[Break]], or the toolbar's Cancel, to stop the run and its Operations. The studio then answers "Query was cancelled by user." To work in a database of your own, choose it in the toolbar, or start the script with USE and its name ([](jsc:databases_master)).

What a SELECT brings goes to the local storage of the computer you are at, as from a prompt ([](jsc:local_storage)).

## Statements that cannot be undone

A DROP runs as you type it, with no question, as on a real database: what it drops is gone. A DELETE of ALL sends everything of an item out of the network, and before one runs the studio asks "This statement cannot be undone:", shows the statement and asks "Run it?". Its buttons are Yes, No and a box named "Don't ask again". Ticking that box turns the question off.

## Options

{{table}} shows what you can change, and where.

Table: Options of the studio

| Option | Default | What it does |
| --- | --- | --- |
| Ask before a statement that cannot be undone | on | Asks before each DELETE of ALL. Tools > Options. |
| Open a new query when the studio starts | on | Opens an empty query tab at the start. Tools > Options. |
| Show line numbers | on | Shows a number beside each line of a script, on every look but the Legacy one. Tools > Options. |
| Stop the script at the first error | on | Stops the run at the first failed statement. Query > Query Options. |

## Limits

A statement may be 8,192 characters long. A longer one is refused, and the studio marks the line where it starts. The whole script may be as long as you like. A result shows its first 256 rows: narrow the query with WHERE to see the others ([](jsc:iql_limits)).

## Results and messages

Results appear in a grid by default. [[Ctrl]]+[[T]] shows the next ones as text, and [[Ctrl]]+[[Shift]]+[[F]] saves them to a file as comma-separated values, asking for its name when the run ends. Each query of a script gets a result of its own.

The Messages tab, next to Results, lists what the run did: how many rows each query read, what the network answered, and in red what it refused, with the line of the script. It keeps at most 200 messages for each tab.

## Checking and planning

[[Ctrl]]+[[E]] runs only the selected text. [[Ctrl]]+[[F5]] checks the syntax without running anything. A clean check answers "Commands completed successfully." It looks at how a statement is written, not at whether its items and tables exist.

[[Ctrl]]+[[L]] shows the estimated plan of a CRAFT statement, the one the cursor is on. For any other statement the studio answers "Display Estimated Plan works on a CRAFT statement." The plan lists the steps chosen to make the craft, what they take from storage, and what is missing.

## Saving and opening

Save writes the tab to its file. Save As... writes a new script file. Scripts are saved with the extension .iql, and a file typed as IQL opens in the studio. The run command of a prompt runs a script saved here as it is, on any computer of the network, as long as it asks for no values ([](jsc:where_to_type_iql)).

A studio you leave open comes back with its tabs, and with what you had not saved in them. A query too long for the computer to remember that way is kept in a file at the top of the computer's disk instead, isms_recovery_1.iql, then isms_recovery_2.iql and on, written every two seconds as you work. The studio reads it back into its tab, still not saved. The file goes once you save the query, or close its tab without saving. Until then it is a script like any other: you can open it, copy it and run it.

## If something goes wrong

> [!PROBLEM] The studio says "There is nothing to run."
> Type a statement in the tab first, or select the text you want to run.

> [!PROBLEM] The studio marks a line: "Line <n>: the statement is <length> characters long, more than the 8192 a statement may be."
> Split the statement into shorter statements, each ending with a semicolon.

> [!PROBLEM] Two statements run as one, and the second gives "unexpected token".
> The first has no semicolon at its end. Add one. A new line ends a statement only in a script with no semicolons, where every line is a whole statement.

> [!PROBLEM] The studio asks "<tab> has changes that are not saved. Close it anyway?"
> Press [[Ctrl]]+[[S]] to save the tab first, then close it.

> [!PROBLEM] The run answers "Query completed with errors".
> Read the Messages tab, fix the line it names, and run the script again. The statements above that line have already run.

> [!PROBLEM] Parse answers "Parse found an error" beside a line.
> Fix the line that the message names, then parse again with [[Ctrl]]+[[F5]].

> [!PROBLEM] Save answers "There are no results to save."
> Run a query first, then save its results.

> [!PROBLEM] The studio answers "Display Estimated Plan works on a CRAFT statement."
> Put a CRAFT statement in the tab, then press [[Ctrl]]+[[L]].

> [!SEE] jsc:query_and_select, jsc:iql_limits
