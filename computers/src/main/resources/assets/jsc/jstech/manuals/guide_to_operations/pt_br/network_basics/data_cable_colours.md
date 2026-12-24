---
section: network_basics
order: 98
icon: jsc:gigabit_cable
---
# Cores e faixas dos cabos

Um bloco de cabos tem lugar para até nove fios, e cada fio pode ser tingido. As faixas servem para várias linhas dividirem o mesmo bloco, e as cores servem para separar dois trechos da mesma linha que passam lado a lado.

As nove faixas ficam em uma grade de três por três. Como cada linha tem a faixa dela, um cabo de dados, um periférico e um de crafting podem passar pelo mesmo bloco sem se ligar um ao outro ({{table}}).

Table: A faixa de cada linha

| Linha | Faixa |
| --- | --- |
| Acesso | Em cima, à esquerda |
| Backbone | Em cima, no meio |
| Alta computação | Meio |
| Longa distância | Meio, sozinha no bloco |
| Crafting | Direita |
| Periférico | Meio, à esquerda |

A faixa é a mesma em qualquer era, então não dá para colocar dois cabos de acesso, ou dois de backbone, no mesmo bloco.

Para tingir um fio, olhe para ele e use um corante. Valem as dezesseis cores do jogo, cada fio gasta um corante, e os outros fios do bloco continuam como estavam.

A cor fica no fio enquanto ele estiver no bloco. Se você quebrar esse fio, o cabo volta para o seu inventário sem cor, e vai continuar sem cor quando você colocar ele de novo.

Dois fios da mesma linha e da mesma era se ligam quando as cores combinam: ou são iguais, ou um deles está sem cor. Isso quer dizer que um fio sem cor se liga a todos, e que dois fios de cores diferentes se ignoram. Já fios de linhas ou eras diferentes nunca se ligam, não importa a cor. Só tome cuidado com roteadores e repetidores: eles aceitam fios de qualquer cor, então duas cores que chegam no mesmo aparelho viram uma rede só.

E para que serve isso, na prática? Imagine os cabos de duas redes passando pela mesma parede. Tingindo todos os fios de uma de vermelho e todos os da outra de azul, elas passam encostadas uma na outra sem virar uma rede só.

> [!DEFINE] Faixa
> O lugar de um fio dentro de um bloco de cabos. É por causa das faixas que várias linhas cabem em um bloco só.

## Se algo der errado

> [!PROBLEM] Dois cabos lado a lado não se ligam.
> Ou são de linhas ou eras diferentes, ou estão tingidos de cores que não combinam. Olhe os dois: deixe as cores iguais, ou deixe os dois sem cor.

> [!PROBLEM] Você separou dois trechos por cor, mas eles continuam sendo uma rede só.
> Ou sobrou um fio sem cor ligando os dois, ou eles chegam no mesmo roteador ou repetidor. Tinja todos os fios dos dois trechos e use um roteador para cada um.
