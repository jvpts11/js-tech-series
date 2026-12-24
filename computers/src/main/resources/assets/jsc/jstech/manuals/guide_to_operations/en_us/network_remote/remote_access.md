---
section: network_remote
order: 109
icon: jsc:personal_computer
---
# Remote access: ssh and Remote Control

Being on the same network is what lets you reach another computer. The secure shell (ssh) command opens the prompt of another computer of your network in the terminal you are at. With it you set up a server in a rack, or look at the Mainframe, without walking to its monitor, or when it has none.

You install nothing for it: every system with a prompt has the command. Both computers only have to be on, each with a system, and on the same network ([](jsc:what_a_network_is)).

1. Type ssh on its own to see the machines you can reach, each with its name, its address and what it is.
2. Type ssh and the host name of the machine you want, such as ssh vault.
3. Work there. While you are in, the prompt starts with the other computer's name in brackets, such as [vault], so you always know where a line goes.
4. Type exit to leave it. Closing the window leaves it too.

A machine answers to its host name, its full name, its address, the name its owner gave it, the id of its node or the name of its system, as long as that name picks out exactly one machine. You can reach every other computer of the network: the Mainframe, the computers on desks, the Mining Computers, each server in a rack, the nodes of a supercomputer and the virtual machines that run on a server. You cannot reach the computer you sit at.

Access needs no password: being on the same network is what grants it ({{table}}).

Table: Messages of ssh

| Message | What it means |
| --- | --- |
| Connected to <machine>. Type exit to return. | The session is open on the other computer. |
| <name>: host not found on this network | No machine on your network has that name; type ssh alone to see the names. |
| <name> matches <n> machines (<names>) - use the host name or node id | Several machines answer to that name. Use the host name or the node id instead. |
| connect to host <name>: machine is powered off | The machine is off. Switch it on. |
| connect to host <name> port 22: Connection refused | The machine refuses other computers: its remote setting is off. |
| connect to host <name> port 22: Connection timed out | A firewall closes port 22, on that machine or on yours. |
| Connection closed by remote host. The line was not run. | The other computer went off, or began to refuse others, while you were in it. You are back at your own prompt. |

What you type there runs on the other computer, with its processor, its disks and its programs. A text editor works too: the file you open and save is the other computer's. A program that opens a window or draws a screen of its own does not, and answers "cannot open display". For those, use a [remote desktop](jsc:remote_desktop) or Remote Control.

## Refusing the others

A computer can refuse the others: its remote setting decides it, for every way in over the network at once.

Table: The remote setting

| Command | What it does |
| --- | --- |
| `config remote on` | Other computers may work on this one. This is the default. |
| `config remote off` | Other computers cannot work on this one. |

With it off, ssh is refused, [Courier](jsc:courier_and_beacon) calls the computer unreachable, Remote Control does not list it, no [remote desktop](jsc:remote_desktop) opens on it, and no program of another computer runs on it. On a desktop, Remote programs in Settings, on the Network page, is the same switch. [TeamPeeker](jsc:teampeeker) does not ask it: whoever has the code its window shows gets in.

Remote Control is the point-and-click way into the network's other machines ([](jsc:remote_control)).

> [!DEFINE] Remote Control
> The desktop program that takes over another machine of the network and shows it on your screen.

## If something goes wrong

> [!PROBLEM] host not found on this network
> Check the name with ssh alone, or in the Devices tab of the Network Manager. The machine must be on the same network.

> [!PROBLEM] machine is powered off
> Switch the machine on.

> [!PROBLEM] Connection refused, or cannot run programs
> The other computer has config remote off. Turn it on there, at its own monitor, with config remote on.

> [!PROBLEM] Connection timed out
> A firewall closes port 22. Let it in on the other computer, and out on yours ([](jsc:firewalls)).

> [!PROBLEM] cannot open display
> The program you started draws its own screen, which ssh does not carry. Take over the machine with Remote Control instead ([](jsc:remote_control)).
