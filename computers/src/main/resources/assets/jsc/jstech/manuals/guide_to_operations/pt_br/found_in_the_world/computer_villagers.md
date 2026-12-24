---
section: found_in_the_world
order: 48
icon: jsc:programmers_desk
covers: [jsc:programmers_desk, jsc:repair_bench]
---
# O Programador e o Técnico de TI

Dois tipos de aldeão mexem com computadores, sempre em troca de esmeraldas. O aldeão que pega uma Mesa do Programador vira Programador: ele vende sistemas e programas, já na mídia da era deles, e compra papel, livros e mídias em branco. O que pega uma Bancada de Reparos vira Técnico de TI: ele vende peças (as placas-mãe já vêm com o firmware), cabos de rede em pacotes de oito e monitores, e compra cobre, estanho e peças de eras mais antigas. É com eles que você consegue o que não achou nas construções abandonadas ([](jsc:abandoned_buildings)), e, no caso de alguns sistemas, como o MC-NET, eles são o caminho principal.

```scene
{"blocks": [{"state": "jsc:programmers_desk[facing=south]", "x": 0, "y": 0, "z": 0}, {"state": "jsc:repair_bench[facing=south]", "x": 2, "y": 0, "z": 0}], "caption": "Uma Mesa do Programador e uma Bancada de Reparos. Arraste para girar.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.3}}
```

## Como conseguir um

1. Procure uma loja de computadores nas aldeias. Todo tipo de aldeia pode ter uma, com os dois postos de trabalho e um computador Vintage de demonstração rodando o MC-DOS.
2. Se não tiver, faça um posto de trabalho numa crafting table. As receitas estão no fim desta página: duas coisas do ofício em cima de quatro tábuas. Para a mesa, o disquete e o papel. Para a bancada, a solda e o lingote de ferro.
3. Coloque o posto perto de um aldeão sem profissão. Ele vai até lá e assume o ofício.
4. Negocie com ele como com qualquer aldeão. Com o tempo ele ganha experiência e sobe de nível.

## O que eles vendem, e por quanto

O nível do aldeão é a era do que ele vende, e ele continua com as trocas dos níveis anteriores. A {{table}} mostra os preços, que ainda mudam conforme a sua fama na aldeia.

Table: Os preços, em esmeraldas

| Nível | Era | Um programa, uma peça ou um monitor | Um processador ou uma placa de vídeo | Um sistema | Oito cabos |
| --- | --- | --- | --- | --- | --- |
| Novato | Vintage | 4 | 6 | 8 | 1 |
| Aprendiz | Legacy | 8 | 12 | 16 | 2 |
| Qualificado | Transition | 12 | 18 | 24 | 3 |
| Especialista | Standard | 20 | 30 | 40 | 5 |
| Mestre | Advanced | 32 | 48 | 64 | 8 |

Cada nível traz duas trocas, escolhidas por sorteio, então dificilmente dois Programadores vendem as mesmas coisas. Cada troca pode ser feita doze vezes até o aldeão repor o estoque, e a de um sistema, três.

Para juntar esmeraldas, venda para eles, sempre por 1 esmeralda cada lote. O Programador aceita 24 papéis, 4 livros ou 4 mídias em branco da era dele. O Técnico de TI aceita 10 lingotes de cobre ou 8 de estanho. Do nível Aprendiz em diante, o Técnico de TI também pode comprar uma peça de uma era mais antiga, pagando de 2 esmeraldas por uma da Vintage até 10 por uma da Standard.

## A Aldeia em Rede

Mais ou menos uma em cada dez aldeias foi construída em volta de uma rede de computadores. São as Aldeias em Rede. Elas aparecem nos mesmos lugares que as aldeias do jogo, nas planícies, no deserto, na savana, na neve e na taiga, feitas com os materiais de cada lugar, e cada uma é de uma era, da Vintage à Advanced.

```structure
id: jsc:networked_village/plains
caption: Uma Aldeia em Rede das planícies. Esconda as camadas de cima para ver por dentro.
height: 180
```

A rede fica na Prefeitura. Na sala de servidores estão o Mainframe, um rack ao lado dele, as baterias que alimentam tudo e uma impressora ligada em um hub. No salão, há um computador que qualquer um pode usar. Dali o cabo sai para a central, que é a cabana no pé da torre, onde um repetidor renova o alcance dele, e segue pela rua em postes de abeto, dois deles também com repetidor. No caminho, ele entra em cada construção e chega a um roteador só dela: nas cinco casas, cada uma com um computador, na biblioteca, na LAN house com quatro máquinas e na loja de computadores.

Quando você acha uma dessas aldeias, ela está funcionando, com as baterias carregadas. Os servidores do rack ainda guardam um pouco do que ela juntou: trigo, pão, batatas, cenouras, carvão, ferro ou esmeraldas. Para ver quanto, abra a rede no computador da Prefeitura ([](jsc:network_interactor)). A Mesa do Programador e a Bancada de Reparos estão lá à espera dos aldeões que ainda não têm profissão. E ela é também uma rede inteira que dá para percorrer e olhar de perto, antes de montar a sua ([](jsc:first_network)).

## Configurações

Um servidor pode mudar tudo isso em `jscomputers-server.toml`. `villagers.programmer` e `villagers.it_technician` dizem se os aldeões podem assumir cada profissão, e `villagers.computer_shop`, se as aldeias têm a loja de computadores. As três vêm ligadas. `villagers.networked_village_chance` é a parte das aldeias que são Aldeias em Rede: 0.1 se ninguém mexer, e 0 para nenhuma. Elas só aparecem onde o chão é plano o bastante para uma aldeia inteira. Onde não é, fica a aldeia normal do jogo.

## Como fazer os postos de trabalho

Os dois são feitos numa crafting table:

```recipes
type: minecraft:crafting
making: jsc:programmers_desk
```

```recipes
type: minecraft:crafting
making: jsc:repair_bench
```

## Se algo der errado

> [!PROBLEM] O aldeão não assume a mesa nem a bancada.
> Ou ele já tem profissão e já negociou, ou é uma criança, ou é um daqueles de roupa verde, que nunca trabalham. Traga outro aldeão. Num servidor, as configurações podem ter desligado a profissão.

> [!PROBLEM] O Programador não vende o sistema que você quer.
> As trocas dele são sorteadas. Enquanto você não tiver negociado nada com ele, quebre a mesa e coloque de novo, que ele sorteia outras. E, para sistemas de uma era mais nova, ele precisa subir de nível.

> [!SEE] jsc:abandoned_buildings, jsc:installing, jsc:mirror
