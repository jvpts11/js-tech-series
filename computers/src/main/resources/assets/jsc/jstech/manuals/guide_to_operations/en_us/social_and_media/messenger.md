---
section: social_and_media
order: 89
icon: jsc:personal_computer
---
# Messenger

Messenger lets people talk to each other: friends two by two, and rooms of as many as you like. You have an account in it, with a name and a picture, and it is the same account on every computer of the network and on your phone. Two programs make it work, both by Midsoft and of the Standard era. Midsoft Messenger is the program you talk in. The Messenger Service keeps the accounts and everything said, and it runs on a server in a rack.

> [!DEFINE] Midsoft Messenger
> The program of Messenger on a desktop, where you see your friends and talk to them.

> [!DEFINE] Messenger Service
> The service on a rack server that keeps a network's accounts, rooms and conversations.

## Setting it up

1. Install the Messenger Service on a server in a rack of the network, and leave the server on ([](jsc:server_racks)). A Personal Computer or a Mainframe cannot host it.
2. Install Midsoft Messenger on each computer that talks. It runs on every desktop, Frames 95 among them. ChromoOS has it already.
3. Open it and choose Make an account.

The service comes on a USB stick and the program on a DVD. Find them in the abandoned buildings of the Standard era, a Midsoft office above all ([](jsc:abandoned_buildings)), or buy them from a Programmer ([](jsc:computer_villagers)). From a Mirror that holds them, install `msgsvc` on the server and `messenger` on the computers ([](jsc:programs)). Each takes 48 megabytes (MB) of disk space.

## Your account

Making an account asks for four things, one page at a time:

- **Your name**, which the others see, and your address under it. The name can change later. The address stays: `dev` on the network whose domain is iron-works.com is `dev@iron-works.com`.
- **Your picture**: your skin, an item, or any picture file on the computer.
- **Your password**. Leave it empty and nobody but you opens the account, on any computer.
- **Friends** to ask, by their address.

After that you sign in with your address and password, and choose how you come in: Available, Busy, Away or Not here. Remember me on this computer fills in your address next time. Sign in by itself takes you straight to your friends. Both are only for you: another player who sits at the same computer is asked who they are.

Click your own picture to change your name, picture or password. Click how you are to change it, to say a few words that show beside your name, or to sign out.

If you forget your password, choose I forgot my password. Whoever keeps the server is told, and gives you a new one.

## Friends

Add a friend finds people of this network by their name or address. Write a few words to go with it if you like. They get your ask and answer Be friends, Not now or Block. The ask shows the friends you both have.

A friend who is here has a mark beside their picture: green for available, red for busy, amber for away. Those who are not here are in a group of their own, with when they were last seen. You can write to them all the same. What you write waits on the server and is there when they come in.

Click a friend with the right button to remove or block them. Blocking is quiet: the other is not told, and only sees that you are not here.

## Talking

How Messenger looks depends on the system, as the messengers of its time did. On Frames 95, XP and 7 and on Quince, each conversation is a window of its own. On the Linux desktops they are tabs of one window. On Frames 10 and later, the conversations are listed beside the one you have open.

Type and press [[Enter]] to send. A line holds at most 200 characters, and `:)` becomes a smile. While somebody writes to you, the window says so. A nudge shakes the other's conversation. When something is said where you are not looking, a notice comes up in the corner.

[[Ctrl]]+[[F]] goes to the search for people. Where one window holds every conversation, [[Ctrl]]+[[Tab]] goes to the next one, and with [[Shift]] to the one before. Where each has a window of its own, the arrows walk the list of friends, and [[Enter]] opens the conversation.

## Files and pictures

Send a file sends any file of the computer. It travels to the server at the speed of the network, so a large one over a slow cable takes a while, and you can give it up until it is taken. The other chooses Take it, and the file goes to the Downloads folder of the computer they are on, or No. Until then it takes room on the server's disk. If the disk is full, the file does not go.

Picture sends a picture, from Paint or from a phone, and shows it in the conversation. Click one to save it. Pictures, and files sent to a room, stay on the server as long as the conversation does.

## Rooms

Make a room gives it a name, says what it is for, and chooses who can find it:

Table: Who can find a room

| Choice | Who comes in |
| --- | --- |
| Private | Only who is invited. |
| Open | Anyone on this network. |
| Wide open | People of the networks this one is federated with too. |

Whoever makes a room owns it, and has a crown beside their name. The owner lets others invite or only talk, takes people out, and deletes the room, all in Room settings. If the owner leaves, the room passes to whoever has been in it the longest. Find a person or room looks through the names of the ones you can come into.

Every service starts with one open room, Everybody, and each new account is put in it.

## Friends on other networks

When two networks are federated ([](jsc:wan_gateways)) and both run the Messenger Service, their people can be friends. Add them by the whole address, as `rosa@old-iron.com`. Your list shows them under the name of their network. Each side keeps the conversation on its own server. If the link between the networks goes down, they show as not here until it is back.

## Messenger on a portable

A smartphone or a tablet of the Standard era or later can install the Messenger too ([](jsc:portables)). Sign in with the same account, or make one there. It has four pages: Talks, People, Rooms and You. A picture shows in the conversation, and a file is taken on a computer. While you are not reading, what is said to you comes as one of the portable's alerts.

## Keeping the service

On the server's own desktop, open the program Messenger Service. It has four pages:

- **Accounts**: who has one, how they are, and where they were last. New password sets one for somebody who lost theirs. Send out signs them out of every machine. Delete takes the account away.
- **Rooms**: every room, who owns it and what it weighs. Delete takes one away.
- **What it keeps**: every conversation, by its size and when it was last spoken in. Conversations between two people have a lock. You can delete them, but not read them.
- **Rules**: whether the service asks for accounts at all, and whether people of other networks can be friends here.

With Ask for an account off, nobody signs in. Whoever opens Messenger is in it under their own name, and the list shows everybody on the network.

At the prompt of the server, msgsvc does the same:

Table: What msgsvc does

| Command | What it does |
| --- | --- |
| `msgsvc accounts` | Lists who has an account and who is here. |
| `msgsvc rooms` | Lists the rooms and who owns them. |
| `msgsvc passwd kai torches` | Gives the account kai the password torches. |
| `msgsvc list` | Numbers the conversations, with their sizes. |
| `msgsvc delete 2` | Deletes the second one. With `--all`, every one. |
| `msgsvc status` | Says what the service keeps and weighs. |

A deleted conversation leaves every Messenger at once, without a word to anybody.

## Limits and cost

The service keeps the last 300 lines of each conversation. When there are more, the oldest are dropped. It all lives on the server, and goes with it if the server is taken away.

The service costs 8 MB of memory before anyone connects, and 2 MB more for each Messenger open. On the disk, each line takes its own text and a little overhead, and each file its own size while it waits.

## From an older world

A Messenger Service from before there were accounts keeps everything it had. Each player finds an account in their name the first time they open Messenger, with no password. The conversations are all there, and people who talked alone are friends.

## If something goes wrong

> [!PROBLEM] The window says No Messenger Service on this network.
> Install the Messenger Service on a server in a rack of this network, and let it run. If it is installed, check that the server is on.

> [!PROBLEM] The Messenger Service does not install.
> It installs only on a server in a rack. A computer on a desk refuses it.

> [!PROBLEM] A friend of another network cannot be added.
> The two networks have to be federated, both have to run the Messenger Service, and both have to allow Friends of other networks in its Rules. Type the whole address, with the domain.

> [!PROBLEM] A file does not go.
> The server's disk is full, or the file is not there any more. The line at the foot of the conversation says which.

> [!SEE] jsc:server_racks, jsc:server_router, jsc:wan_gateways
