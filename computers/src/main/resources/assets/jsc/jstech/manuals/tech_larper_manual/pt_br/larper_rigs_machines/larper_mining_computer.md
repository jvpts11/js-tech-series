---
section: larper_rigs_machines
order: 1
icon: jsc:mining_computer_standard
---
# Montando um Computador de Mineração

O Computador de Mineração é o famoso rig: uma armação aberta com uma placa de mineração, um processador, memória, uma fonte, um disco e um monte de placas de vídeo em pé nos risers, tudo à mostra, para a visita ver. É um computador de verdade, com sistema e prompt, só que depois de pronto ele nem precisa de monitor: você acessa ele por ssh ([](jsc:remote_access)) ou deixa ele lá, minerando quieto no canto dele.

> [!DEFINE] Riser
> O suporte que levanta a placa de vídeo da placa de mineração e a liga por um cabo, para que caibam muitas placas numa máquina só.

```scene
{"height": 130, "caption": "Um rig da era Standard visto de frente, com seis placas nos risers. Arraste para ver a placa de mineração atrás delas.", "view": {"yaw": 20, "pitch": 25, "zoom": 1.1}, "blocks": [{"state": "jsc:mining_computer_standard[facing=south]", "x": 1, "y": 0, "z": 0, "data": "{Hardware:{Size:14,Items:[{Slot:0,id:\"jsc:motherboard_mng_standard\",count:1},{Slot:1,id:\"jsc:cpu_integra_centro_c5_4590\",count:1},{Slot:2,id:\"jsc:ram_ddr3_8192\",count:1},{Slot:3,id:\"jsc:ram_ddr3_8192\",count:1},{Slot:4,id:\"jsc:gpu_vertex_gtx_1060\",count:1},{Slot:5,id:\"jsc:gpu_vertex_gtx_1060\",count:1},{Slot:6,id:\"jsc:gpu_vertex_gtx_1060\",count:1},{Slot:7,id:\"jsc:gpu_vertex_gtx_1060\",count:1},{Slot:8,id:\"jsc:gpu_vertex_gtx_1060\",count:1},{Slot:9,id:\"jsc:gpu_vertex_gtx_1060\",count:1},{Slot:12,id:\"jsc:psu_850g\",count:1},{Slot:13,id:\"jsc:disk_ssd_500g\",count:1}]},Risers:{Size:8,Items:[{Slot:0,id:\"jsc:mining_riser_standard\",count:1},{Slot:1,id:\"jsc:mining_riser_standard\",count:1},{Slot:2,id:\"jsc:mining_riser_standard\",count:1},{Slot:3,id:\"jsc:mining_riser_standard\",count:1},{Slot:4,id:\"jsc:mining_riser_standard\",count:1},{Slot:5,id:\"jsc:mining_riser_standard\",count:1}]}}"}, {"state": "jsc:mining_computer_part[facing=south,era=3]", "x": 0, "y": 0, "z": 0}], "balloons": [{"number": 1, "part": {"x": 1, "y": 0, "z": 0}, "text": "O rig", "detail": "A placa de mineração, o processador, a memória, a fonte e o disco entram pela tela dele."}, {"number": 2, "part": {"x": 0, "y": 0, "z": 0}, "text": "O segundo bloco", "detail": "Um rig da era Standard em diante tem dois blocos de largura: deixe livre o bloco à sua esquerda quando for colocar ele."}]}
```

O rig da era Transition ocupa um bloco só e leva 4 placas. Já os das eras Standard, Advanced e Exa têm dois blocos de largura e levam 6, 8 e 8 placas. Ele fica de frente para você quando é colocado, e o segundo bloco dele fica à sua esquerda, olhando para essa frente. Então deixe esse espaço livre: se tiver qualquer coisa no caminho, o rig não é colocado, e umas partículas mostram o que está atrapalhando.

O rig, a placa de mineração e os risers são feitos na Bancada Eletrônica da era deles ([](jsc:electronics_workbench)). Uma fazenda de mineração abandonada, das eras Standard e Advanced, também tem rigs parados lá dentro, esperando um dono novo ([](jsc:abandoned_buildings)).

## Passo a passo

1. Coloque o Computador de Mineração no chão e abra a tela dele.
2. Coloque a placa de mineração da era dele, um processador, memória, uma fonte, um disco e um riser para cada placa de vídeo que ele vai levar.
3. Deixe ele desligado. Com uma placa de vídeo na mão, mire num riser livre e use a placa: ela encaixa ali. Para tirar uma placa, agache com a mão vazia e clique nela.
4. Leve energia a qualquer face do rig, e o cabo de acesso da era dele, se quiser que ele entre numa rede.
5. Ligue um monitor e uma unidade de disco a ele com Cabo Periférico, em qualquer face, e aperte o botão de energia. Instale um sistema a partir do disco dele ([](jsc:drives)), depois o Minerador Blockwright, e dê o seu endereço ao minerador ([](jsc:larper_miner_prompt)).
6. Ligue MINERAR AO LIGAR na tela dele: daí em diante o rig minera sempre que estiver ligado, sem ninguém no prompt. Ligue também INÍCIO AUTO, e ele volta sozinho quando a energia voltar.

Quando está minerando, a tela dele mostra MINERANDO no topo, junto com o hashrate e o consumo. A fonte tem que aguentar todas as placas ao mesmo tempo, então some os watts antes de sair comprando oito delas ([](jsc:power_supplies)).

Um riser aceita placas da era dele ou mais antigas. E num riser a placa minera com a potência toda: aquele corte que um slot antigo dá numa placa não vale para a mineração.

> [!SEE] jsc:larper_asics, jsc:larper_mining_pool, jsc:mining
