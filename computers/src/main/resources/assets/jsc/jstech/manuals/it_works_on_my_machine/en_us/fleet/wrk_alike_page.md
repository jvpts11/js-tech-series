---
section: wrk_fleet_parts
order: 762
---
# The same on every machine

Now you have many machines, and you set each one up by hand. So they are all a little different, and somewhere there is one that works. You have brought the title of this book back, at scale.

Courier is the cure. You write down once how a machine should be, and it makes all of them so. This file, `machines`, says which ones:

```text
[web]
shop
forum
```

And this one, `site.yml`, says what they should have:

```text
- name: web servers
  hosts: web
  tasks:
    - name: the engine
      install: harborer
    - name: the settings
      file: /etc/shop.conf
      content: port=80
```

Type `courier-play site.yml -i machines`. It ends with a line for each machine: changed for the ones it had to touch, and ok for the ones that were already right. Run it again and everything says ok, which is the nicest thing a computer can tell you.

`install` puts in a program from a disc in a drive joined to that machine. On a virtual machine it is easier to install by name, over ssh.

> [!NOTE] Beacon, on the same shelf at the shop, draws every computer of the network on one page, and shows the alert when one stops. It will not fix anything. It just knows first.

> [!PROBLEM] A machine says unreachable.
> It is off, it refuses other computers, or a firewall closes port 22. It works on the others, of course.

> [!SEE] jsc:courier_and_beacon, jsc:remote_access, jsc:firewalls
