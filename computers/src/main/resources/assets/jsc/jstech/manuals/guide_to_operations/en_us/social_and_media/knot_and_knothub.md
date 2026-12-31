---
section: social_and_media
order: 91
icon: jsc:cd_rom
---
# Knot and KnotHub

Knot keeps the history of a folder, as git does outside the game. You save a set of changes with a word about them, see who changed what, go back, and work on two ideas at once. KnotHub is where the players of a network put those folders to share them. They are made for programs in Sigma, and work for any text file.

Both are by the Daylight Foundation, of the Standard era. Knot is the program on your computer, and KnotHub the service on a server in a rack of the network, with a site of its own ([](jsc:server_racks)).

> [!DEFINE] Commit
> One saved state of a folder in Knot, with its author, its message and its time.

> [!DEFINE] Push
> To send your commits to the KnotHub.

> [!DEFINE] Pull
> To bring the commits others sent.

The history lives in the folder itself, so Knot works with no network. You reach the KnotHub only to push, to pull and to read what others are doing.

## Getting them

Knot comes on a DVD and KnotHub on a USB stick. A software house office of the Standard era holds nothing but the Foundation's programs, so it is the best place to look ([](jsc:abandoned_buildings)); a Programmer sells them too ([](jsc:computer_villagers)). From a Mirror that holds them, install `knot` and `knothub`.

1. Install KnotHub on a server in a rack, and leave the server on. It takes 64 megabytes (MB) of disk space, and more as it keeps commits.
2. Install Knot on each computer that works on the files. It takes 48 MB, and its window needs Frames XP or newer, or another desktop.
3. In a browser, type the server's name, such as `http://srv-1`. KnotHub's page opens. Press the + to make a repository, and copy the address it shows.
4. In Knot, choose New repository... and the folder. Tick the files, type a Summary, and commit.
5. Choose Give it an address, paste it, and press Push.

It worked when the repository's page shows your files. The Book of Sigma describes the program and the site in full ([](jsc:knot), [](jsc:knothub_service)).

## What the site is for

Anybody on the network can read a public repository, write an issue about it, or take a copy of their own to change, called a fork. When the change is ready, they ask for a merge, and the owner brings it in. A release marks a commit as a finished version, and it can put a package on the Mirror for everybody to install ([](jsc:mirror)).

A network federated with yours reaches the KnotHub too, by the server's name and your network's. The port of your gateway decides whether it may only read, or push as well ([](jsc:wan_gateways)).

## At the prompt

Knot also works at the command prompt, with the words git has. You are in the folder of the repository when you type them.

Table: Knot at the prompt

| Command | What it does |
| --- | --- |
| knot init | Makes a repository of the folder. |
| knot add . | Marks every file for the next commit. |
| knot commit -m "first version" | Commits what is marked, with a message. |
| knot push | Sends your commits to the KnotHub. |
| knot pull | Brings the commits others sent. |
| knot log --graph | Lists the commits and draws the branches. |

```command
id: jsc:command/mc_net/knot
```

## If something goes wrong

> [!PROBLEM] The browser finds nothing at the server's name.
> Install KnotHub on that server, and let it run. No other program of the server may hold its web ports.

> [!PROBLEM] Commit answers that nothing changed since the last commit.
> Save your change to the disk first, then commit again.

> [!PROBLEM] Push is refused, because the KnotHub has commits you do not.
> Somebody pushed before you. Pull, settle what you both changed, and push again.

> [!PROBLEM] Pull is refused, because it would write over your changes.
> Commit them, or put the files back as they were, and pull again.

> [!SEE] jsc:knot, jsc:server_racks, jsc:programs
