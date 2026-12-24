---
section: after_the_reboot
order: 331
---
# O que a máquina confere quando liga

Quando liga, a máquina faz primeiro o autoteste (POST). No fim dele, ela confere o disco do sistema uma vez, e só então decide o que fazer.

O que ela procura são os arquivos sem os quais um Linux não inicia. Um sistema que você acabou de instalar tem todos, então esta página só importa se algum for apagado depois. A máquina confere na ordem da tabela, e para no primeiro que faltar.

Table: Os arquivos que um Linux precisa para iniciar

| Arquivo | O que é |
| --- | --- |
| `/boot/grub/grub.cfg` | A lista do bootloader. |
| `/boot/vmlinuz` | O kernel. |
| `/boot/initrd.img` | O sisteminha com que o kernel começa. |
| `/sbin/init` | O primeiro programa que o kernel roda. |
| `/lib/ld-linux.so.2`, `/lib/libc.so.6` | As bibliotecas que todo programa usa. |
| `/bin/sh` | Um shell. |
| `/etc/fstab` | A tabela do que montar. |
| `/etc/passwd` | A lista de contas. |

A {{table}} mostra como ela decide.

Table: Como a máquina decide

| O que ela acha no disco | O que você vê | O que acontece |
| --- | --- | --- |
| Todos os arquivos estão lá. | O menu do GRUB, e depois o sistema iniciando. | A máquina inicia o sistema. |
| Não há sistema no disco, ou a pasta boot inteira sumiu, e não há mídia de instalação em nenhuma unidade. | As mensagens do firmware que estão logo abaixo. | A máquina para no autoteste e espera. |
| Falta um arquivo da pasta boot, e não há mídia de instalação em nenhuma unidade. | `error: file '/boot/vmlinuz' not found. Entering rescue mode... grub rescue>`, com o nome do arquivo que falta. | A máquina para no autoteste e espera, com a linha de reparo que está logo abaixo. |
| Falta outro arquivo da tabela, e não há mídia de instalação em nenhuma unidade. | `Kernel panic - not syncing: No working init found.` | A máquina para no autoteste e espera, com a linha de reparo que está logo abaixo. |

## O que o firmware diz quando nada inicia

A mensagem depende do firmware da máquina, que muda com a era. Lembre que os Linux só rodam da era Legacy em diante.

A {{table}} mostra a de cada um.

Table: O que cada firmware diz

| Firmware | O que aparece na tela |
| --- | --- |
| Vintage | "Disco sem sistema ou erro de disco", e depois "Substitua e pressione qualquer tecla quando estiver pronto" |
| Legacy e Transition | `FALHA NA INICIALIZAÇÃO DO DISCO, INSIRA O DISCO DE SISTEMA E PRESSIONE ENTER` |
| Standard, Advanced e Exa | "Nenhum dispositivo inicializável encontrado", e depois "Pressione qualquer tecla para entrar na Configuração" |

Se foi o sistema que reclamou de um arquivo, a reclamação dele aparece no título grande da tela, junto com a linha "Insira uma mídia de instalação e instale por cima para reparar." Se não, o título é "Nenhum dispositivo inicializável".

## Uma máquina parada

A máquina parada deixa a mensagem na tela, e um monitor que você abrir depois ainda mostra ela. A cada segundo ela confere o disco de novo, e volta a iniciar sozinha quando o disco está inteiro, ou quando há uma mídia de instalação em uma unidade.

Em um computador da era Standard ou mais novo, tente primeiro o Rescue Stick. A ferramenta Consertar a inicialização dele coloca de volta os arquivos que faltam, e não mexe em mais nada do disco ([](jsc:rescue_stick)).

Se você não tem um, coloque o CD do sistema em uma unidade e instale por cima: refaça os passos deste livro, no mesmo disco. A instalação coloca de volta tudo o que o sistema precisa, e a máquina volta a iniciar. Os itens que estão no disco continuam lá.

E se você tirar a mídia de instalação da unidade por onde a máquina iniciou, ela reinicia, e aí inicia pelo próprio disco, se houver um sistema nele.

> [!DEFINE] Autoteste (POST)
> O teste que o firmware faz toda vez que o computador liga, antes de qualquer sistema iniciar.

Um computador também pode não ligar por falta de energia, mas essa é outra história ([](jsc:power_supplies)).

## Se algo der errado

> [!PROBLEM] Aparece "error: file '/boot/vmlinuz' not found", ou "Kernel panic - not syncing: No working init found.", e a máquina fica esperando.
> Falta no disco um arquivo que o sistema precisa. Conserte com o Rescue Stick ([](jsc:rescue_stick)), ou instale por cima pela mídia de instalação ([](jsc:installing)).

> [!PROBLEM] Aparecem as mensagens do firmware, e a máquina fica esperando.
> O disco não tem sistema, ou a pasta boot dele sumiu. Instale um sistema nele por uma mídia de instalação ([](jsc:installing)).

> [!SEE] jsc:firmware, jsc:installing, jsc:two_systems, jsc:disks
