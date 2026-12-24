---
section: isms_studio
order: 407
---
# Bancos de dados no estúdio

Um banco de dados é um conjunto de tabelas que o motor da rede guarda, como uma lista de preços que você escreveu ([](jsc:databases_master)). O estúdio mostra os bancos da rede no Pesquisador de Objetos, e com ele você cria um, vê quanto ele pesa e olha como uma tabela é montada, cada coisa em uma janela. O banco que uma aba está usando aparece na barra de ferramentas: clique ali para escolher outro. O título da janela diz o nome da rede e desse banco.

## Novo Banco de Dados

No Pesquisador de Objetos, clique com o botão direito em Bancos de Dados e escolha Novo Banco de Dados...

1. Digite o nome do banco na página Geral.
2. Marque os servidores que vão guardar os dados. Ao lado de cada um está quanto do disco dele já foi usado. A opção Dedicar já vem marcada: ela dá os servidores só para esse banco, e o master para de escrever neles. Desmarque se quiser que ele divida os discos da rede.
3. Escolha o servidor em que o log vai ficar.
4. Confira os arquivos que o banco vai ter, com o caminho e o tamanho de cada um, e aperte OK.

Deu certo quando o banco novo aparece em Bancos de Dados, na árvore. O botão Script mostra a instrução que a janela vai rodar, do jeito que o CREATE DATABASE escreve, então você pode levar ela para uma aba de consulta.

## Propriedades do Banco de Dados

Clique com o botão direito em um banco seu e escolha Propriedades. A janela diz o estado dele, o tamanho, quantas tabelas e linhas ele tem, e quantas dessas linhas o Mainframe mantém na memória. Embaixo fica a lista dos arquivos, com o servidor, o caminho, o tamanho e o crescimento de cada um, e uma barra mostra o que ocupa eles: linhas de itens e linhas de tabelas. Se o banco estiver em Recovery Pending, ela diz qual servidor está faltando.

## Olhando uma tabela

Clique com o botão direito em uma tabela sua e escolha Design. Abre uma aba com as colunas dela: o nome, o tipo, se pode ficar vazia, e qual é a chave. Embaixo, as propriedades dizem se a tabela guarda itens, quantas linhas tem e quais gatilhos dispara ([](jsc:databases_tables)). Essa aba só mostra a tabela. Para mudar, escreva um ALTER TABLE em uma aba de consulta.

Na árvore, uma tabela se abre em colunas, gatilhos e índices. E Consultar as 100 Primeiras Linhas, no menu dela, lê a tabela.

## Mensagens

Quando o motor recusa uma instrução, ela aparece em vermelho na aba Mensagens, com o número que o Midsoft IQL Server dá, como Msg 208. A lista dos números está junto com as outras mensagens ([](jsc:iql_errors)).

## Se algo der errado

> [!PROBLEM] Novo Banco de Dados... não pode ser escolhido.
> O estúdio não está conectado. Confira se o Mainframe está ligado e rodando o Midsoft IQL Server ([](jsc:studio_overview)).

> [!PROBLEM] O banco não é criado, e uma mensagem diz que ele não conseguiu escrever os arquivos.
> Um dos servidores que você marcou está desligado ou sem espaço. Escolha outros, ou abra espaço nele.

> [!PROBLEM] Uma consulta diz "Nome de objeto inválido", ou que não há tabela com aquele nome, e a tabela está na árvore.
> A aba está usando outro banco. Escolha o banco da tabela na barra de ferramentas, ou escreva o nome dele na frente, como shop.prices.

> [!SEE] jsc:studio_explorer, jsc:databases_master
