---
section: openbsd_guards
order: 413
---
# O doas, um comando como outro usuário

O doas roda um comando como outro usuário, que é o root, a não ser que você escolha outro com -u. Então doas pkg_add screenfetch instala um pacote com os direitos do root, e doas -u player ls lista uma pasta como player.

A única regra dele, permit persist :wheel, em /etc/doas.conf, libera isso para o grupo wheel, e o root faz parte desse grupo. Enquanto não existirem contas, você é o root, então o doas roda tudo que você pedir.

Table: O que o doas aceita

| Você digita | O que ele faz |
| --- | --- |
| `doas <comando>` | Roda o comando como root. |
| `doas -u <usuário> <comando>` | Roda o comando como esse usuário. |
| `doas -C /etc/doas.conf <comando>` | Diz se as regras permitem o comando, sem rodar ele. |

```command
id: jsc:command/openbsd/doas
```

> [!SEE] jsc:openbsd_pf
