---
section: iql_verbs
order: 366
---
# QUERY e SELECT

A QUERY lê a rede e mostra o que ela tem, sem mexer em nada. Já o SELECT é uma Operação: ele tira itens da rede e traz para o armazenamento deste computador, o [armazenamento local](jsc:local_storage). Os dois aceitam WHERE, ORDER BY e LIMIT, que escolhem com quais linhas você quer trabalhar.

## QUERY

Depois de QUERY, diga qual tabela você quer ler, ou coloque um asterisco para ver todos os itens. Para ver um item só, pergunte por ele na tabela `items`: QUERY items WHERE item = iron_ingot. SHOW é a mesma coisa que QUERY.

A {{table}} mostra as tabelas que você pode consultar.

Table: As tabelas que você pode consultar

| Tabela | O que são as linhas |
| --- | --- |
| `items, or *` | Todos os itens que a rede tem. |
| `servers` | Todos os servidores da rede. |
| `operations` | As Operações em andamento, e depois as que estão no log. |
| `computers` | Os computadores da rede. |
| `recipes` | As receitas que a rede conhece. |
| `disks` | Os discos da rede. |
| `events` | Os eventos do mundo que a rede enxerga: os que estão acontecendo onde ela fica, e os que estão a caminho, se ela tiver a máquina que prevê aquele evento. |
| `power` | Cada servidor de um rack com PDU: em qual unidade do rack ele começa, quantos watts ele gasta, e se a baia dele está ligada. |
| `local` | O que este computador tem no armazenamento dele. |
| `locks` | Todas as travas feitas à mão ([](jsc:lock_unlock)). |
| `models` | Os modelos de IA que a rede conhece: name (o nome), kind (a arquitetura), parameters (quantos parâmetros tem), bytes (quanto ocupa no disco), window (a janela, em tokens), file (o arquivo), host (a máquina que guarda o arquivo) e loaded (as máquinas que estão com ele na memória). |
| `inventory` | O que você está carregando, num prompt em que você digita ([](jsc:insert_delete_move_drop)). |

As máquinas de outros mods que estão na rede têm as próprias tabelas. Chame a tabela pelo id, como QUERY mymod:reactors, ou só pela parte depois dos dois-pontos, se nenhuma outra tabela tiver esse nome. Cada linha é uma máquina, com as colunas dela (a unidade vai no cabeçalho) e com at, que é onde ela está.

Se nenhuma tabela tem aquele nome, a rede recusa: "Nenhuma tabela se chama <nome>". Se duas têm, ela pede o id.

```iql stock.iql
QUERY items WHERE qty > 100 ORDER BY qty DESC LIMIT 5
```

No prompt, cada linha da resposta traz o nome do item e onde ele está, à esquerda, e a quantidade à direita. Aparecem no máximo 64 linhas, a não ser que você peça mais com o LIMIT. Já o Management Studio mostra todas as colunas numa grade, e diz quantas linhas vieram, como "12 linhas" ([](jsc:studio_queries)).

A QUERY também tem uma forma mais longa, que escolhe as colunas, junta duas tabelas e faz somas. Você reconhece ela pelo FROM, que ali diz qual é a tabela: QUERY item, qty FROM items. Ela lê tanto as tabelas da rede quanto as que você cria ([](jsc:databases_tables)).

## SELECT

O SELECT tira itens da rede. Você digita uma quantidade, o item e, se quiser, um servidor. Com ALL no lugar da quantidade, ou sem quantidade nenhuma, ele pede tudo o que a rede puder dar, então SELECT ALL iron_ingot e SELECT iron_ingot fazem a mesma coisa.

1. Digite SELECT, uma quantidade e o item, como SELECT 64 iron_ingot.
2. Para tirar de um servidor só, coloque FROM e o nome dele, entre aspas se tiver espaço.
3. Aperte [[Enter]] e leia a resposta.

A {{table}} mostra as respostas do SELECT.

Table: As respostas do SELECT

| Resposta | O que significa |
| --- | --- |
| `SELECT enfileirado: <quantidade> <item> -> armazenamento local` | Os itens estão vindo para este computador. |
| `SELECT enfileirado: <quantidade> <item> de <servidor> -> armazenamento local` | A mesma coisa, mas saindo só daquele servidor. |
| `nada para selecionar` | Você digitou SELECT \*, e a rede não tem nenhum item. |
| `nenhum servidor chamado '<servidor>'` | Nenhum servidor tem esse nome. Confira como ele se escreve. |

Um asterisco pede todos os tipos de item de uma vez: SELECT \* coloca na fila um movimento para cada tipo que a rede tem, até 256 tipos. Nesse caso, a resposta diz "12 tipos de item" ou "1 tipo de item".

QUERY local mostra o que já chegou neste computador, e MOVE ... TO INVENTORY entrega para você ([](jsc:insert_delete_move_drop)). O item também pode ser escrito como o jogo mostra, entre aspas: SELECT 64 "Iron Ingot" ([](jsc:iql_names_quotes_columns)).

## WHERE: escolhendo as linhas

O WHERE deixa passar só as linhas que cumprem uma condição. Uma condição compara um campo com um valor, e entre os dois vai um operador. qty > 100, por exemplo, fica com as linhas em que a quantidade passa de 100.

A {{table}} mostra os operadores.

```table
{"caption": "Os operadores", "heads": ["Operador", "O que ele testa"], "rows": [[{"literal": "=  or  =="}, {"words": "Igual. Número se compara com número; em palavras, tanto faz maiúscula ou minúscula."}], [{"literal": "!="}, {"words": "Diferente."}], [{"literal": "<  >  <=  >="}, {"words": "Menor que, maior que, no máximo, no mínimo."}], [{"literal": "contains"}, {"words": "O texto tem aquela palavra dentro, com maiúsculas ou sem."}], [{"literal": "has"}, {"words": "O mesmo teste do contains."}], [{"literal": "like"}, {"words": "Um modelo, em que o * vale por qualquer pedaço de texto."}]]}
```

Junte condições com AND e OR, inverta uma com NOT, e agrupe com parênteses. O NOT vale primeiro, depois o AND, e por último o OR. Uma condição pode ter até 64 níveis de NOT e de parênteses, e até 256 comparações. Ela termina na primeira palavra que não faz parte dela, como IF, ORDER ou LIMIT.

```iql rare.iql
QUERY items WHERE name contains "rare" AND NOT damaged = true
```

## ORDER BY e LIMIT

O ORDER BY coloca as linhas em ordem por um campo: do menor para o maior, ou de A a Z nas palavras. Esse é o ASC, que já vem como padrão, e o DESC inverte. O LIMIT fica só com as primeiras linhas. Ele recebe uma contagem de linhas, de 1 em diante, e não uma porcentagem.

A {{table}} mostra como o prompt ordena uma QUERY.

Table: A ordem de uma QUERY no prompt

| Campo | Como as linhas ficam |
| --- | --- |
| `qty, count, amount, quantity` | Em ordem de número. |
| `name, item` | Em ordem alfabética, com maiúsculas ou sem. |
| `server` | Em ordem alfabética. |
| Qualquer outro campo | Não muda nada: a ordem fica como estava. |

A grade do Management Studio ordena por qualquer coluna da tabela. E, sem ORDER BY, o prompt mostra primeiro os itens que você mais tem.

Quando você usa ORDER BY e LIMIT juntos, primeiro todas as linhas são ordenadas, e só depois o LIMIT fica com as do começo. Então a consulta de exemplo lá em cima responde com os seus cinco maiores estoques. Sem LIMIT, o Management Studio e os programas recebem no máximo 4.096 linhas.

No SELECT e nas outras ações, o WHERE, o ORDER BY e o LIMIT escolhem com quais tipos de item a instrução vai trabalhar. SELECT * ORDER BY qty DESC LIMIT 5, por exemplo, traz os cinco tipos de item que você mais tem.

## Se algo der errado

> [!PROBLEM] sintaxe: não há tabela <servidor>
> Você colocou um servidor depois do FROM de uma QUERY, e ali vai uma tabela. Passe o servidor para o WHERE, como em QUERY items WHERE server = "Main Storage".

> [!PROBLEM] Nenhuma tabela se chama <item>
> A QUERY lê uma tabela, e não um item. Escreva QUERY items WHERE item = e o id do item.

> [!PROBLEM] item desconhecido: <nome>
> O WHERE não deixou passar nenhuma linha daquele item, então a resposta diz isso mesmo que ele exista. Confira o WHERE, o servidor depois do FROM, e o estoque com QUERY items.

> [!PROBLEM] esperava um nome de campo
> Coloque um campo antes do operador, como qty.

> [!PROBLEM] operador desconhecido: <texto>
> Use um dos operadores da {{table:-2}}.

> [!PROBLEM] nenhum servidor chamado '<servidor>'
> Confira o nome do servidor: QUERY servers mostra todos.

> [!SEE] jsc:iql_names_quotes_columns, jsc:iql_count, jsc:iql_limits
