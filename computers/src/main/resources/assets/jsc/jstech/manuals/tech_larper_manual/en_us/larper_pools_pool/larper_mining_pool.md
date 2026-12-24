---
section: larper_pools_pool
order: 1
icon: jsc:server
---
# Setting up a Mining Pool

There is nothing to set: install the pool and it works. The Mining Pool is a program for a server in a rack of the network, from the Transition on. The moment it is installed, it takes every miner of the network, and every miner that names no pool mines for it. Its fee starts at 1%, taken once its owner gives the address it is paid to.

```scene
{"height": 140, "caption": "A rack whose server runs the Mining Pool, and a rig beside it on the same network. Drag it to turn it.", "view": {"yaw": 25, "pitch": 22, "zoom": 1.05}, "blocks": [{"data": "{Units:[B;1b,10b,0b,4b,0b,1b,12b,11b],DisplayEra:3,BayPowerOff:0,ServicePanelOff:0b}", "state": "jsc:server_rack[facing=south]", "x": 4, "y": 0, "z": 1}, {"state": "jsc:server_rack_part[facing=south,top=false,front=false,compute=false]", "x": 4, "y": 0, "z": 0}, {"state": "jsc:server_rack_part[facing=south,top=false,front=true,compute=false]", "x": 3, "y": 0, "z": 1}, {"state": "jsc:server_rack_part[facing=south,top=false,front=false,compute=false]", "x": 3, "y": 0, "z": 0}, {"state": "jsc:server_rack_part[facing=south,top=false,front=true,compute=false]", "x": 4, "y": 1, "z": 1}, {"state": "jsc:server_rack_part[facing=south,top=false,front=false,compute=false]", "x": 4, "y": 1, "z": 0}, {"state": "jsc:server_rack_part[facing=south,top=false,front=true,compute=false]", "x": 3, "y": 1, "z": 1}, {"state": "jsc:server_rack_part[facing=south,top=false,front=false,compute=false]", "x": 3, "y": 1, "z": 0}, {"state": "jsc:server_rack_part[facing=south,top=true,front=false,compute=false]", "x": 4, "y": 2, "z": 1}, {"state": "jsc:server_rack_part[facing=south,top=true,front=false,compute=false]", "x": 4, "y": 2, "z": 0}, {"state": "jsc:server_rack_part[facing=south,top=true,front=false,compute=false]", "x": 3, "y": 2, "z": 1}, {"state": "jsc:server_rack_part[facing=south,top=true,front=false,compute=false]", "x": 3, "y": 2, "z": 0}, {"state": "jsc:mining_computer_standard[facing=south]", "x": 1, "y": 0, "z": 1, "data": "{Hardware:{Size:14,Items:[{Slot:0,id:\"jsc:motherboard_mng_standard\",count:1},{Slot:1,id:\"jsc:cpu_integra_centro_c5_4590\",count:1},{Slot:2,id:\"jsc:ram_ddr3_8192\",count:1},{Slot:3,id:\"jsc:ram_ddr3_8192\",count:1},{Slot:4,id:\"jsc:gpu_vertex_gtx_1060\",count:1},{Slot:5,id:\"jsc:gpu_vertex_gtx_1060\",count:1},{Slot:6,id:\"jsc:gpu_vertex_gtx_1060\",count:1},{Slot:7,id:\"jsc:gpu_vertex_gtx_1060\",count:1},{Slot:8,id:\"jsc:gpu_vertex_gtx_1060\",count:1},{Slot:9,id:\"jsc:gpu_vertex_gtx_1060\",count:1},{Slot:12,id:\"jsc:psu_850g\",count:1},{Slot:13,id:\"jsc:disk_ssd_500g\",count:1}]},Risers:{Size:8,Items:[{Slot:0,id:\"jsc:mining_riser_standard\",count:1},{Slot:1,id:\"jsc:mining_riser_standard\",count:1},{Slot:2,id:\"jsc:mining_riser_standard\",count:1},{Slot:3,id:\"jsc:mining_riser_standard\",count:1},{Slot:4,id:\"jsc:mining_riser_standard\",count:1},{Slot:5,id:\"jsc:mining_riser_standard\",count:1}]}}"}, {"state": "jsc:mining_computer_part[facing=south,era=3]", "x": 0, "y": 0, "z": 1}], "balloons": [{"number": 1, "part": {"box": [6, 9, 14, 16, 14, 16], "x": 3, "y": 2, "z": 1}, "text": "The server that runs the pool", "detail": "Install the Mining Pool on it, as any program: the pool works at once."}, {"number": 2, "part": {"x": 1, "y": 0, "z": 1}, "text": "A miner", "detail": "Joined to the rack by data cable, it mines for the pool with no pool named."}]}
```

## Step by step

1. Build a Server Rack and mount a server in it ([](jsc:server_racks)), on the network your miners are on.
2. Sit at that server, through the monitor joined to its rack ([](jsc:kvm_switch)). Install a system on it, and then the Mining Pool, as you install any program ([](jsc:network_services)).
3. That is all: the pool runs whenever the server is on. Miners that name no pool mine for it straight away; a miner given miner --pool and another pool's name mines for that one instead.

How do you know it works? Type miner status on one of your miners: its first line names the pool, the server it runs on and its fee. The Mining Panel shows every miner of the pool at once ([](jsc:larper_mining_panel)).

When the pool finds a block, it shares the reward by the work each miner gave since its last block, each miner's hashrate times the time it mined, less the pool's fee. A miner's share goes to its own address; the fee goes to the address of the pool's owner.

## Changing what it does

Everything a pool's owner may change is on the Settings tab of the Mining Panel, opened on the pool's own server ([](jsc:larper_mining_panel)): its name, its fee from 0 to 100%, the owner's address the fee is paid to, and who may join. A new pool goes by its server's name until you give it another. Until an owner's address is set, the pool takes no fee at all, and its miners share each whole reward.

> [!SEE] jsc:larper_mining_panel, jsc:mining_pools, jsc:server_racks
