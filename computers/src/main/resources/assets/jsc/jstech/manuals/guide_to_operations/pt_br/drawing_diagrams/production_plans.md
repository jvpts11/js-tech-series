---
section: drawing_diagrams
order: 701
---
# Planos de produção

Um plano de produção responde à pergunta que toda fábrica faz: de quantas máquinas eu preciso? Você diz o que quer e com que rapidez, e o Visual Paradox ([](jsc:visual_paradox)) conta as máquinas, o que precisa chegar até elas e o que sobra. Depois ele pode pôr as receitas nas suas máquinas sozinho.

> [!DEFINE] Meta
> Uma coisa que você quer que seja feita, e quantas por minuto.

> [!DEFINE] Passo
> Um tipo de máquina com uma receita, ou uma bancada.

> [!DEFINE] Depósito
> De onde uma coisa vem, ou para onde vai o que sobra. O programa desenha sozinho os depósitos de que o plano precisa.

```drawing jsc:desktop 97 Um plano para 256 trilhos por minuto: oito altos-fornos e uma bancada para o resto.
{"system":"jsc:frames_11","windows":[{"program":"jsc:visual_paradox","x":4,"y":3,"w":504,"h":311,"example":"railway,have"}]}
```

## O primeiro plano

1. Na primeira página, aperte Produção.
2. Aperte Meta, digite o nome da coisa e aperte [[Enter]]. O passo que a faz aparece desenhado ao lado.
3. Escolha a meta e digite no painel quantas você quer por minuto.
4. Escolha um depósito e aperte uma receita em Fazer aqui, para fazer essa coisa também. Repita até que só venha de depósito o que você minera ou planta.
5. Não deixe nada escolhido e leia o painel: o que o plano faz, o que ele gasta e as máquinas.

Deu certo quando o pé da janela diz que tudo fecha. As máquinas que você tem aparecem ao lado das que você precisa, em vermelho onde faltam.

Com o JEI ou o EMI instalado há outro jeito de pôr um passo: deixe o plano na frente, abra uma receita e aperte o botão de mais dela ([](jsc:jei_and_emi)). O Planejador de Crafting também entrega um craft como plano, pelo botão Diagrama ([](jsc:craft_planner)).

## Quanto tempo um passo leva

Um passo segue o tempo que a receita diz. No painel você escolhe outro, e a {{table}} compara os três.

Table: Os três tempos de um passo

| Tempo | De onde ele vem |
| --- | --- |
| O da receita | O que a receita diz. Uma receita de outro mod que não diz nada conta como 10 segundos. |
| Medido | O que as últimas 40 vezes levaram nas suas máquinas, com os seus upgrades e os seus canos. |
| O meu | O que você digitar. |

Medir agora pede uma vez à rede e marca o tempo. Use com máquinas de outros mods, sobre as quais ninguém mais sabe dizer.

## O que nenhuma receita conta

Passo livre serve para o que um jogador faz, como quebrar minério ou trocar com um aldeão, e para tudo o que nenhuma receita explica. Você diz o que entra, o que sai, quanto demora e de quantas em quantas vezes dá certo.

Um plano inteiro pode ser um passo de outro: Plano, depois Outro plano como passo. O plano maior pede ao menor o que precisa.

Uma meta também pode ler o número dela numa tabela do seu banco de dados. Escolha a meta, marque De uma tabela e diga em quantos minutos tem que estar pronto. Quando os pedidos da tabela mudam, o plano muda junto.

## Mais de um jeito de fazer

Jeitos põe até três planos lado a lado: com tudo construído, com a coisa que falta vinda de uma rede federada ou feita por outra receita, e só com as máquinas que você tem. Escolha o que importa mais e aperte Usar este.

## Mandar trabalhar

Enviar põe o plano na sua rede. As máquinas precisam de uma Interface de Crafting ([](jsc:crafting_interfaces)).

1. Aperte Enviar. Cada receita tem uma linha, com as máquinas encontradas e o Computador de Crafting que manda nelas.
2. Deixe marcado Carregar máquinas novas quando aparecerem, e a máquina que você puser depois recebe a receita assim que tiver uma interface.
3. Diga quando cada job começa e para. Ele crafta abaixo do primeiro número, até o segundo.
4. Escolha começar com o que você tem ou esperar as máquinas que faltam.
5. Aperte Enviar.

Nenhuma receita que você já tem é tirada. Como arquivos .craft escreve as receitas no disco do computador em vez disso, para levar num pen drive ([](jsc:crafting_manager)).

## Construir o que falta

Construir mostra cada bloco das máquinas que faltam, quanto a rede tem de cada um e no que o resto dá em matéria-prima. Craftar tudo manda a rede craftar todos e trazer para o computador. Se você marcar, o programa também desenha onde eles vão, para o Projetor de Estruturas.

## Ver funcionando

Ao vivo compara o plano com o que as suas máquinas fizeram nos últimos dez minutos. O passo que segura os outros fica em vermelho, com o que ajudaria: quantas máquinas a mais, ou quanto buscar.

```drawing jsc:desktop 97 O mesmo plano trabalhando. Três altos-fornos não dão conta do que se pediu a oito.
{"system":"jsc:frames_11","windows":[{"program":"jsc:visual_paradox","x":4,"y":3,"w":504,"h":311,"example":"railway,live"}]}
```

## Se algo der errado

> [!PROBLEM] O pé da janela diz que ele gasta mais do que faz.
> Dois passos se alimentam um ao outro e perdem um pouco a cada volta. Traga uma parte de um depósito.

> [!PROBLEM] O Enviar não encontra máquina nenhuma.
> A máquina não tem uma Interface de Crafting encostada, ou o cabo dela não chega a um Computador de Crafting ([](jsc:crafting_interfaces)).

> [!PROBLEM] Um passo diz que falta um roteador para uma entrada.
> A interface não alcança a face por onde essa coisa entra. Ponha um Roteador de Entrada ali ([](jsc:input_routers_and_receiving_buses)).

> [!PROBLEM] O Ao vivo não mostra nada.
> Nada foi feito nos últimos dez minutos, ou o plano não foi enviado. Envie, ou peça um craft.

> [!SEE] jsc:visual_paradox, jsc:craft_planner, jsc:patterns, jsc:autodeckcad
