---
section: iql_databases
order: 386
---
# O que um banco de dados pesa

Um banco de dados ocupa espaço nos discos dos servidores e na memória do Mainframe, e mover itens pesa nos discos, nos cabos e nos processadores. Esta página diz a você onde cada um desses aparece.

## Nos discos

Cada arquivo de dados cresce em passos de 64 MB à medida que o seu banco de dados cresce, e o log cresce a cada mudança. O ISMS mostra os arquivos de cada banco de dados e o que os enche nas Propriedades do Banco de Dados ([](jsc:studio_databases)).

Os drives movem itens na sua própria velocidade: cerca de 30 itens por segundo num disco rígido, 125 num SSD e 875 num drive NVMe, cada item pesando 4 MB como dados. A configuração do servidor Velocidade dos drives ajusta esses números para o mundo todo.

## Na memória

O motor mantém cada linha do catálogo na memória do Mainframe, 128 bytes por linha, e cada linha das suas tabelas também. Quando a memória é curta, parte desse índice espera no disco, e o trabalho da rede fica mais lento na mesma medida: o htop no Mainframe mostra quanto do índice está na memória e o que espera ([](jsc:process_tools)). Um Memory Expansion Module, um Subframe, ou uma federação dá mais espaço ao índice.

## Sobre os Subframes

Os Subframes emprestam a sua memória ao índice. Os tipos de itens se dividem de a a z entre os frames, cada frame uma sequência de letras tão grande quanto a memória que empresta. Uma consulta de um tipo em outro frame paga um salto no cabo de dados: um cabo de fibra ou HBW é o mais curto, um cabo Ethernet o mais longo. O Mapa do Network Manager mostra isso na sua vista Índice: a parte de cada frame, as suas linhas, e o salto de cada ligação ([](jsc:network_manager)).

## Quando a energia cai

Um disco que perde a energia enquanto escreve pode perder o que estava escrevendo: um corte de energia ou uma fonte que falha pode corromper um arquivo, como um desarme térmico faz. Um sistema de arquivos com journal verifica-se e se recupera, um copy-on-write não precisa de nada. Um UPS, uma segunda fonte e backups em fita protegem os seus bancos de dados disso.

> [!PROBLEM] O trabalho da rede está lento, e o htop diz que a memória é curta.
> Acrescente memória ao Mainframe, um Memory Expansion Module, ou um Subframe.

> [!SEE] jsc:databases_master, jsc:near_data
