---
section: computers
order: 54
icon: jsc:vintage_workstation_computer
covers_family: jsc:workstation_computers
---
# Computadores Workstation

O Computador Workstation é um Computador Pessoal feito para trabalho pesado. Você instala um sistema, roda programas e mexe na rede por ele como em qualquer PC ([](jsc:personal_computers)), só que no gabinete dele cabe mais coisa. A {{table}} coloca os dois lado a lado.

Table: O Computador Workstation ao lado do Computador Pessoal

| O que cabe | Computador Workstation | Computador Pessoal |
| --- | --- | --- |
| Processadores | 2, lado a lado | 1 |
| Módulos de memória | 8, quatro para cada processador | 4 |
| Placas de expansão | 7 | 4 |
| Discos | 4 | 2 |
| Placa-mãe | EATX, com um ou dois soquetes | ATX, ou AT na Vintage |

E quando vale a pena ter um? Os programas profissionais pedem dois núcleos de processador: o Midsoft Lithography, o Nextgre Planner Studio e o AutodeckCAD ([](jsc:autodeckcad)). Nas eras mais antigas cada processador só tem um núcleo, então você precisa de dois processadores para rodar esses programas, e isso só cabe num Computador Workstation. Nas eras mais novas um Computador Pessoal também dá conta.

```scene
{"blocks": [{"state": "jsc:sun_sparkstation_20[facing=south]", "x": 0, "y": 0, "z": 0}], "caption": "A Sun SPARKstation 20, uma pizza box com lugar para o monitor em cima. Arraste para girar.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.4}}
```

Há um para cada era, da Vintage à Exa, sempre uma torre sóbria no estilo da época. As baias da frente recebem as unidades internas: são duas na Vintage, duas atrás da porta na Legacy, duas na Transition, uma na Standard e nenhuma na Advanced e na Exa. Colocar no lugar, conectar e ligar é igualzinho ao Computador Pessoal.

## As workstations da Sun e da Pakard

A Sun e a Pakard fazem as próprias workstations, cada uma desenhada a partir da máquina de verdade que ela parodia. Elas são Computadores Workstation em tudo, menos no hardware, que é fechado: cada máquina só aceita a placa-mãe dela, e essa placa não entra em nenhum outro gabinete. A memória, os discos e as unidades das baias são os de sempre.

Table: As workstations da Sun e da Pakard

| Máquina | Era | Processadores | Memória | Slots | Discos | Baias |
| --- | --- | --- | --- | --- | --- | --- |
| Sun SPARKstation 1 | Vintage | o SPARC 25, soldado | 8 SIMMs | 3 SBus | 2 | Nenhuma |
| Sun SPARKstation 5 | Vintage | o microSPARK II 110, soldado | 8 SIMMs | 3 SBus | 2 | 1 |
| Sun SPARKstation 20 | Vintage | 4 módulos MBus | 8 SIMMs | 4 SBus | 2 | 1 |
| Sun Ultra 1 | Vintage | 2 módulos UPA | 8 SIMMs | 4 SBus | 2 | 1 |
| Sun Ultra 60 | Vintage | 2 módulos UPA | 16 módulos SDRAM | 4 PCI | 2 | 2 |
| Sun Blade 1000 | Legacy | 2 módulos Fireplane | 8 módulos SDRAM | 4 PCI | 2 | 1 |
| Pakard zx6000 | Legacy | 2 Itanic 2 | 12 módulos DDR | 4 PCI | 4 | 1 |

A placa Sun-4c, da SPARKstation 1, e a placa da SPARKstation 5 já vêm com o processador soldado. Na janela, o lugar dele aparece com um cadeado: ele veio com a placa, e ali não entra outro. Na hora de fazer essas placas, a receita leva o die microSPARK em vez de um soquete.

As máquinas mais antigas da Sun usam placas SBus, um barramento que só a Sun tem. Quatro placas de vídeo SBus servem nelas: a CG3, que só mostra a imagem em cores; a GX e a TurboGX, que são aceleradas; e a ZX, a placa 3D da Sun. Placa PCI não entra em slot SBus, e placa SBus não entra em slot PCI.

Os módulos de processador da Sun já trazem o próprio dissipador, e a Pakard prende um de cobre em cima de cada Itanic 2. Por isso essas máquinas não levam cooler: na face de refrigeração só há as ventoinhas do gabinete, uma nas pizza boxes e duas nas torres.

As SPARKstations e a Ultra 1 são pizza boxes, gabinetes baixinhos que ficam embaixo do monitor. Nelas a tampa que sai é a de cima, em vez da lateral, e a chave de energia fica atrás. Já a Ultra 60, a Blade 1000 e a zx6000 são torres, com o botão na frente.

Preste atenção no sistema que você vai instalar. Esses processadores têm conjuntos de instruções próprios, então um sistema feito para um PC comum não roda neles. As máquinas da Sun rodam o Solarix ou o NetBSD, e a zx6000 da Pakard, o PK-UX ou o Frames XP Edição de 64 Bits ([](jsc:the_systems)).

## As máquinas Pro da Quince

As máquinas Pro da Quince também são Computadores Workstation: a Russet Power G4 da Legacy e a Russet Pro da Transition e da Standard. Cada uma tem o seu gabinete e só aceita a sua placa lógica da Quince, com os processadores, a memória e as placas que ela permite ([](jsc:quince_computers)).

## Como fazer

O que você faz é só o gabinete, na bancada da era dele ([](jsc:electronics_workbench)): vai aço, alumínio, a placa gravada da era, fio de cobre, duas ventoinhas de gabinete e a moldura dele. A placa-mãe e as peças entram depois, como em todo computador. Aqui está a receita de cada era, da mais antiga à mais nova.

```recipes
type: jsc:vintage_electronics
making: jsc:vintage_workstation_computer
```

```recipes
type: jsc:legacy_electronics
making: jsc:legacy_workstation_computer
```

```recipes
type: jsc:transition_electronics
making: jsc:transition_workstation_computer
```

```recipes
type: jsc:standard_electronics
making: jsc:workstation_computer
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_workstation_computer
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_workstation_computer
```

As máquinas da Sun e da Pakard são feitas do mesmo jeito, com aço, a placa gravada da era, fio de cobre, as ventoinhas e a moldura própria, moldada em PVC.

## Se algo der errado

> [!PROBLEM] Uma placa-mãe não entra.
> As máquinas da Sun e da Pakard só aceitam a placa delas, e essas placas não entram em outro gabinete. O Computador Workstation aceita as placas EATX, já o Computador Pessoal não.

> [!PROBLEM] O lugar do segundo processador, ou a segunda fileira de memória, não aceita nada.
> A placa-mãe só tem um soquete. Use uma EATX de dois, e os outros lugares abrem junto ([](jsc:motherboards)).

> [!PROBLEM] Um processador não entra na placa de uma SPARKstation.
> As placas Sun-4c e SPARKstation 5 já têm o processador soldado. É por isso que o lugar dele aparece com um cadeado.

> [!PROBLEM] Uma placa de vídeo não entra numa placa-mãe da Sun.
> Se os slots são SBus, ela só aceita placas SBus: a CG3, a GX, a TurboGX ou a ZX.

> [!SEE] jsc:personal_computers, jsc:motherboards, jsc:graphics_cards
