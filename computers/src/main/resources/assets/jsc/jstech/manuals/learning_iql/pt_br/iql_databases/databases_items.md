---
section: iql_databases
order: 383
---
# Tabelas de itens

Uma tabela de itens guarda itens de verdade, uma linha para cada tipo, com quantos e as colunas próprias que tiver. Os itens ficam nos servidores da rede; a tabela os guarda à parte, para que nada mais os pegue.

```iql ores.iql
CREATE TABLE ores AS ITEMS (price REAL);
MOVE 64 iron_ore FROM items TO shop.ores;
SELECT 8 iron_ore FROM shop.ores;
MOVE * FROM shop TO master.items;
```

1. Digite CREATE TABLE, um nome, e AS ITEMS. As colunas próprias dela, se houver, vão entre parênteses depois.
2. Faça MOVE dos itens FROM items TO a tabela, para pô-los nela; eles precisam estar livres nos servidores do banco de dados.
3. Faça MOVE deles FROM a tabela TO items para soltá-los, ou SELECT deles FROM a tabela para tirá-los para o seu computador.
4. MOVE * FROM um banco de dados TO master.items solta todos os itens de todas as tabelas.

As linhas dela só mudam pelos verbos de itens: INSERT, MOVE, SELECT e DROP de itens. INSERT INTO com valores é recusado, já que uma linha escrita ali inventaria itens. Nenhum verbo de itens roda dentro de uma transação, pois itens movidos não podem ser postos de volta.

Um banco de dados com servidores próprios só aceita itens que estão neles. Mova os itens primeiro para um dos servidores dele quando a resposta disser que estão em outro lugar.

## Vendo onde estão

O detalhe do Network Interactor mostra onde um item está, por tabela e por servidor ([](jsc:network_interactor)). O pedido Avançado dele deixa você escolher as tabelas de onde um pedido tira.

> [!PROBLEM] A resposta diz que só alguns dos itens estão livres para entrar na tabela.
> O resto está em outro lugar, ou guardado por outra tabela. Mova menos, ou solte-os primeiro.

> [!SEE] jsc:databases_master, jsc:databases_tables
