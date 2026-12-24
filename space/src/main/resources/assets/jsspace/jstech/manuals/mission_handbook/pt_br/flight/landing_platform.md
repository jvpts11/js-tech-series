---
section: flight
order: 3
icon: jsspace:landing_platform
covers: [jsspace:landing_pad, jsspace:landing_platform]
---
# Plataforma de Pouso

## O que é

A Plataforma de Pouso é o lugar para onde os estágios do seu foguete voltam. Em vez de cair em qualquer canto, o estágio que já fez a parte dele volta voando e pousa de pé nela, como os foguetes de verdade fazem hoje. Ela é um quadrado de Lajes de Pouso com um terminal bem no meio.

## Para que serve

Um estágio que cai vira [destroços](jsspace:rocket_wreckage), e você perde tudo o que montou nele. Com a plataforma, ele volta inteiro.

## Como conseguir

No menu criativo, aba J's Space. O terminal é o bloco que se chama Plataforma de Pouso.

## Como usar

```multiblock
id: jsspace:landing_platform_small
caption: A Plataforma de Pouso para estágios de três, pronta
height: 80
```

```multiblock
id: jsspace:landing_platform_large
caption: A Plataforma de Pouso para estágios de cinco, pronta
height: 80
```

Antes de lançar, você deve:

1. Montar um quadrado de Lajes de Pouso com a Plataforma de Pouso no meio: 9 por 9 blocos para estágios de até 3 blocos de largura, ou 15 por 15 para os de até 5. Ela se forma sozinha quando o quadrado fica completo. Se quiser ajuda, um [Projetor de Estruturas](jscore:structure_projector) mostra os dois tamanhos, e um [Construtor de Multiblocos](jscore:multiblock_builder) usado nele monta tudo para você.
2. Colocar pernas de pouso e um motor no estágio que vai voltar. Não precisa guardar propelente para a volta.
3. Dizer ao foguete onde pousar: na página EST do [computador de voo](jsspace:flight_computer), escolha o estágio à esquerda e aperte PLAT. Ele pega a plataforma mais próxima deste mundo que você ou a sua equipe podem usar e em que o estágio cabe, e PLAT + passa para a seguinte. A página mostra o número dela, a largura, a distância e se está LIVRE.

Depois é só lançar. Quando o estágio se solta, ele voa de volta bem alto, para em cima da plataforma e desce reto com o motor até tocar no meio. Já os boosters não têm pernas, então esses nunca voltam: eles caem numa zona de 250 blocos em volta da base.

Você também pode montar a plataforma numa balsa ou barcaça. Aí ela vira uma plataforma flutuante, e o estágio acha ela onde quer que esteja. A tela do terminal mostra que ela está esperando enquanto está livre, e trabalhando enquanto segura um estágio.

## O que pode dar errado

> [!PROBLEM] PLAT não faz nada.
> Ou o estágio está sem pernas de pouso ou sem motor, ou nenhuma plataforma que você pode usar é grande o bastante. O lado dela precisa ter três vezes a largura do estágio.

> [!PROBLEM] O estágio caiu em vez de pousar.
> A plataforma já estava com outro estágio em cima, não estava formada ou fica em outro mundo. Ela só segura um por vez, e fica livre alguns segundos depois que você tira aquele de lá.

> [!PROBLEM] EST mostra que a plataforma SUMIU.
> Ela foi desfeita ou quebrada. Complete ela de novo, ou mande o estágio para outra.
