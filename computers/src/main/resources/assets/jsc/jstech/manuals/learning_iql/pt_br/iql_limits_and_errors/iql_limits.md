---
section: iql_limits_and_errors
order: 391
---
# Limites

A rede limita o tamanho de uma instrução, para que nenhuma trave o jogo inteiro. No dia a dia, você quase não esbarra neles. Quando acontecer, esta página diz qual foi o limite e o que fazer.

Alguns limites só cortam o resultado, e não avisam: as linhas que você vê são as primeiras, e não todas. Outros recusam a instrução, ou param ela no meio, e mostram uma mensagem ([](jsc:iql_errors)).

## Quantas linhas você vê

A quantidade de linhas que um QUERY devolve depende de onde você digita ({{table}}).

Table: Quantas linhas uma resposta mostra

| Onde | Linhas | Como ver as outras |
| --- | --- | --- |
| O comando iql num prompt | 64 linhas | Use um LIMIT maior que 64 numa consulta curta, como QUERY items LIMIT 200, ou filtre com WHERE. |
| O IQL Server Management Studio | 256 linhas | Filtre com WHERE, ou ordene para as que você quer virem primeiro. |
| Um programa em Sigma | 4.096 linhas | A mesma coisa. |
| Um job | 64 linhas | Ninguém vê essas linhas: rode a consulta você mesmo. |

A consulta é calculada inteira antes de ser cortada. Então um ORDER BY, um SUM ou um COUNT dá o resultado certo, mesmo quando a resposta aparece cortada.

## O que cabe em uma instrução

A {{table}} mostra cada limite de uma instrução, e o que acontece quando você passa dele.

Table: Os limites do IQL

| Limite | Valor | O que acontece se passar |
| --- | --- | --- |
| Tamanho de uma linha no prompt | 256 caracteres na tela cheia, 511 na janela de uma área de trabalho | O prompt não aceita mais letras. |
| Tamanho de uma instrução em um estúdio | 8.192 caracteres | O estúdio marca a linha e não roda nada. |
| Tipos de item que uma instrução com \* alcança | 256 tipos de item | Os outros ficam de fora. Se o seu LIMIT pedia mais, a resposta diz quantos foram. |
| Níveis de NOT e de parênteses em uma condição | 64 níveis | A instrução é recusada. |
| Comparações em uma condição | 256 comparações | A instrução é recusada. |
| Tamanho do nome de uma instrução salva | 64 caracteres | A instrução é recusada. |
| Tamanho do nome novo que uma bigorna dá | 50 caracteres | A instrução é recusada. |
| Ofertas de encantamento, pelo número | 1 a 3 | Qualquer outro número é recusado. |
| Passos de uma Operação composta | 8 passos | A instrução é recusada. |
| Quantidade de um item | Um número inteiro, de 1 para cima, ou ALL | Uma porcentagem, um zero ou um número negativo é recusado. Numa ação, não escrever número nenhum é o mesmo que ALL, mas um SEND ou um RECEIVE sem número leva um só. O LOCK é o único que aceita 0, que quer dizer tudo do item. |
| Linhas depois de LIMIT | Um número inteiro, de 1 para cima | Uma porcentagem ou um 0 é recusado. Se não quiser limite, não escreva o LIMIT. |
| Força de redstone | 0 a 15 | Qualquer outro número é recusado. |
| Hora do dia no SET BUS | 0 a 23 | Qualquer outra hora é recusada. |
| Filtro, tags e condições de um barramento | 5 itens, 4 tags, 4 condições | A instrução é recusada. |

## Procedimentos e jobs

Table: Os limites de procedimentos e jobs

| Limite | Valor | O que acontece se passar |
| --- | --- | --- |
| Procedimentos e views que rodam uns aos outros, e gatilhos que disparam gatilhos | 32 níveis | A rede para, com uma mensagem de recursão. |
| Instruções em um pedido | 4.096 instruções | A rede para e diz quantas rodou. |
| Procedimentos esperando num WAIT em um Mainframe | 256 procedimentos | O próximo WAIT para o procedimento dele. |
| De quanto em quanto tempo a rede olha os jobs | a cada 10 ticks | Um intervalo pode variar mais ou menos isso. |

## Consultas escritas por inteiro

Estes valem para as instruções que leem e escrevem tabelas, como QUERY item, price FROM prices ([](jsc:databases_tables)). Você só chega perto deles com tabelas enormes, ou com uma instrução escrita por um programa.

Table: Os limites das consultas por inteiro

| Limite | Valor | O que acontece se passar |
| --- | --- | --- |
| Letras da instrução | 65.535 letras | A instrução é recusada. |
| Parênteses um dentro do outro | 64 níveis | A instrução é recusada. |
| Consultas uma dentro da outra | 16 níveis | A instrução é recusada. |
| Valores juntados por sinais (+ - \* / % e \|\|) | 512 valores | A instrução é recusada. |
| Um texto que a instrução monta | 65.535 letras | A instrução para e avisa. |
| Linhas que a consulta lê, contando as que ela junta | 100.000 linhas | A consulta para e avisa. Filtre com WHERE, ou junte por uma coluna que diferencie as linhas. |
| O que a consulta compara | 2.000.000 de passos | A mesma coisa. |

Um supercomputador na rede aumenta os dois últimos: ele trabalha uma consulta grande em paralelo, com até um milhão de linhas ([](jsc:parallel_queries)).

> [!SEE] jsc:iql_errors, jsc:query_and_select
