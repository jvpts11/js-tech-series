---
section: one_file
order: 300
---
# configuration.nix, the machine written down

On NixOS you do not set the computer up piece by piece. You write down what it should be, in one file, and the system makes it so. The same file on another computer makes that one the same.

> [!DEFINE] configuration.nix
> The file that says what a NixOS machine is: its name, its programs, its services and its open ports. It is in /etc/nixos.

> [!DEFINE] hardware-configuration.nix
> The file beside it, which the tools write from what they find in the case. You do not have to edit it.

## Changing something

1. Type sudo nano /etc/nixos/configuration.nix and press [[Enter]].
2. Change a line. Press [[Tab]] in the middle of a name and nano ends it, as far as it is certain.
3. Press [[Ctrl+O]] and [[Enter]] to save, then [[Ctrl+X]] to leave.
4. Type sudo nixos-rebuild switch and press [[Enter]].

NixOS reads the file, fetches from the Mirror the programs that are missing, and makes the machine what the file says. A program you took out of the file goes, and a service you turned off stops.

It worked when the last line gives the number of the new generation ([](jsc:nixos_generations)).

## What the file looks like

```session
{"look": "jsc:guide/terminal/bash", "title": "NixOS", "lines": [{"text": "{ config, pkgs, ... }:"}, {"text": "{"}, {"text": "  imports = [ ./hardware-configuration.nix ];"}, {"text": "  networking.hostName = \"workshop\";"}, {"text": "  networking.firewall.allowedTCPPorts = [ 80 ];"}, {"text": "  services.desktopManager.gnome.enable = true;"}, {"text": "  services.openssh.enable = true;"}, {"text": "  environment.systemPackages = with pkgs; [ vim knot ];"}, {"text": "}"}]}
```

Each line is a name, an equals sign, a value and a semicolon. A list is in square brackets, with spaces and no commas between its things. Words go in quotes; true, false and numbers do not. What follows a # is a note to yourself, and the system skips it.

{{table}} shows the names you will want most.

Table: What the file can say

| Name | What it sets |
| --- | --- |
| `networking.hostName` | What the computer is called on the network. |
| `environment.systemPackages` | The programs it has, by the names the Mirror gives them. |
| `services.desktopManager.gnome.enable` | A desktop. Put another one's name where gnome is. |
| `services.openssh.enable` | Whether other computers may come in with ssh. It opens port 22 by itself. |
| `services.cron.enable` | Whether jobs run at their hours. |
| `networking.firewall.allowedTCPPorts` | The ports that are open. The ones you leave out are closed. |
| `users.users.player.extraGroups` | The groups you are in. Without "wheel" in it, sudo refuses you. |

Any service your network knows can be turned on the same way: write services, a dot, its name, a dot and enable. A database engine also takes ensureDatabases, a list of the databases it should have. NixOS makes the ones that are missing and never drops one.

A file copied from a real NixOS may say things that mean nothing here, such as the time zone or the keyboard. They are accepted, and the answer names them.

## Trying before you change

Table: The ways to rebuild

| Command | What it does |
| --- | --- |
| `nixos-rebuild switch` | Makes the machine what the file says, now and at every start. |
| `nixos-rebuild test` | Makes it now, and forgets it at the next start. |
| `nixos-rebuild boot` | Changes nothing now, and starts that way next time. |
| `nixos-rebuild build` | Only says whether it can be made. |
| `nixos-rebuild dry-activate` | Says what would change, and changes nothing. |

To use a program once, without writing it down, type nix-shell -p and its name. It is there until you type exit.

```command
id: jsc:command/linux/nixos-rebuild
```

```command
id: jsc:command/linux/nix-shell
```

## When a part changes, and when you forget a name

nixos-generate-config writes hardware-configuration.nix again from what is in the case, which you do after putting a new part in. It leaves your configuration.nix alone, and writes one only when there is none.

```command
id: jsc:command/linux/nixos-generate-config
```

nixos-help opens this page in the terminal, so you can look a name up beside the file.

```command
id: jsc:command/linux/nixos-help
```

## If something goes wrong

> [!PROBLEM] The answer says a name does not exist.
> It shows the line and the name it thinks you meant. Nothing was changed: correct the line and rebuild.

> [!PROBLEM] The answer says a semicolon is missing.
> The line above the one it shows has no semicolon at its end.

> [!PROBLEM] The rebuild says a program is not on the Mirror.
> Your network's Mirror does not have it. Take it out of the list, or put the program on the Mirror ([](jsc:mirror)).

> [!PROBLEM] The computer has no configuration.nix.
> Type sudo nixos-generate-config. It writes one from what the computer is now.

> [!SEE] jsc:nixos_generations, jsc:nixos_by_hand, jsc:nixos_and_cachyos
