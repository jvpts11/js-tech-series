---
section: gentoo_system
order: 323
---
# O kernel

O kernel é a parte do sistema que controla o hardware. É por ele que todo programa chega ao processador, à memória e aos discos. No Gentoo, o seu kernel é compilado do código-fonte, que veio do CD junto com o stage 3, então este passo não precisa de rede.

A versão aqui é a 6.11.5. Os arquivos dela levam o nome 6.11.5-gentoo, e o kernel compactado vai para a pasta /boot.

1. Digite emerge sys-kernel/gentoo-sources e aperte [[Enter]], para colocar o código-fonte no lugar.
2. Digite eselect kernel list e aperte [[Enter]], para ver os kernels.
3. Digite eselect kernel set 1 e aperte [[Enter]]. Ele não responde nada, mas faz a pasta /usr/src/linux apontar para esse código.
4. Compile e instale o kernel por um dos dois caminhos da {{table}}.

O genkernel é um script que faz tudo com um comando só, então, se você está em dúvida, vá por ele. O caminho manual roda dentro da pasta /usr/src/linux, que só existe depois do passo 3: digite cd /usr/src/linux antes.

> [!DEFINE] genkernel
> Um script que compila o kernel e os módulos dele com um comando só.

A {{table}} mostra os dois.

Table: Os dois caminhos

| Caminho | Comando | O que faz |
| --- | --- | --- |
| Automático | `genkernel all` | Compila o kernel e os módulos, e copia o kernel para /boot. |
| Manual | `make -j4 && make modules_install && make install` | Compila em /usr/src/linux, instala os módulos e copia o kernel para /boot. |

No caminho manual, você também pode digitar as três partes separadas, nessa ordem. A demorada é a primeira. O número depois do -j é quantas compilações rodam ao mesmo tempo. Sem ele, vale o que está no make.conf, que é também o que o genkernel usa ([](jsc:make_conf)).

Os módulos ficam em /lib/modules, em uma pasta com o nome da versão do kernel.

> [!DEFINE] Módulo
> Um pedaço do kernel que só é carregado quando alguma coisa precisa dele, e que fica em um arquivo separado.

Esta é a espera mais longa da instalação, e depende do seu processador: com uma compilação de cada vez, são pouco mais de 4 minutos a 2.000 MHz. O genkernel termina dizendo "Kernel compilado com sucesso!". Pelos dois caminhos, deu certo quando o ls /boot mostra o arquivo vmlinuz-6.11.5-gentoo-x86_64. Se você digitou só make, esse arquivo só aparece depois do make install.

## Se algo der errado

> [!PROBLEM] O genkernel diz "comando não encontrado", porque ele é do sistema novo e você ainda está na mídia.
> Entre antes no sistema novo: chroot /mnt/gentoo /bin/bash. Com o make é a mesma coisa.

> [!PROBLEM] O genkernel diz "\* ERRO: nenhum código-fonte do kernel encontrado em /usr/src".
> Coloque o código-fonte no lugar antes: emerge sys-kernel/gentoo-sources.

> [!PROBLEM] O eselect diz "!!! Erro: Nenhum código-fonte do kernel encontrado em /usr/src".
> Coloque o código-fonte no lugar antes: emerge sys-kernel/gentoo-sources.

> [!PROBLEM] O cd diz "/usr/src/linux: Arquivo ou diretório inexistente".
> O kernel ainda não foi escolhido, então a pasta não existe. Digite antes eselect kernel set 1.

> [!PROBLEM] O make diz que não tem nenhum alvo e nenhum makefile.
> O kernel é compilado na pasta do código dele. Digite antes cd /usr/src/linux.

> [!PROBLEM] O make diz que não tem regra para o alvo vmlinux.
> O kernel ainda não foi compilado. Digite make, e só depois instale.

> [!SEE] jsc:fstab_by_hand, jsc:gentoo_bootloader, jsc:package_tree_and_world
