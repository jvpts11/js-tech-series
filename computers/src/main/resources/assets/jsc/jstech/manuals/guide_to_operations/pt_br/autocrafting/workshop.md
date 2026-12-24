---
section: autocrafting
order: 150
icon: jsc:crafting_table_card
---
# O Workshop e as placas de uso pessoal

Um Computador Pessoal pode fazer o papel da sua crafting table, da sua fornalha, da sua mesa de encantamento e da sua bigorna. Para isso você precisa de duas coisas: o programa Workshop e a placa de uso pessoal do serviço que você quer, que pode ser a Placa de Crafting Table, a de Fornalha, a de Encantamento ou a de Bigorna ([](jsc:expansion_cards)). E as mesmas placas também mudam itens que estão guardados na rede, sem você precisar tirar eles de lá.

O Workshop é da Autodeck e não vem com nenhum sistema. O CD dele aparece nas construções abandonadas da era Legacy, principalmente nos escritórios de software house ([](jsc:abandoned_buildings)), e um Programador pode ter ele para vender a partir do segundo nível ([](jsc:computer_villagers)). Se o Mirror da sua rede tiver o programa, dá para instalar pelo nome, sem disco nenhum. Ele só roda em um Computador Pessoal da Legacy ou mais novo, com um sistema com janelas: Frames XP ou mais novo, um dos sistemas da Quince, ou um Linux, BSD ou UNIX com área de trabalho ([](jsc:programs)).

## Usando uma placa

1. Colocar a placa no Computador Pessoal: clique com o botão direito no gabinete para abrir a tela de montagem, e coloque a placa em um slot PCI, AGP ou PCI Express ([](jsc:assembly_screen)). Cada uma puxa 15 W da fonte de alimentação.
2. Abrir o Workshop e escolher a aba daquela placa. Quando falta a placa, a aba fica apagada e diz "sem placa".
3. Usar os seus itens como você usaria no bloco. O inventário fica em uma faixa embaixo.

Ao fechar a janela, você recebe de volta o que deixou na grade, no espaço de encantamento e na bigorna, como em uma crafting table comum. Só a Fornalha é diferente: ela continua fundindo com a janela fechada, enquanto o computador estiver ligado.

A {{table}} mostra o que tem em cada aba:

Table: O que tem em cada aba

| Aba | O que você encontra ali |
| --- | --- |
| Crafting | A grade e o resultado, para quantos mais o seu inventário dá, e os botões Craftar, Craftar tudo e Limpar grade. |
| Fornalha | O que está fundindo, quantos faltam, quantos estão prontos e a velocidade, comparada com uma fornalha. Não precisa de combustível, porque quem trabalha é o computador. |
| Encantamento | A sua experiência e as três ofertas. Clique em uma para encantar o item. Não gasta lápis-lazúli. |
| Bigorna | O item e o que vai junto com ele, um campo Nome, e o botão Pegar, para ficar com o resultado. |

Cada placa libera a aba dela no Workshop, e também um tipo de trabalho na rede:

Table: As placas de uso pessoal

| Placa | No Workshop | Ação de UPDATE |
| --- | --- | --- |
| Placa de Crafting Table | Crafta em uma grade 3x3, com as receitas do jogo. | Nenhuma: para isso a rede já tem o autocrafting. |
| Placa de Fornalha | Funde com as receitas de fornalha do jogo, sem combustível. | SMELT: funde um item guardado na rede. |
| Placa de Encantamento | Dá as três ofertas de uma mesa de encantamento com 15 estantes em volta. | ENCHANT: encanta um item. |
| Placa de Bigorna | Conserta, combina e renomeia, como a bigorna do jogo. | REPAIR, COMBINE e NAME. |

## Velocidade e custo

Quanto mais novo o computador, mais rápido a Placa de Fornalha trabalha, não importa a idade da placa.

Table: A Placa de Fornalha, por era do computador

| Era | Velocidade, em vezes uma fornalha |
| --- | --- |
| Legacy | 2 |
| Transition | 3 |
| Standard | 4 |
| Advanced e Exa | 6 |

O trabalho das placas gasta a energia do computador, e não gasta nem lápis-lazúli nem os seus níveis.

Table: Quanto custa o trabalho das placas

| Trabalho | Energia |
| --- | --- |
| Fundir | 2 kJ por item |
| Encantar | 10 kJ por nível que a mesa de encantamento cobraria |
| Consertar | 2 kJ por cada 1% de durabilidade devolvido |
| Combinar | 10 kJ por nível que a bigorna cobraria |
| Dar nome | 5 kJ |

O computador fica devendo essa energia e vai pagando conforme a reserva dele enche, e enquanto ele não paga, o próximo trabalho espera. Para aceitar uma oferta, você ainda precisa ter o nível que ela pede, como em uma mesa de encantamento, só que ela não gasta esse nível. A oferta mostra o nível e o custo, e se não houver oferta naquele espaço, aparece "sem oferta".

Um servidor pode mudar o preço em `update.cost`, no arquivo `jscomputers-server.toml`: níveis no lugar da energia (metade do que o bloco do jogo cobraria, no mínimo um), as duas coisas, ou nada.

## Mudando itens que estão na rede

Um UPDATE muda um item que está guardado na rede. Você pede pelo Computador Pessoal que tem a placa, de um destes dois jeitos:

- Na janela Rede, selecione o item e aperte Atualizar... nos detalhes dele. Abre uma janela com as abas Encantar, Fundir e Consertar ([](jsc:network_interactor)).
- Em IQL, escreva o comando, como em UPDATE iron_sword SET REPAIR ([](jsc:update_cards)).

São três passos. Primeiro, o item sai dos servidores e vai para a gaveta da placa, como em um SELECT. Depois a placa faz o trabalho dela. Por último, o resultado volta para o mesmo servidor, e o que não couber lá fica na saída da placa, que é a aba dela no Workshop.

Para consertar, a rede usa um material que esteja no armazenamento. Cada unidade recupera um quarto da durabilidade, e são usadas no máximo 4.

Se você pedir para fundir mais de uma pilha, os três passos se repetem, uma pilha por vez. E se algum passo não der certo, o item volta como estava.

O UPDATE pertence ao Computador Pessoal que pediu. Se ele desligar, perder a placa, ou se o mundo for fechado, o UPDATE é descartado, e o que a placa estava segurando fica esperando você na saída dela.

## Como fazer

As Bancadas de Eletrônica fazem as quatro placas, da Legacy em diante ([](jsc:electronics_workbench)).

```recipes
type: jsc:legacy_electronics
making: jsc:crafting_table_card
```

```recipes
type: jsc:legacy_electronics
making: jsc:furnace_card
```

```recipes
type: jsc:legacy_electronics
making: jsc:enchanting_card
```

```recipes
type: jsc:legacy_electronics
making: jsc:anvil_card
```

## Se algo der errado

> [!PROBLEM] A grade não faz nada.
> Preencha com uma receita que exista no jogo.

> [!PROBLEM] A tela diz "Níveis insuficientes para essa oferta".
> Junte os níveis que a oferta pede, ou escolha uma mais baixa.

> [!PROBLEM] O Workshop diz "O computador ainda está puxando a energia do último trabalho".
> Espere a reserva do computador encher, ou leve mais energia até ele.

> [!PROBLEM] A tela diz "só as placas do próprio Computador Pessoal mudam itens para a rede".
> Faça o pedido em um Computador Pessoal que tenha a placa.

> [!PROBLEM] A tela diz "este computador não tem", e o nome da placa.
> Coloque essa placa no Computador Pessoal.

> [!PROBLEM] A tela diz "alguém precisa pedir: a placa faz o trabalho para essa pessoa, como ela faria no bloco".
> O pedido tem que partir de um jogador, porque a placa encanta e usa a bigorna no lugar dele.

> [!PROBLEM] A tela mostra o nome do item e diz "não funde".
> O jogo não tem receita de fornalha para ele. Escolha um item que uma fornalha aceite.

> [!PROBLEM] A tela mostra o nome do item e diz "não aceita encantamento".
> Escolha um item que possa ser encantado.

> [!PROBLEM] A tela mostra o nome do item e diz "não está gasto".
> Só dá para consertar um item que perdeu durabilidade.

> [!PROBLEM] A tela diz "a rede não guarda nada que conserte", e o nome do item.
> Guarde na rede um material que conserte esse item.

> [!PROBLEM] A tela diz "a placa não conseguiu fazer isso com", o nome do item e o motivo: nada a mudar, caro demais ou níveis de menos.
> Confira o item, e veja se quem pediu tem os níveis necessários.

> [!PROBLEM] A tela diz "a rede não estava guardando", e o nome do item.
> Coloque o item no armazenamento da rede e peça de novo.

> [!PROBLEM] A tela diz que os encantamentos oferecidos mudaram antes de o item ser trabalhado.
> Olhe as ofertas de novo e escolha uma.

> [!PROBLEM] A tela diz "quem pediu não estava aqui".
> Peça de novo, e fique no mundo até o trabalho terminar.

> [!SEE] jsc:expansion_cards, jsc:operations_catalogue, jsc:personal_computers, jsc:when_a_craft_goes_wrong
