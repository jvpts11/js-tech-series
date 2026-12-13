---
section: openbsd_boot_steps
order: 404
---
# O prompt boot>

O OpenBSD inicia pelo seu próprio prompt de boot. Depois do autoteste do computador, as suas primeiras linhas dizem o que ele sondou (a memória abaixo de um megabyte e acima dele, os discos que achou) e a sua versão, e então ele espera em boot> por cinco segundos, sem contar, antes de iniciar o sistema sozinho.

```drawing jsc:boot_loader 97 O prompt boot>, esperando.
{"system":"jsc:openbsd","name":"puffy","zoom":2}
```

Aperte qualquer tecla nesses segundos, e ele espera por você ({{table}}).

Table: O que o boot> aceita

| Digitado | O que faz |
| --- | --- |
| Enter, ou `boot` | Inicia o sistema agora. |
| `reboot` | Reinicia o computador. |

O boot do OpenBSD não chega ao firmware: para abrir a configuração do computador, reinicie-o e aperte a tecla dela durante o autoteste ([](jsc:firmware)).

> [!SEE] jsc:openbsd_boot_log, jsc:starting_a_computer
