---
section: hal_machines_parts
order: 600
---
# Onde os modelos rodam

Aqui, inteligência artificial faz itens. Você mostra uns milhares de diamantes a um modelo, ele aprende o que é um diamante e, daí em diante, faz diamantes a partir de energia, direto no armazenamento da rede. Às vezes sai um diamante com seis dedos, mas isso é assunto de outro capítulo. Qualquer computador com um framework de IA, ligado a uma rede, treina e gera, e a {{table}} mostra até onde cada era leva você.

> [!DEFINE] Modelo
> Um arquivo cheio de números que aprendeu, com exemplos, a fazer um item ou a prever um estoque. Depois de treinado, ele é carregado na memória de uma máquina para trabalhar.

> [!DEFINE] Token
> A mordida com que um modelo trabalha. Todo item custa uma quantidade de tokens: quanto mais caro o item, mais tokens.

Table: O que um modelo de cada era consegue fazer

| Era | Arquitetura | Faz, além do que as eras anteriores fazem |
| --- | --- | --- |
| Vintage | MLP, CNN | pedra, pedregulho, terra, areia, troncos |
| Transition | DBN | ferro, cobre, carvão, redstone |
| Standard | VAE, GAN | ouro, lápis-lazúli, quartzo |
| Advanced | Transformer, MoE, SSM, Difusão | diamantes e esmeraldas; o Transformer e a Difusão, também netherita, detritos ancestrais e cascos de shulker |

A lista do que pode ser feito fica nas configurações do servidor, então a do seu pode ser outra. A Estrela do Nether e os Élitros não estão nela: tem coisa que você ainda precisa levantar da cadeira para conseguir.

## Os programas

Para treinar, a sua máquina precisa de um framework: o NeuroSim na era Vintage, o Lantern na Legacy, o Theia na Transition, o Espresso ou o TensorStream na Standard, e o PyLantern na Advanced. Os três primeiros trabalham no processador, até o OpenCompute colocar as placas de vídeo na jogada. Já o TensorServe e o vServe só carregam e servem modelos. Todos são programas como qualquer outro: um disco achado ou comprado, ou um pacote do Mirror ([](jsc:programs), [](jsc:ai_frameworks)).

## O rack

O lugar certo para esse trabalho é o Rack de IA, um gabinete das eras Standard, Advanced e Exa que só aceita Servidores de IA e as unidades deles. Um Servidor de IA ocupa duas baias. A baseboard dele junta as placas de vídeo e de computação que estiverem nela, até oito, e aceita também as placas de processador neural feitas para ele, a TPX da Doodle, a Trainium da Amazone e a Maia da Midsoft, que geram, mas não treinam.

As unidades do rack cuidam do resto. O GPU Interconnect Switch junta as placas de todos os Servidores de IA numa só, com a memória de vídeo somada, para modelos que não cabem num servidor. A Power Shelf de IA alimenta o rack por um barramento. O High Compute Switch liga vários racks para treinarem juntos. E a CDU de Rack, que todo mundo chama de CDU, leva água direto nos chips, então a água do rack carrega o dobro do calor. Isso importa, porque um Rack de IA esquenta feito chapa de lanchonete e, sem CDU, os servidores ficam lentos ([](jsc:ai_racks)).

O Cerebrum Systems CS-3 tem três baias de altura e é um wafer inteiro de núcleos, com 44 GB de memória nele mesmo. Ele empresta esse wafer aos Servidores de IA do rack que estiverem rodando, e nada faz tokens tão rápido, desde que o modelo caiba nele. Um modelo maior tem os pesos trazidos de fora, e aí é esperar. Ele é refrigerado a água e só funciona com um CDU no rack ([](jsc:cerebrum_cs3)).

> [!SEE] jsc:ai_racks, jsc:ai_frameworks, jsc:hal_manager_page
