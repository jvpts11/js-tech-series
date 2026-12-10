---
section: larper_rigs_machines
order: 1
icon: jsc:mining_computer_standard
---
# Montando um Mining Computer

O Mining Computer é um rig de mineração: uma estrutura aberta que segura uma placa de mineração, um processador, memória, uma fonte, um disco e placas de vídeo em pé sobre risers, tudo à vista. É um computador de verdade que não precisa de monitor: você o alcança por ssh, ou o deixa minerando sozinho.

```scene
{"height": 130, "caption": "Um rig da Standard visto de frente, seis placas nos seus risers. Arraste para ver a placa atrás delas.", "view": {"yaw": 20, "pitch": 25, "zoom": 1.1}, "blocks": [{"state": "jsc:mining_computer_standard[facing=south]", "x": 1, "y": 0, "z": 0, "data": "{Hardware:{Size:14,Items:[{Slot:0,id:\"jsc:motherboard_mng_standard\",count:1},{Slot:1,id:\"jsc:cpu_integra_centro_c5_4590\",count:1},{Slot:2,id:\"jsc:ram_ddr3_8192\",count:1},{Slot:3,id:\"jsc:ram_ddr3_8192\",count:1},{Slot:4,id:\"jsc:gpu_vertex_gtx_1060\",count:1},{Slot:5,id:\"jsc:gpu_vertex_gtx_1060\",count:1},{Slot:6,id:\"jsc:gpu_vertex_gtx_1060\",count:1},{Slot:7,id:\"jsc:gpu_vertex_gtx_1060\",count:1},{Slot:8,id:\"jsc:gpu_vertex_gtx_1060\",count:1},{Slot:9,id:\"jsc:gpu_vertex_gtx_1060\",count:1},{Slot:12,id:\"jsc:psu_850g\",count:1},{Slot:13,id:\"jsc:disk_ssd_500g\",count:1}]},Risers:{Size:8,Items:[{Slot:0,id:\"jsc:mining_riser_standard\",count:1},{Slot:1,id:\"jsc:mining_riser_standard\",count:1},{Slot:2,id:\"jsc:mining_riser_standard\",count:1},{Slot:3,id:\"jsc:mining_riser_standard\",count:1},{Slot:4,id:\"jsc:mining_riser_standard\",count:1},{Slot:5,id:\"jsc:mining_riser_standard\",count:1}]}}"}, {"state": "jsc:mining_computer_part[facing=south,era=3]", "x": 0, "y": 0, "z": 0}], "balloons": [{"number": 1, "part": {"x": 1, "y": 0, "z": 0}, "text": "O rig", "detail": "A placa, o processador, a memória, a fonte e o disco entram pela tela dele."}, {"number": 2, "part": {"x": 0, "y": 0, "z": 0}, "text": "O segundo bloco", "detail": "Um rig da Standard ou da Advanced tem dois blocos de largura: deixe livre o bloco à sua esquerda ao colocá-lo."}]}
```

O rig da Transition ocupa um bloco e leva 4 placas; o da Standard e o da Advanced têm dois blocos de largura e levam 6 e 8. O rig vira a frente para você ao ser colocado, e o segundo bloco fica à sua esquerda quando você olha essa frente, então deixe esse bloco livre: com qualquer coisa no caminho nada é colocado, e partículas mostram o que está no caminho.

## Passo a passo

1. Coloque o Mining Computer e abra-o.
2. Ponha a placa de mineração da era dele, um processador, memória, uma fonte, um disco e um riser para cada placa que ele vai levar.
3. Desligue-o. Com uma placa de vídeo na mão, mire num riser livre e use: a placa encaixa ali. Agache com a mão vazia para tirar uma placa de novo.
4. Leve energia e um cabo de periférico a qualquer face do rig, e o cabo de acesso da era dele para pô-lo numa rede.
5. Ligue-o, instale um sistema e o minerador Blockwright, e dê o seu endereço ao minerador ([](jsc:larper_miner_prompt)).
6. Ligue Mine at start na tela dele: daí em diante o rig minera sempre que está ligado, sem ninguém no prompt.

Um riser aceita as placas da era dele ou mais antigas. Num riser a placa minera com toda a sua potência: a mineração ignora o corte que um slot dá a uma placa.

> [!SEE] jsc:larper_asics, jsc:larper_mining_pool, jsc:mining
