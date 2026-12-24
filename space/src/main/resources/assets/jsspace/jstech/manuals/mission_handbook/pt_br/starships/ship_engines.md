---
section: starships
order: 3
icon: jsspace:bell_segment
covers: [jsspace:bell_segment, jsspace:thrust_chamber, jsspace:ship_engine_mount, jsspace:compressor_stage, jsspace:intake_fan, jsspace:intake_lip, jsspace:swivel_duct, jsspace:nozzle_vane, jsspace:magnetic_coil, jsspace:propellant_feed, jsspace:fuel_tank, jsspace:valve_pack, jsspace:thruster_block, jsspace:fusion_core, jsspace:reactor_shield, jsspace:coolant_pump, jsspace:radiator_panel]
---
# Motores da nave

## O que é

São os blocos dos motores da nave e do reator de fusão que alimenta tudo. Uma nave tem motores para voar no ar, motores para o espaço, propulsores para se segurar e girar, e um reator só para todos eles.

- Motores principais: os Sinos Gêmeos ou o Conjunto de Quatro Sinos, na cauda, ou um Bocal Magnético em cada nacele. São feitos de Suporte de Motor da Nave, Alimentação de Propelente, Tanque de Combustível, Conjunto de Válvulas, Câmara de Empuxo e Segmento de Sino.
- Motores de ar: as Entradas Laterais, nos lados, ou uma Entrada na Nacele em cada nacele. São feitos de Borda da Entrada de Ar, Ventoinha de Entrada, Estágio do Compressor, Duto Giratório e Palheta do Bocal.
- Propulsores: os Propulsores em Bolha ou os Propulsores Quádruplos, no nariz e na cauda. São feitos de Bloco de Propulsores e Conjunto de Válvulas.
- O reator: uma seção da espinha com um Núcleo de Fusão dentro da Blindagem do Reator, mais Bobinas Magnéticas, Bombas de Refrigerante e Painéis Radiadores, que podem ficar rentes ao casco ou virar aletas.

## Para que serve

Cada motor trabalha num lugar. Os de ar empurram a nave onde tem ar, e ainda viram os bocais para baixo para ela subir reto e pairar. Os principais assumem quando o ar vai acabando, na subida e no espaço. Já os propulsores não precisam de ar nenhum: são eles que seguram a nave na Lua e no ar fraco de Marte, e que levam ela de mansinho até outra nave quando você usa ACOPLA. O reator dá energia para as peças e para o impulso, e gasta deutério enquanto a nave voa. Cheio, ele dura quatro horas no ar.

## Como conseguir

No menu criativo, aba J's Space. O deutério já vem com a nave: o reator sai cheio da doca, e só uma doca enche ele de novo.

## Como usar

1. No Projeto da Nave, ponha um reator na espinha e um motor principal no fim dela, ou nas naceles das Asas Curtas. A checagem de voo exige os dois.
2. Se quiser decolar na vertical, coloque motores de ar. O TWR VTOL compara a força deles com o peso da nave: passando de um, ela sai do chão.
3. Se você pretende pousar na Lua ou em Marte, coloque propulsores também, porque lá os bocais não têm ar para empurrar.
4. Não deixe as peças gastarem mais do que o reator gera, que são 24 MW com os radiadores embutidos e 30 MW com as aletas. O Projeto da Nave mostra isso em Energia.
5. Monte as peças num [estaleiro](jsspace:shipyard).
6. No voo, acompanhe POT e D2 no alto do HUD ([pilotar uma nave](jsspace:flying_a_ship)).

A {{table}} traz os números que o Projeto da Nave soma.

Table: Os motores: o que cada um faz, a força em kN, e a energia que gasta em MW

| Peça | Faz | kN | MW |
| --- | --- | --- | --- |
| Sinos Gêmeos | Empurra | 420 | 1 |
| Conjunto de Quatro Sinos | Empurra | 520 | 1,2 |
| Bocal Magnético | Empurra | 360 | 9 |
| Entradas Laterais | Ergue | 420 | 12,8 |
| Entrada na Nacele | Ergue | 480 | 14 |
| Propulsores em Bolha | Segura | 240 | 1,4 |
| Propulsores Quádruplos | Segura | 210 | 1,2 |

## O que pode dar errado

> [!PROBLEM] A nave não decola na vertical.
> Ou ela não tem motores de ar, ou é pesada demais para os que tem. E onde o ar é fraco, eles erguem menos ainda.

> [!PROBLEM] "Ar de menos aqui para os bocais e nenhum propulsor que segure a nave: não dá para pousar"
> O POUSO não desce uma nave que não consegue pairar ali. Volte para uma doca e coloque propulsores nela.

> [!PROBLEM] A nave não dá impulso.
> O deutério acabou, e o D2 está em 0%. Leve a nave para uma doca, que enche o reator quando recolhe ela.

> [!CAUTION]
> Atrás de um Porão de Rampa não vai motor principal nenhum. Nesse caso, use um Bocal Magnético nas Asas Curtas.
