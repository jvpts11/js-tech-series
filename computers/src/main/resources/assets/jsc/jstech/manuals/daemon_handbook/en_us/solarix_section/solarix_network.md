---
section: solarix_section
order: 372
---
# Sharing and installing over the network

share puts one of your folders on the network over NFS, and the other computers reach it at /net/ and the host's name; unshare takes it off. dfshares lists what a machine shares, and showmount who has it mounted.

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

JumpStart installs this server's Solarix on other machines with nobody at their keyboards. setup_install_server makes the machine an install server; add_install_client names a machine to install and rm_install_client forgets one; check reads the rules and lists the clients named. A named machine started from the network in its firmware is installed.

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

ifconfig -a shows each interface and the address the network gave it; Solarix, PK-UX and UNIX System V show their addresses with it ([](jsc:addresses)).

```command
id: jsc:command/solarix/ifconfig
```
