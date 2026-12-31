---
section: the_editors
order: 274
---
# Editors at the prompt

A file holds text: a note, a setting or a program. To change the text you need an editor. At the prompt, the editor takes over the whole screen while you work, and gives the screen back when you leave, so it works on a computer with no desktop, and over ssh on one in another room. A desktop has an editor of its own, in a window ([](jsc:desktop_program_names)).

Four editors take the screen: [vim](jsc:vim), [emacs](jsc:emacs), [vi](jsc:vi) and [ee](jsc:ee). Each one has its own keys, and its page lists them. In all of them the arrow keys move the caret.

> [!DEFINE] Caret
> The cursor in the text: the place where the next letter goes.

{{table}} shows which ones your system has.

Table: Editors and the systems they run on

| Editor | Systems it runs on | Comes with the system |
| --- | --- | --- |
| `vim` | MC-DOS, Frames and every Unix system | No, you install it |
| `emacs` | MC-DOS, Frames and every Unix system | No, you install it |
| `vi` | FreeBSD, OpenBSD, NetBSD, UNIX System V, Solarix and PK-UX | Yes |
| `ee` | FreeBSD | Yes |

Which one to pick? ee is the easiest, because its keys are written on the screen, but only FreeBSD has it. Emacs types like any window of a desktop, and compiles a program without leaving it. Vim and vi ask you to learn their modes first, and repay it with speed.

Linux and Quince's systems come with none of the four, so install one first: vim or emacs, by its name from the Mirror, as in apt install vim, or from its floppy with install vim ([](jsc:software_commands)). They are programs of the Vintage era, found in its abandoned buildings or sold by a Programmer ([](jsc:programs)).

```table
{"caption": "Free disk space needed to install an editor", "heads": ["Editor", "Free disk space needed"], "rows": [[{"literal": "vim"}, {"amount": 8, "unit": "MB"}], [{"literal": "emacs"}, {"amount": 24, "unit": "MB"}]]}
```

## Opening a file

You start an editor by typing its name, a space, and the name of the file. The file does not have to exist. The editor opens an empty file under that name, and the file is made when you first save it.

1. Type the name of the editor, a space and the name of the file, as in vim notes.txt, then press [[Enter]].
2. Write or change the text, with the keys of that editor.
3. Save the file, then leave the editor with that editor's keys.
4. Back at the prompt, type cat and the name of the file to see what it holds.

## If something goes wrong

> [!PROBLEM] The prompt says "bash: vim: command not found" and "type 'help' to list commands".
> The editor is not installed on this computer. Install it ([](jsc:software_commands)), then type its name again. FreeBSD says it as "vim: not found. Try: apropos <word>, or man intro".

> [!PROBLEM] You type ee or vi, and the prompt says the command is not found.
> ee comes only with FreeBSD, and vi only with the BSDs, UNIX System V, Solarix and PK-UX. On other systems, install vim or emacs.

> [!PROBLEM] You type the name of an editor and nothing else, and the prompt says "usage: vim <file>".
> Type the name of a file after the editor's name, with a space between them.

> [!PROBLEM] The editor does not let you out.
> Every editor has its own way. In vim and vi, press Esc, type :q! and press Enter. In Emacs, press Ctrl+X and then Ctrl+C. In ee, press Esc and then Enter twice.

> [!SEE] jsc:programs, jsc:the_systems
