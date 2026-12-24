---
section: wrk_iron_parts
order: 755
---
# Servers that come apart

Linux splits a machine because somebody thought it would be useful. The big makers split theirs because somebody was paying. Two of them are in this world, each on its own hardware.

Table: Two servers, two ways to come apart

| | Integrity VM | Logical Domains |
| --- | --- | --- |
| Runs on | PK-UX, on an Itanic server | Solarix, on a SPARC T server |
| The host keeps | 1 core and 1.5 GB | An eighth of the threads, and 4 GB |
| A guest pays | 8% of its processors | About 2% |
| Make one | `hpvmcreate -P shop -c 1 -r 2G` | `ldm add-domain shop` |
| Size it | `hpvmmodify -P shop -c 2 -r 4G` | `ldm set-vcpu 16 shop`, then `ldm set-memory 8G shop` |
| Start it | `hpvmstart -P shop` | `ldm bind shop`, then `ldm start shop` |
| List them | `hpvmstatus` | `ldm list` |

Integrity VM is software, so each guest pays it 8% for the trouble. On the SPARC T the firmware does the splitting, long before the system is awake, so the guest pays about 2%. That difference is the whole sales talk, and you have now had it for nothing.

`hpvmconsole -P shop` opens a window on a PK-UX guest's own screen, from its firmware to its login. It is a machine pretending to be a machine, down to making you wait while it starts.

> [!PROBLEM] The answer is "This machine cannot run virtual machines."
> Each hypervisor knows its own maker's hardware and nobody else's. For a server that is neither of these two, use Linux.

> [!SEE] jsc:virtual_machines, jsc:solarix_zones, jsc:pk_ux_editions
