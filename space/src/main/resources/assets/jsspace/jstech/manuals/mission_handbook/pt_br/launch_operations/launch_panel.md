---
section: launch_operations
order: 10
icon: jsspace:launch_panel
covers: [jsspace:launch_panel]
---
# Painel de Lançamento

## O que é

É o console LCC-1, que fica do lado da base e de onde você faz a contagem regressiva e lança o foguete. Ele encontra sozinho a plataforma móvel que estiver a até 24 blocos em volta, 8 abaixo ou 16 acima, e lê tudo do foguete que está nela. O quadro mostra GO ou NO-GO para cada coisa: veículo, propelente, braços da torre, dilúvio, tempo, tripulação, alcance e garras.

## Para que serve

Para lançar. A contagem começa em T-60, ou seja, sessenta segundos antes de o foguete ser solto, e a {{table}} mostra o que acontece no caminho.

Table: A contagem

| Tempo | O que acontece |
| --- | --- |
| T-60 | Você aperta CONTAGEM RODANDO, e ela começa |
| T-42 | Os braços da torre começam a recuar, e em T-10 já estão longe do foguete |
| T-10 | A tampa do botão LANÇAR sobe |
| T-6 | Se LANÇAR foi apertado, os motores acendem e o dilúvio cai. Se não foi, a contagem espera |
| T-0 | Os braços de fixação soltam o foguete |

Se você cancelar, os braços voltam para o foguete. E depois da ignição, em T-6, só CANCELAR funciona: os motores apagam, e a contagem recomeça de T-60 quando o dilúvio estiver cheio de novo. SEGURAR CONTAGEM, VOLTAR T-10 e o resto não respondem mais nessa hora. A contagem também aparece no [computador de voo](jsspace:flight_computer), e quem aperta LANÇAR vira o dono do foguete no voo, com a equipe dele podendo usar.

Na verdade, a contagem é da [plataforma móvel](jsspace:launcher), e não do painel. Por isso, o painel e a página de lançamento do computador de voo mostram a mesma coisa, e o que você faz num aparece no outro. Dá até para ficar sem painel nenhum, e a tripulação fazer tudo de dentro da cápsula.

## Como conseguir

No menu criativo, aba J's Space.

## Como usar

Antes de contar, planeje o voo no [computador de voo](jsspace:flight_computer), porque o destino dos estágios é decidido na decolagem. Depois clique no painel para abrir o console e mexa nos controles com o mouse, nesta ordem:

- [ ] VEÍCULO ... GO
- [ ] PROPELENTE ... GO, LOX e CH4 em 99%
- [ ] TEMPO ... GO
- [ ] DILÚVIO ... AUTO
- [ ] GARRAS ... AUTO
- [ ] Chave MESTRE ... ARMAR
- [ ] Tampa da IGNIÇÃO ... levantar
- [ ] IGNIÇÃO ... ARMAR
- [ ] CONTAGEM RODANDO ... apertar
- [ ] LANÇAR ... apertar entre T-10 e T-6

```card
title: Sair de um mundo 1/4
[ ] Saída: plataforma na base
[ ] Abastecer: LOX e CH4 em 99%
[ ] Painel: tudo em GO
```

```card
title: Sair de um mundo 2/4
[ ] Armar: MESTRE, tampa, IGNIÇÃO
[ ] T-60: CONTAGEM RODANDO
[ ] T-42: os braços recuam
```

```card
title: Sair de um mundo 3/4
[ ] T-10: a tampa sobe, aperte LANÇAR
[ ] T-6: motores acesos, dilúvio
[ ] T-0: solto, começa a subida
```

```card
title: Sair de um mundo 4/4
[ ] Estágios: os gastos se soltam
[ ] Espaço: o foguete sai do mundo
```

Na hora da ignição, fique longe: uma base sem vala de chamas e sem dilúvio explode. E se quiser dar um nome à base, clique na placa dela no console e escreva. [[Enter]] guarda o nome.

## O que pode dar errado

> [!PROBLEM] O painel mostra SEM VEÍCULO.
> Ou não tem foguete numa plataforma ao alcance dele, ou o foguete está sem plano, que ele só recebe quando sai do hangar no [transportador](jsspace:crawler). Chegue o painel mais perto, ou traga o foguete para fora.

> [!PROBLEM] CONTAGEM RODANDO não faz nada.
> Ou MESTRE ou IGNIÇÃO não estão armados, ou alguma destas coisas está em NO-GO: veículo, propelente, tempo, garras ou dilúvio. O dilúvio em AUTO fica em NO-GO enquanto a porta de serviço não tiver água e energia para um inteiro, então complete, ou desligue o DILÚVIO e confie na vala de chamas. Depois da ignição ele mostra GO, porque a água já caiu. Se a base não tem porta de serviço, aparece NENHUM, e isso não atrapalha. Já TRIPULAÇÃO e ALCANCE nunca seguram a contagem: ver se todo mundo sentou e se a base está livre é com você.

> [!PROBLEM] A contagem parou em T-6.
> Você não apertou LANÇAR a tempo. Aperte agora, e ela continua, se tudo ainda estiver em GO.

> [!PROBLEM] A contagem parou sozinha.
> Alguma coisa foi para NO-GO, chegou uma tempestade de raios ou alguém pôs MESTRE em SEGURO. Quando tudo voltar para GO, aperte CONTAGEM RODANDO. VOLTAR T-10 leva uma espera abaixo de T-10 de volta para T-10, e CANCELAR recomeça de T-60, com MESTRE em SEGURO.

> [!PROBLEM] O lançamento foi cancelado em T-6, e os motores nem acenderam.
> O foguete pesa mais neste mundo do que o primeiro estágio consegue empurrar, e este servidor não deixa acender os motores nesse caso, para você não gastar nada. Use um motor maior ou deixe o foguete mais leve. Nos servidores que deixam, ele fica parado na base, queimando o propelente à toa.

> [!PROBLEM] ABORTAR acende em T-0.
> O foguete não pôde ser solto, e o lançamento foi cancelado.

> [!PROBLEM] O foguete apagou na base, ou subiu e caiu nela.
> Ele fica lá do jeito que está, e o painel mostra que ele voltou. Conserte, encha de novo pela porta de serviço e aperte VOLTAR T-10: a contagem recomeça de T-60, e em T-0 o mesmo foguete parte outra vez.
