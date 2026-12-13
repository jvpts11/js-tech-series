---
section: wifi_prompt_tools
order: 521
---
# Frames: netsh wlan

Do Frames 7 em diante, o contexto wlan do netsh lista as Wi-Fi e conecta uma. Ele só conecta uma Wi-Fi de que o computador guarda um perfil: conecte uma nova uma vez pelo ícone de rede da bandeja, digitando a sua chave, e o netsh a conecta daí em diante. No Frames XP, o netsh não conhece o wlan, e você usa a bandeja.

Table: Os verbos do wlan

| Digitado | O que faz |
| --- | --- |
| `netsh wlan show networks` | Lista as Wi-Fi ao alcance, com como cada uma é protegida. |
| `netsh wlan show profiles` | Lista as Wi-Fi de que o computador guarda um perfil. |
| `netsh wlan show interfaces` | Diz se a placa está numa Wi-Fi, em qual, e o seu sinal. |
| `netsh wlan connect name=<nome>` | Conecta uma Wi-Fi de que o computador guarda um perfil. |

```command
id: jsc:command/frames/netsh
```

O MC-DOS não tinha Wi-Fi: dê um cabo ao computador dele.

> [!SEE] jsc:wifi_verbs, jsc:wifi_join_frames7
