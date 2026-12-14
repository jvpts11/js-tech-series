---
section: hardware
order: 21
icon: jsc:gpu_vertex_gtx_970
covers_family: jsc:graphics_cards
---
# Placas de vídeo

A placa de vídeo desenha a imagem: ela acende os monitores e desenha as janelas neles. Um computador sem placa de vídeo não tem o que mostrar, a menos que seu processador tenha gráficos integrados.

A placa tem uma memória própria, a memória de vídeo (VRAM). Cada monitor usa parte dela, e um monitor maior usa mais, e cada janela que desenha uma imagem própria também usa um pouco.

> [!DEFINE] Memória de vídeo (VRAM)
> A memória própria da placa de vídeo. Os monitores e as janelas que desenham imagens a usam.

Um processador com gráficos integrados não tem memória de vídeo própria. Ele usa um quarto da RAM do computador para a sua imagem, até 1.792 MB. Um computador com placa de vídeo própria não divide sua RAM dessa forma.

Em um Mainframe, cada placa acrescenta uma fila paralela: uma linha de trabalho que o Mainframe executa ao mesmo tempo que as outras. Um Mainframe com três placas executa quatro filas, uma de seus processadores e uma para cada placa ([Estados, prioridades e filas](jsc:states_and_queues)).

A fila de uma placa nunca roda mais rápido que os processadores do Mainframe. A placa cuja fila roda mais devagar que isso aparece em âmbar.

As placas vão nos slots de expansão da placa-mãe ([Placas de expansão](jsc:expansion_cards)). Uma placa em um slot mais antigo, ou em um slot ligado com menos pistas do que a largura da placa, roda mais devagar do que sua dica de ferramenta diz. A tabela mostra quanto da sua velocidade ela mantém; cada vez que as pistas caem pela metade, ela perde metade do que restava, e nunca mantém menos de um oitavo.

A {{table}} mostra uma placa em um slot de expansão mais antigo.

Table: Uma placa em um slot de expansão mais antigo

| Slot em comparação com a placa | Velocidade que a placa mantém |
| --- | --- |
| A mesma geração ou mais nova | Tudo |
| Uma geração mais antiga | Metade |
| Duas gerações mais antigas | Um quarto |
| Três ou mais gerações mais antigas | Um oitavo, que é o mínimo que ela mantém |

Essa mesma fração reduz a memória de vídeo que o computador conta para a placa, e a fila da placa.

Há 116 placas, da VGA-256 à Envya Vertex RTX 11090 da Exa. Passe o cursor sobre uma placa e a dica de ferramenta mostra seus núcleos, sua memória de vídeo e sua potência.

## Duas ou mais placas como uma

De duas a quatro placas do mesmo chip podem ser ligadas para rodar como uma. Coloque-as nos slots longos da placa-mãe e depois a ponte delas no assento da ponte, o contorno pontilhado que a tela de montagem desenha sobre as placas quando duas delas estão no lugar. Placas ligadas formam uma fila só e contam como uma placa em todas as pontuações.

A {{table}} mostra quanto as placas ligadas fazem.

Table: Placas ligadas

| Placas ligadas | Potência de uma placa |
| --- | --- |
| 2 | 1,8 vez |
| 3 | 2,4 vezes |
| 4 | 2,8 vezes |

Cada fabricante liga suas placas do seu jeito, e cada jeito tem sua ponte. A {{table}} mostra quais são.

Table: As ligações e suas pontes

| Ligação | Placas | Ponte |
| --- | --- | --- |
| SLI | A Voodoo GFX da Tridex, duas no máximo | Tridex SLI Cable, uma fita: cada placa desenha uma linha sim, outra não |
| SLX | As Vertex da Envya, da 6600 GT à GTX 1080 Ti | SLX Bridge, de 2, 3 ou 4 vias; a GTX 1080 e a 1080 Ti ligam duas no máximo, na SLX HB Bridge |
| CrossWire | As Radiance da Atrion e da Velocion de uma mesma família, da X800 XT à HD 7970 | CrossWire Bridge |
| CrossWire sem ponte | A R9 290X, a R9 Fury X, a RX 480, a RX 580 e a RX Vega 64 | Nenhuma: ligam-se pelos slots |
| EVLink | As placas de computação Tessera da Envya | EVLink Bridge |

Placas ligadas dividem a memória da imagem. Com SLI, SLX e CrossWire cada placa guarda uma cópia, então o grupo tem a memória de vídeo da sua menor placa; com EVLink as placas a somam, então o grupo tem toda ela.

Cada placa ligada precisa de oito pistas ou mais. Uma placa-mãe feita para duas placas liga seu segundo slot longo com oito pistas e divide com ele as pistas do primeiro, então as duas rodam em x8 quando ambas têm uma placa ([Placas-mãe](jsc:motherboards)). A dica da ponte diz quantas placas ela liga, e o assento da ponte diz por que um par não se liga: dois chips diferentes, pistas de menos, uma ponte da ligação de outro fabricante, ou uma ponte onde não cabe nenhuma. A linha GRAPHICS do painel frontal mostra a ligação e o seu ganho, ou as pistas com que cada placa roda.

## Placas de computação

As placas de computação (as Tessera da Envya e as Radiance MI da Velocion) não têm saídas: não acendem monitor nenhum, então um computador só com placas de computação precisa de gráficos próprios para mostrar uma imagem. Elas dão sua potência às filas do Mainframe, e a dica delas diz que não acendem monitor.

## Memória de vídeo para os monitores

Um monitor é contado em blocos da sua tela grande. Seu custo de memória de vídeo é o número de blocos vezes o custo de um bloco na sua era.

A {{table}} mostra a memória de vídeo de um bloco de monitor.

Table: Memória de vídeo para um bloco de monitor

| Era | Memória de vídeo para um bloco |
| --- | --- |
| Vintage | 64 KB (monocromático) ou 256 KB (16 cores) |
| Legacy | 4 MB |
| Transition | 16 MB |
| Standard | 64 MB |
| Advanced | 256 MB |
| Exa | 1 GB |
| Singularity | 4 GB |

Uma janela que desenha uma imagem custa um quarto de um bloco de cores da sua era, ou um bloco inteiro enquanto estiver maximizada. Apenas programas gráficos usam essa memória, e uma janela minimizada não usa nenhuma.

## Se algo der errado

> [!PROBLEM] O monitor fica apagado enquanto o computador está desligado.
> Ligue o computador. Os monitores só acendem enquanto o computador estiver funcionando.

> [!PROBLEM] O monitor continua apagado.
> Não há placa de vídeo no computador, e o processador não tem gráficos. Coloque uma placa, ou use um processador com gráficos integrados.

> [!PROBLEM] O monitor diz "Memória de vídeo insuficiente: este monitor precisa de <a>, e há <b> livres".
> Use uma placa com mais memória de vídeo, ou menos monitores, ou monitores menores.

> [!PROBLEM] Uma placa faz menos do que sua dica de ferramenta diz.
> Ela está em um slot de expansão mais antigo, ou em um ligado com menos pistas do que a largura dela. Mova-a para um slot mais novo, ou para um ligado com todas as suas pistas.

> [!PROBLEM] Duas placas não se ligam.
> Passe o cursor sobre o assento da ponte: ele diz o porquê. As placas precisam ser de um mesmo chip, cada uma em um slot com oito pistas ou mais, com a ponte do seu fabricante, ou sem nenhuma a partir da R9 290.

> [!SEE] jsc:monitors, jsc:expansion_cards, jsc:states_and_queues
