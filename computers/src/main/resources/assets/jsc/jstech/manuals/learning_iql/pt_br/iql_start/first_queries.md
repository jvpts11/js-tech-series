---
section: iql_start
order: 364
---
# Suas primeiras consultas, passo a passo

Aqui você sai do zero e chega às suas primeiras respostas e ao seu primeiro pedido de trabalho. Cada passo mostra o que digitar e o que a rede responde. Se aparecer outra coisa para você, veja os problemas no fim da página.

## Antes de começar

1. Ligue o computador à rede com um cabo de dados ([](jsc:first_network)).
2. Ligue o Mainframe ([](jsc:mainframes)).
3. Coloque no computador um disco com espaço livre, porque é nele que cai o que você tirar da rede ([](jsc:local_storage)).
4. No prompt do computador, digite iql QUERY servers e aperte [[Enter]].

A rede está pronta quando a resposta lista os servidores dela, um por linha, ou diz "nenhuma linha", se ela ainda não tiver nenhum. Se aparecer "Network Operations Service indisponível", não tem nenhum motor rodando no Mainframe: inicie um na aba Serviços do Gerenciador de Rede ([](jsc:engine_services)).

> [!DEFINE] servidor
> Um computador da rede que guarda itens nos discos dele.

Para ver um resumo da rede inteira, digite net. Ele mostra o nome dela, se ela tem Mainframe, quantos servidores, computadores e Subframes estão nela, e quantos tipos de item ela guarda.

## Fazendo perguntas

Uma pergunta não muda nada, então pode testar à vontade.

Table: Suas primeiras leituras

| Você digita | A resposta |
| --- | --- |
| `iql QUERY disks` | Uma linha para cada disco, ou "nenhuma linha" |
| `iql QUERY servers` | Uma linha para cada servidor |
| `iql QUERY items WHERE qty > 100` | Os itens que a rede tem em quantidade maior que 100 |
| `iql QUERY items ORDER BY qty DESC LIMIT 2` | As 2 linhas com as maiores quantidades |

Em cada linha, o nome e os detalhes ficam à esquerda, e a quantidade, à direita. O prompt mostra 64 linhas, então uma resposta maior é cortada, a não ser que você peça mais com um LIMIT.

> [!DEFINE] tabela
> Uma lista que o QUERY lê, como discos, servidores ou itens.

As três tabelas que você acabou de ler têm os campos abaixo. Cada campo é uma informação sobre a linha.

Table: Os campos de três tabelas

| Tabela | Campos |
| --- | --- |
| disks | `disk, server, tier, size, used` |
| servers | `name, used, free, era` |
| items | `item, qty, server, tag, enchant` |

O tamanho de um disco ou de um servidor (size, used e free) é contado em itens. O ORDER BY coloca as linhas em ordem, por um dos campos, antes de mostrar. O DESC inverte essa ordem, então o maior vem primeiro. Já o LIMIT 2 para a resposta depois de 2 linhas. As outras tabelas estão em [QUERY e SELECT](jsc:query_and_select).

## Tirando itens da rede

1. Digite iql SELECT 64 iron_ingot e aperte [[Enter]].
2. Leia a resposta: ela diz que o SELECT entrou na fila, e para onde os itens vão.
3. Digite iql CRAFT 64 torch e aperte [[Enter]].
4. Leia a resposta: ela diz que o CRAFT entrou na fila.

A {{table}} mostra o seu primeiro trabalho.

Table: Seu primeiro trabalho

| Você digita | A resposta |
| --- | --- |
| `iql SELECT 64 iron_ingot` | `SELECT enfileirado: 64 Barra de Ferro -> armazenamento local` |
| `iql CRAFT 64 torch` | `CRAFT enfileirado: 64 Tocha` |

Um SELECT sem FROM pega os itens de qualquer lugar da rede. Para pegar de um servidor só, escreva FROM e o nome dele, do jeito que o QUERY servers mostra. A resposta usa o nome que o jogo mostra, e os itens vão para o armazenamento local, que são os discos deste computador.

De lá eles ainda precisam chegar na sua mão. Digite iql MOVE 64 iron_ingot TO INVENTORY, e eles vão para o seu inventário. O programa Rede, nas áreas de trabalho, também entrega ([](jsc:network_interactor)).

O CRAFT crafta itens, mas só aqueles para os quais a rede tem um padrão ([](jsc:how_autocrafting_works)). O que ele faz fica na rede, então use um SELECT quando quiser pegar.

## Acompanhando o trabalho

Digite interac ops no prompt para ver o trabalho que ainda está rodando. O Gerenciador de Rede também mostra as Operações em andamento ([](jsc:network_manager)). Se faltar alguma coisa, a Operação avisa quando termina, e iql QUERY operations mostra as últimas, cada uma com o estado em que acabou.

## Se algo der errado

> [!PROBLEM] A resposta diz "sintaxe: esperava um item".
> Faltou o nome do item depois da ação, como iron_ingot.

> [!PROBLEM] A resposta diz "sintaxe: quantidades em porcentagem ainda não são suportadas".
> Troque a porcentagem por um número de itens, como 50.

> [!PROBLEM] A resposta diz "sintaxe: SELECT não tem destino TO".
> O SELECT sempre traz os itens para este computador, então tire o TO. Para levar itens de um lugar para outro, use MOVE.

> [!PROBLEM] A resposta diz "sintaxe: DELETE exporta para fora da rede e precisa de um destino TO".
> Coloque TO e o nome do barramento por onde os itens vão sair.

> [!PROBLEM] A resposta diz "sintaxe: MOVE é interno e precisa de FROM e TO".
> Diga os dois lugares: FROM, de onde os itens saem, e TO, para onde eles vão.

> [!PROBLEM] A resposta diz "sintaxe: FROM não é válido em uma leitura".
> Uma consulta só lê. Tire o FROM, ou use uma ação que leva itens.

> [!PROBLEM] A resposta diz "sintaxe: nível de prioridade desconhecido".
> Use um dos níveis que a resposta mostra: LOW, MEDIUM_LOW, MEDIUM, MEDIUM_HIGH ou HIGH.

> [!PROBLEM] A resposta diz "sintaxe: verbo desconhecido", e depois uma palavra.
> Confira se a palavra da ação está escrita certo. As que existem estão no [catálogo](jsc:operations_catalogue).

> [!PROBLEM] A resposta diz "item desconhecido", e depois o nome.
> A rede não conhece esse nome. Confira como ele se escreve, ou use o id completo, como minecraft:iron_ingot.

> [!PROBLEM] A resposta diz "nenhum servidor chamado", e depois o nome.
> Nenhum servidor tem esse nome. O QUERY servers mostra os nomes que existem.

> [!PROBLEM] A resposta diz "sintaxe: esperava um objeto para consultar".
> Diga o que consultar depois de QUERY, como disks ou items.

> [!PROBLEM] A resposta diz "Nenhuma tabela se chama", e depois uma palavra.
> A palavra depois de QUERY não é uma tabela da rede. Use uma das que estão em [QUERY e SELECT](jsc:query_and_select).

> [!PROBLEM] A resposta diz "nenhum padrão crafta", e depois o nome do item.
> A rede não tem um padrão para esse item ([](jsc:how_autocrafting_works)).

> [!PROBLEM] A resposta diz "Network Operations Service indisponível".
> Não tem nenhum motor rodando no Mainframe. Inicie um na aba Serviços do Gerenciador de Rede ([](jsc:engine_services)).

> [!PROBLEM] A resposta diz "a rede não tem um Mainframe em execução".
> Ligue o Mainframe.

> [!PROBLEM] O SELECT entrou na fila, e nada chega ao computador.
> O computador está sem disco, ou com os discos cheios. Coloque um disco, ou abra espaço nele ([](jsc:local_storage)).

> [!SEE] jsc:query_and_select, jsc:operations_catalogue, jsc:iql_errors
