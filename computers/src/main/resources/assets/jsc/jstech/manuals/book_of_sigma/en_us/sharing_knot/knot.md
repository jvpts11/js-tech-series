---
section: sharing_knot
order: 499
---
# Knot

Knot is a desktop program that keeps the history of the source you are still writing, so you can see what changed and when, and write the same program with somebody else. A repository is a folder of your computer. Each time you commit, Knot reads the files of the folder from the system disk, saves the ones you ticked as one commit in the network's KnotHub, and numbers the commit r1, r2 and so on. A revision holds one saved state of one file, with its author, its message and the time it was saved.

It works only where a KnotHub is running on the network ([](jsc:knothub_service)). Knot is not a package manager: a package is a finished program handed to others ([](jsc:sigma_package_manifest)), and Knot keeps the source before that.

Knot is a program of the Daylight Foundation, from the Standard era. Its DVD lies in the abandoned buildings of that era, a Programmer sells it, and a Mirror that holds it installs it by name ([](jsc:knot_and_knothub)). Install it on every computer you write on. It needs a system with a desktop, and on Frames it needs XP or newer.

## Your first repository

1. Write your program in a folder of its own. A project of Virtual Studio already has one ([](jsc:sigma_projects)).
2. Open Knot. On a machine with no working copy yet it offers three buttons: press Make a repository of a folder, and pick the folder. Every file in it goes into a first commit.
3. Write some more, open Knot again, and commit what changed, as below.
4. On another computer of the network, press Clone a repository, and pick yours. That computer now has the same files, and commits to the same history.

## The window

The repository and its branch, main, are along the top, with Pull and Refresh. Down the left are two tabs, Changes and History. On the right is what changed in the file you picked, or what the commit you picked saved, as a tree of its folders.

{{table}} shows the parts of the window.

Table: Part of the window

| Part | What it does |
| --- | --- |
| Repository | The name of the working copy, with its path. Open its menu to switch to another working copy of this computer, to pick Another repository to clone, or to add a folder that already is one. The window remembers the last 8 working copies. |
| Pull | Writes the repository's newest files into the working copy, each file that differs. |
| Refresh | Asks the KnotHub for the state again. |
| Changes | Lists the files the working copy changed, by their paths, each with a mark: new file, modified or deleted. A tick on a row says that the file goes into the next commit. |
| Summary and Description | The message of the commit. The summary is required. |
| Commit button | Reads "Commit 3 files to main", with the number of ticked files. It saves them as one commit. |
| History | Lists the commits, newest first, each with its message, its author, its time and how many files it saved. |
| Comparison | The lines of the file you picked that changed: a plus sign for an added line, a minus sign for a removed line, and plain lines that did not change. |
| Status line | At the bottom: the KnotHub you are on, and the answer to the last thing you did. |

## Committing

1. Press Changes, and read the list of changed files. Every file starts ticked.
2. Click the tick of a file to leave it out of the commit, or to put it back.
3. Click a file's name to see what changed in it.
4. Type a Summary, and a Description if you want one.
5. Press the Commit button.
6. Read the answer, such as `Committed 3 files as r12`.

A commit goes to the hub at once. The hub holds the only copy of the history. Knot reads the files from the system disk of the computer you are at, not from text in the window, so the hub keeps what the machine really holds: save your files in the editor first. Files that a build writes, in the folders bin and obj, are not source and stay out of a repository.

When somebody else has committed to the same repository, press Pull to bring their files. Pull never writes over your work: while a file has changes you did not commit, it brings nothing and names the file. Commit it first, then pull.

## History

Press History to list the commits. Click a commit to see the files it saved, each marked as new, modified or deleted, and click one of those files to see its lines.

## Making a repository, and cloning one

A machine with no working copy yet offers three buttons. Make a repository of a folder asks you for a folder, and puts every file of it in a first commit; the repository takes the folder's name. The KnotHub refuses it when it already keeps a repository with that name. Add a folder that is already one opens a folder that already is a working copy. Clone a repository lists the repositories of the KnotHub, with their commits. Filter the list, pick one, give a local path, which starts as a folder with the repository's name inside the folder progs, and press Clone. Knot brings the whole tree of the repository into that folder, which has to be new or empty.

Table: Answers on the status line

| Answer | When you see it |
| --- | --- |
| `No computer` | The window is not on a computer. |
| `No system disk` | The computer has no system disk. |
| `No file is ticked` | The commit had no file in it. |
| `Nothing changed since the last commit` | The ticked files have the text the hub already holds. |
| `Committed <n> files as r<number>` | The commit was saved. |
| `Pulled <n> files into <folder>` | Pull wrote the files that differed. |
| `Not pulled: your changes to <file> are not committed` | Pull would write over your work. Commit it, then pull. |
| `Cloned <name> into <folder>` | Clone brought the repository. |
| `<folder> already holds files; a repository is cloned into a new folder or an empty one` | Pick another folder for the clone. |
| `Made the repository <name> of <n> files` | The folder became a repository. |
| `The KnotHub already keeps a repository called <name>` | You made a repository with a name that is taken. Rename the folder, or clone the one there. |
| `The KnotHub keeps no repository called <name>` | You cloned a name the hub does not hold. |
| `Not enough free space` | Pull or Clone could not write: the disk is full. |
| `Could not write <file>` | Pull or Clone failed for another reason. |
| `The KnotHub holds as many files as it can` | The hub has no room for the new files. |
| `That KnotHub's network does not let this one send to it` | The hub belongs to a network yours is federated with, and you may only read it. |

## At the prompt

Once Knot is installed, the prompt has the knot command too. It works a file at a time, and it can bring back an old revision of a file you pushed with it:

Table: The knot command

| Command | What it does |
| --- | --- |
| `knot push <file> -m <message>` | Saves the file as a new revision, with the message. |
| `knot pull <file> [revision]` | Writes the file's newest revision here, or the one with that number. |
| `knot log [file]` | Lists the revisions of the file, newest first, or the last 20 of the whole repository. |
| `knot status` | Says which KnotHub you are on, and lists each file it keeps with its number of revisions. |

The command keeps a file by its name alone, with no folder, so it is a history of its own beside the window's repositories: use one or the other for a file. knot pull does not write over a file with changes you never pushed. Delete it or push it first.

## Revisions and the comparison

A commit's number counts up across the whole KnotHub, and a number is never reused while the hub lives. A file that is new in a commit is compared with empty text, so every line of it shows as added.

The comparison runs line by line, in reading order. A line that both versions share is shown as it is. A line only in the older version is removed, and a line only in the newer version is added. It does not search for the smallest set of changes, so it can show more lines than that.

Table: Limits

| Limit | Value |
| --- | --- |
| Revisions kept per file | 64 revisions |
| Files in one KnotHub, all its repositories together | 256 files |
| Files the window lists as changed, and one commit may carry | 64 files |
| Commits the History lists | 64 commits |
| Lines of a comparison | 128 lines |
| Path in the window | 160 characters |
| Message | 256 characters |

> [!WARNING] When a file already has 64 revisions, its next commit drops the oldest one, and nothing tells you so.

> [!DEFINE] Knot
> The desktop program that saves the commits of a folder and shows what changed between them.

> [!DEFINE] Repository
> The store of every file and every revision that one KnotHub keeps for a folder.

> [!DEFINE] Revision
> One saved state of one file in the repository, with its author, its message and the time it was saved.

> [!DEFINE] Diff
> The list of lines that changed between a revision and the revision before it.

## If something goes wrong

> [!PROBLEM] The Commit button is grey.
> Tick at least one changed file and type a Summary. It is also grey while no KnotHub answers.

> [!PROBLEM] Commit says No system disk.
> Put a system disk in the computer. Knot reads files from it.

> [!PROBLEM] Commit says Nothing changed since the last commit.
> The ticked files have the same text as the hub's newest revision. Save your file in the editor, or change it, and commit again.

> [!PROBLEM] Pull says that your changes are not committed.
> Commit the file it names, then pull again. To throw your changes away, delete the file and pull.

> [!PROBLEM] Pull or Clone says Not enough free space.
> The system disk is full. Free some space on it, then try again.

> [!PROBLEM] The window says No KnotHub reaches this network.
> No Server with KnotHub is running. See the KnotHub entry ([](jsc:knothub_service)).

> [!PROBLEM] Commit says that the KnotHub's network does not let this one send to it.
> The KnotHub belongs to another network, whose port does not let yours send. See the KnotHub entry ([](jsc:knothub_service)).

> [!SEE] jsc:knothub_service, jsc:sigma_projects
