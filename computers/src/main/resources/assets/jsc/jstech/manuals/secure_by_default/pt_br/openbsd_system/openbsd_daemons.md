---
section: openbsd_running
order: 407
---
# Os daemons, e o rcctl

> [!DEFINE] Daemon
> Um programa que roda em segundo plano, sem uma janela própria.

O OpenBSD liga e desliga os seus daemons com um comando, o rcctl. enable e disable dizem se um daemon inicia com o sistema; start e stop agem nele agora. Seguro por padrão, um serviço que você instala vem desligado, então você o habilita antes de ele rodar.

Table: Os daemons

| Daemon | O que faz |
| --- | --- |
| `cron` | Roda as tarefas agendadas. Ligado por padrão. |
| `sshd` | Deixa outros computadores alcançarem este. |
| `pf, pflogd, syslogd` | O firewall, o seu log e o log do sistema. Sempre rodam. |
| `xenodm` | Inicia a área de trabalho, depois que uma está instalada. Desligado por padrão. |

1. Digite rcctl ls on para ver o que está ligado.
2. Digite rcctl enable xenodm para iniciar a área de trabalho com o computador daqui em diante.
3. Digite rcctl start xenodm para subi-la agora.

cron e sshd são chaves do próprio computador, então parar um o desliga de vez e iniciar um o liga. Um daemon desligado só inicia com rcctl -f start.

```command
id: jsc:command/openbsd/rcctl
```

## Se algo der errado

> [!PROBLEM] O rcctl diz que o serviço não existe.
> Digite rcctl ls all para ver os daemons que o computador tem. O xenodm só aparece com uma área de trabalho.

> [!PROBLEM] O rcctl diz para usar -f para forçar o início.
> O daemon está desligado. Digite rcctl enable e o nome dele primeiro.

> [!SEE] jsc:openbsd_desktop, jsc:processes_and_jobs
