---
section: computers
order: 54
icon: jsc:vintage_workstation_computer
covers_family: jsc:workstation_computers
---
# Computadores Workstation

Um Computador Workstation é um Computador Pessoal feito para trabalho mais pesado: você instala um sistema nele, roda programas e alcança a rede a partir dele como de qualquer PC ([](jsc:personal_computers)), mas o gabinete dele comporta mais. Ele aceita dois processadores lado a lado, oito módulos de memória, sete placas de expansão e quatro discos, e as placas-mãe EATX de dois soquetes que um Computador Pessoal não aceita mais. Os programas profissionais pedem os seus dois processadores: o Midsoft Lithography, o Nextgre Planner Studio e o AutodeckCAD ([](jsc:autodeckcad)).

```scene
{"blocks": [{"state": "jsc:sun_sparkstation_20[facing=south]", "x": 0, "y": 0, "z": 0}], "caption": "A Sun SPARKstation 20, uma pizza box com lugar para o monitor em cima. Arraste para girá-la.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.4}}
```

Há um Computador Workstation de cada era, do Vintage ao Exa, cada um uma torre sóbria da sua era. As baias da frente aceitam os drives internos: duas na do Vintage, duas atrás da porta da do Legacy, duas na do Transition, uma na do Standard, nenhuma nas do Advanced e do Exa.

Faça um a partir do gabinete, vazio: aço, alumínio, a placa gravada da era, fio de cobre, duas ventoinhas de gabinete da era e a sua própria moldura. A placa-mãe e as peças entram depois.

## As workstations da Sun e da Pakard

A Sun e a Pakard fazem workstations próprias, cada uma desenhada a partir da máquina real que parodia. Elas são Computadores Workstation em tudo menos no hardware, que é fechado: cada máquina aceita só a sua própria placa-mãe, e essa placa não entra em nenhum outro gabinete. A memória, os discos e os drives das baias são os comuns.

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

A placa Sun-4c da SPARKstation 1 e a placa da SPARKstation 5 trazem o processador soldado nelas. O assento do processador o mostra sob um cadeado: ele vem com a placa, e o assento não aceita outro. Faça essas placas com o die microSPARK no lugar de um soquete.

As máquinas mais antigas da Sun recebem as placas no SBus, um barramento só da Sun. Quatro placas de vídeo SBus servem nelas: a CG3, um quadro de cor simples; a GX e a TurboGX, aceleradas; e a ZX, a placa 3D da Sun. Nenhuma placa PCI entra em um slot SBus, e nenhuma placa SBus em um slot PCI.

Os módulos de processador da Sun trazem os próprios dissipadores, e a Pakard fixa um dissipador de cobre sobre cada Itanic 2, por isso essas máquinas não aceitam cooler: a face de refrigeração delas tem só as ventoinhas do gabinete, uma em uma pizza box e duas em uma torre.

As SPARKstations e a Ultra 1 são pizza boxes: gabinetes baixos que ficam debaixo do monitor. A tampa sai por cima, onde a de uma torre sai pelo lado, e o interruptor fica atrás. A Ultra 60, a Blade 1000 e a zx6000 são torres, com o botão de ligar na frente.

Faça uma máquina da Sun ou da Pakard só do gabinete: aço, a placa gravada da era, fio de cobre, as ventoinhas do gabinete e a sua própria moldura, moldada em PVC. A placa-mãe e as peças entram depois, como em todo computador.

## As máquinas Pro da Quince

As máquinas Pro da Quince também são Computadores Workstation: a Russet Power G4 do Legacy e a Russet Pro do Transition e do Standard. Cada uma mantém o seu próprio gabinete e aceita só a sua própria placa lógica da Quince, com os processadores, a memória e as placas que essa placa aceita ([](jsc:quince_computers)).

## Se algo der errado

> [!PROBLEM] Uma placa-mãe não entra.
> As máquinas da Sun e da Pakard aceitam só a sua própria placa-mãe, e as placas delas não entram em nenhum outro gabinete. Um Computador Workstation aceita as placas EATX de dois soquetes; um Computador Pessoal não.

> [!PROBLEM] Um processador não entra na placa de uma SPARKstation.
> As placas Sun-4c e SPARKstation 5 têm o processador soldado. O assento o mostra sob um cadeado.

> [!PROBLEM] Uma placa de vídeo não entra em uma placa-mãe da Sun.
> Uma placa-mãe com slots SBus aceita só placas SBus: a CG3, a GX, a TurboGX ou a ZX.

> [!SEE] jsc:personal_computers, jsc:motherboards, jsc:graphics_cards
