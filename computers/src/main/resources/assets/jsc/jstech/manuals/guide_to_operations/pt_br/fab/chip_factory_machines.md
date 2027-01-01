---
section: fab
order: 41
icon: jsc:ion_implanter_analyzer_magnet
covers: [jsc:plasma_etcher_etch_chamber, jsc:ion_implanter_end_station, jsc:ion_implanter_analyzer_magnet, jsc:deposition_chamber_sputter_chamber, jsc:packaging_line_mould_press, jsc:packaging_line_wire_bonder, jsc:plasma_etcher_terminal, jsc:ion_implanter_terminal, jsc:deposition_chamber_terminal, jsc:packaging_line_terminal]
---
# A fábrica de chips

Um chip nasce em cima de um wafer, e o wafer passa uma vez só por cada máquina. Cada etapa é uma receita que transforma ele no wafer seguinte: primeiro a Estação de Litografia expõe o desenho do chip através da máscara ([](jsc:lithography_stations)), e depois ele passa por estas quatro máquinas.

1. O Gravador a Plasma grava o wafer exposto.
2. O Implantador de Íons dopa ele com um pó de fósforo ou de boro.
3. A Câmara de Deposição coloca a fiação, e o wafer fica pronto.
4. A Linha de Encapsulamento corta o wafer pronto em dies, que são os chips ainda pelados, e encapsula cada um: em cerâmica na Vintage, em epóxi com pinos na Legacy, e com esferas de solda da Transition em diante.

A Câmara de Deposição ainda faz outros serviços: a camada magnética dos pratos de disco e do filme de disquete, o cromo das máscaras virgens, os eletrodos de ouro dos osciladores e as junções dos qubits de um [computador quântico](jsc:quantum_computer), que são de alumínio evaporado com um pouco de oxigênio da Entrada de Gás.

A {{table}} mostra o que os wafers de cada era vão gastando pelo caminho.

Table: O que um wafer leva, por era

| Era | Gravador a Plasma | Câmara de Deposição | Linha de Encapsulamento |
| --- | --- | --- | --- |
| Vintage | ácido fluorídrico | alumínio | encapsulamentos cerâmicos, fio de ligação de alumínio |
| Legacy | ácido fluorídrico | alumínio | folha de cobre, fio de ligação de ouro, resina epóxi |
| Transition | cloro e argônio | cobre refinado | solda sem chumbo, resina epóxi |
| Standard | cloro e argônio | cobre, tungstênio, háfnio | solda sem chumbo, resina epóxi |
| Advanced, Exa | cloro e argônio | cobalto, rutênio | solda sem chumbo, resina epóxi |

Chip de era mais nova dá mais trabalho no mesmo tempo, então o Gravador a Plasma, o Implantador de Íons e a Câmara de Deposição gastam mais com ele: o dobro do consumo base num chip Vintage, o triplo num Legacy, quatro vezes num Transition, seis num Standard e oito num Advanced ou Exa. Já os wafers de luz, dos lasers e dos LEDs, ficam no consumo base. Oito vezes o consumo base do Implantador de Íons dá 32.000 W, mais do que um Cabo de Cobre Isolado aguenta, então leve várias linhas até as máquinas das eras mais novas, ou um cabo mais forte ([](jscore:insulated_copper_cable)).

```table
{"caption": "O tamanho de cada máquina, o tempo da etapa e o consumo", "heads": ["Máquina", "Tamanho", "Etapa", "Consumo base"], "rows": [[{"words": "Gravador a Plasma"}, {"words": "2 × 2 × 2"}, {"amount": 10, "unit": "s"}, {"amount": 3000, "unit": "W"}], [{"words": "Implantador de Íons"}, {"words": "3 × 2 × 2"}, {"amount": 10, "unit": "s"}, {"amount": 4000, "unit": "W"}], [{"words": "Câmara de Deposição"}, {"words": "2 × 2 × 2"}, {"amount": 10, "unit": "s"}, {"amount": 3000, "unit": "W"}], [{"words": "Linha de Encapsulamento"}, {"words": "3 × 2 × 2"}, {"amount": 20, "unit": "s"}, {"amount": 2000, "unit": "W"}]]}
```

```multiblock
id: jsc:chain/plasma_etcher
caption: O Gravador a Plasma, montado
height: 160
```

```multiblock
id: jsc:chain/ion_implanter
caption: O Implantador de Íons, montado
height: 160
```

```multiblock
id: jsc:chain/deposition_chamber
caption: A Câmara de Deposição, montada
height: 160
```

```multiblock
id: jsc:chain/packaging_line
caption: A Linha de Encapsulamento, montada
height: 160
```

## Um chip, passo a passo

Acompanhe um chip de memória Vintage pela cadeia inteira: o wafer de silício é exposto na Estação de Litografia Vintage, e depois gravado, dopado, ligado e encapsulado.

```recipes
type: jsc:vintage_lithography
making: jsc:exposed_wafer_memory_vintage
```

```recipes
type: jsc:plasma_etcher
making: jsc:etched_wafer_memory_vintage
```

```recipes
type: jsc:ion_implanter
making: jsc:doped_wafer_memory_vintage
```

```recipes
type: jsc:deposition_chamber
making: jsc:finished_wafer_memory_vintage
```

```recipes
type: jsc:packaging_line
making: jsc:memory_chip_vintage
```

## As classes dos chips

A Linha de Encapsulamento também testa os dies de cada wafer e separa eles nos sete slots embaixo de SAI, na tela dela: os chips comuns no primeiro e as classes A a F nos seis de baixo, como uma fábrica de verdade faz. Passe o mouse num slot vazio para ver a classe dele. Um wafer dá 8 chips comuns de memória ou de controlador, ou 4 de processador ou de placa de vídeo, e mais a mesma quantidade de cada classe que aquele chip tem. Um chip tem de 2 a 6 classes, ou nenhuma quando só um modelo usa ele.

Cada modelo de uma família usa a classe dele: o die num processador ou numa placa de vídeo, a memória num disco ou num módulo, o controlador nas outras peças. Assim, os chips que você separou para um modelo maior nunca viram um menor por engano. Um modelo que não divide o chip com outro usa o comum, que também serve para toda peça que só pede "o chip".

O chip de classe diz a classe no nome, como em "Chip de Memória (Advanced, Classe A)", e na dica, e tem um pinguinho de tinta no canto com a cor da classe. O visualizador de receitas lista as classes separadas, e as páginas da Linha de Encapsulamento mostram em que slot cada uma cai.

Os processadores da Exa têm uma etapa a mais. Os dies deles saem da Linha de Encapsulamento como todos os outros, só que depois a Unidora Híbrida junta eles, cobre com cobre, num processador, enquanto os das eras anteriores são montados na bancada ([](jsc:exa_machines)).

## Se algo der errado

> [!PROBLEM] A Linha de Encapsulamento parou com um wafer pronto dentro.
> Uma caixinha encheu, e ela só encapsula um wafer quando cabe tudo que sai dele. Tire os chips de todas as caixinhas, inclusive das classes que você não usa: um baú ou a rede guardam eles.

> [!PROBLEM] Uma receita não aceita o meu chip.
> Ela pede uma classe dele, ou o chip de outra era ou de outra microarquitetura. O nome do chip diz as três coisas.

> [!SEE] jsc:building_chain_machines, jsc:lithography_stations, jsc:exa_machines
