---
section: prompt_programs_and_network
order: 248
---
# Verbos de Wi-Fi: netsh wlan

Um computador com placa Wi-Fi entra na rede por um access point em vez de um cabo ([](jsc:wireless)). Ele só entra numa rede Wi-Fi que você escolheu; no Frames você a escolhe pelo ícone de rede da bandeja, que pede a chave de rede na primeira vez. Daí em diante o computador guarda um perfil dessa rede e entra nela sozinho sempre que ela está ao alcance.

O netsh é o shell de rede do Frames, a partir do XP. O contexto wlan dele veio com o Frames 7: no XP, o netsh diz que não conhece o wlan, e o caminho é a bandeja.

> [!DEFINE] Perfil
> O que o Frames guarda de uma rede Wi-Fi em que já entrou: o nome e a chave.

A {{table}} mostra os verbos do wlan.

Table: Os verbos do wlan

| Verbo | O que faz |
| --- | --- |
| `netsh wlan show networks` | Lista as redes ao alcance, com a segurança de cada uma. |
| `netsh wlan show profiles` | Lista as redes de que o computador guarda perfil. |
| `netsh wlan show interfaces` | Diz se a placa está numa rede, em qual, e o sinal. |
| `netsh wlan connect name=<rede>` | Entra numa rede de que o computador guarda perfil. |

Uma rede nova para o computador não tem perfil, por isso o netsh wlan connect diz que não há perfil para ela, como no Frames de verdade. Entre nela uma vez pela bandeja, e o netsh entra daí em diante.

```command
id: jsc:command/frames/netsh
```

## Se algo der errado

> [!PROBLEM] O netsh diz Não há nenhuma interface sem fio no sistema.
> O computador não tem placa Wi-Fi. Ponha uma nos slots de expansão dele ([](jsc:wireless)).

> [!PROBLEM] O netsh diz Não há perfil atribuído à interface especificada.
> O computador nunca entrou nessa rede. Entre nela pelo ícone de rede da bandeja, digitando a chave.

> [!SEE] jsc:wireless, jsc:network_verbs
