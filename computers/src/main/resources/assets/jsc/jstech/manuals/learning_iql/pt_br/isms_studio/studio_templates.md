---
section: isms_studio
order: 406
---
# Os modelos e a Referência da IQL

Um modelo é uma instrução com espaços em branco, que você preenche antes de rodar. É útil quando você sabe o que quer, mas não lembra como se escreve. O Gerenciador de Modelos, no menu Exibir do estúdio ([](jsc:studio_overview)), tem oito deles. Clique em um, e ele abre em uma consulta nova.

> [!DEFINE] Modelo
> Uma instrução pronta, com espaços em branco que você preenche antes de ela rodar.

Table: Os oito modelos

| Modelo | A instrução que ele abre |
| --- | --- |
| Consultar uma tabela | `QUERY <table, table, items> WHERE <column, column, qty> < <value, number, 64> ORDER BY <column, column, qty> DESC LIMIT <rows, number, 100>;` |
| Contar um item | `COUNT <item, name, iron_ingot>;` |
| Craftar um item | `CRAFT <quantity, number, 64> <item, name, iron_ingot>;` |
| Criar uma view | `CREATE VIEW <name, name, low_stock> AS QUERY items WHERE qty < <value, number, 64>;` |
| Criar um procedimento | `CREATE PROCEDURE <name, name, restock> AS { CRAFT <quantity, number, 64> <item, name, torch>; };` |
| Criar um trabalho | `CREATE JOB <name, name, nightly_vacuum> AS VACUUM EVERY <interval, interval, 20m>;` |
| Guardar um item à mão | `LOCK <quantity, number, 64> <item, name, diamond>;` |
| Atualizar um item | `UPDATE <quantity, number, 1> <item, name, iron_sword> SET REPAIR;` |

Cada espaço em branco tem três partes entre os sinais < e >: um nome, um tipo e um valor inicial. Por exemplo, <quantity, number, 64> é um espaço chamado quantity, do tipo number, que começa com o valor 64.

1. Clique em um modelo no Gerenciador de Modelos.
2. Aperte [[Ctrl]]+[[Shift]]+[[M]] para preencher os espaços da consulta atual.
3. Na janela Especificar Valores para Parâmetros de Modelo, cada espaço aparece com o nome e o tipo, e o valor inicial já está no campo. Mude o que quiser e aperte OK.
4. Agora os espaços do script têm os seus valores. Aperte [[F5]] para rodar.

Você também pode colocar espaços em branco nos seus próprios scripts, desse mesmo jeito, e guardar o arquivo para usar de novo. A janela pergunta seis por vez: se houver mais, aperte as teclas outra vez. E dois espaços com o mesmo nome recebem o mesmo valor.

## A Referência da IQL

Aperte [[F1]] para abrir a Referência da IQL, que lista cada instrução e o que ela faz. A {{table}} traz a mesma lista, com a explicação que o estúdio dá.

Table: A Referência da IQL

| Como se escreve | O que faz |
| --- | --- |
| `QUERY table [WHERE ...] [ORDER BY ...] [LIMIT n]` | Lê as linhas de uma tabela. |
| `COUNT item` | Conta um item que a rede guarda. |
| `SELECT n item` | Traz um item para este computador. |
| `INSERT n item` | Guarda um item deste computador. |
| `DELETE n item TO place` | Manda um item para fora da rede. |
| `MOVE n item FROM server TO server` | Leva um item de um servidor para outro. |
| `DROP n item` | Destrói um item, de vez. |
| `CRAFT n item` | Faz um item a partir das receitas dele. |
| `CRAFT n PATTERN 'name'` | Faz o que o padrão com esse nome faz, um tipo de item que o id sozinho não distingue. |
| `UPDATE n item SET action` | Muda um item com uma placa de uso pessoal. |
| `LOCK n item / UNLOCK item` | Reserva um item, ou solta ele. |
| `ANALYZE / REINDEX / VACUUM` | Cuida do índice. |
| `CREATE VIEW name AS query` | Salva uma consulta com um nome. |
| `CREATE PROCEDURE name AS { ... }` | Salva instruções para rodar juntas. |
| `CREATE JOB name AS ... EVERY time` | Roda instruções de tempos em tempos, ou com uma condição. |
| `EXEC name` | Roda um procedimento salvo. |
| `WHERE / ORDER BY / LIMIT` | O WHERE fica com as linhas que combinam, o ORDER BY coloca em ordem, e o LIMIT para depois de tantas. |
| `; --` | Um ponto e vírgula termina uma instrução; dois traços começam um comentário. |

A linguagem tem mais do que essa lista: as instruções para bancos de dados e tabelas ([](jsc:databases_master)), para barramentos e interfaces ([](jsc:set_bus)) e para outras redes ([](jsc:send_receive)).

## Se algo der errado

> [!PROBLEM] [[Ctrl]]+[[Shift]]+[[M]] responde "Esta consulta não tem parâmetros de modelo."
> Abra um modelo no Gerenciador de Modelos, ou escreva um espaço em branco com as duas vírgulas: um nome, um tipo e um valor.

> [!PROBLEM] Você rodou um modelo, e ele dá erro em um sinal <.
> Os espaços ainda estão em branco. Aperte [[Ctrl]]+[[Shift]]+[[M]] e preencha antes de rodar.

> [!SEE] jsc:first_queries, jsc:query_and_select, jsc:iql_count, jsc:insert_delete_move_drop, jsc:iql_craft, jsc:update_cards, jsc:lock_unlock, jsc:iql_views, jsc:iql_procedures, jsc:iql_jobs
