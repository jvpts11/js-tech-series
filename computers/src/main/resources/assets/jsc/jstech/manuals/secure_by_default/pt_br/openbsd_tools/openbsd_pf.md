---
section: openbsd_guards
order: 412
---
# O pf, o firewall

O pf é o firewall do OpenBSD: a parte do sistema que decide o que a rede pode trazer para dentro e levar para fora. Ele está sempre rodando, e as regras dele ficam em /etc/pf.conf, uma por linha. Cada linha libera ou bloqueia alguma coisa, e quem decide é a última linha que combina com a conexão. Por isso, as regras de um sistema novo, que terminam em pass, deixam tudo passar até você escrever as suas.

```conf /etc/pf.conf
# See pf.conf(5) and /etc/examples/pf.conf

set skip on lo

block return    # block stateless traffic
pass            # establish keep-state
```

> [!DEFINE] Firewall
> O que decide, conexão por conexão, o que um computador deixa entrar da rede e o que deixa sair.

## Fechando a porta

Digamos que o seu computador serve um site, que você acessa ele por ssh, e que mais nada deve entrar:

1. Abra /etc/pf.conf num editor ([](jsc:terminal_editors)).
2. No fim do arquivo, embaixo da linha pass, escreva block in all: daí em diante nada entra, e o que sai continua passando.
3. Embaixo disso, escreva pass in proto tcp to port 22, para o ssh, e pass in proto tcp to port 80, para o site.
4. Digite pfctl -f /etc/pf.conf para carregar o arquivo. Antes disso, nada mudou.
5. Digite pfctl -sr para conferir as regras que o pf está usando.

A {{table}} mostra o que o pfctl faz.

Table: O que o pfctl faz

| Você digita | O que ele faz |
| --- | --- |
| `pfctl -f /etc/pf.conf` | Carrega as regras do arquivo no lugar das antigas. |
| `pfctl -sr` | Lista as regras que o pf está usando. |
| `pfctl -si` | Diz há quanto tempo o pf roda e o que está na tabela de estados: as conexões que ele mantém, e quantas já procurou, acrescentou e removeu. |
| `pfctl -d` | Desliga o pf, e tudo passa; `pfctl -e` liga de novo. |
| `pfctl -F all` | Apaga as regras, então tudo passa. |

```command
id: jsc:command/openbsd/pfctl
```

## Se algo der errado

> [!PROBLEM] Você escreveu uma regra e nada mudou.
> O pf só lê o arquivo quando você manda. Digite pfctl -f /etc/pf.conf.

> [!PROBLEM] O ssh para este computador responde que o tempo da conexão se esgotou.
> Uma regra está bloqueando a porta 22. Vá até o próprio computador, libere a porta e carregue o arquivo de novo.

> [!SEE] jsc:openbsd_doas, jsc:openbsd_daemons, jsc:firewalls
