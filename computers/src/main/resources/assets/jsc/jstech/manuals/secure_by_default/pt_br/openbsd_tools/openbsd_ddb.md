---
section: openbsd_debugger
order: 417
---
# Quando o sistema entra em pânico: o ddb

Um kernel entra em pânico quando topa com alguma coisa de que não tem como se recuperar: um programa que pede mais memória do que a máquina tem, ou uma peça que falha. Outro sistema reiniciaria sozinho. O OpenBSD para no depurador dele, o ddb, e fica esperando no prompt ddb>, sem nunca reiniciar por conta própria: primeiro você lê o que aconteceu, e depois você manda reiniciar.

```drawing jsc:crash 97 O OpenBSD parado no ddb, depois que um programa pediu mais memória do que havia.
{"system":"jsc:openbsd","cause":"memory","program":"make","zoom":2}
```

> [!DEFINE] Pânico
> O panic dos sistemas UNIX: quando o kernel para na hora, porque não tem como continuar, com o motivo escrito na tela.

Table: O que o ddb aceita

| Comando | O que ele mostra |
| --- | --- |
| `show panic` | O motivo da parada. |
| `trace` | Onde o kernel estava quando parou; `bt` faz a mesma coisa. |
| `ps` | Os processos que estavam rodando. |
| `boot reboot` | Reinicia o computador. |

1. Digite show panic e anote a linha que aparecer.
2. Digite ps para ver qual programa estava rodando.
3. Digite boot reboot para reiniciar o computador.
4. Resolva o que o pânico apontou, como a falta de memória ([](jsc:memory)).

> [!SEE] jsc:openbsd_first_login, jsc:memory
