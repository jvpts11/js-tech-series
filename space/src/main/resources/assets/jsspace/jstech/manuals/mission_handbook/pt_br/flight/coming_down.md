---
section: flight
order: 2
icon: jsspace:heat_shield
---
# Descida

## O que é

É a parte do voo em que uma [cápsula](jsspace:capsule) ou um [módulo lunar](jsspace:lander) sai da órbita e vai até o chão, com o [computador de voo](jsspace:flight_computer) pilotando. Ela não cai em cima do ponto que você marcou, e sim em algum lugar de uma elipse em volta dele: 15.400 por 13.200 blocos só com o computador, ou metade disso com uma plataforma de guiagem no anel de instrumentos.

## Para que serve

Para pousar a tripulação na [Lua](jsspace:the_moon), em [Marte](jsspace:mars) ou de volta em casa.

## Como conseguir

O foguete só desce quando está parado na órbita baixa de um mundo e tem um pouso marcado naquele mesmo mundo, na página POUS: um ponto marcado e FIXAR apertado. Dá para fazer isso antes de lançar ou já lá em cima.

## Como usar

A {{table}} mostra o que o foguete precisa ter em cada mundo. O escudo térmico e os paraquedas já vêm na cápsula, e também no estágio de subida do módulo lunar.

Table: O que cada mundo exige

| Mundo | O ar | O que o foguete precisa ter |
| --- | --- | --- |
| Overworld | Denso | Escudo térmico e paraquedas. Nem pernas, nem propelente |
| Marte | Rarefeito | Escudo térmico e paraquedas, e pernas com propelente para os últimos 600 m/s |
| Lua | Nenhum | Pernas, e propelente para 1.700 m/s |

O computador faz tudo sozinho, na ordem dos cartões abaixo. No Overworld o ar é denso, então os paraquedas dão conta de pousar a cápsula. Em Marte o ar é fraco: os paraquedas freiam até uns 40 blocos do chão, e dali para baixo é com os motores, até as pernas encostarem. Já na Lua não tem ar nenhum, e os motores freiam o caminho inteiro. O módulo lunar solta os estágios que estão embaixo dele assim que começa a descer, e pousa sozinho no estágio de descida. E não adianta mirar numa [plataforma de pouso](jsspace:landing_platform): ela recebe estágios gastos, não cápsulas.

```card
title: Descer 1/3
[ ] Pouso: ponto marcado, FIXAR apertado
[ ] Órbita: parado sobre o mundo
[ ] Saída: uma queima sobre o ponto
```

```card
title: Descer 2/3
[ ] Entrada: caindo, brilhando no ar
[ ] Paraquedas: abrem a 150 blocos, no ar
[ ] Freio: motores acesos até as pernas
```

```card
title: Descer 3/3
[ ] Toque: pernas no chão, poeira subindo
[ ] Pousado: a marca some do mapa
```

O jogo lembra da cabine em que você pousou. Se você morrer naquele mundo sem ter uma cama lá, volta para ela, enquanto ela estiver inteira e com ar.

## O que pode dar errado

> [!WARNING]
> Sem escudo térmico, o foguete que desce pelo ar pega fogo na entrada e perde o topo. E o escudo só vale enquanto a cápsula, ou o estágio de subida do módulo, não perdeu nenhum bloco.

> [!WARNING]
> Sem paraquedas, ou sem pernas e propelente para frear, ele se espatifa e perde os blocos de baixo na explosão.

> [!PROBLEM] O foguete está na órbita e não acontece nada.
> Ou não tem pouso marcado, ou a órbita é larga demais. Marque um ponto em POUS e aperte FIXAR. Se a página mandar capturar primeiro, faça isso em TRAN ([o computador de voo](jsspace:flight_computer)).

> [!PROBLEM] Pouso retido: o pouso foi marcado em outro mundo.
> O foguete só desce no mundo que ele está orbitando. Abra POUS, que agora já mostra o mundo certo, e marque o pouso de novo.

> [!PROBLEM] Pouso retido: a tripulação não pode pousar.
> O servidor está com a opção "Pousar exige o essencial" ligada, e ela só deixa pousar onde a sua equipe conhece a atmosfera, a temperatura, a radiação, a gravidade e o relevo. Só que nada nesta versão ensina isso, e por esse motivo a opção vem desligada. Quem cuida do mundo precisa desligar ela de novo.

> [!PROBLEM] Pouso retido, e o foguete não sai da órbita.
> As regras deste mundo seguram lá em cima um foguete que ia queimar ou se espatifar. Leve um escudo térmico, ou pernas e propelente, e marque o pouso de novo.
