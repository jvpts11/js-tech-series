---
section: peripherals
order: 79
icon: jsc:sun_ray
covers: [jsc:sun_ray, jsc:smart_card]
---
# The Sun Ray and the smart card

The Sun Ray 1 is a desktop unit with no system of its own: it shows a session that lives on a Solarix server. Cable it to the network, and run Sun Ray Server Software on a Solarix server of that network.

Put a Payflex smart card into the unit, and it shows that card's session on the server. Take the card out and the session waits there; put the card into any other unit of the network and the session shows on that one, as you left it. A card is written with its number and its owner the first time it goes into a unit. A unit with no server answering on its network says so.

> [!DEFINE] Session
> What a smart card shows on the server: its windows and programs, kept on the server whichever unit shows them.

On the server, `utwho` lists the sessions and `utwho -c` every unit that spoke to it.

> [!DEFINE] Sun Ray Server Software
> The program a Solarix server runs to serve its desktop to the Sun Ray units on its network.

> [!DEFINE] Sun Ray Administration
> The server's window of its units, cards and sessions, where you restart a unit or end a session.

## If something goes wrong

> [!PROBLEM] The unit says no server answers.
> No Solarix server on its network runs Sun Ray Server Software: install it, or cable the unit to that server's network.

> [!SEE] jsc:peripherals
