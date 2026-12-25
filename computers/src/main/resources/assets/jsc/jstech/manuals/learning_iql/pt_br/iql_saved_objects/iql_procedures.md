---
section: iql_saved_objects
order: 379
---
# Procedimentos e EXEC

> [!DEFINE] procedimento
> Uma lista de instruções salva com um nome. O EXEC roda todas elas, em ordem.

Um procedimento é uma lista de instruções salva com um nome só. Quando você roda ele com EXEC, as instruções vão uma depois da outra, então uma linha faz várias coisas de uma vez: buscar tudo o que uma construção precisa, por exemplo, ou ajustar uma fileira de barramentos.

```iql restock.iql
CREATE PROCEDURE restock AS { SELECT 64 iron_ingot; SELECT 64 gold_ingot }
```

1. Digite CREATE PROCEDURE, um nome, AS e as instruções entre chaves, com ponto e vírgula depois de cada uma, menos da última. No prompt, coloque iql na frente, e tudo tem que caber em uma linha.
2. Aperte [[Enter]] para salvar. A resposta é "procedure restock criado".
3. Para rodar, digite EXEC e o nome, como EXEC restock.

Um procedimento também pode ter uma instrução só, e aí não precisa das chaves. PROC quer dizer o mesmo que PROCEDURE, e CALL, o mesmo que EXEC. Se o procedimento for comprido, use o estúdio, em que uma instrução pode ocupar várias linhas ([](jsc:studio_queries)).

As instruções rodam em ordem. Se uma falhar, o procedimento para ali, e as que vieram antes já rodaram. Repare que cada instrução só dá início ao trabalho dela: num SELECT seguido de um CRAFT, o CRAFT não espera os itens chegarem. Para esperar, coloque um WAIT entre as duas. E para dar valores diferentes a cada vez que rodar, use parâmetros ([](jsc:databases_procedures)).

Os procedimentos precisam dos mesmos motores que as views, então o NextgreIQL também não aceita ([](jsc:iql_views)). O QUERY procedures lista os que existem, e DROP PROCEDURE com um nome apaga.

A {{table}} mostra as respostas para procedimentos.

Table: As respostas para procedimentos

| Resposta | O que significa |
| --- | --- |
| `procedure <nome> criado` | O procedimento foi salvo. |
| `o procedimento <nome> executou <n> comandos` | Todas as instruções rodaram, e a resposta diz quantas. |
| `o procedimento <nome> executou <n> instruções e espera <n> segundos antes do resto` | Ele chegou em um WAIT, e o resto roda quando der a hora. |
| `o procedimento <nome> parou no comando <n>: <erro>` | A instrução com esse número falhou, e o motivo vem depois. |
| `nenhum procedimento chamado <nome>` | Nenhum procedimento tem esse nome. |
| `procedure <nome> removido` | O procedimento foi apagado. |

Um procedimento pode rodar outro procedimento ou uma view, até 32 níveis um dentro do outro. E um pedido roda no máximo 4.096 instruções. Se passar de um desses limites, a rede para e avisa.

## Se algo der errado

> [!PROBLEM] CREATE PROCEDURE precisa de um nome e de um corpo AS
> Escreva um nome depois de PROCEDURE, e então AS e as instruções.

> [!PROBLEM] o procedimento <nome> parou no comando <n>: <erro>
> Corrija a instrução que falhou e rode o EXEC de novo. O número conta a partir da primeira instrução dentro das chaves.

> [!PROBLEM] A resposta termina com "o procedimento aceita 0 valores, não mais".
> Você digitou alguma coisa depois do nome, e o procedimento não tem parâmetros. Rode um procedimento por EXEC, e só dê valores para os que têm parâmetros ([](jsc:databases_procedures)).

> [!PROBLEM] recursão do IQL funda demais (um procedimento, uma view ou um gatilho que roda a si mesmo?)
> Um procedimento está rodando a si mesmo, direto ou por meio de outro. Desfaça essa volta.

> [!PROBLEM] o IQL parou depois de 4096 instruções num só pedido (procedimentos rodando outros vezes demais?)
> Diminua a quantidade de instruções dos procedimentos, ou divida o trabalho em vários pedidos.

> [!PROBLEM] EXEC precisa de um nome de procedimento
> Faltou o nome depois de EXEC.

> [!PROBLEM] nenhum procedimento chamado <nome>
> Confira o nome, ou crie o procedimento antes.

> [!PROBLEM] DROP PROCEDURE precisa de um nome
> Faltou o nome depois de DROP PROCEDURE.

> [!SEE] jsc:iql_views, jsc:iql_jobs, jsc:midsoft_iql_server
