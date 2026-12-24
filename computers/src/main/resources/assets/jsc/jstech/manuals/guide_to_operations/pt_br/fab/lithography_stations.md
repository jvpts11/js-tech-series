---
section: fab
order: 42
icon: jsc:lithography_wafer_stage
covers: [jsc:lithography_wafer_stage, jsc:lithography_glass_optics, jsc:lithography_mercury_lamp, jsc:lithography_krf_laser, jsc:lithography_arf_laser, jsc:lithography_fluoride_optics, jsc:lithography_euv_source, jsc:lithography_mirror_optics, jsc:lithography_high_na_optics, jsc:lithography_vintage_terminal, jsc:lithography_legacy_terminal, jsc:lithography_arf_terminal, jsc:lithography_advanced_terminal, jsc:lithography_exa_terminal]
---
# As Estações de Litografia

A Estação de Litografia imprime o desenho de um chip no wafer usando luz, que passa por uma máscara com o desenho. Isso se chama expor o wafer, e é o primeiro passo de todo chip. O resto fica com as máquinas da fábrica de chips ([](jsc:chip_factory_machines)).

Cada era tem a sua estação. O corpo é o mesmo, o que muda é a luz:

- A da Vintage usa uma lâmpada de mercúrio.
- A da Legacy usa um laser de fluoreto de criptônio.
- A Estação de Litografia ArF usa um laser de fluoreto de argônio e expõe o wafer debaixo d'água. Ela serve para as receitas da Transition e também para as da Standard.
- A da Advanced usa uma fonte de ultravioleta extremo, com espelhos no lugar das lentes.
- A da Exa usa a mesma fonte com uma óptica de grande abertura numérica, que desenha linhas mais finas.

A luz de cada estação é feita na bancada da era anterior: o laser de fluoreto de criptônio na bancada Vintage, o de fluoreto de argônio na Legacy, e a fonte de ultravioleta extremo na Standard. Tem que ser assim porque a bancada de uma era pede chips que só a estação daquela era faz. É desse jeito que você passa de uma era para a outra.

## Expondo um wafer

Para expor um wafer, você deve:

1. Construir a estação ([](jsc:building_chain_machines)).
2. Da Legacy em diante, passar um [cabo periférico](jsc:peripheral_cables) da Porta Periférica dela até um computador, e ligar o computador. A estação Vintage não precisa de nenhum.
3. Colocar no slot de máscara a máscara do chip que você quer. Você grava ela uma vez só, numa Máscara Virgem, e ela nunca se gasta ([](jsc:mask_writing)).
4. Levar os líquidos e o gás daquela era até as entradas, e os wafers até a Entrada de Itens ([](jsc:silicon_machines)).
5. Esperar 20 segundos. Sai um wafer exposto, com o nome do chip, pronto para o Gravador a Plasma.

A {{table}} mostra o que cada wafer gasta.

Table: O que expor um wafer gasta

| Receitas da | Fotorresiste | E mais |
| --- | --- | --- |
| Vintage | 200 mB | nada |
| Legacy | 300 mB | 30 mB de criptônio |
| Transition | 400 mB | 400 mB de água ultrapura, 40 mB de argônio |
| Standard | 600 mB | 600 mB de água ultrapura, 60 mB de argônio |
| Advanced | 800 mB | 2 pepitas de estanho, que viram o plasma da luz |
| Exa | 800 mB | 2 pepitas de estanho, que viram o plasma da luz |

O fotorresiste e a água ultrapura vêm do Reator Químico, e o criptônio e o argônio vêm da Unidade de Separação de Ar ([](jsc:chemistry_machines)).

## O computador que comanda a estação

Da Legacy em diante, a estação só trabalha com um computador ligado nela, funcionando, da era anterior à da receita ou de uma mais nova. Ele roda a exposição num processo chamado litho e reserva memória para isso, o que você vê na lista de processos dele ([](jsc:process_lists)). E se o computador for duas eras mais novo do que o pedido, a exposição leva metade do tempo.

```table
{"caption": "O que as receitas de cada era pedem", "heads": ["Receitas da", "Computador", "Memória", "Consumo"], "rows": [[{"words": "Vintage"}, {"words": "nenhum"}, {"words": "nenhuma"}, {"amount": 4000, "unit": "W"}], [{"words": "Legacy"}, {"words": "Vintage ou mais novo"}, {"amount": 2, "unit": "MB"}, {"amount": 9000, "unit": "W"}], [{"words": "Transition"}, {"words": "Legacy ou mais novo"}, {"amount": 32, "unit": "MB"}, {"amount": 16000, "unit": "W"}], [{"words": "Standard"}, {"words": "Transition ou mais novo"}, {"amount": 256, "unit": "MB"}, {"amount": 36000, "unit": "W"}], [{"words": "Advanced"}, {"words": "Standard ou mais novo"}, {"amount": 2048, "unit": "MB"}, {"amount": 80000, "unit": "W"}], [{"words": "Exa"}, {"words": "Advanced ou mais novo"}, {"amount": 16384, "unit": "MB"}, {"amount": 120000, "unit": "W"}]]}
```

```multiblock
id: jsc:chain/lithography_vintage
caption: A Estação de Litografia Vintage, montada
height: 160
```

```recipes
type: jsc:vintage_lithography
making: jsc:exposed_wafer_memory_vintage
```

```multiblock
id: jsc:chain/lithography_legacy
caption: A Estação de Litografia Legacy, montada
height: 160
```

```recipes
type: jsc:legacy_lithography
making: jsc:exposed_wafer_memory_legacy
```

```multiblock
id: jsc:chain/lithography_arf
caption: A Estação de Litografia ArF, montada
height: 160
```

```recipes
type: jsc:transition_lithography
making: jsc:exposed_wafer_memory_transition
```

```recipes
type: jsc:standard_lithography
making: jsc:exposed_wafer_memory_standard
```

```multiblock
id: jsc:chain/lithography_advanced
caption: A Estação de Litografia Advanced, montada
height: 160
```

```recipes
type: jsc:advanced_lithography
making: jsc:exposed_wafer_memory_advanced
```

```multiblock
id: jsc:chain/lithography_exa
caption: A Estação de Litografia Exa, montada
height: 160
```

```recipes
type: jsc:exa_lithography
making: jsc:exposed_wafer_memory_exa
```

```table
{"caption": "O tamanho de cada estação e o tempo da etapa", "heads": ["Estação", "Tamanho", "Etapa"], "rows": [[{"words": "Estação de Litografia Vintage"}, {"words": "3 × 3 × 2"}, {"amount": 20, "unit": "s"}], [{"words": "Estação de Litografia Legacy"}, {"words": "3 × 3 × 2"}, {"amount": 20, "unit": "s"}], [{"words": "Estação de Litografia ArF"}, {"words": "3 × 3 × 2"}, {"amount": 20, "unit": "s"}], [{"words": "Estação de Litografia Advanced"}, {"words": "3 × 3 × 2"}, {"amount": 20, "unit": "s"}], [{"words": "Estação de Litografia Exa"}, {"words": "3 × 3 × 2"}, {"amount": 20, "unit": "s"}]]}
```

## Se algo der errado

> [!PROBLEM] A estação está formada, mas não expõe nada.
> O computador dela está desligado, é de uma era mais antiga do que a receita pede, não está ligado na Porta Periférica, ou não tem a memória que a exposição reserva. Se o computador está certo, olhe o que tem na estação: a máscara, o wafer, o fotorresiste e o resto da tabela lá de cima.

> [!PROBLEM] A estação expõe muito devagar.
> Ela gasta mais do que a linha traz. Uma exposição Exa consome 120.000 W, doze vezes o que um Cabo de Cobre Isolado aguenta. Leve mais linhas até ela, ou use um cabo mais forte de outro mod.

> [!SEE] jsc:building_chain_machines, jsc:chip_factory_machines
