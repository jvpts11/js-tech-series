---
section: network_basics
order: 99
icon: jsc:standard_router
shows: [jsc:standard_router, jsc:optical_router, jsc:standard_repeater, jsc:standard_hub]
covers_family: jsc:routers
---
# Roteadores e repetidores

O roteador é o ponto de encontro das linhas de uma rede. Cada era tem o seu, e a função dele é juntar a linha de acesso com o backbone: de um lado ficam seus computadores pequenos, do outro o Mainframe e os racks. Ele aceita os cabos da era dele e de todas as anteriores, em qualquer uma das seis faces, e tudo o que chega nele vira uma rede só. Um roteador só aumenta uma rede, nunca divide. Precisa que a rede vá mais longe? Coloque outro roteador.

Já o repetidor faz uma coisa só: ele renova o alcance do cabo, para um trecho comprido poder continuar. Se ficar na dúvida sobre qual usar, veja a {{table}}.

Table: Qual bloco usar para cada coisa

| Você quer | Use |
| --- | --- |
| Ligar computadores pequenos ao backbone | Um roteador da era deles, ou de uma mais nova |
| Passar do alcance de um cabo | Um repetidor, ou um roteador |
| Fazer a fibra do backbone virar ou se dividir | Um roteador óptico |
| Ligar um cabo antigo a um mais novo da mesma linha | Um roteador ou um repetidor da era mais nova |
| Dar mais portas de dispositivo a um computador | Um hub |

## Roteadores

Table: Os roteadores

| Roteador | Era | O que ele aceita |
| --- | --- | --- |
| Roteador Vintage | Vintage | Os cabos da Vintage |
| Roteador Pessoal | Legacy | Os cabos da Legacy e os da Vintage |
| Roteador Transition | Transition | Os cabos da Transition e os mais antigos |
| Roteador Standard | Standard | Os cabos da Standard e os mais antigos |
| Roteador Advanced | Advanced | Os cabos da Advanced e os mais antigos |
| Roteador Exa | Exa | Os cabos da Exa e os mais antigos |
| Roteador Óptico | Standard | Só a fibra do backbone |
| Roteador Óptico Advanced | Advanced | Só a fibra do backbone |
| Roteador Óptico Exa | Exa | Só a fibra do backbone |

A era importa aqui. Uma porta aceita o cabo da era dela e os mais antigos, nunca um mais novo. E dois cabos da mesma linha, mas de eras diferentes, não se ligam só por estarem encostados: eles precisam de um roteador da era mais nova no meio. É por isso que uma máquina antiga só entra em uma rede nova passando por um roteador.

A partir da Standard, a fibra do backbone só anda em linha reta, e quem faz ela virar ou se dividir é o roteador óptico. Ele aceita só essa fibra, da Standard até a era dele.

## Repetidores

Toda era tem o seu repetidor. Coloque ele no meio de um trecho, e o cabo que vem depois começa a contar o alcance do zero. Ele aceita todas as linhas da era dele e das anteriores, menos a de longa distância. Só que ele leva cada linha separada e nunca junta uma com a outra, porque isso é trabalho do roteador. O que ele consegue, sim, é passar a mesma linha de um cabo mais antigo para um mais novo, desde que o repetidor seja da era mais nova.

## Colocando no lugar

Nenhum dos dois precisa de energia, e nenhum tem tela. Coloque como um bloco qualquer e encoste os cabos nele, em qualquer uma das seis faces ([](jsc:data_cables)).

```scene
{"balloons": [{"detail": "Junta a linha de acesso com o backbone.", "number": 1, "part": {"x": 0, "y": 0, "z": 0}, "text": "O Roteador Standard"}, {"detail": "Leva o backbone para longe, mas só em linha reta.", "number": 2, "part": {"x": 1, "y": 0, "z": 0}, "text": "O Cabo de Fibra Óptica"}, {"detail": "Em um trecho longo, faz o alcance do cabo começar de novo.", "number": 3, "part": {"x": 3, "y": 0, "z": 0}, "text": "O Repetidor Standard"}, {"detail": "É aqui que a fibra vira e se divide.", "number": 4, "part": {"x": 6, "y": 0, "z": 0}, "text": "O Roteador Óptico"}, {"detail": "Recebe os cabos de acesso dos computadores que estão longe.", "number": 5, "part": {"x": 6, "y": 0, "z": 3}, "text": "O roteador da outra ponta"}], "blocks": [{"state": "jsc:standard_router", "x": 0, "y": 0, "z": 0}, {"data": "{Wires:[{cable:\"jsc:fibre_cable\"}],Links:[I;0,4144,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 1, "y": 0, "z": 0}, {"data": "{Wires:[{cable:\"jsc:fibre_cable\"}],Links:[I;0,8240,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 2, "y": 0, "z": 0}, {"state": "jsc:standard_repeater", "x": 3, "y": 0, "z": 0}, {"data": "{Wires:[{cable:\"jsc:fibre_cable\"}],Links:[I;0,4144,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 4, "y": 0, "z": 0}, {"data": "{Wires:[{cable:\"jsc:fibre_cable\"}],Links:[I;0,8240,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 5, "y": 0, "z": 0}, {"state": "jsc:optical_router", "x": 6, "y": 0, "z": 0}, {"data": "{Wires:[{cable:\"jsc:fibre_cable\"}],Links:[I;0,1036,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 6, "y": 0, "z": 1}, {"data": "{Wires:[{cable:\"jsc:fibre_cable\"}],Links:[I;0,2060,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 6, "y": 0, "z": 2}, {"state": "jsc:standard_router", "x": 6, "y": 0, "z": 3}], "caption": "Roteadores, um repetidor e fibra óptica levando uma rede para longe. A fibra só anda em linha reta, então quem faz a curva é o Roteador Óptico. Arraste para ver do outro lado.", "height": 120, "view": {"zoom": 1.35}}
```

## Hubs

Um hub não faz parte da rede de dados, apesar do nome. Ele é da linha de periféricos: ocupa uma das portas de dispositivo do computador e oferece várias no lugar, para você ligar mais aparelhos a ele. A rede não passa por um hub ([](jsc:peripheral_cables)).

Table: Os hubs

| Hub | Portas que ele oferece |
| --- | --- |
| Hub Vintage | 2 portas |
| Hub Legacy | 4 portas |
| Hub Transition | 4 portas |
| Hub Standard | 7 portas |
| Hub Advanced | 7 portas |
| Hub Exa | 10 portas |

O Roteador de Servidores é outro bloco, com uma página só dele ([](jsc:server_router)).

## Como fazer

Cada era monta o seu na bancada dela ([](jsc:electronics_workbench)). Aqui está a receita do roteador de cada era, do mais antigo ao mais novo. Os repetidores, os hubs e os roteadores ópticos também são feitos na bancada da era deles.

```recipes
type: jsc:vintage_electronics
making: jsc:vintage_router
```

```recipes
type: jsc:legacy_electronics
making: jsc:personal_router
```

```recipes
type: jsc:transition_electronics
making: jsc:transition_router
```

```recipes
type: jsc:standard_electronics
making: jsc:standard_router
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_router
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_router
```

## Se algo der errado

> [!PROBLEM] Uma máquina antiga não entra em uma rede mais nova.
> Coloque entre as duas um roteador da era mais nova.

> [!PROBLEM] A outra ponta continua fora da rede.
> Algum trecho, de um dos lados do repetidor, ainda é mais longo que o alcance. Coloque outro repetidor nele.

> [!PROBLEM] O cabo encosta no roteador, mas não se liga a ele.
> Ou o cabo é de uma era mais nova que o roteador, ou é de uma linha que ele não aceita: roteadores aceitam acesso e backbone, e o óptico só aceita a fibra do backbone. Use um roteador da era do cabo.

> [!PROBLEM] Os computadores pequenos não chegam ao Mainframe passando por um repetidor.
> O repetidor mantém o acesso e o backbone separados. No ponto em que os dois se encontram, coloque um roteador.
