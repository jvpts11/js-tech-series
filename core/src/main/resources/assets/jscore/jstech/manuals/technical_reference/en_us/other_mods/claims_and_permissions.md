---
section: other_mods
order: 1
icon: minecraft:comparator
---
# Claims and permissions

## What it is

Who may use your things, and who may change what lies in your land, on a server with other players. A claim is a piece of land a team marks as its own, with a mod such as FTB Chunks or Open Parties and Claims. A permission is what a server owner lets each player do, with a mod such as LuckPerms or FTB Ranks. All four mods are optional.

Before a machine, a robot, a liquid, a projectile or a moving structure of the series changes the world, it asks one question: may this player do this in this place? The actions are break, place, use, explode, burn, flow, move into and shoot. Every protection installed answers: the game's spawn protection, FTB Chunks, Open Parties and Claims, and any a mod registers.

## What it is for

Keeping what is yours yours on a server with claims. A machine, a robot or a moving structure is weighed as its owner, online or not, never as a stranger. The world's own work stays inside the claim it comes from. The series' liquids ask before they spread into a claim, its projectiles before they strike there, robots before they break a block, and a moving structure that crashes into a claim breaks only what its maker may break.

{{table}} shows what each claim mod decides.

Table: What each claim mod decides

| Mod | What it decides |
| --- | --- |
| FTB Chunks | A player is asked as FTB Chunks asks its own players. A machine acting for its owner follows the claiming team's block edit or interaction mode (its members, its allies too, or everyone) and the owner's bypass. An explosion goes only where the team lets explosions in. Damage between players follows the team's PvP setting. |
| Open Parties and Claims | Whoever the claim gives access to the chunk, a player or the owner a machine acts for, may change and use it. Damage between players is left to its own protection. |

## How to get it

You own what you place, with no mod at all. Install FTB Chunks or Open Parties and Claims for the claims, and LuckPerms or FTB Ranks for the permissions. Without a claim mod, nothing is claimed. Without a permission mod, the operator level each permission was declared with decides.

## How to use it

As a player, say who may use a machine of yours:

1. Open the machine, and its Protection tab.
2. Turn the ACCESS key to one of its three positions ({{table}}). Only its owner turns it.

Table: The ACCESS key

| Position | Who may use the machine |
| --- | --- |
| Only its owner | You alone. A machine you place starts so. |
| Its owner's team | You and whoever is on your team ([](jscore:teams_and_quests)). |
| Everyone | Any player. |

Whatever the key says, only you change the machine's settings and take it away, and an operator, unless a permission mod says otherwise.

As the owner of a server, hand out the permissions:

1. Run `/jstech dump permissions` as an operator. It writes the folder `jstech-permissions` in the game's folder with two files: `nodes.md`, a table of every node with who holds it by default and what it lets a player do, and `luckperms.txt`, the console commands that make two LuckPerms groups, `jstech-players` and `jstech-admins`, the second built on the first. Paste them into the server's console with LuckPerms installed.
2. Grant or deny a node in LuckPerms or FTB Ranks. A node can be granted in one dimension or one claim and not another: the permission mod is told the context `jscore:dimension` and the context `jscore:claim`, which holds the owner of the claim, or `none` outside every claim.
3. To know who touched what, turn on "Keep the audit log", under Protection in J's Core's settings: it is off as a world comes. From then on, read it with `/jstech audit`, or `/jstech audit player <name>` for one player, or `/jstech audit at <position>` for one place. It lists who used, changed or broke what another player owns.

The nodes you grant or deny in a permission mod are these:

Table: Permission nodes of J's Core

| Node | Held by default | What it lets a player do |
| --- | --- | --- |
| `jscore.owned.use_others` | Operators of level 2 | Use what other players own, whatever its access says. |
| `jscore.owned.open_others` | Operators of level 2 | Open the machines other players own. |
| `jscore.owned.set_up_others` | Operators of level 2 | Change how the machines other players own are set up. |
| `jscore.owned.break_others` | Operators of level 2 | Break what other players own. |
| `jscore.config.edit` | Operators of level 2 | Change a server's settings from the settings screen. |
| `jscore.multiblock.build` | Every player | Build multiblock structures. |
| `jscore.limits.bypass` | Operators of level 2 | Go past the limits each player has: robots, moving structures, large edits. |
| `jscore.diagnostics.warnings` | Operators of level 2 | Be told in chat when a part of the series stalls or slows itself. |
| `jscore.developer.tools` | Operators of level 2 | Use the developer's tools that read or change the world, while the server's developer mode is on. |
| `<mod>.command.<name>` | Operators of level 3 | Run the command `/jstech <name>` of that mod. |

The mods built on the Core add nodes of their own, and the dump lists them all.

## What can go wrong

> [!PROBLEM] A machine does nothing inside a claim.
> The machine acts as its owner, and the claim does not let its owner in. Change the claim's block edit or interaction mode, or have the owner join the claiming team.

> [!PROBLEM] A player is refused with "This belongs to" and a name.
> The block or entity has an owner, and its ACCESS key does not let that player in. Ask the owner to turn it, or give an operator the node `jscore.owned.use_others` or `jscore.owned.break_others`.

> [!PROBLEM] The machines of a player who left the server stay locked.
> An operator still opens them, sets them up and breaks them.

> [!PROBLEM] A node has no effect.
> Without a permission mod, only the operator level of the node counts. With LuckPerms, run `/jstech dump permissions` and paste `luckperms.txt` into the console, then give your players the group `jstech-players`.

> [!SEE] jscore:teams_and_quests, jscore:modpack_scripts
