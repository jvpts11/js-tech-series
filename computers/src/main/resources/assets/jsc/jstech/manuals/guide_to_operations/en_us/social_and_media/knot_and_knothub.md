---
section: social_and_media
order: 91
icon: jsc:cd_rom
---
# Knot and KnotHub

Knot keeps the history of the files that the players of a network are still working on, as git does outside the game. You save a set of changes with a word about them, and the whole network can read them, see who changed what, and go back. It is made for programs in Sigma, and it works for any text file.

It is two programs, both by the Daylight Foundation, of the Standard era. Knot is the window on your computer, and KnotHub the service that keeps everything, on a server in a rack of the network ([](jsc:server_racks)).

> [!DEFINE] Revision
> One saved state of a file in Knot, numbered r1, r2 and so on.

> [!DEFINE] Push
> To send the file's current state to the repository as a new revision.

> [!DEFINE] Pull
> To fetch the network's copy of a file.

A repository is a folder of a computer. In the window, Changes lists every file the folder changed, by its path, each ticked to go into one commit together, and a commit goes to the network's KnotHub at once. History lists the commits, with the files each one saved.

Knot holds the source that is still being worked on, before it becomes a finished package ([](jsc:programs)). A commit reads the files from this computer's own disk, not from text typed in the window, so the network keeps what the machine really holds.

## Getting them

Knot comes on a DVD and KnotHub on a USB stick. A software house office of the Standard era holds nothing but the Foundation's programs, so it is the best place to look ([](jsc:abandoned_buildings)); a Programmer sells them too ([](jsc:computer_villagers)). From a Mirror that holds them, install `knot` and `knothub`.

1. Install KnotHub on a server in a rack, and leave the server on. It takes 64 megabytes (MB) of disk space, and more as it keeps revisions.
2. Install Knot on each computer that works on the files. It takes 48 MB, and on Frames it needs XP or newer.
3. Open Knot. When it reaches the KnotHub, the window says KnotHub on and the server's name.
4. Press Make a repository of a folder to start one, or Clone a repository to bring one that is already in the KnotHub.
5. Change a file, tick it under Changes, type a Summary and press the Commit button.

Pull writes the repository's newest files into the folder. The Book of Sigma describes the window in full, and what KnotHub keeps ([](jsc:knot), [](jsc:knothub_service)).

## What it keeps

A file keeps at most 64 revisions, and the oldest go first. A KnotHub keeps at most 256 files, and one commit carries at most 64 of them. Each revision is kept whole, not as a difference from the last one, so the server that holds the repository needs the disk space for all of them.

A network that has no KnotHub of its own uses one on a network it is federated with. The port of the KnotHub's network decides, as it does for items: to read the repository, the port must let your network see; to push to it, the port must let your network send.

## At the prompt

Knot also works at the command prompt, as git does. There a file is kept by its name, without its folders, so another machine pulls it by the same name.

Table: Knot at the prompt

| Command | What it does |
| --- | --- |
| knot push oplog.sgs -m "first version" | Sends the file as a new revision, with a message. |
| knot pull oplog.sgs | Writes the newest revision of the file onto this computer. Give a revision number after it to get an older one. A file you changed and did not push is left alone: push it or delete it first. |
| knot log oplog.sgs | Lists the file's revisions, newest first. Without a file, it lists the newest of all. |
| knot status | Names the KnotHub you reached and lists each file with its count of revisions. |

```command
id: jsc:command/mc_net/knot
```

## If something goes wrong

> [!PROBLEM] The window says No KnotHub reaches this network.
> Install KnotHub on a server in a rack of this network, and let it run.

> [!PROBLEM] Commit answers Nothing changed since the last commit.
> The ticked files have the text the KnotHub already holds. Save your change to the disk first, then commit again.

> [!PROBLEM] knot push says the file is as its last revision.
> It has not changed since you pushed it. Change it on the disk, then push again. If you did change it, the repository is full: it holds 256 files.

> [!PROBLEM] Pull is refused, because your changes to a file are not committed.
> Pull would write over them. Commit the file, or delete it, and pull again.

> [!SEE] jsc:knot, jsc:server_racks, jsc:programs
