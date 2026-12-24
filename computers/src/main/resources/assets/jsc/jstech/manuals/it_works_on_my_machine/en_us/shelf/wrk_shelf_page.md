---
section: wrk_shelf_parts
order: 759
---
# Five images on a shelf

The network's registry has five images. You cannot make a sixth, so nobody can ask you to.

Table: What is on the shelf

| Image | What it does all day | Its port | To download | Memory it holds |
| --- | --- | --- | --- | --- |
| `webshop:2.1` | Answers for a shop nobody can visit | 80 | 84 MB | 180 MB |
| `itemindex:5` | Reads, indexes, and reads again | none | 210 MB | 1,200 MB |
| `beacon:3.0` | Watches the others | 9090 | 96 MB | 240 MB |
| `mirror:1.4` | Hands out packages | 8000 | 130 MB | 300 MB |
| `helmsman-agent:1.30` | Reports to Helmsman | 10250 | 58 MB | 120 MB |

> [!NOTE] An image keeps its processors and its memory busy and writes a very convincing log. It does not move an item, open a page or serve a package. For a shop with customers in it, write a site ([](jsc:blazar_sites)). For a Mirror with packages in it, install a Mirror Server ([](jsc:mirror_servers)).

So what is it good for? For learning what a machine takes before it takes something that matters. Give a server its containers, look at its load, and you know what it can carry.

## Doing the sum

The machine keeps 512 MB for itself, and Harborer takes 64 MB. The rest is for the boxes. On a computer with 4,096 MB that leaves 3,520 MB: two of itemindex, which hold 2,400 MB between them, then beacon and mirror, 540 MB more, and three of webshop in what is left, with 40 MB to spare. The next one is refused, and this time you knew it would be.

> [!PROBLEM] Your containers fit in the sum and not in the machine.
> The sum left out the programs the machine was already running. Its Task Manager did not.

> [!SEE] jsc:containers_and_helmsman, jsc:mirror_servers, jsc:blazar_sites
