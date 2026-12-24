---
section: engine_programs
order: 408
---
# Nextgre Planner Studio

O Nextgre Planner Studio desenha como o NextgreIQL planeja um craft, e quanto tempo cada passo leva. Use quando um craft estiver demorando mais do que deveria, ou quando você quiser mexer no jeito como o planejador escolhe.

> [!DEFINE] Planejador
> A parte do NextgreIQL que escolhe como um craft é feito, comparando as receitas que a rede conhece.

## Do que ele precisa

1. De um computador na rede, com um sistema com janelas, como o Frames XP ou mais novo ([](jsc:the_systems)). Ele precisa ser da era Legacy em diante, com 96 MB de memória para o Studio.
2. Do NextgreIQL rodando no Mainframe da rede ([](jsc:nextgre_iql)). Qualquer versão serve.
3. Do próprio programa. Ele é da Nextgre e vem em DVD: procure nos baús das construções abandonadas da era Standard ([](jsc:abandoned_buildings)), ou compre de um Programador ([](jsc:computer_villagers)). Instale como qualquer programa ([](jsc:programs)).

Deu certo quando você abre ele e a barra de baixo mostra o nome do motor e o da sua rede. A janela tem quatro abas.

Table: As quatro abas

| Aba | O que ela mostra |
| --- | --- |
| Explain | O plano de uma instrução, caixa por caixa. |
| Estatísticas | O que o planejador mediu nesta rede. |
| Regras | As regras do planejador, que você pode ligar e desligar, e as dicas. |
| Histórico | Os últimos planos que ele fez. |

## Explain

1. Digite um CRAFT ou um SELECT, como CRAFT 64 iron_ingot. Não precisa escrever EXPLAIN na frente, porque o Studio coloca.
2. Aperte [[F7]], ou o botão Explain, para planejar sem rodar nada.
3. Leia a árvore de cima para baixo: a primeira caixa é o que você pediu, e as de baixo são os passos para chegar lá.
4. Aperte [[Shift]]+[[F7]], ou o botão Explain Analyze, para rodar de verdade. As caixas vão se enchendo conforme o craft anda.

Cada caixa é um passo, com o nome e o tempo dele. Antes de o craft rodar, ela mostra "est. <n> s", que é a estimativa em segundos (20 ticks são um segundo). Se quem calculou foi um modelo seu, ela mostra "est. <n> s, aprendido": esse é o Plan Coach ([](jsc:ai_forecasts)). Depois do Explain Analyze, ela mostra "est. <n> s, real <n> s", e enquanto o passo está rodando, o tempo real aparece como "<n> s até agora". Duas barras na caixa desenham os dois tempos, então dá para ver na hora qual passo demorou muito mais que o planejado.

A {{table}} explica o texto das caixas.

Table: O texto de uma caixa

| Texto | O que o passo faz |
| --- | --- |
| `Craftar <item> x<quantidade>` | Crafta o item com uma receita. |
| `Processar <item> x<quantidade>` | Faz o item em uma máquina. |
| `Puxar <item> x<quantidade>` | Tira as matérias-primas do armazenamento. |
| `Falta <item> x<quantidade>` | A rede não tem o item, nem sabe fazer. |
| `Index Seek <item> x<quantidade>` | Lê o item pelo índice. |

Embaixo do nome, a caixa diz onde o passo roda: "na crafting table, <n> execuções" ou "numa máquina, <n> execuções". Cada execução é a receita feita uma vez. Ela também diz "de <servidor>", o servidor que entrega os itens, e "<n> passos, <n> ao mesmo tempo", quando os passos rodam lado a lado. As dicas da instrução aparecem nas caixas que elas mudaram.

A barra de baixo mostra quanto tempo levou o planejamento, como "Planejamento <n> ms", e o craft, como "Execução <n> s". Ao lado da árvore, PLANOS PESADOS lista cada plano que o planejador comparou, com o custo em ticks. O que ele escolheu diz "escolhido". Um plano que uma dica descartou diz "posto de lado por", e qual foi a dica.

Um plano que só chega a uma parte diz "faz <n> dos <n> pedidos". E um que não tem como ser feito diz "não dá para fazer: faltam <n> <item>".

Você também pode pedir o plano de uma QUERY com FROM. No lugar da árvore, ele lista os passos da leitura, com o que cada um leu, e onde ([](jsc:near_data)). Um CREATE EXTENSION digitado aqui roda do jeito que você escreveu.

## Estatísticas

A aba Estatísticas mostra o que o planejador mediu na sua rede. Aperte Colher Estatísticas para medir de novo. A resposta é "estatísticas colhidas: <n> tipos de item em <n> servidores, <n> receitas cronometradas".

A {{table}} mostra cada linha.

Table: As estatísticas

| Linha | O que ela conta |
| --- | --- |
| Tipos de item indexados | Quantos tipos de item o índice conhece. |
| Servidores | Quantos servidores de armazenamento o planejador conhece. |
| Receitas cronometradas | Quantas receitas têm um tempo medido. |
| Crafts medidos | Quantos crafts o planejador mediu. |
| Último ANALYZE | "nunca", ou há quantos minutos o ANALYZE rodou. |
| <receita> na crafting table, <receita> numa máquina | O tempo medido de uma receita, como "<n> ticks por execução, <n> crafts". |

## Regras

Uma regra é um jeito de o planejador comparar os planos. Clique em uma para ligar ou desligar neste Mainframe. As que outros mods acrescentam ficam em REGRAS DE OUTROS MODS.

Table: As regras do planejador

| Regra | O que ela faz |
| --- | --- |
| Pesar máquinas contra a crafting table | Planeja também o craft usando máquinas antes da crafting table, e fica com o mais barato. |
| Pesar cada receita do resultado | Planeja o craft uma vez com cada receita de crafting table que faz o item, e fica com a mais barata. |
| Usar os tempos medidos | Conta cada receita pelo tempo que ela levou na sua rede, em vez de um palpite. |
| Contar passos que rodam ao mesmo tempo | Conta como lado a lado os passos que não dependem um do outro. |
| Pesar os servidores mais rápidos | Planeja também tirando as matérias-primas dos servidores que entregam mais depressa. |

## Dicas

Uma dica vai depois de um CRAFT e muda o plano dele. A aba Regras lista todas embaixo das regras, tanto as do motor quanto as de outros mods. A explicação completa está em [as dicas do NextgreIQL](jsc:nextgre_hints).

A {{table}} mostra as que já vêm no motor.

Table: As dicas do motor

| Dica | Precisa de um valor? | O que ela faz |
| --- | --- | --- |
| `PREFER SOURCE <server>` | Sim, o nome de um servidor | Tira as matérias-primas primeiro desse servidor. |
| `AVOID SOURCE <server>` | Sim, o nome de um servidor | Não tira nada desse servidor enquanto outro tiver. |
| `MAX PARALLEL <n>` | Sim, um número inteiro acima de 0 | Roda no máximo essa quantidade de passos ao mesmo tempo. |
| `PREFER MACHINE` | Não | Usa uma máquina em tudo o que tanto ela quanto a crafting table fazem. |
| `PREFER BENCH` | Não | Usa a crafting table em tudo o que tanto ela quanto uma máquina fazem. |

## Histórico

O Mainframe guarda os últimos 16 planos que o NextgreIQL fez. Clique em um para ver ele na aba Explain. A coluna Estado diz "planejado", "rodando", "pronto" ou "ficou aquém", e ao lado dela ficam o tempo que o plano ia custar e o que ele levou de verdade. Enquanto nenhum craft foi planejado, a aba diz "Nenhum plano ainda. Todo craft que o NextgreIQL planeja fica guardado aqui."

## Se algo der errado

> [!PROBLEM] O Studio diz "Nenhum NextgreIQL compatível foi encontrado nesta rede."
> Coloque o NextgreIQL para rodar no Mainframe ([](jsc:engine_services)), e confira se o Mainframe está ligado.

> [!PROBLEM] O Studio diz "EXPLAIN precisa de uma instrução para explicar".
> Escreva antes um CRAFT ou um SELECT no campo.

> [!PROBLEM] O Studio diz "O EXPLAIN mostra os planos de CRAFT, SELECT e de uma QUERY com FROM".
> Peça o plano de um desses três. As outras instruções não têm plano, e uma QUERY curta, sem FROM, também não.

> [!PROBLEM] O Studio diz "as dicas mudam o plano de um CRAFT".
> A dica só vale depois de um CRAFT. Tire ela da outra instrução.

> [!PROBLEM] O Studio diz "MAX PARALLEL pede um número inteiro acima de zero".
> Depois de MAX PARALLEL vai um número inteiro, de 1 em diante.

> [!PROBLEM] O Studio diz "nenhum servidor da rede se chama <nome>".
> Confira com QUERY servers como a rede escreve o nome do servidor ([](jsc:query_and_select)).

> [!PROBLEM] O Studio diz "nenhum item se chama <nome>".
> Confira como o nome do item se escreve.

> [!PROBLEM] O Studio diz "nada na rede sabe fazer <nome>".
> Ensine para a rede uma receita desse item ([](jsc:pattern_encoders)), ou escolha outro.

> [!PROBLEM] O Studio diz "todo plano para <nome> foi posto de lado".
> Veja em PLANOS PESADOS por que cada plano saiu, e tire a dica que fez isso.

> [!PROBLEM] O Studio diz "a rede não conseguiu começar o craft de <nome>".
> Confira se um Computador de Crafting da rede está ligado, e se nada mais está segurando os itens ([](jsc:when_a_craft_goes_wrong)).

> [!PROBLEM] Um plano diz "não dá para fazer: faltam <n> <item>".
> A rede não tem o bastante desse item. Traga o que falta e peça o plano de novo.

> [!SEE] jsc:nextgre_iql, jsc:nextgre_hints, jsc:craft_planner
