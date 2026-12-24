---
section: gateway
order: 165
---
# The Gateway Manager

The Gateway Manager is a desktop program. It lists the Network Gateways on this computer's ports, and it is where you set what ComputerCraft may do through each one, and see what it did.

It does not come with your system. It is a program of the Legacy era ([](jsc:eras)): find its CD in the abandoned buildings of that era ([](jsc:abandoned_buildings)), buy it from a Programmer ([](jsc:computer_villagers)), or install it from the Mirror of the network, where it is called gatewaymgr ([](jsc:programs)). It runs on Frames XP and later, and on the desktops of the other systems. Install it on the host, which is the computer the Gateway is linked to ([](jsc:network_gateway)). Without it, the [gateway command](jsc:gateway_command) does the same from the prompt.

> [!DEFINE] Ceiling
> The highest priority that any request from a ComputerCraft program may carry.

> [!DEFINE] Call cap
> The number of calls per game tick that the Gateway answers for a ComputerCraft program.

Select a Gateway in the list on the left, then use the tabs and the buttons on the right. Until a Gateway is linked to one of this computer's ports, the list says none linked yet.

{{table}} shows the four tabs.

Table: The four tabs

| Tab | What it shows or sets |
| --- | --- |
| Status | The link, the Mainframe, the budget, the buffer, the calls served and the latest log lines. |
| Permissions | The four settings: reading, operations, the priority ceiling and the calls a tick. |
| Computers | The ComputerCraft computers attached to the Gateway, with ID, LABEL, STATE, AGENT and LAST SEEN. |
| Log | The last 40 things the Gateway did, with WHEN, WHO and RESULT columns. |

The Status tab has two cards. THIS SIDE says "Linked to" and the host's name, or "Not linked", and it says whether the Mainframe is online or offline. COMPUTERCRAFT SIDE says CC: Tweaked with its version, or that CC: Tweaked is not installed.

The budget line shows the share of each tick that the Gateway's calls take from the host's programs, such as "Budget: 12% of a tick".

## The buttons

Table: The buttons

| Button | What it does |
| --- | --- |
| Rename | Opens the RENAME GATEWAY dialog, with APPLY and CANCEL. |
| Identify | Blinks the Gateway's lamps for 3 seconds. |
| Clear buffer to network | Sends the items in the buffer to the network. |
| Open the log | Opens the Gateway's log. |
| Open Network | Opens the Network program on this computer. |

On the Permissions tab, click a box to turn reading or operations on or off. Pick the ceiling with LOW, MEDIUM or HIGH, and the calls a tick with 4, 8 or 16 calls.

On the Computers tab, Turn on, Reboot, Shutdown and Test event act on the ComputerCraft computers attached to the Gateway. Turn on, Reboot and Shutdown need an agent program on the ComputerCraft computer, which the game does not have yet, so for now they only answer that the agent is not there. Test event works, and sends the jsc_test event ([](jsc:computercraft_side)).

## Setting up a new Gateway

1. Open the Gateway Manager on the computer that has the Gateway on its port.
2. Select the Gateway in the list on the left, and give it a name you know it by with Rename.
3. Open the Permissions tab, and turn off what ComputerCraft should not do: reading and operations are both on in a new Gateway ([](jsc:gateway_permissions)).
4. Choose the priority ceiling and the calls a tick.
5. Open the Status tab to check the link and the Mainframe.
6. Press Test event: a ComputerCraft program that waits for jsc_test hears it, and the Log tab says how many computers it reached.

## If something goes wrong

> [!PROBLEM] The message "select a gateway first" appears.
> No Gateway is selected. Click one in the list on the left, then press the button again.

> [!PROBLEM] The message "CC: Tweaked is not installed" appears.
> The ComputerCraft side is missing. Install CC: Tweaked to use it.

> [!PROBLEM] The message says an action needs the agent on the ComputerCraft computer.
> The action needs a program on that ComputerCraft computer, and none is there. Turn on, Reboot and Shutdown always give this answer; use Test event, or switch the ComputerCraft computer on and off by hand.

> [!PROBLEM] The message "no Mainframe on this network" appears.
> Operations need a running Mainframe. Put one on the network ([](jsc:mainframes)).

> [!PROBLEM] The message "the buffer is empty" appears after Clear buffer to network.
> Nothing is in the buffer to send. Put items in it yourself, or have a ComputerCraft program pull them in.

> [!SEE] jsc:gateway_permissions, jsc:gateway_command
