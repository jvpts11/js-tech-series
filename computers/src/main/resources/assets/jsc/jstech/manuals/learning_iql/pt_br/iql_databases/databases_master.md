---
section: iql_databases
order: 381
---
# Bancos de dados: o master e os seus

Toda rede com um motor em execução é um servidor IQL. O motor dela guarda bancos de dados, e você faz os seus ao lado do que toda rede tem.

> [!DEFINE] master
> O banco de dados que toda rede tem: o seu catálogo de itens, as suas Operations, os seus servidores, e as tabelas do sistema, que só o mundo muda.

O master guarda as tabelas que você já lê com QUERY: items, servers, disks, operations e as outras. Ele também guarda as tabelas do sistema: tables, columns, views, procedures, jobs, hosts, dns, sessions, warnings e crafting. Você as lê de qualquer banco de dados, e nenhuma instrução as escreve.

## Fazendo um banco de dados

```iql shop.iql
CREATE DATABASE shop;
CREATE DATABASE ores ON srv-1, srv-2 LOG ON srv-3;
USE shop;
```

1. Digite CREATE DATABASE e um nome. Os arquivos dele vão para os servidores da rede, ao lado dos do master.
2. Para dar a ele servidores próprios, acrescente ON e os nomes deles. O master para de escrever nesses servidores, que ficam só do banco de dados.
3. Acrescente LOG ON e um servidor para escolher onde fica o log; sem isso, o log vai para o Mainframe, ou para o primeiro dos seus servidores quando o Mainframe roda um sistema sem pastas, como o MC-NET. Se um servidor não consegue receber os arquivos, o banco de dados não é criado e o prompt diz quais servidores verificar.
4. Digite USE e o nome para trabalhar nele. Cada jogador e cada job guarda o banco de dados que usa.

Uma tabela de outro banco de dados é nomeada com o banco primeiro, como shop.prices. ALTER DATABASE shop ADD FILE ON srv-4 dá a um banco de dados mais um servidor. O último servidor em que o master escreve não pode ser dado.

## Onde ficam os arquivos dele

Cada motor escreve os arquivos de um banco de dados na sua própria pasta, com os seus próprios nomes ({{table}}). Um arquivo de dados cresce em passos de 64 MB à medida que crescem as linhas, os itens e os arquivos do banco de dados.

Table: Os arquivos de cada motor para um banco de dados chamado shop

| Motor | Arquivos de dados | Log |
| --- | --- | --- |
| Midsoft IQL Server | `shop.mdf`, depois `shop_2.ndf` em cada servidor a mais | `shop_log.ldf` |
| NextgreIQL | `base/shop/16384.1` em cada servidor | um segmento em `nx_wal` |
| Prophet YourIQL | `shop/shop.ibd` em cada servidor | `ib_logfile0` |
| Prophet Database | `shop/shop01.dbf` em cada servidor | `shop/redo01.log` |

Quando um servidor com um arquivo de um banco de dados está desligado ou sumiu, o banco de dados fica Recovery Pending: você não o lê até o servidor voltar. O master nunca fica; só os itens daquele servidor esperam.

Um Mainframe montado numa rede encontra os bancos de dados cujos arquivos estão nos seus servidores, e os assume com as suas tabelas e os seus itens.

## Esvaziando e descartando

DROP DATABASE shop descarta um banco de dados e apaga os arquivos dele. TRUNCATE DATABASE shop esvazia as tabelas dele e as mantém. Os dois são recusados enquanto o banco de dados guarda itens, e a resposta diz como tirá-los; acrescente WITH ITEMS para destruir os itens junto. O master não pode ser descartado, esvaziado nem alterado.

## Se algo der errado

> [!PROBLEM] A resposta diz que o banco de dados não pode ser aberto e está Recovery Pending.
> Ligue, ou recoloque, o servidor que a resposta nomeia. O banco de dados se abre sozinho quando ele voltar.

> [!PROBLEM] DROP DATABASE diz que o banco de dados guarda itens.
> Tire-os primeiro, como a resposta escreve, ou acrescente WITH ITEMS para destruí-los.

> [!SEE] jsc:databases_tables, jsc:databases_items, jsc:studio_databases
