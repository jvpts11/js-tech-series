---
section: network_operation
order: 108
icon: jsc:tape_library
covers_family: jsc:backups
---
# Backups e a Biblioteca de Fitas

Um disco que morre, um DROP sem querer, itens corrompidos que o Defrag não conseguiu consertar: qualquer um desses faz seus itens sumirem de vez. O Serviço de Backup existe para isso. Ele guarda uma cópia da rede e devolve o que se perdeu. O serviço roda em um servidor de rack, como o Serviço de Mensagens, e você mexe nele pelo Console de Backup, em qualquer computador com área de trabalho. O serviço guarda as tarefas e os backups, e é no console que você cria as tarefas e restaura.

> [!DEFINE] Serviço de Backup
> O serviço de um servidor de rack que faz e restaura os backups da rede.

> [!DEFINE] Console de Backup
> A janela do Serviço de Backup, com quatro abas: Tarefas, Fazer backup, Restaurar e Fitas.

## Do que você precisa

1. Do Serviço de Backup, em um servidor montado em um rack da rede ([](jsc:network_services)).
2. Do Console de Backup, no computador em que você quer trabalhar.
3. De um lugar para gravar: uma Biblioteca de Fitas com fitas, ou um disco de outro servidor.
4. Do Motor de Automação no Mainframe, se quiser backups com hora marcada ([](jsc:automation_engine)).

Os dois programas são da Vaultis, a partir da era Legacy, e se instalam como qualquer outro, pelo disco ou pelo Mirror ([](jsc:programs)).

A {{table}} mostra o que entra em um backup.

Table: O que um backup guarda

| Parte | O que é |
| --- | --- |
| Itens | O que está no armazenamento da rede. |
| Arquivos | Os arquivos da pasta pessoal de cada computador. |
| Configurações | As configurações de cada computador. |
| Padrões .craft | As receitas dos Computadores de Crafting da rede. |
| Scripts IQL e Sigma# | Os scripts de cada computador, e as views, procedures e tarefas salvas no Mainframe. |
| Imagens do sistema | O sistema de cada computador, para consertar um que se corrompeu. |
| Carteiras Teracoin | Os arquivos de carteira de cada computador. Cada um tem a chave do endereço dele, então perder o arquivo é perder as moedas. |

## Para onde ele vai

Uma tarefa grava os backups em uma Biblioteca de Fitas ou em um disco de outro servidor. Em um disco, o backup é um arquivo na pasta Backups, do tamanho do que ele guarda. Já a Biblioteca de Fitas é armazenamento frio: cabe muita coisa, mas é lenta. Para gravar, a fita precisa enrolar até o fim do que já está escrito, e para ler, até o ponto em que o backup está, e isso leva tempo. De uma ponta à outra, é 1 minuto em um Rolo de Fita e 2 em uma LTO-10.

A {{table}} mostra as fitas.

Table: As fitas

| Fita | Era | Quanto cabe |
| --- | --- | --- |
| Rolo de Fita | Vintage | 150 itens, 150 MB |
| Fita DLT | Legacy | 2.560 itens, 40 GB |
| Fita LTO-3 | Transition | 1.600 itens, 400 GB |
| Fita LTO-6 | Standard | 10.240 itens, 2,5 TB |
| Fita LTO-9 | Advanced | 73.728 itens, 18 TB |
| Fita LTO-10 | Exa | 122.880 itens, 30 TB |

Na fita, um item ocupa o mesmo que ocuparia em um disco da era dela. Uma biblioteca tem lugar para dez fitas, só da própria era, e atende a rede dos servidores que estão no mesmo rack. Ela usa o cabo do próprio rack, então continua funcionando com esses servidores desligados.

Para montar uma, faça como com um servidor: segure a biblioteca e clique na frente do gabinete de um rack da rede. Depois clique no gabinete com a mão vazia, para abrir a tela do rack, e coloque as fitas nos encaixes dela ([](jsc:rack_equipment)).

## Criando uma tarefa

1. No Console de Backup, apertar Nova tarefa..., na aba Tarefas. A aba Fazer backup abre com uma tarefa em branco.
2. Em Do que fazer backup, escrever o Nome da tarefa e marcar o que ela vai guardar. O nome é uma palavra só, com letras, dígitos e sublinhados, até 24 deles.
3. Em Onde, escolher A Biblioteca de Fitas ou O disco de outro servidor. Se a rede tiver mais de um, o botão Próxima passa por eles.
4. Em Quando, escolher À mão, ou Como tarefa do Motor de Automação, com o dia e a hora.
5. Apertar Criar. A tarefa entra na lista da aba Tarefas, e ali você pode usar Executar agora, Editar... e Apagar.

Aperte Executar agora uma vez, para testar. Quando a coluna Última execução disser concluído, o backup está feito e já aparece na aba Restaurar. O serviço guarda até 32 tarefas.

## Um backup em várias fitas

Se o backup é maior que o espaço que resta na fita, ele enche essa e continua na próxima que tiver lugar, com cada parte numerada. A tarefa só falha por falta de espaço quando nem todas as fitas juntas dão conta. Na aba Fitas, uma fita cheia mostra "cheia" depois da quantidade, e quando o último backup dela é um pedaço de um maior, a hora vem com, por exemplo, "parte 1 de 2".

## Quantos backups ficam guardados

Enquanto a rede consegue ver um backup, ele fica: seja em uma fita dentro de uma biblioteca, seja em um arquivo no disco de um computador da rede. Se você tirar a fita ou o pendrive e guardar em um baú, a rede ainda lembra dele, para o dia em que voltar, mas isso tem limite. Dos que estão fora de vista, ela lembra só dos mais novos de cada tarefa: 30 se a tarefa grava em disco, 256 se grava em fita. Passando disso, o mais antigo se perde para sempre, e a fita ou o arquivo em que ele estava não restaura mais nada.

Em uma fita cabem no máximo 64 backups. E nenhuma tarefa apaga arquivos antigos de um disco, então apague você os que não precisa mais, ou uma hora ele enche.

## Quando ele roda

Uma tarefa pode rodar à mão, pelo Executar agora, ou em uma hora marcada, todo dia ou em um dia da semana. A de hora marcada é também uma tarefa do Motor de Automação, que executa BACKUP e o nome dela naquela hora. É por isso que o Mainframe precisa ter o Motor de Automação.

## Restaurando

A aba Restaurar lista todos os backups da rede, do mais novo para o mais antigo. Escolha um e aperte Restaurar. Se ele está em um disco, volta na hora. Se está em uma fita, você espera ela enrolar até lá, e a barra mostra quanto falta. Quando o backup ocupa várias fitas, todas as partes são lidas, uma fita depois da outra.

Só tem uma regra para os itens: eles voltam apenas se deixaram de existir. A rede mantém um livro de perdas, onde anota o que um disco morto levou, o que o Defrag desistiu de consertar, o que um RAID 0 perdeu junto com um disco e o que um DROP destruiu. De cada item, a restauração devolve o menor número entre o que o backup tem e o que o livro perdeu depois que ele foi feito, e cada perda só volta uma vez, não importa qual backup você use. O que alguém retirou, exportou ou craftou ainda existe em algum lugar, então não volta. Ou seja, um backup desfaz um DROP, mas não um SELECT.

> [!DEFINE] Livro de perdas
> O registro que a rede faz dos itens que deixaram de existir: quando, quantos, como e onde.

Arquivos, configurações, padrões e scripts são gravados por cima do que existe agora. Uma imagem do sistema só volta nos computadores que você marcar, e deixa o sistema de cada um como era, o que conserta um que se corrompeu.

## As fitas

A aba Fitas mostra as fitas de uma biblioteca, com a etiqueta, o conteúdo e a última gravação de cada uma. Etiquetar escreve um nome na fita. Apagar limpa a fita, e os backups dela vão embora para sempre. Ejetar tira ela do encaixe, pela frente do rack. Nenhum dos dois mexe na fita que a unidade estiver usando.

## Se algo der errado

> [!PROBLEM] O console diz Nenhum Serviço de Backup está rodando nesta rede.
> Instale o Serviço de Backup em um servidor de um rack da rede e deixe o servidor ligado.

> [!PROBLEM] A última execução de uma tarefa diz sem espaço.
> As fitas ou o disco dela encheram. Coloque uma fita em branco na biblioteca, apague uma, ou escolha outro disco.

> [!PROBLEM] A última execução de uma tarefa diz sem para onde ir.
> A biblioteca está sem fitas, ou o servidor ou o disco dela sumiu. Edite a tarefa e escolha onde gravar.

> [!PROBLEM] A última execução de uma tarefa diz interrompido.
> A fita ou a biblioteca saiu da rede no meio da gravação. Coloque de volta e aperte Executar agora.

> [!PROBLEM] Uma tarefa com hora marcada nunca roda.
> Instale o Motor de Automação no Mainframe. Quando ele não existe, a barra de status avisa.

> [!PROBLEM] Uma restauração não devolve nada.
> Nada do que esse backup guarda se perdeu desde que ele foi feito, ou outra restauração já devolveu.

> [!PROBLEM] A restauração pede uma parte que está em uma fita fora da biblioteca.
> Esse backup ocupa várias fitas. Coloque todas de volta na biblioteca e restaure de novo.

> [!PROBLEM] O botão Criar continua apagado.
> Uma tarefa precisa de um nome, de pelo menos uma parte marcada e de um lugar para gravar. O nome é uma palavra só, com letras, dígitos e sublinhados, e a nota embaixo das partes avisa se o seu não serve. Se Onde diz que não há nenhum aqui, monte uma Biblioteca de Fitas ou coloque um disco em outro servidor.

> [!PROBLEM] A aba Fitas diz que não há nenhuma Biblioteca de Fitas nesta rede.
> Monte uma em um rack cujos servidores estejam nesta rede, e coloque nela fitas da mesma era.

> [!SEE] jsc:network_services, jsc:rack_equipment, jsc:automation_engine
