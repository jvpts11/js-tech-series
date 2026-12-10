---
section: wifi_trouble_messages
order: 527
---
# Cada mensagem, e o que fazer

Cada mensagem aparece como é mostrada, com o que você faz a respeito. Estas são as que uma área de trabalho mostra:

Table: Numa área de trabalho

| Mensagem | O que fazer |
| --- | --- |
| `The password is not right.` | Digite a senha da Wi-Fi de novo; a aba Wireless do Network Manager da rede a mostra. |
| `The network keys do not match.` | O Frames XP pede a chave duas vezes: digite a mesma chave nas duas caixas. |
| `No Wi-Fi networks in reach` | Leve o computador para o alcance de um ponto de acesso, ou ponha um perto dele. |
| `Wi-Fi is off` | Ligue a Wi-Fi com o interruptor da própria lista. |

No prompt, o nmcli e o sistema respondem com estas mensagens:

Table: No prompt

| Mensagem | O que fazer |
| --- | --- |
| `Error: Connection activation failed: Secrets were required, but not provided.` | A senha não é a da Wi-Fi: digite o connect do nmcli de novo com a certa. |
| `Error: No network with SSID ... found.` | Rode nmcli dev wifi list e copie o nome como ele aparece. |
| `There is no wireless interface on the system.` | O computador não tem placa de Wi-Fi: ponha uma. |
| `There is no profile assigned to the specified interface.` | Conecte a Wi-Fi uma vez pela bandeja, digitando a sua chave. |
| `interface wlan0 does not exist` | O computador não tem placa de Wi-Fi: ponha uma. |

Um portátil tem uma mensagem própria:

Table: Num portátil

| Mensagem | O que fazer |
| --- | --- |
| `No Wi-Fi in reach` | Ande até o alcance de um ponto de acesso, ou ponha um perto de você. |

Pôr um ponto de acesso tem as suas duas mensagens ([](jsc:wifi_mounting)).

> [!PROBLEM] Um computador com placa fica fora da rede, e a Wi-Fi dele está na lista.
> Você ainda não a escolheu neste computador, ou a senha mudou: escolha-a de novo e digite a senha.

> [!PROBLEM] O painel de um computador não mostra lista de Wi-Fi.
> O sistema dele não tinha Wi-Fi própria ([](jsc:wifi_network_icon)). Instale um mais novo, ou dê um cabo ao computador.

> [!PROBLEM] Um computador com placa e cabo nunca usa a Wi-Fi.
> O cabo o leva. Tire o cabo se quiser que ele fique na Wi-Fi.

> [!SEE] jsc:wifi_network_icon, jsc:wifi_portable_join
