---
section: larper_pools_pool
order: 1
icon: jsc:server
---
# Montando um Pool de Mineração

Não tem nada para configurar: instalou, funcionou. O Pool de Mineração é um programa que roda num servidor de rack, da era Transition em diante. Assim que é instalado, ele aceita todo minerador da rede, e quem não escolheu pool nenhum já começa a minerar para ele. A taxa começa em 1%, mas ela só é cobrada depois que o dono diz em que endereço quer receber.

```scene
{"height": 140, "caption": "Um rack com um servidor rodando o Pool de Mineração, e um rig ao lado, na mesma rede. Arraste para girar.", "view": {"yaw": 25, "pitch": 22, "zoom": 1.05}, "blocks": [{"data": "{Units:[B;1b,10b,0b,4b,0b,1b,12b,11b],DisplayEra:3,BayPowerOff:0,ServicePanelOff:0b}", "state": "jsc:server_rack[facing=south]", "x": 4, "y": 0, "z": 1}, {"state": "jsc:server_rack_part[facing=south,top=false,front=false,compute=false]", "x": 4, "y": 0, "z": 0}, {"state": "jsc:server_rack_part[facing=south,top=false,front=true,compute=false]", "x": 3, "y": 0, "z": 1}, {"state": "jsc:server_rack_part[facing=south,top=false,front=false,compute=false]", "x": 3, "y": 0, "z": 0}, {"state": "jsc:server_rack_part[facing=south,top=false,front=true,compute=false]", "x": 4, "y": 1, "z": 1}, {"state": "jsc:server_rack_part[facing=south,top=false,front=false,compute=false]", "x": 4, "y": 1, "z": 0}, {"state": "jsc:server_rack_part[facing=south,top=false,front=true,compute=false]", "x": 3, "y": 1, "z": 1}, {"state": "jsc:server_rack_part[facing=south,top=false,front=false,compute=false]", "x": 3, "y": 1, "z": 0}, {"state": "jsc:server_rack_part[facing=south,top=true,front=false,compute=false]", "x": 4, "y": 2, "z": 1}, {"state": "jsc:server_rack_part[facing=south,top=true,front=false,compute=false]", "x": 4, "y": 2, "z": 0}, {"state": "jsc:server_rack_part[facing=south,top=true,front=false,compute=false]", "x": 3, "y": 2, "z": 1}, {"state": "jsc:server_rack_part[facing=south,top=true,front=false,compute=false]", "x": 3, "y": 2, "z": 0}, {"state": "jsc:mining_computer_standard[facing=south]", "x": 1, "y": 0, "z": 1, "data": "{Hardware:{Size:14,Items:[{Slot:0,id:\"jsc:motherboard_mng_standard\",count:1},{Slot:1,id:\"jsc:cpu_integra_centro_c5_4590\",count:1},{Slot:2,id:\"jsc:ram_ddr3_8192\",count:1},{Slot:3,id:\"jsc:ram_ddr3_8192\",count:1},{Slot:4,id:\"jsc:gpu_vertex_gtx_1060\",count:1},{Slot:5,id:\"jsc:gpu_vertex_gtx_1060\",count:1},{Slot:6,id:\"jsc:gpu_vertex_gtx_1060\",count:1},{Slot:7,id:\"jsc:gpu_vertex_gtx_1060\",count:1},{Slot:8,id:\"jsc:gpu_vertex_gtx_1060\",count:1},{Slot:9,id:\"jsc:gpu_vertex_gtx_1060\",count:1},{Slot:12,id:\"jsc:psu_850g\",count:1},{Slot:13,id:\"jsc:disk_ssd_500g\",count:1}]},Risers:{Size:8,Items:[{Slot:0,id:\"jsc:mining_riser_standard\",count:1},{Slot:1,id:\"jsc:mining_riser_standard\",count:1},{Slot:2,id:\"jsc:mining_riser_standard\",count:1},{Slot:3,id:\"jsc:mining_riser_standard\",count:1},{Slot:4,id:\"jsc:mining_riser_standard\",count:1},{Slot:5,id:\"jsc:mining_riser_standard\",count:1}]}}"}, {"state": "jsc:mining_computer_part[facing=south,era=3]", "x": 0, "y": 0, "z": 1}], "balloons": [{"number": 1, "part": {"box": [6, 9, 14, 16, 14, 16], "x": 3, "y": 2, "z": 1}, "text": "O servidor que roda o pool", "detail": "Instale o Pool de Mineração nele, como qualquer programa, e o pool já funciona."}, {"number": 2, "part": {"x": 1, "y": 0, "z": 1}, "text": "Um minerador", "detail": "Ligado ao rack por cabo de dados, ele já minera para o pool, sem você escolher nada."}]}
```

## Passo a passo

1. Monte um Rack de Servidores e coloque um servidor nele ([](jsc:server_racks)), na mesma rede em que estão os seus mineradores.
2. Acesse esse servidor pelo monitor ligado ao rack ([](jsc:kvm_switch)). Instale um sistema nele e depois o Pool de Mineração, como qualquer outro programa ([](jsc:network_services)).
3. Pronto: o pool roda sempre que o servidor estiver ligado. Quem não escolheu pool já minera para ele, e quem usou miner --pool com o nome de outro continua fiel ao outro.

Para saber se funcionou, digite miner status num dos seus mineradores: a primeira linha mostra o pool, o servidor em que ele roda e a taxa. Já o Painel de Mineração mostra todos os mineradores do pool de uma vez ([](jsc:larper_mining_panel)).

Quando o pool acha um bloco, a recompensa é dividida conforme o trabalho que cada um fez desde o último bloco, ou seja, o hashrate vezes o tempo minerado, já descontada a taxa. A parte de cada minerador vai para o endereço dele, e a taxa vai para o endereço do dono do pool, que é quem ganha sem levantar da cadeira.

## Mudando o jeito dele

Tudo que o dono pode mudar fica na aba Configurações do Painel de Mineração, aberto no próprio servidor do pool ([](jsc:larper_mining_panel)): o nome, a taxa, de 0 a 100%, o endereço que recebe a taxa e quem pode entrar. Um pool novo usa o nome do servidor até você dar outro. E enquanto não houver um endereço de dono, ele não cobra taxa nenhuma, e os mineradores dividem a recompensa inteira.

> [!SEE] jsc:larper_mining_panel, jsc:mining_pools, jsc:server_racks
