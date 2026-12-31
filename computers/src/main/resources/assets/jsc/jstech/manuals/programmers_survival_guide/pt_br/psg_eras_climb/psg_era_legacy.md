---
section: psg_eras_climb
order: 3
icon: jsc:legacy_personal_computer
---
# Até a Legacy

Esta é a subida mais comprida, porque nela tudo é novidade: o primeiro computador que comanda uma máquina, o primeiro gás, o primeiro filme impresso. As outras repetem o mesmo caminho com outros materiais.

## O que ter antes de começar

- A cadeia da Vintage inteira de pé, até a Linha de Encapsulamento ([](jsc:psg_silicon)).
- Um Computador Workstation Vintage com dois processadores, um sistema e o Midsoft Lithography nele ([](jsc:psg_litho)).
- Uma impressora ligada nele, como a Epsilon FX-80 ([](jsc:printers)).
- Uma Unidade de Separação de Ar, para o criptônio, e um Reator Químico, para a resina epóxi ([](jsc:chemistry_machines)).

## Passo a passo

1. Na bancada Vintage, faça o Laser de KrF com uma Carcaça de Sala Limpa, dois transformadores, duas lentes de vidro e uma placa gravada.
2. Com ele e um Terminal de Máquina, faça o terminal da Estação de Litografia Legacy e construa a estação. Leve até ela 9.000 W, fotorresiste e criptônio.
3. Passe um cabo periférico da Porta Periférica dela até o Workstation.
4. Coloque uma Máscara Virgem na estação e grave a Máscara de Controlador (Legacy).
5. Coloque Filme Virgem na impressora e imprima a Fotoferramenta (Legacy).
6. Exponha um wafer e depois grave, dope e coloque o metal nele, como você fez na Vintage. A Linha de Encapsulamento agora pede folha de cobre, fio de ligação de ouro e resina epóxi.
7. Faça fibra de vidro na Polidora Óptica, prense com resina epóxi e folha de cobre para ter o Laminado FR-4, e grave a placa com a fotoferramenta.
8. Na bancada Vintage, faça a Bancada de Eletrônica Legacy.

```recipes
type: jsc:vintage_electronics
making: jsc:lithography_krf_laser
```

```multiblock
id: jsc:chain/lithography_legacy
caption: A Estação de Litografia Legacy, montada
height: 160
```

```recipes
type: jsc:vintage_electronics
making: jsc:legacy_electronics_workbench
```

## O primeiro computador Legacy

Grave a Máscara de Memória e a do processador que você escolheu, e corte os moldes do soquete, dos slots e da moldura do gabinete. Depois é fazer as peças na bancada nova, do mesmo jeito que você fez as da Vintage ([](jsc:psg_parts)).

Uma dica: faça um Workstation, com dois processadores e pelo menos 64 MB de memória. A próxima estação pede um computador Legacy, reserva 32 MB enquanto expõe, e o Midsoft Lithography continua querendo os dois núcleos dele. Com um Computador Pessoal comum, você teria que montar outra máquina só para a próxima subida.

## Se algo der errado

> [!PROBLEM] A estação está com máscara e wafer, e continua esperando.
> Falta criptônio ou fotorresiste. Cada wafer Legacy leva 300 mB de fotorresiste e 30 mB de criptônio. E a Unidade de Separação de Ar solta o criptônio bem devagar, então ligue ela cedo.

> [!PROBLEM] O Gravador de Placas está com o laminado e não faz nada.
> Ele quer a Fotoferramenta (Legacy) no segundo slot. A da Vintage só grava placa Vintage.

> [!SEE] jsc:psg_climb, jsc:psg_litho, jsc:lithography_stations
