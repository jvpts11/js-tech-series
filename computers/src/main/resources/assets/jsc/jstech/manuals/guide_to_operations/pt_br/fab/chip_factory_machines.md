---
section: fab
order: 41
icon: jsc:ion_implanter_analyzer_magnet
covers: [jsc:plasma_etcher_etch_chamber, jsc:ion_implanter_end_station, jsc:ion_implanter_analyzer_magnet, jsc:deposition_chamber_sputter_chamber, jsc:packaging_line_mould_press, jsc:packaging_line_wire_bonder, jsc:plasma_etcher_terminal, jsc:ion_implanter_terminal, jsc:deposition_chamber_terminal, jsc:packaging_line_terminal]
---
# A fábrica de chips

Um chip é feito numa só passada no seu wafer, cada etapa uma receita que transforma um wafer no seguinte: uma Estação de Litografia o expõe pela máscara do chip ([](jsc:lithography_stations)), e você o leva por estas máquinas para o resto.

O Gravador a Plasma grava o wafer exposto, com ácido fluorídrico até a Legacy e com um plasma de cloro e argônio depois. O Implantador de Íons o dopa com um pó de fósforo ou de boro. A Câmara de Deposição deposita a sua fiação, o que o deixa pronto, e deposita a camada magnética dos pratos e do filme de disquete, o cromo de uma máscara virgem, os eletrodos de ouro dos cristais osciladores e as junções dos qubits de um [computador quântico](jsc:quantum_computer), alumínio evaporado num sopro de oxigênio da sua Entrada de Gás. A Linha de Encapsulamento corta um wafer pronto nos seus dies e encapsula cada um: em cerâmica na Vintage, em epóxi com pinos depois, sobre esferas de solda a partir da Transition.

Um chip de uma era mais nova dá mais trabalho no mesmo tempo, então o Gravador a Plasma, o Implantador de Íons e a Câmara de Deposição consomem mais pelo seu wafer: o dobro do seu consumo base pelo de um chip Vintage, o triplo pelo de um Legacy, quatro vezes pelo de um Transition, seis pelo de um Standard e oito pelo de um Advanced ou de um Exa. Um wafer de luz leva o consumo base.

```table
{"caption": "O tamanho de cada máquina, a sua etapa e o seu consumo", "heads": ["Máquina", "Tamanho", "Etapa", "Consumo base"], "rows": [[{"words": "Gravador a Plasma"}, {"words": "2 × 2 × 2"}, {"amount": 10, "unit": "s"}, {"amount": 3000, "unit": "W"}], [{"words": "Implantador de Íons"}, {"words": "3 × 2 × 2"}, {"amount": 10, "unit": "s"}, {"amount": 4000, "unit": "W"}], [{"words": "Câmara de Deposição"}, {"words": "2 × 2 × 2"}, {"amount": 10, "unit": "s"}, {"amount": 3000, "unit": "W"}], [{"words": "Linha de Encapsulamento"}, {"words": "3 × 2 × 2"}, {"amount": 20, "unit": "s"}, {"amount": 2000, "unit": "W"}]]}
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

Siga um chip de memória Vintage pela cadeia: um wafer de silício é exposto na Estação de Litografia Vintage, e depois gravado, dopado, ligado e encapsulado.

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

## Classes de chip

A Linha de Encapsulamento também testa os dies de um wafer pronto e os separa numa fileira de sete caixas sob a sua janela: os chips comuns e as classes A a F, como uma fábrica classifica os seus dies. Um wafer dá tantos chips comuns quanto antes, e outros tantos de cada classe que o seu chip tem, de 2 a 6 classes, então nenhum modelo custa mais wafers.

Cada modelo de uma família leva a sua própria classe do chip que o faz: o die para um processador ou uma placa de vídeo, a memória para um disco ou um módulo, o controlador para o resto. Assim o lote de um modelo maior nunca faz um menor: alimentada com os nove chips de memória de um NVMe 8T, a linha de Eletrônica Advanced chegou a fazer um 4T. Um modelo que não cabe em nenhum outro fica com o chip comum, e um chip comum serve a toda peça que só precisa do chip.

Um chip de classe diz a sua classe no nome, "Chip de Memória (Advanced, Classe A)", e na dica, e leva um pingo de tinta no canto do encapsulamento na cor da sua classe. O visualizador de receitas lista as classes à parte, e as páginas da Linha de Encapsulamento dele mostram as caixas.

Os processadores, as pilhas e as ópticas da Exa não são encapsulados aqui: os seus dies são unidos cobre com cobre na Unidora Híbrida ([](jsc:exa_machines)).

> [!SEE] jsc:building_chain_machines, jsc:lithography_stations, jsc:exa_machines
