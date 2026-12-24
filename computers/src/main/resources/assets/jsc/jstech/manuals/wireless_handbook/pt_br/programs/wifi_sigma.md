---
section: wifi_program_uses
order: 525
---
# O que um programa em Sigma lê

Um programa consegue saber se o computador dele está no Wi-Fi e se a conexão está boa, para avisar você ou para esperar antes de copiar algo grande. Ele lê isso pelo Wireless, um tipo do System.Machine que veio com o Sigma# 3: se a máquina entrou, por qual access point, em qual padrão, com que velocidade e com quanto sinal ({{table}}).

Table: Os membros de Wireless

| Membro | O que ele dá |
| --- | --- |
| `Wireless.Joined` | Sim, quando a máquina está na rede por um access point. |
| `Wireless.AccessPoint` | O nome do access point, como aparece na rede. |
| `Wireless.Standard` | O padrão da placa Wi-Fi da máquina, como 802.11n. |
| `Wireless.Speed` | Quantos itens por tick a conexão leva. |
| `Wireless.Signal` | A força do access point no lugar em que a máquina está. |

Uma máquina ligada por cabo de dados não conta como estando no Wi-Fi, mesmo com uma placa nela, porque quem leva a conexão é o cabo. O Livro do Sigma explica cada membro por completo ([](jsc:wireless_library)).

> [!SEE] jsc:wireless_library, jsc:wifi_reach_and_speed
