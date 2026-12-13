---
section: sharing_knot
order: 499
---
# Knot

Knot is a desktop program that keeps the history of the source you are still writing. A repository is a folder of your computer. Each time you commit, Knot reads the files of the folder from the system disk, saves the ones you ticked as one commit in the network's KnotHub, and numbers the commit r1, r2 and so on. A revision holds one saved state of one file, with its author, its message and the time it was saved.

Knot then shows you what changed, line by line. It works only where a KnotHub is running on the network ([](jsc:knothub_service)). Knot is not a package manager: a package is a finished program handed to others, and Knot keeps the source before that.

## The window

The repository and its branch, main, are along the top, with Pull and Refresh. Down the left are two tabs, Changes and History. On the right is what changed in the file you picked, or what the commit you picked saved, as a tree of its folders.

{{table}} shows the parts of the window.

Table: Part of the window

| Part | What it does |
| --- | --- |
| Repository | The name of the working copy, with its path. Open its menu to switch to another working copy of this computer, to pick Another repository to clone, or to add a folder that already is one. The window remembers the last few working copies. |
| Pull | Writes the repository's newest files into the working copy, each file that differs. |
| Refresh | Asks the KnotHub for the state again. |
| Changes | Lists every file the working copy changed, by its path, each with a mark: new file, modified or deleted. A tick on a row says that the file goes into the next commit. |
| Summary and Description | The message of the commit. The summary is required. |
| Commit button | Reads "Commit" and the number of ticked files. It saves them as one commit. |
| History | Lists the commits, newest first, each with its message, its author, its time and how many files it saved. |
| Comparison | The lines of the file you picked that changed: a plus sign for an added line, a minus sign for a removed line, and plain lines that did not change. |

## Committing

1. Press Changes, and read the list of changed files. Every file starts ticked.
2. Click the tick of a file to leave it out of the commit, or to put it back.
3. Click a file's name to see what changed in it.
4. Type a Summary, and a Description if you want one.
5. Press the Commit button.
6. Read the answer, such as `Committed 3 files as r12`.

A commit goes to the hub at once. The hub holds the only copy of the history. Knot reads the files from the system disk of the computer you are at, not from text in the window, so the hub keeps what the machine really holds. Files that a build writes, in the folders bin and obj, are not source and stay out of a repository.

## History

Press History to list the commits. Click a commit to see the files it saved, each marked as new or changed, and click one of those files to see its lines.

## Making a repository, and cloning one

A machine with no working copy yet offers three buttons. Make a repository of a folder asks you for a folder, and puts every file of it in a first commit named after the folder. The KnotHub refuses it when it already keeps a repository with that name. Add a folder that is already one opens a folder that already is a working copy. Clone a repository lists the repositories of the KnotHub, with their commits. Filter the list, pick one, give a local path, which starts as a folder with the repository's name inside the folder progs, and press Clone. Knot brings the whole tree of the repository into that folder.

Table: Answers on the status line

| Answer | When you see it |
| --- | --- |
| `No computer` | The window is not on a computer. |
| `No system disk` | The computer has no system disk. |
| `No file is ticked` | You pressed Commit with nothing ticked. |
| `Nothing changed since the last commit` | The ticked files have the text the hub already holds. |
| `Committed <n> files as r<number>` | The commit was saved. |
| `Pulled <n> files into <folder>` | Pull wrote the files that differed. |
| `Cloned <name> into <folder>` | Clone brought the repository. |
| `Made the repository <name> of <n> files` | The folder became a repository. |
| `The KnotHub keeps no repository called <name>` | You cloned a name the hub does not hold. |
| `Not enough free space` | Pull or Clone could not write: the disk is full. |
| `Could not write <file>` | Pull or Clone failed for another reason. |
| `The KnotHub holds as many files as it can` | The hub has no room for the new files. |

## Revisions and the comparison

A commit's number counts up across the whole KnotHub, and a number is never reused while the hub lives. A file that is new in a commit is compared with empty text, so every line of it shows as added.

The comparison runs line by line, in reading order. A line that both versions share is shown as it is. A line only in the older version is removed, and a line only in the newer version is added. It does not search for the smallest set of changes, so it can show more lines than that.

Table: Limits

| Limit | Value |
| --- | --- |
| Revisions kept per file | 64 revisions |
| Files in one KnotHub | 256 files |
| Files one commit may carry | 64 files |
| Files read from a working copy | 128 files |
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

> [!PROBLEM] Commit says No system disk.
> Put a system disk in the computer. Knot reads files from it.

> [!PROBLEM] Commit says No file is ticked.
> Click the tick of at least one changed file, and type a Summary.

> [!PROBLEM] Commit says Nothing changed since the last commit.
> The ticked files have the same text as the hub's newest revision. Change a file and commit again.

> [!PROBLEM] Pull or Clone says Not enough free space.
> The system disk is full. Free some space on it, then try again.

> [!PROBLEM] The window says No KnotHub reaches this network.
> No Server with KnotHub is running. See the KnotHub entry ([](jsc:knothub_service)).

> [!PROBLEM] Commit says that the KnotHub's network does not let this one send to it.
> The KnotHub belongs to another network, whose port does not let yours send. See the KnotHub entry ([](jsc:knothub_service)).

> [!SEE] jsc:knothub_service, jsc:sigma_projects
