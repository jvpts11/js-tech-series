---
section: iql_start
order: 363
---
# Onde você digita IQL

Existem cinco lugares em que dá para usar IQL. Todos precisam que a rede já esteja funcionando, e cada um lê as instruções de um jeito um pouco diferente. A lista mostra os cinco, e o resto da página explica cada um. Se você está começando agora, vá pelo primeiro, o comando iql: todo computador da rede já tem ele.

> [!DEFINE] script
> Um arquivo com instruções de IQL, que a rede roda uma depois da outra.

Table: Os cinco lugares

| Lugar | Como chegar nele | Para que serve |
| --- | --- | --- |
| O comando iql | Digite iql no prompt, e depois uma instrução | Rodar uma instrução, ou algumas na mesma linha |
| IQL Server Management Studio (ISMS) | Abra o programa | Escrever e rodar scripts inteiros |
| `run` | Digite run e o nome de um arquivo no prompt | Rodar um arquivo de instruções |
| A classe Iql do Sigma | Escreva um programa em Sigma que use ela | Programas que falam com a rede |
| Gerenciador de Automação | Abra o programa e preencha o formulário | Trabalho que a rede repete para você |

Os cinco mandam o que você escreveu para o motor do Mainframe, então precisa ter um motor rodando nele ([](jsc:iql_engines_overview)). Pode ser qualquer um, menos para o ISMS, que só funciona com o Midsoft IQL Server. Você inicia e para os motores na aba Serviços do Gerenciador de Rede ([](jsc:engine_services)). O Midsoft IQL Server também tem um comando, o iqlengine, que só existe no próprio Mainframe: iqlengine status diz como ele está.

## O comando iql no prompt

Digite iql, um espaço e uma instrução, e aperte [[Enter]]. O comando também atende por operation, op e sql, então op SELECT 64 iron_ingot dá no mesmo. Se quiser, coloque a instrução inteira entre aspas, com -Q, -e ou -c na frente se você tem esse costume: iql -Q "SELECT 64 iron_ingot" é a mesma linha. Uma linha tem no máximo 256 caracteres num prompt de tela cheia, e 511 na janela de prompt de uma área de trabalho.

Só um computador que está em uma rede tem esse comando. Em qualquer outro, o prompt responde que não conhece a palavra iql.

Dá para colocar várias instruções na mesma linha, com um ponto e vírgula entre elas. Cada uma ganha a sua resposta, na ordem.

A resposta de uma leitura vem em linhas, 64 no máximo, a não ser que a instrução tenha um LIMIT próprio. Já um pedido de trabalho responde com uma linha só, como "SELECT enfileirado: 64 Barra de Ferro -> armazenamento local". Repare que ela usa o nome que o jogo mostra, e não o id.

> [!DEFINE] armazenamento local
> O espaço nos discos deste computador, para onde vai o que você tira da rede.

## IQL Server Management Studio (ISMS)

O IQL Server Management Studio (ISMS) é o programa para escrever scripts, ou seja, várias instruções no mesmo arquivo, com espaço para editar. Ele abre e salva arquivos que terminam em .iql. O ISMS é da Midsoft e vem em DVD: procure nos baús das construções abandonadas da era Standard ([](jsc:abandoned_buildings)), ou compre de um Programador ([](jsc:computer_villagers)). Ele precisa de um sistema com janelas, e do Midsoft IQL Server no Mainframe, da versão 2000 em diante ([](jsc:studio_overview)).

No ISMS, toda instrução termina com ponto e vírgula. Um comentário começa com dois traços e vai até o fim da linha. Para rodar o que você escreveu, use as teclas da tabela.

Table: As teclas do ISMS

| Tecla | O comando, como está no menu |
| --- | --- |
| `F5` | Executar |
| `Ctrl+E` | Executar Seleção |
| `Alt+Break` | Cancelar Execução da Consulta |
| `F1` | Referência da IQL |

Um script também pode pedir valores antes de rodar. Os parâmetros ficam entre sinais de menor e maior, com um tipo e um valor inicial, e a janela "Especificar Valores para Parâmetros de Modelo" mostra cada um como nome (tipo).

Os outros motores têm programas próprios que também aceitam instruções: o Nextgre Planner Studio ([](jsc:nextgre_planner_studio)), o Prophet Reactive Console ([](jsc:prophet_console)) e o Prophet IQL Developer ([](jsc:prophet_developer)).

## run, para um arquivo

O comando run roda um arquivo de IQL que está no disco do computador. Ele existe no MC-DOS, no Frames, no Linux, no UNIX e no MC-NET ([](jsc:mc_net)). Digite run, um espaço e o nome do arquivo. O computador precisa ter um disco, e o run só aceita arquivos que terminam em .iql.

O run aceita tudo o que o prompt aceita, até leituras e tabelas, e mostra a resposta de cada instrução. Um arquivo salvo pelo ISMS roda do jeito que está: o ponto e vírgula termina a instrução, e ela pode ocupar quantas linhas você quiser. Se o arquivo não tiver nenhum ponto e vírgula, cada linha é uma instrução. Comentários e linhas vazias são pulados.

Antes de rodar qualquer coisa, o run confere o arquivo inteiro. Se tiver um erro em algum lugar, nada acontece. Já se uma instrução for recusada no meio do caminho, o arquivo para ali, e as de cima já rodaram. Só tem uma coisa que o ISMS faz e o run não: perguntar os valores dos parâmetros de um script.

## A classe Iql do Sigma

O Sigma#, uma das linguagens de programação dos computadores, também fala com a rede. A {{table}} mostra os membros da classe Iql, que fica no namespace System.Network.

Table: Os membros da classe Iql

| Membro | O que devolve |
| --- | --- |
| `Run` | Um IqlResult, com Ok, Message e Rows |
| `Query` | As linhas de uma leitura |
| `Exec` | Um IqlResult, de um procedimento. Também aceita uma lista de textos, com os valores dos parâmetros dele. |
| `RunFile` | Um IqlResult, de um arquivo |
| `Connect` | Uma conexão com um dos bancos de dados da rede ([](jsc:sigma_iql_connect)) |

O jeito exato de chamar cada um está em [Iql](jsc:iql_library), no Livro do Sigma.

## Gerenciador de Automação

No Gerenciador de Automação ([](jsc:automation_manager)) você não digita IQL. Ele tem um formulário para criar trabalhos que se repetem, os jobs, de cinco tipos: Repor abaixo de, Crafting em Lote, Mover, IQL e Previsão. No tipo IQL, você escolhe um arquivo .iql do disco de sistema do Mainframe e diz, no campo A cada (30s), de quanto em quanto tempo ele roda. Os jobs também precisam do Motor de Automação instalado no Mainframe ([](jsc:automation_engine)). Se preferir, dá para escrever um job em IQL em qualquer um dos outros lugares ([](jsc:iql_jobs)).

## Se algo der errado

> [!PROBLEM] Você digita só iql, e a resposta mostra como usar o comando, com um exemplo.
> Faltou a instrução depois de iql.

> [!PROBLEM] O prompt não conhece a palavra iql.
> O computador não está em nenhuma rede. Ligue ele com um cabo de dados ([](jsc:data_cables)).

> [!PROBLEM] O prompt não conhece a palavra iqlengine.
> Só o Mainframe tem esse comando, e só com o Midsoft IQL Server instalado. Vá até o Mainframe, ou use a aba Serviços do Gerenciador de Rede ([](jsc:engine_services)).

> [!PROBLEM] O run diz "só é possível executar arquivos .iql".
> Mude o nome do arquivo para terminar em .iql, ou escreva as instruções em um arquivo .iql novo.

> [!PROBLEM] O run diz "erro de sintaxe em", e mostra uma instrução.
> Ele confere o arquivo todo antes, então nada rodou. Corrija a instrução que a mensagem mostra e rode de novo. Se ela estiver certa e ocupar várias linhas, coloque um ponto e vírgula no fim dela.

> [!PROBLEM] O ISMS diz "Nenhum Midsoft IQL Server compatível foi encontrado nesta rede."
> Confira se o Mainframe está ligado, e se o Midsoft IQL Server está instalado e rodando nele ([](jsc:engine_services)).

> [!PROBLEM] O ISMS diz que o Midsoft IQL Server não está instalado.
> Instale ele pelos Serviços de Rede do Gerenciador de Rede, como a mensagem diz ([](jsc:network_manager)).

> [!PROBLEM] Uma instrução responde "Network Operations Service indisponível".
> Não tem nenhum motor rodando no Mainframe. Inicie um na aba Serviços do Gerenciador de Rede ([](jsc:engine_services)).

> [!PROBLEM] O Gerenciador de Automação diz "Nenhum motor - instale o Motor de Automação no Mainframe".
> Instale o Motor de Automação no Mainframe e tente de novo.

> [!PROBLEM] A resposta diz "os jobs ficam com o Motor de Automação; instale-o primeiro no Mainframe".
> Instale o Motor de Automação no Mainframe antes de criar o job.

> [!SEE] jsc:isms_studio, jsc:automation_manager, jsc:iql_engines_overview
