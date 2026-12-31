---
section: computers
order: 52
icon: jsc:mainframe
shows: [jsc:mainframe]
covers_family: jsc:mainframes
---
# Mainframes

O Mainframe é o computador que comanda uma rede. É ele que decide o que a rede faz e em que ordem: todo item que você guarda, pega ou manda craftar passa por ele. Sem um Mainframe, os seus computadores e racks são só máquinas ligadas por um cabo.

Cada rede tem exatamente um Mainframe, e só ele roda o Gerenciador de Rede ([](jsc:network_manager)). Dois Mainframes na mesma rede entram em conflito, então dê um para cada rede.

> [!DEFINE] Mainframe
> O único computador da rede que roda o Gerenciador de Rede e coordena o trabalho dela.

Há um Mainframe para cada era: o Mainframe (Standard), o Vintage, o Legacy, o Transition, o Advanced e o Mainframe IMB Exa. Alguns fabricantes têm os deles além desses ({{table:+3}}).

## Como colocar e conectar

O Mainframe é grande: três blocos de largura, dois de altura e dois de profundidade. Coloque o bloco dele no chão, bem no meio da fileira da frente. Se os 3 por 2 por 2 blocos estiverem livres, o gabinete se forma. Se não estiverem, o item continua na sua mão, e umas partículas marcam os lugares ocupados para você ver o que está atrapalhando.

Tudo o que o Mainframe precisa pode entrar por qualquer face de qualquer bloco do gabinete. Para colocar ele para funcionar, você deve:

1. Clicar no gabinete para abrir a tela de montagem e colocar as peças: uma placa-mãe MTX da era dele, uma fonte, pelo menos um processador com o cooler, memória, um disco e uma placa de vídeo.
2. Levar energia até ele, com qualquer cabo que traga energia ([](jsc:power_supplies)).
3. Dar uma tela a ele: encaixar um Módulo de E/S e um Módulo de Console num dos lados, e usar um Cabo Periférico no Módulo de Console ([](jsc:mainframe_modules)). O Quince Mainframe não aceita módulos, então nele você encosta um monitor, ou liga um com o Cabo Periférico ([](jsc:monitors)).
4. Apertar o botão de energia e instalar um sistema num dos discos dele, como o MC-NET, do mesmo jeito que em qualquer computador ([](jsc:installing), [](jsc:mc_net)). Até lá, ele não aceita nenhuma Operação: recusa cada uma e diz por quê.
5. Ligar ele aos roteadores e aos racks com o cabo backbone da era dele, ou de uma era mais antiga ([](jsc:first_network)). O cabo de acesso ele não aceita: leve os cabos de acesso dos seus computadores até um roteador, e o backbone do roteador até o Mainframe.

Da Standard em diante o backbone é de fibra, e o Mainframe só aceita fibra com uma Placa de Rede Óptica num dos slots de placa ([](jsc:expansion_cards)).

O Mainframe novo já vem com um engine, o Midsoft IQL Server, que é quem planeja o trabalho da rede ([](jsc:mainframe_services)). Está tudo certo quando a tela de montagem mostra ONLINE e VINCULADO, e o programa Rede do seu computador mostra o que a rede guarda ([](jsc:network_interactor)).

## As peças

A {{table}} mostra o que cabe num Mainframe.

```table
{"caption": "O que cabe num Mainframe", "rows": [[{"words": "Placa-mãe"}, {"literal": "1 MTX"}], [{"words": "Processadores, cada um com o seu cooler"}, {"words": "até 4"}], [{"words": "Memória"}, {"words": "até 8"}], [{"words": "Placas de expansão, contando as de vídeo"}, {"words": "até 6"}], [{"words": "Discos"}, {"words": "até 4"}], [{"words": "Fonte de alimentação"}, {"literal": "1"}], [{"words": "Slots de armazenamento"}, {"words": "até 27"}]]}
```

Os discos dele guardam o sistema e os programas dele. Já o que a rede armazena fica nos discos dos servidores ([](jsc:storage_servers)). Quando faltar lugar no gabinete para disco, placa ou memória, encaixe módulos nas laterais ([](jsc:mainframe_modules)).

É o hardware do Mainframe que define a velocidade da rede. A capacidade dele é a soma da dos processadores, e os Subframes que trabalham para ele somam mais um tanto ([](jsc:subframes)). Já a memória define o buffer de RAM, contado em itens: um módulo Vintage dá de 1 a 16 itens, um Advanced, de 2.048 a 32.768, e o maior da Exa, 524.288. O Mainframe trabalha pelo menor dos dois, a capacidade ou o buffer, então pouca memória segura processadores rápidos.

> [!DEFINE] Subframe
> Um computador que empresta a capacidade e as filas dele para o Mainframe da rede.

> [!DEFINE] Capacidade
> Quantos itens por tick os processadores do Mainframe dão conta de tratar, somados.

Os processadores rodam uma fila, e cada placa de vídeo roda mais uma, sem uma tirar capacidade da outra. Só que uma placa fraca deixa a fila dela lenta, e nesse caso a tela de montagem avisa: "A fila de uma placa roda no máximo na velocidade da CPU, e não mais rápido que a placa".

## A tela de montagem e o botão

Um clique no gabinete abre a tela de montagem ([](jsc:assembly_screen)). A {{table}} diz o que ela mostra do Mainframe.

Table: A tela de montagem

| Parte | O que mostra |
| --- | --- |
| CAPACIDADE (it/t) | Quantos itens por tick os processadores dão conta, somados. |
| FILAS | As filas dos processadores e das placas de vídeo. |
| BUFFER DE RAM (it) | Quantos itens a memória segura, somando todos os módulos. |
| INÍCIO AUTO | Liga o Mainframe sozinho quando a montagem está completa. |
| FAILOVER | Troca o Mainframe entre dono e reserva. |
| PWR, DISCO e REDE | Três luzes: energia, disco e rede. |
| EM ESPERA | Este Mainframe está esperando como reserva. |
| CONFLITO | Há dois donos no mesmo segmento da rede. |

O botão de energia fica embaixo, no meio da frente, na soleira do gabinete. Um clique nele liga ou desliga o Mainframe, não importa o que você tem na mão, e um clique em qualquer outro lugar abre a tela de montagem. Agachado e de mão vazia, o clique abre ou fecha o painel de serviço, e é só por essa abertura que dá para ver os processadores, a memória e as placas.

```scene
{"balloons": [{"detail": "A capacidade deles, somada, é a velocidade da rede.", "number": 1, "part": {"box": [4, 6, 5, 16, 8, 11], "x": 15, "y": 1, "z": 16}, "text": "Processadores"}, {"detail": "O tamanho dela define o buffer de RAM.", "number": 2, "part": {"box": [4, 1, 5, 15, 5, 11], "x": 15, "y": 1, "z": 16}, "text": "Memória"}, {"detail": "Cada placa roda mais uma fila.", "number": 3, "part": {"box": [4, 11, 5, 12, 16, 11], "x": 15, "y": 0, "z": 16}, "text": "Placas de vídeo"}, {"number": 4, "part": {"box": [4, 6, 5, 11, 11, 11], "x": 15, "y": 0, "z": 16}, "text": "Fonte de alimentação"}, {"number": 5, "part": {"box": [0, 7, 4, 12, 14, 11], "x": 17, "y": 0, "z": 16}, "text": "Discos"}, {"detail": "Clique nele para ligar ou desligar o Mainframe.", "number": 6, "part": {"box": [7, 3, 14, 9, 6, 16], "x": 16, "y": 0, "z": 16}, "text": "Botão de energia"}, {"detail": "Mostram que ele está rodando, que está numa rede e quando tem algum defeito.", "number": 7, "part": {"box": [0, 9, 14, 11, 11, 16], "x": 17, "y": 1, "z": 16}, "text": "Luzes de estado"}], "blocks": [{"data": "{VisualHardware:3695079,VisualSystems:0,VisualFlags:15}", "state": "jsc:mainframe[facing=south,optical=false]", "x": 16, "y": 0, "z": 16}, {"state": "jsc:mainframe_part[facing=south,core=false,era=3,optical=false]", "x": 15, "y": 0, "z": 16}, {"state": "jsc:mainframe_part[facing=south,core=false,era=3,optical=false]", "x": 17, "y": 0, "z": 16}, {"state": "jsc:mainframe_part[facing=south,core=false,era=3,optical=false]", "x": 15, "y": 0, "z": 15}, {"state": "jsc:mainframe_part[facing=south,core=true,era=3,optical=false]", "x": 16, "y": 0, "z": 15}, {"state": "jsc:mainframe_part[facing=south,core=false,era=3,optical=false]", "x": 17, "y": 0, "z": 15}, {"state": "jsc:mainframe_part[facing=south,core=false,era=3,optical=false]", "x": 15, "y": 1, "z": 16}, {"state": "jsc:mainframe_part[facing=south,core=true,era=3,optical=false]", "x": 16, "y": 1, "z": 16}, {"state": "jsc:mainframe_part[facing=south,core=false,era=3,optical=false]", "x": 17, "y": 1, "z": 16}, {"state": "jsc:mainframe_part[facing=south,core=false,era=3,optical=false]", "x": 15, "y": 1, "z": 15}, {"state": "jsc:mainframe_part[facing=south,core=true,era=3,optical=false]", "x": 16, "y": 1, "z": 15}, {"state": "jsc:mainframe_part[facing=south,core=false,era=3,optical=false]", "x": 17, "y": 1, "z": 15}], "caption": "Um Mainframe Standard rodando, sem o painel de serviço, para as peças aparecerem. Arraste para girar.", "height": 130}
```

O INÍCIO AUTO deixa o Mainframe sempre pronto. Com ele ligado e a montagem completa, o Mainframe liga na hora, passando pelo autoteste. Se uma mudança estragar a montagem, ele desliga, e quando ela volta a ficar completa ele liga de novo sozinho.

## Dono e reserva

Com a chave [FAILOVER](jsc:failover) desligada, o Mainframe é dono: ele assume o segmento de rede em que está, ou cria uma rede própria. Com ela ligada, ele é reserva: se já existe um dono na rede, ele entra nela sem comandar nada.

> [!DEFINE] Dono
> O Mainframe que comanda a rede dele, com o FAILOVER desligado.

> [!DEFINE] Reserva
> Um Mainframe que fica esperando numa rede comandada por outro, pronto para assumir.

Quando a rede fica sem dono, a reserva espera 3 segundos, que são 60 ticks, e assume. A contagem é salva junto com o mundo, então recarregar não faz ela começar de novo. Se dois donos ficam no mesmo segmento, a rede entra em conflito, e a tela mostra CONFLITO.

Quando você quebra um Mainframe, ele volta como item, e as peças que estavam nele caem no chão. Se ele era o último Mainframe da rede, a rede acaba. Mas o armazenamento e os arquivos dos servidores continuam lá, e um Mainframe novo cria outra rede, que acha tudo de volta ([](jsc:network_identity)).

## Os Mainframes dos fabricantes

Alguns Mainframes são de um fabricante. Eles funcionam como qualquer outro, só que com gabinete, tela de montagem e moldura próprios. A {{table}} mostra quais são.

Table: Os Mainframes dos fabricantes

| Mainframe | Era | Placas que ele aceita |
| --- | --- | --- |
| Sun Starflare | Vintage | a Sun Starflare System Board |
| Pakard Hyperdome | Legacy | as Pakard sx1000 e sx2000 Cell Boards |
| Pakard Hyperdome 2 | Transition | as Pakard Hyperdome 2, Hyperdome 2 i4 e Hyperdome 2 i6 Cell Boards |
| Quince Mainframe | Transition, Standard e Advanced, um em cada | a Placa Lógica Quince dele ([](jsc:quince_computers)) |
| Mainframe IMB Exa | Exa | as placas-mãe MTX da Exa |

Todos eles, menos o Mainframe IMB Exa, têm hardware fechado: cada um só aceita as placas da própria linha, e nenhum outro Mainframe aceita essas placas. O Hyperdome também aceita as placas mais novas da linha dele: o da Legacy aceita a cell sx2000, da Transition, e o Hyperdome 2 aceita a cell i4, da Standard, e a i6, da Advanced. Só que os processadores e a memória seguem sempre a era da placa, então uma cell sx2000 usa processadores e memória da Transition. No Starflare, os módulos UltraSPARK ficam de pé em conectores próprios na placa, e o Quince Mainframe roda os sistemas da Quince, como o Quince OS X Server.

O Hyperdome não tem a chave FAILOVER porque a reserva já está dentro dele. O gabinete é dividido em duas partições, a metade esquerda da placa e a direita. A segunda só vira reserva, e só aparece na tela, quando tem um processador e memória dela. Aí, quando o sistema da primeira cai, a segunda traz o Mainframe de volta sozinha depois de 5 segundos.

## Como fazer

A bancada de cada era monta a sua própria versão ([](jsc:electronics_workbench)). Aqui está a receita de cada era, da mais antiga à mais nova.

```recipes
type: jsc:vintage_electronics
making: jsc:vintage_mainframe
```

```recipes
type: jsc:legacy_electronics
making: jsc:legacy_mainframe
```

```recipes
type: jsc:transition_electronics
making: jsc:transition_mainframe
```

```recipes
type: jsc:standard_electronics
making: jsc:mainframe
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_mainframe
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_mainframe
```

Os Mainframes dos fabricantes também são feitos na bancada da era deles, cada um com a sua moldura de policarbonato. O Mainframe IMB Exa é o da Exa, ali em cima, e o Quince Mainframe daqui é o da Standard.

```recipes
type: jsc:vintage_electronics
making: jsc:starflare_mainframe
```

```recipes
type: jsc:legacy_electronics
making: jsc:hyperdome_mainframe
```

```recipes
type: jsc:transition_electronics
making: jsc:hyperdome_2_mainframe
```

```recipes
type: jsc:standard_electronics
making: jsc:quince_mainframe_standard
```

## Se algo der errado

> [!PROBLEM] O Mainframe não se forma.
> Libere todo o espaço de 3 por 2 por 2 blocos e coloque de novo. As partículas mostram o que está no caminho.

> [!PROBLEM] Todas as Operações ficam na fila.
> O Mainframe está sem sistema. Instale um nele ([](jsc:installing)).

> [!PROBLEM] A fibra não se liga ao Mainframe.
> Coloque uma Placa de Rede Óptica num dos slots de placa dele ([](jsc:expansion_cards)).

> [!PROBLEM] A tela mostra CONFLITO.
> Há dois donos no mesmo segmento. Tire um deles dali, ou ligue o FAILOVER em um dos dois.

> [!PROBLEM] A rede está lenta.
> Processadores mais rápidos dão mais capacidade, e mais placas de vídeo dão mais filas. Olhe também a memória: um buffer pequeno segura a capacidade.

> [!PROBLEM] O chat avisa de um conflito de rede: dois Mainframes na mesma rede.
> Deixe um Mainframe em cada rede e separe os cabos entre elas.

> [!PROBLEM] O cabo de acesso de um computador não se liga ao Mainframe.
> O Mainframe só aceita o backbone. Leve o cabo de acesso até um roteador, e o backbone do roteador até o Mainframe ([](jsc:routers)).

> [!PROBLEM] Um Mainframe não aceita uma placa da Sun ou da Pakard.
> Essas placas são de hardware fechado, e cada uma só serve no Mainframe dela: a Starflare System Board no Sun Starflare, e uma cell do Hyperdome num Pakard Hyperdome ou Hyperdome 2.

> [!PROBLEM] O Mainframe não liga quando você aperta o botão de energia.
> Ou não está chegando energia nele, ou falta alguma peça. Leve um cabo que traga energia até qualquer bloco do gabinete ([](jsc:power_supplies)) e veja na tela de montagem o que falta.

> [!SEE] jsc:states_and_queues, jsc:failover
