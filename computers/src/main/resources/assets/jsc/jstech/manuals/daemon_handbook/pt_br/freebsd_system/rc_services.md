---
section: freebsd_system
order: 335
---
# Serviços no boot: cron e sshd

Um serviço é um programa que roda em segundo plano, sem janela. O FreeBSD pergunta sobre dois deles, no instalador e a cada boot: o cron, que roda tarefas agendadas, e o sshd, que deixa outros computadores entrarem neste.

> [!DEFINE] Serviço
> Um programa que roda em segundo plano, como o cron, para tarefas agendadas, ou o sshd, para acesso remoto.

> [!DEFINE] rc
> Os scripts que o FreeBSD roda ao ligar. Eles leem as configurações para saber quais serviços iniciar.

Table: Os dois serviços

| Serviço | Configuração | O que faz |
| --- | --- | --- |
| `cron` | `cron` | Roda as tarefas agendadas. Vem ligado. |
| `sshd` | `remote` | Deixa outros computadores entrarem neste. |

O serviço sshd e a configuração remote são a mesma coisa: ligar o remote faz o sshd iniciar no boot, e a caixa sshd do instalador muda essa mesma configuração. Como ela não vem marcada, um computador instalado pelo bsdinstall começa com o remote desligado, a não ser que você marque.

Já um computador que não passou pelo bsdinstall começa com o remote ligado.

## Mudando com o config

As duas você muda com o comando config. Os valores são on e off, e true e false também funcionam.

1. Digite config para ver as configurações.
2. Digite config cron on para ligar o cron.
3. Digite config cron off para desligar o cron.
4. Digite config remote on para deixar outros computadores entrarem neste.
5. Digite config remote off para recusar.

Quando dá certo, ele responde com o nome da configuração, como "cron definido". Digitar só config mostra as duas, uma por linha.

A {{table}} mostra essas linhas.

```table
{"caption": "As linhas do config", "heads": ["Linha", "O que significa"], "rows": [[{"literal": "remote  on (outros computadores podem executar programas aqui)"}, {"words": "O remote está ligado."}], [{"literal": "cron  on"}, {"words": "O cron, que aparece como on ou off."}]]}
```

```text
{"text": "Sem um valor, config cron responde \"uso: config <chave> <valor>  (ou 'config' para listar)\". Um valor que não é on nem off é recusado com \"configuração desconhecida: cron\". O nome está certo, o que está errado é o valor."}
```

## O arquivo rc.conf

Os scripts rc leem o /etc/rc.conf no boot. Quem escreve esse arquivo é o FreeBSD, a partir das suas configurações, então mude o cron e o sshd pelo config. Ele tem estas linhas:

```conf rc.conf
hostname="<hostname>"
ifconfig_em0="DHCP"
cron_enable="YES"
sshd_enable="NO"
dumpdev="AUTO"
```

A linha ifconfig_em0 só aparece quando o computador está numa rede. As do cron e do sshd dizem YES ou NO conforme as duas configurações.

## O comando service, e serviços seus

O service -l lista todos os scripts que existem, e o service -e só os que iniciam com o sistema. Um programa seu também pode ser um serviço: coloque o script dele em /usr/local/etc/rc.d, e o service com o nome dele e enable liga ele no rc.conf ([](jsc:services)). Depois disso, start, stop, restart e status funcionam nele.

## O que muda de verdade

Com o cron desligado, as tarefas agendadas ficam esperando. Uma tarefa que você mandou para segundo plano com & continua rodando do mesmo jeito. Com o remote desligado, este computador recusa quem tenta entrar nele pela rede.

## Se algo der errado

> [!PROBLEM] O sshd não iniciou depois da instalação.
> A caixa sshd ficou desmarcada. Digite config remote on.

> [!PROBLEM] As tarefas agendadas não rodam.
> O cron está desligado. Digite config cron on.

> [!PROBLEM] Outros computadores não conseguem rodar programas aqui.
> O remote está desligado. Digite config remote on.

> [!PROBLEM] O computador responde "configuração desconhecida: cron".
> O valor não era on nem off. Use config cron on ou config cron off.

> [!SEE] jsc:processes_and_jobs, jsc:system_commands, jsc:bsdinstall
