---
section: help_at_the_prompt
order: 283
icon: jsc:guide_to_operations
---
# info and its keys

info is how you read every manual of the series on a Linux computer, in the terminal, with no book in your inventory. Where man shows one page, info shows the manuals as linked screens. Each chapter, section and entry of a manual is a node, and the commands of this computer sit beside them.

It comes with every Linux distribution, and is on no other system. info takes the whole terminal, as the help screens do. Press q to leave it and get your prompt back.

## Using info

1. Type info and press [[Enter]] to open the directory, the list of every manual and command.
2. Press [[Tab]] to pick a link, then [[Enter]] to follow it. A click of the mouse does both.
3. Press l to go back to the node you came from, and d to return to the directory.
4. Press q to leave info.

If you know what you want, type its name after info, such as info graphics-cards, and it opens there. The name is an entry's, a manual's or a command's.

{{table}} shows the keys.

Table: Keys in info

| Key | What it does |
| --- | --- |
| `q` | Quits info. |
| `n, p` | Go to the next node, or to the previous one. |
| `u` | Goes to the node above this one. |
| `t` | Goes to the top node of the manual. |
| `d` | Goes to the directory of every manual. |
| `l` | Goes back to the node you read last. |
| `h` | Shows the keys. |
| `m` | Asks for a menu item by its name, or the beginning of it. Press Enter after it. |
| `s or /` | Asks for a search text, which Enter runs; Escape or Ctrl+G cancels. |
| `Space, Page Down` | Move one screen down. |
| `Backspace, Page Up` | Move one screen up. |
| `Up, Down` | Move one line. |
| `Tab, Shift+Tab` | Pick the next or the previous link. |
| `Enter` | Follows the picked link. |

```command
id: jsc:command/linux/info
```

> [!DEFINE] node
> One piece of an info manual, a chapter, a section or an entry, read as one screen.

## If something goes wrong

> [!PROBLEM] The shell does not find info.
> info is on Linux only. Use man <command> on the other Unix systems, or help <command> on MC-DOS, MC-NET and Frames.

> [!PROBLEM] The foot says "No menu item", a name and "in node", after you press m.
> No menu item of this node begins with that name, and no node is called so. Check the spelling, or pick a link with Tab.

> [!PROBLEM] The foot says "No 'Next' pointer for this node.", or the same for Prev or Up.
> This node has no neighbour in that direction. Use n, p, u or l to go somewhere else.

> [!PROBLEM] The foot says "No previous nodes."
> You have not read another node yet, so there is nothing to go back to. Read a node with n first.

> [!PROBLEM] The foot says "Search failed:" and the text you searched for.
> The text is not in this manual. Try a shorter word, or open another manual from the directory and search there.

> [!SEE] jsc:man_pages, jsc:help_command
