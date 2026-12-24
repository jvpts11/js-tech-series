---
section: openbsd_boot_steps
order: 406
---
# The first login

The login prompt names the system, the machine and its console, ttyC0. You are logged in as player, and the greeting names the two ways to find your way about.

```session
{"lines": [{"text": "OpenBSD/IA-32 (<hostname>.my.domain) (ttyC0)"}, {"text": ""}, {"text": "login: player"}, {"text": "OpenBSD 7.5 (GENERIC) #79"}, {"text": ""}, {"text": "Welcome to OpenBSD: The proactively secure Unix-like operating system."}, {"text": "  Find a command by what it does:"}, {"text": "    apropos <word>"}, {"text": "  Learn the system:"}, {"text": "    man afterboot"}, {"text": ""}, {"text": "Tip: rcctl ls on lists every service switched on here."}], "look": "jsc:guide/terminal/sh", "title": "OpenBSD"}
```

The prompt is the computer's name and a dollar sign, $, the prompt of an account that is not root, as ksh writes it. apropos and man afterboot are there only when the man set is installed.

1. Type man afterboot to read what to do on a new OpenBSD machine.
2. Type apropos and a word, such as apropos disk, to find the commands that have to do with it.
3. Type rcctl ls on to see what the system runs ([](jsc:openbsd_daemons)).

[[Tab]] finishes the word you are typing: a command, a folder after cd, a daemon after rcctl enable, a package after pkg_add. When several names fit it goes round them, one more press at a time, and they stand under the line with the chosen one marked. [[Shift]]+[[Tab]] goes back and [[Esc]] puts back what you had typed ([](jsc:shell_prompt)).

## If something goes wrong

> [!PROBLEM] The prompt says ksh: man: not found.
> The man set was left out at the installer. Install the system again with it.

> [!SEE] jsc:openbsd_daemons, jsc:finding_help
