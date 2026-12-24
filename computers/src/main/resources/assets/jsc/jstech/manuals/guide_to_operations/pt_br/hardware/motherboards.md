---
section: hardware
order: 18
icon: jsc:motherboard_atx_standard_lga1150
covers_family: jsc:motherboards
---
# Placas-mãe

A placa-mãe é a placa em que todas as outras peças se encaixam, como o esqueleto de um computador de verdade. É ela que decide qual processador, qual memória e quais placas o computador aceita, e também em qual gabinete ela entra. Por isso ela é a primeira peça que você escolhe e a primeira que você coloca: antes dela, os slots das outras peças ficam fechados ([](jsc:assembly_screen)).

O resto a própria placa conta: passe o mouse em cima dela e a dica diz o fator de forma, o firmware, o soquete, os slots de memória e os tipos que eles aceitam, os slots de expansão e o barramento deles, se ela acende uma tela sozinha, se tem som próprio e de que era ela é.

> [!DEFINE] Fator de forma
> O tamanho da placa-mãe e o jeito como ela é fixada. É o que decide em quais gabinetes ela entra.

A {{table}} explica cada linha da dica.

```table
{"caption": "As linhas da dica de uma placa-mãe", "heads": ["Linha", "O que ela diz"], "rows": [[{"literal": "fator de forma <fator>"}, {"words": "O tamanho da placa, que decide em qual gabinete ela entra."}], [{"literal": "Firmware: <tipo>"}, {"words": "O firmware que está na placa, o da era dela: uma BIOS em texto, uma BIOS azul ou uma UEFI ([](jsc:firmware)). Se ela disser nenhum, ainda não tem nada gravado."}], [{"literal": "<n>x <soquete>  |  <n> RAM (<tipos>)  |  <n>x <barramento>"}, {"words": "Os lugares para processador e o soquete deles. Os slots de memória e os tipos que aceitam. Os slots de expansão, e o barramento do primeiro deles."}], [{"literal": "Os slots também aceitam placas <barramento>"}, {"words": "Alguns dos slots de expansão são de um barramento mais antigo."}], [{"literal": "Tem saída de vídeo própria, para o console"}, {"words": "Uma placa-mãe de servidor acende um monitor sozinha, então o servidor montado nela dispensa a placa de vídeo e deixa os slots de expansão livres. As outras, fora as dos computadores tudo-em-um, dizem que não têm: com elas, um monitor precisa de uma placa de vídeo, ou de um processador com gráficos."}], [{"literal": "Áudio na placa"}, {"words": "As placas da Transition em diante já vêm com som próprio."}], [{"literal": "Aceita apenas peças da sua própria era"}, {"words": "O processador, a memória e a placa de som têm que ser da era da placa-mãe. As outras placas dependem só do barramento."}]]}
```

## A placa-mãe e o gabinete

Cada computador aceita só alguns tipos de placa-mãe, e sempre da própria era dele. A {{table}} mostra quais.

Table: As placas-mãe que cada computador aceita

| Computador | Era | Placas-mãe que aceita |
| --- | --- | --- |
| Computador Pessoal | Vintage | Baby-AT e AT |
| Computador Pessoal | Legacy em diante | Só ATX |
| Computador Workstation | Todas as eras | EATX, de um soquete ou de dois |
| Computador de Crafting | Vintage | Baby-AT e AT |
| Computador de Crafting | Legacy em diante | Só ATX |
| Computador de Gerenciamento de Cluster | Vintage | Baby-AT e AT |
| Computador de Gerenciamento de Cluster | Legacy em diante | ATX e EATX |
| Servidor, de rack ou de um Servidor de Piso | Todas as eras | EEB e EATX |
| Mainframe | Todas as eras | Só MTX |
| Computador Gateway WAN | Todas as eras | Só MTX |
| Computador de Mineração | Transition em diante | Só MNG |

Se você segurar uma placa-mãe de outra era ou de outro tamanho em cima do slot, a janela avisa: "Este gabinete só aceita uma placa-mãe do seu tamanho e da sua era".

As placas mais baratas podem ter menos slots de memória ou de expansão do que cabem no gabinete. Nesse caso, a janela mostra só os slots que a placa tem.

## De onde vem uma placa-mãe

Você monta uma placa-mãe na Bancada de Eletrônica da era dela, em cima do gabarito do fator de forma, que a bancada usa mas não gasta ([](jsc:electronics_workbench)). Só que a placa feita assim sai sem firmware, e um computador montado nela só gira as ventoinhas. Antes de usar, é preciso que uma Pré-Instaladora grave o firmware ([](jsc:computer_making_machines)).

Ainda não tem uma Pré-Instaladora? Então use uma placa que já venha com firmware: o Técnico de TI vende ([](jsc:computer_villagers)), e as construções abandonadas têm várias, dentro de computadores e de caixas de peças ([](jsc:abandoned_buildings)).

## Os slots de expansão

Os slots de expansão funcionam num barramento. Do mais antigo ao mais novo, eles são ISA, PCI, AGP 2x, AGP 4x, AGP 8x, e PCI-e 1.0 a 8.0. As placas Vintage da Sun usam um barramento só delas, o SBus. Uma placa de expansão precisa de um slot da mesma família que a dela ([a família de barramento](jsc:build_refusals)).

Muitas placas-mãe têm slots de duas famílias, como as de verdade tinham. Na Vintage, a Baby-AT tem só slots ISA, as AT trazem ISA junto com PCI, e a melhor delas tem ainda um AGP para a placa de vídeo. As de mesa da Legacy têm um slot AGP ou PCI-e para a placa de vídeo e slots PCI para o resto. As da Transition ainda guardam um PCI ao lado dos PCI-e, e algumas placas de servidor também.

Já um slot PCI-e tem também uma largura e as linhas com que é ligado, conforme o chipset: primeiro o slot longo, depois um x1 entre dois longos, para caberem duas placas grossas, e, nas placas-mãe feitas para duas placas de vídeo, os dois longos dividem as linhas ([Placas de expansão](jsc:expansion_cards)).

## As placas de cada fabricante

As placas-mãe da Sun, da Prophet e da Pakard só aceitam os processadores da casa, SPARC ou Itanic. As das workstations são feitas cada uma para uma máquina ([](jsc:workstation_computers)): algumas também servem num servidor ou num gateway da mesma casa, mas nenhuma entra em outro gabinete. A da Sun-4c e a da SPARKstation 5 ainda vêm com o processador soldado. As dos Mainframes deles só servem nesses Mainframes ([](jsc:mainframes)). E as placas lógicas da Quince seguem a mesma ideia: cada uma é de uma máquina só ([](jsc:quince_computers)). Todas elas são montadas num gabarito próprio.

## Se algo der errado

> [!PROBLEM] Ela não entra no gabinete.
> O gabinete só aceita alguns fatores de forma, e só placas-mãe da era dele. Confira na {{table:-1}}.

> [!PROBLEM] O computador liga, as ventoinhas giram, e mais nada acontece.
> A placa-mãe está sem firmware, e a janela diz SEM FIRMWARE. Quem grava é uma Pré-Instaladora ([](jsc:computer_making_machines)).

> [!PROBLEM] Uma peça aparece na janela, mas não faz nada.
> Você trocou a placa-mãe por uma com menos slots. Tire a peça, ou use uma placa-mãe com mais slots daquele tipo.

> [!PROBLEM] Uma placa não entra num servidor.
> Um servidor só aceita placas de vídeo e de armazenamento, e só nos slots que tanto a placa-mãe quanto o gabinete dele têm. Num servidor pequeno são um ou dois, e a placa de vídeo já ocupa um. Monte o servidor numa placa-mãe de servidor, que tem saída de vídeo própria, e os slots ficam livres para as placas de armazenamento.

> [!SEE] jsc:eras, jsc:processors, jsc:memory
