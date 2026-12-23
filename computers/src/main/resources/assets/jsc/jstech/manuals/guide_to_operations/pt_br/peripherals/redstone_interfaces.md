---
section: peripherals
order: 76
icon: jsc:standard_redstone_interface
shows: [jsc:standard_redstone_interface]
covers_family: jsc:redstone_interfaces
---
# Interfaces de Redstone

Uma Interface de Redstone é um bloco pequeno que permite a um programa ler o sinal de redstone em uma de suas faces, ou emitir um sinal por essa face. Redstone é a fiação do Minecraft. Um computador alcança a interface por um cabo periférico, da mesma forma que alcança seus outros dispositivos ([](jsc:peripheral_cables)).

```scene
{"balloons": [{"detail": "Ela lê ou emite o sinal de redstone na face para a qual está voltada.", "number": 1, "part": {"box": [5, 1, 15, 11, 7, 16], "x": 12, "y": 0, "z": 11}, "text": "A lente"}, {"number": 2, "part": {"x": 12, "y": 0, "z": 11}, "text": "A Redstone Interface"}, {"detail": "Ela acende enquanto a interface emite um sinal.", "number": 3, "part": {"x": 12, "y": 0, "z": 12}, "text": "Uma lâmpada de redstone"}, {"detail": "Ele se conecta à parte de trás da interface.", "number": 4, "part": {"x": 12, "y": 0, "z": 10}, "text": "O Cabo Periférico"}, {"number": 5, "part": {"x": 14, "y": 0, "z": 10}, "text": "O computador"}], "blocks": [{"state": "jsc:personal_computer[facing=south]", "x": 14, "y": 0, "z": 10}, {"data": "{Wires:[{cable:\"jsc:peripheral_cable\"}],Links:[I;0,0,0,8240,0,0,0,0,0]}", "state": "jscore:cable", "x": 13, "y": 0, "z": 10}, {"data": "{Wires:[{cable:\"jsc:peripheral_cable\"}],Links:[I;0,0,0,2088,0,0,0,0,0]}", "state": "jscore:cable", "x": 12, "y": 0, "z": 10}, {"data": "{Emits:1b,Strength:15,LinkedOwner:3848290738176L}", "state": "jsc:standard_redstone_interface[facing=south]", "x": 12, "y": 0, "z": 11}, {"state": "minecraft:redstone_lamp[lit=true]", "x": 12, "y": 0, "z": 12}], "caption": "Uma Redstone Interface, com sua lente voltada para uma lâmpada de redstone que ela acende, cabeada ao seu computador. Arraste a cena para ver a parte de trás.", "height": 110}
```

> [!DEFINE] Lente
> A face do bloco que lê ou emite um sinal. É a face para a qual você olha ao colocar o bloco.

Coloque-a da mesma forma que um observador. Sua lente aponta para aquilo que você olha. A parte de trás, onde o cabo se conecta, pode ficar virada para qualquer lado. Só a lente lê ou emite.

A interface tem dois modos. Sua potência vai de 0 a 15 em qualquer um dos modos.

> [!DEFINE] Intensidade do sinal
> A potência de um sinal de redstone, de 0 a 15.

A {{table}} mostra os dois modos.

Table: Os dois modos

| Modo | O que faz | O que a janela mostra |
| --- | --- | --- |
| IN | Lê o sinal que chega à sua lente. | Lê, com a potência |
| OUT | Emite um sinal pela sua lente. | Emite, com a potência |

Um programa define o modo e a potência. A janela mostra qual programa os definiu por último.

Você também pode defini-los à mão. Clique na interface para abrir a janela dela, e então clique em IN ou OUT. Enquanto a interface está ligada a um computador e emite, clique numa casa da linha FORÇA para definir a potência que ela emite. Uma definição feita por você apaga a marca do programa que os definiu por último. Emitindo, a interface alimenta com força o bloco à frente da sua lente, como uma alavanca alimenta o bloco em que está.

Dê um nome à interface na sua janela, com até 32 caracteres. Os programas encontram uma interface por esse nome, e duas interfaces de um mesmo computador não podem ter o mesmo nome.

A interface não tem energia própria. Sem um computador na outra ponta do seu cabo, sua janela diz "Sem energia", e ela não lê nem emite nada. Ela mantém o seu modo e a sua potência até que um computador seja ligado a ela novamente.

## A janela

Table: Parte da janela

| Parte | O que mostra |
| --- | --- |
| NOME | O nome da interface. Os programas a encontram por este nome. |
| COMPUTADOR | O computador ao qual a interface está ligada, ou "Nenhum". |
| SINAL | Se a interface lê ou emite, com a potência. |
| FORÇA | A potência do sinal, de 0 a 15, e a linha de casas em que você clica para defini-la enquanto a interface emite. |
| MODO | IN ou OUT, dois botões em que você clica. Ao lado deles, "Definido por" e o nome do programa que definiu por último o modo e a potência. |
| SOFTWARE | A instrução IQL e a chamada Sigma que definem a interface como ela está agora, como um programa as escreveria. |

## Como fazer

A bancada de cada era monta a sua própria versão ([](jsc:electronics_workbench)). Aqui está a receita de cada era, da mais antiga à mais nova.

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
> Sua janela diz "Sem energia". Conecte a interface a um computador com um cabo periférico ([](jsc:peripheral_cables)).

> [!PROBLEM] O nome é recusado: "Outra interface já tem este nome".
> Escolha outro nome para esta interface, na janela dela.

> [!PROBLEM] Um programa não consegue encontrar a interface.
> Confira o nome na janela dela. Os programas encontram uma interface apenas pelo nome.

> [!SEE] jsc:redstone_programs, jsc:redstone_library
