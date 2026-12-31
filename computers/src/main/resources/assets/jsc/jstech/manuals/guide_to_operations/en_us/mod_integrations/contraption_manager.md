---
section: mod_integrations
order: 164
---
# The Contraption Manager

The Contraption Manager shows everything of yours that moves: ships, trains, cranes, tunnel bores. It finds what is aboard each one, lets you set it from a panel you put together, and keeps rules that work it when you are not there.

> [!DEFINE] Contraption Manager
> A program that lists the moving things the network reaches, shows what is aboard each, and works them.

> [!DEFINE] Hull
> The blocks of a contraption that do nothing of their own: planks, wool, glass. The program leaves them out of its list.

It knows Create's contraptions and trains, Create Aeronautics' ships and J's Core's own moving structures. None of those mods is needed for it to be installed ([](jsc:create)).

## What it needs

1. A computer on the network, with a desktop of the Legacy era or newer, and the program on it ([](jsc:programs)).
2. The network's Mainframe on.
3. Something aboard that is on the same network: a computer with a Wi-Fi card, in reach of an access point ([](jsc:wireless)).
4. For each thing you want to set, a Redstone Interface or a Rotational Interface aboard, joined to a computer aboard by a Peripheral Cable, with a name typed on its screen.

It worked when the contraption is listed under IN REACH, with a dot beside its state.

## Aboard

Pick a contraption at the left. The Aboard page draws it block by block: drag to turn it, and use the wheel to come closer. A train is drawn a car at a time. The numbers on the drawing are the things in the list beside it.

{{table}} shows what it lists.

Table: What is listed aboard

| Thing | What it shows |
| --- | --- |
| Computer | Its system, and whether it is on. |
| Redstone Interface | The signal it gives, from 0 to 15. |
| Rotational Interface | The speed it turns its shaft at, in RPM. |
| Hold | How many items the chests and barrels aboard hold, together. |

Press a thing to set it, under the list. A signal has fifteen steps, and a shaft has Back, Stop and Ahead. Rename gives it a name of its own. Below the drawing you read the height, the speed, the heading and what it carries. For something that turns where it stands, such as sails on a bearing, the speed is how fast it turns, in RPM. The kinetic network's bar needs a Rotational Interface aboard to read it.

Stop all, at the top, sets every signal and every shaft aboard to nothing.

## Controls

The Controls page is a panel you put together. Drag a thing from the Aboard list onto the word Controls, or pick it and press Add to the panel. A signal can be a lever of fifteen steps or a switch, and a shaft is a dial.

Press Edit to change what a card is or to take it away. The panel is kept by the network, so everybody who opens the program sees the same one. Beside the cards are the height of the last ten minutes, for what flies, and the rules.

## Rules

A rule sets things by itself: when one thing becomes so, it does another.

1. Press New rule.
2. Choose what it looks at: the height, the speed, the stress of the kinetic network, how full the hold is, or a thing aboard.
3. Choose under, over or is, and the number.
4. Choose what it sets, and to how much. One rule can set up to three things.

For example, "when the height is under 60, set Burner to 12" brings a ship back up. A rule acts once, at the moment what it looks at becomes so. It acts again only after that has stopped being so. The switch beside it turns it off without losing it.

The Mainframe keeps the rules and works them once a second while the contraption is in reach. A ship that flies out of the network's reach is on its own. For that, press Write them as Sigma: it saves the rules as a script you can run on the computer aboard ([](jsc:book_of_sigma)).

> [!NOTE]
> It does not steer. It sets what has a name aboard, and the rules do no more than that. Where a train goes is still for its schedule.

## If something goes wrong

> [!PROBLEM] My ship is not in the list.
> No computer aboard is on this network. Put a Wi-Fi card in one, join it to the network's Wi-Fi from its desktop, and stay in reach of an access point.

> [!PROBLEM] It is under OUT OF REACH.
> It was here before, and is now too far from an access point, or its chunks are not loaded. The program tells when it was last seen.

> [!PROBLEM] My burner is not among the things aboard.
> The burner itself is hull. Put a Redstone Interface against it, join it to a computer aboard with a Peripheral Cable, and give the interface a name.

> [!PROBLEM] A rule does nothing.
> Its switch is off, or what it looks at is so already and was so before you wrote it. It acts when that changes.

> [!PROBLEM] The kinetic network's bar is empty.
> There is no Rotational Interface aboard. One set to READ is enough ([](jsc:create)).

> [!SEE] jsc:create, jsc:wireless, jsc:the_network
