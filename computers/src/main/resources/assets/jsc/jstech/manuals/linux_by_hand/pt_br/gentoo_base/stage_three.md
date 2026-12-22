---
section: gentoo_base
order: 319
---
# O arquivo do estágio 3

Um estágio 3 é um arquivo pronto de um sistema Gentoo base: os arquivos básicos, as ferramentas e as bibliotecas, antes do kernel e antes de qualquer programa que você escolheu. Ele está no CD de instalação, e você o descompacta no disco do novo sistema, assim não precisa compilar a base a partir do código-fonte por conta própria.

> [!DEFINE] estágio 3
> Um arquivo tar de um sistema Gentoo base, pronto para ser descompactado no lugar de ser construído.

> [!DEFINE] make.conf
> O arquivo de configurações de compilação que o Portage lê antes de compilar um programa.

O nome diz o que ele contém. Em stage3-vel64-openrc.tar.xz, vel64 é a arquitetura do processador, e openrc é o sistema de inicialização (init), o programa que inicia os serviços no boot.

O disco precisa estar montado antes ([](jsc:mounts_and_chroot)). O CD está montado em /mnt/cdrom, e o arquivo está na pasta stages dele. O arquivo é descompactado na pasta em que você está, e a mídia ao vivo começa você em /root, então vá antes para /mnt/gentoo.

## Descompactando

1. Digite cd /mnt/gentoo e pressione [[Enter]].
2. Digite tar xpvf /mnt/cdrom/stages/stage3-\*.tar.xz --xattrs-include='\*.\*' e pressione [[Enter]].
3. Aguarde o prompt voltar. A descompactação demora mais em disco lento.

```session
{"lines": [{"prompt": "livecd /mnt/gentoo # ", "text": "ls /mnt/cdrom/stages", "typed": true}, {"text": "stage3-vel64-openrc.tar.xz"}, {"prompt": "livecd /mnt/gentoo # ", "text": "tar xpvf /mnt/cdrom/stages/stage3-*.tar.xz --xattrs-include='*.*'", "typed": true}, {"text": "./"}], "look": "jsc:guide/terminal/bash", "title": "Gentoo"}
```

As letras depois de tar importam. x descompacta o arquivo, p mantém as permissões de arquivo, e f indica o arquivo compactado que vem a seguir. A letra v imprime cada caminho conforme ele é descompactado. Sem v, a tela fica quieta até o fim da descompactação. --xattrs-include mantém as informações extras de arquivo de que alguns programas precisam.

Quando a descompactação termina, o novo sistema tem as suas pastas, entre elas /etc, /boot, /usr e /var. Ele também tem dois arquivos iniciais: /etc/portage/make.conf, e um /etc/fstab que contém apenas um cabeçalho. Em /var/cache/distfiles estão a árvore de pacotes e o código-fonte do kernel e do gerenciador de inicialização, que o CD também traz, então esses passos não baixam nada. Descompactar o arquivo de novo desfaz todos os passos seguintes, por isso a lista de verificação os pede de novo.

## Se algo der errado

> [!PROBLEM] O tar diz "Recusando covardemente a criar um arquivo vazio".
> O comando não cita nenhum arquivo do estágio 3. Digite o comando inteiro, com stage3 no nome do arquivo.

> [!PROBLEM] O tar diz "Não é possível abrir: Arquivo ou diretório inexistente".
> O comando cita o arquivo sem a pasta dele. Digite o caminho inteiro, /mnt/cdrom/stages/stage3-\*.tar.xz.

> [!PROBLEM] O tar diz "recusando descompactar um sistema inteiro sobre a mídia ao vivo".
> O disco não está montado em /mnt/gentoo, ou você não está nessa pasta. Monte-o ([](jsc:mounts_and_chroot)), e depois digite cd /mnt/gentoo.

> [!SEE] jsc:mounts_and_chroot, jsc:make_conf, jsc:installing
