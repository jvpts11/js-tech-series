---
section: wifi_program_uses
order: 525
---
# O que um programa em Sigma lê

O seu programa lê a Wi-Fi da máquina pelo Wireless, um tipo embutido de System.Machine que veio com o Sigma# 3: se a máquina se conectou, por qual ponto de acesso, em que padrão, com que velocidade e com que força ({{table}}).

Table: Os membros do Wireless

| Membro | O que dá |
| --- | --- |
| `Wireless.Joined` | Sim quando a máquina está na sua rede por um ponto de acesso. |
| `Wireless.AccessPoint` | O nome do ponto de acesso, como a sua rede o lista. |
| `Wireless.Standard` | O padrão da placa de Wi-Fi da máquina, como 802.11n. |
| `Wireless.Speed` | Quantos itens por tick a conexão leva. |
| `Wireless.Signal` | A força do ponto de acesso onde a máquina está. |

Uma máquina num cabo de dados não se conectou por Wi-Fi, mesmo com uma placa nela: o cabo a leva. O Livro do Sigma dá cada membro por inteiro ([](jsc:wireless_library)).

> [!SEE] jsc:wireless_library, jsc:wifi_reach_and_speed
