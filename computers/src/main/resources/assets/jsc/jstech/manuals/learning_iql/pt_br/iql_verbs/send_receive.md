---
section: iql_verbs
order: 376
---
# SEND, RECEIVE e as outras redes

A sua rede pode trocar itens com outra bem longe dela, desde que exista um Computador Gateway WAN em cada ponta da linha entre as duas ([](jsc:wan_gateways)). O SEND manda, e o RECEIVE traz. É cada porta de um gateway que decide o que a rede da outra ponta pode fazer, então cada pedido precisa do direito dele ligado do outro lado.

> [!DEFINE] rede federada
> Outra rede ligada a esta por Computadores Gateway WAN, com os direitos que a porta dela dá.

A {{table}} mostra os pedidos.

Table: Os pedidos entre redes

| Pedido | O direito de que ele precisa | Um exemplo |
| --- | --- | --- |
| `SEND` | `send` | `SEND 64 iron_ingot TO NETWORK 'Base B'` |
| `RECEIVE` | `take` | `RECEIVE 64 iron_ingot FROM NETWORK 'Base B'` |
| `CRAFT ... ON` | `craft` | `CRAFT 64 torch ON NETWORK 'Base B'` |
| `QUERY items ON` | `see` | `QUERY items ON NETWORK 'Base B' WHERE qty > 100` |
| `QUERY hosts ON` | `call` | `QUERY hosts ON NETWORK 'Base B' WHERE state = 'running'` |
| `LOCK ... ON` | `take` | `LOCK 64 iron_ingot ON NETWORK 'Base B' AS 'rocket' FOR 10m` |

A outra rede atende pelo nome que os jogadores deram para ela, ou pelo id curto, se ela não tiver nome. Ele aparece na aba Federadas do programa Rede ([](jsc:network_interactor)).

`QUERY hosts ON NETWORK` lista os computadores da outra rede pelo nome completo, que é o que `ping`, `ssh` e o navegador aceitam daqui ([](jsc:names_and_domains)).

SEND ALL TO NETWORK manda tudo o que esta rede guarda, e o que não couber na outra fica aqui. Sem quantidade, um SEND, um RECEIVE e um CRAFT ... ON pedem um item só.

O RECEIVE coloca o que chega no armazenamento desta rede, ou no servidor que você disser depois de TO. FROM ANY NETWORK pega da primeira rede que tiver o item, na ordem das portas. A outra rede entrega primeiro o que ela travou FOR NETWORK para esta ([](jsc:lock_unlock)). E o que um CRAFT ... ON faz fica na outra rede, então traga com um RECEIVE quando ficar pronto.

```iql base_b.iql
RECEIVE 16 diamond FROM NETWORK 'Base B' TO 'srv-02'
RECEIVE 64 coal FROM ANY NETWORK
COUNT diamond ON NETWORK 'Base B'
```

Cada lado anota a parte dele no próprio log de Operações, e uma rede que fique no meio do caminho anota a passagem.

## As redes de outros mods

AE2, RS e CREATE entram no lugar de uma rede, pelo bloco que liga cada uma à sua: Applied Energistics 2 e Refined Storage ([](jsc:ae2_and_refined_storage)), e Create ([](jsc:create)). Se mais de um bloco fizer essa ligação, o VIA diz qual: o nome do Uplink Logístico, no Create, ou a posição da ponte, no AE2 e no RS.

```iql other_mods.iql
RECEIVE 64 copper_ingot FROM RS
QUERY items ON AE2 VIA '120, 64, -30'
SEND 64 iron_ingot TO CREATE VIA 'Depot uplink' ADDRESS 'Smeltery'
```

Num SEND para o Create, quem empacota é o Packager do uplink, e só com o que esta rede tem. ADDRESS é o endereço que vai nos pacotes, e sem ele os pacotes saem do Packager sem endereço nenhum. Já um RECEIVE do Create é uma encomenda, e ela chega no endereço do próprio uplink.

O que vem da rede de outro mod vai para o armazenamento da sua rede, nunca para um servidor escolhido. E CRAFT ... ON e LOCK ... ON só funcionam com redes federadas.

## Se algo der errado

> [!PROBLEM] esta rede não está federada com nenhuma rede chamada <nome>
> Confira o nome na aba Federadas, e se a linha entre os dois gateways está de pé ([](jsc:wan_gateways)).

> [!PROBLEM] Recusado: <rede> não dá itens a <rede>: a porta <n> do gateway dele não permite
> O outro lado não deu esse direito. No fim da mensagem está o comando para digitar no gateway de lá, como borderlink port 2 take on.

> [!PROBLEM] <rede> não tem <item> livre
> A outra rede não tem nenhum, ou alguém travou ele lá. QUERY items ON NETWORK mostra o que ela tem.

> [!PROBLEM] esta rede não tem servidor chamado <nome> para receber
> Confira o nome do servidor, ou tire o TO para receber no armazenamento.

> [!PROBLEM] <uplink> não empacotou nada de <item>: o Packager está ocupado ou não está ligado, ou esta rede não tem nada livre
> Veja se o Packager está encostado no uplink e ligado a ele, e se a rede tem esse item livre.

> [!PROBLEM] ADDRESS só se diz de um SEND TO CREATE, cujos pacotes levam um endereço na saída
> Só um pacote que está saindo leva endereço. Tire o ADDRESS do pedido.

> [!SEE] jsc:wan_gateways, jsc:lock_unlock, jsc:composed_operations
