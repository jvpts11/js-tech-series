---
section: engine_choice
order: 402
icon: jsc:mainframe
---
# The Prophet Database: pluggable catalogues

A pluggable catalogue keeps one group's work apart from the rest. It has its own views, procedures and states, and you can give it to one team, which alone may work in it. Make one for each team that shares your network, or for a set of definitions you want to move to another network as a file.

> [!DEFINE] pluggable catalogue
> A part of the Prophet Database with views, procedures and states of its own, opened, closed, and moved to another network as a file.

You need version 12c or newer, so a Mainframe of the Standard era or newer. Type the statements in the worksheet of Prophet IQL Developer, with a semicolon after each ([](jsc:prophet_developer)).

```iql catalogues.iql
CREATE PLUGGABLE DATABASE team_red FOR TEAM 'Red';
ALTER PLUGGABLE DATABASE team_red OPEN;
ALTER SESSION SET CONTAINER = team_red;
KEEP torch >= 256;
SHOW PDBS;
```

1. Type CREATE PLUGGABLE DATABASE and a name, with FOR TEAM and the team's name to keep it to that team. A new catalogue is closed.
2. Open it with ALTER PLUGGABLE DATABASE, the name and OPEN. With OPEN READ ONLY its things can be read, and nothing new can be declared in it.
3. Set your session in it with ALTER SESSION SET CONTAINER and its name. A view, a procedure or a state you make from then on is the catalogue's own.
4. Type ALTER SESSION SET CONTAINER = CDB$ROOT to bring your session back to the root, which is the engine outside every catalogue.

SHOW PDBS tells you whether it worked. It lists each catalogue with its team, how it is open, and how many views, states and procedures are its own. A closed one is MOUNTED there. An engine holds at most 16 catalogues.

## Closing, unplugging and plugging in

CLOSE takes a catalogue's views and procedures off the Mainframe and lets its states sleep. OPEN wakes them all again.

To move a catalogue to another network, close it first, then type ALTER PLUGGABLE DATABASE team_red UNPLUG INTO 'team_red.pdb'. That writes it to a file in the engine's folder on the Mainframe's disk, and takes it off this network. The answer names the file with its folder. A catalogue too long for one file goes on in others beside it, named team_red.pdb.2 and on. Take them all with you, or it does not plug in.

Copy the file to the engine's folder on the other network's Mainframe. There, type CREATE PLUGGABLE DATABASE team_red USING 'team_red.pdb', and open it. It brings its definitions, never the items, which stay on the network they were on.

DROP PLUGGABLE DATABASE drops a closed catalogue with everything that is its own.

On the catalogues' page of Prophet IQL Developer, the buttons Open, Close, Plug in... and Unplug... do these for you.

## Rights

A catalogue made FOR TEAM 'Red' lets only players of the team Red set their session in it. Anyone else is answered ORA-01031. The team is the one the game, or your teams mod, puts a player on. A job may work in any catalogue.

## If something goes wrong

> [!PROBLEM] The answer is "ORA-65025: Pluggable database TEAM_RED is not closed."
> Close the catalogue before you unplug or drop it.

> [!PROBLEM] OPEN answers ORA-65122 and names a view or a procedure.
> One of the Mainframe's own objects has the same name. Drop it, or save it under another name, then OPEN again.

> [!PROBLEM] A statement is answered ORA-16000.
> The catalogue is open only for reading. Close it, and open it again without READ ONLY.

> [!PROBLEM] The answer begins "syntax: CREATE makes a DATABASE, a TABLE, a VIEW".
> You typed it after iql at a prompt, which does not know the Prophet Database's own statements. Type it in Prophet IQL Developer.

> [!SEE] jsc:prophet_features, jsc:prophet_developer
