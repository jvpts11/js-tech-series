---
section: mod_integrations
order: 162
covers_family: jsc:create
---
# Create

O Create é o mod das máquinas que giram e das contraptions, que são grupos de blocos que um rolamento, um pistão, uma polia ou um trem carrega de um lado para outro e depois coloca de volta. Ele é opcional. Com ele instalado, o J's Computers ganha três coisas: os computadores continuam ligados enquanto viajam em uma contraption, cinco blocos novos ligam a sua rede aos eixos, aos trens e à logística do Create, e as suas consultas leem e comandam as máquinas dele.

Isso funciona com as versões do Create em que a série é testada, da 6.0.10 até antes da 6.1. Com outra versão, essa parte fica desligada, e o log avisa ([](jscore:create_and_sable)).

## Computadores em contraptions

Um computador em cima de uma contraption continua funcionando, como se nem tivesse saído do lugar. O sistema segue rodando, com os programas e as janelas abertas, e você usa ele a bordo como usaria no chão. Dá até para levar uma rede inteira, que trabalha durante a viagem, e o Wi-Fi dela alcança a partir de onde a contraption estiver no momento ([](jsc:wireless)). Quando a contraption para e solta os blocos, o computador desce ainda ligado.

Só não dá para levar um computador que esteja copiando arquivos ou instalando um sistema: ele espera terminar. Se a contraption precisar mover esse bloco, o Create diz que ele não pode ser movido, e ela não se monta. Se ele estiver apenas colado do lado, fica onde está.

As máquinas grandes viajam inteiras: o Mainframe, o Rack de Servidores, o Computador de Mineração e o Computador Gateway WAN. Se a contraption pega um bloco delas, pega todos, e elas chegam funcionando.

Os blocos do J's Core, do J's Industrial e do J's Space também viajam assim: a máquina continua o trabalho dela, e uma rede a bordo usa os próprios cabos e a própria energia.

## Computadores em naves

O Create Aeronautics faz naves que voam com os blocos em cima, e um computador a bordo continua ligado durante o voo. A nave conversa com o chão por Wi-Fi: um computador a bordo com uma placa wireless entra em um ponto de acesso no chão, se estiver no alcance, e um ponto de acesso a bordo atende os computadores do chão. Já um cabo de dados nunca passa da nave para o chão.

## Os blocos para o Create

O Create traz cinco blocos para o J's Computers, da Vintage em diante. Todos são feitos na Bancada de Eletrônica Vintage ([](jsc:electronics_workbench)), com a peça do Create que combina com cada um, uma placa gravada e um chip controlador, e o visualizador de receitas mostra a lista completa. Na tela de cada bloco você digita um nome, e é por ele que um programa acha o aparelho.

A {{table}} mostra o que cada bloco faz.

Table: Os blocos para o Create

| Bloco | O que ele faz |
| --- | --- |
| Interface Rotacional | Fica no Cabo Periférico de um computador, com um eixo saindo da face. Ela gira a rede cinética em que está, de -256 a 256 RPM, com a capacidade que você escolher, ou então só lê essa rede. |
| Scanner Rotacional | Entra na linha de uma rede cinética, pelo eixo, lê todos os blocos dela e desenha tudo na tela. |
| Monitor de Estação | Fica encostado em uma Train Station, com a lente virada para ela. Mostra os próximos trens e a programação do que está na plataforma, e segura ou libera esse trem. |
| Interface Computacional Portátil | Duas delas, de frente uma para a outra em contraptions, com até dois blocos de distância, se acoplam e juntam os cabos que estão atrás delas. |
| Uplink Logístico | Com um Packager do Create e um Stock Link na face de itens dele, o armazenamento da sua rede vira estoque da rede logística do Create. |

## Girando um eixo pelo computador

1. Colocar uma Interface Rotacional de modo que o eixo que sai dela encontre o eixo ou a engrenagem que você quer girar.
2. Passar um Cabo Periférico dela até um computador ([](jsc:peripheral_cables)) e ligar o computador.
3. Clicar com o botão direito na interface para abrir a tela e digitar um nome para ela.
4. Colocar a chave em GIRAR, girar o botão até a velocidade que você quer e ajustar a capacidade nos números. O eixo começa a girar na hora.

A capacidade sai de graça, então uma interface sozinha pode tocar uma oficina inteira. E depois que ela tem nome, uma consulta ou um programa consegue mudar tudo isso.

A tela da Interface Rotacional imita um painel de aço. A chave escolhe entre GIRAR e LÊ. Cada clique no botão muda a velocidade em 8 RPM, e com Shift, ou com a roda do mouse, ela muda de 1 em 1. Nos números, clique na metade de cima para aumentar e na de baixo para diminuir.

## Segurando um trem

Encoste um Monitor de Estação em uma Train Station e ligue ele a um computador com um Cabo Periférico. A alavanca RETER segura o trem na plataforma, e ENVIAR manda ele seguir. Editar abre a programação do trem no editor do Create, e para isso a sua mão precisa estar vazia.

## Ligando um trem ou uma nave por cabo

Duas Interfaces Computacionais Portáteis acopladas juntam dois cabos de dados em uma federação, ou fazem um Cabo Periférico continuar do outro lado. As duas precisam ter o mesmo tipo de cabo.

Dá também para usar cabos de longa distância. Se atrás de cada interface chega o cabo de uma porta de um Computador Gateway WAN, os dois viram uma linha só enquanto elas ficam acopladas. Os gateways se ligam como fariam por um cabo comum, e as configurações do BorderLink de cada porta decidem o que a outra rede pode fazer. Um trem com um gateway, por exemplo, federa a rede dele com a da estação enquanto está parado na plataforma, e as duas se separam quando ele parte.

## A logística do Create

A janela do Uplink Logístico tem quatro abas. Em CONFIGURAR você decide o que o Create enxerga da sua rede, quantos de cada item ficam guardados e nunca são enviados, se ele pode fazer pedidos, e se um craft da rede pode pedir ao Create o que estiver faltando. Em ESTOQUE CREATE aparece o que o Create tem, e dá para pedir dali mesmo. ATIVIDADE lista cada pacote como uma Operação.

O Create também enxerga o que as redes federadas com a sua deixam ela ver, e um pacote pode buscar lá o que elas deixam ela pegar, na mesma hora. As duas permissões ficam na porta do BorderLink da rede em que os itens estão, como em qualquer Operação federada.

## O Create na rede

O que os blocos do Create contam para a rede vira tabelas do IQL ([](jsc:the_network)).

A {{table}} mostra quais são:

Table: As tabelas do Create

| Tabela | O que tem nela |
| --- | --- |
| `create_kinetics` | Todos os blocos que giram, lidos por um Scanner Rotacional ou pelo cabo de controle industrial do J's Industrial: a velocidade, a tensão e a capacidade da rede cinética, se ela está sobrecarregada, e quanto o bloco pede dela. |
| `create_machines` | Todas as máquinas de uma rede lida que estão com algum trabalho: se estão rodando, quanto já fizeram e o que têm dentro. |
| `create_trains` | Todos os trens que um Monitor de Estação acompanha: para onde vão, quando chegam, o que levam e se estão presos na plataforma. |
| `create_schedule` | A programação desses trens, com um cartão por linha. |
| `create_stock` | O que a rede logística do Create tem guardado, por um Uplink Logístico. |

E estes comandos leem e controlam as máquinas dele pelo IQL:

Table: O Create em IQL

| Comando | O que ele faz |
| --- | --- |
| `SET ROTATION 'North lift' DRIVE 64 2048` | Gira a Interface Rotacional chamada North lift a 64 RPM, com 2048 su. |
| `UPDATE create_trains SET held = yes WHERE train = 'Ore Express'` | Segura esse trem na plataforma. |
| `UPDATE create_schedule SET what = 'Smeltery' WHERE train = 'Ore Express' AND entry = 2` | Muda para Smeltery o destino da segunda entrada da programação desse trem. |
| `ORDER 64 'Copper Ingot' FROM CREATE` | Pede 64 lingotes de cobre à rede logística do Create. |
| `UPDATE create_kinetics SET target_speed = 64` | Coloca em 64 RPM todos os Rotation Speed Controllers que a consulta alcançar. |

Embreagens e câmbios funcionam por redstone, então para eles use uma Interface de Redstone ([](jsc:redstone_interfaces)).

> [!DEFINE] Contraption
> Um grupo de blocos que o Create move junto e depois coloca de volta no mundo.

> [!DEFINE] RPM
> Voltas por minuto: a velocidade com que um bloco do Create gira.

> [!DEFINE] Unidade de tensão (su)
> A medida do Create para o esforço de uma rede cinética: quanto ela está puxando e quanto aguenta.

## Se algo der errado

> [!PROBLEM] Um rolamento não se monta, e o Create diz que um computador não pode ser movido.
> O computador está copiando arquivos ou instalando um sistema. Espere terminar e ligue o rolamento de novo.

> [!PROBLEM] A Interface Rotacional não gira o eixo.
> Ela só gira com o computador ligado, com o Cabo Periférico entre os dois, e com a chave em GIRAR.

> [!PROBLEM] A lâmpada do Uplink Logístico está vermelha.
> Falta um Packager do Create, com um Stock Link, encostado na face de itens dele. Coloque um ali, como você faria em um baú.

> [!PROBLEM] A rede diz "isso só existe com o Create".
> O Create não está instalado, ou a versão dele não é uma das que o J's Computers aceita. O log diz qual é o caso.

> [!SEE] jsc:wireless, jsc:redstone_interfaces, jsc:peripheral_cables, jsc:ae2_and_refined_storage
