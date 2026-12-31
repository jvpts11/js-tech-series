---
section: wrk_harborer_parts
order: 759
---
# A box of your own

Sooner or later you write something good. It runs on your computer. It runs beautifully on your computer. Then somebody asks for it on the server in the basement, and you hear yourself say the title of this book.

So you send them the box. Put your program in a folder, and beside it a file called Harborfile, with a capital H and no surname:

```text Harborfile
FROM sigma
COPY Shop .
EXPOSE 80
CMD Shop
```

Read it aloud and it is a recipe for one: start with an empty box that knows Sigma, put the shop in it, it answers on port 80, now run it. Then, from that folder:

```text
harborer build -t shop:1.0 .
harborer run -d -p 9090:80 --name till shop:1.0
```

It worked if a browser on the network opens port 9090 of this machine and finds your shop. Do try it before you tell anybody.

> [!NOTE] In there your program sees a disk with nothing on it but what you copied. It cannot read your homework, and it cannot lose it either. What it writes stays in the box, and goes in the bin with it.

## Sending the box

`harborer push shop:1.0` puts the image on the network's Mirror, if the Mirror has a shelf for players' things ([](jsc:mirror_servers)). In the basement, somebody types the same `harborer run`, it comes down by itself, and it runs there exactly as it ran here. You may now retire the sentence.

> [!PROBLEM] The build says that a COPY failed.
> The file is not in the folder, or not by that name. The build never looks outside its folder, however nicely you ask.

> [!PROBLEM] The build says FROM must come first.
> A box has a bottom. Put FROM sigma on the first line.

> [!PROBLEM] It builds, it runs, and the browser says the connection was refused.
> You forgot the `-p`. The shop is open, inside a box with no door.

> [!SEE] jsc:containers_and_helmsman, jsc:blazar_sites, jsc:mirror_servers
