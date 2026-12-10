---
section: fed_far_parts
order: 608
---
# Mandando pelo IQL e pelo Sigma

O IQL manda o que a sua rede guarda para o outro lado, nomeando a rede como a aba Federated a nomeia ({{table}}).

Table: Mandando com IQL

| Digitado | O que manda |
| --- | --- |
| `MOVE ALL TO NETWORK 'Harbour'` | Tudo o que a sua rede guarda. |
| `MOVE ALL iron_ingot TO NETWORK 'Harbour'` | Tudo de um item. |
| `MOVE 64 iron_ingot TO NETWORK 'Harbour'` | Essa quantidade dele. |

Cada item atravessa como uma Operation própria, que tira os itens do armazenamento só quando começa a atravessar, e devolve o que a rede do outro lado não tem espaço para guardar.

Um programa em Sigma pede o mesmo com Network.SendTo(network, item, amount) e Network.SendAllTo(network), a partir do Sigma# 3 ([](jsc:operations_library)). Channel.Send leva um valor aos programas das redes federadas com a sua que a deixam mandar para lá, um tick depois para cada fronteira que atravessa ([](jsc:messaging_library)).

> [!SEE] jsc:fed_federated_tab, jsc:fed_messages
