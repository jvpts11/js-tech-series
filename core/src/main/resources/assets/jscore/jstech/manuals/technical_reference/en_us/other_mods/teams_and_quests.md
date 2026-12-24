---
section: other_mods
order: 2
icon: minecraft:comparator
---
# FTB Teams and FTB Quests

## What it is

How the series learns who your team is, and the three kinds of quest task it adds to FTB Quests. Both mods are optional.

## What it is for

What a team knows, the milestones it passes and the steps it reaches along a progression axis are kept for the team, not for one player. With FTB Teams, your party is that team. With FTB Quests, a quest can ask for any of them.

> [!DEFINE] Knowledge
> Something a team learns, all at once or bit by bit, and that opens something for it: a recipe, a machine.

> [!DEFINE] Milestone
> A thing a team does for the first time and the world remembers, such as the first landing on the Moon, in J's Space.

> [!DEFINE] Progression axis
> A ladder of steps a team climbs: the hardware eras from the Vintage up, or the industrial tiers.

## How to get it

Install FTB Teams for the teams, and FTB Quests for the tasks. Without FTB Teams, the Core uses the game's own teams, and a player on none is a team of one.

## How to use it

1. Join a party or a server team in FTB Teams. You are on that team for the series too, and its name is the name FTB Teams gives it. A player on their own is on their own team of one.
2. Wait a moment after the server starts. Until FTB Teams has read its teams, the game's own teams answer.
3. If you make the quests, open FTB Quests in its editing mode, add a task to a quest and pick one of the three kinds the Core adds: Knowledge, Milestone or Step Along an Axis.
4. Fill in its fields from {{table}}.
5. Try it: as an operator, give your team what the task asks for with `/jstech knowledge <players> grant <id>`, `/jstech milestone <players> <id>` or `/jstech progress <players> <axis> <step>`, and see the task fill.
6. Play on. Each task is checked once a second for every player of a team that has the quest open, and again as they log in.

Table: The tasks of J's Core

| Task | Field | It is done when |
| --- | --- | --- |
| `jscore:knowledge` | Knowledge | Your team knows the piece of knowledge, such as `mymod:fusion`. Its progress is how much of it the team knows, in percent, so knowledge learnt bit by bit fills the task bit by bit. It is done only when the team knows it whole. |
| `jscore:milestone` | Milestone | Your team passes the milestone. |
| `jscore:axis_step` | Axis, Step | Your team reaches the step along the axis, or a step past it: the hardware era `legacy`, an industrial tier, any axis a mod declares. |

A task with no title of its own is called "Know" and the knowledge's name, "Reach" and the milestone's name, or the axis and the step, as in "Hardware era: Legacy".

## What can go wrong

> [!PROBLEM] A quest task never fills.
> Check that the piece of knowledge, the milestone, or the axis and step are written as their ids, and that your team is the team the quest follows. `/jstech knowledge <players>` shows what a team knows. The task is checked once a second, so give it a moment.

> [!PROBLEM] A player is on a team of one though they joined a party.
> The party belongs to FTB Teams. Check that FTB Teams is installed on the server and that the player joined while it was running.

> [!SEE] jscore:claims_and_permissions, jscore:modpack_scripts
