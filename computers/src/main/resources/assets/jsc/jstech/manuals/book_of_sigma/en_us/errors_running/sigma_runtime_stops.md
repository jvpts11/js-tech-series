---
section: errors_running
order: 492
---
# The stops while a program runs

A program can compile without one error and still stop while it runs, when it meets something it cannot go on from: a division by zero, a place past the end of a list, a file that is closed. This book calls that a halt, and there are 15 kinds of them. The program ends its run at once, with exit code 1.

> [!DEFINE] halt
> An error during a program's run, which stops the program at once and writes one message to its console.

When a halt happens, the program's threads stop and the program lets go of its locks. The message is written to the program's console, so you see it at the terminal the program ran in.

Which line of your program was it? The message alone does not say. A Sigma# program that uses exceptions tells you: under the message come the calls it was in, each with its file and line, such as "at Plant.Program.Main (Plant.sgs:12)". For any other program, run it under the debugger ([](jsc:sigma_debugging)), or print something before each step until you find the last one that worked. In such a program you can also catch most halts and carry on ([](jsc:sigma_exceptions)); only stops 4, 12 and 13 cannot be caught.

{{table}} numbers the 15 stops, so you can find each one. The game shows you only the message, not the number. In this chapter a program's memory is counted in megabytes (MB).

Table: The 15 stops

| Stop | What causes it | What to do |
| --- | --- | --- |
| 1 | A division or a remainder by zero, with whole numbers or with real numbers. | Check the number you divide by before the division. |
| 2 | A value is nothing (null) where an object, a list, a map, an array, a thread or a process is needed. | Make sure the value is set before you use it. A call that finds a thing by its name gives null when there is none, so test what it gave. |
| 3 | An object was disposed, or a connection closed, and then used again. | Do not use a thing after you let it go. |
| 4 | The program holds more memory than it was given. | Dispose what you no longer need, keep less at once, or give it more memory when it starts, up to 64 MB. |
| 5 | A conversion gets a text or a value of the wrong kind. | Check the text first, or use a Try form such as Convert.TryInt, which answers false instead of stopping. |
| 6 | A number, a place or a length is outside the range it may have. | Use a value inside the limit the message gives. Places count from 0, so the last place of a list of 4 is place 3. |
| 7 | The machine has nothing that answers the call: a member that does not exist, a device or a part the computer lacks. | Read the name in the message. It is what is missing. |
| 8 | A program calls the network, but the computer is not on one. | Join the computer to a network first, or ask Network.Online before you call. |
| 9 | The thread lets go of a lock it does not hold. | Take the lock before you let it go. The lock statement does both for you. |
| 10 | The machine cannot start the program another one asked for: no runner exists for that kind of file, there is not enough free memory, or the file cannot be read or started. | The message says why. Name a listing, a built program or a source file, or free some memory on the machine. |
| 11 | Something said no to the call: an empty queue, a file opened for the other job, a value a component does not take, a computer that is off. | The message gives the rule. Keep to it, and check the file or the computer. |
| 12 | A method calls itself without end, so the calls go too deep. | Give the recursion an end, or use a loop. The message names the method. |
| 13 | The runtime itself failed while it ran a step of the program. | This is not your program's fault. Report the line from the server log. |
| 14 | A Sigma# program threw an exception, and nothing caught it. | Catch it where the program can go on. The lines under the message say where it was thrown. |
| 15 | A pointer was read or written outside every block of raw memory: past its end, in a block already freed, or through null. | Check the index and the size you asked for, and use a block only until it is freed. |

In the messages below, the words in angle brackets stand for the names and the numbers the game fills in ({{table}}). These come from the language and the runtime, so any program can meet them.

Table: The messages of the stops

| Stop | The message as the player sees it |
| --- | --- |
| 1 | divided by zero |
| 1 | took the remainder of a division by zero |
| 2 | there is nothing here to reach into |
| 2 | there is no list here |
| 2 | there is no map here |
| 2 | there is no array here |
| 2 | there is no object to write <member> on |
| 2 | there is no handler to call |
| 2 | there is no handler to call for <item> |
| 2 | there is no thread here |
| 2 | there is no body to run on the thread |
| 2 | there is no process here |
| 2 | there is no <widget> here to <action> |
| 2 | this is not a widget to put in a window |
| 2 | this <widget> has no <member> |
| 2 | there is no StringBuilder here |
| 2 | there is no text here to read as JSON |
| 2 | there is no JsonValue here |
| 2 | there is nothing here to throw |
| 3 | this was disposed and cannot be used |
| 3 | the connection is closed |
| 3 | this server no longer serves port <port> |
| 4 | out of memory: <bytes> of <bytes> bytes are live and <bytes> more were asked for; line <line> holds <bytes> bytes |
| 4 | a block of <bytes> bytes is more than one block may hold |
| 5 | '<text>' is not a number |
| 5 | '<text>' is not true or false |
| 5 | this is not a <type> |
| 5 | there is nothing here to make a <type> |
| 5 | this is not JSON: it stops being JSON at character <place> |
| 5 | a JSON <kind> is not <kind> |
| 5 | this value sits more than <count> deep, as one that holds itself does, and cannot be written as JSON |
| 5 | '<pattern>' is not a pattern: <reason> |
| 5 | '<text>' is not Base64 |
| 6 | there is no place <place> in an array of <length> |
| 6 | there is no place <place> in a list of <length> |
| 6 | there is no place <place> to insert at in a list of <length> |
| 6 | there is no place <place> to start from in a string of <length> |
| 6 | there are no <count> characters from place <place> in a string of <length> |
| 6 | an array cannot have <count> places |
| 6 | there is no base <base>; a number is written in a base from 2 to 36 |
| 6 | a count of bytes cannot be negative: <count> |
| 6 | the pattern '<pattern>' read the text more than <count> times over and was stopped |
| 6 | the pattern '<pattern>' went too deep into the text and was stopped |
| 6 | '<name>' is not a channel's name: one line of 1 to <count> characters |
| 6 | <port> is not a port: 1 to 65535 |
| 6 | <method> is no HTTP method: GET, POST, PUT, PATCH, DELETE, HEAD or OPTIONS |
| 6 | a route's path starts with /: <path> |
| 6 | a program may have <count> windows open at once |
| 6 | a window holds at most <count> widgets |
| 6 | a window holds at most <count> widgets, counting the ones inside rows and columns |
| 6 | a row or a column holds at most <count> widgets |
| 6 | a list holds at most <count> rows |
| 6 | a table has at most <count> columns |
| 6 | there is no row <row>, column <column> in this table |
| 6 | there is no node <node> in this tree |
| 6 | a menu holds at most <count> entries |
| 6 | a tab view holds at most <count> pages |
| 6 | a status bar shows at most <count> sections |
| 6 | a canvas holds at most <count> strokes |
| 7 | the runtime does not answer for <name> |
| 7 | there is no <name> to call |
| 7 | <name> has no body to run |
| 7 | <name> has no <member> |
| 7 | there is no <member> to read here |
| 7 | <member> is not a program's to write |
| 7 | <operator> does not apply to a real number |
| 7 | <name> has no <member> to run |
| 7 | there is no <name> to run on the thread |
| 7 | this computer has no desktop to open a window on |
| 8 | this computer is not on a network |
| 9 | this thread is letting go of a lock it does not hold |
| 10 | <file>: nothing installed runs a program of this kind (compile a source file first) |
| 10 | <file>: <size> MB will not fit in <size> MB of free memory |
| 10 | <computer> cannot run programs |
| 11 | the queue is empty |
| 11 | the stack is empty |
| 11 | a program has at most <count> threads at once |
| 11 | a program watches at most <count> things at once |
| 11 | this one call would do more work than a call may |
| 11 | '<file>' is closed |
| 11 | '<file>' was opened with "<mode>", which does not read |
| 11 | '<file>' was opened with "<mode>", which does not write |
| 11 | '<text>' is no printf hole this machine writes |
| 11 | port <port> is already open on this machine for another program |
| 11 | a widget cannot hold itself or a widget it is inside |
| 11 | a row or a column cannot hold itself or a row or a column it is inside |
| 11 | this window already has a dialog open over it |
| 11 | a dialog opens over a window that is open |
| 11 | a <widget> is not put in a window: it opens over one |
| 11 | there is no <widget> on a screen of letters: this machine draws its windows in text |
| 11 | a <kind> component does not take that value |
| 11 | this server keeps components that reach outside the game off, <kind> among them |
| 11 | a component holds values, not handlers |
| 11 | a component holds values, and a <type> is not one |
| 11 | a value that holds itself cannot be handed to a component |
| 11 | a component's value nests at most <count> deep |
| 11 | a component's value has at most <count> parts |
| 11 | a component's value weighs at most <count> bytes |
| 11 | a value travels written in at most <count> letters |
| 12 | calls went <count> deep calling <name>: a method may be calling itself without end |
| 13 | the runtime could not carry this out (<exception>) |
| 14 | an exception of the type <type> was thrown, and nothing caught it |
| 15 | attempted to read or write protected memory |

Three of these say more than one line can show. The message of stop 4 goes on to name up to 3 lines, the ones holding the most memory. They are lines of the listing, not of your source, so open the .asm file to see what each one makes. Stop 14 writes the message of the exception itself, whatever the program wrote there, and the words of the table only when it has none; then comes a line for each call it went through, 16 calls at most.

And a program that uses no exceptions meets stop 15 in the words of the system it runs on: "Segmentation fault (core dumped)" on Linux, the BSDs, UNIX and Quince OS X, "This program has performed an illegal operation and will be shut down." on Frames 95, and "Sorry, a system error occurred." on the classic Quince systems.

The machine and its devices have messages of their own, which only the calls of the library that reach them can give ({{table}}).

Table: The messages of the machine, its devices and the network

| Stop | The message as the player sees it | What to do |
| --- | --- | --- |
| 2 | no Redstone Interface named '<name>' is linked to this machine | The interface was unlinked or renamed. Look at its window. |
| 2 | no Rotational Interface named '<name>' is linked to this machine | Link it again, or use its new name. |
| 2 | no Rotational Scanner named '<name>' is linked to this machine | Link it again, or use its new name. |
| 2 | no Station Monitor of this machine watches a train named '<name>' | Check the train's name, and that the monitor is linked. |
| 2 | no Logistics Uplink named '<name>' is on this machine's network | Check its name, and its cable. |
| 2 | no Network Bridge joins this machine's network to <system> | Join the bridge to both networks. |
| 2 | this machine no longer follows that craft | The craft is over long ago. Ask for a new one. |
| 2 | <computer>: no such computer on this network | Check the name, and that the computer is on the network. |
| 2 | the route is null | Hand the autopilot a list of points. |
| 6 | <hour> is not an hour of the day | Write an hour from 0 to 23. |
| 6 | <strength> is not a redstone strength, which runs from 0 to 15 | Write a strength from 0 to 15. |
| 6 | <speed> is not a speed a shaft turns at, which runs from -256 to 256 RPM | Write a speed inside that range. |
| 6 | <speed> is not a speed an autopilot takes: from 0.01 to 100000 metres a second | Write a speed inside that range. |
| 6 | <note> is not a note | Write notes as C4 or F#3, a pitch in hertz, or R for a rest. |
| 6 | '<name>' names no item, fluid or chemical | Write the id of an item, such as iron_ingot. |
| 6 | '<name>' is not a setting's name: letters, digits, dots, dashes and underscores, up to <count> | Name the setting with those characters only. |
| 6 | a setting holds one line of up to <count> characters | Split the value over several settings, or keep it in a file. |
| 6 | '<level>' is not a level of the event log: info, warn or error | Use one of those three words. |
| 6 | an entry of the event log is one line of up to <count> characters | Write a shorter line. |
| 6 | <status> is no HTTP status: 100 to 599 | Answer with a status such as 200 or 404. |
| 6 | '<file>' holds no wallet | Name the file of a wallet. |
| 6 | '<address>' is not a Teracoin address | Copy the address again, whole. |
| 7 | this computer has no Gateway | Link a Network Gateway to the computer. |
| 7 | this computer has no Gateway called <name> | Use a name Gateway.Names gives. |
| 7 | <gateway> has no ComputerCraft side (is ComputerCraft installed?) | Put a ComputerCraft computer or its cable on the Gateway's other face. |
| 7 | this machine cannot reach <type> | The call works on a real computer only. |
| 8 | this computer is not on a network with a Mainframe | Statements need a Mainframe on the network, and it has to be running. |
| 11 | <mod> is not installed in this world | Ask its Present first, as in Create.Present. |
| 11 | <computer> is powered off | Turn it on, or ask its Online first. |
| 11 | <computer> does not take programs from other computers | Its owner turned that off with config remote off. |
| 11 | <call> answers only on a machine running a system a player wrote | Use it only in a system of your own. |

A bus, a crafting interface, a file or an [IQL](jsc:iql_getting_started) statement can also refuse a call with its own words, as stop number 11. IQL, the Item Query Language, is the network's query language. Those messages are the same ones you read in the bus's window or at the prompt, so they are not in the table.

Stop 13 is the one that is not your program's fault. The runtime failed, and a line goes to the server log with the line of the program where it happened.

{{table}} gathers the limits these messages speak of; the others are in [](jsc:sigma_limits).

```table
{"caption": "Limits", "heads": ["Limit", "Amount"], "rows": [[{"words": "Calls deep on one thread"}, {"words": "1,024 frames"}], [{"words": "Stack places in one program"}, {"words": "1,048,576 places, shared among its threads"}], [{"words": "Memory of one program, by default"}, {"amount": 1, "unit": "MB"}], [{"words": "Memory of one program, at most"}, {"amount": 64, "unit": "MB"}], [{"words": "Threads of one program"}, {"words": "64 threads, the main one among them"}], [{"words": "Things one program watches"}, {"words": "64 items and files"}], [{"words": "Nesting of a value given to a component"}, {"words": "16 levels"}], [{"words": "Parts of a value given to a component"}, {"words": "4,096 parts"}], [{"words": "Size of a value given to a component"}, {"words": "32,768 bytes"}], [{"words": "Windows open at once in one program"}, {"words": "8 windows"}], [{"words": "Widgets in one window"}, {"words": "256 widgets"}]]}
```

The stack places are counted as the frames times the places each frame uses. The memory you ask for is kept between 1 MB and 64 MB.

> [!DEFINE] frame
> One active method call on a thread. A thread keeps one frame for each call that has not returned yet.

## If something goes wrong

> [!PROBLEM] It says divided by zero.
> Check the number you divide by, before the division.

> [!PROBLEM] It says there is nothing here to reach into.
> The value before the dot is null. Find where it gets its value, and test it against null before you use it.

> [!PROBLEM] It says "there is no place 4 in a list of 4".
> Places count from 0, so the last one is place 3. In a for loop, go on while i is smaller than the length, with < and not <=.

> [!PROBLEM] It says out of memory.
> Make the program hold fewer or smaller values, dispose what it no longer needs, or give it more memory when it starts, up to 64 MB.

> [!PROBLEM] It says calls went deep, and a method may be calling itself without end.
> Give the calling method an end, or use a loop instead.

> [!PROBLEM] It says a text is not a number, or not true or false.
> The text you convert is not a number, nor true or false. Check the input, or use Convert.TryInt or Convert.TryBool.

> [!PROBLEM] It says a number, a place or a length is out of range, such as "a window holds at most 256 widgets".
> Use a value inside the limit the message gives.

> [!PROBLEM] It says there is no such member, or the runtime does not answer for a name.
> The name is wrong for that kind of value. Use a member the value has.

> [!PROBLEM] It says this computer is not on a network.
> Join the computer to a network first.

> [!PROBLEM] It says this thread is letting go of a lock it does not hold.
> Take the lock before you let it go.

> [!PROBLEM] It says nothing installed runs a program of this kind.
> Program.Start was handed a file that is no program. Name a listing, a built program, or a source file that ends in .sg or .sgs.

> [!PROBLEM] It says the runtime could not carry this out.
> This is not your program's fault. Report the line from the server log.

> [!SEE] jsc:sigma_listing_errors, jsc:sigma_compile_errors, jsc:sigma_running
