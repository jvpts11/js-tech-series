---
section: launch_operations
order: 7
icon: jsspace:crawler_engine
covers: [jsspace:crawler_cab, jsspace:crawler_deck, jsspace:crawler_engine, jsspace:crawler_track, jsspace:leveling_jack]
---
# Transportador

## O que é

O Transportador é um veículo de esteiras, enorme e lento, que carrega a [plataforma móvel](jsspace:launcher) com o foguete em cima, do hangar até a base. O corpo dele tem quinze blocos de comprimento por onze de largura, com o Motor do Transportador no meio e o Convés do Transportador em volta. Em cada canto fica um conjunto de rodagem de quatro por dois blocos, com Esteiras do Transportador no chão e Macacos de Nivelamento em cima. E em dois cantos opostos, para fora do corpo, fica uma Cabine do Transportador, de dois blocos de lado e dois de altura.

## Para que serve

Para tirar o foguete do prédio onde ele foi montado. O transportador levanta a plataforma dos pedestais, anda até a ponta mais longe do caminho dele a 0,45 bloco por segundo, põe ela no chão e volta a 0,9. Se estiver vazio, só vai até a outra ponta e fica por lá. As Portas do Hangar que estiverem no caminho abrem para ele passar e fecham quando a viagem termina.

É nessa viagem que o [computador de voo](jsspace:flight_computer) recebe o plano do foguete. Por isso, um foguete que não saiu em cima do transportador não dá para planejar nem lançar.

## Como conseguir

No menu criativo, aba J's Space. Ele não gasta combustível nem energia.

## Como usar

```multiblock
id: jsspace:crawler_transporter
caption: O Transportador, pronto
height: 100
```

1. Faça o caminho dele: uma faixa de cascalho embaixo das esteiras de cada lado, de até 1.024 blocos, terminando onde ele deve parar. O caminho precisa ser reto e plano.
2. Monte o transportador em cima do caminho, seguindo o fantasma de um [Projetor de Estruturas](jscore:structure_projector), ou use um [Construtor de Multiblocos](jscore:multiblock_builder) no projetor. Quando está tudo no lugar, o motor percebe e forma ele.
3. Para buscar um foguete, o transportador deve estar embaixo do deck da plataforma, bem no centro e na mesma direção.
4. Clique numa cabine. Ele levanta a plataforma e sai andando sozinho.

Carregado, ele leva quase quatro minutos para andar cem blocos, então não faça a base mais longe do que precisa.

## O que pode dar errado

> [!PROBLEM] A cabine diz que o transportador não está inteiro.
> Falta uma esteira, um macaco, um pedaço do convés ou uma cabine em volta do motor.

> [!PROBLEM] A cabine diz que não há caminho a seguir.
> Ponha cascalho embaixo de todas as esteiras, na direção do comprimento do transportador.

> [!PROBLEM] A cabine diz que o caminho está bloqueado num lugar.
> Tem alguma coisa na frente do transportador, da plataforma ou do foguete, e só as Portas do Hangar abrem para ele. Os três números são as coordenadas do lugar: tire o que estiver lá e use a cabine de novo.

> [!PROBLEM] A cabine diz que o foguete não está pronto, ou não tem computador de voo.
> Termine o foguete no hangar, com o Computador de Voo dele.
