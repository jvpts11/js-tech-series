---
section: solarix_section
order: 372
---
# Compartilhar e instalar pela rede

Um servidor Solarix faz dois trabalhos para os outros computadores da rede: empresta as pastas dele, e instala o Solarix neles. Para os dois, ele precisa estar na rede ([](jsc:first_network)).

## Compartilhando uma pasta

O share coloca uma pasta sua na rede por NFS, o jeito da Sun de compartilhar arquivos. Os outros computadores acham ela em /net/, com o nome do servidor e o da pasta, como se fosse deles. Digite só share para ver o que está compartilhado, e unshare para tirar uma pasta. Com -o ro, os outros só podem ler. O compartilhamento continua depois que a máquina reinicia.

1. Digite share -F nfs -o rw e a pasta, como em share -F nfs -o rw /export/home.
2. Em outro computador da rede, abra /net/ e o nome do servidor. Deu certo quando a pasta está lá.

O dfshares lista o que uma máquina compartilha, e o showmount mostra quem está usando. Do Solarix 8 em diante, o Solaris Management Console faz o mesmo numa janela. Os outros sistemas compartilham pastas do jeito deles ([](jsc:shared_folders)).

> [!DEFINE] NFS
> O Network File System: uma pasta de um computador que os outros abrem como se fosse deles.

```command
id: jsc:command/solarix/share
```

```command
id: jsc:command/solarix/unshare
```

```command
id: jsc:command/solarix/dfshares
```

```command
id: jsc:command/solarix/showmount
```

## Instalando outras máquinas com o JumpStart

O JumpStart instala o Solarix deste servidor em outras máquinas, sem ninguém no teclado delas. Só que elas precisam ser de um tipo em que esse Solarix roda ([](jsc:solarix_editions)).

1. No servidor, digite setup_install_server. Ele vira um servidor de instalação.
2. Digite add_install_client, o nome da máquina que vai ser instalada e o tipo dela, como em add_install_client web sun4u. Uma máquina nova atende pelo nome que você deu na janela dela. Se ela já tem um sistema, vale o hostname.
3. Digite check. Ele confere as regras e lista os clientes.
4. Inicie a máquina pela rede, no firmware dela. Numa Sun Vintage é a linha NET da Sequência de Boot ([](jsc:network_boot)). Ela acha o servidor, instala e reinicia sozinha.

> [!WARNING] A instalação vai para o disco da máquina sem perguntar nada, então só coloque na lista as que você quer mesmo instalar.

O rm_install_client tira uma máquina da lista.

> [!DEFINE] JumpStart
> O jeito do Solarix de instalar uma máquina pela rede sem ninguém na frente dela.

```command
id: jsc:command/solarix/setup_install_server
```

```command
id: jsc:command/solarix/add_install_client
```

```command
id: jsc:command/solarix/rm_install_client
```

```command
id: jsc:command/solarix/check
```

## O seu endereço

O ifconfig -a mostra cada interface e o endereço que a rede deu para ela. No Solarix, no PK-UX e no UNIX System V é com ele que você descobre o endereço da máquina ([](jsc:addresses)).

```command
id: jsc:command/solarix/ifconfig
```

## Se algo der errado

> [!PROBLEM] A máquina diz "Tempo esgotado esperando um pacote ARP/RARP: nenhum servidor JumpStart conhece esta máquina."
> O servidor não tem o nome dela, está desligado ou está em outra rede. Digite check nele para ver os nomes, e coloque a máquina com add_install_client.

> [!PROBLEM] O add_install_client diz que esta máquina não é um servidor de instalação.
> Rode setup_install_server primeiro.

> [!PROBLEM] Uma pasta compartilhada não aparece em /net.
> O servidor está desligado, ou em outra rede. Digite dfshares e o nome dele no outro computador, para ver o que ele compartilha.

> [!SEE] jsc:shared_folders, jsc:network_boot, jsc:solarix_editions
