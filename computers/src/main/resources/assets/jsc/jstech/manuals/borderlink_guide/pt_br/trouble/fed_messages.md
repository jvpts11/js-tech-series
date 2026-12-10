---
section: fed_trouble_parts
order: 613
---
# Cada mensagem, e o que fazer

Uma Operation que atravessa uma linha diz por que parou nos seus detalhes, na aba Operations, e o log do BorderLink diz quando uma linha subiu ou caiu. Aqui está cada mensagem, e o que você faz.

Table: O que uma Operation pela linha diz

| Mensagem | O que fazer |
| --- | --- |
| `... does not let this network ...` | A porta da rede do outro lado não permite. Naquele gateway, ligue o direito para a porta por onde a sua rede entra. |
| `Refused: ... has no room for ... (its storage is full). Nothing was moved; ...` | A rede do outro lado está cheia. Libere espaço lá, ou mande menos. |
| `Refused: ... takes no items from ...: its gateway's port ... does not let it.` | Ligue send para a porta da sua rede, no gateway do outro lado. |
| `this network is federated with no network called ...` | Nomeie a rede como a aba Federated a nomeia. |
| `... is not loaded: waits for its chunks` | Nada a fazer: segue quando os chunks do outro lado carregam. |
| `The line to ... went down: interrupted` | Suba a linha de novo ([](jsc:fed_line_lost)). |
| `... is not reached now: what the order needed from it did not come` | A rede do outro lado saiu; rode o pedido de novo quando a linha voltar. |

> [!PROBLEM] Uma linha fica caída.
> Confira que os dois gateways rodam, com o BorderLink, que o cabo está na porta de uma placa, e que cada placa é tão nova quanto a linha. As duas portas precisam estar ligadas.

> [!PROBLEM] A linha está no ar, mas nenhuma rede vê os itens da outra.
> Elas só se federam com um Mainframe de cada lado. Depois confira, no BorderLink do gateway do outro lado, o que a porta dele deixa a sua rede fazer.

> [!PROBLEM] Um pedido com falta de itens não recorre à outra rede.
> O gateway do outro lado decide: ligue fill para a sua porta lá, e craftfor para deixá-lo fabricar para os seus pedidos.

> [!PROBLEM] O seu excedente não é guardado na outra rede.
> Ligue store para a sua porta no gateway do outro lado; a rede de lá também precisa ter espaço.

> [!SEE] jsc:fed_rights_table, jsc:wan_gateways
