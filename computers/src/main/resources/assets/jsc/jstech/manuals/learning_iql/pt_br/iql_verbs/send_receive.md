---
section: iql_verbs
order: 376
---
# SEND, RECEIVE e as outras redes

Cada porta de um WAN Gateway Computer concede o que uma rede federada pode fazer nesta ([](jsc:wan_gateways)). Cada direito tem um pedido próprio que você escreve em IQL.

> [!DEFINE] rede federada
> Outra rede ligada a esta por WAN Gateway Computers, pelos direitos que sua porta concede.

A {{table}} mostra os pedidos.

Table: Os pedidos entre redes

| Pedido | O direito que exige | Um exemplo |
| --- | --- | --- |
| `SEND` | enviar | `SEND 64 iron_ingot TO NETWORK 'Base B'` |
| `RECEIVE` | pegar | `RECEIVE 64 iron_ingot FROM NETWORK 'Base B'` |
| `CRAFT ... ON` | fabricar | `CRAFT 64 torch ON NETWORK 'Base B'` |
| `QUERY ... ON` | ver | `QUERY items ON NETWORK 'Base B' WHERE qty > 100` |
| `LOCK ... ON` | pegar | `LOCK 64 iron_ingot ON NETWORK 'Base B' AS 'rocket' FOR 10m` |

SEND ALL TO NETWORK envia tudo o que esta rede guarda. O que a rede distante não tem espaço para guardar volta. RECEIVE coloca o que chega no armazenamento desta rede, ou no servidor nomeado depois de TO. FROM ANY NETWORK pega da primeira rede que tiver o item, na ordem das portas. Uma rede distante serve primeiro o que travou FOR NETWORK para esta ([](jsc:lock_unlock)).

```iql base_b.iql
RECEIVE 16 diamond FROM NETWORK 'Base B' TO 'srv-02'
RECEIVE 64 coal FROM ANY NETWORK
COUNT diamond ON NETWORK 'Base B'
```

Cada lado registra sua metade no próprio log de Operações, e uma rede no meio registra o repasse.

## As redes de outros mods

AE2, RS e CREATE tomam o lugar de uma rede, pelo bloco que as liga. VIA escolhe o bloco quando mais de um as liga: o nome do Logistics Uplink para o Create, ou a posição da ponte para o AE2 e o RS.

```iql other_mods.iql
RECEIVE 64 copper_ingot FROM RS
QUERY items ON AE2 VIA '120, 64, -30'
SEND 64 iron_ingot TO CREATE VIA 'Depot uplink' ADDRESS 'Smeltery'
```

Um SEND para o Create é empacotado pelo Packager do uplink, só a partir desta rede. ADDRESS é o endereço que os pacotes levam. Sem endereço, eles saem do Packager sem endereço. Um RECEIVE do Create é um pedido, entregue no próprio endereço do uplink.

## Se algo der errado

> [!PROBLEM] O resultado diz que a rede distante não concedeu esse direito.
> Abra a porta no WAN Gateway Computer distante e dê o direito a esta rede.

> [!PROBLEM] esta rede não tem servidor chamado <nome> para receber
> Confira o nome do servidor, ou tire o TO para receber no armazenamento.

> [!PROBLEM] <uplink> não empacotou nada de <item>
> Confira se o Packager está encostado no uplink e ligado, e se a rede tem esse item livre.

> [!PROBLEM] ADDRESS só se diz de um SEND TO CREATE
> Só pacotes de saída levam endereço. Tire o ADDRESS do pedido.

> [!SEE] jsc:wan_gateways, jsc:lock_unlock, jsc:composed_operations
