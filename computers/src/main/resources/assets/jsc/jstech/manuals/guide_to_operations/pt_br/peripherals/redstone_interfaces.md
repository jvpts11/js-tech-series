---
section: peripherals
order: 76
icon: jsc:standard_redstone_interface
shows: [jsc:standard_redstone_interface]
covers_family: jsc:redstone_interfaces
---
# Interfaces de Redstone

A Interface de Redstone é o bloco que liga os programas do computador à redstone do Minecraft: por ela, um programa lê o sinal que chega numa face do bloco, ou emite um sinal por essa face. Com uma dessas, um programa consegue abrir uma porta, ligar uma máquina ou perceber que alguém puxou uma alavanca. O computador alcança ela por um cabo periférico, como qualquer aparelho ([](jsc:peripheral_cables)), e os programas que usam ela são escritos em IQL ou em Sigma ([](jsc:redstone_programs)).

```scene
{"balloons": [{"detail": "Lê ou emite o sinal de redstone na direção para onde aponta.", "number": 1, "part": {"box": [5, 1, 15, 11, 7, 16], "x": 12, "y": 0, "z": 11}, "text": "A lente"}, {"number": 2, "part": {"x": 12, "y": 0, "z": 11}, "text": "A Interface de Redstone"}, {"detail": "Acende enquanto a interface emite um sinal.", "number": 3, "part": {"x": 12, "y": 0, "z": 12}, "text": "Uma lâmpada de redstone"}, {"detail": "Encaixa na parte de trás da interface.", "number": 4, "part": {"x": 12, "y": 0, "z": 10}, "text": "O Cabo Periférico"}, {"number": 5, "part": {"x": 14, "y": 0, "z": 10}, "text": "O computador"}], "blocks": [{"state": "jsc:personal_computer[facing=south]", "x": 14, "y": 0, "z": 10}, {"data": "{Wires:[{cable:\"jsc:peripheral_cable\"}],Links:[I;0,0,0,8240,0,0,0,0,0]}", "state": "jscore:cable", "x": 13, "y": 0, "z": 10}, {"data": "{Wires:[{cable:\"jsc:peripheral_cable\"}],Links:[I;0,0,0,2088,0,0,0,0,0]}", "state": "jscore:cable", "x": 12, "y": 0, "z": 10}, {"data": "{Emits:1b,Strength:15,LinkedOwner:3848290738176L}", "state": "jsc:standard_redstone_interface[facing=south]", "x": 12, "y": 0, "z": 11}, {"state": "minecraft:redstone_lamp[lit=true]", "x": 12, "y": 0, "z": 12}], "caption": "Uma Interface de Redstone com a lente virada para uma lâmpada de redstone, que ela acende, e ligada por cabo ao computador. Arraste a cena para ver a parte de trás.", "height": 110}
```

> [!DEFINE] Lente
> A face do bloco que lê ou emite o sinal. Ela aponta para onde você está olhando quando coloca o bloco, para longe de você.

Coloque ela como se fosse um observador: a lente aponta para onde você está olhando, e a parte de trás, em que o cabo encaixa, fica virada para você. Só a lente lê e emite, as outras faces não fazem nada. Se na frente dela estiver um sensor ou uma máquina da série, a lente também lê o valor que ele informa, como um comparador faria, mesmo que ele não emita redstone nenhuma.

A interface tem dois modos, e nos dois a força do sinal vai de 0 a 15.

> [!DEFINE] Força do sinal
> O quanto um sinal de redstone é forte, de 0 a 15.

A {{table}} mostra os dois modos.

Table: Os dois modos

| Modo | O que faz | O que a janela mostra |
| --- | --- | --- |
| IN | Lê o sinal que chega na lente. | Lê, com a força |
| OUT | Emite um sinal pela lente. | Emite, com a força |

Quem costuma escolher o modo e a força é um programa, e a janela diz qual foi o último que mexeu nisso.

Mas você também pode mexer na mão. Clique na interface para abrir a janela e escolha IN ou OUT. Se ela estiver ligada a um computador e emitindo, clique num dos quadradinhos da linha FORÇA para escolher a força do sinal. Quando é você que muda, o nome do último programa some dali. Emitindo, ela energiza com força total o bloco na frente da lente, como uma alavanca faz com o bloco em que está presa.

Dê um nome a ela na janela, de até 32 caracteres. O nome vale assim que você fecha a janela. É por ele que os programas encontram a interface, sem diferenciar maiúsculas de minúsculas, então duas interfaces do mesmo computador não podem ter nomes iguais. Enquanto você não escolher um, ela atende por "Redstone Interface".

A interface não tem energia própria: quem alimenta ela é o computador, pelo cabo. Se não tiver um computador do outro lado, ou se ele tiver desativado ela ([](jsc:disable_device)), a janela diz "Sem energia", e ela não lê nem emite nada, mas guarda o modo e a força para quando for ligada de novo. Já um computador desligado continua alimentando a interface, então o sinal fica do jeito que o programa deixou.

## A janela

Table: As partes da janela

| Parte | O que mostra |
| --- | --- |
| NOME | O nome da interface, pelo qual os programas encontram ela. |
| COMPUTADOR | O computador em que ela está ligada, ou "Nenhum". |
| SINAL | Se ela está lendo ou emitindo, e com que força. |
| FORÇA | A força do sinal, de 0 a 15, com os quadradinhos em que você clica para mudar enquanto ela emite. |
| MODO | IN ou OUT, dois botões. Ao lado deles, "Definido por" e o nome do último programa que mudou o modo e a força. |
| SOFTWARE | O comando IQL e a chamada em Sigma que deixariam a interface do jeito que ela está agora, prontos para você copiar num programa. |

## Como fazer

A bancada de cada era monta a interface dela ([](jsc:electronics_workbench)). Aqui está a receita de cada era, da mais antiga à mais nova.

```recipes
type: jsc:vintage_electronics
making: jsc:vintage_redstone_interface
```

```recipes
type: jsc:legacy_electronics
making: jsc:legacy_redstone_interface
```

```recipes
type: jsc:transition_electronics
making: jsc:transition_redstone_interface
```

```recipes
type: jsc:standard_electronics
making: jsc:standard_redstone_interface
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_redstone_interface
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_redstone_interface
```

## Se algo der errado

> [!PROBLEM] Ela não lê nem emite nada.
> A janela diz "Sem energia". Ligue a interface a um computador com um cabo periférico ([](jsc:peripheral_cables)), ou ative ela de novo, se o computador tiver desativado.

> [!PROBLEM] O nome é recusado: "Outra interface já tem este nome".
> Escolha outro nome para esta, na janela dela.

> [!PROBLEM] Um programa não encontra a interface.
> Confira o nome na janela. É só pelo nome que os programas encontram uma interface.

> [!SEE] jsc:redstone_programs, jsc:redstone_library
