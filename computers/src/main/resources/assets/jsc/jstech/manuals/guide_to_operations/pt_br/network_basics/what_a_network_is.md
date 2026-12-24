---
section: network_basics
order: 94
icon: jsc:mainframe
---
# O que é uma rede aqui

Uma rede é o conjunto de todos os computadores e aparelhos ligados por cabo de dados a um Mainframe, que é o cérebro dela ([](jsc:mainframes)). É ela que guarda seus itens como dados nos discos dos servidores ([](jsc:items_as_data)), devolve esses itens quando você pede e crafta o que você precisa ([](jsc:how_autocrafting_works)). Cada uma dessas coisas é uma Operação, um trabalho que a rede faz ([](jsc:what_operations_are)).

Se você vem de outros mods de armazenamento, pode esquecer canais e subredes: o J's Computers não tem nada disso. Uma rede aqui funciona de um jeito bem parecido com uma rede de computadores de verdade.

## Do que uma rede é feita

Para ter uma rede que sirva para alguma coisa, você precisa de cinco coisas:

Table: As partes de uma rede

| Parte | O que faz |
| --- | --- |
| Um Mainframe | Comanda a rede. Cada rede tem exatamente um, e ele precisa de um sistema instalado. |
| Servidores em um Rack de Servidores | Guardam seus itens, nos discos que ficam nas baias deles ([](jsc:server_racks)). |
| Um computador para você | É onde você guarda itens e pede eles de volta, pelo monitor ([](jsc:personal_computers)). |
| Um roteador | Liga os computadores pequenos ao cabo do Mainframe ([](jsc:routers)). |
| Cabos de dados | Ligam tudo isso ([](jsc:data_cables)). |

Os cabos se dividem em linhas, e cada linha tem uma função. A de acesso leva os computadores pequenos até um roteador. O backbone liga os roteadores, o Mainframe e os racks. A de longa distância junta duas redes, de gateway a gateway, e a de alta computação liga os nós de um supercomputador. Você só precisa usar a linha certa para cada trabalho, e nunca precisa contar quanto cabe em um cabo.

O que todo cabo tem é velocidade e alcance. A velocidade é quantos itens por tick uma Operação consegue mover ao passar por ele, e o alcance é quantos cabos um trecho pode ter antes de precisar de um roteador ou de um repetidor para continuar. Na prática, uma rede rápida é uma rede com os cabos certos nos lugares certos.

E o cabo não é o único jeito de entrar. A partir da era Legacy, um computador pequeno pode entrar na rede por wi-fi ([](jsc:wireless)), e um celular no seu inventário leva a rede junto com você ([](jsc:portables)). Além disso, duas redes, cada uma com o seu Mainframe, podem trabalhar juntas pelos gateways delas ([](jsc:wan_gateways)).

Quer montar a sua? As próximas páginas explicam quais blocos contam como membros da rede e depois montam a menor rede possível, passo a passo ([](jsc:first_network)).

> [!DEFINE] Rede
> Todos os computadores e aparelhos ligados por cabo de dados a um Mainframe, que comanda a rede.

> [!DEFINE] Cabo de dados
> Um cabo que leva os dados de uma rede. Cada um pertence a uma das linhas de cabos de dados.

> [!DEFINE] Roteador
> Um bloco de seis faces que junta a linha de acesso de uma era com o backbone dela, e que aumenta a rede de que faz parte.

> [!DEFINE] Repetidor
> Um bloco que você coloca no meio de um trecho de cabo para o alcance começar de novo. Ele passa cada linha adiante.

> [!DEFINE] Velocidade
> O máximo de itens por tick que uma Operação consegue mover ao passar por um cabo.

> [!DEFINE] Alcance
> Quantos cabos um trecho pode ter antes de precisar de um roteador ou de um repetidor. Um trecho mais longo que o alcance não leva nada.
