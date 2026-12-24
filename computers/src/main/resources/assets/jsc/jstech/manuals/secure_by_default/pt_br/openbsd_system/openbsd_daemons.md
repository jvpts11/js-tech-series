---
section: openbsd_running
order: 407
---
# Os daemons, e o rcctl

> [!DEFINE] Daemon
> Um programa que roda em segundo plano, sem janela própria.

O OpenBSD liga e desliga os daemons dele com um comando só, o rcctl. Com enable e disable, você decide se um daemon liga junto com o sistema, e com start e stop, você mexe nele agora. Como tudo aqui é seguro por padrão, um serviço que você instala vem desligado, e só roda depois que você habilitar.

Table: Os daemons

| Daemon | O que ele faz |
| --- | --- |
| `cron` | Roda as tarefas agendadas. Vem ligado. |
| `sshd` | Deixa outros computadores acessarem este. |
| `pf, pflogd, syslogd` | O firewall, o log dele e o log do sistema. Estão sempre rodando. |
| `xenodm` | Abre a área de trabalho, depois que você instala uma. Vem desligado. |

1. Digite rcctl ls on para ver o que está ligado.
2. Digite rcctl enable xenodm para a área de trabalho abrir com o computador daqui em diante.
3. Digite rcctl start xenodm para abrir ela agora mesmo.

O cron e o sshd são chaves do próprio computador, então parar um deles desliga de vez, e iniciar liga de vez. Já um daemon desligado só inicia com rcctl -f start.

```command
id: jsc:command/openbsd/rcctl
```

## Se algo der errado

> [!PROBLEM] O rcctl diz que o serviço não existe.
> Digite rcctl ls all para ver os daemons que o computador tem. O xenodm só aparece quando há uma área de trabalho instalada.

> [!PROBLEM] O rcctl diz que é preciso -f para forçar o início.
> O daemon está desligado. Digite primeiro rcctl enable e o nome dele.

> [!SEE] jsc:openbsd_desktop, jsc:processes_and_jobs
