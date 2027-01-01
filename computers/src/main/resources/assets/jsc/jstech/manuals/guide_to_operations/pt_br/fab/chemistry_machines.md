---
section: fab
order: 39
icon: jsc:chemical_reactor_vessel
covers: [jsc:coke_oven_oven_chamber, jsc:coke_oven_oven_door, jsc:coke_oven_standpipe, jsc:chemical_reactor_vessel, jsc:chemical_reactor_agitator, jsc:air_separation_unit_compressor, jsc:air_separation_unit_vaporizer, jsc:air_separation_unit_adsorber, jsc:air_separation_unit_column, jsc:air_separation_unit_terminal, jsc:chemical_reactor_terminal, jsc:coke_oven_terminal]
---
# Química e gases

Todo ácido, plástico, resina e gás que a cadeia usa sai de três máquinas: o Forno de Coque, o Reator Químico e a Unidade de Separação de Ar. Você leva até as entradas delas os líquidos e gases de que precisam, e os canos levam o que elas fazem para a próxima máquina ([](jscore:basic_pipes)).

O Forno de Coque assa carvão e dá coque e alcatrão de hulha. Ele não gasta energia nenhuma, mas só aceita carvão mineral: carvão vegetal não serve.

O Reator Químico faz a química da cadeia inteira, e quase tudo que sai dele vai para alguma máquina depois. As entradas de líquido, as de gás e as saídas de líquido vêm em pares, A e B, cada uma com a letra pintada. Cada uma enche ou esvazia o tanque da mesma letra na tela da máquina, então dá para ver o que cada cano trouxe. Quando uma etapa faz dois líquidos, o primeiro sai pela A, que é a de baixo, e o segundo pela B, logo acima. Se a etapa faz um líquido só, ele sai pela A.

A Unidade de Separação de Ar tira do ar nitrogênio, oxigênio, argônio, criptônio e hélio, cada um pela saída dele, que tem a fórmula do gás escrita. Ela só precisa de energia, mais nada. Cada etapa dá 780 mB de nitrogênio, 210 mB de oxigênio, 9 mB de argônio e só 1 mB de criptônio e 1 mB de hélio. É nela também que você enche o Dewar de Nitrogênio, usado para resfriar um processador com overclock ([](jsc:overclocking)).

```table
{"caption": "O tamanho de cada máquina, o tempo da etapa e o consumo", "heads": ["Máquina", "Tamanho", "Etapa", "Consumo"], "rows": [[{"words": "Forno de Coque"}, {"words": "3 × 3 × 3"}, {"amount": 30, "unit": "s"}, {"amount": 0, "unit": "W"}], [{"words": "Reator Químico"}, {"words": "4 × 3 × 2"}, {"amount": 10, "unit": "s"}, {"amount": 2000, "unit": "W"}], [{"words": "Unidade de Separação de Ar"}, {"words": "3 × 3 × 5"}, {"amount": 10, "unit": "s"}, {"amount": 3000, "unit": "W"}]]}
```

```multiblock
id: jsc:chain/coke_oven
caption: O Forno de Coque, montado
height: 160
```

```recipes
type: jsc:coke_oven
```

```multiblock
id: jsc:chain/chemical_reactor
caption: O Reator Químico, montado
height: 160
```

```recipes
type: jsc:chemical_reactor
making: jscore:alumina_dust
```

```multiblock
id: jsc:chain/air_separation_unit
caption: A Unidade de Separação de Ar, montada
height: 180
```

## O que o reator faz

A {{table}} lista o que o Reator Químico faz, com o quê, e para onde vai. As quantidades você vê no visualizador de receitas.

Table: O que o Reator Químico faz

| Ele faz | Com | Isso vai em |
| --- | --- | --- |
| Sal, e boro 1 vez em cada 16 | água, 4.000 mB, em 60 segundos | soda cáustica; o boro dopa o silício |
| Alumina | alumínio britado, soda cáustica | alumínio, cerâmica |
| Cloreto de hidrogênio | hidrogênio, cloro | polissilício, PVC, cloreto férrico |
| Cloreto férrico | pó de ferro, cloreto de hidrogênio | o Gravador de Placas |
| Ácido sulfúrico | pó de enxofre, água, oxigênio | ácido fluorídrico, água ultrapura |
| Ácido fluorídrico | pó de fluorita, ácido sulfúrico | o Gravador a Plasma, até a Legacy |
| Fenol | alcatrão de hulha | as resinas, o policarbonato, o cristal líquido |
| Metanol | coque, água | resina fenólica, fotorresiste |
| Resina fenólica | fenol, metanol | as placas da Vintage, fotorresiste |
| Resina epóxi | fenol, soda cáustica, cloro | as placas das outras eras, o encapsulamento dos chips |
| Policarbonato | fenol, coque, cloro | discos virgens, peças moldadas |
| Acetileno | carbeto de cálcio, água | PVC |
| PVC | acetileno, cloreto de hidrogênio | peças moldadas, capas de cabo, filmes |
| Fotorresiste | resina fenólica, metanol | as Estações de Litografia |
| Água ultrapura | água, ácido sulfúrico | a Estação de Litografia ArF |
| Quartzo cultivado | areia, soda cáustica, água, em 60 segundos | placas de máscara, osciladores |
| Fósforo | farinha de osso, coque, areia | dopar o silício |
| Sulfeto de zinco | pó de zinco, pó de enxofre | telas de tubo |
| Cristal líquido | fenol, pó de fluorita | telas planas |
| Pasta térmica | pó de prata, pó de zinco | coolers |
| Hidróxido de lítio, eletrólito de bateria | lítio britado, ácidos, fósforo | baterias |
| Tetracloreto de titânio, esponja de titânio | ilmenita britada, coque, cloro; magnésio, argônio | titânio ([](jsc:ore_and_metal_machines)) |
| Óleo de Imersão, Fluido de Imersão Bifásico | acetileno e hidrogênio; ácido fluorídrico e metanol | o Tanque de Imersão ([](jsc:immersion_tank)) |

A soda cáustica e o cloro não estão na tabela porque quem faz os dois, de uma vez só, é a Célula Eletrolítica, com sal e água ([](jsc:ore_and_metal_machines)).

## Se algo der errado

> [!PROBLEM] A Unidade de Separação de Ar para depois de um tempo.
> O tanque de nitrogênio, o de oxigênio ou o de argônio encheu, e ela espera até ter espaço nos três. Leve cada um por cano até algo que use, ou até um Respiro de Gás, que solta o gás no ar ([](jscore:gas_vent)). Já o criptônio e o hélio nunca param a máquina.

> [!PROBLEM] O Reator Químico tem os dois líquidos e não faz nada.
> Um deles pode não ser o que a receita pede, ou está faltando um gás. Se você colocou um líquido por engano, tire com um balde vazio na mesma entrada.

> [!PROBLEM] O Reator Químico ou a Unidade de Separação de Ar se desfez depois de uma atualização.
> Os dois ganharam uma fileira de blocos, porque faltava uma saída em cada um. Monte o formato acima em volta do mesmo terminal: o que estava nos slots e nos tanques continua lá. No reator, mude a Saída de Líquido antiga para onde o desenho mostra e ponha uma Carcaça Revestida no lugar dela.

> [!PROBLEM] O Forno de Coque tem carvão, mas parou.
> O tanque de alcatrão encheu: cada coque dá 250 mB dele. Leve o alcatrão por cano até um tanque, ou até o Reator Químico, que faz fenol com ele.

> [!SEE] jsc:building_chain_machines, jsc:silicon_machines
