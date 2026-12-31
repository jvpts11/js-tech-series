---
section: the_internet
order: 140
icon: jsc:mainframe
---
# Serviços

Um serviço é um programa que o sistema inicia sozinho quando liga, e inicia de novo quando ele cai. É o que você quer para o site de um servidor, ou para um programa que escuta em uma porta: ele está sempre lá, sem ninguém precisar abrir. Cada sistema tem o seu jeito de criar um.

> [!DEFINE] Serviço
> Um programa que o sistema inicia junto com ele e mantém rodando.

Você precisa de um programa já compilado, que é um arquivo .asm no disco do servidor ([](jsc:sigma_compile)), e de um sistema que tenha serviços: Linux, um BSD ou o Frames. Os serviços da própria rede, como o Serviço de Mensagens, não precisam de nada disso: você instala, e eles já ficam rodando ([](jsc:network_services)).

Table: Como criar um serviço

| Sistema | Como |
| --- | --- |
| Linux, menos o Gentoo | um arquivo de unidade em `/etc/systemd/system`, depois `systemctl daemon-reload` e `systemctl enable --now nome` |
| Gentoo | um script em `/etc/init.d`, depois `rc-update add nome` e `rc-service nome start` |
| FreeBSD, NetBSD | um script em `/usr/local/etc/rc.d` (no NetBSD, `/etc/rc.d`), depois `service nome enable` e `service nome start` |
| OpenBSD | `rcctl enable nome` e `rcctl start nome` |
| Frames | `sc create nome binPath= C:\caminho\programa.asm start= auto`, ou a janela Serviços |

## No Linux, passo a passo

O arquivo de unidade diz qual é o programa, e quando iniciar ele de novo. Este aqui roda o site de uma loja:

```listing
[Unit]
Description=The shop's site

[Service]
ExecStart=/home/player/shop.asm
Restart=on-failure
RestartSec=2

[Install]
WantedBy=multi-user.target
```

Escreva o caminho do programa inteiro. A sua pasta, que o prompt chama de ~, é a /home/player, e o `pwd` diz em qual pasta você está.

1. Escreva ele em um editor, como `/etc/systemd/system/shop.service`.
2. Digite `systemctl daemon-reload`, para o sistema ler o arquivo novo.
3. Digite `systemctl enable --now shop`. Ele inicia agora, e daqui em diante junto com o sistema.
4. Digite `systemctl status shop`. Deu certo se a resposta mostra active (running).

Com `Restart=on-failure` ele só volta quando cai, e com `Restart=always`, sempre que termina. Um programa cai quando para em um erro, termina com um código de saída diferente de 0, é morto na marra, ou fica sem memória. Parar ele com `systemctl stop` ou `kill` não conta como queda. Se o serviço cair cinco vezes em dez segundos, o sistema desiste dele, e `systemctl status nome` mostra que ele falhou, com as últimas linhas que escreveu.

## No Gentoo

O Gentoo não tem arquivos de unidade nem systemctl. Os serviços dele são scripts, que quem lê é o OpenRC. A mesma loja, em `/etc/init.d/shop`, fica assim:

```listing
#!/sbin/openrc-run
description="The shop's site"
command="/home/player/shop.asm"
supervisor=supervise-daemon
respawn_delay=2
```

1. Escreva o script em um editor. O serviço fica com o nome do arquivo, shop.
2. Digite `rc-update add shop`, para ele iniciar junto com o sistema.
3. Digite `rc-service shop start`, para iniciar agora.
4. Digite `rc-service shop status`. Deu certo se a resposta diz iniciado.

Com `supervisor=supervise-daemon`, o programa volta sempre que termina, depois dos segundos do `respawn_delay`. Tire essa linha se o programa for para rodar uma vez só. O que você quiser passar para o programa vai em `command_args`.

## No FreeBSD e no NetBSD

Neles os serviços também são scripts, e quem lê é o rc. A mesma loja fica em `/usr/local/etc/rc.d/shop` no FreeBSD, e em `/etc/rc.d/shop` no NetBSD:

```listing
#!/bin/sh
# PROVIDE: shop
. /etc/rc.subr
name="shop"
rcvar="${name}_enable"
desc="The shop's site"
command="/usr/sbin/daemon"
command_args="-r -P /var/run/${name}.pid /home/player/shop.asm"
load_rc_config $name
run_rc_command "$1"
```

1. Escreva o script em um editor. O serviço fica com o nome que está em `name`.
2. Digite `service shop enable`, que grava shop_enable="YES" no /etc/rc.conf. Um serviço que não está ligado ali não inicia.
3. Digite `service shop start`, para iniciar agora.
4. Digite `service shop status`. Deu certo se a resposta diz que ele está rodando, e com qual processo.

O `-r` do daemon faz o programa voltar sempre que termina. Tire ele se o programa for para rodar uma vez só.

## A janela Serviços

Do Frames XP em diante, a janela Serviços lista os serviços do próprio sistema (o firewall, o agendador de tarefas, o controle remoto e o spooler de impressão) e os que foram instalados com `sc`. Escolha um deles para Iniciar, Parar ou Reiniciar. Em Propriedades você muda o tipo de inicialização, que pode ser Automático, Manual ou Desabilitado, e escolhe se ele volta quando falha.

## Se algo der errado

> [!PROBLEM] O systemctl diz que um serviço falhou.
> O programa dele caiu vezes demais seguidas. Veja as últimas linhas com `systemctl status nome`, conserte o programa e inicie de novo.

> [!PROBLEM] O serviço falha assim que inicia.
> Leia o motivo embaixo da mensagem. Quase sempre é o caminho do programa que está errado: digite `ls` com esse caminho, e escreva no arquivo o que responder.

> [!PROBLEM] O serviço não inicia junto com o sistema.
> Ele não está ativado. Rode `systemctl enable nome`, `rc-update add nome`, `service nome enable` ou `rcctl enable nome`, ou mude o tipo de inicialização para Automático.

> [!PROBLEM] O systemctl não acha o serviço que você escreveu.
> Rode `systemctl daemon-reload` depois de gravar o arquivo, e veja se o nome dele termina em .service.

> [!PROBLEM] O sc create diz que o parâmetro está incorreto.
> O binPath= pede o caminho completo do programa, com a unidade, e um espaço depois do sinal de igual.

> [!SEE] jsc:web_and_certificates, jsc:websites, jsc:firewalls
