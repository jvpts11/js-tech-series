---
section: gentoo_base
order: 319
---
# O arquivo do stage 3

O stage 3 é um arquivo com uma base do Gentoo já pronta: os arquivos básicos, as ferramentas e as bibliotecas, ainda sem kernel e sem nenhum programa seu. Ele vem no CD de instalação, e você descompacta ele no disco do sistema novo. Com isso, a base é a única parte que você não precisa compilar.

> [!DEFINE] Stage 3
> Um arquivo tar com um sistema Gentoo básico, que você descompacta em vez de compilar.

> [!DEFINE] make.conf
> O arquivo com as opções de compilação, que o Portage lê antes de compilar qualquer programa.

O nome dele diz o que tem dentro. Em stage3-vel64-openrc.tar.xz, vel64 é a arquitetura do processador, e openrc é o sistema de init, o programa que inicia os serviços quando a máquina liga.

Antes, a raiz tem que estar montada em /mnt/gentoo ([](jsc:mounting)), com pelo menos 1.024 MB. O CD fica montado em /mnt/cdrom, e o arquivo está na pasta stages dele. O tar descompacta na pasta em que você está, e a mídia começa em /root, então primeiro você vai para /mnt/gentoo.

## Como descompactar

1. Digite cd /mnt/gentoo e aperte [[Enter]].
2. Digite tar xpvf /mnt/cdrom/stages/stage3-\*.tar.xz --xattrs-include='\*.\*' e aperte [[Enter]].
3. Espere o prompt voltar. Em um disco lento, demora mais.
4. Digite ls e aperte [[Enter]]. Deu certo se aparecem as pastas de um sistema, como etc, boot e usr.

```session
{"lines": [{"prompt": "livecd /mnt/gentoo # ", "text": "ls /mnt/cdrom/stages", "typed": true}, {"text": "stage3-vel64-openrc.tar.xz"}, {"prompt": "livecd /mnt/gentoo # ", "text": "tar xpvf /mnt/cdrom/stages/stage3-*.tar.xz --xattrs-include='*.*'", "typed": true}, {"text": "./"}], "look": "jsc:guide/terminal/bash", "title": "Gentoo"}
```

As letras depois do tar têm função. O x descompacta, o p mantém as permissões dos arquivos, e o f diz qual é o arquivo. O v mostra cada caminho conforme ele sai. Sem o v, a tela fica parada até o fim. Já o --xattrs-include guarda umas informações extras que alguns programas usam.

No final, o sistema novo tem as pastas dele, como /etc, /boot, /usr e /var, e dois arquivos para começar: o /etc/portage/make.conf, e um /etc/fstab que só tem o cabeçalho. Em /var/cache/distfiles ficam a árvore de pacotes e o código-fonte do kernel e do bootloader, que também vieram do CD, então esses passos não baixam nada. Se você descompactar o stage 3 outra vez, tudo o que fez depois dele é desfeito, e a lista cobra de novo.

Se a sua rede tem um Mirror, dá para pegar o arquivo de lá, como o manual do Gentoo ensina: em /mnt/gentoo, digite wget mirror://network/gentoo/stage3-vel64-openrc.tar.xz, e depois tar xpvf stage3-\*.tar.xz. Nesse caso a raiz guarda também o arquivo, então ela precisa de 1.280 MB.

## Se algo der errado

> [!PROBLEM] O tar diz "Recusando-se covardemente a criar um arquivo vazio".
> O comando não fala de nenhum stage 3. Digite ele inteiro, com stage3 no nome do arquivo.

> [!PROBLEM] O tar diz "Não foi possível abrir: Arquivo ou diretório inexistente".
> Faltou a pasta do arquivo. Digite o caminho inteiro, /mnt/cdrom/stages/stage3-\*.tar.xz.

> [!PROBLEM] O tar diz "recusando-se a descompactar um sistema inteiro sobre a mídia live".
> O disco não está montado em /mnt/gentoo, ou você não está nessa pasta. Monte ele ([](jsc:mounting)), e digite cd /mnt/gentoo.

> [!PROBLEM] O tar diz "Não foi possível escrever: Não há espaço disponível no dispositivo".
> A partição raiz é pequena demais para a base. Crie uma maior ([](jsc:partitioning_with_fdisk)), ou use um disco maior.

> [!SEE] jsc:mounts_and_chroot, jsc:make_conf, jsc:installing
