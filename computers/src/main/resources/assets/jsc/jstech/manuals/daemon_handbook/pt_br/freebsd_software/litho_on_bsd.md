---
section: freebsd_software
order: 338
---
# O Midsoft Lithography nos BSDs e no UNIX

O Midsoft Lithography é o programa do computador que está ligado por cabo a uma Estação de Litografia, da era Legacy em diante. Ele mostra a estação e grava as máscaras que ela usa para expor ([](jsc:mask_writing)), então você precisa dele quando faz os próprios chips. Ele instala no FreeBSD, no OpenBSD, no UNIX System V e nos sistemas da Quince como em qualquer outro: pelo disco dele ou pelo Mirror ([](jsc:programs)).

No terminal, digite litho e ele ocupa a tela inteira: as setas e o [[Tab]] escolhem a máscara, o [[W]] grava ela na Máscara Virgem que está na estação, e o [[F3]] devolve o terminal. Numa área de trabalho ele abre como janela.

```command
id: jsc:command/freebsd/litho
```

## Se algo der errado

> [!PROBLEM] O litho não mostra nenhuma estação.
> O computador não tem uma Estação de Litografia no cabo dele. Leve um cabo periférico da Porta Periférica da estação até ele ([](jsc:lithography_stations)).

> [!SEE] jsc:mask_writing, jsc:lithography_stations
