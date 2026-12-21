---
section: hal_machines_parts
order: 600
---
# Onde os modelos rodam

Qualquer computador com um framework de IA treina e gera, mas o trabalho é do Rack de IA, um gabinete do Standard, do Advanced ou do Exa que só aceita AI Servers e suas unidades. Um AI Server ocupa duas baias: a sua baseboard junta as placas gráficas e de cálculo que segura, oito ao todo, e aceita as placas de processador neural feitas para ele, a TPX da Doodle, a Trainium da Amazone e a Maia da Midsoft.

As unidades do rack fazem o resto. O GPU Interconnect Switch junta as placas de todos os AI Servers numa só, com a memória de vídeo somada, para modelos grandes demais para um servidor. A Prateleira de Energia de IA alimenta o rack por um barramento. O High Compute Switch junta racks para treinar com vários de uma vez. A Unidade de Distribuição de Refrigerante de Rack (o CDU) leva água direto aos chips, e a água do rack passa a levar o dobro do calor; um Rack de IA esquenta, e sem o seu CDU os servidores ficam lentos.

O Cerebrum Systems CS-3, com três baias de altura, é um wafer inteiro de núcleos com 44 GB de memória nele. Ele empresta o wafer aos AI Servers do rack que estão rodando, os tokens mais rápidos de todos enquanto o modelo cabe no wafer; um maior tem os pesos trazidos de fora e espera por eles. É refrigerado a água e só roda com um CDU no rack.

A sua máquina precisa de um framework para treinar: Lantern, Theia, Espresso, TensorStream ou PyLantern, com o OpenCompute para as placas. O TensorServe e o vServe só carregam modelos e os servem.
