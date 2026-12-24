---
section: iql_databases
order: 386
---
# O que um banco de dados pesa

Um banco de dados ocupa espaço nos discos dos servidores e na memória do Mainframe, e levar itens de um lado para o outro dá trabalho aos discos, aos cabos e aos processadores. Numa rede pequena, você nem percebe. Quando uma rede grande começa a ficar lenta, esta página mostra onde olhar e o que acrescentar.

## Nos discos

Cada arquivo de dados cresce de 64 em 64 MB, conforme o banco cresce, e o log aumenta a cada mudança. O ISMS mostra os arquivos de cada banco e o que ocupa eles, nas Propriedades do Banco de Dados ([](jsc:studio_databases)).

Cada tipo de disco leva itens na velocidade dele: cerca de 30 por segundo num HD, 125 num SSD e 875 num NVMe, com cada item pesando 4 MB. A configuração Velocidade dos drives, do servidor do jogo, muda esses números para o mundo inteiro.

## Na memória

O motor mantém na memória do Mainframe todas as linhas do catálogo, com 128 bytes cada uma, e também as linhas das suas tabelas. Uma linha é um tipo de item em um servidor: 10.000 diamantes no mesmo servidor são uma linha só, e uma picareta encantada é outra. Então muitas coisas diferentes pesam mais do que um monte da mesma coisa.

Um quarto da memória do Mainframe é para esse índice, e a memória de um Módulo de Expansão de Memória é toda dele. Quando falta memória, nada quebra: uma parte do índice espera no disco, e o trabalho da rede fica mais lento na mesma medida. Num Mainframe com Linux, o htop mostra quanto do índice está na memória e quanto está esperando ([](jsc:process_tools)). Para dar mais espaço ao índice, coloque um Módulo de Expansão de Memória ([](jsc:mainframe_modules)), um Subframe ([](jsc:subframes)), ou junte a rede a uma federação.

## Com Subframes

Os Subframes emprestam a memória deles para o índice. Os tipos de item são divididos entre os frames por letra, de a até z, e cada um fica com uma faixa do tamanho da memória que empresta. Quando a rede procura um tipo que está em outro frame, ela paga um salto pelo cabo de dados: o menor é com fibra ou HBW, e o maior, com um cabo Ethernet. O Mapa do Gerenciador de Rede mostra isso na visão Índice: a parte de cada frame, as linhas dele e o salto de cada ligação ([](jsc:network_manager)).

## Quando a energia cai

Um disco que fica sem energia no meio de uma gravação pode perder o que estava gravando. Uma queda de energia ou uma fonte que falha corrompe arquivos do mesmo jeito que um desligamento por calor. Um sistema de arquivos com journal se confere e se recupera sozinho, e um do tipo copy-on-write nem precisa disso. Para proteger os seus bancos, use um nobreak, uma bateria que assume quando a energia falha ([](jsc:upses)), uma segunda fonte e backups em fita ([](jsc:backups)).

## Se algo der errado

> [!PROBLEM] O trabalho da rede está lento, e o htop diz que a memória está curta.
> Coloque mais memória no Mainframe, um Módulo de Expansão de Memória ou um Subframe.

> [!PROBLEM] O trabalho da rede está lento, e não falta memória.
> O mais provável é que ele esteja esperando os discos. Passe o que você mais usa para discos mais rápidos, ou espalhe por mais servidores ([](jsc:storage_servers)).

> [!SEE] jsc:databases_master, jsc:near_data
