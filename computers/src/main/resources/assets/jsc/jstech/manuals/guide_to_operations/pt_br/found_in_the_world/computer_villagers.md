---
section: found_in_the_world
order: 48
icon: jsc:programmers_desk
covers: [jsc:programmers_desk, jsc:repair_bench]
---
# O Programador e o Técnico de TI

Um aldeão que toma uma Mesa do Programador vira Programador, que vende a você sistemas e programas nas mídias da sua era e compra o seu papel, livros e mídias virgens. Um que toma uma Bancada de Reparos vira Técnico de TI, que vende a você peças (placas com o firmware gravado), cabos de rede em pacotes de oito e monitores, e compra o seu cobre, estanho e as peças de eras mais velhas.

```scene
{"blocks": [{"state": "jsc:programmers_desk[facing=south]", "x": 0, "y": 0, "z": 0}, {"state": "jsc:repair_bench[facing=south]", "x": 2, "y": 0, "z": 0}], "caption": "Uma Mesa do Programador e uma Bancada de Reparos. Arraste-as para girá-las.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.3}}
```

O nível de um aldeão é a era do que ele vende: Novato a Vintage, Aprendiz a Legacy, Experiente a Transition, Especialista a Standard, Mestre a Advanced. Ele guarda as trocas dos níveis abaixo, e um sistema pode ser comprado três vezes antes de reabastecer.

Todo tipo de aldeia pode ter uma loja de computadores com as duas estações de trabalho e um computador de demonstração Vintage com MC-DOS. Cada estação são duas coisas do ofício sobre quatro tábuas: o disquete e o papel para a mesa, a solda e o lingote de ferro para a bancada.

Um aldeão sem profissão toma uma Mesa do Programador ou uma Bancada de Reparos como estação de trabalho.

## A Aldeia em Rede

Cerca de uma aldeia em dez foi construída em volta de uma rede. Uma Aldeia em Rede fica onde ficam as aldeias do jogo, nas planícies, no deserto, na savana, na neve e na taiga, nos materiais de cada uma, e é de uma era, da Vintage à Advanced.

```structure
id: jsc:networked_village/plains
caption: Uma Aldeia em Rede das planícies. Esconda as camadas de cima para ver por dentro.
height: 180
```

A Prefeitura guarda a rede. Na sala de servidores dela ficam o Mainframe, um rack ao lado, as baterias que alimentam tudo e uma impressora num hub; no salão, um computador que qualquer um pode usar. A linha sai dali para a central, a cabana ao pé da torre, onde um repetidor a renova, e segue pela rua em postes de abeto, dois deles com um repetidor próprio. Ela desce em cada construção até um roteador próprio: as cinco casas, cada uma com um computador, a biblioteca, a lan house com quatro máquinas e a loja de computadores.

A aldeia funciona quando você a encontra, com as baterias carregadas. Os servidores do rack ainda guardam um pouco do que ela estocou: trigo, pão, batatas, cenouras, carvão, ferro ou esmeraldas. Abra a rede no computador da Prefeitura para ver quanto ([](jsc:network_interactor)). A Mesa do Programador e a Bancada de Reparos estão ali para os aldeões ainda sem profissão.

Um servidor pode impedir isso em `jscomputers-server.toml`: `villagers.programmer` e `villagers.it_technician` decidem se os aldeões tomam cada estação, e `villagers.computer_shop` se as aldeias têm a loja de computadores. As três vêm ligadas. `villagers.networked_village_chance` é a parte das aldeias que são Aldeias em Rede, 0.1 por padrão, e 0 para nenhuma. Uma só é posta onde o terreno é plano o bastante para uma aldeia inteira; nos outros lugares, a do próprio jogo fica no lugar dela.

Os dois postos de trabalho são feitos numa mesa de trabalho:

```recipes
type: minecraft:crafting
making: jsc:programmers_desk
```

```recipes
type: minecraft:crafting
making: jsc:repair_bench
```
