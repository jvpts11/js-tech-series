---
section: psg_eras_climb
order: 5
icon: jsc:exa_electronics_workbench
---
# Até a Advanced e a Exa

As duas últimas subidas desenham com ultravioleta extremo. Nenhuma lente deixa essa luz passar, então essas estações usam espelhos, e fazem a própria luz derretendo estanho. Acabaram o gás e a água: agora elas só pedem pepitas de estanho e fotorresiste.

## Até a Advanced

1. Na bancada Standard, faça a Fonte de EUV com placas de molibdênio, um lingote de estanho, dois transformadores, uma Carcaça de Sala Limpa e uma placa gravada.
2. Numa crafting table, faça a Óptica de Projeção de Espelhos com placas de molibdênio e wafers de silício.
3. Construa a estação Advanced e leve até ela 80.000 W, o que dá oito Cabos de Cobre Isolados.
4. Ligue nela um computador Standard com 2.048 MB de memória livres, e grave a Máscara de Controlador (Advanced).
5. Cada wafer leva 800 mB de fotorresiste e 2 pepitas de estanho. A Câmara de Deposição pede cobalto e rutênio.
6. Imprima a Fotoferramenta (Advanced). Uma placa Advanced leva quatro laminados.
7. Faça LEDs, que têm a máscara deles na lista Luz da Standard, e com eles um Painel Autoiluminado na Linha de Telas.
8. Na bancada Standard, faça a Bancada de Eletrônica Advanced.

```recipes
type: jsc:standard_electronics
making: jsc:lithography_euv_source
```

```multiblock
id: jsc:chain/lithography_advanced
caption: A Estação de Litografia Advanced, montada
height: 160
```

```recipes
type: jsc:standard_electronics
making: jsc:advanced_electronics_workbench
```

## Até a Exa

1. Numa crafting table, faça a Óptica High-NA com placas de molibdênio, wafers de silício e rutênio. A luz é a mesma Fonte de EUV.
2. Construa a estação Exa e leve até ela 120.000 W.
3. Ligue nela um computador Advanced com 16.384 MB livres, e grave a Máscara de Controlador (Exa).
4. Faça titânio a partir da ilmenita, o minério dele, nos quatro passos que a página dos metais explica, e lamine em placas ([](jsc:ore_and_metal_machines)).
5. Imprima a Fotoferramenta (Exa) e grave a placa, de novo com quatro laminados.
6. Na bancada Advanced, faça a Bancada de Eletrônica Exa.

```recipes
type: jsc:advanced_electronics
making: jsc:exa_electronics_workbench
```

Duas coisas da Exa vêm de máquinas que nenhuma outra era tem. A Unidora Híbrida faz os processadores, juntando as pastilhas cobre com cobre, e a Torre de Estiramento de Fibra faz a fibra oca dos cabos ([](jsc:exa_machines)).

## Chegando no topo

Não existe era depois da Exa, então daqui para a frente você cresce para os lados. Um supercomputador, um rack de IA e um computador quântico pedem mais daquilo que você já sabe fazer. E se as suas máquinas ainda não estão numa rede, a hora é agora: o autocrafting dela toca a cadeia enquanto você faz outra coisa ([](jsc:first_network)).

## Se algo der errado

> [!PROBLEM] A estação não começa, mesmo com fotorresiste, máscara e wafer.
> Falta estanho: são 2 pepitas para cada wafer, na Entrada de Itens.

> [!PROBLEM] O computador é novo o bastante, e o programa recusa assim mesmo.
> A exposição reserva memória enquanto trabalha: 2.048 MB na Advanced e 16.384 MB na Exa. Feche programas ou coloque mais memória no computador.

> [!SEE] jsc:psg_climb, jsc:exa_machines, jsc:lithography_stations
