---
section: library_readings
order: 457
---
# Wireless: the machine's Wi-Fi

A computer with a Wi-Fi card joins its network through an access point ([](jsc:wireless)). A program can read how: whether it joined, through which access point, at which standard, and how fast the link carries. You read it through Wireless, a built-in type of System.Machine: write using System.Machine.\*; at the top of the file. Wireless came with Sigma# 3 ([](jsc:sigma_version_three)).

{{table}} shows the members of Wireless.

Table: Wireless members

| Member | What it gives |
| --- | --- |
| `Wireless.Joined` | True when the machine is on its network through an access point. |
| `Wireless.AccessPoint` | The access point's name, as its network lists it, or empty text when the machine has not joined one. |
| `Wireless.Standard` | The standard of the machine's Wi-Fi card, such as 802.11n, or empty text when it has no card. |
| `Wireless.Speed` | How many items a tick the link carries: the speed of the older of the card and the access point. It gives 0 when the machine has not joined. |
| `Wireless.Signal` | How strong the access point's signal is where the machine stands, from 100 beside it to 0 at the edge of its reach. It gives 0 when the machine has not joined. |

The signal only tells you how far away the access point is: the link carries at full speed anywhere in its reach.

A machine on a data cable has not joined by Wi-Fi, even with a card in it: the cable carries it. To know whether the machine is on a network at all, by cable or by Wi-Fi, read Computer.Online.

These lines, inside a method of a program, print the link:

```sgs Wifi.sgs
if (Wireless.Joined) {
    Console.PrintLine(Wireless.AccessPoint + ", signal " + Wireless.Signal + "%");
    Console.PrintLine("" + Wireless.Speed + " items a tick");
}
```

> [!DEFINE] Access point
> A network device that gives the wireless network to the computers and the portable devices around it.

## If something goes wrong

> [!PROBLEM] Wireless.Joined gives false, though the machine has a card.
> No access point reaches it, its system has not joined the network's Wi-Fi, or a data cable carries it instead ([](jsc:wireless)).

> [!PROBLEM] Wireless.Standard gives empty text.
> The machine has no Wi-Fi card.

> [!SEE] jsc:wireless, jsc:computer_info
