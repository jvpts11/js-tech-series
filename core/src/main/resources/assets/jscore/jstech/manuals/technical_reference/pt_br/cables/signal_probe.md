---
section: cables
order: 18
icon: jscore:signal_probe
covers: [jscore:signal_probe]
---
# Sonda de Sinal

## O que é

Um instrumento de mão da família da sonda de rede, para o redstone e para os sinais enviados sem fio por frequência.

![Sonda de Sinal](item:jscore:signal_probe)

## Para que serve

Ler o redstone num fio e descobrir quais frequências se ouvem onde você está: de quem são, de onde vêm, com que qualidade chegam e o que levam.

A {{table}} mostra suas páginas:

Table: Suas páginas

| Propriedade | Valor |
| --- | --- |
| Aqui | A força no fio que ela lê, de 15, com o pico desde que você a ligou, e as frequências ouvidas onde você está |
| Rádio | As frequências de novo, uma escolhida e contada por inteiro: o dono, de onde vem, as barras e o valor |

Cada frequência que a sonda lista mostra estes dados:

Table: O que uma frequência mostra

| Propriedade | Valor |
| --- | --- |
| Barras | Com que qualidade chega, de uma barra na borda do alcance a quatro de perto; o valor chega inteiro com qualquer barra |
| Conflito | Dois transmissores de um mesmo dono numa mesma frequência: os receptores não soltam nada até que um seja tirado |
| Perdida | Uma frequência da sua equipe que não se ouve onde você está |

## Como conseguir

Pegue-a na aba criativa J's Tech.

## Como usar

1. Use-a num bloco, um fio de redstone ou qualquer outro, para ler o redstone nele.
2. Use-a no ar para erguê-la e ler o visor; as teclas sob o visor viram as páginas.
3. Ande com ela para achar onde um receptor ou um relé vai ouvir bem uma frequência: cada bloco sólido no caminho encurta o alcance do transmissor.
4. Na página do rádio, escolha uma frequência com o direcional e aperte OK: de onde ela vem fica contornado no mundo, através das paredes, por dez segundos.
5. HOLD congela a leitura, MOSTRAR a põe ao lado da mira enquanto você a segura, LUZ acende o visor e LIGA desliga a sonda.

## O que pode dar errado

> [!PROBLEM] Uma frequência que você espera não aparece na lista.
> O transmissor está longe demais, atrás de parede demais, ou o chunk dele não está carregado; as frequências da sua equipe aparecem como perdidas, as outras nem são listadas.
