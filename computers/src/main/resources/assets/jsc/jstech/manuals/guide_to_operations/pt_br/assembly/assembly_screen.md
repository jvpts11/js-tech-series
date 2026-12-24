---
section: assembly
order: 15
icon: jsc:personal_computer
shows: [jsc:motherboard_atx_standard_lga1150, jsc:cpu_integra_centro_c5_4690k, jsc:ram_ddr3_8192, jsc:gpu_vertex_gtx_970, jsc:psu_650g]
---
# A tela de montagem

Aqui, um computador é um gabinete com peças dentro, e a tela de montagem é onde você coloca essas peças. Para abrir, clique com o botão direito no gabinete. Ela mostra o interior do computador: um slot para cada peça, mais as chaves e as luzes que cuidam do funcionamento dele. Se você se agachar e clicar com a mão vazia na lateral do gabinete (e não numa das peças da frente), a tampa lateral esquerda sai, e outro clique igual coloca ela de volta. Sem a tampa dá para ver cada peça no lugar, com o nome ou o tamanho escrito nela, e os cabos que ligam tudo. Os cabos você não precisa passar: eles aparecem sozinhos quando uma peça entra.

As peças você monta na Bancada de Eletrônica da era delas ([](jsc:electronics_workbench)), encontra em construções abandonadas ([](jsc:abandoned_buildings)) ou compra do Técnico de TI ([](jsc:computer_villagers)).

```scene
{"balloons": [{"detail": "Todas as outras peças ficam sobre ela, e é ela que decide quais peças cabem.", "number": 1, "part": {"box": [1, 5, 0, 13, 15, 3], "x": 15, "y": 0, "z": 15}, "text": "A placa-mãe"}, {"detail": "O processador fica embaixo do cooler, no soquete da placa-mãe.", "number": 2, "part": {"box": [4, 10, 2, 9, 15, 7], "x": 15, "y": 0, "z": 15}, "text": "O processador e seu cooler"}, {"detail": "Dois pentes, cada um no seu slot.", "number": 3, "part": {"box": [9, 9, 1, 13, 15, 4], "x": 15, "y": 0, "z": 15}, "text": "A memória"}, {"number": 4, "part": {"box": [1, 7, 1, 11, 10, 5], "x": 15, "y": 0, "z": 15}, "text": "A placa de vídeo"}, {"number": 5, "part": {"box": [1, 0, 1, 13, 4, 9], "x": 15, "y": 0, "z": 15}, "text": "A fonte de alimentação"}, {"number": 6, "part": {"box": [9, 0, 6, 14, 2, 11], "x": 15, "y": 0, "z": 15}, "text": "O disco rígido"}, {"detail": "Fica na própria placa-mãe, e não numa baia.", "number": 7, "part": {"box": [8, 6, 1, 12, 8, 3], "x": 15, "y": 0, "z": 15}, "text": "A unidade M.2"}, {"detail": "Fica logo atrás da frente do gabinete.", "number": 8, "part": {"box": [7, 12, 3, 16, 15, 13], "x": 15, "y": 0, "z": 15}, "text": "A unidade de DVD na baia"}], "blocks": [{"data": "{Hardware:{Size:15,Items:[{Slot:0,id:\"jsc:motherboard_atx_standard_lga1150\",count:1},{Slot:1,id:\"jsc:cpu_integra_centro_c5_4690k\",count:1},{Slot:2,id:\"jsc:ram_ddr3_8192\",count:1},{Slot:3,id:\"jsc:ram_ddr3_8192\",count:1},{Slot:6,id:\"jsc:gpu_vertex_gtx_970\",count:1},{Slot:10,id:\"jsc:psu_650g\",count:1},{Slot:11,id:\"jsc:disk_hdd_4t\",count:1},{Slot:12,id:\"jsc:disk_nvme_500g\",count:1},{Slot:13,id:\"jsc:internal_dvd_drive\",count:1}]},SidePanelOff:1b}", "state": "jsc:personal_computer[facing=east]", "x": 15, "y": 0, "z": 15}], "caption": "Um Computador Pessoal sem a tampa lateral, com cada peça no lugar. Arraste para girar o gabinete.", "height": 130, "view": {"pitch": 20.0, "yaw": -20.0, "zoom": 1.2}}
```

Um computador só funciona quando as peças dele formam uma montagem válida. O mínimo é uma placa-mãe, um processador, memória e uma fonte, e mais um cooler em cima do processador, para ele não superaquecer. O disco é onde fica o sistema, e a placa de vídeo é quem acende o monitor, então sem uma a tela fica apagada, a menos que o processador já venha com gráficos integrados.

A placa-mãe é sempre a primeira peça: enquanto não houver uma, os slots do processador, da memória, das placas e dos discos não aceitam nada. O estado da montagem aparece no cabeçalho da janela, e quando uma peça não entra num slot, basta segurar ela em cima dele que a janela diz o motivo ([](jsc:build_refusals)).

> [!DEFINE] Montagem
> O conjunto de peças que está nos slots da tela de montagem. Ela é válida quando não tem nenhum problema.

> [!DEFINE] Placa-mãe
> A placa em que todas as outras peças se encaixam. É ela que decide quais peças o computador aceita.

> [!DEFINE] Processador (CPU)
> A peça que faz as contas do computador. CPU é a sigla em inglês de unidade central de processamento.

> [!DEFINE] Memória (RAM)
> Onde o computador guarda o que está usando no momento. RAM é a sigla em inglês de memória de acesso aleatório.

> [!DEFINE] Placa de vídeo (GPU)
> A peça que desenha a imagem dos monitores. GPU é a sigla em inglês de unidade de processamento gráfico.

> [!DEFINE] Fonte de alimentação (PSU)
> A peça que dá energia às outras. PSU é a sigla em inglês de fonte de alimentação.

> [!DEFINE] Soquete
> O encaixe do processador na placa-mãe. Um processador só entra no soquete que a placa-mãe diz ter.

> [!DEFINE] Buffer de RAM
> Quantos itens um computador consegue segurar enquanto os move: é a soma dos buffers de todos os pentes de memória dele.

## Lendo a janela

O título no cabeçalho diz que computador é aquele ({{table}}).

Table: O título no cabeçalho

| Título | Computador |
| --- | --- |
| `PC` | Um Computador Pessoal. |
| `WORKSTATION` | Um Computador Workstation. |
| `SPARKSTATION`, `ULTRA`, `BLADE`, `ZX` | Uma workstation da Sun ou da Pakard, com o nome da linha dela. |
| `RUSSET` | Um computador da Quince. |
| `CC` | Um Computador de Crafting. |
| `CMC` | Um Computador de Gerenciamento de Cluster (CMC). |
| `RIG` | Um Computador de Mineração. |
| `MAINFRAME` | Um Mainframe. |
| `GATEWAY WAN` | Um Computador Gateway WAN. |
| `SERVIDOR` | Um servidor, seja de um Rack de Servidores ou de um Servidor de Piso. |
| `NÓ DE SUPERCOMPUTADOR` | Um nó de supercomputador, que vai num Rack de Supercomputador. |

Já a palavra no canto superior direito diz em que estado o computador está ({{table}}).

Table: A palavra de estado

| Palavra | Cor | O que significa |
| --- | --- | --- |
| `OFFLINE` | Vermelho | A montagem não é válida: ou falta o básico, ou alguma coisa nela tem problema. |
| `PRONTO` | Âmbar, ou verde num servidor | A montagem é válida, e o computador está desligado. |
| `ONLINE` | Verde | A montagem é válida, e o computador está ligado e funcionando. |
| `SEM FIRMWARE` | Âmbar | O computador está ligado, só que a placa-mãe dele não tem firmware: as ventoinhas giram e mais nada acontece ([](jsc:motherboards)). |
| `LIMITADO` | Âmbar | O computador está funcionando, mas mais devagar, por causa do calor ([](jsc:cooling)). |
| `EM ESPERA` | Âmbar | Este Mainframe está de reserva, pronto para assumir o lugar de outro ([](jsc:failover)). |
| `CONFLITO` | Vermelho | Há dois Mainframes na mesma rede ([](jsc:network_identity)). |
| `NÃO MONTADO` | Apagado | Um servidor que ainda não tem placa-mãe ou fonte. |
| `ERRO` | Vermelho | Um servidor com problemas na montagem, que o TESTES lista um por um. |
| `AVISO` | Âmbar | Um servidor que funciona, mas com uma placa que não faz nada, ou sem nenhum pente de memória. O TESTES diz qual é a placa. |

Três luzes mostram o que o computador está fazendo ({{table}}).

Table: As luzes

| Luz | Quando acende |
| --- | --- |
| `PWR` | Verde com o computador funcionando, vermelha com ele parado. |
| `DISCO` | Âmbar enquanto o computador usa o disco. |
| `REDE` | Na cor de destaque da janela enquanto o computador está ligado a uma rede. |

Uma torre também tem indicadores com os números dela. Passe o mouse em cima de um para ler a dica.

Table: Os indicadores de uma torre

| Indicador | O que mostra |
| --- | --- |
| `CAPACIDADE` | Quantos itens por tick (it/t) o computador processa. Fica aceso enquanto ele funciona. |
| `BUFFER DE RAM` | O buffer da memória dele, em itens (it). |
| `REDE` | VINCULADO na cor de destaque quando ele está numa rede, ou um "--" apagado quando não está. A dica conta os servidores da rede. Com duas placas de vídeo ou mais, quem aparece no lugar é o GRÁFICOS ([](jsc:graphics_cards)). |
| `CONSUMO` | Os watts que as peças pedem, comparados com o que a fonte dá. SEM ENERGIA significa que não chega energia ao computador ([](jsc:power_supplies)). |
| `TEMP` | A temperatura do computador. A dica diz o que falta na refrigeração ([](jsc:cooling)). |

No Computador de Crafting, em vez do BUFFER DE RAM, você vê CRAFTAR e ROM DE RECEITAS, que falam das Placas de Crafting dele ([](jsc:crafting_cards)). Já o Computador de Gerenciamento de Cluster mostra CLUSTERS e GERENCIAMENTO ([](jsc:cluster_management_computers)).

## A placa-mãe e a refrigeração

Duas abas embaixo das luzes trocam o lado da janela. Em PLACA ficam os slots das peças. Em REFRIGERAÇÃO ficam o encaixe do cooler, um em cima de cada processador, e os encaixes das ventoinhas do gabinete.

Não esqueça desse segundo lado. Um processador sem cooler superaquece assim que começa a trabalhar, por melhor que seja o gabinete, e o computador acaba desligando sozinho. Por isso a aba REFRIGERAÇÃO tem uma luz, que fica acesa enquanto falta alguma coisa ali ([](jsc:cooling)). Só os servidores não têm esse lado, já que quem refrigera eles é o rack.

## As chaves e o botão de energia

O botão grande à esquerda, no painel da frente de uma torre, é o ENERGIA: ele liga e desliga o computador. Além dele, uma torre tem duas chaves.

Table: As chaves de uma torre

| Chave | O que faz |
| --- | --- |
| `INÍCIO AUTO` | Mantém o computador ligado enquanto a montagem for válida (veja logo abaixo). |
| `TAMPA LATERAL` | Fica acesa enquanto a tampa lateral está fora, com as peças à mostra. Nos gabinetes baixos da Sun, ela se chama TAMPA. |

Se você ligar o INÍCIO AUTO com a montagem válida, o computador liga na hora, e continua ligado enquanto a montagem estiver em ordem. Com ele funcionando assim, o ENERGIA fica travado, e a dica dele avisa: "O início automático o mantém ligado: desligue o início automático para desligá-lo aqui". Já se você desligar o computador pelo próprio sistema, o ENERGIA volta a servir para ligar.

Se a montagem deixar de ser válida (você tirou uma peça, por exemplo), o computador apaga. Quando ela voltar a ficar em ordem com o INÍCIO AUTO ligado, ele liga de novo sozinho.

Também dá para apertar o ENERGIA com uma montagem inválida, só que aí a chave liga e o computador não: a placa-mãe faz o autoteste dela e apita para avisar da falha.

Enquanto a montagem não for válida, a dica do ENERGIA mostra três linhas: "Ainda não é um computador", "Precisa de uma placa-mãe, uma CPU, RAM, um disco e uma fonte" e "Depois aperte para ligar". A linha do meio é sempre a mesma, então não conte com ela para saber qual peça está errada. O ENERGIA também avisa quando a fonte falhou e quando o computador ainda está quente demais para ligar.

As dicas dos indicadores e do botão só aparecem com o mouse parado em cima deles e sem nenhum item preso no cursor.

A tela de um Mainframe tem o INÍCIO AUTO e o FAILOVER. Para saber mais, veja a página do [Failover](jsc:failover) e a dos [Mainframes](jsc:mainframes).

## Dando nome ao computador

O campo no cabeçalho dá nome ao computador. Cabem até 32 caracteres, e cada letra já fica salva enquanto você digita. Quando ele está vazio, uma dica convida você a escolher um nome.

## Levando um computador com você

Quando você quebra um computador, ele volta inteiro para você: um item só, com cada peça no lugar e o nome dele. A dica desse item lista as peças de dentro, o firmware da placa-mãe e o sistema dos discos. É só colocar ele no chão de novo que ele fica como estava. O que sai separado é o que estava na frente do gabinete: os discos das bandejas, os pendrives e o disco de uma baia hot-swap.

## Para fazer um computador funcionar

Com o gabinete no lugar, você deve:

1. Clicar com o botão direito no gabinete para abrir a tela de montagem.
2. Colocar a placa-mãe, e depois as outras peças nos slots que ela abriu.
3. Abrir REFRIGERAÇÃO e colocar um cooler em cima do processador, e ventoinhas no gabinete.
4. Levar energia ao gabinete, com qualquer cabo que traga energia ([](jsc:power_supplies)).
5. Ler a palavra do cabeçalho: PRONTO significa que a montagem é válida e o computador está desligado.
6. Apertar ENERGIA, ou ligar o INÍCIO AUTO para o computador ficar sempre ligado.

Você sabe que deu certo quando a palavra muda para ONLINE e a luz PWR fica verde. Daí em diante, você usa o computador por um monitor ([](jsc:monitors)), e é nele que você instala um sistema ([](jsc:installing)).

## Se algo der errado

> [!PROBLEM] O botão ENERGIA não faz nada.
> Não chega energia ao computador, e nesse caso o indicador CONSUMO diz SEM ENERGIA; ou ele ainda está quente demais para ligar, ou a fonte dele falhou, e a dica do ENERGIA diz qual dos dois. Se o computador está ligado e não desliga, é o INÍCIO AUTO que está ligado: desligue ele primeiro.

> [!PROBLEM] A chave está ligada, mas o computador continua apagado.
> A montagem não é válida. A dica do ENERGIA lembra quais peças um computador precisa ter. Num servidor, a lista TESTES diz cada problema ([Quando a montagem é recusada](jsc:build_refusals)).

> [!PROBLEM] A janela não aceita nenhuma peça.
> Falta a placa-mãe. Coloque uma, e os slots dela se abrem.

> [!PROBLEM] Uma peça aparece na janela, mas não faz nada.
> Você trocou a placa-mãe por uma com menos slots, e a peça ficou no lugar antigo. Tire a peça, ou use uma placa-mãe com mais slots ([](jsc:motherboards)).

> [!SEE] jsc:first_computer, jsc:case_front, jsc:build_refusals, jsc:cooling
