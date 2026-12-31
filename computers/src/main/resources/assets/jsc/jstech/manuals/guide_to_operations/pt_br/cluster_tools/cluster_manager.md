---
section: cluster_tools
order: 155
icon: jsc:cluster_management_computer
---
# O Gerenciador de Cluster

O Gerenciador de Cluster é a janela que faz muitas máquinas virarem uma só. De uma mesa, você vê todos os servidores e todos os nós dos supercomputadores, liga e desliga eles, e instala sistemas e programas em todos ao mesmo tempo. Ele é um programa de área de trabalho e só instala em um Computador de Gerenciamento de Cluster ([](jsc:cluster_management_computers)), que precisa ter uma Placa de Interface de Cluster dentro ([](jsc:expansion_cards)).

Nenhum sistema traz o programa. Procure o DVD dele nas construções abandonadas da era Standard ([](jsc:abandoned_buildings)), compre de um Programador ([](jsc:computer_villagers)) ou instale pelo Mirror da rede, onde o nome dele é clustermgr ([](jsc:programs)).

Cada máquina de um cluster é um nó. E quais clusters você alcança depende da sua placa.

> [!DEFINE] Cluster
> Um grupo de máquinas que o Gerenciador de Cluster comanda como se fosse uma só: um supercomputador, ou uma seção de um datacenter.

> [!DEFINE] Nó
> Uma máquina de um cluster, que o Gerenciador de Cluster pode ligar, desligar, e na qual ele instala um sistema ou um programa.

> [!DEFINE] Alcance
> O que uma Placa de Interface de Cluster consegue comandar: os servidores dos datacenters, os supercomputadores e os clusters de inteligência artificial (IA), conforme a placa.

A janela roda no Frames XP em diante e nas áreas de trabalho do Linux, dos BSDs, dos UNIX e do Quince OS X. Em um computador sem área de trabalho, o [comando cluster](jsc:cluster_command) faz o mesmo trabalho. E sem a placa, a janela só diz "É necessária uma Placa de Interface de Cluster."

A {{table}} mostra as partes da janela:

Table: As partes da janela

| Parte | O que faz |
| --- | --- |
| Abas de cima | Inventário, Trabalhos, Imagens, Monitoramento, Alertas e, quando a rede tem um grupo de pesquisa, Pesquisa ([](jsc:server_groups)). |
| Inventário | Os GRUPOS ficam à esquerda: todas as máquinas, os supercomputadores, as seções de datacenter, os servidores avulsos e os grupos que você criar. Uma seção que tem Racks de IA leva a marca IA. Um cluster mostra as abas dele à direita, e um grupo de servidores mostra os servidores e o formulário para incluir mais um. |
| Abas de um supercomputador | NÓS, MAPA DO CLUSTER e FILA. |
| Abas de um datacenter | SERVIDORES, INVENTÁRIO e DIAGNÓSTICO. |
| Botões do rodapé | SISTEMA EM TODOS, PROGRAMA EM TODOS, LIGAR TUDO ou DESLIGAR TUDO, e CANCELAR JOB, explicados logo abaixo. |

Os botões do rodapé valem para todos os nós do cluster de uma vez:

Table: Os botões do rodapé

| Botão | O que faz |
| --- | --- |
| SISTEMA EM TODOS | Instala um sistema em todos os nós, a partir de um disco em uma unidade ligada ao computador ([](jsc:cluster_installs)). |
| PROGRAMA EM TODOS | Instala um programa em todos os nós, também a partir de um disco em uma unidade ligada. |
| LIGAR TUDO ou DESLIGAR TUDO | Liga ou desliga todos os nós do cluster. Não instala nada. |
| CANCELAR JOB | Para a instalação depois dos nós que já estão sendo gravados. |

Cada nó também tem os botões dele. SISTEMA e PROGRAMA instalam só naquele nó, e LIGAR e DESLIGAR só mexem na energia dele.

## Seções de datacenter

Uma seção de datacenter é o conjunto de servidores atrás de uma face de um Roteador de Servidores ([](jsc:server_router)). O botão BALANCEAMENTO troca o jeito como o roteador divide o trabalho entre eles: ROUND-ROBIN, depois MENOS CARREGADO, depois MANUAL, e volta ao começo. Cada modo está explicado na página dele ([](jsc:load_balancing)).

Em INVENTÁRIO, você vê o que a seção guarda. Clique em um item para retirar, ou solte uma pilha na janela para depositar.

## Os nomes

Para dar um nome, aperte RENOMEAR e digite. Um nome vazio volta para o padrão. Por padrão, os supercomputadores são SC-1, SC-2 e assim por diante, na ordem em que entraram na rede, e uma seção leva o nome do roteador e o número da etiqueta da face dela, de DC1 a DC5, como Roteador · DC1.

## O estado de cada nó

A linha de cada nó mostra o estado dele em letras maiúsculas:

Table: Os estados de um nó

| Estado | O que significa |
| --- | --- |
| ONLINE | O nó está rodando e trabalha para o cluster. |
| BAIA DESLIGADA | O nó está desligado. Aperte LIGAR. |
| SEM SISTEMA | O nó não tem sistema. Instale um com SISTEMA. |
| INSTALANDO | Um sistema ou um programa está sendo gravado nele agora. |
| INCOMPLETO | As peças dele não formam um computador que funcione. Abra a tela de montagem dele para ver o que falta. |
| SEM PHI | Um nó de supercomputador sem Phi: ele não soma crafts, mas ainda faz os trabalhos ([](jsc:supercomputers)). |
| PHI BAIXO | O Phi dele vale para menos slots do que o lugar em que ele está, então não soma crafts. |
| INERTE | Um nó de supercomputador depois do sexto: não soma crafts, mas ainda faz os trabalhos. |

## O diagnóstico

A aba DIAGNÓSTICO mostra como a seção está indo. No alto ficam três números do último minuto. A latência é quantos ticks um pedido leva desde que entra no roteador até a resposta do servidor, e aparece ao lado da base da seção. A vazão é quantos itens por segundo passam pela seção, ao lado do máximo que ela consegue. E o terceiro conta os alertas ativos.

> [!DEFINE] Latência base
> Quantos ticks os servidores de uma seção levam para responder quando não há mais nada atrapalhando, conforme os discos deles.

Embaixo está a última hora, minuto a minuto: a latência em âmbar e a vazão em azul, cada uma na sua escala. Depois do gráfico vêm os alertas que estão valendo agora, e há quanto tempo.

A {{table}} mostra os alertas de uma seção.

Table: Os alertas de uma seção

| Alerta | Nível | Quando aparece |
| --- | --- | --- |
| Discos quase cheios | WARN, depois ERROR | Os discos de um servidor chegam a 90%, e depois a 98%. |
| Rack acima do orçamento térmico | WARN | Um rack esquenta mais do que consegue resfriar. O alerta diz quanto as máquinas dele estão sendo seguradas. |
| Roteador no limite | WARN | O roteador já cuida de tantos racks quanto a era dele permite. |
| Latência acima do dobro da base | WARN | A latência do último minuto passou do dobro da base da seção. |

Todo alerta também vai para o log de eventos da rede quando começa. O da latência só vale enquanto ela está alta. Depois disso ela fica marcada no gráfico, e o rodapé da aba conta há quanto tempo foi e quanto durou.

## Se algo der errado

> [!PROBLEM] A janela diz "É necessária uma Placa de Interface de Cluster."
> Coloque uma Placa de Interface de Cluster no computador ([](jsc:expansion_cards)).

> [!PROBLEM] A lista não mostra nenhum supercomputador nem nenhuma seção.
> A placa pode ser antiga demais para eles: a página das instalações mostra o que cada uma alcança ([](jsc:cluster_installs)). Ou então os racks não estão atrás de um Roteador de Servidores, e aí não formam seção ([](jsc:datacenters)).

> [!PROBLEM] A janela diz "essa linha não é um nó que esta placa alcança".
> A placa não chega naquela máquina. Troque por uma mais nova.

> [!PROBLEM] O programa não instala.
> Ele só vai em um Computador de Gerenciamento de Cluster, e no Frames precisa do XP ou de um mais novo. Em outro sistema desse computador, use o comando cluster ([](jsc:cluster_command)).

> [!PROBLEM] A janela diz "selecione um cluster primeiro".
> Clique em um cluster na janela e aperte o botão de novo.

> [!SEE] jsc:server_groups, jsc:slurry, jsc:cluster_command, jsc:cluster_installs, jsc:supercomputers, jsc:datacenters, jsc:server_racks
