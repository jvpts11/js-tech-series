---
section: fab
order: 41
icon: jsc:ion_implanter_analyzer_magnet
covers: [jsc:plasma_etcher_etch_chamber, jsc:ion_implanter_end_station, jsc:ion_implanter_analyzer_magnet, jsc:deposition_chamber_sputter_chamber, jsc:packaging_line_mould_press, jsc:packaging_line_wire_bonder, jsc:plasma_etcher_terminal, jsc:ion_implanter_terminal, jsc:deposition_chamber_terminal, jsc:packaging_line_terminal]
---
# A fábrica de chips

Um chip é feito numa só passada no seu wafer, cada etapa uma receita que transforma um wafer no seguinte: uma Estação de Litografia o expõe pela máscara do chip ([](jsc:lithography_stations)), e você o leva por estas máquinas para o resto.

O Gravador a Plasma grava o wafer exposto, com ácido fluorídrico até a Legacy e com um plasma de cloro e argônio depois. O Implantador de Íons o dopa com um pó de fósforo ou de boro. A Câmara de Deposição deposita a sua fiação, o que o deixa pronto, e deposita a camada magnética dos pratos e do filme de disquete, o cromo de uma máscara virgem e os eletrodos de ouro dos cristais osciladores. A Linha de Encapsulamento corta um wafer pronto nos seus dies e encapsula cada um: em cerâmica na Vintage, em epóxi com pinos depois, sobre esferas de solda a partir da Transition.

Um chip de uma era mais nova dá mais trabalho no mesmo tempo, então o Gravador a Plasma, o Implantador de Íons e a Câmara de Deposição consomem mais pelo seu wafer: o dobro do seu consumo base pelo de um chip Vintage, o triplo pelo de um Legacy, quatro vezes pelo de um Transition, seis pelo de um Standard e oito pelo de um Advanced. Um wafer de luz leva o consumo base.

```table
{"caption": "O tamanho de cada máquina, a sua etapa e o seu consumo", "heads": ["Máquina", "Tamanho", "Etapa", "Consumo base"], "rows": [[{"words": "Gravador a Plasma"}, {"words": "2 × 2 × 2"}, {"amount": 10, "unit": "s"}, {"amount": 3000, "unit": "W"}], [{"words": "Implantador de Íons"}, {"words": "3 × 2 × 2"}, {"amount": 10, "unit": "s"}, {"amount": 4000, "unit": "W"}], [{"words": "Câmara de Deposição"}, {"words": "2 × 2 × 2"}, {"amount": 10, "unit": "s"}, {"amount": 3000, "unit": "W"}], [{"words": "Linha de Encapsulamento"}, {"words": "3 × 2 × 2"}, {"amount": 20, "unit": "s"}, {"amount": 2000, "unit": "W"}]]}
```

> [!SEE] jsc:building_chain_machines, jsc:lithography_stations
