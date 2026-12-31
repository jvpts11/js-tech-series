---
section: help_at_the_prompt
order: 281
icon: jsc:guide_to_operations
---
# The man command

man shows the manual page of a command: what it does, how you type it and its options. It works on every Unix system, and comes with it. On MC-DOS, MC-NET and Frames, use help instead ([](jsc:help_command)).

When the manuals of the series hold a page for the command, such as those of this book, man opens that page in the pager, which shows it a screen at a time. When they hold none, man prints the command's own page on the terminal, under its name in capitals, such as LS(1).

On every Unix but the Linuxes, from UNIX System V and the BSDs to Solarix, PK-UX and Quince OS X, man also reads the other entries of the manuals, by name. An entry named by its last part, such as graphics-cards, opens in the pager as a page of section 7. The entry on graphics cards is one of them ([](jsc:graphics_cards)). On Linux, info reads those ([](jsc:info_keys)).

## Using man

1. Type man and a command's name, such as man ls.
2. Read the page, then press q to return to the prompt.
3. On a Unix that is no Linux, type man graphics-cards to read the entry on graphics cards.

{{table}} shows the keys that move you through a page.

Table: Keys in the pager

| Key | What it does |
| --- | --- |
| `Space` | Moves one page down. |
| `b` | Moves one page up. |
| `j or Down` | Moves one line down. |
| `k or Up` | Moves one line up. |
| `Page Down, Page Up` | Moves one page in either direction. |
| `g or Home` | Goes to the top of the page. |
| `G or End` | Goes to the end of the page. |
| `/` | Starts a search for the text you type. Press Enter to run it. |
| `n` | Finds the next match of the search. |
| `q or Escape` | Gives the terminal back. |

The line at the foot shows the page's name with (7), the line you are on, and "(press q to quit)".

When you type a word after man, it looks for a match in the order of {{table}}, and stops at the first one it finds.

Table: The order man follows

| Step | What man shows |
| --- | --- |
| A command of this system, with a page in the manuals | That page, opened in the pager. |
| A command of this system, with no page in the manuals | The command's own page, printed on the terminal in capitals, such as LS(1). |
| A topic, such as intro | The topic's page, printed on the terminal as INTRO(1). |
| An entry of the manuals, on UNIX System V and the BSDs | The entry, opened in the pager. |
| Nothing of these | "No manual entry for" and the word you typed. |

FreeBSD, OpenBSD, NetBSD, Solarix and PK-UX have the topic intro, the introduction to the commands. OpenBSD has afterboot too, what to do on a new machine.

```command
id: jsc:command/linux/man
```

> [!DEFINE] section
> The number in brackets after a page's name: (1) for a command, and (7) for a manual entry.

> [!DEFINE] pager
> A screen that shows a long text one screenful at a time, with keys to move through it.

## If something goes wrong

> [!PROBLEM] The reply is "No manual entry for graphics-cards" on Linux.
> On Linux, man reads only commands. Read the entry with info ([](jsc:info_keys)) instead.

> [!PROBLEM] The reply is "No manual entry for graphics".
> Type the whole name, graphics-cards. A part of the name finds nothing.

> [!PROBLEM] The reply is "What manual page do you want?".
> You typed man with no name. Type man and a command's name, such as man ls.

> [!PROBLEM] The hint under it suggests "man intro", and that gives "No manual entry for intro".
> Linux, UNIX System V and Quince's systems have no such topic. Use help or apropos there.

> [!PROBLEM] On OpenBSD, the shell does not find man.
> The man set was left out when the system was installed ([](jsc:openbsd_installer)).

> [!SEE] jsc:whatis_and_apropos, jsc:info_keys, jsc:graphics_cards
