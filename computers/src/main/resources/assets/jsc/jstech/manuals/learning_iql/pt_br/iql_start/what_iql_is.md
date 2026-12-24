---
section: iql_start
order: 362
---
# O que são o IQL e as Operações

Numa rede, os seus itens não ficam em um baú só. Eles ficam espalhados pelos discos dela, que é um conjunto de computadores e aparelhos ligados por cabo de dados a um Mainframe. Então, para pegar um item, você não abre uma caixa: você pede para a rede, e ela busca para você.

> [!DEFINE] rede
> Todos os computadores e aparelhos ligados por cabo de dados a um mesmo Mainframe.

> [!DEFINE] Mainframe
> O computador principal de uma rede, um só por rede, que faz o trabalho dela e controla tudo.

E você pede em IQL, a Linguagem de Consulta de Itens (Item Query Language). Ela é a linguagem da própria rede, e lembra as linguagens de banco de dados: primeiro uma palavra dizendo o que fazer, depois a quantidade e o item. As palavras vêm do SQL (Structured Query Language), que é a linguagem que os bancos de dados de verdade entendem.

> [!DEFINE] IQL
> A linguagem da própria rede: as palavras que você digita para pedir itens e para dizer que trabalho ela deve fazer.

Antes de pedir qualquer coisa, você precisa de três coisas: uma rede com um Mainframe ligado ([](jsc:first_network)), um computador nessa rede para digitar, e um motor rodando no Mainframe. O motor é o programa que lê o IQL e planeja o trabalho. Da Vintage à Advanced, todo Mainframe novo já vem com um, o Midsoft IQL Server, instalado e rodando. Já um Mainframe da Exa vem sem nenhum, então instale um nele antes ([](jsc:iql_engines_overview)).

Cada linha que você digita é uma instrução. Uma instrução pode ser uma pergunta ou um pedido de trabalho. Pergunta se faz com QUERY, e SHOW quer dizer a mesma coisa. A resposta vem em linhas, e perguntar não muda nada na rede.

> [!DEFINE] instrução
> Um comando completo de IQL, digitado em uma linha.

> [!DEFINE] consulta
> Uma pergunta para a rede. Ela responde com linhas, e nada muda.

> [!DEFINE] linha
> Uma linha de uma resposta, que fala de uma coisa só, como um disco ou um item, com os detalhes dela.

Já quando a instrução pede trabalho, a rede transforma o pedido em uma Operação. Uma Operação é uma ação que a rede executa: ela espera a vez dela, e a rede vai fazendo aos poucos, tick a tick.

> [!DEFINE] Operação
> Uma ação que a rede executa, contando desde o pedido até o fim.

> [!DEFINE] tick
> Uma batida do relógio do jogo. São 20 ticks por segundo.

Veja o SELECT 64 iron_ingot, por exemplo. Ele pede para a rede trazer 64 barras de ferro até o computador em que você está digitando. Isso é uma Operação. A resposta só avisa que a Operação entrou na fila, e as barras vão chegando conforme a rede trabalha.

A {{table}} mostra as partes de uma instrução.

Table: As partes de uma instrução

| Parte | O que é | Exemplo |
| --- | --- | --- |
| Ação | A palavra que diz o que fazer, como SELECT ou QUERY | `SELECT` |
| Quantidade | Quantos. Dá para deixar de fora. | `64` |
| Item | O id do item, ou o nome dele entre aspas | `iron_ingot` |
| Palavras extras | Palavras como WHERE, que filtram a resposta. | `WHERE qty > 100` |

A quantidade é opcional. Num SELECT sem quantidade, a rede traz tudo o que tem daquele item, e a palavra ALL quer dizer a mesma coisa. Só vale número inteiro: 50% é recusado.

Existem dois jeitos de escrever um item. O primeiro é o id, uma palavra só, com sublinhado no lugar dos espaços: iron_ingot é minecraft:iron_ingot, a barra de ferro do Minecraft. Um item de outro mod precisa do nome do mod na frente, como em mod:item. O segundo é o nome que o jogo mostra, entre aspas: SELECT 64 "Iron Ingot" ([](jsc:iql_names_quotes_columns)).

Tanto faz escrever IQL com letra maiúscula ou minúscula. Este livro coloca as palavras da linguagem em maiúsculas só para você não confundir com as suas.

Toda Operação também tem uma prioridade, que é MEDIUM se você não disser nada. Para mudar, escreva no fim da instrução PRIORITY e um nível, como HIGH ([](jsc:priorities)).

No fim, uma Operação pode ter dado certo, ter dado certo só em parte ou ter falhado, por exemplo, e a rede diz em qual desses estados ela terminou ([](jsc:operation_states)).

A próxima página mostra onde você digita tudo isso ([](jsc:where_to_type_iql)), e a seguinte traz as suas primeiras consultas, passo a passo ([](jsc:first_queries)).

## Se algo der errado

> [!PROBLEM] A resposta diz "a rede não tem um Mainframe em execução".
> O Mainframe está desligado, ou não é desta rede. Ligue ele, ou ligue o computador à rede em que ele está ([](jsc:first_network)).

> [!PROBLEM] A resposta diz "Network Operations Service indisponível".
> O Mainframe está ligado, mas não tem nenhum motor rodando nele. Inicie um, ou instale um ([](jsc:engine_services)).

> [!PROBLEM] A Operação não sai de PENDING.
> O Mainframe está ocupado, desligado ou sem processador sobrando para ela. Espere um pouco, ou coloque mais processadores ou placas de vídeo nele ([](jsc:mainframes)).

> [!PROBLEM] A Operação termina em RESOURCE_LOCKED.
> Outra Operação, ou um LOCK, está segurando um item de que ela precisa. Espere a outra terminar, ou leia sobre as travas ([](jsc:lock_unlock)).

> [!PROBLEM] A Operação termina em COMPLETED_PARTIAL.
> A rede tinha menos do que você pediu. Peça uma quantidade menor. O QUERY items mostra quanto a rede tem de cada item.

> [!SEE] jsc:operations_catalogue, jsc:where_to_type_iql, jsc:query_and_select
