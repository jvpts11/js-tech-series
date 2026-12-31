---
section: sharing_knot
order: 499
---
# Knot

Knot keeps the history of a folder. You can see what changed and when, go back, try an idea without breaking what works, and write the same program with somebody else. It is made for source code, and works for any text file.

> [!DEFINE] Knot
> The program that keeps a folder's history, its branches, and exchanges them with a KnotHub.

> [!DEFINE] Repository
> A folder whose history Knot keeps, in a hidden folder called .knot inside it.

> [!DEFINE] Commit
> One saved state of the whole folder, with its author, its message and the time it was made. It goes by a short name, such as 3f9a1c2.

> [!DEFINE] Branch
> A line of commits of its own, so you can work on something new while main stays as it was.

> [!DEFINE] Remote
> The address of the same repository on a KnotHub.

The whole history is on your computer. You commit, look back and change branches with no network at all, and send your work when you want to ([](jsc:knothub_service)).

Knot is a program of the Daylight Foundation, from the Standard era. Its DVD lies in the abandoned buildings of that era, a Programmer sells it, and a Mirror that holds it installs it by name ([](jsc:knot_and_knothub)). The window needs a system with a desktop, on Frames XP or newer. The command works at any prompt.

## Your first repository

1. Open Knot and choose New repository..., then pick the folder of your program. A project of Virtual Studio already has one ([](jsc:sigma_projects)).
2. Every file of the folder is listed under Changes, ticked. Type a Summary, such as "First version", and press Commit to main.
3. Write some more, and save the files in your editor. Knot shows what changed, line by line: a removed line in red, an added one in green.
4. Commit again.

It worked when the History tab shows two commits. Files that a build writes, in the folders bin and obj, stay out of the repository by themselves.

A tick beside a file says that it goes into the next commit. Untick the ones that are for another. Put it back as it was throws away what you changed in a file since the last commit: that work is in no commit, so it is gone for good.

## Branches

Say your program works, and you want to try something that may break it.

1. Open the Branch menu and choose New branch... Give it a name, such as faster-sort.
2. Work and commit as before. These commits are on faster-sort, and main has not moved.
3. To go back, choose main in the Branch menu. The files of the folder change to what main has.
4. When the idea works, stand on main and choose Merge into main on the branch. Its commits come into main.

If your idea did not work, stay on main and forget the branch.

### When both sides changed the same lines

Knot merges by itself as long as the two branches changed different lines. When both changed the same ones, only you can tell which is right. The file is then marked to settle.

1. Click the file. The window shows both versions side by side, and below them the file as it will be.
2. At each place, press Take this on the side you want to keep, or on both. You can also write in the result.
3. Press Settle this file, and go on to the next one.
4. Press Commit the merge.

Leave the merge puts everything back as it was before.

## Sharing it

A repository goes to a KnotHub through its remote.

1. Make an empty repository on the KnotHub's site ([](jsc:knothub_service)), and copy its address from the page.
2. In Knot, choose Give it an address, and paste it.
3. Press Push. Your branch goes there, with all its commits.

On another computer, choose Clone..., give the same address and a folder, and the whole repository comes, history and all. From then on:

Table: Exchanging with a remote

| Button | What it does |
| --- | --- |
| Fetch | Looks at what is new there, and changes none of your files. |
| Pull | Fetches, and merges what is new into your branch. |
| Push | Sends your commits. If somebody pushed before you, it is refused: pull first, then push. |

## At the prompt

Go to the folder and type knot and one of these. They do what the window does, and the two can be used in turns.

Table: The knot command

| Command | What it does |
| --- | --- |
| `knot init` | Makes a repository of the folder you are in. |
| `knot clone <address>` | Brings a repository from a KnotHub into a new folder. |
| `knot status` | Says which branch you are on and what changed. |
| `knot add <file>` | Marks a file for the next commit. A dot marks them all. |
| `knot commit -m <message>` | Commits what is marked. |
| `knot log` | Lists the commits. With --graph, it draws the branches. |
| `knot diff` | Shows what changed, line by line. |
| `knot branch <name>` | Makes a branch. With no name, lists them. |
| `knot switch <branch>` | Goes to a branch. With -c, makes it first. |
| `knot merge <branch>` | Brings a branch into the one you are on. |
| `knot remote add origin <address>` | Gives the repository its remote. |
| `knot fetch`, `knot pull`, `knot push` | Exchange with the remote, as in the window. |
| `knot tag <name>` | Names the commit you are on, such as v1.0. |

> [!NOTE]
> Outside a repository, knot push <file> -m <message>, knot pull <file>, knot log and knot status still keep single files on the network's KnotHub, as they always did.

A program can use Knot too, through the library's own calls ([](jsc:book_of_sigma)). What it pushes by itself is signed with the computer's name.

## If something goes wrong

> [!PROBLEM] The commit button is grey.
> Tick at least one file, and type a Summary.

> [!PROBLEM] It says that nothing changed since the last commit.
> Knot reads the files on the disk. Save your file in the editor first.

> [!PROBLEM] Push is refused because the remote has commits you do not.
> Somebody pushed before you. Press Pull, settle what both of you changed, and push again.

> [!PROBLEM] It says no KnotHub answers at the address.
> The server that keeps it is off, or the address is wrong. Open the address in a browser to check.

> [!PROBLEM] I cannot change branches.
> You have changes that the other branch would write over. Commit them, or put the files back as they were.

> [!PROBLEM] The commit has another player's name.
> A commit is signed by whoever is at the computer. Your name is the one of your game.

> [!SEE] jsc:knothub_service, jsc:sigma_projects, jsc:sigma_publish_mirror
