---
section: fab
order: 45
icon: jsc:heavy_robot_arm
covers: [jsc:gantry_beam, jsc:heavy_robot_arm, jsc:kitting_table, jsc:assembly_rail, jsc:chassis_dock, jsc:scanner_bar, jsc:media_library, jsc:disc_lift, jsc:plug_head, jsc:console_tower, jsc:large_prebuilder_terminal, jsc:large_preinstaller_terminal]
---
# A Pré-Montadora Grande e a Pré-Instaladora Grande

O que a [Pré-Montadora e a Pré-Instaladora](jsc:computer_making_machines) fazem com um Computador Pessoal, estas duas fazem com as máquinas de vários blocos: uma junta as peças, a outra grava o que a máquina vai rodar. Dá para viver sem a Pré-Montadora Grande, já que você pode colocar um [Mainframe](jsc:mainframes) no chão e encher ele à mão. Ela serve para quando você monta muitos, ou quer que a rede monte por você.

As duas têm sete blocos de largura, cinco de altura e seis de fundo, com o meio aberto, que é onde a máquina fica enquanto elas trabalham. Dá para construir já no Vintage, e elas aceitam máquinas de qualquer era.

```table
{"caption": "Quanto cada uma demora, e o consumo", "heads": ["Máquina", "Tempo", "Consumo"], "rows": [[{"words": "Pré-Montadora Grande"}, {"words": "10 s, e meio segundo por peça"}, {"amount": 3000, "unit": "W"}], [{"words": "Pré-Instaladora Grande"}, {"words": "14 s, e um segundo a cada 100 MB gravados"}, {"amount": 3000, "unit": "W"}]]}
```

## A Pré-Montadora Grande

Coloque um gabinete vazio no slot marcado GABINETE e as peças dele nos outros, em qualquer ordem. Cada um dos outros 16 slots aceita até oito peças iguais. A {{table}} mostra o que ela monta.

Table: O que a Pré-Montadora Grande monta

| O gabinete | O que vai dentro |
| --- | --- |
| Mainframe | a placa-mãe, os processadores, os coolers, a memória, as placas, a fonte e os discos |
| Subframe | as mesmas peças, e a segunda fonte |
| Gateway WAN | as mesmas de um Mainframe |
| Servidor de Chão | as peças do servidor dele, e os discos das baias |
| Módulo de Armazenamento, de Expansão de Placas ou de Expansão de Memória | os discos, as placas ou a memória dele |

O gabinete sai de trás da porta sobre os trilhos, e os dois braços pegam as peças nas mesas e levam cada uma para o lugar, começando pela placa-mãe. As luzes da placa em cima da porta vão acendendo conforme as peças entram. No fim, a barra do scanner passa por cima da máquina, e ela volta para dentro.

O que sai é um item só: a máquina com todas as peças. Coloque no chão como colocaria uma vazia, e ela já fica montada. Se você quebrar, ela devolve o gabinete e as peças soltas, como sempre.

O que não couber no gabinete fica nos slots para o próximo. Se uma peça não servir de jeito nenhum, ela não monta nada e explica o motivo.

```multiblock
id: jsc:chain/large_prebuilder
caption: A Pré-Montadora Grande, montada
height: 180
```

```recipes
type: minecraft:crafting
making: jsc:large_prebuilder_terminal
```

## A Pré-Instaladora Grande

Ela recebe um Mainframe, um Subframe ou um Gateway WAN já com as peças, no slot marcado PEÇA, e as mídias de instalação nos outros oito. Grava o [firmware](jsc:firmware) da placa-mãe, depois o sistema, depois os programas, e só lê as mídias, sem gastar nenhuma.

A máquina sai entre as duas torres, e o cabeçote desce da ponte e se encaixa na frente dela. O elevador traz o disco da estante até o leitor, e o console da torre da direita mostra quanto do firmware, do sistema e dos programas já foi gravado, e quais discos da máquina já têm o sistema.

Uma máquina que você encheu à mão e já está no chão não é mais um item, então não entra aqui: instale pelo monitor dela ([](jsc:installing)). O firmware de um Servidor de Chão se grava na placa-mãe antes de ela entrar, na Pré-Instaladora pequena.

```multiblock
id: jsc:chain/large_preinstaller
caption: A Pré-Instaladora Grande, montada
height: 180
```

```recipes
type: minecraft:crafting
making: jsc:large_preinstaller_terminal
```

Encoste uma Interface de Crafting na entrada de cada uma, e o autocrafting da rede faz Mainframes prontos para colocar no chão ([](jsc:crafting_interfaces)).

## Se algo der errado

> [!PROBLEM] A Pré-Montadora Grande diz que não há gabinete vazio entre as peças.
> A máquina no slot já tem peças dentro, ou é uma que ela não monta: computador de um bloco só vai na Pré-Montadora pequena, e módulo que não leva peças, como o de Energia, já sai pronto.

> [!PROBLEM] A estrutura não se forma.
> O meio fica aberto: veja se não sobrou um bloco lá dentro. A imagem acima mostra cada camada.

> [!PROBLEM] A Pré-Instaladora Grande recusa um sistema.
> A máquina é de uma era mais antiga do que o sistema pede, o processador dela não roda ele, o disco é pequeno demais, ou está faltando nos slots algum dos discos de instalação.

> [!SEE] jsc:computer_making_machines, jsc:mainframes, jsc:subframes, jsc:mainframe_modules
