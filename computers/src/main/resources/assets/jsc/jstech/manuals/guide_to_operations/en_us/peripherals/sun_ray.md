---
section: peripherals
order: 79
icon: jsc:sun_ray
covers: [jsc:sun_ray, jsc:smart_card]
---
# The Sun Ray and the smart card

The Sun Ray 1 is a desktop unit with no system of its own: it shows a session that lives on a Solarix server. With one server you give a desk to every player: each unit is a screen, and each player carries their work in a smart card. It takes no energy, and no monitor.

You need a network ([](jsc:first_network)), a running computer on it with Solarix 8 or later ([](jsc:solarix_editions)), and Sun Ray Server Software installed on that computer, as any program is ([](jsc:programs)). Then:

1. Place the Sun Ray and bring a data cable of that network to its back, where its socket is.
2. Click it with a Payflex Smart Card in your hand. The card goes in, and the lamp turns from amber to green.
3. Click it again to sit down at the card's session.
4. Sneak-click it with an empty hand to take the card out.

With the card out, the session waits on the server. Put the card into any other unit of the network and the session shows on that one, as you left it. A session ends when the server restarts. A card is written with its number and its owner the first time it goes into a unit. A unit with no card in it asks for one: "Insert your card".

> [!DEFINE] Session
> What a smart card shows on the server: its windows and programs, kept on the server whichever unit shows them.

On the server, `utwho` lists the sessions and `utwho -c` every unit that spoke to it, 32 units at most. Sun Ray Administration shows the same in a window.

> [!DEFINE] Sun Ray Server Software
> The program a Solarix server runs to serve its desktop to the Sun Ray units on its network.

> [!DEFINE] Sun Ray Administration
> The server's window of its units, cards and sessions, where you restart a unit or end a session.

## How to make it

The unit and its card are assembled at the Legacy Electronics Workbench, or at a bench of a later era ([](jsc:electronics_workbench)).

```recipes
type: jsc:legacy_electronics
making: jsc:sun_ray
```

```recipes
type: jsc:legacy_electronics
making: jsc:smart_card
```

## If something goes wrong

> [!PROBLEM] The unit says no server answers.
> No running Solarix computer on its network has Sun Ray Server Software: install it, switch that computer on, or cable the unit to that computer's network.

> [!PROBLEM] The unit only says "Insert your card".
> It has no smart card in it. Click it with one in your hand.

> [!SEE] jsc:peripherals, jsc:solarix_editions
