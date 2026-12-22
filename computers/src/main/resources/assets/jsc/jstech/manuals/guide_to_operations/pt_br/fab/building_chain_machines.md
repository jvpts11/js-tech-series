---
section: fab
order: 37
icon: jsc:machine_terminal
covers_family: jsc:building_chain_machines
---
# Montando uma máquina da cadeia

O que uma bancada faz à mão, uma peça de cada vez, as máquinas da cadeia fazem em quantidade: elas britam e fundem o minério, laminam e trefilam o metal, fazem a química, crescem o silício, fazem os chips e prensam as placas e as telas. Cada máquina é um multibloco que você constrói bloco a bloco, na forma que é só dela.

Uma máquina é feita de quatro tipos de bloco. A sua carcaça, uma de cinco pelo trabalho que ela aguenta: a Carcaça de Máquina para as máquinas mecânicas, a Carcaça Refratária para o calor, a Carcaça Revestida para o que corrói, a Carcaça de Vácuo para vácuo e gases, e a Carcaça de Sala Limpa para as Estações de Litografia. Os seus blocos de trabalho, que fazem dela o que ela é: os rolos de um Britador, a teia de fios de uma Serra de Wafers. As suas entradas e saídas, por onde as coisas entram e saem. E o seu próprio terminal, que a opera: o Terminal do Gravador a Plasma para o Gravador a Plasma, o Terminal do Britador para o Britador.

> [!DEFINE] Terminal de Máquina
> O armário de controle de que é feito o terminal de cada máquina. Numa mesa de trabalho, o Terminal de Máquina e um bloco de trabalho de uma máquina fazem o próprio terminal dessa máquina: o Terminal de Máquina e uma Câmara de Gravação fazem o Terminal do Gravador a Plasma.

Você distingue as entradas e saídas pelo conector e pela faixa: verde recebe, laranja entrega, amarelo é a energia, e a Porta Periférica ciano liga uma Estação de Litografia ao seu computador. A Porta de Dados, no azul dos cabos de rede, põe uma máquina na rede por si mesma; o [computador quântico](jsc:quantum_computer) tem uma. A Entrada de Itens e a Saída de Itens recebem e entregam itens, a Entrada de Líquido e a Saída de Líquido líquidos, a Entrada de Gás e a Saída de Gás gases, e a Entrada de Energia recebe energia.

Construa cada bloco no seu lugar, com o próprio terminal da máquina no lugar do terminal, virado para onde você quer a frente da máquina. Um [Projetor de Estruturas](jscore:structure_projector) mostra a forma antes de você construí-la. O terminal procura a forma da sua máquina inteira em volta dele um instante depois de você o colocar e sempre que um bloco da forma muda, e a sua janela diz que a máquina não está formada enquanto nenhuma está de pé.

Formada, a máquina é desenhada como uma só: a sua carcaça e os seus blocos de trabalho se fundem no seu modelo, as suas entradas e saídas não desenham nada próprio, e o seu giroflex gira enquanto ela trabalha. Ela mostra no que está trabalhando, com as cores do que entra e do que sai.

Use o terminal para abrir a janela da máquina, com os seus slots, os seus tanques e a energia que ela guarda. As coisas entram pelas suas entradas e saem pelas suas saídas, vindas de e indo para o que as move: um funil, um cano, os barramentos da rede ou uma [Interface de Fabricação](jsc:crafting_interfaces), que a opera para a fabricação automática da rede.

A aba Upgrades da janela guarda os [upgrades](jscore:upgrades) da máquina: dois numa máquina Vintage, ou numa que serve todas as eras, três numa máquina Legacy ou Transition, e quatro da Standard em diante.

Toda máquina, menos o Forno de Coque, consome a sua energia em baixa tensão pela sua Entrada de Energia, e só enquanto trabalha. O Forno de Coque queima parte do seu próprio carvão, como um de verdade. Num servidor configurado para deixar os seus computadores funcionarem sem energia, as máquinas também funcionam sem.

## Fazendo os blocos

Uma mesa de trabalho faz os blocos da forma de uma máquina a partir de lingotes, placas e vidro: as carcaças, as entradas e saídas, os blocos de trabalho e o terminal. Toda carcaça sai de quatro em quatro.

A {{table}} mostra as cinco carcaças.

Table: As cinco carcaças

| Carcaça | Para | Feita de |
| --- | --- | --- |
| Carcaça de Máquina | máquinas mecânicas | lingotes de ferro e lingotes de zinco |
| Carcaça Refratária | calor | tijolos e lingotes de ferro |
| Carcaça Revestida | o que corrói | vidro e lingotes de ferro |
| Carcaça de Vácuo | vácuo e gases | lingotes de cobre e placas de aço inoxidável |
| Carcaça de Sala Limpa | as Estações de Litografia | placas de alumínio e fibra de vidro |

![O Terminal de Máquina](item:jsc:machine_terminal)

O próprio Terminal de Máquina é feito na Bancada de Eletrônica Vintage ([](jsc:electronics_workbench)). Os blocos de trabalho de cada máquina e o seu terminal têm receitas próprias, que o visualizador de receitas mostra junto da máquina.

## Sua primeira máquina, o Britador

O Britador precisa só do que uma fornalha e a bancada Vintage dão a você. O zinco bruto e o manganês bruto derretem em lingotes na fornalha do jogo ([](jsc:ore_and_metal_machines)).

1. Na bancada Vintage, faça um Terminal de Máquina e um Motor Elétrico.
2. Numa mesa de trabalho, faça Carcaça de Máquina, uma Entrada de Energia, uma Entrada de Itens e uma Saída de Itens.
3. Faça o Acionamento do Britador com uma Carcaça de Máquina, um Motor Elétrico e blocos de ferro, e o Rolo do Britador com uma Carcaça de Máquina, lingotes de ferro e lingotes de manganês.
4. Junte o Terminal de Máquina e um Acionamento do Britador: eles fazem o Terminal do Britador.
5. Construa todos os blocos da forma abaixo, com o Terminal do Britador no lugar do terminal, e leve energia de baixa tensão à Entrada de Energia.

```multiblock
id: jsc:chain/crusher
caption: O Britador, montado
height: 160
```

```recipes
type: minecraft:crafting
making: jsc:machine_casing
```

```recipes
type: minecraft:crafting
making: jsc:crusher_drive
```

```recipes
type: minecraft:crafting
making: jsc:crusher_roll
```

```recipes
type: minecraft:crafting
making: jsc:power_entry
```

```recipes
type: minecraft:crafting
making: jsc:item_inlet
```

```recipes
type: minecraft:crafting
making: jsc:crusher_terminal
```

## Se algo der errado

> [!PROBLEM] A janela da máquina diz que ela não está formada.
> Falta um bloco, um está fora do lugar, ou outro está onde a forma pede o seu: compare a forma com a de um Projetor de Estruturas, a partir da frente da máquina.

> [!PROBLEM] A máquina está formada mas não faz nada.
> Nenhuma energia chega à sua Entrada de Energia, o que está nas suas entradas não faz nada que ela conheça, ou as suas saídas estão cheias.

> [!PROBLEM] Abaixo do seu estado, a máquina diz "Energia na TRASEIRA: não há porta ali. Use a porta da PARTE DE CIMA."
> Um cabo, cano ou máquina encontra a máquina numa face onde o modelo dela não desenha porta, e uma linha só encontra uma porta onde há uma desenhada. Leve a linha para a face que a mensagem diz. A mensagem some assim que a linha muda de lugar.

> [!PROBLEM] Quebrar um bloco desmontou a máquina.
> Cada bloco da forma a mantém inteira: ponha o bloco de volta e o terminal a forma de novo. Quebrar o terminal o devolve a você, ainda o terminal daquela máquina.

> [!SEE] jsc:ore_and_metal_machines, jsc:lithography_stations
