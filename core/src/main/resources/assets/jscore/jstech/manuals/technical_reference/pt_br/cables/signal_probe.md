---
section: cables
order: 18
icon: jscore:signal_probe
covers: [jscore:signal_probe]
---
# Sonda de Sinal

## O que é

É a irmã da Sonda de Rede: um aparelho de mão que lê redstone e também os sinais que vão pelo ar, por frequência, sem fio nenhum.

![Sonda de Sinal](item:jscore:signal_probe)

## Para que serve

Para ler a redstone num fio ou num bloco, e para descobrir quais frequências chegam onde você está: de quem são, de onde vêm, se chegam bem e que valor levam. Essas frequências são de rádios, ou seja, de transmissores, receptores e relés, e quem traz isso é um mod feito em cima do J's Core. O J's Core não tem nenhum, então, sem um mod desses, a sonda só lê redstone.

A {{table}} mostra as páginas dela:

Table: As páginas da sonda

| Propriedade | Valor |
| --- | --- |
| Aqui | A força no fio que ela lê, de 0 a 15, com o pico desde que você ligou ela ali, e as frequências que chegam onde você está |
| Rádio | As mesmas frequências, com a que você escolher detalhada: o dono, de onde vem, as barras e o valor |

Cada frequência da lista mostra o seguinte:

Table: O que uma frequência mostra

| Propriedade | Valor |
| --- | --- |
| Barras | Se ela chega bem: de uma barra, no limite do alcance, até quatro, de perto. O valor chega inteiro com qualquer barra |
| Conflito | Dois transmissores do mesmo dono na mesma frequência: os receptores ficam mudos até você tirar um deles |
| Perdida | Uma frequência da sua equipe que não chega onde você está |

## Como conseguir

Ela não tem receita. Pegue na aba criativa J's Tech.

## Como usar

1. Use a sonda num bloco, seja um fio de redstone ou qualquer outro, para ler a redstone dele. Dali em diante ela continua lendo aquele bloco, mesmo com você andando por aí.
2. Agache e use a sonda num sensor que lê mais de uma coisa, como um detector, para escolher qual delas o sinal dele mostra. O nome da leitura aparece em cima da hotbar.
3. Use a sonda no ar para levantar ela e ler o visor. As teclas embaixo do visor trocam de página.
4. Para pegar um pulso rápido, fique com a sonda na mão e olhe o pico: é o sinal mais forte desde que você clicou no bloco. Se você guardar a sonda, o pico começa de novo.
5. Ande com ela para achar um lugar bom para um receptor ou um relé: cada bloco sólido no caminho tira 4 blocos do alcance do transmissor.
6. Na página do rádio, escolha uma frequência com o direcional e aperte OK. O lugar de onde ela vem fica contornado no mundo por dez segundos, e dá para ver até através das paredes.
7. HOLD congela a leitura, MOSTRAR deixa ela ao lado da mira enquanto você segura a sonda, LUZ acende o visor e LIGA liga e desliga o aparelho.

## O que pode dar errado

> [!PROBLEM] Uma frequência que você esperava não está na lista.
> O transmissor está longe demais, tem parede demais no caminho, ou o chunk dele não está carregado. As frequências da sua equipe aparecem como perdidas, e as outras nem entram na lista.

> [!PROBLEM] Ela diz que o bloco está fora de alcance.
> O chunk daquele bloco não está carregado. Chegue mais perto, ou use a sonda em outro bloco.

> [!SEE] jscore:network_probe
