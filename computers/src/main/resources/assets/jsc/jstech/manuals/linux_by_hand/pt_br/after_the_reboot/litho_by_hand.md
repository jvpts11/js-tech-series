---
section: after_the_reboot
order: 331
---
# O Midsoft Lithography em um sistema feito à mão

O Midsoft Lithography é o programa do computador ligado por cabo a uma Estação de Litografia, da era Legacy em diante. Ele mostra a estação e grava as máscaras que ela usa para fazer os chips ([](jsc:mask_writing)). O sistema que você montou à mão começa só com o terminal, e isso basta: digite litho, e o programa ocupa a tela inteira.

Mas antes você precisa instalar ele. Ele vem em um disquete, que você acha nas construções abandonadas da era Vintage ou compra de um Programador: coloque o disquete em uma unidade e digite install litho. Se um Mirror da sua rede tem o programa, nem precisa do disquete: é pacman -S litho no Arch Linux, ou emerge litho no Gentoo ([](jsc:programs)).

1. Coloque uma Máscara Virgem na estação.
2. Digite litho e aperte [[Enter]].
3. Escolha o tipo de chip com [[Tab]], e a máscara com as setas. Se tiver mais de uma máquina ligada, [[S]] passa para a próxima.
4. Aperte [[W]] para gravar a máscara na Máscara Virgem que está na estação.
5. Aperte [[F3]] para devolver o terminal.

Depois que você instala uma área de trabalho, ele também abre como uma janela.

```command
id: jsc:command/linux/litho
```

> [!SEE] jsc:mask_writing, jsc:lithography_stations
