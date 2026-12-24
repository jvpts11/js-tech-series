---
section: freebsd_system
order: 334
---
# O carregador e as linhas de boot

Depois do firmware, quem assume é o carregador, o loader. Ele é o programa no começo do disco que coloca para rodar o kernel, o núcleo do sistema, e faz o papel de gerenciador de boot do FreeBSD. Antes de iniciar, ele mostra um menu curto por cinco segundos.

> [!DEFINE] Carregador
> O programa no começo do disco que coloca o kernel para rodar.

> [!DEFINE] Kernel
> O núcleo do sistema, e a primeira coisa que as linhas de boot citam.

> [!DEFINE] Linhas de boot
> O texto que o sistema escreve enquanto liga, e também enquanto desliga.

O carregador não escolhe entre sistemas: ele inicia o FreeBSD que está no disco dele, e não lista mais nenhum. Se você tem outro sistema no mesmo computador, use a ordem de boot do firmware ou o Menu de Inicialização ([](jsc:firmware), [](jsc:boot_menu)).

```drawing jsc:boot_loader 97 O carregador do FreeBSD, com o menu e o daemon do lado.
{"system":"jsc:freebsd"}
```

## O menu do carregador

Table: As opções do menu do carregador

| Opção | O que faz |
| --- | --- |
| Inicializar | Inicia o sistema. É a opção padrão, a do Enter. |
| Reiniciar | Liga a máquina de novo. |
| Configurações de firmware | Abre as configurações do firmware. Só aparece em hardware Standard ou mais novo, que usa UEFI (a Unified Extensible Firmware Interface). |

O menu conta 5 segundos. A linha de cima diz "Bem-vindo ao FreeBSD", e a de baixo, "Inicialização automática em 5 segundos. [Espaço] para pausar".

Apesar do que a linha diz, qualquer tecla para a contagem. Com ela parada, aperte [[Enter]] para a opção padrão, ou um número de 1 a 9 para ir direto para aquela opção. Um número sem opção não faz nada.

Quem cuida do servidor pode desligar o menu, com boot.show_boot_menu nas configurações dele. Por padrão ele vem ligado, e com ele desligado o computador inicia o sistema direto.

## As linhas enquanto ele liga

Enquanto liga, o FreeBSD escreve uma lista de linhas, sempre em inglês. Cada uma só aparece quando a condição dela acontece, como mostra a última coluna.

```drawing jsc:boot 97 As linhas de boot do FreeBSD.
{"system":"jsc:freebsd","zoom":2}
```

A {{table}} mostra as linhas.

```table
{"caption": "As linhas enquanto ele liga", "heads": ["Linha", "Quando aparece"], "rows": [[{"literal": "Loading kernel..., depois Booting..."}, {"words": "No começo."}], [{"literal": "FreeBSD 14.1-RELEASE GENERIC <arquitetura>"}, {"words": "Sempre."}], [{"literal": "CPU: <nome do processador>"}, {"words": "Sempre: o processador do computador."}], [{"literal": "real memory  = <n> MB"}, {"words": "Sempre: a memória do computador."}], [{"literal": "ada0: <<nome do disco>>"}, {"words": "Uma linha por disco, depois ada1 e assim por diante."}], [{"literal": "Trying to mount root from ufs:/dev/ada0p2 [rw]..."}, {"words": "Sempre: o disco do próprio sistema."}], [{"literal": "Setting hostname: <hostname>."}, {"words": "Sempre."}], [{"literal": "Starting Network: lo0 em0."}, {"words": "Só quando o computador está numa rede."}], [{"literal": "pkg: repository Mirror found on <host do Mirror>."}, {"words": "Só quando um Mirror responde."}], [{"literal": "Starting devd."}, {"words": "Sempre."}], [{"literal": "Starting syslogd."}, {"words": "Sempre."}], [{"literal": "Starting cron."}, {"words": "Só quando o cron está ligado."}], [{"literal": "Starting sshd."}, {"words": "Só quando o remote está ligado."}], [{"literal": "Starting <área de trabalho> display manager."}, {"words": "Só quando tem uma área de trabalho instalada."}]]}
```

Um sistema instalado no ZFS monta a raiz a partir do pool, então essa linha vira `Trying to mount root from zfs:zroot/ROOT/default []...`.

## As linhas enquanto ele desliga

Quando você desliga ou reinicia, o FreeBSD também conta o que faz: para cada serviço que está rodando e sincroniza os discos. A última linha é "Rebooting..." se ele vai reiniciar, e "The operating system has halted." se vai desligar.

## Quando falta um arquivo do sistema

O firmware precisa do arquivo /boot/loader, e o carregador inicia o kernel, que é o /boot/kernel/kernel. Se um deles for apagado, o FreeBSD não liga, e a tela diz qual está faltando. Para consertar, instale por cima com a mídia.

## Se algo der errado

> [!PROBLEM] O computador fica parado no menu do carregador, e nada acontece.
> Aperte Enter para Inicializar, ou espere 5 segundos que ele vai sozinho.

> [!PROBLEM] O computador abre outro sistema, e não o FreeBSD.
> O carregador só inicia o FreeBSD. Mude a ordem de boot no firmware, ou use o Menu de Inicialização ([](jsc:firmware)).

> [!PROBLEM] O menu do carregador não aparece.
> A opção boot.show_boot_menu do servidor está desligada. Quem cuida dele pode ligar de novo.

> [!PROBLEM] A tela diz que o boot/kernel/kernel ou o boot/loader está faltando.
> Inicie por uma mídia de instalação e instale por cima. Instalando o mesmo sistema no lugar dele, os seus arquivos ficam.

> [!SEE] jsc:firmware, jsc:boot_menu, jsc:bsdinstall
