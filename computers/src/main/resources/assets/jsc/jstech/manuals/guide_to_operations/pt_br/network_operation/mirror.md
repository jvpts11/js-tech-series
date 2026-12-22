---
section: network_operation
order: 105
icon: jsc:server
---
# O Mirror

O Mirror é de onde os computadores da sua rede pegam pacotes pelo nome, sem disco em nenhuma unidade: programas, áreas de trabalho, atualizações, e o que os jogadores publicam. Uma rede tem um Mirror quando um dos computadores dela roda o programa Mirror Server. Ele serve o que você traz para ele e mais nada, então enchê-lo é como a sua rede consegue software.

> [!DEFINE] O Mirror
> O serviço de pacotes de uma rede: um ou mais Mirror Servers, cada um servindo os pacotes que guarda.

## O seu primeiro Mirror

Qualquer computador da era Legacy em diante pode ser o Mirror, o Mainframe também, com Linux, Frames, um BSD ou Solarix. O programa ocupa 128 megabytes (MB) de disco e 64 MB de memória de acesso aleatório (RAM).

1. Ache o disco do Mirror Server, num prédio abandonado ou vendido por um Programador, e coloque-o numa unidade ligada ao computador ([](jsc:drives)).
2. Digite install mirror-server no prompt do computador.
3. Coloque na unidade o disco do sistema que os seus computadores rodam. Ele traz as áreas de trabalho do sistema, uma parte dos programas dele, e a imagem de boot.
4. Digite mirror upload para ver o que o disco pode trazer, e depois diga o repositório, como em mirror upload arch.
5. Em qualquer computador da rede, instale pelo nome com o gerenciador de pacotes dele ([](jsc:programs)).

Os outros programas de um sistema vêm em discos próprios: coloque cada um na unidade e envie do mesmo jeito. O Mirror responde enquanto o computador dele está ligado. Uma rede pode ter vários, e cada computador acha o que qualquer um deles guarda.

Num computador com área de trabalho, você faz o mesmo na janela do Mirror Server, que tem uma página própria ([](jsc:mirror_servers)).

Table: O comando mirror, no computador que roda o Mirror Server

| Comando | O que faz |
| --- | --- |
| `mirror` | Mostra cada repositório, quanto dele o mirror guarda, e o que está enchendo agora. |
| `mirror upload` | Lista o que o disco na unidade e os computadores da rede podem trazer. |
| `mirror upload arch` | Traz o que o disco tem daquele repositório. |
| `mirror upload arch desk` | Traz o que o computador chamado desk instalou dele. |
| `mirror sync mirror.lighthouse.fed` | Copia o que outro mirror guarda e falta neste. Sem endereço, pergunta de novo ao último. |
| `mirror restore` | Restaura um repositório inteiro a partir da fita de backup dele numa biblioteca de fitas. |
| `mirror missing arch` | Lista os pacotes que faltam no repositório, e onde conseguir cada um. |
| `mirror new alex` | Cria ppa/alex, um repositório onde os jogadores da rede publicam. |

## O que os jogadores publicam

Você publica um pacote seu com o comando sgpack: compile-o com sgpack build e depois publique com sgpack publish. Ele vai para o primeiro repositório de jogadores da rede que deixe você publicar. Publicar um nome que já está lá substitui aquele pacote, e é assim que você lança uma correção. Retire um pacote com sgpack unpublish.

## Se algo der errado

> [!PROBLEM] não foi possível resolver mirror://
> Este computador não está em uma rede com um Mirror. Conecte-o a uma, ou inicie um Mirror Server na sua rede.

> [!PROBLEM] não foi possível localizar o pacote
> O Mirror ainda não guarda aquele pacote. Digite mirror missing e o repositório, no mirror, para ver onde consegui-lo.

> [!PROBLEM] o Mirror Server não está servindo
> O computador dele não está em nenhuma rede, ou o serviço está parado. Ligue o cabo de dados, e inicie o serviço de novo.

> [!PROBLEM] nenhum disco nas unidades deste computador traz pacotes daquele repositório
> Coloque na unidade o disco de um sistema daquele repositório, ou de um programa que rode nele.

> [!PROBLEM] nenhum Mirror Server desta rede guarda um repositório de jogadores onde você possa publicar
> Crie um com mirror new e um nome, no mirror.

> [!PROBLEM] isto não é um package
> Faça a compilação do pacote com sgpack build primeiro.

> [!SEE] jsc:mirror_servers, jsc:programs, jsc:network_boot
