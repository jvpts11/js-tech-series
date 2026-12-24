---
section: social_and_media
order: 89
icon: jsc:personal_computer
---
# Messenger

Messenger lets the people on a network talk to each other, in one room for everybody or two by two. Two programs make it work, both by Midsoft and of the Standard era. On the desktop, the program is called Midsoft Messenger, and it is the window you talk in. The Messenger Service keeps the conversations, and it runs on a server in a rack.

> [!DEFINE] Midsoft Messenger
> The desktop window of Messenger, where you read and type your messages.

> [!DEFINE] Messenger Service
> The service on a rack server that keeps a network's conversations for every Midsoft Messenger on it.

## Setting it up

1. Install the Messenger Service on a server in a rack of the network, and leave the server on ([](jsc:server_racks)). A Personal Computer or a Mainframe cannot host it.
2. Install Midsoft Messenger on each computer that talks. On Frames it needs XP or newer. ChromoOS has it already.
3. Open it. When it reaches the service, the people of the network are in the list on the left.

The service comes on a USB stick and the program on a DVD. Find them in the abandoned buildings of the Standard era, a Midsoft office above all ([](jsc:abandoned_buildings)), or buy them from a Programmer ([](jsc:computer_villagers)). From a Mirror that holds them, install `msgsvc` on the server and `messenger` on the computers ([](jsc:programs)). Each takes 48 megabytes (MB) of disk space.

## The window

Table: Parts of Messenger

| Part | What it does |
| --- | --- |
| Roster | The people on the network, under On the network; Everybody is the one room they all read, and it shows the network's own name and how many people are on it. Click a name to talk to that person alone. The mark beside it is green while they are there. |
| Conversation | What has been said, on the right, each line under the name of its sender. |
| Compose line | Where you type a message. |
| Send | Sends the message. |
| Nudge | Sends a nudge to the others. |

Press [[Enter]] to send a message. A message holds at most 200 characters. The window asks the server for news every 2 seconds. When you nudge, the other computers show a line that says a nudge was sent, with the name of the sender.

## Messenger on a portable

A smartphone or a tablet of the Standard era or later can install the Messenger too ([](jsc:portables)). It talks to the same Messenger Service, so it needs a server in a rack of the network that runs it, and it shows the same people. It lists the rooms and the people you can talk to alone. Open a room to read what was said, with your own words on the right, and type in the field under it. In a room of many, another person's line has their name over it. When you put the phone or tablet down with the app open, the room is told you have gone. While you are not reading, a message for you comes as one of the portable's alerts.

## Limits and cost

The service keeps the last 500 messages. When there are more, the oldest are dropped. Its history lives on the server, not on either computer, so a conversation is there when you sit at any computer of the network. It goes with the server if the server is taken away.

The service costs 8 MB of memory before anyone connects, and 2 MB more for each person who is connected. Each message takes its own text and a little overhead. The bar at the foot of the roster shows what the service weighs.

## Deleting conversations

Whoever is at the server that runs the Messenger Service deletes the conversations it keeps. There, the roster shows a Kept conversations button, whose window lists every conversation with who took part, how many lines it holds, its size and when it was last spoken in, and deletes one or all of them. A deleted conversation leaves every Messenger at once, without a word to anybody.

The server's prompt does the same with msgsvc: msgsvc list numbers the conversations, msgsvc delete 2 deletes the second, msgsvc delete --all deletes every one, and msgsvc status says what the service keeps and weighs ([](jsc:prompt_mainframe_verbs)).

## If something goes wrong

> [!PROBLEM] The window says No Messenger Service on this network.
> Install the Messenger Service on a server in a rack of this network, and let it run. If it is installed, check that the server is on.

> [!PROBLEM] The Messenger Service does not install.
> It installs only on a server in a rack. A computer on a desk refuses it.

> [!PROBLEM] A friend is not in the list.
> The list shows who has Messenger open now, on this same network, and those you have already talked to alone. Ask them to open it.

> [!SEE] jsc:server_racks, jsc:server_router, jsc:mainframes
