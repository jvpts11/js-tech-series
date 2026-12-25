---
section: fab
order: 42
icon: jsc:mask_blank
covers: [jsc:mask_blank]
---
# Gravando uma máscara

A máscara é o desenho de um chip, feito de cromo numa placa de quartzo, e é através dela que a Estação de Litografia expõe os wafers. Ela nunca se gasta: você grava uma vez só e ela serve para todos os wafers daquele chip. Toda máscara começa como uma Máscara Virgem, que é uma placa de máscara, da Polidora Óptica, com uma pepita de cromo que a Câmara de Deposição coloca em cima.

## Uma máscara Vintage, na própria estação

Como não existe era antes da Vintage, a estação dela grava as máscaras sozinha, sem computador nenhum:

1. Coloque uma Máscara Virgem no slot de máscara.
2. Abra a aba Máscaras, que é a sexta.
3. Escolha o tipo com as setas, e o chip na lista.
4. Aperte Gravar. A estação grava a máscara por fotorredução, a partir dos desenhos que ela já tem, em 20 segundos, e a máscara fica no lugar da virgem.

Tem outro jeito: colocar na estação uma Máscara Virgem e o Layout do chip, que se gasta. O Layout é o desenho do chip impresso num Filme Virgem pela impressora de um computador ([](jsc:film_printing)). Esse jeito é uma receita como qualquer outra, então o autocrafting da rede consegue fazer para você.

## Uma máscara das outras eras, pelo computador

Da Legacy em diante, quem grava a máscara é o computador ligado na estação, com o Midsoft Lithography.

> [!DEFINE] Midsoft Lithography
> O programa do computador ligado numa Estação de Litografia da Legacy em diante. Ele mostra a estação e grava as máscaras dela. Num prompt, como o do MC-DOS ou o do MC-NET, ele ocupa a tela inteira; numa área de trabalho, é uma janela.

Ele é um programa da era Vintage, então vem em disquete. Procure nas construções abandonadas dessa era, principalmente nos escritórios da Midsoft, ou compre de um Programador ([](jsc:abandoned_buildings), [](jsc:computer_villagers)). Ele roda em qualquer sistema e ocupa 2 MB de disco.

Ele pede dois núcleos de processador. Um processador da Vintage ou da Legacy só tem um, então nessas eras o computador da estação precisa ser um Computador Workstation com dois processadores ([](jsc:workstation_computers)).

1. Instale o Midsoft Lithography no computador ligado na estação ([](jsc:programs)).
2. Coloque uma Máscara Virgem no slot de máscara da estação.
3. Abra o programa: digite litho no prompt, ou abra Litografia na área de trabalho.
4. Escolha o tipo de chip e depois a máscara: na tela de texto, com as setas e [[Tab]]; na janela, com as abas e a lista. Se tiver mais de uma máquina ligada, a tecla [[S]] na tela de texto, ou o menu Estação na janela, passa para a próxima.
5. Aperte [[W]] na tela de texto, ou Gravar Máscara na janela.

A estação leva o tempo de uma exposição para gravar a máscara, 20 segundos, e metade disso se o computador for duas eras mais novo do que o que ela pede. Enquanto grava, o computador reserva a mesma memória que reservaria para expor. No fim, a máscara fica no lugar da virgem, e a estação já pode expor através dela.

A estação não grava máscara enquanto está expondo um wafer, então troque a máscara quando o wafer sair. E ela só grava as máscaras das eras dela que o seu computador consegue fazer, porque os chips de uma era são feitos com computadores da era anterior. A estação ArF, por exemplo, grava as máscaras da Transition com um computador Legacy, e só oferece também as da Standard com um computador Transition ou mais novo.

```table
{"caption": "As listas do programa", "heads": ["Lista", "As máscaras dela"], "rows": [[{"words": "Processadores"}, {"words": "uma máscara de processador para cada microarquitetura da era, e na Exa o chip de qubits do computador quântico"}], [{"words": "Gráficos"}, {"words": "uma máscara gráfica para cada microarquitetura da era"}], [{"words": "Memória"}, {"words": "o chip de memória e o chip controlador da era"}], [{"words": "Portáteis"}, {"words": "as famílias de portáteis da era, da Legacy à Advanced"}], [{"words": "Hashing"}, {"words": "o chip de hashing da Blockwright, da Standard à Exa"}], [{"words": "Luz"}, {"words": "a máscara dos diodos laser, da Legacy à Standard, e a dos LEDs, na Standard"}]]}
```

A janela tem mais uma aba, a Modelos: nela, uma estação Exa grava um modelo de IA treinado nas máscaras de um chip Tallas ([](jsc:tallas_hx1)).

```command
id: jsc:command/mc_net/litho
```

A Máscara Virgem é feita na Câmara de Deposição com uma placa de máscara e uma pepita de cromo, e a placa de máscara sai da Polidora Óptica:

```recipes
type: jsc:deposition_chamber
making: jsc:mask_blank
```

```recipes
type: jsc:optical_polisher
making: jsc:mask_plate
```

## Se algo der errado

> [!PROBLEM] O programa diz que nenhuma Estação de Litografia está ligada a este computador.
> Passe um cabo periférico da Porta Periférica de uma estação Legacy ou mais nova até o computador. A estação Vintage não aparece aqui porque não precisa dele: ela grava as máscaras na própria aba Máscaras.

> [!PROBLEM] A telinha da aba Máscaras diz Recusado.
> A estação está sem Máscara Virgem, está expondo um wafer ou já está gravando uma máscara. Deixe o mouse em cima de Gravar para ler qual é o caso.

> [!PROBLEM] Ele manda pôr uma Máscara Virgem na estação.
> A estação não tem onde gravar. Coloque uma Máscara Virgem nela e grave de novo.

> [!PROBLEM] Ele diz que a estação está expondo.
> A estação está usando a máscara que tem para expor um wafer. Espere o wafer sair, tire a máscara, coloque uma virgem e grave a nova.

> [!PROBLEM] A máscara que eu quero não está na lista.
> A estação só grava as máscaras das eras dela, e só as que este computador consegue fazer. Na estação ArF, as da Standard aparecem com um computador Transition ou mais novo.

> [!SEE] jsc:lithography_stations, jsc:chip_factory_machines
