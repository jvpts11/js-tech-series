---
section: fed_far_parts
order: 608
---
# Enviando pelo IQL e pelo Sigma

O IQL manda para a outra rede o que a sua guarda. Basta usar o nome dela, do jeito que a aba Federated mostra ({{table}}).

Table: Enviando com o IQL

| Você digita | O que ele manda |
| --- | --- |
| `MOVE ALL TO NETWORK 'Harbour'` | Tudo que a sua rede guarda. |
| `MOVE ALL iron_ingot TO NETWORK 'Harbour'` | Tudo de um item só. |
| `MOVE 64 iron_ingot TO NETWORK 'Harbour'` | Só essa quantidade dele. |

Cada item atravessa numa Operation própria, que só tira os itens do armazenamento quando eles começam a passar, e devolve o que não couber na outra rede.

Um programa em Sigma faz o mesmo com Network.SendTo(network, item, amount) e Network.SendAllTo(network), a partir do Sigma# 3 ([](jsc:operations_library)). Já o Channel.Send leva um valor até os programas das redes federadas com a sua que aceitem recebê-lo, um tick mais tarde para cada fronteira no caminho ([](jsc:messaging_library)).

> [!SEE] jsc:fed_federated_tab, jsc:fed_messages
