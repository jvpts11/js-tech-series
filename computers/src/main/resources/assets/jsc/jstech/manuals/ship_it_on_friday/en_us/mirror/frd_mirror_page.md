---
section: frd_mirror_parts
order: 783
---
# Pages you did not write

Before your shop there was somebody else's work on this network, answering browsers without a word of thanks.

## The Mirror's page

A Mirror Server hands out programs to the whole network, and has no page of its own ([](jsc:mirror_servers)). There is a ready-made site for it, the Mirror Front Page: set it up on the same computer, and it shows each repository and how many packages it holds, read as you load it ([](jsc:websites)). It is a Blazar site like yours, and its files are there for you to open. So is the source of the ready-made shop, Ores Supply, which does what the last chapters did, and was not written by you.

> [!TIP] Reading a site that works is the fastest way to write one. Changing it a little and calling it yours is called experience.

## The server's own page

Every server in a rack has one more, on its management port. Type its name with -mgmt after it, as `rack-07-mgmt`, and the Dwell Remote Access Controller answers, even while the server is switched off ([](jsc:server_controller)). It turns the server on, off and round again, and shows its screen as it starts.

Remember that address. On Monday, when nothing at all answers, it will.

> [!PROBLEM] The Mirror Front Page says this mirror holds nothing yet.
> It reads the Mirror Server on its own computer, and there is none there. Set them up side by side.

> [!PROBLEM] The -mgmt address answers nothing.
> The server is not in a rack, or its rack has no energy at all.

> [!SEE] jsc:mirror_servers, jsc:websites, jsc:server_controller
