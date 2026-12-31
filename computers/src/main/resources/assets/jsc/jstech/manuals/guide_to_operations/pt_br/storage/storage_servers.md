---
section: storage
order: 118
icon: jsc:storage_server
shows: [jsc:storage_server]
---
# Servidores de armazenamento

Tudo o que a rede guarda fica em discos, e os discos ficam em servidores. Um servidor é um computador que vai dentro de um Rack de Servidores, um armário dividido em lugares chamados unidades de rack (U), cada uma com uma altura de servidor. Qualquer servidor aceita discos, mas o servidor de armazenamento é o que foi feito para isso: ele ocupa 2 unidades de rack e tem mais baias de disco do que qualquer outro da mesma era. Toda era tem o seu, começando com cinco baias na Vintage e chegando a dez na Standard, na Advanced e na Exa.

> [!DEFINE] Servidor de armazenamento
> Um servidor feito para discos, o que tem mais baias em 2 unidades de rack (U). São os discos dele que dão espaço para os itens da rede.

> [!DEFINE] Unidade de rack (U)
> Um lugar, na altura, dentro de um Rack de Servidores. Cada servidor ocupa um ou mais.

Cada disco vai numa baia na frente do servidor, e você pode tirar um e colocar outro com o servidor funcionando, sem desligar nada.

Quantas baias, processadores e slots cada servidor tem está em [](jsc:server_types).

Dá para juntar os discos de um servidor num só, para a rede, usando RAID (redundant array of independent disks). Para isso, coloque uma placa controladora RAID, a Vaultis Array da era, num slot de expansão do servidor, e escolha o modo na página Discos do Setup dele ([](jsc:setup_utility)). O que cada modo faz, com os números, está em [](jsc:raid_arrays).

```scene
{"balloons": [{"detail": "Clique com o botão direito na frente dele para abrir as baias.", "number": 1, "part": {"x": 16, "y": 0, "z": 16}, "text": "O Rack de Servidores"}, {"detail": "O servidor de armazenamento da Standard tem 10.", "number": 2, "part": {"box": [0, 4, 14, 10, 14, 16], "x": 16, "y": 2, "z": 16}, "text": "As baias de disco"}, {"detail": "Dá para tirar um e colocar outro com o servidor funcionando.", "number": 3, "part": {"box": [6, 4, 14, 16, 14, 16], "x": 15, "y": 2, "z": 16}, "text": "Os discos"}], "blocks": [{"data": "{Servers:{Size:8,Items:[{Slot:0,id:\"jsc:storage_server\",count:1,components:{\"jsc:server_hardware\":[{slot:13,item:{id:\"jsc:vaultis_array_pcie3\",count:1,components:{\"jsc:raid_mode\":\"raid5\",\"jsc:raid_members\":10}}}]}}]},FrontSlots:{Size:40,Items:[{Slot:0,id:\"jsc:disk_hdd_4t\",count:1},{Slot:1,id:\"jsc:disk_hdd_4t\",count:1},{Slot:2,id:\"jsc:disk_hdd_4t\",count:1},{Slot:3,id:\"jsc:disk_hdd_4t\",count:1},{Slot:4,id:\"jsc:disk_hdd_4t\",count:1},{Slot:5,id:\"jsc:disk_hdd_4t\",count:1},{Slot:6,id:\"jsc:disk_hdd_4t\",count:1},{Slot:7,id:\"jsc:disk_hdd_4t\",count:1},{Slot:8,id:\"jsc:disk_hdd_4t\",count:1},{Slot:9,id:\"jsc:disk_hdd_4t\",count:1}]},BayPowerOff:0,ServicePanelOff:0b,ActiveChannel:0,DisplayEra:3,Units:[B;4b,0b,0b,0b,0b,0b,0b,0b]}", "state": "jsc:server_rack[facing=south]", "x": 16, "y": 0, "z": 16}, {"state": "jsc:server_rack_part[facing=south,top=false,front=false]", "x": 16, "y": 0, "z": 15}, {"state": "jsc:server_rack_part[facing=south,top=false,front=true]", "x": 15, "y": 0, "z": 16}, {"state": "jsc:server_rack_part[facing=south,top=false,front=false]", "x": 15, "y": 0, "z": 15}, {"state": "jsc:server_rack_part[facing=south,top=false,front=true]", "x": 16, "y": 1, "z": 16}, {"state": "jsc:server_rack_part[facing=south,top=false,front=false]", "x": 16, "y": 1, "z": 15}, {"state": "jsc:server_rack_part[facing=south,top=false,front=true]", "x": 15, "y": 1, "z": 16}, {"state": "jsc:server_rack_part[facing=south,top=false,front=false]", "x": 15, "y": 1, "z": 15}, {"state": "jsc:server_rack_part[facing=south,top=true,front=false]", "x": 16, "y": 2, "z": 16}, {"state": "jsc:server_rack_part[facing=south,top=true,front=false]", "x": 16, "y": 2, "z": 15}, {"state": "jsc:server_rack_part[facing=south,top=true,front=false]", "x": 15, "y": 2, "z": 16}, {"state": "jsc:server_rack_part[facing=south,top=true,front=false]", "x": 15, "y": 2, "z": 15}], "caption": "Um Rack de Servidores com um servidor de armazenamento nas unidades de cima: dez discos nas baias, juntos num array RAID 5 pela placa Vaultis Array que está dentro do servidor. Arraste para ver o rack de lado.", "height": 130}
```

A rede soma o espaço de todos os discos de todos os servidores do rack. Um servidor sem discos não acrescenta nada.

## Colocando para funcionar

Você precisa de uma rede com o Mainframe funcionando ([](jsc:first_network)), de um Rack de Servidores, do servidor de armazenamento com as peças dele e de discos. Com tudo em mãos, você deve:

1. Montar o servidor antes, como se monta qualquer computador: com ele na mão, clicar com o botão direito no ar para abrir a janela de montagem, e colocar a placa-mãe, o processador, a memória e a fonte ([](jsc:assembly_screen)).
2. Clicar com o servidor na mão na frente de um Rack de Servidores da era dele ou de uma mais nova. Ele vai para a linha em que você está mirando ou, se você mirar em outro lugar, para a primeira linha em que couber ([](jsc:server_racks)).
3. Clicar no rack com a mão vazia para abrir a tela dele, e colocar os discos nas baias do servidor ([](jsc:rack_drive_bays)).
4. Levar energia a qualquer bloco do rack, e ligar a traseira dele ao cabo backbone do Mainframe ([](jsc:server_racks)).
5. Instalar um sistema num dos discos dele, como o MC-NET ou um Linux ([](jsc:installing)). Um computador sem sistema não sabe guardar nada, então a rede não põe nada novo num servidor que não tem um.

Deu certo quando o medidor ARMAZENAMENTO do programa Rede cresce com o espaço dos discos novos ([](jsc:network_interactor)). O que já estava nos discos continua lá, e você sempre pode tirar, com sistema ou sem.

A descrição de cada disco diz quanto cabe nele, em itens ou em milibaldes de fluido. Essa quantidade de itens depende da era do disco, além do tamanho ([](jsc:items_as_data)).

## Como fazer

A bancada de cada era monta o servidor de armazenamento dela ([](jsc:electronics_workbench)). Aqui está a receita de cada era, da mais antiga à mais nova.

```recipes
type: jsc:vintage_electronics
making: jsc:vintage_storage_server
```

```recipes
type: jsc:legacy_electronics
making: jsc:legacy_storage_server
```

```recipes
type: jsc:transition_electronics
making: jsc:transition_storage_server
```

```recipes
type: jsc:standard_electronics
making: jsc:storage_server
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_storage_server
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_storage_server
```

## Se algo der errado

> [!PROBLEM] Os discos estão lá, e o espaço da rede não aumentou.
> O servidor está sem sistema, ou não está na rede. Instale antes um sistema nele ([](jsc:installing)). Depois veja se ele tem todas as peças, se a baia dele está ligada, se o rack tem energia e se a traseira está ligada ao backbone ([](jsc:server_racks)).

> [!PROBLEM] Um slot mostra "Bloqueado - o chassi não fornece cabeamento para este slot".
> Nesse slot não vai disco. Use outro.

> [!PROBLEM] Um slot mostra "Bloqueado - nenhuma unidade nesta fileira fornece cabeamento para estes slots".
> Use um slot que pertença a alguma unidade daquela linha.

> [!PROBLEM] O jogo diz "Este chassi pertence a um rack diferente".
> Um rack aceita servidores da era dele ou de uma mais antiga. Coloque o servidor num Rack de Servidores da era dele ou de uma mais nova.

> [!PROBLEM] O jogo diz "Essa unidade do rack está ocupada ou é pequena demais para isso".
> A linha em que você mirou já tem alguma coisa, ou não tem lugar livre abaixo dela para um servidor de duas unidades. Mire em outra linha, ou clique no rack fora da frente dele para ir para a primeira linha em que ele couber.

> [!SEE] jsc:server_racks, jsc:raid_arrays, jsc:local_storage
