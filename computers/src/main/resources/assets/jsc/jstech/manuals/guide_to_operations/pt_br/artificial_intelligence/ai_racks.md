---
section: artificial_intelligence
order: 10
icon: jsc:ai_rack
---
# O Rack de IA e os servidores dele

Aqui, a inteligência artificial serve para fazer itens: um modelo aprende um item a partir de amostras dele, e depois faz esse item gastando só energia, direto no armazenamento da sua rede. Qualquer computador consegue fazer isso um pouco ([](jsc:ai_frameworks)), mas é um Rack de IA cheio de placas que faz em grande quantidade. Se você nunca criou um modelo, comece pelo Neural Manager ([](jsc:neural_manager)).

O Rack de IA é um gabinete das eras Standard, Advanced e Exa que aceita Servidores de IA e as unidades feitas para eles, além do Painel de Ventilação, de um PDU e, na era Exa, das unidades de CXL. A água entra por cima, como no Rack de Supercomputador, e mesmo sem ela o rack já dá conta de 5.000 W de calor.

Um Servidor de IA ocupa duas baias. A baseboard dele leva oito placas, os seis slots de expansão de um servidor normal e mais dois, e junta a força de todas: nela, nenhum slot corta a potência de uma placa. Servem placas de vídeo, placas de computação e as placas de processador neural feitas para Servidores de IA, que são a TPX da Doodle, a Trainium da Amazone e a Maia da Midsoft. Na tela do rack, cada placa encaixada acende uma gaveta. Na frente, ele tem quatro baias de disco, ou oito no da era Advanced, e uma entrada de mídia, que aceita um pen drive, um disco óptico ou um disco com um dataset ou um modelo dentro.

> [!DEFINE] GPU Interconnect Switch
> Junta as GPUs de todos os Servidores de IA do rack numa só, com a memória de vídeo somada, para os modelos que não cabem num servidor.

> [!DEFINE] Power Shelf de IA
> Alimenta o Rack de IA por um barramento, com fontes redundantes. Os Servidores de IA passam a usar a energia dela em vez das próprias fontes, não importa quantas placas tenham, e as fontes deles param de se desgastar. Quem se desgasta é ela, como uma fonte redundante: são quatro unidades carregando tudo o que os servidores puxam, e a dica do item mostra o estado de cada uma.

> [!DEFINE] High Compute Switch
> Liga o Rack de IA na linha High compute, para vários racks treinarem como se fossem um.

> [!DEFINE] CDU de Rack
> É o CDU do rack: leva a água direto até os chips, e com isso a água do rack carrega o dobro do calor.

Quem monta o rack, o Servidor de IA e as unidades é a bancada de cada uma dessas eras ([](jsc:electronics_workbench)).

## Montando um

1. Coloque o rack, e leve até ele energia e o cabo da rede, como em qualquer rack ([](jsc:server_racks)).
2. Monte um Servidor de IA como qualquer servidor, com placa-mãe, processadores, memória e fonte, e encaixe na baseboard as placas de vídeo, de computação ou de processador neural. Depois coloque ele no rack e dê um disco a ele.
3. Coloque uma Power Shelf de IA, para as placas terem a energia que pedem, e uma CDU de Rack.
4. Leve água fria até a porta que fica no teto do rack ([](jsc:liquid_cooling)).
5. No Servidor de IA, instale um sistema ([](jsc:installing)) e um framework de IA da era dele ([](jsc:ai_frameworks)).

Deu certo quando a página Servidores do Neural Manager mostra a máquina com as placas dela.

Enquanto treina ou gera, um Servidor de IA usa as placas no máximo, então o rack esquenta bastante. É a água que leva esse calor embora: sem ela, os seus Servidores de IA vão ficando lentos conforme o rack esquenta.

## Se algo der errado

> [!PROBLEM] Um Servidor de IA cheio de placas não liga.
> A fonte dele não dá conta de tantas placas. Coloque uma Power Shelf de IA no rack, e ela alimenta o servidor.

> [!PROBLEM] Todos os Servidores de IA do rack caíram de uma vez, e o log de eventos diz que a prateleira de energia falhou.
> As quatro unidades dela se gastaram. Troque a prateleira e ligue os servidores de novo. Uma prateleira que perdeu uma unidade continua funcionando, então troque ela antes que a última se vá.

> [!PROBLEM] Uma placa não encaixa na baseboard.
> A baseboard só aceita placas de vídeo, de computação e de processador neural. Já uma Tallas HX1 trabalha num computador, e não numa baseboard.

> [!PROBLEM] O Neural Manager diz que um Servidor de IA está quente e ficou lento.
> Coloque uma CDU de Rack no rack dele, e leve água até o topo do rack.

> [!SEE] jsc:neural_manager, jsc:ai_frameworks, jsc:cerebrum_cs3, jsc:liquid_cooling
