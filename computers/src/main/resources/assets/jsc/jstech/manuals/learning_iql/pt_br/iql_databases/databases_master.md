---
section: iql_databases
order: 381
---
# Bancos de dados: o master e os seus

Um banco de dados é um conjunto de tabelas que o motor da rede guarda. Você já lê um deles sem saber: os itens, os servidores e as Operações são tabelas de um banco chamado master. E dá para fazer os seus, para guardar o que a rede não guarda por você, como uma lista de preços, um registro do que você vendeu, ou itens separados para um projeto.

Você precisa de uma rede com um motor rodando, seja qual for, e de pelo menos um servidor ligado, com espaço nos discos. As instruções deste capítulo funcionam no prompt, depois de iql, no estúdio ([](jsc:studio_overview)) ou em um programa em Sigma ([](jsc:sigma_iql_connect)). Já o comando run não aceita elas.

> [!DEFINE] master
> O banco de dados que toda rede tem, com o catálogo de itens, as Operações, os servidores e as tabelas do sistema, que só mudam quando o mundo muda.

No master ficam as tabelas que você já lê com QUERY: items, servers, disks, operations e as outras. Nele também ficam as tabelas do sistema: tables, columns, views, procedures, jobs, hosts, dns, sessions, warnings e crafting. Dá para ler essas de qualquer banco, mas nenhuma instrução escreve nelas. Você até pode ter tabelas suas dentro do master, só que um banco seu é mais fácil de mudar de lugar, de esvaziar e de apagar.

## Fazendo um banco de dados

```iql shop.iql
CREATE DATABASE shop;
CREATE DATABASE ores ON srv-1, srv-2 LOG ON srv-3;
USE shop;
```

1. Digite CREATE DATABASE e um nome. Os arquivos dele vão para os servidores da rede, junto com os do master, e a resposta diz quais são.
2. Para dar servidores só dele, coloque ON e o nome de cada um, como o QUERY hosts mostra. O master para de escrever neles, então eles passam a ser só desse banco.
3. Para escolher onde fica o log, coloque LOG ON e um servidor. Sem isso, o log vai para o Mainframe, ou para o primeiro servidor do banco, se o Mainframe usar um sistema sem pastas, como o MC-NET. Se algum servidor não conseguir receber os arquivos, o banco não é criado, e o prompt diz quais servidores conferir.
4. Digite USE e o nome para trabalhar nele. A resposta é "O contexto de banco de dados mudou para 'shop'." Cada jogador e cada job continua no banco que escolheu até o servidor do jogo parar. Para voltar, use USE master.

O QUERY tables lista todas as tabelas de todos os bancos, com a quantidade de linhas de cada uma. Nas próximas páginas, você faz tabelas suas ([](jsc:databases_tables)) e tabelas que guardam itens de verdade ([](jsc:databases_items)).

Para usar a tabela de outro banco, escreva o nome do banco na frente, como shop.prices. E ALTER DATABASE shop ADD FILE ON srv-4 dá mais um arquivo ao banco, naquele servidor.

- Um banco com servidores só dele fica com esse servidor também: os itens dele podem ficar lá, e o master para de escrever nele. O último servidor em que o master escreve não pode ser dado a ninguém.
- Um banco que divide os discos da rede continua dividindo. Os itens dele ficam onde estão, e o master segue escrevendo naquele servidor.

## Onde ficam os arquivos

Cada motor escreve os arquivos de um banco na pasta dele, com os nomes dele ({{table}}). Um arquivo de dados cresce de 64 em 64 MB, conforme aumentam as linhas, os itens e os arquivos do banco.

Table: Os arquivos de cada motor para um banco chamado shop

| Motor | Arquivos de dados | Log |
| --- | --- | --- |
| Midsoft IQL Server | `shop.mdf`, e depois `shop_2.ndf` em cada servidor a mais | `shop_log.ldf` |
| NextgreIQL | `base/shop/16384.1`, e depois `16384.2` em cada servidor a mais | um segmento em `nx_wal` |
| Prophet YourIQL | `shop/shop.ibd`, e depois `shop_2.ibd` em cada servidor a mais | `ib_logfile0` |
| Prophet Database | `shop/shop01.dbf`, e depois `shop02.dbf` em cada servidor a mais | `shop/redo01.log` |

Se um servidor com um arquivo do banco estiver desligado ou sumir, o banco fica em Recovery Pending, e não dá para ler ele até o servidor voltar. O master nunca fica assim: só os itens daquele servidor é que esperam.

Quando você coloca um Mainframe numa rede, ele acha os bancos que têm arquivos nos servidores dela, e assume todos, com as tabelas e os itens.

## Esvaziando e apagando

O DROP DATABASE shop apaga o banco e os arquivos dele. O TRUNCATE DATABASE shop esvazia as tabelas, mas deixa elas lá. Os dois são recusados enquanto o banco tiver itens, e a resposta ensina como tirar tudo. Se quiser destruir os itens junto, coloque WITH ITEMS. O master não pode ser apagado, esvaziado nem alterado.

> [!WARNING] O DROP DATABASE e o TRUNCATE DATABASE rodam assim que você digita, sem perguntar nada, e só um backup traz as linhas de volta ([](jsc:backups)).

## Se algo der errado

> [!PROBLEM] A resposta diz que um servidor "não é um servidor desta rede em execução".
> O nome está errado, ou o servidor está desligado ou sem sistema. O QUERY hosts mostra os nomes, e quais estão ligados.

> [!PROBLEM] A resposta diz que o banco de dados não conseguiu escrever os arquivos.
> Um dos servidores que ela cita está desligado, ou com os discos cheios. Um banco novo precisa de 64 MB para os dados e 8 MB para o log.

> [!PROBLEM] A resposta diz que um servidor é o último em que o master escreve.
> O master precisa de pelo menos um servidor. Coloque mais um na rede, ou crie o banco sem ON.

> [!PROBLEM] A resposta diz que o banco de dados não pode ser aberto e fica Recovery Pending.
> Ligue ou devolva o servidor que ela cita. Se aparecer um ponto de interrogação no lugar do nome, é porque o servidor saiu da rede. Quando ele voltar, o banco se abre sozinho.

> [!PROBLEM] O DROP DATABASE diz que o banco guarda itens.
> Tire os itens antes, do jeito que a resposta mostra, ou coloque WITH ITEMS para destruir tudo.

> [!SEE] jsc:databases_tables, jsc:databases_items, jsc:studio_databases
