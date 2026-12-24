---
section: gateway
order: 167
---
# O comando gateway

O comando gateway cuida dos Gateways direto do prompt de um computador. Ele faz tudo o que o [Gerenciador de Gateway](jsc:gateway_manager) faz, sem instalar nada e sem área de trabalho, então é o jeito para um computador que só tem prompt. Ele existe em qualquer computador com portas de periférico, mesmo sem nenhum Gateway ligado, e nesse caso diz o que está faltando.

1. Digite gateway list para ver os Gateways ligados neste computador.
2. Digite gateway, o nome do Gateway e status, perms, computers ou log para ver os detalhes dele, como em gateway gateway-1 perms.

A {{table}} mostra tudo o que o comando faz.

Table: As formas do comando

| Você digita | O que faz |
| --- | --- |
| `gateway list` | Lista os Gateways ligados neste computador, com NOME, LINK, CC e ONDE. |
| `<name> status` | Mostra a ligação, a rede, o orçamento, o buffer e as últimas linhas do log. |
| `<name> perms` | Mostra as chaves de leitura e de operações, o teto de prioridade e as chamadas por tick. |
| `<name> computers` | Lista os computadores do ComputerCraft ligados a ele, com ID, RÓTULO, ESTADO, AGENTE e VISTO POR ÚLTIMO. |
| `<name> log` | Mostra as últimas 40 coisas que o Gateway fez, com a mais nova embaixo. |
| `<name> rename <new>` | Troca o nome do Gateway, com as mesmas regras do Gerenciador de Gateway. |
| `<name> identify` | Faz as luzes do Gateway piscarem por 3 segundos. |
| `<name> clear` | Manda para a rede os itens do buffer. |
| `<name> test` | Manda o evento jsc_test para os computadores que esperam por ele. |
| `<name> set read on\|off` | Liga ou desliga a leitura. |
| `<name> set operations on\|off` | Liga ou desliga as operações. |
| `<name> set priority low\|medium\|high` | Muda o teto de prioridade. |
| `<name> set cap 4\|8\|16` | Muda as chamadas por tick. |

Todas as formas da tabela começam com a palavra gateway. Por exemplo, para ligar a leitura do gateway-1, você digita gateway gateway-1 set read on. Se você digitar só o nome, sem mais nada, aparece o status dele. Se digitar só gateway, ou gateway ls, aparece a lista, igual ao gateway list.

Tanto faz escrever o nome com letra maiúscula ou minúscula. E toda mudança feita aqui vai para o log do Gateway, do mesmo jeito que uma feita no Gerenciador de Gateway ([](jsc:gateway_manager)).

## Se algo der errado

> [!PROBLEM] O comando diz nenhum gateway nas portas deste computador.
> Não há Gateway ligado aqui. Conecte o cabo na parte de trás do Gateway e leve até este computador ([](jsc:network_gateway)).

> [!PROBLEM] O comando diz que o CC: Tweaked não está instalado.
> Instale o CC: Tweaked para usar o lado do ComputerCraft. O resto do Gateway funciona sem ele.

> [!PROBLEM] O comando diz nenhum gateway chamado <nome> neste computador.
> Confira o nome com gateway list. Maiúscula ou minúscula não importa, mas as letras têm que ser as mesmas.

> [!PROBLEM] O comando diz que este terminal não está em um computador.
> Use o comando no prompt de um computador.

> [!PROBLEM] O comando responde só com a forma de usar.
> A palavra depois do nome não é uma que ele conhece. Use uma das formas da {{table:-1}}.

> [!SEE] jsc:gateway_manager, jsc:gateway_permissions
