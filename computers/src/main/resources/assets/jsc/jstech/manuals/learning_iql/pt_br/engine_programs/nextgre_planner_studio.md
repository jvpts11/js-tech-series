---
section: engine_programs
order: 408
---
# Nextgre Planner Studio

O Nextgre Planner Studio é a ferramenta do próprio NextgreIQL. Nele você escreve consultas e lê as linhas, vê numa árvore tudo o que os seus bancos de dados guardam e, principalmente, ele desenha como o motor planeja um craft e quanto tempo cada passo leva. Use quando um craft estiver demorando mais do que deveria, ou quando você quiser mexer no jeito como o planejador escolhe.

> [!DEFINE] Planejador
> A parte do NextgreIQL que escolhe como um craft é feito, comparando as receitas que a rede conhece.

## Do que ele precisa

1. De um computador na rede, com um sistema com janelas, como o Frames XP ou mais novo ([](jsc:the_systems)). Ele precisa ser da era Legacy em diante, com 96 MB de memória para o Studio.
2. Do NextgreIQL rodando no Mainframe da rede ([](jsc:nextgre_iql)). Qualquer versão serve.
3. Do próprio programa. Ele é da Nextgre e vem em DVD: procure nos baús das construções abandonadas da era Standard ([](jsc:abandoned_buildings)), ou compre de um Programador ([](jsc:computer_villagers)). Instale como qualquer programa ([](jsc:programs)).

Deu certo quando a barra de baixo diz Conectado a, com a versão do motor e o nome da sua rede.

## A janela

À esquerda fica a árvore de tudo o que o motor guarda: os bancos de dados com as tabelas, colunas, views, procedures e backups, as tabelas do sistema, os jobs, quem está com uma sessão aberta e as extensões. Clique com o botão direito em qualquer coisa dela para ver o que dá para fazer: ler as linhas, usar o banco, escrever a instrução que cria ou que apaga, ou pedir o plano.

Embaixo da árvore ficam os trechos: instruções que você usa sempre, prontas para entrar numa consulta com um clique. Novo de um arquivo.. põe um seu, a partir de um arquivo .iql, e o Studio o guarda neste computador.

O resto da janela são abas. O Painel mostra os números da rede e quem está conectado. Cada consulta é uma aba, e cada plano também.

## Escrevendo uma consulta

1. Aperte Nova consulta, ou [[Ctrl]]+[[N]].
2. Digite as instruções. Um script pode ter quantas você quiser, cada uma terminada em ponto e vírgula.
3. Aperte [[F5]] para rodar. Se houver um pedaço selecionado, só ele roda.
4. Leia o resultado embaixo: Dados tem as linhas, Mensagens tem o que o motor respondeu, e Avisos o que ele quis que você soubesse.

O limite ao lado dos botões corta uma leitura muito longa. Uma coluna de números pode ser desenhada em barras ao lado das linhas. Salvar as linhas... grava tudo num arquivo .csv, que o Exceed abre ([](jsc:calculator_paint_exceed)). Salvar guarda a consulta num arquivo .iql, e abrir um .iql pela área de trabalho traz ele de volta para cá.

## Vendo um plano

1. Digite um CRAFT, um SELECT ou uma QUERY, como CRAFT 64 iron_ingot. Não precisa escrever EXPLAIN na frente, porque o Studio coloca.
2. Aperte [[F7]], ou Explain, para planejar sem rodar nada.
3. Leia o desenho de cima para baixo: a primeira caixa é o que você pediu, e as de baixo são os passos para chegar lá.
4. Aperte [[Shift]]+[[F7]], ou Explain Analyze, para rodar de verdade. As caixas vão se enchendo conforme o craft anda.

O plano abre numa aba só dele, com estas páginas:

Table: As páginas de um plano

| Página | O que ela mostra |
| --- | --- |
| Desenho | O plano, caixa por caixa. |
| Passos | Os mesmos passos em lista, com o tempo calculado, o tempo que levou e quanto cada um esperou a vez. |
| Dois planos | Este plano ao lado de outro, e qual foi mais rápido. |
| Estatísticas | O que o planejador mediu nesta rede. |
| Regras | As regras do planejador, que você pode ligar e desligar, e as dicas. |
| Histórico | Os últimos planos que ele fez. |

Cada caixa é um passo, com o nome e o tempo dele. Antes de o craft rodar, ela mostra a estimativa em segundos (20 ticks são um segundo). Se quem calculou foi um modelo seu, a caixa diz que foi aprendido: esse é o Plan Coach ([](jsc:ai_forecasts)). Depois do Explain Analyze, ela mostra também o tempo de verdade. Duas barras na caixa desenham os dois tempos, então dá para ver na hora qual passo demorou muito mais que o planejado.

A {{table}} explica o que a caixa de um passo pode dizer.

Table: Os tipos de passo

| Caixa | O que o passo faz |
| --- | --- |
| `Craft` | Crafta o item com uma receita, num computador. |
| `Processar` | Faz o item em uma máquina. |
| `Puxar` | Tira as matérias-primas do armazenamento. |
| `Falta` | A rede não tem o item, nem sabe fazer. |
| `Index Seek` | Lê o item pelo índice. |

Uma linha embaixo do desenho diz o que atrasou o craft: o passo que mais passou do planejado, quanto ele esperou a vez e o que uma segunda máquina renderia. As dicas da instrução aparecem nas caixas que elas mudaram.

Planos pesados lista cada plano que o planejador comparou, com o custo em ticks e qual ele escolheu. Um plano que uma dica descartou aparece posto de lado. Um plano parcial faz só uma parte do que você pediu, e um que não tem como ser feito diz o que falta.

Uma QUERY também tem plano. No lugar do desenho, ele lista os passos da leitura, com o que cada um leu, e onde ([](jsc:near_data)).

## Estatísticas

Aperte Colher Estatísticas para medir a rede de novo. O planejador calcula com esses números, então vale a pena fazer isso depois de pôr servidores, máquinas ou receitas novas.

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

Uma regra é um jeito de o planejador comparar os planos. Clique em uma para ligar ou desligar neste Mainframe. As que outros mods acrescentam ficam embaixo das do planejador.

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

O Mainframe guarda os últimos 16 planos que o NextgreIQL fez. Clique em um para vê-lo desenhado. A coluna Estado diz "planejado", "rodando", "pronto" ou "ficou aquém", e um par de barras mostra o tempo que o plano ia custar e o que ele levou de verdade. Enquanto nenhum craft foi planejado, ela diz "Nenhum plano ainda. Todo craft que o NextgreIQL planeja fica guardado aqui."

## Se algo der errado

> [!PROBLEM] A barra de baixo diz "Sem conexão".
> Coloque o NextgreIQL para rodar no Mainframe ([](jsc:engine_services)), e confira se o Mainframe está ligado.

> [!PROBLEM] O Studio diz "EXPLAIN precisa de uma instrução para explicar".
> Escreva antes um CRAFT, um SELECT ou uma QUERY.

> [!PROBLEM] O Studio diz "O EXPLAIN mostra os planos de CRAFT, SELECT e QUERY".
> Peça o plano de um desses três. As outras instruções não têm plano. Já uma QUERY curta, como QUERY prices WHERE price > 1, funciona: o plano é o da QUERY * FROM que ela representa.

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
> Veja em Planos pesados por que cada plano saiu, e tire a dica que fez isso.

> [!PROBLEM] O Studio diz "a rede não conseguiu começar o craft de <nome>".
> Confira se um Computador de Crafting da rede está ligado, e se nada mais está segurando os itens ([](jsc:when_a_craft_goes_wrong)).

> [!PROBLEM] Um plano diz "não dá para fazer: faltam <n> <item>".
> A rede não tem o bastante desse item. Traga o que falta e peça o plano de novo.

> [!SEE] jsc:nextgre_iql, jsc:nextgre_hints, jsc:craft_planner, jsc:databases_tables
