---
section: openbsd_debugger
order: 417
---
# When the system panics: ddb

A kernel panics when it meets something it cannot go on from: a program that asks for memory the machine no longer has, a part that fails. Where another system starts over, OpenBSD stops in its debugger, ddb, and waits at the ddb> prompt. It never starts over by itself: you read what happened, and then you start it over.

```drawing jsc:crash 97 OpenBSD stopped in ddb, after a program asked for more memory than there was.
{"system":"jsc:openbsd","cause":"memory","program":"make","zoom":2}
```

> [!DEFINE] Panic
> A kernel stopping because it cannot go on, at once, with the reason on the screen.

Table: What ddb takes

| Command | What it shows |
| --- | --- |
| `show panic` | What the kernel stopped on. |
| `trace` | Where it was when it stopped; `bt` is the same. |
| `ps` | The processes that were running. |
| `boot reboot` | Starts the computer over. |

1. Type show panic, and note the line it gives.
2. Type ps to see which program was running.
3. Type boot reboot to start the computer over.
4. Fix what the panic named, such as the memory the machine needs ([](jsc:memory)).

> [!SEE] jsc:openbsd_first_login, jsc:memory
