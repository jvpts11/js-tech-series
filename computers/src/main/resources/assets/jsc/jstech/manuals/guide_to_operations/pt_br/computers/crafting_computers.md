---
section: computers
order: 51
icon: jsc:crafting_computer
shows: [jsc:crafting_computer]
covers_family: jsc:crafting_computers
---
# Computadores de Fabricação

O Computador de Fabricação fabrica para a rede. Ele roda as receitas de bancada sozinho, e comanda as máquinas que fazem o resto por meio de [Interfaces de Fabricação](jsc:crafting_interfaces).

Ele só fabrica com uma Placa de Fabricação dentro: sem uma, ele não fabrica nada. A placa define quantas Interfaces de Fabricação ele comanda, e guarda os [padrões](jsc:patterns) de bancada na própria memória, então eles se mudam com a placa ([](jsc:crafting_cards)).

Monte-o como um Computador Pessoal ([](jsc:personal_computers)). Como o Computador Pessoal, cada era tem o seu, e do Standard à Exa ele vem num gabinete simples, num de Alto Desempenho e num Estético. Ele aceita os mesmos tipos de peça, e tem estes:

```scene
{"blocks": [{"state": "jsc:crafting_computer[facing=south]", "x": 0, "y": 0, "z": 0}], "caption": "Um Crafting Computer. Arraste para girá-lo.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.4}}
```

A {{table}} mostra o que um Computador de Fabricação tem.

```table
{"caption": "O que um Computador de Fabricação tem", "rows": [[{"words": "Placa-mãe"}, {"literal": "1"}], [{"words": "Processadores"}, {"literal": "1"}], [{"words": "Memória"}, {"literal": "4"}], [{"words": "Placas PCI Express"}, {"literal": "4"}], [{"words": "Discos"}, {"literal": "2"}], [{"words": "Fonte de alimentação"}, {"literal": "1"}], [{"words": "Baias de unidades"}, {"literal": "2"}]]}
```

A era da Placa de Fabricação define quantas Interfaces de Fabricação ele comanda, e quantos padrões a memória dele guarda:

Table: Placas de Fabricação por era

| Era | Interfaces de Fabricação | Padrões na placa |
| --- | --- | --- |
| Vintage | 2 | 2 |
| Legacy | 4 | 4 |
| Transition | 5 | 5 |
| Standard | 6 | 6 |
| Advanced | 8 | 8 |

A Quince faz os seus próprios, nos gabinetes dos Russet Pro e do Russet Studio. Cada um aceita só a sua própria Placa Lógica Quince, e não tem baias de unidades ([](jsc:quince_computers)).

Abra o Gerenciador de Fabricação nele para carregar os padrões e acompanhar as tarefas ([](jsc:crafting_manager)).

## Como colocar e conectar

Você o coloca, abre e liga como um Computador Pessoal: a frente dele se vira para você, o botão de energia fica na frente, e um clique em qualquer outro ponto do gabinete abre a janela dele ([](jsc:personal_computers)). Depois, ponha-o para trabalhar:

1. Leve energia a qualquer face dele, com qualquer cabo que traga energia ([](jsc:power_supplies)).
2. Ligue um monitor a ele com um Cabo Periférico, ou encoste o monitor bem nele ([](jsc:monitors)).
3. Ligue o cabo de acesso da era dele, ou de uma era mais antiga, na traseira dele, e leve-o até um roteador, para que ele fique na rede de um Mainframe ([](jsc:first_network)).
4. Coloque uma Placa de Fabricação em um dos slots de expansão dele ([](jsc:crafting_cards)).
5. Passe o Cabo de Fabricação de qualquer face dele até as Interfaces de Fabricação das suas máquinas ([](jsc:crafting_interfaces)).
6. No monitor, abra o Gerenciador de Fabricação e carregue os padrões dele ([](jsc:crafting_manager)).

O Computador de Fabricação da Quince no gabinete do Russet Studio só aceita os cabos periféricos por trás, e o botão de energia dele também fica atrás; os dos gabinetes dos Russet Pro aceitam cabos como este ([](jsc:quince_computers)).

## Como fazer

A bancada de cada era monta a sua própria versão ([](jsc:electronics_workbench)). Aqui está a receita de cada era, da mais antiga à mais nova.

```recipes
type: jsc:vintage_electronics
making: jsc:vintage_crafting_computer
```

```recipes
type: jsc:legacy_electronics
making: jsc:legacy_crafting_computer
```

```recipes
type: jsc:transition_electronics
making: jsc:transition_crafting_computer
```

```recipes
type: jsc:standard_electronics
making: jsc:crafting_computer
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_crafting_computer
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_crafting_computer
```

## Se algo der errado

> [!PROBLEM] Ele não fabrica nada.
> Ele não tem uma Placa de Fabricação, ou ela está desligada. Coloque uma placa nele e ligue-o.

> [!PROBLEM] Um padrão de bancada sumiu.
> Ela fica na placa. Foi junto com a placa para outro computador, então coloque a placa de volta.

> [!PROBLEM] Ele comanda menos máquinas do que as que você ligou a ele.
> Cada placa comanda só um certo número de Interfaces de Fabricação, conforme a era dela (a {{table:-1}}). Coloque outra placa, ou uma placa de uma era mais nova: as placas de um computador se somam ([](jsc:crafting_cards)).

> [!PROBLEM] Ele não está na rede, embora o cabo encoste nele.
> Ele só aceita a rede na traseira, pelo cabo de acesso da era dele ou de uma mais antiga. Leve esse cabo até um roteador ([](jsc:routers)).

> [!SEE] jsc:autocrafting
