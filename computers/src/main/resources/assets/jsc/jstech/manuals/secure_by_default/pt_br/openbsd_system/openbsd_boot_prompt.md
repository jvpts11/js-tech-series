---
section: openbsd_boot_steps
order: 404
---
# O prompt boot>

O OpenBSD liga pelo seu próprio prompt de boot. Depois do autoteste do computador, as primeiras linhas mostram o que ele encontrou, ou seja, a memória abaixo e acima de um megabyte e os discos, e depois a versão dele. Aí ele espera cinco segundos em boot>, sem mostrar contagem nenhuma, e liga o sistema sozinho.

```drawing jsc:boot_loader 97 O prompt boot>, esperando por você.
{"system":"jsc:openbsd","name":"puffy","zoom":2}
```

Aperte qualquer tecla nesses segundos, e ele fica esperando por você ({{table}}).

Table: O que o boot> aceita

| Você digita | O que ele faz |
| --- | --- |
| Enter, ou `boot` | Liga o sistema agora. |
| `reboot` | Reinicia o computador. |

O boot do OpenBSD não chega ao firmware. Para abrir a configuração do computador, reinicie e aperte a tecla dela durante o autoteste ([](jsc:firmware)).

> [!SEE] jsc:openbsd_boot_log, jsc:starting_a_computer
