---
section: mod_integrations
order: 164
---
# O Gerenciador de Contraptions

O Gerenciador de Contraptions mostra tudo o que é seu e se move: navios, trens, guindastes, tuneladoras. Ele descobre o que cada um leva a bordo, deixa você comandar isso por um painel que você mesmo monta e guarda regras que trabalham quando você não está por perto.

> [!DEFINE] Gerenciador de Contraptions
> Um programa que lista o que se move ao alcance da rede, mostra o que há a bordo de cada coisa e comanda.

> [!DEFINE] Casco
> Os blocos de uma contraption que não fazem nada sozinhos: tábuas, lã, vidro. O programa deixa todos eles fora da lista.

Ele conhece as contraptions e os trens do Create, os navios do Create Aeronautics e as estruturas móveis do próprio J's Core. Você não precisa de nenhum desses mods para instalá-lo ([](jsc:create)).

## Do que ele precisa

1. Um computador na rede, com um sistema de janelas do Legacy ou mais novo, e o programa instalado nele ([](jsc:programs)).
2. O Mainframe da rede ligado.
3. Alguma coisa a bordo que esteja na mesma rede: um computador com placa Wi-Fi, ao alcance de um ponto de acesso ([](jsc:wireless)).
4. Para cada coisa que você quer comandar, uma Interface de Redstone ou uma Interface Rotacional a bordo, ligada a um computador a bordo por um Cabo Periférico e com um nome digitado na tela dela.

Deu certo quando a contraption aparece em AO ALCANCE, com um pontinho ao lado do estado.

## A bordo

Escolha uma contraption à esquerda. A página A bordo a desenha bloco por bloco: arraste para girar e use a roda do mouse para chegar mais perto. Um trem aparece um vagão por vez. Os números no desenho são as coisas da lista ao lado.

A {{table}} mostra o que ele lista.

Table: O que aparece a bordo

| Coisa | O que mostra |
| --- | --- |
| Computador | O sistema, e se está ligado. |
| Interface de Redstone | O sinal que ela dá, de 0 a 15. |
| Interface Rotacional | A velocidade em que ela gira o eixo, em RPM. |
| Porão | Quantos itens os baús e barris a bordo guardam, somados. |

Clique numa coisa para ajustá-la, embaixo da lista. Um sinal tem quinze passos, e um eixo tem Ré, Parar e Avante. Renomear dá um nome próprio a ela. Embaixo do desenho você lê a altura, a velocidade, o rumo e o que ela carrega. Se ela gira no lugar, como as velas de um moinho num rolamento, a velocidade é a do giro, em RPM. A barra da rede cinética precisa de uma Interface Rotacional a bordo para ter o que ler.

Parar tudo, no alto, zera todos os sinais e todos os eixos a bordo.

## Controles

A página Controles é um painel que você monta. Arraste uma coisa da lista A bordo até a palavra Controles, ou escolha a coisa e clique em Pôr no painel. Um sinal pode ser uma alavanca de quinze passos ou um interruptor, e um eixo é um mostrador.

Clique em Editar para trocar o tipo de um cartão ou tirá-lo dali. Quem guarda o painel é a rede, então todo mundo que abrir o programa vê o mesmo. Ao lado dos cartões ficam a altura dos últimos dez minutos, para o que voa, e as regras.

## Regras

Uma regra ajusta as coisas sozinha: quando uma coisa acontece, ela faz outra.

1. Clique em Nova regra.
2. Escolha o que ela observa: a altura, a velocidade, o estresse da rede cinética, o quanto o porão está cheio ou uma coisa a bordo.
3. Escolha abaixo de, acima de ou igual a, e o número.
4. Escolha o que ela ajusta e para quanto. Uma regra pode ajustar até três coisas.

Por exemplo, "quando a altura estiver abaixo de 60, pôr Queimador em 12" faz o navio voltar a subir. A regra age uma vez só, no momento em que aquilo passa a valer. Ela só age de novo depois que deixar de valer. O interruptor ao lado a desliga sem apagá-la.

O Mainframe guarda as regras e cuida delas uma vez por segundo, enquanto a contraption estiver ao alcance. Um navio que voa para fora do alcance da rede fica por conta própria. Para isso existe Escrever em Sigma: ele salva as regras como um script que você roda no computador de bordo ([](jsc:book_of_sigma)).

> [!NOTE]
> Ele não pilota. Ele ajusta o que tem nome a bordo, e as regras não fazem mais do que isso. Para onde o trem vai continua sendo assunto do itinerário dele.

## Se algo der errado

> [!PROBLEM] Meu navio não aparece na lista.
> Nenhum computador a bordo está nesta rede. Ponha uma placa Wi-Fi num deles, entre no Wi-Fi da rede pela área de trabalho e fique ao alcance de um ponto de acesso.

> [!PROBLEM] Ele está em FORA DE ALCANCE.
> Já esteve aqui e agora está longe demais de um ponto de acesso, ou os chunks dele não estão carregados. O programa diz quando o viu pela última vez.

> [!PROBLEM] Meu queimador não está entre as coisas a bordo.
> O queimador em si é casco. Encoste uma Interface de Redstone nele, ligue-a a um computador a bordo com um Cabo Periférico e dê um nome a ela.

> [!PROBLEM] Uma regra não faz nada.
> O interruptor dela está desligado, ou o que ela observa já valia antes de você escrevê-la. Ela age quando isso muda.

> [!PROBLEM] A barra da rede cinética está vazia.
> Não há nenhuma Interface Rotacional a bordo. Uma em READ já basta ([](jsc:create)).

> [!SEE] jsc:create, jsc:wireless, jsc:the_network
