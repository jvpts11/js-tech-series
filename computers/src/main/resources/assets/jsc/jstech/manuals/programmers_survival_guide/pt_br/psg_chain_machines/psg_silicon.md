---
section: psg_chain_machines
order: 3
icon: jsc:memory_chip_vintage
---
# Silício e chips

Um chip é um wafer de silício com o seu circuito impresso camada por camada, cortado e encapsulado. Primeiro você cresce o silício, depois grava as máscaras pelas quais ele é impresso, e então imprime o chip.

## O silício

1. O Forno de Indução faz silício metalúrgico a partir de areia e coque.
2. O Reator Siemens o transforma em barras de polissilício, com cloreto de hidrogênio e hidrogênio.
3. O Puxador de Cristais cresce um lingote cilíndrico a partir das barras e de um dopante: pó de fósforo ou de boro.
4. A Serra de Wafers corta o lingote em wafers.

## As máscaras

Cada chip é impresso pela sua máscara. A Polidora Óptica faz uma placa de máscara de quartzo cultivado, e a Câmara de Deposição deposita cromo nela: uma Máscara Virgem. Ponha a máscara virgem no slot de máscara da Estação de Litografia Vintage, abra a sua aba Máscaras, escolha o chip e aperte Gravar: a estação grava a máscara por fotorredução a partir dos desenhos que guarda. Na Vintage não é preciso computador para isso.

## O chip

1. A Estação de Litografia Vintage expõe cada camada do wafer pela sua máscara, com fotorresiste. O tubo de arco da sua lâmpada de mercúrio é feito na Linha de Telas, de quartzo e tungstênio.
2. O Gravador a Plasma a grava, com ácido fluorídrico.
3. O Implantador de Íons a dopa.
4. A Câmara de Deposição deposita o seu alumínio.
5. A Linha de Encapsulamento corta o wafer pronto em pastilhas e encapsula cada uma em cerâmica.

Um wafer dá chips de várias classes, como os chips de verdade são separados por quão rápido funcionam: cada peça pede a sua classe, e os chips comuns vão para as placas.

```multiblock
id: jsc:chain/lithography_vintage
caption: A Estação de Litografia Vintage, montada
height: 160
```

> [!SEE] jsc:silicon_machines, jsc:lithography_stations, jsc:chip_factory_machines
