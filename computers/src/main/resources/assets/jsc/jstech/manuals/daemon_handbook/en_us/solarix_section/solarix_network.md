---
section: solarix_section
order: 372
---
# Sharing and installing over the network

A Solarix server does two jobs for the other computers of its network: it lends them its folders, and it installs Solarix on them. Both need the server on the network ([](jsc:first_network)).

## Sharing a folder

share puts one of your folders on the network over NFS, Sun's way to share files. The other computers reach it at /net/, the host's name and the folder's, as if it were their own. Type share alone to list what is shared, and unshare to take a folder off. A folder shared with -o ro can be read and not changed. A share stays when the machine restarts.

1. Type share -F nfs -o rw and the folder, as in share -F nfs -o rw /export/home.
2. On another computer of the network, open /net/ and the server's name. It worked when the folder is in it.

dfshares lists what a machine shares, and showmount who has it mounted. From Solarix 8 on, the Solaris Management Console does the same in a window. The other systems share folders in their own ways ([](jsc:shared_folders)).

> [!DEFINE] NFS
> The Network File System: a folder of one computer that the others open as their own.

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

## Installing other machines with JumpStart

JumpStart installs this server's Solarix on other machines, with nobody at their keyboards. The machines have to be of a kind this Solarix runs on ([](jsc:solarix_editions)).

1. On the server, type setup_install_server. It makes the machine an install server.
2. Type add_install_client, the name of the machine to install and its kind, as in add_install_client web sun4u. A new machine goes by the name you gave it in its window; one with a system already, by its hostname.
3. Type check. It reads the rules and lists the clients named.
4. Start the named machine from the network, in its firmware: on a Vintage Sun it is NET, in the Boot Sequence ([](jsc:network_boot)). It finds the server, installs and restarts by itself.

> [!WARNING] The install goes on the machine's disk with no question asked, so name only machines you want to install.

rm_install_client forgets a machine.

> [!DEFINE] JumpStart
> Solarix's way to install a machine over the network with nobody at it.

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

## Your address

ifconfig -a shows each interface and the address the network gave it; Solarix, PK-UX and UNIX System V show their addresses with it ([](jsc:addresses)).

```command
id: jsc:command/solarix/ifconfig
```

## If something goes wrong

> [!PROBLEM] The machine says "Timeout waiting for ARP/RARP packet: no JumpStart server names this machine."
> The server does not know its name, is off, or is on another network. Type check on the server to see the names, and add the machine with add_install_client.

> [!PROBLEM] add_install_client says this machine is not an install server.
> Run setup_install_server first.

> [!PROBLEM] A shared folder is not in /net.
> The server is off, or on another network. dfshares and its name, typed on the other computer, says what it shares.

> [!SEE] jsc:shared_folders, jsc:network_boot, jsc:solarix_editions
