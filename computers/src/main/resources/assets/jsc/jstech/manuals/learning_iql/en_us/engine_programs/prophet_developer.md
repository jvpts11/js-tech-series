---
section: engine_programs
order: 410
icon: jsc:mainframe
---
# Prophet IQL Developer

Prophet IQL Developer is the Prophet Database's studio. You open it on a desktop computer of a network whose Mainframe runs the Prophet Database, from the Standard age on.

The Connections tree at its left names the network, the version of its engine, and below them its pluggable catalogues, its views, states and PL/IQL procedures, its Data Guard and its reports. A click on an entry opens its page at the right. The blue status bar at the bottom says what the page is about.

## Pluggable catalogues

The catalogues' page lists each catalogue with its team, how it is open, and how many views, states and procedures are its own ([](jsc:prophet_catalogues)). Click a row to pick it, then press Open or Close. Plug in... writes the statement that plugs a catalogue in from its file into the worksheet, for you to name the file and run it; Unplug... writes the two statements that close the catalogue picked and unplug it into its file.

## The worksheet

Type statements in the worksheet, a semicolon after each, and press Run to run them in order: the table and the answer of the last one show under it. Press Explain Plan to see the plan of the first statement, a query, with where each step ran: on the drive in green, in memory in blue, on the server in amber ([](jsc:near_data)).

## Data Guard

The Data Guard page draws the primary Mainframe and its standby, and lists how far behind the standby is, the protection, the last switchover, and who takes over if the primary goes ([](jsc:prophet_features)). Switchover... changes them over once no Operation is in flight, Failover... at once, and Validate tells you whether the standby is ready.

## The other pages

Views, States and PL/IQL list what the engine keeps of each, and Reports lists its features with the version each came in.

> [!PROBLEM] The pages stay empty and the status bar says it is asking the network.
> Check that the Mainframe is on and runs the Prophet Database.

> [!SEE] jsc:prophet_database, jsc:prophet_console
