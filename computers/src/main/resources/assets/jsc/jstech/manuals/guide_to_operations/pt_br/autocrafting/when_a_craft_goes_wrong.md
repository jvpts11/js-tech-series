---
section: autocrafting
order: 151
---
# Quando um craft dá errado

Um craft pode falhar antes de começar ou no meio do caminho, e ele sempre diz o motivo. Abra ele na aba Operations da janela Rede ([](jsc:network_interactor)) e leia a linha embaixo do estado. Esta página lista tudo o que essa linha pode dizer e o que você faz em cada caso.

Nas mensagens, `<item>` é o que estava sendo feito, `<máquina>` é o nome de uma máquina, e N e M são números.

Table: Antes de o craft começar

| O que você vê | O que isso quer dizer | Como resolver |
| --- | --- | --- |
| Nenhum craft começa. | Um craft só começa com o Mainframe ligado e com um sistema operacional. | Ligue o Mainframe e instale um sistema nele. |
| O craft fica esperando. | Todos os Computadores de Crafting estão ocupados, já que cada um faz um craft por vez, ou outra Operação está segurando o que este precisa. | Deixe ele esperar a vez. Com mais Computadores de Crafting, ou um Supercomputador, mais crafts rodam ao mesmo tempo. |
| `nada na rede sabe fazer <item>` | Nenhum padrão da rede faz o item. | Escreva um padrão para ele, de crafting table, de máquina ou de múltiplos estágios ([](jsc:patterns)). |
| `faltam N de <item>, que nada na rede faz` | O craft depende de uma matéria-prima que a rede não tem, e nenhum padrão faz ela. | Coloque essa quantidade no armazenamento, ou dê à rede um padrão que faça. |
| `o Mainframe desligou antes de conseguir fazer <item>` | O Mainframe parou enquanto calculava o plano. | Ligue ele e peça de novo. |
| O craft anda, mas devagar, e as máquinas dele ficam paradas de vez em quando. | O Computador de Crafting tem mais trabalho do que a velocidade dele dá conta: peças de uma era nova pesam bastante. | Coloque mais Placas de Crafting ou um processador mais rápido, monte mais Computadores de Crafting, ou um Supercomputador, que põe todos eles no mesmo craft ([](jsc:crafting_cards)). |
| A receita não aparece no plano. | Quem guarda a receita é um Computador de Crafting que está desligado. | Ligue esse Computador de Crafting. |

## Enquanto o craft roda

A {{table}} mostra o que um craft diz quando para no meio. Em um craft de muitas etapas, ele fala qual foi a máquina e qual foi o passo, na ordem em que os detalhes listam.

Table: Enquanto o craft roda

| O que você vê | O que isso quer dizer | Como resolver |
| --- | --- | --- |
| `<máquina> parou de aceitar no passo N de M` | A máquina não pegou nem devolveu nada durante todo o tempo de espera do padrão dela. | Olhe a máquina: abra espaço nela e coloque um Barramento de Recepção de Crafting na saída. |
| `<máquina> está sem energia, então parou no passo N de M` | A máquina usa energia e não tem nenhuma. | Leve energia até ela. |
| `nenhuma Interface de Crafting guardava o passo N de M` | Nenhuma interface tem o padrão dessa etapa de máquina. | Coloque o padrão da máquina em uma Interface de Crafting que um Computador de Crafting comande. |
| `os ingredientes para <item> acabaram` | O craft gastou um ingrediente que não existe mais no armazenamento. | Guarde mais desse ingrediente. |
| `a rede não tem armazenamento ligado para <item>: os servidores dela estão apagados ou saíram` | Nenhum servidor nem disco da rede responde. | Ligue os servidores e os racks deles, e confira os cabos. |
| `outra Operação estava segurando o <item> de que ela precisava` | Ele esperou um minuto sem nada andar, e desistiu. | Peça de novo quando a outra Operação terminar. |
| `não deu para planejar <item> de novo quando o mundo carregou: nada faz isso agora` | O jogo foi reiniciado no meio do craft, e o padrão não está mais lá. | Carregue o padrão de novo e peça outra vez. |

Já uma receita de máquina sozinha, ou um estágio de um padrão de múltiplos estágios, fala do próprio jeito:

Table: O que uma receita de máquina ou um pipeline diz

| O que você vê | O que isso quer dizer | Como resolver |
| --- | --- | --- |
| `a máquina que fazia <item> parou de aceitar qualquer coisa` | Nada se moveu na interface dela durante todo o tempo de espera. | Confira o espaço dentro da máquina e a saída dela, que precisa de um Barramento de Recepção de Crafting. |
| `a máquina que fazia <item> parou:`, e um motivo | Uma máquina desta série diz o que está errado com ela, como a lâmpada dela também mostra. | Resolva o que ela diz. |
| `a máquina que fazia <item> está sem energia` | A máquina usa energia e não tem nenhuma. | Leve energia até ela. |
| `a máquina que fazia <item> não recebeu mais`, e um ingrediente | A máquina tinha espaço, mas esse ingrediente acabou na rede. | Guarde mais dele. |
| `nenhuma Interface de Crafting guarda a receita de <item>` | Nenhuma interface tem o padrão da máquina. | Coloque o padrão em uma Interface de Crafting que um Computador de Crafting comande. |
| `a Interface de Crafting que guarda a receita de <item> não alimenta nenhuma máquina` | A interface que tem o padrão não está de frente para nada que ela possa alimentar. | Encoste ela na máquina, ou coloque roteadores no cabo dela ([](jsc:crafting_interfaces)). |
| `o padrão não tem estágios` | É um padrão de múltiplos estágios vazio. | Adicione estágios ao pipeline. |
| `o estágio N de M não pôde ser iniciado` | Um estágio de crafting table não tinha com o que começar. | Guarde os ingredientes dele e peça de novo. |
| `o estágio N de M falhou` | O estágio acabou sem fazer nada. | Confira a energia e o espaço da máquina desse estágio, e se a saída dela tem um Barramento de Recepção de Crafting. |

## Como um craft termina

Se o craft fez só uma parte do que você pediu, ele é parcial, e essa parte fica com você. Se não fez nada, ele falhou. Nos dois casos nada se perde: o que ele tinha separado, ou feito pela metade, volta para o armazenamento da rede.

O que já tinha entrado em uma máquina é outra história. As máquinas desta série devolvem o que nenhuma receita usou. A máquina de outro mod fica com o que recebeu, então olhe dentro dela antes do próximo craft e tire o que não devia estar lá.

Os oito estados de uma operação estão em [](jsc:operation_states).

Table: Como um craft termina

| O resultado | O que isso quer dizer | Como resolver |
| --- | --- | --- |
| `entregou N de M` | Um craft parcial: só uma parte foi feita. | Peça o resto quando o que falta estiver no armazenamento. |
| `tempo esgotado esperando por um recurso travado` | Outra operação estava segurando o que este craft precisava. | Peça de novo quando a outra operação terminar. |
| `falhou` | O craft não fez nada. | Veja qual etapa falhou e resolva ela primeiro. |

## O tempo de espera

Um job de máquina espera pelas saídas dele, mas o relógio só anda quando nada se move na interface. E uma máquina desta série que diz que está trabalhando nunca é abandonada, por mais demorada que seja a receita. Se o tempo acaba, o job desiste. Em um padrão de máquina, esse tempo começa em 200 ticks, que são 10 segundos. Então, se a máquina de outro mod demora mais do que isso para fazer uma peça, coloque um tempo maior no padrão ([](jsc:patterns)).

O que sai atrasado ainda conta para o job por alguns segundos depois que ele acaba. Passou disso, vai para a rede como inesperado.

Antes de colocar outra receita, a interface espera chegar tudo o que a máquina ainda deve. Enquanto isso, o histórico dela mostra "esvaziando".

## As interfaces e os cabos

Table: Interfaces e cabos

| O que você vê | O que isso quer dizer | Como resolver |
| --- | --- | --- |
| A tela diz "Comandada por nenhum Computador de Crafting". | A interface não está no cabo de um Computador de Crafting, ou as placas comandam menos interfaces do que as que o cabo tem. | Coloque ela no cabo de um Computador de Crafting, ligue o computador, ou dê mais uma placa a ele. |
| A tela diz "nenhum roteador do cabo aceita: este padrão não pode rodar". | Nenhum roteador do cabo da interface aceita uma das entradas. | Coloque um Roteador de Entrada de Crafting nesse cabo, com a entrada listada no filtro ([](jsc:input_routers_and_receiving_buses)). |
| A tela diz "Nenhum Computador de Crafting neste cabo de crafting: nada a comanda." | Nenhum Computador de Crafting encosta no cabo em que a interface está. | Leve o Cabo de Crafting até encostar em um. |

As outras mensagens dos roteadores e dos barramentos estão em [](jsc:input_routers_and_receiving_buses). As caixas vermelhas da janela da interface, e como resolver cada uma, estão em [](jsc:crafting_interfaces).

## Se algo der errado

> [!PROBLEM] Um craft nem começa.
> Veja se o Mainframe está ligado e com um sistema operacional, e se existe um Computador de Crafting ligado, com uma placa.

> [!PROBLEM] O Mainframe está ligado, mas recusa qualquer craft.
> O motor IQL, que é quem planeja os crafts, está parado ou sendo trocado. Ligue ele de novo ([](jsc:engines)).

> [!PROBLEM] Um craft faz menos do que você pediu.
> Ele terminou como parcial. Peça o resto quando o que falta estiver no armazenamento, ou veja o plano antes no Planejador de Crafting ([](jsc:craft_planner)).

> [!SEE] jsc:asking_for_a_craft, jsc:crafting_interfaces, jsc:input_routers_and_receiving_buses, jsc:craft_planner, jsc:operation_states, jsc:network_manager
