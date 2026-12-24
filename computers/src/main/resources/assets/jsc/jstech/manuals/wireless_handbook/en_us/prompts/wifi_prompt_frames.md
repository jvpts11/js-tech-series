---
section: wifi_prompt_tools
order: 521
---
# Frames: netsh wlan

You can join the Wi-Fi from the Command Prompt too. From Frames 7 on, netsh's wlan context lists the Wi-Fi and joins one. It joins only a Wi-Fi the computer keeps a profile of: join a new one once from the network icon of the tray, typing its key, and netsh joins it from then on. On Frames XP, netsh does not know wlan, and you use the tray.

Table: The wlan verbs

| Typed | What it does |
| --- | --- |
| `netsh wlan show networks` | Lists the Wi-Fi in reach, with how each is secured. |
| `netsh wlan show profiles` | Lists the Wi-Fi the computer keeps a profile of. |
| `netsh wlan show interfaces` | Says whether the card is on a Wi-Fi, which one, and its signal. |
| `netsh wlan connect name=<name>` | Joins a Wi-Fi the computer keeps a profile of. |

```command
id: jsc:command/frames/netsh
```

MC-DOS had no Wi-Fi: give its computer a cable.

> [!SEE] jsc:wifi_verbs, jsc:wifi_join_frames7
