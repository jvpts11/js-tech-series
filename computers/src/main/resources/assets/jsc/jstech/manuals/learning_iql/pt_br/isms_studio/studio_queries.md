---
section: isms_studio
order: 404
---
# Escrevendo e rodando consultas

É em uma aba de consulta que você trabalha no estúdio: escreve as instruções em cima, roda, e lê os resultados embaixo. Cada aba guarda um script e os resultados da última vez que ele rodou. Elas se chamam Consulta 1, Consulta 2 e assim por diante, e [[Ctrl]]+[[Tab]] passa para a próxima.

## Sua primeira consulta

1. Aperte [[Ctrl]]+[[N]] para abrir uma aba nova.
2. Digite uma instrução e termine com ponto e vírgula, como QUERY items LIMIT 10;
3. Aperte [[F5]] para rodar o script inteiro.
4. Leia os resultados embaixo do script. Se quiser ver em uma grade, aperte [[Ctrl]]+[[D]] antes de rodar.

Deu certo quando a barra de status diz "Consulta executada com êxito". Um script pode ter quantas instruções você quiser, cada uma em várias linhas, e dois traços começam um comentário. As instruções rodam uma por vez, e o estúdio só manda a próxima quando a anterior tiver respondido.

Cada Operação que o script começa aparece na aba Mensagens, como "Operação #<id> iniciada - Cancelar Execução da Consulta a interrompe". Para parar tudo, inclusive essas Operações, aperte [[Alt]]+[[Break]] ou o Cancelar da barra de ferramentas. O estúdio responde "A consulta foi cancelada pelo usuário." E para usar um banco de dados seu, escolha ele na barra de ferramentas, ou comece o script com USE e o nome ([](jsc:databases_master)).

O que um SELECT traz vai para o armazenamento local do computador em que você está, como acontece no prompt ([](jsc:local_storage)).

## Instruções que não podem ser desfeitas

Um DROP roda assim que você manda, sem perguntar nada, como num banco de dados de verdade: o que ele apaga já era. Já um DELETE com ALL manda para fora da rede tudo o que ela tem de um item. Por isso, antes de rodar um desses, o estúdio diz "Este comando não pode ser desfeito:", mostra a instrução e pergunta "Executar?". Os botões são Sim e Não, e a caixa "Não perguntar de novo" desliga essa pergunta.

## Opções

A {{table}} mostra o que você pode mudar, e onde.

Table: As opções do estúdio

| Opção | Padrão | O que faz |
| --- | --- | --- |
| Perguntar antes de um comando que não pode ser desfeito | ligada | Pergunta antes de cada DELETE com ALL. Ferramentas > Opções. |
| Abrir uma nova consulta quando o estúdio começa | ligada | Já abre com uma aba de consulta vazia. Ferramentas > Opções. |
| Mostrar números de linha | ligada | Mostra um número ao lado de cada linha do script, em todas as aparências menos a da Legacy. Ferramentas > Opções. |
| Parar o script no primeiro erro | ligada | Para na primeira instrução que falhar. Consulta > Opções de Consulta. |

## Limites

Uma instrução pode ter até 8.192 caracteres. Uma maior é recusada, e o estúdio marca a linha em que ela começa. Já o script inteiro pode ter o tamanho que você quiser. Um resultado mostra só as primeiras 256 linhas: para ver as outras, filtre com WHERE ([](jsc:iql_limits)).

## Resultados e mensagens

Os resultados aparecem em uma grade. Com [[Ctrl]]+[[T]], os próximos aparecem em texto, e com [[Ctrl]]+[[Shift]]+[[F]], vão para um arquivo com os valores separados por vírgulas, e o estúdio pergunta o nome dele no fim. Cada consulta do script tem o resultado dela.

A aba Mensagens, ao lado de Resultados, conta o que aconteceu: quantas linhas cada consulta leu, o que a rede respondeu e, em vermelho, o que ela recusou, com a linha do script. Ficam guardadas no máximo 200 mensagens por aba.

## Conferindo e planejando

O [[Ctrl]]+[[E]] roda só o texto selecionado. O [[Ctrl]]+[[F5]] confere a sintaxe sem rodar nada, e, se estiver tudo certo, responde "Comandos concluídos com êxito." Ele só olha como a instrução está escrita, e não se os itens e as tabelas existem.

O [[Ctrl]]+[[L]] mostra o plano estimado do CRAFT em que o cursor está. Com qualquer outra instrução, o estúdio responde "Exibir Plano Estimado funciona com um comando CRAFT." O plano lista os passos escolhidos para o craft, o que eles tiram do armazenamento e o que está faltando.

## Salvando e abrindo

O Salvar grava a aba no arquivo dela, e o Salvar Como... cria um arquivo novo. Os scripts terminam em .iql, e um arquivo do tipo IQL abre no estúdio. E o comando run do prompt roda um script salvo aqui do jeito que ele está, em qualquer computador da rede, desde que ele não peça valores ([](jsc:where_to_type_iql)).

Se você deixar o estúdio aberto, ele volta com as abas e com o que ainda não tinha sido salvo. Quando uma consulta é comprida demais para o computador lembrar desse jeito, ela fica em um arquivo na raiz do disco, isms_recovery_1.iql, depois isms_recovery_2.iql e assim por diante, gravado a cada dois segundos enquanto você trabalha. O estúdio lê de volta para a aba, ainda sem salvar. O arquivo some quando você salva a consulta, ou fecha a aba sem salvar. Até lá, é um script como qualquer outro: dá para abrir, copiar e rodar.

## Se algo der errado

> [!PROBLEM] O estúdio diz "Não há nada para executar."
> Digite uma instrução na aba, ou selecione o texto que quer rodar.

> [!PROBLEM] O estúdio marca uma linha: "Linha <n>: o comando tem <tamanho> caracteres, mais que os 8192 que um comando pode ter".
> Divida a instrução em outras menores, cada uma com o ponto e vírgula dela.

> [!PROBLEM] Duas instruções rodam como se fossem uma, e a segunda dá "token inesperado".
> Faltou o ponto e vírgula no fim da primeira. Passar para a linha de baixo só termina uma instrução em um script sem nenhum ponto e vírgula, em que cada linha é uma instrução inteira.

> [!PROBLEM] O estúdio pergunta "<aba> tem alterações não salvas. Fechar mesmo assim?"
> Aperte [[Ctrl]]+[[S]] para salvar a aba, e só então feche.

> [!PROBLEM] O script termina com "Consulta concluída com erros".
> Leia a aba Mensagens, corrija a linha que ela mostra e rode de novo. As instruções de cima dessa linha já rodaram.

> [!PROBLEM] Analisar responde "A análise encontrou um erro", ao lado de uma linha.
> Corrija a linha que a mensagem mostra e confira de novo com [[Ctrl]]+[[F5]].

> [!PROBLEM] Salvar responde "Não há resultados para salvar."
> Rode uma consulta antes, para ter o que salvar.

> [!PROBLEM] O estúdio responde "Exibir Plano Estimado funciona com um comando CRAFT."
> Escreva um CRAFT na aba e aperte [[Ctrl]]+[[L]].

> [!SEE] jsc:query_and_select, jsc:iql_limits
