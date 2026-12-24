---
section: before_the_reboot
order: 329
---
# As recusas, e como resolver

Uma recusa é o comando reboot dizendo que não reiniciou a máquina. Você não perde nada com isso, porque a sessão na mídia ao vivo continua aberta. É só fazer o passo que falta e digitar reboot de novo.

As mensagens aparecem no shell da mídia logo depois do reboot, escritas exatamente como na tabela.

A {{table}} mostra o que cada uma quer dizer e o que fazer.

Table: As mensagens do comando reboot

| A mensagem | O que quer dizer | O que fazer |
| --- | --- | --- |
| `reboot: você está dentro do sistema novo. saia primeiro.` | Você ainda está dentro do sistema novo, onde entrou com o chroot. | Digite exit para sair, e depois reboot. |
| `O sistema novo não vai inicializar:` | Ainda faltam itens da lista, um em cada linha de baixo. | Faça o passo que cada linha diz ([](jsc:reboot_checklist)), e digite reboot de novo. |
| `/etc/fstab diz:` | Só no Gentoo: são as linhas que ele achou na sua tabela, e nenhuma monta a raiz. | Corrija a linha da raiz, com a / sozinha no segundo campo ([](jsc:fstab_by_hand)). |
| `A instalação não pôde ser gravada no disco (sem espaço ou sem disco).` | O disco da raiz não tem espaço para o sistema, ou não está mais no computador. | Libere 2.048 MB nele para o Arch Linux, ou 4.096 MB para o Gentoo, ou coloque o disco de volta, e digite reboot de novo. |
| `Instalação concluída. Reiniciando no novo sistema ...` | Não falta nada. A instalação foi gravada no disco, e a máquina vai reiniciar. | Nada: ela reinicia sozinha. |

## O reboot não confere as montagens

O comando reboot não olha se o disco do sistema novo ainda está montado. O que decide são só a lista e a gravação no disco. Mesmo assim, os guias do Gentoo e do Arch mandam desmontar antes, com umount -R, como em uma máquina de verdade, então faça isso antes do reboot.

Já um erro do chroot sobre uma pasta raiz que não existe é do próprio chroot. Não é o reboot recusando.

## Se algo der errado

> [!PROBLEM] O reboot diz que você está dentro do sistema novo.
> Digite exit para sair dele, e depois reboot.

> [!PROBLEM] Aparece a mensagem do disco, sem espaço ou sem disco.
> Libere espaço no disco, ou coloque um disco no computador. Depois digite reboot de novo.

> [!PROBLEM] A mesma lista volta depois que você fez os passos.
> Faça de novo o passo que ela diz, espere o prompt voltar e leia o que apareceu. Uma ferramenta parada no meio não conta como feita. Depois digite reboot de novo.
