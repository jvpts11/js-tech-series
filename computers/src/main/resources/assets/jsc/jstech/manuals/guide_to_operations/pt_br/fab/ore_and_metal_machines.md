---
section: fab
order: 38
icon: jsc:crusher_roll
covers: [jsc:crusher_drive, jsc:crusher_roll, jsc:grinder_drum, jsc:grinder_drive, jsc:induction_furnace_coil, jsc:induction_furnace_capacitor_bank, jsc:electrolytic_cell_cell_stack, jsc:rolling_mill_roller_table, jsc:rolling_mill_mill_housing, jsc:rolling_mill_work_roll, jsc:wire_drawer_capstan, jsc:crusher_terminal, jsc:grinder_terminal, jsc:induction_furnace_terminal, jsc:electrolytic_cell_terminal, jsc:rolling_mill_terminal, jsc:wire_drawer_terminal]
---
# Minério e metais

Estas máquinas pegam o minério que você minera e entregam o metal pronto para usar. Comece construindo o Britador ([](jsc:building_chain_machines)).

- O Britador tritura o minério, seja o bloco ou o minério bruto, entre os rolos dentados dele. Cada um rende dois minérios britados, e de vez em quando ainda sai junto o pó de um metal mais raro.
- O Moedor transforma lingotes e cristais de fluorita em pó, e troncos em polpa de madeira.
- O Forno de Indução derrete pós e minérios britados em lingotes, e mistura metais em ligas: 2 lingotes de ferro e 1 coque viram 2 lingotes de aço, e ferro, cromo e níquel viram aço inox. Ele também faz silício metalúrgico, com areia e coque, e carbeto de cálcio, com calcita e coque.
- A Célula Eletrolítica separa a água em hidrogênio e oxigênio, com um pó de soda cáustica dentro, que nunca se gasta. Com sal e água, ela dá cloro, hidrogênio e soda cáustica. Ela também refina o cobre, faz alumínio com alumina e coque, e carrega baterias.
- O Laminador transforma o lingote em chapa, a chapa em chapa fina e a chapa fina em folha, uma etapa por vez. Ele também faz papel com a polpa de madeira.
- A Trefiladora estica o lingote em hastes e a haste em fio, e ainda faz o fio de ligação dos chips, que é bem fininho.

```table
{"caption": "O tamanho de cada máquina, o tempo da etapa e o consumo", "heads": ["Máquina", "Tamanho", "Etapa", "Consumo"], "rows": [[{"words": "Britador"}, {"words": "3 × 3 × 3"}, {"amount": 8, "unit": "s"}, {"amount": 2000, "unit": "W"}], [{"words": "Moedor"}, {"words": "2 × 2 × 2"}, {"amount": 4, "unit": "s"}, {"amount": 1000, "unit": "W"}], [{"words": "Forno de Indução"}, {"words": "3 × 3 × 3"}, {"amount": 8, "unit": "s"}, {"amount": 4000, "unit": "W"}], [{"words": "Célula Eletrolítica"}, {"words": "3 × 2 × 2"}, {"amount": 10, "unit": "s"}, {"amount": 3000, "unit": "W"}], [{"words": "Laminador"}, {"words": "3 × 2 × 2"}, {"amount": 4, "unit": "s"}, {"amount": 1500, "unit": "W"}], [{"words": "Trefiladora"}, {"words": "3 × 2 × 1"}, {"amount": 4, "unit": "s"}, {"amount": 1000, "unit": "W"}]]}
```

```multiblock
id: jsc:chain/crusher
caption: O Britador, montado
height: 160
```

```recipes
type: jsc:crusher
making: jscore:aluminium_crushed
```

```multiblock
id: jsc:chain/grinder
caption: O Moedor, montado
height: 160
```

```recipes
type: jsc:grinder
making: jscore:iron_dust
```

```multiblock
id: jsc:chain/induction_furnace
caption: O Forno de Indução, montado
height: 160
```

```recipes
type: jsc:induction_furnace
making: jscore:metallurgical_silicon_lump
```

```multiblock
id: jsc:chain/electrolytic_cell
caption: A Célula Eletrolítica, montada
height: 160
```

```recipes
type: jsc:electrolytic_cell
making: jscore:aluminium_ingot
```

```multiblock
id: jsc:chain/rolling_mill
caption: O Laminador, montado
height: 160
```

```recipes
type: jsc:rolling_mill
making: jscore:copper_plate
```

```multiblock
id: jsc:chain/wire_drawer
caption: A Trefiladora, montada
height: 160
```

```recipes
type: jsc:wire_drawer
```

## Onde ficam os minérios

Os minérios da cadeia ficam no Overworld, e quanto mais nova a era do metal, mais fundo e mais raro ele é. Num mundo normal eles ficam espalhados em grupinhos, como os minérios do próprio jogo. O dono do mundo pode trocar isso por veios, que são corpos enormes de um minério só, bem longe uns dos outros ([](jscore:veins)). As alturas da {{table}} valem para os dois jeitos; a distância e o tamanho são dos veios.

Todos ficam na pedra e na ardosiabissal, menos os das duas últimas linhas, que só existem na ardosiabissal. O estanho não está na tabela porque ele é da série inteira e aparece em qualquer mundo.

Table: Os minérios da cadeia

| Minérios | Altura do meio | Um veio a cada | Largura e altura |
| --- | --- | --- | --- |
| Chumbo, zinco, níquel, alumínio, tântalo, cromo, manganês, mercúrio | de y 0 a 80 | 12 chunks | 18 blocos, 6 |
| Fluorita, nas cinco rochas dela | de y -32 a 80, descendo até o tufo, que é uma dessas rochas | 12 chunks | 18 blocos, 6 |
| Cobalto, prata, lítio | de y -16 a 40 | 16 chunks | 18 blocos, 6 |
| Zircônio, tungstênio, molibdênio, rutênio | de y -64 a 0, só na ardosiabissal | 24 chunks | 18 blocos, 6 |
| Ilmenita, magnésio | de y -64 a 0, só na ardosiabissal | 32 chunks | 18 blocos, 6 |

## Do minério ao metal

Para os primeiros lingotes você não precisa de máquina nenhuma: estanho, chumbo, zinco, prata, níquel, cobalto e manganês brutos derretem na fornalha e no alto-forno do jogo, e cada um dá um lingote. Com o Britador, o mesmo minério rende o dobro. A {{table}} mostra o caminho de cada um.

Table: O caminho de cada minério

| Minério | Depois do Britador |
| --- | --- |
| Ferro, cobre, ouro, estanho, chumbo, zinco, prata, níquel, cobalto, manganês | a fornalha derrete o minério britado em lingote |
| Cromo, tântalo, tungstênio, molibdênio, rutênio, magnésio | o Forno de Indução derrete o minério britado em lingote |
| Alumínio | o Reator Químico faz alumina com ele e soda cáustica, e a Célula Eletrolítica faz o lingote, com coque |
| Zircônio | o Forno de Indução refina 4 minérios britados em 1 pó de háfnio, e depois derrete esse pó em lingote |
| Mercúrio | o Forno de Indução tira 100 mB de mercúrio líquido de cada um |
| Lítio | o Reator Químico faz hidróxido de lítio com ele, para as baterias |
| Fluorita | nada: o pó já sai direto do Britador |
| Ilmenita | os quatro passos do titânio, logo abaixo |

A {{table}} mostra o que o Britador pode dar de brinde. Gálio, arsênio, enxofre, índio e germânio só aparecem assim, nenhuma outra máquina da cadeia faz eles.

Table: O que mais o Britador dá

| Você tritura | Pode sair também | Com que frequência |
| --- | --- | --- |
| Alumínio | Pó de Gálio | 25% |
| Cobre, ouro | Pó de Arsênio | 15% |
| Chumbo | Pó de Enxofre | 50% |
| Zinco | Pó de Enxofre | 50% |
| Zinco | Pó de Índio | 15% |
| Zinco | Pó de Germânio | 10% |
| Zircônio | Pó de Háfnio | 25% |
| Fluorita | Cristal de Fluorita | 10% |
| Níquel | Pó de Rutênio | 5% |

O rutênio vai na fiação de todo wafer Advanced e Exa, então o pouquinho que vem do níquel não sustenta uma fábrica de chips. Procure o minério de rutênio mesmo.

## Titânio

A era Exa é feita de titânio, só que ele não derrete direto do minério. Aqui ele é feito como o de verdade, pelo processo Kroll:

1. No Britador, triture a ilmenita, que é o minério de titânio.
2. No Reator Químico, 2 ilmenitas britadas e 1 coque, com cloro, dão tetracloreto de titânio, que é um líquido. O ferro do minério sai junto, como cloreto férrico, que o Gravador de Placas usa. Os dois saem pela mesma Saída de Líquido, a única do reator, e cada cano só leva o líquido que alguma coisa ligada nele aceita.
3. No Reator Químico de novo, o tetracloreto e 2 lingotes de magnésio, com argônio, deixam uma esponja de titânio.
4. No Forno de Indução, derreta a esponja num lingote. Daí em diante, é só laminar como qualquer metal.

O magnésio também sai do minério dele: basta derreter o britado no Forno de Indução.

```recipes
type: jsc:chemical_reactor
making: jscore:titanium_sponge
```

## Se algo der errado

> [!PROBLEM] A fornalha não derrete um minério bruto.
> Ela só derrete os metais da primeira linha da tabela dos caminhos. Os outros têm que passar pelo Britador e seguir o caminho deles.

> [!PROBLEM] A Célula Eletrolítica tem sal e água, mas parou.
> Um dos gases não tem para onde ir. O cloro e o hidrogênio saem juntos, e ela espera enquanto um dos dois estiver cheio. Leve os dois embora por cano, ou solte o que você não quer com um Respiro de Gás ([](jscore:gas_vent)).

> [!PROBLEM] A Célula Eletrolítica tem água, mas não faz hidrogênio.
> Para separar água pura ela precisa de um pó de soda cáustica num dos slots. O primeiro você faz com sal, nela mesma.

> [!SEE] jsc:building_chain_machines, jsc:chemistry_machines
