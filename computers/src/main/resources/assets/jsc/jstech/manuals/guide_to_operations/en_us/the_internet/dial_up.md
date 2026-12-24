---
section: the_internet
order: 170
icon: jsc:modem_hayzes_accura_56k
shows: [jsc:modem_hayzes_smartmodem_2400b, jsc:modem_hayzes_accura_56k, jsc:modem_hayzes_accura_v92]
covers_family: jsc:dial_up
---
# Dial-up

Before WAN Gateways, a network reached another over the telephone. A Personal Computer with a modem dials another network's modem; while the call lasts, the two networks are federated, as a gateway's line federates them, only slower. You have no cable to lay: the telephone network is the world's, and a modem reaches any other modem in the same dimension by its number.

> [!DEFINE] Modem
> An expansion card that dials another computer's modem over the telephone and carries its network's traffic.

Table: The modems

| Modem | Slot | Speed | Handshake | Lag a call |
| --- | --- | --- | --- | --- |
| Hayzes Smartmodem 2400B | ISA | 2,400 bps, about an item a second | 6 seconds | 260 ms |
| Hayzes Accura 56K | ISA | 53,333 bps, about three items a second | 15 seconds | 180 ms |
| Hayzes Accura V.92 | PCI | 56,000 bps, about four items a second | 7 seconds | 140 ms |

A call runs at the slower modem's speed. Every modem is given a telephone number, as 555-0142, the first time it is put in a computer, and keeps it wherever it goes; its tooltip says it.

## What you need

- Two networks in the same dimension, each with a Mainframe of its own ([](jsc:first_network)).
- On each, a Personal Computer with a modem in a slot of its kind. No other computer takes a modem ([](jsc:personal_computers)).
- A system that dials: Frames 95 or XP, Linux or a BSD.
- The other modem's number, and the password its owner set. Ask them for both.

## Dialling

> [!DEFINE] Dial-Up Networking
> Frames' program that dials other networks' modems and answers their calls.

On Frames 95 and XP, Dial-Up Networking dials.

1. Open Dial-Up Networking and double-click Make New Connection. Its Connect To window opens.
2. Type the user name, the password and the phone number.
3. Press Connect. The modems shake hands for a few seconds, and the window says Connecting to and the number.
4. When it says Connected to, the networks are joined. The window tells the call's speed, how long it has lasted and the lag of a call across it.
5. Press Disconnect to hang up.

A new connection takes the name of the network it reached.

On Linux, `wvdial` dials what `/etc/wvdial.conf` says (a `[Dialer Defaults]` section with `Phone = `, `Username = ` and `Password = ` lines), and `poff` hangs up. On the BSDs, `ppp -background label` dials a label of `/etc/ppp/ppp.conf` (`set phone`, `set authname`, `set authkey`), and `pppctl /var/run/ppp quit` hangs up.

While a call is up, the modem's lights stand in the corner of the taskbar. Frames 95 shows two small lights in the network's place, which flicker as the call carries; Frames XP shows two little screens, and holding the pointer over them tells the speed and how long the call has lasted. On a Linux desktop with GNOME 2, the Modem Lights applet in the panel says the line is up, its speed and the time online.

## Answering

A modem answers only when its computer lets it. On Frames:

1. In Dial-Up Networking, open the Connections menu and pick Dial-Up Server...
2. Choose Allow caller access, and set a password with Change Password...
3. Tick what a caller's network may do here: See our items, Take items, Send items, Craft here, Call our servers, and Relay for other networks.
4. Press Apply. The status line then names the caller and the call's speed, and Disconnect User ends it.

On Linux, `pppd passive password word` answers, and `poff -a` stops it.

The answering network may do nothing on the caller's: a caller only reaches out. Both computers must be running on networks with a Mainframe of their own, and two computers of one network cannot call each other.

## How to make them

The Smartmodem 2400B is made at the Vintage bench, and the two Accuras at the Legacy one ([](jsc:electronics_workbench)).

```recipes
type: jsc:vintage_electronics
making: jsc:modem_hayzes_smartmodem_2400b
```

```recipes
type: jsc:legacy_electronics
making: jsc:modem_hayzes_accura_56k
```

```recipes
type: jsc:legacy_electronics
making: jsc:modem_hayzes_accura_v92
```

## If something goes wrong

> [!PROBLEM] Dialling says NO ANSWER.
> Nothing answers at that number in this dimension: the computer is off, its chunk is not loaded, its modem was taken out, or its Dial-Up Server takes no calls.

> [!PROBLEM] Dialling says BUSY.
> That modem is in another call. A modem holds one call at a time, so try again later.

> [!PROBLEM] The call drops with NO CARRIER.
> One of the computers went off, lost its modem or its network, or its chunk was unloaded. Dial again once it is back.

> [!PROBLEM] The computer did not accept the user name and password.
> The answering computer's Dial-Up Server has a password; type the one it was set to.

> [!PROBLEM] It says this computer is on no network to federate.
> A call joins two networks, so this computer needs one, with a Mainframe of its own. Join its network cable to a router first ([](jsc:first_network)).

> [!SEE] jsc:wan_gateways, jsc:interdimensional_links
