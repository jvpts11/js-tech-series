---
section: prompt_system
order: 244
---
# hostname and the Data Compressor

Two small verbs that answer one question each: what this computer is called on the network, and whether a server is packing its disks.

## hostname

hostname prints the name the network knows this computer by: the one other computers type after ssh or ping ([](jsc:addresses)). The installer asks for it, and a computer that was given none is called pc-, srv- or mainframe- and six characters.

On Frames, hostname only prints it. To change it, open Settings, System, Rename this PC, or type config hostname and the new name ([](jsc:machine_verbs)). A hostname has lower case letters, digits and hyphens, at most 63 of them, with no hyphen at either end.

```command
id: jsc:command/frames/hostname
```

## datacomp

datacomp says what the Data Compressor is doing on a storage server. The Data Compressor is a service you install on a server in a rack ([](jsc:network_services)). It packs the items kept on the server's bay drives, so that each drive holds a fifth more, and each read takes two more ticks for it.

Type datacomp status to see whether it is packing, which drives it acts on and how much it has packed so far. On a server with no drive bays it is installed all the same and stays idle, and installing it there says so.

```command
id: jsc:command/frames/datacomp
```

## If something goes wrong

> [!PROBLEM] hostname NAME says: "sethostname: Use the System Control Panel to change the computer name."
> The Command Prompt of Frames does not change the name with hostname. Use Settings, or config hostname.

> [!PROBLEM] config says that the name is not a hostname.
> Take out the spaces, the accents and the signs other than a hyphen: steves-pc, not steve's pc.

> [!PROBLEM] The prompt does not know datacomp.
> The Data Compressor is not installed on this computer. Install it on the server whose drives you want packed ([](jsc:software_verbs)).

> [!SEE] jsc:addresses, jsc:machine_verbs, jsc:network_services
