---
section: racks
order: 58
icon: jsc:kvm_switch
covers_family: jsc:rack_equipment
---
# Equipamentos do rack

Nem tudo que vai num rack é computador. Algumas unidades estão ali para servir o rack: trazem a fibra, resfriam, seguram tudo quando a luz cai, ou deixam um monitor só mostrar todas as máquinas. Só que elas também ocupam lugar, como um servidor, então as oito unidades do rack são divididas entre as máquinas e o que serve a elas.

A {{table}} mostra as unidades de rack que não são computadores.

Table: Unidades de rack que não são computadores

| Unidade | Ocupa | O que faz |
| --- | --- | --- |
| KVM Switch | 1 U | Deixa um monitor só mostrar todas as máquinas do rack |
| Nobreak de Rack | 1 U | Segura o rack na bateria quando a energia cai: 2,7 MJ, até 3 kW |
| Expansão de Bateria do Nobreak | 1 U | Soma 2,7 MJ à bateria do Nobreak de Rack, e dá para usar várias |
| Unidade de Refrigeração | 1 U | Aumenta o orçamento de calor, mais a cada era mais nova |
| Painel de Ventilação | 1 U | Soma 500 W ao orçamento de calor, num rack de qualquer era |
| Interface de Fibra Óptica | 1 U | Deixa a traseira do rack aceitar o Cabo de Fibra Óptica |
| Interface de Fibra Óptica Advanced | 1 U | Deixa a traseira do rack aceitar o Cabo de Fibra Óptica e o Cabo de Fibra OM5 |
| Interface de Fibra Óptica 800G Exa | 1 U | Deixa a traseira de um rack da Exa aceitar todas as fibras, até o Cabo de Fibra CPO |
| PDU | 1 U | Mede o consumo de cada baia, e deixa o IQL e os jobs ligarem e desligarem as baias |
| Gaveta de Discos | 2 U | Mais dez baias de disco para o servidor logo acima dela |
| Biblioteca de Fitas | 2 U | Dez fitas da era dela, onde o Serviço de Backup guarda os backups |
| CXL Switch, CXL Memory Pool, Accelerator Pool | 1 U, 2 U, 2 U | Memória e placas emprestadas aos servidores do rack, nos racks da Exa ([](jsc:cxl)) |

## Como colocar

Elas são colocadas como um servidor: segure a unidade e clique na frente do rack, ou ponha ela numa fileira pela tela do rack ([](jsc:server_racks)). Nessa mesma tela, clique no painel de uma unidade para ler o cartão dela.

Um rack aceita as unidades da era dele e das anteriores, como faz com os servidores. Então um KVM Switch Vintage entra num rack da Standard, mas um da Standard nunca entra num rack Vintage. O KVM Switch, o Nobreak de Rack e a expansão dele, a Unidade de Refrigeração, o PDU e a Biblioteca de Fitas existem em todas as eras. O Painel de Ventilação é um só para todas, e pega a cor do rack em que está. Já a Gaveta de Discos é da Standard, então pede um rack da Standard ou mais novo.

O tipo de rack também conta. O Rack de Supercomputador aceita todas, menos as Interfaces de Fibra Óptica, porque a fibra nunca chega nele. O Rack de IA só aceita o Painel de Ventilação, o PDU, as unidades CXL e as que são próprias dele ([](jsc:ai_racks)). E o Tanque de Imersão não aceita nenhuma.

## Um monitor para o rack inteiro

O KVM Switch (teclado, vídeo e mouse) deixa um monitor só mostrar todas as máquinas do rack, então você não precisa de uma tela para cada uma. Um rack com dois ou mais computadores precisa dele para você escolher qual quer ver ([](jsc:kvm_switch)).

## Resfriamento

A Unidade de Refrigeração aumenta o calor que o rack consegue tirar, e a de uma era mais nova aumenta mais, até os 4.000 W da Exa. O Painel de Ventilação é uma tampa furadinha que soma 500 W. Quando as máquinas começam a ficar lentas, é de um desses que você precisa ([](jsc:rack_cooling_and_heat)).

## A fibra

Da Standard em diante o backbone é de fibra, e ela só entra no rack por uma Interface de Fibra Óptica. A da Standard aceita o Cabo de Fibra Óptica. A da Advanced, que só entra num rack da Advanced ou da Exa, aceita também o Cabo de Fibra OM5. Uma só basta, em qualquer fileira, e os servidores do rack não precisam de placa de rede ([](jsc:data_cables)). Já o backbone de cobre, das eras anteriores, não precisa de interface nenhuma.

## Energia

O Nobreak de Rack segura o rack inteiro quando a energia cai: cada um guarda 2,7 MJ e aguenta 3 kW, e cada Expansão de Bateria do Nobreak soma mais 2,7 MJ, quantas couberem no rack. Enquanto a linha traz energia o bastante, ele se carrega por cima do que as máquinas consomem. Na bateria, a tela do rack diz NA BATERIA, o sistema de cada servidor avisa, e com 10% eles se desligam direitinho. Acima do que ele aguenta, o nobreak entra em bypass e não protege nada.

O cartão dele mostra o estado, a carga da bateria, quanto ela guarda, o consumo ligado nele, quanto tempo ele dura com esse consumo, e que desliga os servidores com 10%. Para ter uma ideia, um de 2,7 MJ segura 1.500 W por quase meia hora. A Expansão de Bateria do Nobreak só soma a um Nobreak de Rack do mesmo rack: sem um, ela não guarda nada, e o cartão dela diz nenhum em NOBREAK.

O PDU, a unidade de distribuição de energia, mede o que cada baia consome, e o cartão dele lista tudo. O da Exa se chama Power Shelf Exa. Com ele, a energia das baias fica nas mãos da rede: QUERY power lista cada servidor de um rack com PDU, com os watts dele e se está ligado, e UPDATE power SET on = no WHERE server = 'VAULT-01' desliga ele, num prompt ou num job ([](jsc:iql_jobs)).

## Mais lugar para discos e fitas

A Gaveta de Discos soma as dez baias dela às do servidor que está logo acima: os discos entram no armazenamento e no array dele. Sem um servidor logo acima, ela não faz nada.

A Biblioteca de Fitas guarda dez fitas da era dela, com uma unidade que enrola as fitas. É o armazenamento frio dos backups da rede: enorme, e lento ([](jsc:backups)). Ela atende a rede dos servidores do rack em que está. O cartão dela mostra as fitas, o que elas guardam e o que a unidade está fazendo: parada, enrolando, lendo ou gravando.

Já as placas de armazenamento de um servidor vão nos slots de expansão dele, e não no rack ([](jsc:raid_arrays)).

## Como fazer

A bancada de cada era monta as unidades da era dela ([](jsc:electronics_workbench)). Aqui estão as da Standard, uma de cada tipo. As das outras eras são feitas do mesmo jeito, com as peças da era delas. Já o Painel de Ventilação é craftado na crafting table.

```recipes
type: jsc:standard_electronics
making: jsc:rack_ups
```

```recipes
type: jsc:standard_electronics
making: jsc:ups_battery_expansion
```

```recipes
type: jsc:standard_electronics
making: jsc:cooling_unit
```

```recipes
type: jsc:standard_electronics
making: jsc:fibre_optic_interface
```

```recipes
type: jsc:standard_electronics
making: jsc:pdu
```

```recipes
type: jsc:standard_electronics
making: jsc:drive_shelf
```

```recipes
type: jsc:standard_electronics
making: jsc:tape_library
```

```recipes
type: minecraft:crafting
making: jsc:vent_panel
```

## Se algo der errado

> [!PROBLEM] Num rack com vários computadores, não dá para escolher um no monitor.
> Monte um KVM Switch no rack. Ele ocupa uma unidade.

> [!PROBLEM] Uma unidade não entra: "Esta unidade pertence a um rack mais novo, ou a outro tipo de rack".
> Ela é de uma era mais nova que a do rack, ou esse tipo de rack não aceita ela. Use uma da era do rack ou de uma mais antiga.

> [!PROBLEM] O Cabo de Fibra OM5 não se liga ao rack.
> O rack tem a Interface de Fibra Óptica da Standard, que só aceita o Cabo de Fibra Óptica. Monte a da Advanced, num rack da Advanced ou da Exa.

> [!PROBLEM] Os discos de uma Gaveta de Discos não aparecem em nenhum servidor.
> A gaveta só serve ao servidor logo acima dela. Monte ela na fileira embaixo do servidor.

> [!PROBLEM] Os servidores se desligaram sozinhos enquanto faltava energia.
> A bateria do Nobreak de Rack chegou a 10%. Coloque Expansões de Bateria do Nobreak para durar mais.

> [!PROBLEM] O rack diz BYPASS.
> As máquinas dele consomem mais do que o Nobreak de Rack aguenta. Monte um segundo, que aguenta mais 3 kW.

> [!PROBLEM] O cartão de uma Expansão de Bateria do Nobreak diz nenhum em NOBREAK.
> Ela só funciona junto de um Nobreak de Rack. Monte um no mesmo rack.

> [!PROBLEM] UPDATE power responde "nenhuma baia de um rack com PDU nesta rede está assim".
> O rack precisa de um PDU, e o servidor precisa estar na rede. Confira também o nome do servidor.

> [!PROBLEM] Uma fita não entra na Biblioteca de Fitas.
> A biblioteca só aceita as fitas da era dela: o Rolo de Fita na da Vintage, a DLT na da Legacy, a LTO-3 na da Transition, a LTO-6 na da Standard, a LTO-9 na da Advanced e a LTO-10 na da Exa.

> [!SEE] jsc:server_racks, jsc:rack_cooling_and_heat, jsc:upses, jsc:cxl
