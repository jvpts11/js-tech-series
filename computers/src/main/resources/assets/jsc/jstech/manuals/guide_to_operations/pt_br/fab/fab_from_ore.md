---
section: fab
order: 34
icon: jsc:vintage_electronics_workbench
shows: [jsc:vintage_electronics_workbench, jsc:legacy_electronics_workbench, jsc:transition_electronics_workbench, jsc:standard_electronics_workbench, jsc:advanced_electronics_workbench, jsc:exa_electronics_workbench]
---
# A Fab, do minério ao computador

A Fab é o conjunto de tudo que transforma o minério que você minera em peças de computador. Ela tem duas partes: a sua Bancada de Eletrônica, em que você monta as peças à mão, e as máquinas da cadeia, que são multiblocos que você constrói antes de usar ([](jsc:building_chain_machines)). Não precisa ter tudo de uma vez. A bancada já faz as peças da era dela, e cada máquina nova que você constrói ou faz mais dessas peças, ou faz alguma coisa que a bancada não consegue.

> [!DEFINE] Fab
> Uma fábrica de chips e das peças que vão em volta deles. É assim que as fabricantes de chips chamam as fábricas delas.

Dá para ter um computador antes de ter uma Fab. As construções abandonadas têm peças e até máquinas inteiras, e o Técnico de TI, um aldeão, vende peças em troca de esmeraldas ([](jsc:abandoned_buildings), [](jsc:computer_villagers)). A Fab serve para você fazer a peça que quiser, quantas vezes quiser.

## A ordem das coisas

1. Triturar, moer e fundir o minério, e depois transformar o metal em chapa e em fio ([](jsc:ore_and_metal_machines)). Essa página também diz onde fica cada minério.
2. Fazer a química, que são os líquidos e os gases que as máquinas seguintes pedem ([](jsc:chemistry_machines)).
3. Cultivar o silício e cortar ele em wafers ([](jsc:silicon_machines)).
4. Fazer os chips. Cada wafer passa uma vez por cada máquina: a Estação de Litografia expõe ele ([](jsc:lithography_stations)), e as máquinas da fábrica de chips fazem o resto ([](jsc:chip_factory_machines)).
5. Fazer as placas, as peças que acompanham os chips, o vidro e as telas ([](jsc:board_machines)).
6. Montar as peças na sua Bancada de Eletrônica ([](jsc:electronics_workbench)), ou deixar uma Linha de Montagem Eletrônica montar tudo sozinha ([](jsc:electronics_assembly_lines)).
7. Na era Exa, unir os dies e puxar a fibra de núcleo oco nas duas máquinas que só ela tem ([](jsc:exa_machines)).
8. Gravar o firmware das placas-mãe que você fez, com a Pré-Instaladora, porque sem ele nenhuma inicia nada, e montar computadores inteiros com a Pré-Montadora ([](jsc:computer_making_machines)).

No meio do caminho, a cadeia faz várias peças que são só dela. Todas estão numa lista, com a era em que cada uma aparece e a máquina que faz ela ([](jsc:chain_parts)). Já os livros não passam pela cadeia: quem imprime livros é a Impressora de Grande Escala ([](jsc:large_scale_printer)).

## O que você precisa antes de tudo

Você precisa de energia. As bancadas e todas as máquinas, menos o Forno de Coque, só funcionam com ela, e este mod não tem gerador nenhum: ela vem do J's Industrial, ou de qualquer mod que faça FE, e chega por cabo ([](jscore:fe_energy)). A primeira bancada gasta 40 W, e a primeira máquina, 2.000 W.

## Seus primeiros passos

Você começa com uma bancada e uma fornalha. Numa crafting table, crafte a Bancada de Eletrônica Vintage com tábuas de carvalho, lingotes de ferro, um lingote de cobre, um painel de vidro e outra crafting table. Depois coloque a bancada no chão e leve um cabo com energia até as costas dela.

```recipes
type: minecraft:crafting
making: jsc:vintage_electronics_workbench
```

É na bancada Vintage que você faz as peças de que as primeiras máquinas precisam, como o Terminal de Máquina, que vai em todas elas, e o Motor Elétrico. Ela também monta a bancada da era seguinte, só que essa receita leva a própria bancada Vintage, chapas de aço e peças que só saem da cadeia. Então você sobe de era uma bancada por vez ([](jsc:electronics_workbench)).

```recipes
type: jsc:vintage_electronics
making: jsc:legacy_electronics_workbench
```

A sua primeira máquina é o Britador, e ele só pede o que uma fornalha e a bancada Vintage já fazem ([](jsc:building_chain_machines)).

## Desligando a cadeia

Um servidor de Minecraft pode desligar a cadeia do mod com `survival.own_chain`, no arquivo `jscomputers-server.toml`. Ela vem ligada. Com ela desligada, as receitas das máquinas, do minério até o chip, não são carregadas, e os minérios da cadeia não aparecem nos chunks gerados dali em diante, embora os que já estão no mundo continuem lá. Nesse caso as peças vêm da cadeia do J's Industrial, se ele estiver instalado. Se não estiver, só resta achar elas nas construções abandonadas ou comprar de aldeões ([](jsc:abandoned_buildings), [](jsc:computer_villagers)).

## Se algo der errado

> [!PROBLEM] Uma máquina que você construiu não funciona.
> Ela é um multibloco, então confira se todos os blocos estão no lugar certo e se a energia está chegando nela ([](jsc:building_chain_machines)).

> [!PROBLEM] Uma receita pede uma coisa que nenhuma máquina sua faz.
> Essa coisa vem de um passo anterior da cadeia. Volte pela lista lá de cima até achar a máquina que faz ela, ou procure no seu visualizador de receitas ([](jsc:jei_and_emi)).

> [!PROBLEM] As máquinas estão de pé, mas nenhuma faz nada, e o visualizador de receitas não mostra nenhuma receita delas.
> A cadeia está desligada nesse servidor, como explica a seção acima.

> [!SEE] jsc:electronics_workbench, jsc:building_chain_machines, jsc:achievements_fab
