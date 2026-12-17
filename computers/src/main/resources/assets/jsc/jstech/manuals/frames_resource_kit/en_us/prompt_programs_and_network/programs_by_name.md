---
section: prompt_programs_and_network
order: 249
---
# Opening programs by their names

At the Command Prompt you open a program in its window by the name of the file it runs from, as the Run box of the Start menu does: taskmgr opens the Task Manager beside the prompt, notepad the editor. The window opens on the desktop; the prompt stays where it was.

| Name | What it opens |
| --- | --- |
| `taskmgr` | The Task Manager |
| `diskmgmt.msc` | Disk Management |
| `devmgmt.msc` | The Device Manager |
| `control` | The settings |
| `explorer` | The file manager |
| `calc` | The calculator |
| `notepad` | The editor |
| `mspaint` | Paint |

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

Megashell is the second shell of Frames, with its cmdlets and its own scripts. You start it in the same window with megashell, and exit brings you back to the Command Prompt. Frames 95 restarted in MC-DOS mode stays at its prompt until you type win, which starts the machine again into Frames.

```command
id: jsc:command/frames/megashell
```

```command
id: jsc:command/frames/win
```

> [!SEE] jsc:software_verbs
