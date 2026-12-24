---
section: wifi_prompt_tools
order: 521
---
# Frames: o netsh wlan

Também dá para entrar no Wi-Fi pelo Prompt de Comando. Do Frames 7 em diante, o contexto wlan do netsh lista os Wi-Fi e entra num deles. Só que ele só entra num Wi-Fi de que o computador já guarda um perfil. Então, num Wi-Fi novo, entre uma vez pelo ícone de rede do lado do relógio, digitando a chave, e daí em diante o netsh também consegue. No Frames XP, o netsh não conhece o wlan, e o jeito é usar o ícone.

Table: Os verbos do wlan

| O que você digita | O que faz |
| --- | --- |
| `netsh wlan show networks` | Lista os Wi-Fi ao alcance, e como cada um é protegido. |
| `netsh wlan show profiles` | Lista os Wi-Fi de que o computador guarda um perfil. |
| `netsh wlan show interfaces` | Diz se a placa está num Wi-Fi, em qual deles, e como está o sinal. |
| `netsh wlan connect name=<nome>` | Entra num Wi-Fi de que o computador guarda um perfil. |

```command
id: jsc:command/frames/netsh
```

O MC-DOS nunca teve Wi-Fi: ligue o computador por cabo.

> [!SEE] jsc:wifi_verbs, jsc:wifi_join_frames7
