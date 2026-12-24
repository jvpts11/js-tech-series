---
section: wrk_fault_parts
order: 763
---
# It was never the machine

You have put it in a guest, in a zone, in a container and in three pods, and it still does not work. Congratulations: it now fails the same way everywhere. That is called a bug, and unlike the machine, it can be mended.

Go down this list, and stop at the first line that is true.

Table: Whose fault it is

| What you see | Whose fault it is |
| --- | --- |
| Nothing answers, not even to ssh | The host started again, and the guests stayed off. |
| The code 137 | The limit. Give it a bigger one. |
| No room for the last guest | The sum in [Your first guest](jsc:wrk_guest_page). You skipped the host's share. |
| A port is already allocated | The other container, which says the same about yours. |
| It works by address and not by name | The name. Look for two machines that share it. |
| It works inside, and not from another computer | The firewall, on one side or the other. |
| None of these | Yours. |

For the last line, read the log. `harborer logs` has a container's, `systemctl status` and a name have a service's ([](jsc:services)). The answer is usually in the last ten lines, and usually in English.

Then write down what it was. Next year somebody will say it works on their machine, and you will know which chapter to open.

> [!SEE] jsc:services, jsc:firewalls, jsc:addresses
