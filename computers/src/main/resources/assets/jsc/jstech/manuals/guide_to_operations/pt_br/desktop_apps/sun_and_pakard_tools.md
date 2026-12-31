---
section: desktop_apps
order: 88
icon: jsc:monitor
---
# As ferramentas da Sun e da Pakard

Duas fabricantes de máquinas grandes escreveram os seus próprios sistemas: a Sun fez o Solarix, e a Pakard fez o PK-UX. Cada um traz ferramentas que nenhum outro sistema tem, e esta página é um passeio por elas: para que cada uma serve e como abrir. Para instalar os sistemas em si, veja a página deles ([](jsc:the_systems)).

Quase todas já vêm com o sistema. A exceção é o StellarOffice Writer, que você instala a partir do CD dele, da era Legacy ([](jsc:programs)). As janelas ficam no menu da área de trabalho, e também abrem pelo nome no prompt: smc, zfsadm, chime, sam.

## No Solarix

O DTrace conta o que cada programa faz. Por exemplo, `dtrace -n 'syscall:::entry { @[execname] = count(); }'` conta as chamadas de sistema de cada um; já os provedores io, ip e profile contam o disco, a rede e as amostras do processador. O Chime mostra tudo isso ao vivo, em uma janela. O DTrace existe no Solarix 10 em diante e no FreeBSD; o Chime, só no Solarix 10 em diante ([](jsc:process_tools)).

O StellarOffice Writer serve para escrever documentos. Cada parágrafo tem um estilo (Padrão, Título, Subtítulo, Lista), pode ficar em negrito, itálico ou sublinhado, e alinhado à esquerda, no centro, à direita ou justificado. O documento é salvo como um arquivo .sdw. Ele ocupa 180 megabytes (MB) de disco e pede o Solarix 8 ou mais novo.

No menu Editar dá para desfazer e refazer ([[Ctrl]]+[[Z]] e [[Ctrl]]+[[Y]]), selecionar o documento inteiro ([[Ctrl]]+[[A]]) e localizar palavras ([[Ctrl]]+[[F]]). Na faixa que aparece embaixo, [[Enter]] vai para o próximo lugar em que elas estão, [[Shift]]+[[Enter]], para o anterior, e [[Esc]] fecha a faixa. Com tudo selecionado, o estilo, o negrito ou o alinhamento valem para todos os parágrafos.

A Administração do ZFS, no Sun Java Web Console, mostra os pools de armazenamento, a saúde deles, os sistemas de arquivos e os snapshots, e também tira um snapshot ou volta a um. Ela existe no Solarix 10 em diante, que é quando os discos passam a ser ZFS. No prompt, `zfs` e `zpool` fazem o mesmo ([](jsc:zfs_mirrors)).

O comando `share` compartilha uma pasta por Network File System (NFS), e os outros computadores da rede chegam nela por /net/<host>/<pasta>. `dfshares` e `showmount` dizem o que está compartilhado e quem está usando. Do Solarix 8 em diante, o Solaris Management Console mostra isso em uma janela.

O JumpStart instala o Solarix deste servidor em outras máquinas, pela rede, sem ninguém no teclado delas:

1. Digite `setup_install_server` para fazer desta máquina o servidor de instalação.
2. Digite `add_install_client <host>` para cada máquina que vai receber o sistema.
3. Ligue a máquina escolhida pela rede, no firmware dela ([](jsc:network_boot)).

A tela dela mostra o prompt ok do OpenBoot, `boot net - install`, as regras e o perfil que ela achou no servidor de instalação, e depois os pacotes entrando. Acabou quando a máquina liga pelo próprio disco ([](jsc:solarix_network)).

## No PK-UX

O Ignis-UX instala o PK-UX pela rede em cada cliente que você indicar, e mostra em que ponto cada um está. `make_depots` faz desta máquina o servidor de instalação, e `add_new_client <host>` indica um cliente ([](jsc:pk_ux_admin)).

`glance` mostra o quanto os processadores, o disco e a memória estão ocupados, e todos os processos. O GlancePlus (`gpm`) mostra o mesmo em gráficos.

O System Administration Manager (`sam`) cuida da máquina por áreas: cada área abre o programa dela, ou diz qual comando faz o serviço. Se você não sabe o comando, comece por ele.

Outras duas coisas são do hardware. Se você tirar um módulo de memória de uma máquina Itanic ligada, ela só deixa de usar aquele módulo, sem travar, desde que o resto da memória baste. E um Mainframe Pakard Hyperdome roda como duas partições: quando uma trava, a de reserva assume ([](jsc:failover)). A janela dele desenha uma caixa em volta das placas de cada partição, com a que está rodando na cor de destaque e a de reserva em âmbar, e uma legenda embaixo do gabinete. O painel de serviço mostra o nome da partição de reserva, no lugar em que os outros Mainframes têm a chave de failover.

## As janelas

> [!DEFINE] StellarOffice Writer
> O processador de texto do Solarix, que salva documentos .sdw.

> [!DEFINE] Administração do ZFS
> A página do Sun Java Web Console com os pools de armazenamento, os sistemas de arquivos e os snapshots.

> [!DEFINE] Solaris Management Console
> O console da máquina no Solarix, onde você vê e muda as pastas compartilhadas.

> [!DEFINE] Ignis-UX
> O servidor de instalação da Pakard, que instala o PK-UX nas máquinas que você indicar.

> [!DEFINE] GlancePlus
> O glance em gráficos, em uma janela que abre com gpm.

> [!DEFINE] System Administration Manager
> O SAM, a janela do PK-UX com as áreas da máquina: cada uma abre um programa ou diz um comando.

## Se algo der errado

> [!PROBLEM] O prompt não conhece dtrace.
> Só o Solarix 10 em diante e o FreeBSD têm ele. Digite `uname -a` para ver qual Solarix você está usando.

> [!PROBLEM] Uma máquina ligada pela rede diz que nenhum servidor JumpStart indica ela.
> Indique a máquina com `add_install_client` no servidor de instalação, e confira se as duas estão na mesma rede.

> [!PROBLEM] O Ignis-UX diz que este servidor ainda não é um servidor de instalação.
> Digite `make_depots` no prompt antes, e só depois indique os clientes.

> [!SEE] jsc:virtual_machines, jsc:courier_and_beacon
