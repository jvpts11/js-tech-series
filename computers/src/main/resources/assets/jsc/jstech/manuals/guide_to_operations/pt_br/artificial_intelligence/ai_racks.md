---
section: artificial_intelligence
order: 10
icon: jsc:ai_rack
---
# O Rack de IA e os seus servidores

O Rack de IA é um gabinete do Standard, do Advanced ou do Exa que aceita AI Servers e as unidades feitas para eles, o seu Vent Panel, um PDU e, no Exa, as unidades de CXL. Ele recebe água pelo topo, como o Supercomputer Rack, e dissipa 5.000 W sozinho.

Um AI Server ocupa duas baias. A sua baseboard segura oito placas, os seis slots de expansão de um servidor e mais dois lugares, e junta todas: nenhum slot corta a potência de uma placa. Ela aceita placas gráficas e de cálculo e as placas de processador neural feitas para AI Servers, a TPX da Doodle, a Trainium da Amazone e a Maia da Midsoft; a tela do rack acende um trilho para cada placa colocada.

> [!DEFINE] GPU Interconnect Switch
> Junta as GPUs de todos os AI Servers do rack numa só, com a memória de vídeo somada, para modelos grandes demais para um servidor.

> [!DEFINE] Prateleira de Energia de IA
> Alimenta o Rack de IA por um barramento a partir de fontes redundantes: os AI Servers dele rodam nela, e não nas próprias fontes, quantas placas tiverem, e as fontes deles não se desgastam. Quem se desgasta é a prateleira, como uma fonte redundante: as quatro unidades dela carregam o que os servidores puxam, e a dica dela mostra cada uma.

> [!DEFINE] High Compute Switch
> Liga o Rack de IA à linha High compute, para treinar com vários racks como se fossem um.

> [!DEFINE] Unidade de Distribuição de Refrigerante de Rack
> Leva água direto aos chips: a água do rack passa a levar o dobro do calor.

Um AI Server trabalha as placas ao máximo enquanto treina ou gera, então o rack esquenta; sem o CDU os servidores do seu Rack de IA ficam lentos quando ele esquenta.

## Se algo der errado

> [!PROBLEM] Um AI Server cheio de placas não liga.
> A fonte dele é pequena demais para as placas. Ponha uma Prateleira de Energia de IA no rack, e ela o alimenta.

> [!PROBLEM] Todos os AI Servers do rack caíram de uma vez, e o log de eventos diz que a Prateleira de Energia de IA falhou.
> As quatro unidades dela se gastaram. Troque a prateleira e ligue os servidores de novo. Uma prateleira que perdeu uma unidade ainda funciona: troque-a antes que a última se vá.

> [!PROBLEM] Uma placa não entra na baseboard.
> A baseboard aceita placas gráficas, de cálculo e de processador neural. Uma Tallas HX1 serve o seu modelo num computador, não numa baseboard.

> [!PROBLEM] O Neural Manager diz que um AI Server está quente e lento.
> Ponha uma Unidade de Distribuição de Refrigerante de Rack no rack dele, e dê água ao rack pelo topo.
