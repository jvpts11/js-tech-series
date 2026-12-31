---
section: shell_commands
order: 253
---
# Informações da máquina e do sistema

Estes comandos falam do computador em que você está: que sistema ele roda, como ele se chama, como ele está e como está configurado. Todo sistema Unix já vem com eles, então não precisa instalar nada. Use quando sentar num computador que não conhece, ou quando entrar em um pela rede e quiser ter certeza de qual é.

O uname -a diz o sistema e o kernel dele, e o hostname, o nome do computador. O status diz se ele está ligado, quanto trabalho ele aguenta e se está numa rede. O date dá o dia e a hora do mundo, que é o relógio dos trabalhos agendados. E o uptime diz há quanto tempo o computador está ligado desde a última vez que começou, e a carga dele: quantos dos processadores os programas estão ocupando.

```command
id: jsc:command/linux/uname
```

```command
id: jsc:command/linux/hostname
```

```command
id: jsc:command/linux/date
```

```command
id: jsc:command/linux/uptime
```

```command
id: jsc:command/linux/status
```

Num Linux, o hostnamectl mostra numa tela só o nome do computador, o sistema, o kernel e o processador, e hostnamectl set-hostname workshop-pc dá outro nome a ele. O Gentoo não tem hostnamectl, porque inicia os serviços de outro jeito. Lá, o hostname faz a mesma coisa.

```command
id: jsc:command/linux/hostnamectl
```

## Mudando uma configuração com o config

O config sozinho lista as configurações do computador, cada uma com o valor atual. Com uma chave e um valor ele muda uma, como em config darkmode on. O programa Configurações da área de trabalho mexe nas mesmas, só que numa janela ([](jsc:this_pc_and_desktop_tools)).

A {{table}} mostra as que você mais vai usar.

Table: Algumas configurações do config

| Configuração | O que recebe |
| --- | --- |
| `hostname` | O nome pelo qual a rede conhece o computador, que é o que o prompt mostra: letras minúsculas, algarismos e hífens. O comando hostname muda ele, e escrever o nome novo em /etc/hostname também. |
| `name` | Um nome livre, para você saber qual computador é, como PC da Oficina. |
| `netshare` | Quanto do disco do sistema a rede pode ler, um número de 0 a 1000, em milésimos: 500 é a metade ([](jsc:local_storage)). |
| `share` | Uma pasta para abrir aos outros computadores, com read ou write depois dela ([](jsc:shared_folders)). |
| `clock` | 12h ou 24h. |
| `volume` | O som, em porcentagem. |
| `cron` | on ou off: se o computador roda as linhas agendadas ([](jsc:processes_and_jobs)). |

```command
id: jsc:command/linux/config
```

## Reiniciar, e ver o que está ligado

O reboot reinicia o computador. Com --firmware ele abre o Setup do [firmware](jsc:firmware) no lugar do sistema, e é lá que você escolhe qual disco inicia primeiro. O devices lista os monitores, as unidades, as impressoras e os outros periféricos ligados ao computador.

```command
id: jsc:command/linux/reboot
```

```command
id: jsc:command/linux/devices
```

O fsck conserta um disco corrompido, como o Defrag faz no MC-DOS e no Frames ([](jsc:corruption_and_the_defrag)). Nos sistemas da Quince, quem faz isso é o Utilitário de Disco, na área de trabalho.

```command
id: jsc:command/linux/fsck
```

## Os ajudantes pequenos

O which diz de onde vem um comando: do sistema, ou de um pacote que você instalou. O whoami mostra quem você é, o echo mostra o texto que você der a ele, e o clear limpa a tela. O set, o export e o unset servem para as variáveis ([](jsc:pipes_and_variables)).

```command
id: jsc:command/linux/which
```

```command
id: jsc:command/linux/whoami
```

```command
id: jsc:command/linux/echo
```

```command
id: jsc:command/linux/clear
```

```command
id: jsc:command/linux/set
```

```command
id: jsc:command/linux/export
```

```command
id: jsc:command/linux/unset
```

O comando version não existe nestes sistemas. Ele é do MC-DOS e do Frames, onde mostra a versão do shell; aqui, quem responde isso é o uname -a.

## Se algo der errado

> [!PROBLEM] O config diz "configuração desconhecida", seguido do nome que você digitou.
> Digite config sozinho para ver os nomes das configurações.

> [!PROBLEM] O config diz que netshare precisa de um número de 0 a 1000.
> Dê um número inteiro nessa faixa, sem o sinal de porcentagem.

> [!PROBLEM] O hostname responde do que um hostname é feito.
> O nome tem uma maiúscula, um espaço ou um sinal. Use letras minúsculas, algarismos e hífens, como workshop-pc, com no máximo 63 caracteres.

> [!PROBLEM] Você trocou o nome com config name, e o prompt continua mostrando o antigo.
> O prompt mostra o hostname. Digite hostname e o nome novo.

> [!SEE] jsc:devices_commands, jsc:shell_prompt
