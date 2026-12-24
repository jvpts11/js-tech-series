---
section: the_editors
order: 277
---
# vi

vi is the editor that comes with FreeBSD, OpenBSD, NetBSD, UNIX System V, Solarix and PK-UX, so on those systems you can edit a file at once, with nothing to install. It is the same engine as [Vim](jsc:vim): the same keys, the same modes and the same colon commands. Read that page to use it.

1. Type vi and the name of a file, as in vi notes.txt.
2. Press i, and type your text.
3. Press [[Esc]], type :wq and press [[Enter]] to save the file and leave.

What differs is how it looks and what it says. vi keeps no name row of its own: its bottom row shows only the messages below, so there is no file name and no -- INSERT -- text to tell you which mode you are in. When you are not sure, press [[Esc]]: you are in normal mode. It shows no colour either.

The system decides which vi you get. UNIX System V has the original, with its own words. The others have nvi.

> [!DEFINE] nvi
> The version of vi that the BSDs made for themselves, with the same keys.

{{table}} shows the words of each.

Table: The words of each vi

| When | nvi | UNIX System V |
| --- | --- | --- |
| You open a file that exists | `hello.txt: unmodified: line 1` | `"hello.txt" 3 lines, 42 characters` |
| You open a file that does not exist yet | `hello.txt: new file: line 1` | `"hello.txt" [New file]` |
| You write the file with :w | `hello.txt: 3 lines, 42 characters` | `"hello.txt" 3 lines, 42 characters` |

The numbers count the lines and the characters of the text. In this example, the file has 3 lines and 42 characters.

```command
id: jsc:command/freebsd/vi
```

## If something goes wrong

> [!PROBLEM] You type vi and the prompt says the command is not found.
> Linux, Quince's systems, MC-DOS and Frames have no vi. Install [vim](jsc:vim) there.

> [!PROBLEM] What you type does not appear in the text.
> You are in normal mode, where a letter is a command. Press i, then type.

> [!PROBLEM] The bottom row says E37: no write since last change (add ! to override).
> Type :w to save, then :q. Or type :q! to leave without saving.

> [!SEE] jsc:vim, jsc:the_systems
