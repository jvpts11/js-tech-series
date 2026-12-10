---
section: openbsd_boot_steps
order: 404
---
# The boot> prompt

OpenBSD starts through its own boot prompt. After the computer's self test, its first lines say what it probed (the memory below a megabyte and above it, the disks it found) and its version, and then it waits at boot> for five seconds, without counting, before it starts the system by itself.

```drawing jsc:boot_loader 97 The boot> prompt, waiting.
{"system":"jsc:openbsd","name":"puffy","zoom":2}
```

Press any key in those seconds, and it waits for you instead ({{table}}).

Table: What boot> takes

| Typed | What it does |
| --- | --- |
| Enter, or `boot` | Starts the system now. |
| `reboot` | Starts the computer over. |

OpenBSD's boot reaches no firmware: to open the computer's setup, start the computer over and press its key during the self test ([](jsc:firmware)).

> [!SEE] jsc:openbsd_boot_log, jsc:starting_a_computer
