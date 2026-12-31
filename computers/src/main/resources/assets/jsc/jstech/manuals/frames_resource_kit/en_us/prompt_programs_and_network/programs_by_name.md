---
section: prompt_programs_and_network
order: 249
---
# Opening programs by their names

At the Command Prompt you open a program in its window by the name of the file it runs from, as the Run box of the Start menu does: taskmgr opens the Task Manager beside the prompt, notepad the editor. The window opens on the desktop, and the prompt stays where it was. It saves you looking for a tool in the menus, and it works where the menus do not say the tool's name.

{{table}} shows the names. Each is there only on the editions that have the program, and only while the program is on the computer: Paint, for one, has to be installed first ([](jsc:software_verbs)).

Table: The names, and what they open

| Name | What it opens | From |
| --- | --- | --- |
| `taskmgr` | The Task Manager ([](jsc:task_manager)) | Frames XP |
| `diskmgmt.msc` | Disk Management ([](jsc:prompt_partitions)) | Frames XP |
| `devmgmt.msc` | The Device Manager ([](jsc:device_manager)) | Frames XP |
| `services.msc` | Services ([](jsc:services)) | Frames XP |
| `eventvwr` | The Event Viewer ([](jsc:event_viewer)) | Frames XP |
| `wf.msc` | Frames Firewall with Advanced Security ([](jsc:firewalls)) | Frames 7 |
| `control` | The settings | Frames 95 |
| `explorer` | The file manager | Frames 95 |
| `calc` | The calculator | Frames 95 |
| `notepad` | The editor | Frames 95 |
| `mspaint` | Paint, once installed | Frames 95 |

For any other program, type run and the name you read under its icon, such as run Calculator. run alone lists the programs it can open.

```command
id: jsc:command/frames/taskmgr
```

```command
id: jsc:command/frames/diskmgmt.msc
```

```command
id: jsc:command/frames/devmgmt.msc
```

```command
id: jsc:command/frames/eventvwr
```

```command
id: jsc:command/frames/control
```

```command
id: jsc:command/frames/explorer
```

```command
id: jsc:command/frames/calc
```

```command
id: jsc:command/frames/notepad
```

```command
id: jsc:command/frames/mspaint
```

## Megashell and MC-DOS mode

Megashell is the second shell of Frames, from Frames 7 on, with its own commands, called cmdlets, and its own scripts. Type megashell, and the same window becomes a Megashell; exit brings you back to the Command Prompt. Megashell runs the prompt's commands too.

```command
id: jsc:command/frames/megashell
```

Frames 95 can restart in MC-DOS mode, from its Shut Down window ([](jsc:shutting_down)). It then stays at MC-DOS's own prompt, with no desktop, until you type win, which starts the machine again into Frames.

```command
id: jsc:command/frames/win
```

## If something goes wrong

> [!PROBLEM] The prompt does not know the name.
> This edition of Frames does not have that program, or the program is not installed. Look for it in the Start menu ([](jsc:start_menus)).

> [!PROBLEM] run says: "No such program: NAME (type 'run' to list them)"
> The name is not written as the desktop shows it. Type run alone, and copy the name from the list.

> [!SEE] jsc:software_verbs, jsc:frames_program_list
