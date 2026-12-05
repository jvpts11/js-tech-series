---
section: after_the_reboot
order: 332
---
# Root, the services and the Data Compressor

Once the system you installed by hand is up, these commands look after it.

sudo runs a command as the administrator, root, or as the user you name with -u. Until the machine has accounts you are root already and every command is permitted, so sudo is there for the commands you copy from elsewhere to work as they are written.

```command
id: jsc:command/linux/sudo
```

systemctl manages the services systemd runs. systemctl list-units lists them, with whether each is loaded and running; systemctl status says the same of one service; start, stop and restart start and stop it; and is-active answers active or inactive, for a script you write to test.

```command
id: jsc:command/linux/systemctl
```

datacomp says what the Data Compressor is doing on a storage server. The Data Compressor is a package you install on a server: it packs the items kept on the server's bay drives, a fifth more on each drive, at two more ticks for every read. Type datacomp status to see whether it is packing, which drives it acts on and how much it has packed so far. On a server with no drive bays it is installed all the same and stays idle, and installing it there says so.

```command
id: jsc:command/linux/datacomp
```
