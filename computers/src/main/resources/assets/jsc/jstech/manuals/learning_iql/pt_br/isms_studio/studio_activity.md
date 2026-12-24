---
section: isms_studio
order: 405
---
# O Monitor de Atividade

O Monitor de Atividade mostra as Operações em andamento na rede, ou seja, o trabalho que ela está fazendo agora. Dê uma olhada nele quando um craft ou uma entrega demorar mais do que você esperava. Abra pelo menu Ferramentas, ou com o botão direito em Registro de Operações, no Pesquisador de Objetos. Enquanto estiver aberta, a lista se atualiza sozinha.

A linha de cima diz "Slots de crafting <usados> / <total>": quantos crafts os supercomputadores da rede estão fazendo agora, e quantos eles conseguem fazer ao mesmo tempo. Numa rede sem supercomputador, ela mostra 0 / 0, e os seus Computadores de Crafting craftam normalmente. À direita aparece "<n> em execução". Se nada estiver rodando, a lista diz "Nenhuma Operação em andamento."

Cada linha é uma Operação: o tipo, a prioridade, quando não é a normal, o item, uma barra que vai enchendo conforme os itens andam, e o estado. A {{table}} explica as palavras do estado.

Table: O estado de cada Operação

| Palavra | Grupo |
| --- | --- |
| concluída, em execução | andando |
| parcial, aguardando, na fila | esperando |
| falhou, bloqueada, descartada | parada |

Cada grupo tem uma cor, então dá para ver de longe quais Operações estão andando e quais estão esperando ou pararam. O que cada estado quer dizer está em [os estados de uma Operação](jsc:operation_states).

Clique na linha de uma Operação para abrir um menu com uma opção só, Cancelar Operação. Ela só funciona se a Operação já tiver um id. A rede então para aquela Operação, e o que já tinha chegado no destino fica lá ([](jsc:cancelling_and_the_log)).

Quando uma Operação termina, ela sai da lista. Para ver de novo, clique com o botão direito em Registro de Operações e escolha Consultar o Registro, que mostra as últimas 100.

## Se algo der errado

> [!PROBLEM] A lista diz "Nenhuma Operação em andamento."
> Peça um craft ou tire um item da rede, e a Operação aparece aqui. Um QUERY não aparece, porque ele só lê.

> [!PROBLEM] Cancelar Operação não pode ser escolhido em uma linha.
> Essa Operação ainda não tem um id. Espere um pouco, ou aperte [[Alt]]+[[Break]] na aba da consulta que começou ela.

> [!PROBLEM] Um craft não sai da fila.
> Ele está esperando a vez, um Computador de Crafting ou alguma coisa de que precisa. Veja por que um craft espera ou falha ([](jsc:when_a_craft_goes_wrong)).

> [!SEE] jsc:operations_catalogue, jsc:cancelling_and_the_log
