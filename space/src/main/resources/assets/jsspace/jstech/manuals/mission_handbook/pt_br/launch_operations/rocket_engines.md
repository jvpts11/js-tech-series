---
section: launch_operations
order: 3
icon: jsspace:combustion_chamber
covers: [jsspace:turbopump, jsspace:combustion_chamber, jsspace:nozzle_extension, jsspace:nozzle_wall, jsspace:gimbal_actuator, jsspace:cooling_louvres, jsspace:ullage_motor, jsspace:engine_mount, jsspace:ascent_engine, jsspace:descent_engine, jsspace:thruster_quad, jsspace:retro_rocket]
---
# Motores do Foguete

## O que é

São os blocos dos motores que fazem o foguete subir, e também dos motorzinhos que ficam nas outras peças. Um motor tem três ou cinco blocos de largura. Em cima fica o Suporte do Motor, com a Câmara de Combustão no meio e a Turbobomba e os Atuadores do Gimbal em volta. Embaixo vêm as Paredes do Bocal, que formam o sino, e no motor de vácuo ainda tem uma Extensão do Bocal por baixo.

Os menores ficam espalhados: Motores de Assentamento e Retrofoguetes em volta do Anel de Separação, Venezianas de Resfriamento no Anel de Instrumentos, e Conjuntos de Propulsores na ponta da cápsula e na cabine do módulo lunar. O módulo lunar também tem os seus: o Motor de Descida no pé do estágio de descida e o Motor de Subida na cabine.

## Para que serve

Para tirar o foguete do chão e levar ele para longe. Os dois tipos queimam metalox, que é metano líquido com oxigênio líquido. O Motor de Nível do Mar tem o bocal pequeno e trabalha bem no ar. O Motor de Vácuo tem o bocal grande, então rende mais lá em cima, só que no chão ele é fraco.

Table: Os motores: empuxo no vácuo em kN, e impulso específico em segundos, no nível do mar e no vácuo

| Motor | Empuxo | Mar | Vácuo |
| --- | --- | --- | --- |
| Motor de Nível do Mar, três blocos | 1.800 | 327 | 350 |
| Motor de Vácuo, três blocos | 1.900 | 200 | 380 |
| Motor de Nível do Mar, cinco blocos | 4.500 | 330 | 355 |
| Motor de Vácuo, cinco blocos | 4.800 | 220 | 382 |

> [!DEFINE] Impulso específico
> O quanto um motor aproveita o propelente, em segundos. Quanto maior, mais delta-v sai do mesmo tanque.

## Como conseguir

No menu criativo, aba J's Space.

## Como usar

1. Na tela do Projeto de Foguete, arraste um motor para baixo dos tanques de cada estágio. A ficha técnica mostra o empuxo e o impulso específico dele, no nível do mar e no vácuo.
2. Use um Motor de Nível do Mar no primeiro estágio e Motores de Vácuo nos de cima. A tela conta o delta-v de todos como se estivessem no vácuo, que é como o voo conta também, mas quem tira o foguete do chão é o primeiro estágio, no meio do ar, e ali o Motor de Vácuo empurra bem menos.
3. Antes de montar, confira o delta-v de cada estágio e o empuxo contra o peso, que a tela chama de TWR. O primeiro estágio precisa de um TWR maior que 1 para sair do chão.

## O que pode dar errado

> [!PROBLEM] A tela diz Fraco demais para subir.
> O primeiro estágio não consegue empurrar mais do que o foguete pesa neste mundo. Use um motor maior, pendure boosters do lado dele ou deixe o foguete mais leve.

> [!PROBLEM] A tela diz que um estágio não tem propelente.
> Ele tem motor, mas não tem o que queimar. Ponha tanques em cima dele.

> [!PROBLEM] Um motor não empurra no meio do voo.
> Ele perdeu um bloco, e motor furado não acende. Ponha o bloco certo de volta no lugar.
