---
section: iql_recipe_list
order: 410
icon: jsc:mainframe
---
# Manter um estoque de um item

Estoque é quanto de um item a rede tem guardado. Muitas vezes você quer que esse número não caia: 512 barras de ferro sempre prontas para a próxima construção, por exemplo, e nunca menos que isso. O IQL tem três jeitos de pedir isso, e cada um funciona de uma forma. Escolha o que combina com o que você precisa.

> [!DEFINE] Estoque
> Quanto de um item a rede inteira tem, somando todos os servidores.

Os três só pedem crafts. Então a rede precisa ter um padrão para o item, um Computador de Crafting que consiga fazer ele, e os ingredientes ([](jsc:how_autocrafting_works)). A {{table}} mostra os jeitos de manter um estoque.

Table: Os jeitos de manter um estoque

| Jeito | Do que precisa | Quando usar |
| --- | --- | --- |
| KEEP, um nível que o Prophet Database mantém | O Prophet Database rodando no Mainframe | Se você já usa esse motor: é o jeito mais garantido |
| Um job que crafta enquanto o estoque está baixo | Qualquer motor rodando, e o Motor de Automação instalado no Mainframe | Se você quer ficar com o motor que veio no Mainframe |
| Um IF em uma ação, uma vez só | Qualquer motor rodando | Se você quer um pedido só, e não uma regra permanente |

## KEEP: diga o nível, e o motor cuida dele

O KEEP é do Prophet Database, um dos motores que um Mainframe pode rodar ([](jsc:prophet_database)). Você diz o item e o nível, e o motor descobre os crafts necessários para chegar lá e continuar lá. Ele conta o que já está a caminho, ou seja, o que está sendo craftado ou levado para o estoque, então só pede o que ainda falta.

1. Instale o Prophet Database no Mainframe e coloque ele para ser o motor da rede ([](jsc:engine_services)).
2. Abra o Prophet Reactive Console, o programa dele para a área de trabalho, em um computador da rede ([](jsc:prophet_console)).
3. Digite a linha do KEEP no console e aperte Aplicar.
4. Olhe a aba Estados, em que o item aparece com a situação dele.

Table: Linhas para o KEEP

| Linha | O que ela pede |
| --- | --- |
| `KEEP iron_ingot >= 512` | Pelo menos 512 barras de ferro, craftadas conforme precisar. |
| `KEEP iron_ingot BETWEEN 256 AND 512` | Entre 256 e 512 barras de ferro. |

Os espaços em volta do >= são obrigatórios, e as palavras BETWEEN e AND também. Um nome sem dois-pontos é do Minecraft, então iron_ingot é a barra de ferro do jogo. Um item de outro mod precisa do nome completo, com o nome do mod antes dos dois-pontos. E digite no console mesmo, porque o comando iql do prompt não conhece o KEEP.

Quando dá certo, o console responde com uma linha que termina em "mantido em 512 ou mais".

O motor olha a rede de tantos em tantos ticks. Um tick é um passo do jogo, e são 20 ticks por segundo.

> [!DEFINE] Tick
> Um passo do jogo. São 20 por segundo.

Table: As configurações do motor

| Configuração | Opções | Padrão |
| --- | --- | --- |
| Olhar a rede a cada | 20, 40, 100 ou 200 ticks: 1, 2, 5 ou 10 segundos | 20 ticks, 1 segundo |
| Pedir no máximo, num craft | 64, 256, 1.024 ou 4.096 itens | 1.024 itens |

As duas ficam na aba Configurações do console, junto com a que liga e desliga as reações. O Prophet Database só reage enquanto o Mainframe está ligado.

Existe também o watch, escrito como WATCH item < n DO instrução, que roda a instrução uma vez quando o nível passa do limite que você marcou. Dentro de um watch, CRAFT item TO n crafta o item até chegar naquele nível ([](jsc:prophet_watch)).

Um estado que diz Não consegue manter quer dizer que a rede não consegue chegar no nível agora.

## Um job: craftar enquanto o estoque está baixo

Um job é uma instrução salva que a rede roda sozinha ([](jsc:iql_jobs)). O Motor de Automação guarda os jobs e dispara cada um na hora certa, mas só enquanto o Mainframe está ligado.

> [!DEFINE] Motor de Automação
> O serviço do Mainframe que guarda os jobs e dispara eles na hora certa.

O job crafta um item a partir de um padrão, que é a receita que a rede tem para aquele item.

> [!DEFINE] Padrão
> A receita que a rede tem para um item, que diz com o que ele é craftado.

1. Instale o Motor de Automação no Mainframe ([](jsc:automation_engine)).
2. Confira se o Mainframe está ligado, e se tem um motor de IQL rodando.
3. Confira se a rede tem um padrão para o item ([](jsc:patterns)).
4. Digite o job no prompt, com iql na frente ([](jsc:where_to_type_iql)).

```table
{"caption": "Linhas para um job", "rows": [[{"words": "A cada minuto, craftar 64 enquanto houver menos de 512"}, {"literal": "CREATE JOB keep_iron AS CRAFT 64 iron_ingot IF qty < 512 EVERY 1m"}], [{"words": "Craftar 64 quando cair abaixo de 512"}, {"literal": "CREATE JOB restock_iron AS CRAFT 64 iron_ingot WHEN qty(iron_ingot) < 512"}]]}
```

A resposta é "job keep_iron criado".

A primeira linha olha o estoque a cada minuto e pede mais 64 até a rede ter 512. Use essa quando o estoque puder estar muito abaixo do nível. Só coloque um intervalo maior que o tempo de um craft, porque o job conta apenas o que já está na rede, e não o que está a caminho. Com um intervalo curto, ele acaba pedindo mais do que devia.

A segunda linha usa um gatilho WHEN, que dispara na borda de subida da condição, isto é, no momento em que ela deixa de ser falsa e passa a ser verdadeira. É uma vez só por momento desses, e nada mais enquanto ela continuar verdadeira. Então ela faz 64 cada vez que o estoque cai abaixo de 512, e, se isso não bastar para voltar a 512, fica por aí. Use essa para um estoque que já está cheio e vai diminuindo aos poucos.

> [!DEFINE] Borda de subida
> O momento em que uma condição passa de falsa para verdadeira.

O Gerenciador de Automação escreve esse segundo tipo de job para você, sem nada de IQL. O formulário se chama Repor abaixo de: você dá um item e uma quantidade, e ele cria um job que crafta essa quantidade quando o estoque cai abaixo dela ([](jsc:automation_manager)).

## Um IF: um craft só, se o estoque estiver baixo

Com um IF, uma ação só roda se a condição estiver valendo, e roda uma vez. Ela não volta sozinha, então isso serve para um pedido, e não para uma regra permanente.

A {{table}} mostra uma linha com IF.

```table
{"caption": "Uma linha com IF", "rows": [[{"words": "Craftar 64 só se o estoque estiver abaixo de 100"}, {"literal": "CRAFT 64 iron_ingot IF qty < 100"}]]}
```

O IF olha tudo o que a rede tem do item da ação. Se a condição não estiver valendo, a resposta é "o IF não se cumpriu, então o CRAFT não foi executado". Isso não é um erro: a linha foi aceita, e não precisou fazer nada.

## Se algo der errado

> [!PROBLEM] A resposta é "sintaxe: KEEP item >= n, ou KEEP item BETWEEN a AND b".
> Coloque os espaços em volta do >=, ou as palavras BETWEEN e AND, e um número para cada nível.

> [!PROBLEM] A resposta é "sintaxe: verbo desconhecido: KEEP".
> Você digitou no prompt, ou a rede usa outro motor. Digite no Prophet Reactive Console, numa rede em que o motor seja o Prophet Database.

> [!PROBLEM] A resposta é "nenhum item se chama steel_ingt".
> Confira o id do item. Um item de outro mod precisa do nome do mod antes dos dois-pontos.

> [!PROBLEM] A resposta é "os jobs ficam com o Motor de Automação; instale-o primeiro no Mainframe".
> Instale o Motor de Automação no Mainframe ([](jsc:automation_engine)).

> [!PROBLEM] Um estado diz Não consegue manter, ou o job dispara e o estoque não aumenta.
> A rede não consegue fazer o item. Dê a ela um padrão para ele e os ingredientes desse padrão. Depois, peça um craft você mesmo: a rede diz o que está faltando ([](jsc:when_a_craft_goes_wrong)).

> [!PROBLEM] Nada dispara com o Mainframe desligado.
> Ligue o Mainframe. Os jobs e o Prophet Database esperam por ele.

> [!SEE] jsc:iql_jobs, jsc:prophet_youriql, jsc:automation_manager, jsc:engines
