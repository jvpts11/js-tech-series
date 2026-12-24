---
section: engine_programs
order: 409
---
# Prophet Reactive Console

É no Prophet Reactive Console que você diz para o Prophet Database qual estoque manter, e acompanha se ele está conseguindo. Você escreve cada item e o nível dele uma vez só. Quando o nível cai, o motor pede sozinho o que falta para a rede, com o console aberto ou não.

> [!DEFINE] Nível
> O que a rede conta de um item: o que ela tem guardado mais o que está a caminho.

## Do que ele precisa

1. De um computador na rede, com um sistema com janelas, como o Frames XP ou mais novo ([](jsc:the_systems)). Ele precisa ser da era Legacy em diante, com 64 MB de memória para o console.
2. Do Prophet Database rodando no Mainframe da rede, em qualquer versão ([](jsc:prophet_database)).
3. Do próprio programa. Ele é da Prophet e vem em DVD: procure nos baús das construções abandonadas da era Standard ([](jsc:abandoned_buildings)), ou compre de um Programador ([](jsc:computer_villagers)). Instale como qualquer programa ([](jsc:programs)).

E para o motor conseguir repor um item, a rede precisa saber craftar ele. Ou seja, você precisa de um Computador de Crafting e de uma receita do item ([](jsc:how_autocrafting_works)).

## O prompt

Digite uma instrução do Prophet Database no prompt e aperte Verificar ou Aplicar. O Verificar só lê, sem mudar nada, e responde "A instrução está bem escrita." quando está tudo certo. O Aplicar roda de verdade, e apertar [[Enter]] faz o mesmo.

1. Digite KEEP torch >= 256 no prompt.
2. Aperte Verificar e leia a resposta na parte de baixo da janela.
3. Aperte Aplicar. A resposta é "Tocha: manter 256 ou mais".
4. Olhe a aba Estados. Em mais ou menos um segundo, a linha nova diz Trabalhando, ou Mantendo, se a rede já tiver 256 tochas.

Uma instrução de qualquer outro tipo segue para o IQL normal, explicado em [os motores](jsc:iql_engines_overview).

## As abas

Table: As quatro abas

| Aba | O que ela mostra |
| --- | --- |
| Estados | Os estados que a rede tem que manter, um por linha. |
| Assinaturas | Os watches, com o número e o status de cada um. |
| Reações | O que o motor fez nos últimos tempos. |
| Configurações | De quanto em quanto tempo o motor olha, quanto pede de cada vez, e se ele reage. |

## As instruções

A {{table}} mostra o que você pode digitar no prompt.

Table: As instruções do Prophet Database

| Instrução | Como se escreve | O que ela faz |
| --- | --- | --- |
| KEEP | `KEEP <item> >= <n>` | Mantém pelo menos <n> do item, contando o que está a caminho. |
| KEEP com uma faixa | `KEEP <item> BETWEEN <a> AND <b>` | Mantém o nível entre <a> e <b>. |
| WATCH | `WATCH <item> < <n> DO <statement>` | Roda a instrução uma vez, quando o que a rede tem passa dessa linha. As comparações são <, <=, > e >=. |
| WATCH com CRAFT | `WATCH <item> < <n> DO CRAFT <item> TO <n>` | Crafta o item até o nível <n>, quando o watch dispara. |
| FORGET | `FORGET <item>` | Para de manter o item. |
| FORGET WATCH | `FORGET WATCH <n>` | Apaga o watch de número <n>. |
| SHOW STATES | `SHOW STATES` | Lista os estados e os watches. |

Os números são inteiros, de zero para cima. O número de cima de uma faixa só diz onde o nível deixa de estar certo: nada é jogado fora para ele baixar. A receita [manter um estoque de um item](jsc:recipe_keep_stock) mostra um KEEP funcionando.

## A aba Estados

A aba Estados lista cada estado, como ele está, e o que está sendo feito por ele. Clique em um, e o gráfico embaixo da lista mostra como o nível foi mudando. Ao lado ficam as Operações que o motor começou por causa dele.

A {{table}} mostra as colunas:

Table: As colunas da aba Estados

| Coluna | O que ela mostra |
| --- | --- |
| ESTADO DESEJADO | A faixa, ou o mínimo, que você pediu. |
| ESTADO | Como ele está, em uma das palavras da próxima tabela. |
| AGORA | Quanto a rede tem, com uma barra que mostra onde isso fica na faixa. |
| TRABALHO | Quanto do item está a caminho, como "<n> a caminho", ou um traço, quando não há nada. |
| ÚLTIMA REAÇÃO | A última coisa que o motor fez por esse estado. |

A palavra de cada estado é uma destas:

Table: Os estados

| Status | O que significa |
| --- | --- |
| Novo | O motor ainda não olhou. |
| Mantendo | Está na faixa, e não tem nada a caminho. |
| Trabalhando | Tem trabalho a caminho para levar o nível até a faixa, ou para ele não sair dela. |
| Não consegue manter | Está abaixo da faixa, e o motor não conseguiu começar nada. |
| Acima | Passou da faixa. Nada é jogado fora para baixar. |
| Armado | Um watch esperando a condição dele. |
| Disparou | Um watch que já disparou, e espera a condição deixar de valer. |

Quando o nível está abaixo da faixa, o motor pede para a rede craftar a diferença. Se não der para começar nada, o estado diz Não consegue manter. O motor tenta de novo depois de 600 ticks (30 segundos), e espera o dobro a cada vez que falha outra vez, até no máximo 8 minutos.

Um estado acima da faixa, sem nada a caminho, diz Acima. Se ainda tiver trabalho a caminho, diz Trabalhando.

## A aba Assinaturas

A aba Assinaturas lista os watches ([](jsc:prophet_watch)). Cada um mostra o número dele, o status, Armado ou Disparou, e quantas vezes disparou, como "disparou <n> vezes". Aperte Esquecer para apagar um. O número é o mesmo que você usa no FORGET WATCH.

## A aba Reações

A aba Reações lista o que o motor fez nos últimos tempos, e há quanto tempo foi, como "há <n> s" ou "há <n> min". Ela guarda no máximo 32 reações.

A {{table}} mostra o que pode aparecer.

Table: As reações

| Reação | O que aconteceu |
| --- | --- |
| pediu <n> <item>, Operação <id> | O motor pediu um craft para a rede, que virou uma Operação. |
| nada na rede faz <item> | O motor queria um item que nenhuma receita da rede faz. |
| o watch <n> disparou: <resposta> | Um watch disparou, e a instrução dele rodou. |
| o watch <n> disparou e foi recusado: <motivo> | Um watch disparou, mas a instrução dele foi recusada. |
| o watch <n> disparou sem nada a fazer | Um watch disparou, e não tinha nada para craftar. |

## A aba Configurações

A aba Configurações diz de quanto em quanto tempo o motor olha a rede, quanto ele pede de cada vez, e se ele reage.

Table: As configurações

| Configuração | Opções | De fábrica |
| --- | --- | --- |
| Olhar a rede a cada <n> s | 1, 2, 5 ou 10 segundos | 1 segundo (20 ticks) |
| Pedir no máximo, num craft | 64, 256, 1.024 ou 4.096 itens | 1.024 itens |
| Reagir às mudanças | Ligado ou Pausado | Ligado |

Com Reagir às mudanças em Pausado, o motor não faz mais nada sozinho. Os estados continuam aparecendo.

## Se algo der errado

> [!PROBLEM] O console diz "Nenhum Prophet Database compatível foi encontrado nesta rede."
> Coloque o Prophet Database para rodar no Mainframe ([](jsc:engine_services)), e confira se o Mainframe está ligado.

> [!PROBLEM] A instrução é recusada com "sintaxe: KEEP item >= n, ou KEEP item BETWEEN a AND b".
> Escreva o KEEP de um desses dois jeitos.

> [!PROBLEM] A instrução é recusada com "sintaxe: WATCH item < n DO instrução (a comparação uma de <, <=, >, >=)".
> Use uma das quatro comparações, com um espaço de cada lado, e coloque o DO antes da instrução.

> [!PROBLEM] A instrução é recusada com "sintaxe: FORGET item, ou FORGET WATCH n".
> Escreva FORGET e um item, ou FORGET WATCH e um número.

> [!PROBLEM] A instrução é recusada com "nenhum item se chama <nome>".
> Confira como o nome do item se escreve. Vale o nome que o jogo mostra ou o id, como tin_ingot.

> [!PROBLEM] A resposta é "<nome> é o nome de várias coisas: <ids>; escreva o id da que você quer".
> Dois mods têm um item com esse nome. Copie um dos ids da lista e escreva a instrução de novo com ele.

> [!PROBLEM] O FORGET é recusado com "<nome> não é mantido".
> Só dá para esquecer um item que algum KEEP mantém. O SHOW STATES lista todos.

> [!PROBLEM] O FORGET WATCH é recusado com "nenhum watch tem o número <n>".
> Digite SHOW STATES para ver o número de cada watch.

> [!PROBLEM] A aba Reações diz "o watch <n> disparou e foi recusado: <motivo>".
> Apague esse watch com FORGET WATCH e crie de novo, com uma instrução que funcione.

> [!PROBLEM] Um estado diz Não consegue manter.
> Leia a última reação dele. Ensine para a rede uma receita do item, ou guarde nela o que o craft precisa, e espere a próxima tentativa.

> [!PROBLEM] A aba Reações fica vazia, e nenhum estado reage.
> Abra a aba Configurações e deixe "Reagir às mudanças" em Ligado.

> [!SEE] jsc:prophet_youriql, jsc:prophet_watch, jsc:recipe_keep_stock
