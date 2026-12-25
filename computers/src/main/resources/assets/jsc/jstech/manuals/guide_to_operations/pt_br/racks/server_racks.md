---
section: racks
order: 54
icon: jsc:server_rack
shows: [jsc:server_rack]
covers_family: jsc:server_racks
---
# Racks e servidores

Os seus itens precisam morar em algum lugar. No J's Computers eles moram nos discos dos servidores, e os servidores moram em racks. Então, quanto mais discos nos seus racks, mais espaço a sua rede tem.

> [!DEFINE] Servidor
> Um computador feito para ficar num Rack de Servidores.

Um Rack de Servidores tem oito unidades de rack de espaço, e é nelas que se conta a altura de cada máquina: a maioria dos servidores ocupa uma, e os maiores ocupam duas.

> [!DEFINE] Rack de Servidores
> Um armário de dois blocos de largura, três de altura e dois de profundidade, que guarda máquinas em fileiras.

> [!DEFINE] Unidade de rack (U)
> A altura que uma máquina ocupa num rack. Cada armário tem oito dessas unidades.

```scene
{"balloons": [{"detail": "Para colocar um servidor, clique na frente do rack com ele na mão.", "number": 1, "part": {"box": [6, 9, 14, 16, 14, 16], "x": 15, "y": 2, "z": 16}, "text": "Servidor"}, {"detail": "Com ele, um monitor só mostra todas as máquinas do rack.", "number": 2, "part": {"box": [6, 4, 14, 16, 8, 16], "x": 15, "y": 2, "z": 16}, "text": "KVM Switch"}, {"detail": "Ele ocupa duas unidades de rack, e os discos ficam nas dez baias dele.", "number": 3, "part": {"box": [6, 4, 14, 16, 13, 16], "x": 15, "y": 1, "z": 16}, "text": "Servidor de Armazenamento"}, {"detail": "Esta, a da Standard, soma 1.500 W ao calor que o rack consegue tirar.", "number": 4, "part": {"box": [6, 8, 14, 16, 13, 16], "x": 15, "y": 0, "z": 16}, "text": "Unidade de Refrigeração"}, {"number": 5, "part": {"box": [6, 3, 14, 16, 7, 16], "x": 15, "y": 0, "z": 16}, "text": "Nobreak de Rack"}], "blocks": [{"data": "{Units:[B;1b,10b,0b,4b,0b,1b,12b,11b],DisplayEra:3,BayPowerOff:0,ServicePanelOff:0b}", "state": "jsc:server_rack[facing=south]", "x": 16, "y": 0, "z": 16}, {"state": "jsc:server_rack_part[facing=south,top=false,front=false,compute=false]", "x": 16, "y": 0, "z": 15}, {"state": "jsc:server_rack_part[facing=south,top=false,front=true,compute=false]", "x": 15, "y": 0, "z": 16}, {"state": "jsc:server_rack_part[facing=south,top=false,front=false,compute=false]", "x": 15, "y": 0, "z": 15}, {"state": "jsc:server_rack_part[facing=south,top=false,front=true,compute=false]", "x": 16, "y": 1, "z": 16}, {"state": "jsc:server_rack_part[facing=south,top=false,front=false,compute=false]", "x": 16, "y": 1, "z": 15}, {"state": "jsc:server_rack_part[facing=south,top=false,front=true,compute=false]", "x": 15, "y": 1, "z": 16}, {"state": "jsc:server_rack_part[facing=south,top=false,front=false,compute=false]", "x": 15, "y": 1, "z": 15}, {"state": "jsc:server_rack_part[facing=south,top=true,front=false,compute=false]", "x": 16, "y": 2, "z": 16}, {"state": "jsc:server_rack_part[facing=south,top=true,front=false,compute=false]", "x": 16, "y": 2, "z": 15}, {"state": "jsc:server_rack_part[facing=south,top=true,front=false,compute=false]", "x": 15, "y": 2, "z": 16}, {"state": "jsc:server_rack_part[facing=south,top=true,front=false,compute=false]", "x": 15, "y": 2, "z": 15}], "caption": "Um Rack de Servidores cheio: um servidor, um KVM Switch, um Servidor de Armazenamento, outro servidor, uma Unidade de Refrigeração e um Nobreak de Rack. Arraste para girar.", "height": 130}
```

Cada era tem o seu Rack de Servidores, e um rack aceita servidores da era dele ou de uma mais antiga. Existem ainda três armários para máquinas próprias: o Rack de Supercomputador guarda Nós de Supercomputador ([](jsc:supercomputers)), o Rack de IA guarda Servidores de IA ([](jsc:ai_racks)), e o Tanque de Imersão deixa os servidores mergulhados num fluido ([](jsc:immersion_tank)).

> [!DEFINE] Supercomputador
> Vários computadores que trabalham como uma máquina grande só, ligados por cabo de alta computação.

## O seu primeiro rack, passo a passo

Você precisa de uma rede com o Mainframe ligado ([](jsc:first_network)), um rack, um servidor com as peças dele e pelo menos um disco.

1. Coloque o rack, com espaço atrás dele para o cabo.
2. Leve energia a ele, com um cabo em qualquer face de qualquer bloco ([](jsc:power_supplies)).
3. Ligue a traseira dele ao backbone da sua rede. O rack aceita o cabo de backbone da era dele e o de todas as anteriores ([](jsc:data_cables)). Os de cobre, que vão até o da Transition, entram direto. Já a fibra, da Standard em diante, só entra por uma Interface de Fibra Óptica montada numa das fileiras do rack ([](jsc:rack_equipment)).
4. Monte o servidor: segure ele e clique com o botão direito no ar para abrir a janela Montagem de Servidor, e coloque ali a placa-mãe, os processadores, a memória e a fonte, como você faria no gabinete de um computador ([](jsc:assembly_screen)). Se a placa-mãe saiu de uma Bancada de Eletrônica, ela ainda precisa do firmware, que uma Pré-Instaladora grava ([](jsc:computer_making_machines)).
5. Coloque ele no rack: segure o servidor e clique na frente do rack. Ele entra na fileira que está na sua mira, contada de cima para baixo. Se você mirar em outra parte, ele vai para a primeira fileira em que couber.
6. Clique no rack com a mão vazia para abrir a tela dele, e coloque os discos nas baias do servidor, que são os slots da frente das fileiras dele ([](jsc:rack_drive_bays)).
7. Clique no painel frontal do servidor para ler o cartão dele. ONLINE quer dizer que ele está na rede, e dali em diante os discos dele são espaço para os seus itens.

Para guardar itens, um servidor não precisa de sistema nenhum. Ele só precisa de um para rodar programas e serviços, e aí você instala pelo monitor, como em qualquer computador ([](jsc:installing)).

## Como colocar um rack

O rack é colocado inteiro, com um item só. O bloco que você coloca vira o canto de baixo da frente, à sua direita, com a frente virada para você, e o armário ocupa mais um bloco para a sua esquerda, um para trás e dois para cima. Se tiver alguma coisa nesse espaço, nada é colocado, e partículas marcam os blocos que estão atrapalhando.

O rack puxa a energia das máquinas que estão com a baia ligada, cada uma pela própria fonte, como um computador faz.

Um monitor se liga ao rack como se liga a um computador: com um cabo periférico em qualquer face, ou encostado nele ([](jsc:monitors)). A unidade que lê as mídias de instalação também. Com um computador só no rack, o monitor mostra ele. Com dois ou mais, monte um KVM Switch e escolha qual na barra de canais dele ([](jsc:kvm_switch)).

## As baias

Cada servidor tem baias de disco, que aparecem na frente do rack. Quantas cada um tem você vê em [tipos de servidor](jsc:server_types). As unidades de rack, como a Unidade de Refrigeração, são colocadas do mesmo jeito que um servidor.

Cada máquina tem um interruptor na baia dela, que é o botão de energia da máquina, e um rack novo já vem com todas as baias ligadas. Quando a baia liga, a máquina faz o autoteste e inicia o sistema dela, como qualquer computador ([](jsc:turning_on)).

## A tela do rack

O cabeçalho mostra quantas das oito unidades estão em uso e, depois, o estado do rack. Cada fileira guarda uma máquina, e dá para colocar e tirar servidores e unidades de rack por essa tela também, e não só com a mão. Clique no painel frontal de uma máquina para ler o cartão dela, e no botão de energia do painel de um computador para ligar ou desligar a baia dele.

A {{table}} mostra o estado do rack, no cabeçalho:

Table: O estado do rack, no cabeçalho

| Estado | O que significa |
| --- | --- |
| VINCULADO | A traseira do rack está numa rede. |
| OFFLINE | A traseira do rack não chega a rede nenhuma. |
| LIMITADO | O rack está quente demais, e as máquinas dele ficam mais lentas. Ele diz a temperatura e quanto da velocidade sobrou. |
| SEM ÁGUA | Um Rack de Supercomputador ou um Rack de IA está mais quente do que o ar dá conta, e não chega água fria nele ([](jsc:liquid_cooling)). |
| NA BATERIA | O Nobreak de Rack está segurando o rack. |
| BYPASS | O rack consome mais do que o Nobreak de Rack aguenta, então o nobreak não protege nada. |

O cartão de cada computador mostra o estado dele, que é um destes:

Table: O ESTADO de um computador, no cartão dele

| Estado | O que significa |
| --- | --- |
| INCOMPLETO | Ele ainda não é um computador completo. |
| OFF | A baia dele está desligada. |
| PRONTO | A baia está ligada, mas o rack não está em rede nenhuma. |
| ONLINE | A baia está ligada e o rack está numa rede. |
| LIMITADO | O rack está quente demais, e o computador fica mais lento. |

O cartão de um computador também diz de que disco ele inicia (BOOT), qual é o sistema dele (SISTEMA), se o rack está na rede (REDE), o array dele (RAID) e qual máquina o seu monitor está mostrando (KVM). Quando o rack chega a 80 °C, a temperatura (TEMP) entra no lugar da linha do KVM. E passando o mouse no resto do painel frontal você vê um resumo da máquina.

Num Rack de Supercomputador, clique agachado para tirar o painel da frente e ver os nós lá dentro.

## Como fazer

A bancada de cada era monta a sua própria versão ([](jsc:electronics_workbench)). Aqui está a receita de cada era, da mais antiga à mais nova. As dos servidores estão na página deles ([](jsc:server_types)).

```recipes
type: jsc:vintage_electronics
making: jsc:vintage_server_rack
```

```recipes
type: jsc:legacy_electronics
making: jsc:legacy_server_rack
```

```recipes
type: jsc:transition_electronics
making: jsc:transition_server_rack
```

```recipes
type: jsc:standard_electronics
making: jsc:server_rack
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_server_rack
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_server_rack
```

## Se algo der errado

> [!PROBLEM] A fibra não se liga ao rack.
> Monte uma Interface de Fibra Óptica no rack: a da Standard para o Cabo de Fibra Óptica, a da Advanced também para o Cabo de Fibra OM5, e a da Exa para todas as fibras ([](jsc:rack_equipment)).

> [!PROBLEM] Um servidor não entra.
> Ele é de uma era mais nova que o rack, ou as fileiras de que ele precisa estão ocupadas ou são pequenas para ele. Use um rack da era dele ou de uma mais nova, ou libere essas fileiras.

> [!PROBLEM] A mensagem fala de outro tipo de rack, como "Este chassi pertence a um Rack de Servidores".
> Coloque a máquina no rack que a mensagem diz. Com a mão a mensagem é mais curta, "Este chassi pertence a um rack diferente": para saber qual, segure a máquina sobre o rack, na tela dele.

> [!PROBLEM] A mensagem diz "Este chassi é de uma era posterior à deste rack".
> Coloque a máquina num rack da era dela ou de uma mais nova.

> [!PROBLEM] Nada é colocado, e aparecem partículas onde o rack ficaria.
> Tem alguma coisa no espaço de que o armário precisa, com dois blocos de largura, três de altura e dois de profundidade. Tire os blocos que as partículas marcam, ou coloque o rack em outro lugar.

> [!PROBLEM] A tela do rack diz OFFLINE, e um painel frontal diz "Cabo do rack não está em uma rede".
> Leve o cabo de backbone da rede até a traseira do rack ([](jsc:data_cables)). Da Standard em diante, monte antes uma Interface de Fibra Óptica ([](jsc:rack_equipment)).

> [!PROBLEM] O cartão de um computador diz INCOMPLETO, e o painel frontal dele diz "Incompleto - precisa de uma placa-mãe + fonte".
> Tire o servidor, clique com o botão direito no ar segurando ele, e coloque pelo menos uma placa-mãe e uma fonte na janela Montagem de Servidor ([](jsc:build_refusals)).

> [!PROBLEM] O servidor está ligado, mas o monitor diz "Sem sinal - o computador está ligado, mas a placa-mãe dele não tem firmware: uma Pré-Instaladora o grava".
> Uma placa-mãe feita na Bancada de Eletrônica sai em branco. Passe a placa, ou o servidor inteiro, por uma Pré-Instaladora ([](jsc:computer_making_machines)).

> [!PROBLEM] Uma baia não liga.
> Ou o rack não tem energia para a máquina, ou a fonte dela queimou, ou o rack ainda está quente demais depois de um desligamento térmico. Leve energia ao rack, troque a fonte, ou espere ele esfriar até ficar abaixo de 60 °C ([](jsc:rack_cooling_and_heat)).

> [!SEE] jsc:server_types, jsc:rack_drive_bays, jsc:rack_equipment, jsc:data_cables
