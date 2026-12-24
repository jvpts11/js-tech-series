---
section: psg_chain_machines
order: 2
icon: jsc:chemical_reactor_vessel
---
# Metais e química

Com o Britador funcionando, monte as máquinas abaixo, mais ou menos nesta ordem, porque cada uma usa o que as de cima fazem. A página de cada uma na Referência Técnica mostra o formato e as receitas dela, e um Projetor de Estruturas mostra o formato no seu próprio mundo ([](jscore:structure_projector)).

A {{table}} mostra as máquinas de metais e de química.

Table: As máquinas de metais e de química

| Máquina | O que ela faz para você |
| --- | --- |
| Moedor | pó a partir de lingotes, polpa de madeira a partir de troncos |
| Laminador | placas, chapas e folhas de metal |
| Trefiladora | barras e fios, inclusive o fio de ligação dos chips |
| Forno de Coque | coque e alcatrão de hulha a partir de carvão; não gasta energia |
| Forno de Indução | aço a partir de ferro e coque, aço inoxidável, solda; os lingotes de tântalo, cromo e tungstênio; mercúrio; silício a partir de areia e coque; carbeto de cálcio |
| Célula Eletrolítica | hidrogênio e oxigênio a partir de água; cloro e soda cáustica a partir de sal; alumínio a partir de alumina |
| Reator Químico | sal a partir de água; os ácidos (clorídrico, sulfúrico, fluorídrico); cloreto férrico; fenol, metanol e resina fenólica; acetileno e PVC; fotorresiste; alumina; quartzo cultivado; fósforo |
| Bobinadeira | indutores, transformadores, cabeçotes magnéticos, bobinas de cobre |
| Forno Cerâmico | ferrite, capacitores cerâmicos e de tântalo, encapsulamentos de chip |
| Prensa de Laminados | a placa coberta de cobre, feita de papel, resina fenólica e folha de cobre |
| Gravador de Placas | a placa gravada, feita com a fotoferramenta dela, em cloreto férrico |

Os gases correm em Canos de Gás de Ferro e os líquidos em Canos de Cobre, os dois do J's Core. As entradas de cada máquina dizem o que elas aceitam.

> [!DEFINE] Fotoferramenta
> O filme com o desenho das trilhas de uma placa, usado para gravar elas. A da era Vintage é feita na sua bancada com um Filme Virgem, que leva PVC e pó de prata.

```multiblock
id: jsc:chain/induction_furnace
caption: O Forno de Indução, montado
height: 160
```

## Se algo der errado

> [!PROBLEM] A receita pede uma coisa que nenhuma máquina minha faz.
> Ela sai de um passo anterior. A página do item, ou as receitas dele no JEI ou no EMI, mostram qual máquina faz.

> [!PROBLEM] A máquina parou no meio do trabalho.
> Falta energia, ou uma saída está cheia: esvazie a saída, ou leve mais energia. O Forno de Indução, por exemplo, gasta 4.000 W ([](jsc:psg_power)).

> [!SEE] jsc:ore_and_metal_machines, jsc:chemistry_machines, jsc:board_machines
