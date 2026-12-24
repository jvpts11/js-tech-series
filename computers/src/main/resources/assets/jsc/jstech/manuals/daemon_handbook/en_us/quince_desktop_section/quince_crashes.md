---
section: quince_desktop_section
order: 359
---
# When a Quince system crashes

A Quince system that crashes stops on its page and stays there until you restart the computer. Press Restart on the bomb, or any key; the computer then starts over from its self-test. What was running is lost.

The classic systems show the bomb: a box with a bomb and the words "Sorry, a system error occurred.", with the error's number below. Quince OS 9 also names the program that was running. The later systems show a grey page that asks you to restart, in English, French, German and Spanish.

> [!DEFINE] Bomb
> The box the classic systems crash onto, with the error's number.

```drawing jsc:crash 97 Quince OS 9's bomb, after a program ran out of memory.
{"system":"jsc:quince_os_9","cause":"memory"}
```

Table: The bomb's numbers

| Number | What went wrong |
| --- | --- |
| `25` | The memory ran out. |
| `02` | A part was taken out from under a running program. |
| `01` | Anything else. |

```drawing jsc:crash 97 Quince OS X's page asking you to restart, in four languages.
{"system":"jsc:quince_os_x","cause":"memory"}
```

To keep it from coming back, look at the number. For 25, quit a program before you open the next, or add memory ([](jsc:quince_memory)). For 02, put the part back, and switch the computer off before you take one out.

> [!SEE] jsc:quince_memory
