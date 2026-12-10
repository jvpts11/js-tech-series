---
section: found_in_the_world
order: 47
---
# Abandoned buildings

Twenty kinds of building lie abandoned across the Overworld, and you find each of one era: the Vintage near the world's spawn, the Advanced the farther you go. A house with an old computer in its attic, a dump of broken machines, a shop, a school, a library, a bank with a Mainframe in its vault, a factory of the chain's machines, a datacenter, a supercomputing centre.

About one in five still works: its machines whole, their systems installed, ready to come up as soon as you give them energy. The rest are ruins, their computers open with half their parts in their seats, and you find their loot in chests and hardware boxes.

Every building holds a way to a graphical system in its main chest: a system with its own desktop, or in the Vintage UNIX System V and CDE for it.

> [!DEFINE] Hardware box
> A carton found in the buildings, printed with its era's machine: a computer's parts, or a graphics card. It opens once and stays open.

## Which building lies where

Each building is of one era, picked by its distance from the world's spawn: the Vintage nearer than 750 blocks, then the Legacy from 750 blocks, the Transition from 1500 blocks, the Standard from 3000 blocks and the Advanced from 5000 blocks. Half the buildings, by default, are of an earlier era than their distance gives instead, each earlier era as likely, so you find the Vintage's parts however far from the spawn you settle; no building is of a later era than its distance. A building takes, among the eras it may be of, the one nearest the era it drew. The spacing is the average distance between two buildings of the same kind.

Table: The twenty kinds of building

| Building | Eras it may be of | Spacing |
| --- | --- | --- |
| Abandoned house | Vintage, Legacy | 32 chunks |
| Electronic waste dump | all five eras | 32 chunks |
| Overturned delivery van | all five eras | 32 chunks |
| Computer shop | all five eras | 48 chunks |
| LAN house | Legacy, Transition | 48 chunks |
| School computer room | Vintage, Legacy, Transition | 48 chunks |
| Public library | all five eras | 48 chunks |
| Radio and television station | Vintage, Legacy | 48 chunks |
| Telephone exchange | all five eras | 48 chunks |
| University lab | all five eras | 72 chunks |
| Bank | all five eras | 72 chunks |
| Midsoft office | all five eras | 72 chunks |
| Software house office | all five eras | 72 chunks |
| Startup building | Transition, Standard, Advanced | 72 chunks |
| Game studio | Legacy to Advanced | 72 chunks |
| Hacker's den | Legacy to Advanced | 72 chunks |
| Electronics factory | all five eras | 72 chunks |
| Crypto mining farm | Standard, Advanced | 72 chunks |
| Datacenter | Legacy to Advanced | 112 chunks |
| Supercomputing centre | Standard, Advanced | 160 chunks |

## What is inside

Every chest draws 4 to 8 items from the table of its building and its era. Every block of every building is one you can get back by breaking it: the signs are the game's signs, the lights sea lanterns and lanterns, the cables the real cables of J's Computers.

The electronics factory holds six of the chain's machines, formed and working, or broken back into their blocks in a ruin ([](jsc:fab_from_ore)). The crypto mining farm holds Mining Computers, the rigs, mining where it works. The hacker's den lies in the basement of an ordinary house, the Midsoft office holds Midsoft's software, or has been looted, and the game studio holds games and its era's best graphics card.

## Settings

A server sets the buildings in `jscomputers-server.toml`, for worlds made from then on:

Table: The settings of the buildings

| Setting | What it does | Default |
| --- | --- | --- |
| `survival.working_ruin_chance` | The share of the buildings that still work, from 0 to 1 | 0.2 |
| `survival.era_distances` | The distances in blocks where the Legacy, the Transition, the Standard and the Advanced begin | 750, 1500, 3000, 5000 |
| `survival.older_era_chance` | The chance a building is of an earlier era than its distance gives; 0 keeps each to its distance's era | 0.5 |
| `structures.<building>.enabled` | Whether that building is laid | on |
| `structures.<building>.spacing` | How many chunks apart two of them are, on average | the table above |
| `structures.<building>.eras` | The eras it may be of, among the ones it has | all of its own |
