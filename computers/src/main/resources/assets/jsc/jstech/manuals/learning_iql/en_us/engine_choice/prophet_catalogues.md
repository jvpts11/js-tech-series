---
section: engine_choice
order: 402
icon: jsc:mainframe
---
# The Prophet Database: pluggable catalogues

From 12c, a Mainframe running the Prophet Database holds several pluggable catalogues, one per team, say. Each has its own views, procedures and states, and its own team, which alone may work in it.

> [!DEFINE] pluggable catalogue
> A part of the Prophet Database with views, procedures and states of its own, opened, closed, and moved to another network as a file.

```iql catalogues.iql
CREATE PLUGGABLE DATABASE team_red FOR TEAM 'Red';
ALTER PLUGGABLE DATABASE team_red OPEN;
ALTER SESSION SET CONTAINER = team_red;
KEEP torch >= 256;
SHOW PDBS;
```

1. Type CREATE PLUGGABLE DATABASE and a name, with FOR TEAM and the team's name to keep it to that team.
2. Open it with ALTER PLUGGABLE DATABASE, the name and OPEN; OPEN READ ONLY lets its things be read and nothing declared.
3. Set your session in it with ALTER SESSION SET CONTAINER and its name. A view, a procedure or a state you make from then on is the catalogue's own.
4. ALTER SESSION SET CONTAINER = CDB$ROOT brings your session back to the root.

SHOW PDBS lists each catalogue with its team, how it is open, and how many views, states and procedures are its own.

## Closing, unplugging and plugging in

CLOSE puts a catalogue's views and procedures away from the Mainframe and lets its states sleep; OPEN wakes them all again. A closed catalogue can be unplugged: ALTER PLUGGABLE DATABASE team_red UNPLUG INTO 'team_red.pdb' writes it to that file in the engine's folder on the Mainframe's disk, and lets it go from here.

Copy the file to another network of the federation, and plug it in there with CREATE PLUGGABLE DATABASE team_red USING 'team_red.pdb'. It takes its definitions with it, never the items: the items stay on the network they were on.

DROP PLUGGABLE DATABASE drops a closed catalogue with what is its own.

## Rights

A catalogue made FOR TEAM 'Red' lets only players of the team Red set their session in it; anyone else is answered ORA-01031. A job may work in any catalogue.

> [!PROBLEM] The answer is "ORA-65025: Pluggable database is not closed".
> CLOSE the catalogue before you unplug or drop it.

> [!PROBLEM] OPEN answers ORA-65122 and names a view or a procedure.
> One of the Mainframe's own objects has the same name. Drop or rename it, then OPEN again.

> [!SEE] jsc:prophet_features, jsc:prophet_developer
