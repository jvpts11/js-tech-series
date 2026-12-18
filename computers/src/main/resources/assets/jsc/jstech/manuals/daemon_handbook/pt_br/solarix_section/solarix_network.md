---
section: solarix_section
order: 372
---
# Compartilhar e instalar pela rede

O share põe uma das suas pastas na rede por NFS, e os outros computadores a alcançam em /net/ e o nome do host; o unshare a tira. O dfshares lista o que uma máquina compartilha, e o showmount quem o tem montado.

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

O JumpStart instala o Solarix deste servidor em outras máquinas sem ninguém ao teclado delas. O setup_install_server faz da máquina um servidor de instalação; o add_install_client nomeia uma máquina a instalar e o rm_install_client esquece uma; o check lê as regras e lista os clientes nomeados. Uma máquina nomeada iniciada pela rede no seu firmware é instalada.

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

ifconfig -a mostra cada interface e o endereço que a rede lhe deu; o Solarix, o PK-UX e o UNIX System V mostram os endereços com ele ([](jsc:addresses)).

```command
id: jsc:command/solarix/ifconfig
```
