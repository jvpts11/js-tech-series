---
section: psg_chain_machines
order: 2
icon: jsc:chemical_reactor_vessel
---
# Metais e química

Com o Britador funcionando, construa estas, mais ou menos nesta ordem. A página de cada uma no Technical Reference mostra a sua forma e as suas receitas.

A {{table}} mostra as máquinas de metais e de química.

Table: As máquinas de metais e de química

| Máquina | O que ela dá |
| --- | --- |
| Moedor | pós de lingotes, polpa de madeira de toras |
| Laminador | placas, chapas e folhas |
| Trefiladora | barras e fios, fio de ligação |
| Forno de Coque | coque e alcatrão de hulha a partir de carvão; não precisa de energia |
| Forno de Indução | aço a partir de ferro e coque, aço inoxidável, solda; os lingotes de tântalo, cromo e tungstênio; mercúrio; silício a partir de areia e coque; carbeto de cálcio |
| Célula Eletrolítica | hidrogênio e oxigênio a partir de água; cloro e soda cáustica a partir de sal; alumínio a partir de alumina |
| Reator Químico | sal a partir de água; os ácidos (clorídrico, sulfúrico, fluorídrico); cloreto férrico; fenol, metanol e resina fenólica; acetileno e PVC; fotorresiste; alumina; quartzo cultivado; fósforo |
| Bobinadeira | indutores, transformadores, cabeças magnéticas, bobinas de cobre |
| Forno Cerâmico | ferrite, capacitores cerâmicos e de tântalo, encapsulamentos de chip |
| Prensa de Laminados | a placa revestida de cobre, de papel, resina fenólica e folha de cobre |
| Gravador de Placas | a placa gravada, pela sua fotoferramenta, em cloreto férrico |

Os gases vão em Canos de Gás de Ferro e os líquidos em Canos de Cobre, ambos do J's Core; as entradas de cada máquina dizem o que elas recebem.

> [!DEFINE] Fotoferramenta
> O filme pelo qual as trilhas de uma placa são gravadas. A da Vintage é feita na sua bancada a partir de um Filme Virgem, que é PVC e pó de prata.

```multiblock
id: jsc:chain/induction_furnace
caption: O Forno de Indução, montado
height: 160
```

## Se algo der errado

> [!PROBLEM] Uma receita pede algo que nenhuma máquina minha faz.
> Isso vem de um passo anterior. A página do item, ou as suas receitas no JEI ou no EMI, mostram a máquina que o faz.

> [!SEE] jsc:ore_and_metal_machines, jsc:chemistry_machines, jsc:board_machines
