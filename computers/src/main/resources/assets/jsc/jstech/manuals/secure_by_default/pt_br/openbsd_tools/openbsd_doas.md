---
section: openbsd_guards
order: 413
---
# O doas, um comando como outro usuário

O doas roda um comando como outro usuário, o root a menos que -u diga outro: doas pkg_add screenfetch instala um pacote com os direitos do root, doas -u player ls lista uma pasta como player.

A sua única regra, permit persist :wheel em /etc/doas.conf, deixa o grupo wheel fazê-lo, e o root está no grupo wheel. Enquanto não há contas você é root, então o doas roda o que você lhe der.

Table: O que o doas aceita

| Digitado | O que faz |
| --- | --- |
| `doas <comando>` | Roda o comando como root. |
| `doas -u <usuário> <comando>` | Roda-o como esse usuário. |
| `doas -C /etc/doas.conf <comando>` | Diz se as regras o permitem, sem rodá-lo. |

```command
id: jsc:command/openbsd/doas
```

> [!SEE] jsc:openbsd_pf
