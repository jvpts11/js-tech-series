---
section: racks
order: 60
icon: jsc:immersion_tank
shows: [jsc:immersion_tank]
---
# O Tanque de Imersão

O Tanque de Imersão é um rack diferente, que só a Exa tem: um gabinete deitado no chão, com 3 blocos de comprimento, 2 de profundidade e 2 de altura, onde os servidores ficam em pé, mergulhados num fluido que não conduz eletricidade. É o fluido que leva o calor deles, por isso as ventoinhas até param. Num Rack de Servidores, uma leva de servidores fortes fica lenta por causa do calor, já o tanque tira até umas cem vezes o que o rack tira sozinho.

> [!DEFINE] Resfriamento por imersão
> Resfriar servidores mergulhando eles num fluido que leva o calor embora, em vez de soprar ar neles.

Ele tem oito assentos ao longo do comprimento, que são as fileiras dele. Aceita os servidores de 1U, os de armazenamento, os de computação e os qServes de todas as eras, e mais nada: nenhuma unidade de rack. Um servidor de 2U ocupa dois assentos.

## O que você vai precisar

- O tanque, feito na bancada da Exa.
- 16 baldes de um dos fluidos, ou pelo menos 12.
- Um Dry Cooler, com dois canos, dois corantes e um balde de água ([](jsc:liquid_cooling)). CDU não precisa, porque o tanque tem uma bomba própria.
- Servidores já montados, de preferência com o sistema instalado. O tanque não aceita KVM Switch, então um monitor só mostra um servidor dele enquanto tiver um só. Por isso, prepare os servidores antes num Rack de Servidores, ou acesse eles pelo nome depois ([](jsc:remote_access)).

## Como montar

1. Coloque o tanque. O bloco que você coloca vira o meio da frente dele, virada para você.
2. Leve energia a qualquer bloco dele, e o backbone da rede até a traseira. Ele aceita qualquer cabo de backbone, de cobre ou de fibra: as portas dele já são ópticas, então aqui a fibra não precisa de interface.
3. Despeje o fluido por cima: use um balde dele no tanque, ou leve um cano até o teto.
4. Ligue os canos da água. As duas portas ficam na ponta que está à sua esquerda, olhando de frente, no bloco de trás: a Água Fria entra pela de baixo, e a Água Quente sai pela de cima. Leve a de cima até a Entrada de Líquido do Dry Cooler, e a Saída de Líquido do Dry Cooler até a de baixo. Onde os dois canos se encostarem, pinte cada um de uma cor.
5. Use um balde de água no tanque, em qualquer bloco. Ela vai para o circuito de água, e nunca para o fluido.
6. Coloque os servidores, pela tela do tanque, ou segurando um e usando no teto, em cima do assento que você quer. O servidor já traz os discos dentro do item ([](jsc:rack_drive_bays)).
7. Abra a tela com a mão vazia, veja se a BOMBA está ligada e aperte ENERGIA.

Deu certo quando a tela diz ONLINE e SAÍDA DE CALOR mostra "Água".

## O fluido

Cabem 16 baldes, de um fluido só por vez ({{table}}).

Table: Os dois fluidos

| Fluido | Quanto calor ele tira, no máximo | Observações |
| --- | --- | --- |
| Óleo de Imersão | uns 100 kW | Monofásico: nunca ferve, e leva o calor embora circulando. |
| Fluido de Imersão Bifásico | uns 200 kW | Ferve nos chips quentes e condensa na serpentina do tanque. Enquanto trabalha ele evapora devagar, um milibalde por minuto a cada 20 kW, então precisa ser completado. |

Os dois saem de um Reator Químico: o óleo, de acetileno e hidrogênio, e o fluido bifásico, de ácido fluorídrico e metanol ([](jsc:chemistry_machines)).

Pela frente do tanque dá para ver o fluido, na altura em que ele está, com os servidores lá dentro e as luzes deles piscando. O óleo é cor de âmbar. O bifásico é azul claro: com os servidores ligados, ele borbulha em cima dos chips, o vapor fica logo acima, e as gotas escorrem de volta da serpentina.

Abaixo de três quartos do tanque, a parte de cima dos servidores fica fora do fluido, e ele tira menos calor. Abaixo de nove décimos, a lâmpada FLUIDO fica âmbar e a tela pede para completar.

## A água

O fluido passa o calor para o trocador de calor do tanque, e é a água que leva ele embora, um quilowatt para cada milibalde por segundo, até onde o fluido aguenta. O Dry Cooler esfria a água quente de novo, até 100 kW dela num lugar frio, e menos onde o ar é quente. Se você precisar de mais, use mais de um, ou um Chiller com uma Torre de Resfriamento ([](jsc:liquid_cooling)).

Essa água é todo o resfriamento que ele tem. Com o interruptor BOMBA desligado, sem água ou sem fluido, nada tira o calor: o fluido esquenta, e os servidores ficam lentos e depois desarmam, como em qualquer rack ([](jsc:rack_cooling_and_heat)).

## A tela dele

A tela mostra os servidores mergulhados no fluido, com os dissipadores brilhando conforme o trabalho de cada um.

Table: O que a tela do tanque mostra

| Parte | O que mostra |
| --- | --- |
| CALOR | O que os servidores produzem, contra o que a água consegue tirar. |
| NÍVEL | Quanto fluido tem no tanque. |
| FLUIDO | A temperatura do fluido. |
| SAÍDA DE CALOR | Para onde o calor vai: "Água", "Falta água", "Sem água" ou "Bomba desligada". |
| ENERGIA | Desliga todos os servidores, ou liga todos quando nenhum está rodando. |
| BOMBA | Faz o fluido passar pelo trocador de calor. Deixe ligada. |

> [!NOTE]
> O interruptor LINHA HEAT aparece apagado: é a saída do calor do tanque, por uma linha HEAT, para as máquinas que usam esse calor, e ela vem com o J's Industrial.

Se você quebrar o tanque, o fluido continua dentro do item dele, e os servidores voltam para você.

## Como fazer

```recipes
type: jsc:exa_electronics
making: jsc:immersion_tank
```

## Se algo der errado

> [!PROBLEM] Os servidores ficam lentos e desarmam.
> O calor não está saindo. Confira o interruptor BOMBA, se a água fria está chegando, se a água quente tem para onde ir e o nível do fluido.

> [!PROBLEM] SAÍDA DE CALOR diz "Falta água".
> O calor pede mais água do que está chegando. Use outro balde de água no tanque, e veja se o Dry Cooler está formado, com energia e num lugar de ar frio.

> [!PROBLEM] O fluido não entra.
> O tanque guarda um fluido só por vez. Para trocar o óleo pelo fluido bifásico, ou o contrário, esvazie ele antes, usando baldes vazios nele.

> [!PROBLEM] O monitor não mostra nada, e o tanque tem dois servidores ou mais.
> O monitor precisaria de um KVM Switch para escolher entre eles, e o tanque não aceita nenhum. Acesse cada um pelo nome, com ssh ([](jsc:remote_access)). O Controle Remoto mostra o tanque uma vez só, como faz com um rack, e não cada servidor.

> [!SEE] jsc:liquid_cooling, jsc:server_racks, jsc:rack_drive_bays
