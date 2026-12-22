---
section: larper_pools_pool
order: 1
icon: jsc:server
---
# Montando um Pool de Mineração

Não há nada para configurar: instale o pool e ele funciona. O Pool de Mineração é um programa para um servidor num rack da rede, a partir da Transition. No momento em que é instalado, ele aceita todo minerador da rede, e todo minerador que não nomeia pool minera para ele. A taxa começa em 1%, cobrada assim que o dono dá o endereço para onde ela vai.

```scene
{"height": 140, "caption": "Um rack cujo servidor roda o Pool de Mineração, e um rig ao lado na mesma rede. Arraste para girar.", "view": {"yaw": 25, "pitch": 22, "zoom": 1.05}, "blocks": [{"data": "{Units:[B;1b,10b,0b,4b,0b,1b,12b,11b],DisplayEra:3,BayPowerOff:0,ServicePanelOff:0b}", "state": "jsc:server_rack[facing=south]", "x": 4, "y": 0, "z": 1}, {"state": "jsc:server_rack_part[facing=south,top=false,front=false,compute=false]", "x": 4, "y": 0, "z": 0}, {"state": "jsc:server_rack_part[facing=south,top=false,front=true,compute=false]", "x": 3, "y": 0, "z": 1}, {"state": "jsc:server_rack_part[facing=south,top=false,front=false,compute=false]", "x": 3, "y": 0, "z": 0}, {"state": "jsc:server_rack_part[facing=south,top=false,front=true,compute=false]", "x": 4, "y": 1, "z": 1}, {"state": "jsc:server_rack_part[facing=south,top=false,front=false,compute=false]", "x": 4, "y": 1, "z": 0}, {"state": "jsc:server_rack_part[facing=south,top=false,front=true,compute=false]", "x": 3, "y": 1, "z": 1}, {"state": "jsc:server_rack_part[facing=south,top=false,front=false,compute=false]", "x": 3, "y": 1, "z": 0}, {"state": "jsc:server_rack_part[facing=south,top=true,front=false,compute=false]", "x": 4, "y": 2, "z": 1}, {"state": "jsc:server_rack_part[facing=south,top=true,front=false,compute=false]", "x": 4, "y": 2, "z": 0}, {"state": "jsc:server_rack_part[facing=south,top=true,front=false,compute=false]", "x": 3, "y": 2, "z": 1}, {"state": "jsc:server_rack_part[facing=south,top=true,front=false,compute=false]", "x": 3, "y": 2, "z": 0}, {"state": "jsc:mining_computer_standard[facing=south]", "x": 1, "y": 0, "z": 1, "data": "{Hardware:{Size:14,Items:[{Slot:0,id:\"jsc:motherboard_mng_standard\",count:1},{Slot:1,id:\"jsc:cpu_integra_centro_c5_4590\",count:1},{Slot:2,id:\"jsc:ram_ddr3_8192\",count:1},{Slot:3,id:\"jsc:ram_ddr3_8192\",count:1},{Slot:4,id:\"jsc:gpu_vertex_gtx_1060\",count:1},{Slot:5,id:\"jsc:gpu_vertex_gtx_1060\",count:1},{Slot:6,id:\"jsc:gpu_vertex_gtx_1060\",count:1},{Slot:7,id:\"jsc:gpu_vertex_gtx_1060\",count:1},{Slot:8,id:\"jsc:gpu_vertex_gtx_1060\",count:1},{Slot:9,id:\"jsc:gpu_vertex_gtx_1060\",count:1},{Slot:12,id:\"jsc:psu_850g\",count:1},{Slot:13,id:\"jsc:disk_ssd_500g\",count:1}]},Risers:{Size:8,Items:[{Slot:0,id:\"jsc:mining_riser_standard\",count:1},{Slot:1,id:\"jsc:mining_riser_standard\",count:1},{Slot:2,id:\"jsc:mining_riser_standard\",count:1},{Slot:3,id:\"jsc:mining_riser_standard\",count:1},{Slot:4,id:\"jsc:mining_riser_standard\",count:1},{Slot:5,id:\"jsc:mining_riser_standard\",count:1}]}}"}, {"state": "jsc:mining_computer_part[facing=south,era=3]", "x": 0, "y": 0, "z": 1}], "balloons": [{"number": 1, "part": {"box": [6, 9, 14, 16, 14, 16], "x": 3, "y": 2, "z": 1}, "text": "O servidor que roda o pool", "detail": "Instale nele o Pool de Mineração, como qualquer programa: o pool funciona na hora."}, {"number": 2, "part": {"x": 1, "y": 0, "z": 1}, "text": "Um minerador", "detail": "Ligado ao rack por cabo de dados, ele minera para o pool sem nomear nenhum."}]}
```

## Passo a passo

1. Monte um Server Rack e ponha um servidor nele ([](jsc:server_racks)), na rede em que estão os seus mineradores.
2. Instale um sistema no servidor, e depois o Pool de Mineração, como instala qualquer programa ([](jsc:network_services)).
3. É só isso: o pool roda sempre que o servidor está ligado. Mineradores que não nomeiam pool mineram para ele na hora; um minerador que recebe miner --pool e o nome de outro pool minera para aquele.

Quando o pool acha um bloco, ele divide a recompensa pelo trabalho que cada minerador deu desde o último bloco, o hashrate de cada um vezes o tempo que minerou, menos a taxa do pool. A parte de cada minerador vai para o endereço dele; a taxa vai para o endereço do dono do pool.

## Mudando o que ele faz

Tudo o que o dono de um pool pode mudar está na aba Settings do Painel de Mineração, aberto no próprio servidor do pool ([](jsc:larper_mining_panel)): o nome, a taxa de 0 a 100%, o endereço do dono para onde vai a taxa, e quem pode entrar. Enquanto o endereço do dono não é definido, o pool não cobra taxa nenhuma, e os mineradores dividem cada recompensa inteira.

> [!SEE] jsc:larper_mining_panel, jsc:mining_pools, jsc:server_racks
