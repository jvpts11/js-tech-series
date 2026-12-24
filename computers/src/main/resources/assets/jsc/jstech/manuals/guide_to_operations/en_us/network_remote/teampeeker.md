---
section: network_remote
order: 112
icon: jsc:personal_computer
---
# TeamPeeker: peeking at a partner's computer

TeamPeeker reaches a partner's computer by its name and a code, on your network or on any network federated with yours, with no port to forward. Use it to help someone on their own computer, or to pass files between two networks. Both computers need it installed; it runs on Frames, Linux and Quince, from the Legacy era on, and takes 40 MB of disk.

> [!DEFINE] TeamPeeker
> The program that reaches a partner's computer by its name and a one-time code, to use its screen or move files.

You find its install disc in abandoned buildings ([](jsc:abandoned_buildings)) or buy it from a Programmer ([](jsc:computer_villagers)). With a Mirror on the network, you install it by its name, teampeeker ([](jsc:programs)).

## Letting someone peek

Open TeamPeeker. The left of the window shows your computer's name, as partners pick it, and a one-time code. Tell both to your partner. The code changes each time TeamPeeker opens, so a code read out once lets no one in later. While they peek, you both see the same screen, and nothing is locked.

## Peeking at a partner

1. Type the partner's name on the right.
2. Choose Remote control, to use their screen, or File transfer, to move files.
3. Press Peek at partner, and type the code their TeamPeeker shows now.

Remote control opens their desktop in a window titled with their name. File transfer opens two panes, your computer and theirs: pick a file and press Send or Receive, and the Transfers list says what went.

TeamPeeker finds only computers that stand on their own. For a server in a rack, use a [remote desktop](jsc:remote_desktop) or Remote Control.

## The free licence

TeamPeeker is free for personal use. After about three minutes of peeking it suspects commercial use: a warning says so, and the session ends ten seconds later. You can start another at once. When the partner is a Mainframe, or anything but a Personal Computer or a notebook, the warning speaks of a server farm. A commercial licence on your computer ends the warnings for good.

A licence is a .lic file. You find them on Vaultis Pocket sticks in abandoned datacenters, banks, Midsoft offices, software houses and startups, from the Standard era on. Copy the file to the computer, then choose Licence, Load licence..., press Browse... and pick it. The status line then names who it is licensed to. One file serves as many computers as you like. A licence whose seal does not match was changed by hand, and TeamPeeker refuses it.

## If something goes wrong

> [!PROBLEM] TeamPeeker finds no partner by that name.
> Check the name the partner's TeamPeeker shows. The partner must be on your network or a federated one, and cannot be a server in a rack.

> [!PROBLEM] It says that is not the partner's code.
> The code changes each time their TeamPeeker opens. Ask for the code it shows now. If they never opened TeamPeeker, there is no code yet, so ask them to open it.

> [!PROBLEM] It says too many wrong codes.
> After three wrong codes, each one more makes you wait: 5 seconds the first time, then twice as long each time, up to 10 minutes. Ask your partner for the right one before you try again.

> [!PROBLEM] The session ended after a warning.
> The free licence suspected commercial use. Load a licence file to stop it.

> [!SEE] jsc:remote_desktop, jsc:remote_access, jsc:shared_folders
