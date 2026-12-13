---
section: openbsd_debugger
order: 417
---
# Quando o sistema entra em panic: o ddb

Um kernel entra em panic quando encontra algo de onde não consegue continuar: um programa que pede memória que a máquina já não tem, uma peça que falha. Onde outro sistema reinicia, o OpenBSD para no seu depurador, o ddb, e espera no prompt ddb>. Ele nunca reinicia sozinho: você lê o que aconteceu, e então o reinicia.

```drawing jsc:crash 97 O OpenBSD parado no ddb, depois que um programa pediu mais memória do que havia.
{"system":"jsc:openbsd","cause":"memory","program":"make","zoom":2}
```

> [!DEFINE] Panic
> Um kernel que para porque não consegue continuar, na hora, com o motivo na tela.

Table: O que o ddb aceita

| Comando | O que mostra |
| --- | --- |
| `show panic` | Onde o kernel parou. |
| `trace` | Onde ele estava quando parou; `bt` é o mesmo. |
| `ps` | Os processos que estavam rodando. |
| `boot reboot` | Reinicia o computador. |

1. Digite show panic, e anote a linha que ele dá.
2. Digite ps para ver que programa estava rodando.
3. Digite boot reboot para reiniciar o computador.
4. Conserte o que o panic apontou, como a memória de que a máquina precisa ([](jsc:memory)).

> [!SEE] jsc:openbsd_first_login, jsc:memory
