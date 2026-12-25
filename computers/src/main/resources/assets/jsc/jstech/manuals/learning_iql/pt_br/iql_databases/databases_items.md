---
section: iql_databases
order: 383
---
# Tabelas de itens

Uma tabela de itens guarda itens de verdade, com uma linha para cada tipo e a quantidade dele. Os itens continuam nos servidores da rede, só que ficam reservados para a tabela, e mais nada mexe neles: nenhum craft gasta, e um SELECT sem FROM não pega. Serve para separar do resto os diamantes de um projeto, por exemplo, ou o estoque de uma loja.

Antes, você precisa de um banco de dados seu ([](jsc:databases_master)). O exemplo usa um chamado shop.

```iql ores.iql
CREATE TABLE ores AS ITEMS (price REAL);
MOVE 64 iron_ore FROM items TO shop.ores;
SELECT 8 iron_ore FROM shop.ores;
MOVE * FROM shop TO master.items;
```

1. Digite USE shop, e depois CREATE TABLE, um nome e AS ITEMS. Se a tabela tiver colunas próprias, elas vão entre parênteses no fim.
2. Para colocar itens nela, use MOVE com FROM items e TO e o nome da tabela. Eles precisam estar livres nos servidores do banco. A resposta é "64 Minério de Ferro passaram para shop.ores."
3. Para liberar, faça o contrário: MOVE com FROM a tabela e TO items. Ou use SELECT com FROM a tabela, que traz os itens para o seu computador.
4. Um MOVE * FROM com o nome do banco TO master.items libera todos os itens de todas as tabelas dele.

Colocar itens numa tabela, ou tirar, é instantâneo, porque eles nem saem dos discos: só muda quem está segurando. Para ler a tabela, use QUERY * FROM shop.ores, que mostra as colunas item e qty, e depois as colunas próprias dela. Enquanto a tabela segura um item, ele sai da tabela items: o QUERY items conta só o que sobrou para o resto da rede.

As linhas dela só entram e saem com os verbos de itens: MOVE, SELECT, DELETE e DROP. Um INSERT INTO com valores é recusado, porque escrever uma linha ali seria inventar itens, e um DELETE FROM também é. Já as colunas próprias da tabela são suas, e quem escreve nelas é o UPDATE: UPDATE shop.ores SET price = 2.5 WHERE item = 'iron_ore'. Enquanto você não escrever nada, a coluna fica com o DEFAULT dela, ou com NULL se não tiver um. As colunas item e qty você não consegue mudar. E quando o último item daquele tipo sai da tabela, o que você escreveu para ele vai junto. Nenhum verbo de itens roda dentro de uma transação, porque um item que já foi levado não tem como voltar atrás.

Um banco com servidores só dele só aceita itens que estejam neles. Se a resposta disser que os itens estão em outro lugar, use antes um MOVE para um dos servidores do banco.

## Vendo onde eles estão

O detalhe do Interator de Rede mostra onde cada item está, por tabela e por servidor ([](jsc:network_interactor)). E o pedido Avançado dele deixa você escolher de quais tabelas tirar.

## Se algo der errado

> [!PROBLEM] A resposta diz que só alguns dos itens estão livres para passar para a tabela.
> Os outros estão em outro lugar, ou reservados para outra tabela. Leve menos, ou libere eles antes.

> [!PROBLEM] A resposta diz que só alguns "estão livres nos servidores de" um banco.
> O banco tem servidores só dele, e o resto dos itens está em outros. Leve eles para um dos servidores do banco com MOVE, pelo nome do servidor, e só então para a tabela.

> [!PROBLEM] A resposta diz que a tabela "não guarda itens: CREATE TABLE ... AS ITEMS faz uma tabela que guarda".
> Essa é uma tabela de linhas. Crie uma com AS ITEMS e leve os itens para lá.

> [!PROBLEM] Um craft diz que faltam itens, e a rede tem eles.
> Uma tabela de itens está segurando, então o craft não encosta neles. Leve de volta para master.items o que o craft precisa.

> [!SEE] jsc:databases_master, jsc:databases_tables
