---
section: racks
order: 60
icon: jsc:immersion_tank
shows: [jsc:immersion_tank]
---
# O tanque de imersão

O tanque de imersão é o rack do Exa de um tipo próprio: um gabinete deitado no chão, com 3 blocos de comprimento, 2 de profundidade e 2 de altura, com os servidores de pé dentro de um fluido que não conduz eletricidade. O fluido leva o calor deles, por isso as ventoinhas param.

> [!DEFINE] Resfriamento por imersão
> Resfriar servidores colocando-os num fluido que leva o calor embora, em vez de soprar ar sobre eles.

Ele tem oito assentos ao longo do comprimento, que são as fileiras do rack. Aceita os servidores de 1U, de armazenamento e de computação e os qServes de todas as eras, e nada mais: nenhuma unidade de rack. Um servidor de 2U ocupa dois assentos. Coloque um servidor pela tela do tanque, ou segure-o e use o teto do tanque sobre o assento que quiser. Um servidor traz as unidades dele dentro do item ([](jsc:rack_drive_bays)).

## O fluido

Despeje o fluido por cima, com um balde ou um cano no teto. Ele guarda 16 baldes, e um fluido de cada vez ({{table}}).

Table: Os dois fluidos

| Fluido | Leva no máximo | Observações |
| --- | --- | --- |
| Óleo de Imersão | cerca de 100 kW | Monofásico: nunca ferve e leva o calor embora correndo. |
| Fluido de Imersão Bifásico | cerca de 200 kW | Ferve nos chips quentes e condensa na serpentina do tanque. Evapora devagar enquanto trabalha, um milibalde por minuto a cada 20 kW, e precisa ser completado. |

Abaixo de três quartos, o topo dos servidores fica fora do fluido e ele leva menos calor. Abaixo de nove décimos, a lâmpada FLUIDO fica âmbar e a tela pede para completar.

## A água

O fluido passa o calor para o trocador de calor do tanque, e a água da instalação leva embora: a Água Fria entra pela porta de baixo na ponta do tanque e a Água Quente sai pela de cima, um quilowatt para cada milibalde por segundo, até onde o fluido aguenta. Um Dry Cooler ou uma torre de resfriamento esfria a água quente de novo ([](jsc:liquid_cooling)).

Essa água é todo o resfriamento dele. Com o interruptor BOMBA desligado, sem água ou sem fluido, nada leva o calor: o fluido esquenta, e os servidores ficam mais lentos e depois desarmam, como em qualquer rack ([](jsc:rack_cooling_and_heat)).

## A tela

A tela mostra os servidores de pé no fluido, com os dissipadores brilhando conforme a carga; CALOR, o que eles produzem contra o que a água leva; NÍVEL; FLUIDO, a temperatura; e SAÍDA DE CALOR, para onde vai o calor. ENERGIA desliga todos os servidores, ou liga todos quando nenhum está rodando.

> [!NOTE]
> O interruptor LINHA HEAT aparece apagado: a saída do calor do tanque por uma linha HEAT para as máquinas que o usam vem com o J's Industrial.

## Se algo der errado

> [!PROBLEM] Os servidores ficam lentos e desarmam.
> O calor não está saindo. Confira o interruptor BOMBA, a água fria entrando, espaço para a água quente sair e o nível do fluido.

> [!PROBLEM] O fluido não entra.
> O tanque guarda um fluido de cada vez. Esvazie-o antes de trocar do óleo para o fluido bifásico, ou ao contrário.

> [!SEE] jsc:server_racks, jsc:liquid_cooling, jsc:rack_drive_bays
