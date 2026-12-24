---
section: help_at_the_prompt
order: 284
icon: jsc:guide_to_operations
---
# The listcmd command

listcmd lists everything this computer can run: its commands, whichever system they belong to, and the programs installed on it. It prints one list, and nothing is hidden from it. The word is the same on every system, so you need not remember which one has help and which has apropos.

Normally listcmd does not exist, because each system teaches its own commands in its own way. The server owner can switch it on for every computer, if you would rather read one list.

## Turning it on

In the game, an operator of the server types this in the chat. In your own world, you can when cheats are on:

1. Press [[T]] to open the chat.
2. Type /jstech config set jscomputers-server prompt.list_commands true, and press [[Enter]].
3. At a computer's prompt, type listcmd. It answers with the list.

You can write it in the settings file instead. {{table}} shows where:

Table: Where the switch is

| Setting | Value |
| --- | --- |
| File | `jscomputers-server.toml` |
| Folder | config, in the folder of the game or of the server |
| Section | `[prompt]` |
| Key | `list_commands` |
| Default | `false` |

A copy of the file in the serverconfig folder of a world counts for that world alone, over the one in config.

## Reading the list

The list has two parts:

Table: The two parts of the list

| Heading | What it lists |
| --- | --- |
| `COMMANDS` | One row per command this computer has, with its one-line summary. |
| `PROGRAMS` | One row per installed program, with its name and its id. |

The commands depend on the computer's system, and the programs depend on what is installed on it. When the switch is on, listcmd also appears in the list that help prints, like any other command.

```command
id: jsc:command/linux/listcmd
```

## If something goes wrong

> [!PROBLEM] The shell does not find listcmd.
> The switch is off on this server, so the command does not exist. Ask the server owner to turn it on.

> [!PROBLEM] The list is shorter on one computer than on another.
> Each computer lists only what it has. A program appears under PROGRAMS once it is installed on that computer.

> [!SEE] jsc:help_command, jsc:programs
