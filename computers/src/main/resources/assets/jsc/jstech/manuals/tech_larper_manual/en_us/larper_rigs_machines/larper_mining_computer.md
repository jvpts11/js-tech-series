---
section: larper_rigs_machines
order: 1
icon: jsc:mining_computer_standard
---
# Building a Mining Computer

The Mining Computer is a mining rig: an open frame holding a mining board, a processor, memory, one power supply, one disk, and graphics cards standing on risers, all in view. It is a real computer, with a system and a prompt, but once it is set up it needs no monitor: you reach it by ssh ([](jsc:remote_access)), or you leave it to mine on its own.

> [!DEFINE] Riser
> The small stand that lifts a graphics card off the mining board and joins it by a cable, so that many cards fit on one board.

```scene
{"height": 130, "caption": "A Standard rig from the front, six cards on their risers. Drag it to see the board behind them.", "view": {"yaw": 20, "pitch": 25, "zoom": 1.1}, "blocks": [{"state": "jsc:mining_computer_standard[facing=south]", "x": 1, "y": 0, "z": 0, "data": "{Hardware:{Size:14,Items:[{Slot:0,id:\"jsc:motherboard_mng_standard\",count:1},{Slot:1,id:\"jsc:cpu_integra_centro_c5_4590\",count:1},{Slot:2,id:\"jsc:ram_ddr3_8192\",count:1},{Slot:3,id:\"jsc:ram_ddr3_8192\",count:1},{Slot:4,id:\"jsc:gpu_vertex_gtx_1060\",count:1},{Slot:5,id:\"jsc:gpu_vertex_gtx_1060\",count:1},{Slot:6,id:\"jsc:gpu_vertex_gtx_1060\",count:1},{Slot:7,id:\"jsc:gpu_vertex_gtx_1060\",count:1},{Slot:8,id:\"jsc:gpu_vertex_gtx_1060\",count:1},{Slot:9,id:\"jsc:gpu_vertex_gtx_1060\",count:1},{Slot:12,id:\"jsc:psu_850g\",count:1},{Slot:13,id:\"jsc:disk_ssd_500g\",count:1}]},Risers:{Size:8,Items:[{Slot:0,id:\"jsc:mining_riser_standard\",count:1},{Slot:1,id:\"jsc:mining_riser_standard\",count:1},{Slot:2,id:\"jsc:mining_riser_standard\",count:1},{Slot:3,id:\"jsc:mining_riser_standard\",count:1},{Slot:4,id:\"jsc:mining_riser_standard\",count:1},{Slot:5,id:\"jsc:mining_riser_standard\",count:1}]}}"}, {"state": "jsc:mining_computer_part[facing=south,era=3]", "x": 0, "y": 0, "z": 0}], "balloons": [{"number": 1, "part": {"x": 1, "y": 0, "z": 0}, "text": "The rig", "detail": "Its board, processor, memory, supply and disk go in through its screen."}, {"number": 2, "part": {"x": 0, "y": 0, "z": 0}, "text": "Its second block", "detail": "A rig of the Standard or later stands two blocks wide: keep the block on your left clear as you place it."}]}
```

The Transition's rig stands in one block and takes 4 cards; the Standard's, the Advanced's and the Exa's are two blocks wide and take 6, 8 and 8 cards. The rig turns its front to you as you place it, and its second block stands on your left as you face that front, so leave that block clear: with anything in the way nothing is placed, and particles show what is in the way.

You make the rig, its mining board and its risers at the Electronics Workbench of their era ([](jsc:electronics_workbench)). An abandoned crypto mining farm, of the Standard or the Advanced, has rigs standing in it too ([](jsc:abandoned_buildings)).

## Step by step

1. Place the Mining Computer and open it.
2. Put in the mining board of its era, a processor, memory, a power supply, a disk, and a riser for each card it will carry.
3. Leave it switched off. With a graphics card in your hand, aim at a free riser and use it: the card seats there. Sneak with an empty hand to take a card off again.
4. Bring energy to any face of the rig, and the access cable of its era to put it on a network.
5. Join a monitor and a drive to it by peripheral cable, on any face, and switch it on. Install a system from its disc ([](jsc:drives)), then the Blockwright miner, and give the miner your address ([](jsc:larper_miner_prompt)).
6. Turn on MINE AT START in its screen: from then on the rig mines whenever it is on, with nobody at its prompt. Turn on AUTO START too, and it comes back on by itself when its energy returns.

When it mines, its screen says MINING at the top and shows what it hashes and what it draws. The supply has to carry every card at once, so add up their watts before you buy eight of them ([](jsc:power_supplies)).

A riser takes the cards of its era or older. On a riser a card mines at its full power: mining ignores the cut a slot gives a card.

> [!SEE] jsc:larper_asics, jsc:larper_mining_pool, jsc:mining
