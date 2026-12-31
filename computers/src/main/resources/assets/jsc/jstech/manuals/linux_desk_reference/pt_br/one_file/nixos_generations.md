---
section: one_file
order: 301
---
# As gerações, e como voltar atrás

Quando você refaz a máquina, o NixOS guarda ela como estava e cria uma nova do lado. Então, se uma mudança der errado, dá para voltar na hora.

> [!DEFINE] Geração
> Uma das máquinas que o computador já foi: o número, o dia e tudo que o arquivo dizia naquele dia.

## Voltando pelo terminal

1. Digite nixos-rebuild list-generations e aperte [[Enter]] para ver as que existem. A que está rodando aparece marcada com current.
2. Digite sudo nixos-rebuild switch --rollback e aperte [[Enter]].

O computador volta para a geração anterior. Ele não busca nada na rede, porque tudo que uma geração antiga usa continua no disco.

Voltar não mexe no configuration.nix. Corrija o arquivo antes de refazer a máquina, senão a próxima geração sai com o mesmo erro.

## Voltando pelo menu de boot

Use este jeito quando o computador liga errado e você nem chega no terminal.

1. Ligue o computador. O menu mostra as gerações, a mais nova em cima.
2. Ande com [[Up]] e [[Down]]. Do lado da lista aparece o que muda na geração em que você está.
3. Aperte [[Enter]] para iniciar ela.

Isso vale só para esta vez. Se quiser que o computador ligue sempre com ela, aperte [[D]] antes.

## O espaço que elas ocupam

Um programa que só uma geração antiga usa continua no disco e ocupa espaço. Quando tiver certeza de que não vai voltar, apague as antigas:

1. Digite sudo nix-collect-garbage -d e aperte [[Enter]].

A geração que está rodando fica, e ele diz quanto espaço liberou. Depois disso não dá mais para voltar às outras.

```command
id: jsc:command/linux/nix-collect-garbage
```

## Se algo der errado

> [!PROBLEM] Ele diz que não há geração antes desta.
> Você já está na primeira, ou apagou as mais antigas.

> [!PROBLEM] O computador ligou com uma geração antiga, e na outra vez voltou para a nova.
> O que você escolhe no menu vale só para aquela vez. Aperte [[D]] em cima dela para ficar.

> [!SEE] jsc:nixos_configuration, jsc:boot_menu
