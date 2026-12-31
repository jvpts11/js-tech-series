---
section: psg_eras_climb
order: 4
icon: jsc:transition_electronics_workbench
---
# Até a Transition e a Standard

São duas eras com uma estação só. A Estação de Litografia ArF imprime os chips da Transition e também os da Standard, então a segunda subida não pede nenhuma máquina nova: basta trocar o computador que está na ponta do cabo.

## Até a Transition

1. Cultive fluoreto de cálcio no Puxador de Cristais e faça lentes com ele na Polidora Óptica.
2. Na bancada Legacy, faça o Laser de ArF. Numa crafting table, as lentes e uma Carcaça de Sala Limpa viram a Óptica de Projeção de Fluoreto de Cálcio.
3. Construa a estação ArF e leve até ela 16.000 W: dois Cabos de Cobre Isolados, ou uma linha mais forte. Ela expõe debaixo d'água, então, além do fotorresiste, precisa de água ultrapura e de argônio.
4. Ligue nela um computador Legacy com dois processadores e 32 MB livres, e grave a Máscara de Controlador (Transition).
5. O Gravador a Plasma agora pede cloro e argônio, a Câmara de Deposição pede cobre refinado, e a Linha de Encapsulamento, solda sem chumbo.
6. Imprima a Fotoferramenta (Transition). Uma placa Transition leva dois laminados.
7. Com uma Tela LCD, da Linha de Telas, faça a Bancada de Eletrônica Transition na bancada Legacy.

```recipes
type: jsc:legacy_electronics
making: jsc:lithography_arf_laser
```

```multiblock
id: jsc:chain/lithography_arf
caption: A Estação de Litografia ArF, montada
height: 160
```

```recipes
type: jsc:legacy_electronics
making: jsc:transition_electronics_workbench
```

> [!TIP] Aqui acaba a regra dos dois processadores
> Quase todo processador da Transition tem dois núcleos ou mais, então um Computador Pessoal comum dessa era já roda o Midsoft Lithography sozinho.

## Até a Standard

1. Monte um computador Transition com um processador de dois núcleos e mais de 256 MB de memória.
2. Tire o cabo do computador Legacy e passe até o novo. A mesma estação começa a oferecer também as máscaras da Standard.
3. Grave a Máscara de Controlador (Standard). Para esses wafers a estação gasta 36.000 W, e cada um leva 600 mB de fotorresiste e outro tanto de água ultrapura.
4. A Câmara de Deposição pede tungstênio e háfnio, além do cobre.
5. Imprima a Fotoferramenta (Standard). Uma placa Standard leva três laminados.
6. Faça a Bancada de Eletrônica Standard na bancada Transition, com placas de alumínio e duas lentes de fluoreto de cálcio.

```recipes
type: jsc:transition_electronics
making: jsc:standard_electronics_workbench
```

## Se algo der errado

> [!PROBLEM] O programa não mostra as máscaras da Standard.
> A estação ainda está ligada num computador Legacy. A lista só tem o que o computador consegue fazer, e as da Standard pedem um Transition ou mais novo.

> [!PROBLEM] A estação funciona, mas devagar demais.
> A linha traz menos energia do que ela gasta. Puxe mais cabos até a Entrada de Energia, ou use um mais forte.

> [!SEE] jsc:psg_climb, jsc:lithography_stations, jsc:silicon_machines
