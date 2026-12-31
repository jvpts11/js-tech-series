---
section: hardware
order: 21
icon: jsc:gpu_vertex_gtx_970
covers_family: jsc:graphics_cards
---
# Placas de vídeo

A placa de vídeo é quem desenha a imagem: ela acende os monitores e desenha as janelas neles. Sem uma, o computador não tem como mostrar nada, a menos que o processador venha com gráficos integrados ou que a placa-mãe seja de servidor, que acende um monitor sozinha ([](jsc:motherboards)).

Para usar uma, coloque ela num slot de expansão da placa-mãe (o longo, se a placa-mãe for PCI Express) e ligue um monitor ao computador ([](jsc:monitors)). As placas maiores consomem centenas de watts, então confira antes se a fonte dá conta ([](jsc:power_supplies)). Você monta uma placa de vídeo na Bancada de Eletrônica da era dela ([](jsc:electronics_workbench)).

Toda placa tem uma memória só dela, a memória de vídeo (VRAM). Cada monitor usa um pouco dela, os maiores usam mais, e cada janela que desenha imagens também gasta a sua parte.

> [!DEFINE] Memória de vídeo (VRAM)
> A memória da própria placa de vídeo, que os monitores e as janelas que desenham imagens usam.

Já um processador com gráficos integrados não tem memória de vídeo. Ele pega emprestado um quarto da RAM do computador, até 1.792 MB, para desenhar a imagem. Se o computador tiver uma placa de vídeo, essa divisão não acontece.

Num Mainframe, a placa de vídeo tem outro papel: cada uma abre mais uma fila paralela, ou seja, mais uma linha de trabalho rodando junto com as outras. Com três placas, ele trabalha em quatro filas, a dos processadores e uma por placa ([Estados, prioridades e filas](jsc:states_and_queues)).

A fila de uma placa nunca passa da velocidade dos processadores do Mainframe. Se uma placa for mais lenta do que eles, a fila dela aparece em âmbar na dica do indicador FILAS.

O slot também conta ([Placas de expansão](jsc:expansion_cards)). Num slot mais antigo, ou ligado com menos linhas do que a largura da placa, ela roda mais devagar do que a dica promete. A {{table}} mostra quanto da velocidade sobra. Com as linhas é igual: cada vez que elas caem pela metade, metade do que restava se perde, mas nunca sobra menos de um oitavo.

Table: Uma placa num slot mais antigo

| O slot, comparado com a placa | Quanto da velocidade sobra |
| --- | --- |
| Da mesma geração, ou mais novo | Tudo |
| Uma geração mais antigo | Metade |
| Duas gerações mais antigo | Um quarto |
| Três gerações mais antigo, ou mais | Um oitavo, que é o mínimo |

Essa perda vale também para a memória de vídeo que o computador conta e para a fila da placa.

São 143 placas, da VGA-256 à Envya Vertex RTX 11090 da Exa. A dica de cada uma mostra os núcleos, a memória de vídeo, o consumo e o slot para o qual ela foi feita.

## A placa de um servidor

Quase toda placa-mãe de servidor tem slots x8, curtos demais para uma placa de vídeo comum. Três placas pequenas foram feitas para eles, com o conector desse tamanho: a Sun XVR-300, na Transition, a Velocion FlarePro 2270, na Standard, e a Velocion FlarePro WX 2100, na Advanced. Elas acendem as telas de um sistema gráfico e pouca coisa além disso, gastando no máximo 35 W. Se você só usa o servidor pelo prompt, nem precisa de uma.

## Os três fabricantes

Da Advanced em diante, três fabricantes vendem placas de vídeo: a Envya, com as Vertex, a Velocion, com as Radiance, e a Integra, a mais nova, com as **Arco**. Uma Arco rende menos que as maiores placas da época dela, mas tem bastante memória de vídeo pelo que custa, e todas trazem unidades de matriz para modelos de IA. A {{table}} mostra as linhas.

Table: As Arco da Integra

| Linha | Placas | Para que serve |
| --- | --- | --- |
| Mesa | A310 a A770, B570 e B580; na Exa, C580 a F770 | Para a imagem de um computador e a fila dele |
| Workstation | Pro A40, A60, B50, B60 e B70 | Mais memória de vídeo com menos watts, num dissipador de cobre: uma Pro B50 tem 16 GB e consome 70 W |
| Borda | A580E e A750E | O dobro da memória de vídeo das de mesa e nenhuma ventoinha, para uma máquina que nunca para |

## Duas ou mais placas como uma só

De duas a quatro placas do mesmo chip podem trabalhar juntas, como se fossem uma. Para isso, você deve:

1. Colocar as placas nos slots longos da placa-mãe.
2. Encaixar a ponte delas no lugar da ponte, que é o contorno pontilhado que a tela de montagem desenha sobre as placas quando já há duas. Algumas não precisam de ponte, como mostra a {{table:+2}}.
3. Olhar a linha GRÁFICOS no painel da frente. Se elas se ligaram, ela mostra o nome da ligação e o ganho; se não, mostra com quantas linhas cada placa está rodando.

Placas unidas por uma ponte viram uma fila só. As que se ligam sem ponte continuam com uma fila cada. Nas pontuações, dos dois jeitos elas contam como uma placa.

A {{table}} mostra quanto se ganha.

Table: Placas ligadas

| Placas ligadas | Potência, comparada com uma placa |
| --- | --- |
| 2 | 1,8 vez |
| 3 | 2,4 vezes |
| 4 | 2,8 vezes |

Cada fabricante tem o próprio jeito de ligar as placas, e cada jeito tem a própria ponte. Eles estão na {{table}}. Nem toda placa se liga: as que se ligam dizem isso na dica, como em "Liga-se a outras placas: SLX".

Table: As ligações e as pontes

| Ligação | Placas | Ponte |
| --- | --- | --- |
| SLI | A Voodoo GFX da Tridex, no máximo duas | Cabo SLI da Tridex, uma fita: cada placa desenha uma linha sim, outra não |
| SLX | As Vertex da Envya, da 6600 GT à GTX 1080 Ti, até quatro | Ponte SLX, de 2, 3 ou 4 vias; a GTX 1080 e a 1080 Ti ligam no máximo duas, na Ponte SLX HB (numa Ponte SLX comum elas rendem 1,5 vez uma placa, e não 1,8) |
| CrossWire | As Radiance da Atrion e da Velocion de uma mesma família, da X800 XT à HD 7970, no máximo duas | Ponte CrossWire |
| CrossWire sem ponte | A R9 290X, a R9 Fury X, a RX 480, a RX 580 e a RX Vega 64, até quatro | nenhuma: elas se ligam pelos próprios slots |
| EVLink | As placas de computação Tessera da Envya, no máximo duas | Ponte EVLink |

A memória de vídeo também muda. Com SLI, SLX e CrossWire, cada placa guarda uma cópia da mesma coisa, então o grupo fica com a memória da menor delas. Com EVLink as memórias se somam, e o grupo fica com tudo.

Cada placa ligada precisa de pelo menos oito linhas. Uma placa-mãe feita para duas placas liga o segundo slot longo com oito e divide com ele as do primeiro, então, com os dois ocupados, as duas rodam em x8 ([Placas-mãe](jsc:motherboards)). Já as placas-mãe de mesa da Advanced ligam o segundo com só quatro, e nelas nenhuma dupla se liga: use uma placa-mãe de workstation. A dica da ponte diz quantas placas ela une, e o lugar da ponte diz por que uma dupla não se ligou: chips diferentes, linhas de menos, ponte de outra ligação, ou ponte em placas que não precisam dela.

## Placas de computação

As placas de computação (as Tessera da Envya e as Radiance MI da Velocion) não têm saída de vídeo, e por isso não acendem monitor nenhum. Um computador que só tenha dessas precisa de gráficos de outro lugar para mostrar uma imagem. O que elas fazem é dar potência às filas de um Mainframe e ao trabalho de IA ([](jsc:ai_racks)). A dica delas avisa que não acendem monitor.

## Quanta memória de vídeo um monitor usa

Um monitor é contado pelos blocos da tela dele. O gasto é o número de blocos vezes o custo de um bloco na era dele.

A {{table}} mostra quanto custa cada bloco.

Table: Memória de vídeo de um bloco de monitor

| Era | Memória de vídeo por bloco |
| --- | --- |
| Vintage | 64 KB (monocromático) ou 256 KB (16 cores) |
| Legacy | 4 MB |
| Transition | 16 MB |
| Standard | 64 MB |
| Advanced | 256 MB |
| Exa | 1 GB |
| Singularity | 4 GB |

Um telão da Standard com 3 blocos de largura e 2 de altura, por exemplo, usa 6 vezes 64 MB, ou seja, 384 MB.

Uma janela que desenha imagens custa um quarto de um bloco colorido da era do computador, ou um bloco inteiro quando está maximizada. Só os programas gráficos gastam essa memória, e uma janela minimizada não gasta nada.

## Se algo der errado

> [!PROBLEM] O monitor fica apagado com o computador desligado.
> É assim mesmo: os monitores só acendem com o computador ligado. Ligue ele.

> [!PROBLEM] O monitor diz "O computador não tem saída de vídeo: instale uma placa de vídeo".
> O computador não tem placa de vídeo e o processador não tem gráficos, ou as placas dele são todas de computação. Coloque uma placa de vídeo, ou use um processador com gráficos integrados.

> [!PROBLEM] O monitor diz "Memória de vídeo insuficiente: este monitor precisa de <a>, e há <b> livres".
> Use uma placa com mais memória de vídeo, ou menos monitores, ou monitores menores.

> [!PROBLEM] Uma placa rende menos do que a dica dela diz.
> Ela está num slot mais antigo, ou num ligado com menos linhas do que a largura dela. Passe a placa para um slot mais novo, ou para um com todas as linhas.

> [!PROBLEM] O computador não liga mais desde que a placa entrou.
> As peças pedem mais do que a fonte dá, e o indicador CONSUMO fica vermelho. Use uma fonte de mais watts ([](jsc:power_supplies)).

> [!PROBLEM] Duas placas não se ligam.
> Segure a ponte em cima do lugar dela, e a janela diz o motivo. As placas têm que ser do mesmo chip (ou da mesma família, no CrossWire), cada uma num slot com oito linhas ou mais, e com a ponte certa. Da R9 290X em diante, sem ponte.

> [!SEE] jsc:monitors, jsc:expansion_cards, jsc:states_and_queues
