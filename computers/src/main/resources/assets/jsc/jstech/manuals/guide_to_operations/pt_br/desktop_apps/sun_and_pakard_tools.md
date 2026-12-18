---
section: desktop_apps
order: 88
icon: jsc:monitor
---
# As ferramentas da Sun e da Pakard

## No Solarix

- O DTrace deixa você contar o que cada programa faz. `dtrace -n 'syscall:::entry { @[execname] = count(); }'` conta as chamadas de sistema por programa; os provedores io, ip e profile contam o disco, a rede e as amostras do processador. O Chime mostra o mesmo ao vivo, numa janela. O DTrace roda no Solarix 10 e nos mais novos, e no FreeBSD.
- O StellarOffice Writer escreve documentos: parágrafos num estilo (Padrão, Título, Subtítulo, Lista), em negrito, itálico ou sublinhado, alinhados à esquerda, ao centro, à direita ou justificados, salvos como um arquivo .sdw.
- A Administração do ZFS, no Sun Java Web Console, mostra os pools de armazenamento, a sua saúde, os seus sistemas de arquivos e os seus snapshots, tira um snapshot e reverte para um. `zfs` e `zpool` fazem o mesmo no prompt.
- `share` compartilha uma pasta por NFS: os outros computadores da rede a alcançam em /net/<host>/<pasta>. `dfshares` e `showmount` dizem o que está compartilhado e quem o tem montado; o Solaris Management Console o mostra numa janela.
- O JumpStart instala o Solarix deste servidor pela rede: `setup_install_server` prepara o servidor, `add_install_client <host>` nomeia cada máquina a instalar. Uma máquina nomeada iniciada pela rede no seu firmware é instalada sem ninguém ao teclado: a tela dela mostra o prompt ok do OpenBoot, `boot net - install`, as regras e o perfil que encontrou no servidor de instalação, depois os pacotes à medida que entram, e a máquina inicia pelo disco quando termina.

## No PK-UX

- Um módulo de memória tirado de uma máquina Itanic em execução é posto fora de serviço em vez de travá-la, desde que o resto baste.
- O Ignis-UX instala o PK-UX pela rede em cada cliente nomeado com `add_new_client`, e mostra até onde cada um chegou.
- `glance` mostra o quanto os processadores, o disco e a memória estão ocupados, e cada processo; o GlancePlus (`gpm`) mostra o mesmo em gráficos.
- O SAM administra a máquina área a área: cada área abre o seu programa, ou diz o comando que faz o seu trabalho.
- Um Mainframe Hyperdome roda como duas partições: quando uma trava, a partição de reserva assume. O cartão dele desenha uma caixa em volta das placas de cada partição, a que está rodando na cor de destaque e a de reserva em âmbar, com a legenda embaixo do gabinete, e o painel de serviço diz o nome da partição de reserva onde os outros Mainframes mostram a chave de failover.

## As janelas

> [!DEFINE] StellarOffice Writer
> O processador de texto do Solarix, que salva documentos .sdw.

> [!DEFINE] ZFS Administration
> A página do Sun Java Web Console com os pools de armazenamento, os seus sistemas de arquivos e os seus snapshots.

> [!DEFINE] Solaris Management Console
> O console da máquina no Solarix, onde você vê e muda as suas pastas compartilhadas.

> [!DEFINE] Ignis-UX
> O servidor de instalação da Pakard, que instala o PK-UX nas máquinas que você nomeia.

> [!DEFINE] GlancePlus
> O glance em gráficos numa janela, aberto com o gpm.

> [!DEFINE] System Administration Manager
> O SAM, a janela do PK-UX com as áreas da máquina, cada uma abrindo o seu programa ou dizendo o seu comando.

> [!SEE] jsc:virtual_machines, jsc:courier_and_beacon
