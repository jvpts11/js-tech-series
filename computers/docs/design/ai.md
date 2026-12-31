# Artificial intelligence

The AI exists to **generate items** in huge amounts: a model trained on an item produces it in bulk, much faster than
the 3D Printer ([Teracoin](teracoin.md)), at the cost of energy, heat and hardware. It also does **forecasting** and
**planning** for the network.

## From the Vintage to the Advanced

It follows real history:

- In the **Vintage** and the **Legacy**, AI is small and runs on the processor of any computer with its era's AI
  framework (a Personal Computer, a server in an ordinary rack, the Mainframe): tokens per tick come from the
  processors' capacity, at a small fraction.
- In the **Transition**, graphics cards start to train and generate (GPGPU), much faster than the processor. A mining rig
  with a framework trains too, each of its cards at an eighth, for the single lane of its riser
  ([Teracoin](teracoin.md)).
- In the **Standard** come the **AI Server** and the **AI Rack**, and AI starts generating at scale.
- In the **Advanced** come the NPUs and the modern architectures.

The old architectures are tiny and have short context windows, so they only reach cheap items (below): no other gate is
needed. Generated items go into the network's storage, so the computer has to be on a network.

## The AI Server and the AI Rack

The **AI Server** is a server made for AI, and differs from an ordinary server as it does in reality:

- its **GPU baseboard** (like SXM modules) pools the video memory of all its cards, and the total decides how big a
  model it loads without spilling over (below);
- **energy and heat:** it draws many kW and runs very hot ([Power](power.md), [Temperature](temperature.md));
- the **High compute** line ([The network](network.md)), to train across several servers as one.

**Compute cards** (the Envya Tessera K40, V100, A100 and H100, and the MI300X) are the datacenter GPUs: they go on an AI
Server's GPU baseboard, pool their video memory, train and generate. Outside an AI Server they work as ordinary graphics
cards, but with no video outputs, like the real ones: they light no monitors. **NPUs** (Advanced) are accelerators for
**inference only**, like the real ones: they don't train, but they generate with much less energy per item than a GPU. A
rack of GPUs trains; a rack of NPUs generates cheaply.

The **AI Rack** (Standard, Advanced and Exa) is the third type of rack, next to the Server Rack and the Supercomputer Rack
([Servers and racks](servers-and-racks.md)). It has optimised cooling: a much larger base thermal budget (an estimate:
5,000 W against 1,000 W). It only takes AI Servers and their units:

| Unit | What it does | The real equivalent |
| --- | --- | --- |
| AI Server | the GPU server: its baseboard pools the video memory | DGX / HGX |
| GPU Interconnect Switch | joins the GPUs of **every** AI Server in the rack into one, with their video memory added up, for bigger models | NVLink Switch (NVL72) |
| Coolant Distribution Unit | water cooling straight onto the chips: adds a lot to the thermal budget | CDU |
| Power Shelf | powers the whole rack through a busbar, with four redundant units of 12 kW in all that wear for what its AI Servers draw, as a redundant supply's do (power supply failure applies to each one, [Power](power.md)); when the last fails, every AI Server it feeds goes down and none comes up until the shelf is replaced | busbar power shelf |
| High Compute Switch | joins the rack to the High compute line, to train with several racks as one | InfiniBand leaf switch |

Every bay has a **media slot** at the front (like the USB ports and front disk bays of a DGX): a USB stick, an optical
disc or a disk in a caddy with a dataset or a model, read at the medium's speed.

## Datasets and models are files

Everything is data: datasets and models are files on the network's disks ([Storage](storage.md)), with backups
([Programs](programs.md)) and sharing through the Mirror, which is the network's model hub. They reach the AI Servers
through the **network** (at the speed of the slowest cable; the High compute line is the fast one) or on **media**, in
the bay's slot.

**An item's dataset** is made with the **SAMPLE** Operation, which **reads** stored items destructively: a stored item
is already information, and reading turns it into a sample (`SAMPLE 1024 iron_ingot INTO '\\data\datasets\iron.ds'`, in
IQL, in the AI program or in Σ#). A name given without its ending gets it: `.ds` where a SAMPLE writes its dataset and
where a TRAIN reads one, `.mdl` where a new model is made, since only those are read as datasets and models. The file
grows with the samples. Quality follows how many there are (estimates):

| Samples | Highest accuracy the item reaches |
| ---: | ---: |
| 64 | 50% |
| 256 | 75% |
| 1,024 | 90% |
| 4,096 | 99% |

**Synthetic and non-synthetic.** An item an INFER makes is the same item as any other (a diamond it makes is a
diamond: it stacks, crafts and counts for every other mod; nothing is written on the stack), but the network keeps how
many of each item are **synthetic**, made by models. Each server keeps the count of its own; taking or moving items
takes the synthetic part in its share, exactly (the remainder carried, as an INFER's hits are); crafting inside the
network passes the ingredients' share to the product. What leaves the network keeps its record: its synthetic part goes
to the world's **outside balance** of that item, and whatever enters any network counts as synthetic first until that
balance is spent, so taking items out and putting them back, or passing them between networks, never makes them
non-synthetic again (compressing and decompressing them outside, blocks and nuggets, is followed through the recipes
that undo each other). A SAMPLE takes the synthetic share of where it reads (`SAMPLE ... FROM srv-store` reads one
server), and the dataset records it. The player keeps them apart: an INFER delivers into one server (`INTO srv-ai`).

**Model collapse.** A model trained on synthetic samples learns the models' mistakes: its highest accuracy falls with
the dataset's synthetic share (a quarter takes it to about 0.85 of its ceiling) and, past half, the model **collapses**:
what it misses comes out as AI Slop, and the program says so. Each generation retrained on what another made carries the
share on. The share is of the samples that taught it to make items, and of nothing else: a stock series and a database's
timed plans say nothing of making, so learning them neither adds to the share nor waters it down. The numbers are
estimates.

**Making a model from scratch**, in the AI program ("New Model"): choose the **architecture**, the **size** (the number
of parameters) and the **context window** (below). The file weighs the number of parameters times the bytes of each,
fixed from the moment the model is made, trained or not: an MLP weighs a few KB; an empty Transformer of a few billion
parameters takes GB of disk before it learns anything. Models are versioned like files (`diamond-v1`, `diamond-v2`), and
a new model never writes over a file that is there. A model file copied onto a disk by hand is found when the program
opens, wherever on the disk it is.

**A model learns several items:** every TRAIN teaches it the item of a dataset. Each item's accuracy depends on the
samples and on the model's **capacity**: a small model with many items is less accurate on each. **Fine-tuning** is
training more items on top of an existing model, a found one included (below). At the end of a training, the program
shows each item's accuracy (the validation).

**The architectures**, by their real dates (the numbers are estimates):

| Architecture | Era | Role | How it plays |
| --- | --- | --- | --- |
| MLP | Vintage | generates | tiny, 1 or 2 items, low highest accuracy (about 80%) |
| RNN | Vintage | forecasts | short series |
| CNN | Vintage | generates | small and cheap; few items; up to about 90% |
| LSTM | Vintage | forecasts | long series |
| DBN | Transition | generates | the first "deep" one: more items than the CNN |
| VAE | Standard | generates | stable and cheap to train, lower highest accuracy per item |
| GAN | Standard | generates | very fast but unstable: accuracy swings from batch to batch |
| Transformer | Advanced | generates, forecasts | the most accurate (up to 99%); a lot of video memory per item, and its window grows fast |
| MoE | Advanced | generates | many items per video memory, and fast: it only wakes the expert of the item asked for |
| Diffusion | Advanced | generates | very high quality but slow: good for expensive items, bad for volume |
| SSM | Advanced | generates, forecasts | efficient: less video memory per item than the Transformer, a cheap window |

The Exa and the Singularity bring their own when they have hardware.

## Training (TRAIN)

TRAIN is an Operation the Mainframe dispatches to an AI Server or an AI Rack (from the Standard on; before that, to the
computer running the framework). It reads the dataset, trains, and writes the model to its destination.

- The **work** is counted in tokens: the samples × the tokens per item × a training factor (about 3, because training
  goes forward and back). The **time** is that work divided by the tokens per tick of the GPUs and compute cards that
  train (NPUs don't train).
- It only moves forward with the AI Server loaded: with its chunk unloaded it pauses and resumes (for long trainings,
  the Network Anchor Card or the Space Persistor, [The network](network.md)).
- **Checkpoints:** training writes a checkpoint, a file next to the model, at every interval the player chooses in the
  TRAIN (from 1 minute to 2 hours, 10 minutes unless chosen; `CHECKPOINT EVERY 10m` in IQL);
  writing stops training for the time it takes (the model's size divided by the disk's speed) and takes disk. On a
  sudden shutdown ([Power](power.md)), training resumes from the last checkpoint and loses what it did since; a thermal
  trip can corrupt the checkpoint itself ([Temperature](temperature.md)). On a clean shutdown, it writes a checkpoint
  before stopping and loses nothing.

## Loading and serving

An AI Server's **inference service** **loads** a model: the weights go into video memory, and for one of the network's
own its context window beside them, in the time the weights take to read off the drive the file is on, one long read at
the speed the drive's sheet says: 120 MB a second from a hard disk, 500 from a SATA SSD, and from an NVMe drive 3.5 GB/s
in the Standard, 14 in the Advanced and 28 in the Exa. The cards are seen filling as it comes, with the speed and the
time left. The model stays resident until it is unloaded. LOAD says how long it takes; the same LOAD given again while
the first is under way is answered with how far that one is, and nothing is loaded twice.

- **One account of the video memory.** A card's memory is shared, in this order, by the machine's monitors and graphics
  windows, the weights of its models in the order they were loaded, and the conversations with them. Every screen says
  the same figures: the Neural Manager, the task managers, the driver's command and the settings. A monitor linked or a
  graphics window opened after a model takes its room, and what no longer fits moves to system memory; nothing on the
  desk goes dark because of a model.
- **A conversation takes room as it grows** (the real KV cache): none when it begins, more with every token the model
  reads of it, as much as its architecture takes for each, and it gives it all back when it is cleared or ends. When the
  card is full the one **left alone the longest waits** whole in system memory, and comes back when there is room or when
  it is answered. When system memory is full too it is let go of, and read in again the next time it is answered: what
  was said is kept by whoever talks, so nothing is ever lost. Unloading a model lets go of what it had read, not of the
  conversations. One nobody goes on with for an hour gives its room back by itself, as servers of models do, and is
  read in again when somebody does (`ai.idle_conversation_minutes`; 0 keeps every one).
- **Where a model goes is chosen seeing it.** Load lists every machine that serves models with its memory as a bar: what
  is there, what the model would take, whether it fits with all its conversations, fits with so many tokens to share,
  spills, or does not fit; and the tokens a second it would answer with. A language model's conversations may be as long
  as they need, or held to so many tokens.
- **The work shows.** The load in a machine's graphs, its watts and its heat follow what it answers, and fall when nobody
  asks anything. One conversation works a card harder than the share of its tokens it holds, and each one more adds
  less, as real cards do, which answer several in one batch: a quarter of the tokens in use keeps it half busy.

- **A model is served as it was loaded.** A training writes the file; a copy already in a machine's memory goes on
  serving what it knew, as a real service does, until it is loaded again, and the program says so.
- **A model loads with as much window as it needs.** It takes its whole window where the machine has the memory for it.
  Where it has not, it takes the tokens of the dearest item it makes that does fit, and says so: a longer window would
  give it nothing. `LOAD MODEL 'gold-v2' ON ai-1 WINDOW 600000` says how many tokens, which also leaves memory for other
  models beside it. A model loaded with a short window makes only the items that fit in it; its file keeps the whole.
- A server, or a rack joined by the GPU Interconnect Switch, holds **several models** loaded at once, while they fit.
- **Offload:** what doesn't fit in video memory spills into the server's memory (the memory ledger,
  [Hardware](hardware.md)), and the part in memory works at a fraction of the speed (an estimate: a tenth): a model with
  half of it in memory crawls. What doesn't fit even in video memory plus memory doesn't load. The AI program shows how
  much of each model is in video memory and how much in memory, in red when there is offload.

## Generating (INFER)

INFER is the Operation that generates items: from the AI program, from IQL (`INFER 10000 diamond`, or
`... USING MODEL 'diamond-v2'`) or from Σ#, with priority and logging like the others.

- **Tokens:** generating an item costs its **tokens per item**, from the AI's list in the settings (its "difficulty":
  dirt costs a few, a Nether Star an enormous amount). Accelerators make **tokens per tick** from their power
  ([Hardware](hardware.md)), NPUs with less energy.
  `items per tick = tokens per tick × the architecture's factor / tokens per item`. The program shows the tokens per
  second of each server and of the rack.
- **The context window** is how much the model works on at once: **an item whose tokens don't fit in the window can't be
  generated** by that model; one pass generates as many items as fit in it. The window spends video memory (the real KV
  cache): in the Transformer it grows very fast with size, in the SSM slowly, and in none past 4 MB a token, since a
  real model's keys and values follow its width and its layers rather than its parameters, and the largest share them
  between heads.
- **Where it goes:** the Mainframe only looks at servers with a loaded model that knows the item, picks the one that
  gives the most **good** items per tick (accuracy counts) and splits a big INFER across several, in proportion to each
  one's speed. A server's tokens per tick are shared between the INFERs it serves, by priority. With no loaded model
  that knows the item, the INFER waits (WAITING) and the log says why; one that names a model which can never make it
  (it does not exist, only forecasts, or never learned the item) is refused at once. The work runs on the accelerators
  and takes none of the Mainframe's queues.
- **Accuracy:** each item comes out right at the model's accuracy for it; the ones that fail come out as AI Slop
  (below), and the time and energy are spent. It is worked out per batch (the expected number of hits, with the remainder carried from tick to
  tick), never a roll per item.
- **The generated items go into the network's storage** as the INFER's result; with the network full, generation stops
  and waits.
- **Energy and heat** are the cost: the accelerators draw their watts while they generate, and an AI Rack that generates
  needs its CDU.
- A stopped or cancelled INFER ends COMPLETED_PARTIAL with what it already generated.

## Forecasting and planning

- A dataset can also be made from the **network's data**, without using up items (`SAMPLE STOCK OF iron_ingot`: the
  series of stock and demand, taken from the Operations log and the event log). It teaches forecasting only: a
  model knows each item for what it learned it from (samples of the item to make it, a stock series to forecast
  it, timed plans to cost a database's), so no stock series teaches a model to generate an item. The stock of an item
  the network never held is no series: a SAMPLE of it is refused, and it teaches nothing.
- **A model learns each sample once.** A dataset keeps its identity as it grows, and a model keeps how much of each
  dataset it learned: training on the same dataset again learns only what was sampled into it since, and a
  dataset learned whole is refused. A SAMPLE whose dataset cannot be written gives the items it read back, the synthetic
  ones as synthetic; what finds no room in storage by then waits, kept with the world, and goes in as soon as there is
  some.
- A **forecasting model** (RNN, LSTM, Transformer, SSM) predicts demand, an RNN a week ahead and the others a month.
  The **Predictive Cache** takes one in its Properties in Frames' Services (Forecast model), loaded on the cache's
  machine: it stages the next half hour of reads as forecast, and a read comes 20% sooner instead of 15%. **Predictive
  autocrafting** is the Automation Manager's Forecast job, one to three days ahead: `CRAFT n item WHEN forecast(item,
  days) < n`; with no forecasting model loaded that knows the item, the job waits.
- **NextgreIQL** can use a model as a learned cost estimator, through its planner's API ([Operations](operations.md),
  [The API](api.md)): the **Plan Coach**, a model trained on a database's timed plans (`SAMPLE PLANS OF`) and loaded on
  the network. It reckons each step from the times the network measured, off by what its accuracy leaves; Nextgre
  Planner Studio marks those steps and plans learned, and lists the coach among its statistics. The Midsoft IQL Server
  and Prophet can't.
- There is no assistant in J's Computers, but Frames 12's Autopilot ([Operating systems](operating-systems.md)).

## The software

The real layers, as parodies with their houses (their names are below):

- each era's **AI framework** (from the Vintage's neural network simulators to today's), which brings SAMPLE, TRAIN and
  INFER to the machine;
- a **GPU toolkit** (from the Transition on), which serves the cards of any maker;
- the **inference service** (from the Standard on), which loads and serves models;
- the **AI management program:** datasets, trainings, the models loaded on each server, video memory and offload; it
  loads, unloads and trains, from the network or from the media slot.

## Settings

**The AI's list** in `jscomputers-server.toml`, separate from the 3D Printer's: only what is on it can be generated, and
every item has its tokens per item. There is no on and off switch ([Overview](overview.md)). The numbers on this page
are estimates.

## Other mods

- **Pre-trained models:** media with a model already trained, found in other mods' structures (J's Overworld's abandoned
  labs, J's Space's wrecks). J's Computers gives a **loot function** any mod or data pack uses to put "a USB stick with
  a model" in a table (the architecture, the items, within the AI's list, the accuracy and the size, chosen or at
  random, and the era of the place). A model found comes with the longest window the hardware of its era holds beside
  its weights: the video memory of a full AI Rack, three AI Servers of eight of the era's largest compute cards joined
  by a GPU Interconnect Switch (288 GB in the Standard, 6.75 TB in the Advanced, 192 TB in the Exa). It knows only
  items that window makes.
- **J's Robotics**, installed alongside, trains robots' behaviours on this infrastructure: it records actions into a
  dataset, TRAIN runs on the AI Servers, and the model is installed in the robot. J's Computers lets add-ons **register
  dataset and model types** through the API ([The API](api.md)) and never knows what a robot is.

## The balance

Calibrated on what the top card of each era generates (estimates):

- **The AI's list**, tokens per item, apart from the 3D Printer's: stone, dirt, sand and wood 3,000 (Vintage); iron,
  copper, coal and redstone 150,000 (Transition); gold, lapis lazuli and quartz 600,000 (Standard); diamond and
  emerald 3 million (Advanced); netherite, ancient debris and shulker shells 30 million (Advanced, large windows only).
  The Nether Star, the elytra and the heart of the sea are off the list: the AI is the bulk generator, Teracoin's
  printer makes the unique items.
- So a 486 makes a stone block every half minute (a curiosity), a GTX 280 an iron ingot every ten seconds, an RTX 4090
  about 1,000 stone, 20 iron, 5 gold or 1 diamond a second, and an AI Rack of eight H100s about 20 diamonds a second,
  paying in power and heat, after SAMPLE has used up 4,096 diamonds to reach 99%.
- **The architectures' numbers** (their factor for items, their highest accuracy, their largest window and what that
  window costs in video memory): MLP 1.0, 80%, 4 k, almost none; CNN 1.2, 90%, 16 k, low; DBN 1.0, 92%, 64 k, low; VAE
  1.5, 90%, 256 k, medium; GAN 3.0, 95% swinging 15% either way per batch, 512 k, medium; Transformer 1.0, 99%, 32 M,
  high and growing fast; MoE 2.0, 97%, 8 M, medium, per expert; Diffusion 0.25, 99.5%, 64 M, high (the natural way to
  netherite: slow, and the most accurate); SSM 1.5, 97%, 16 M, low and almost constant. RNN and LSTM only forecast. The
  window is what keeps the old architectures on cheap items, with no other gate. The Exa's architectures come with
  its catalogue.

## Tokens per tick

```
AI power of a card  = its power × its slot cut × its chip's matrix factor
tokens per tick     = (processors' capacity / 10 + the cards' and neural processors' AI power) × thermal cut
for each model      ÷ (its share in video memory + 10 × its share in system memory)
```

- TRAIN sums the graphics and compute cards only (neural processors do not train); INFER sums them all. The processors'
  tenth is the small fraction of the Vintage and the Legacy; later it still adds, a little. The thermal cut is the same
  as everything's (throttling from 90 °C down to the 25% floor); a model half out of video memory runs at 1/5.5, about
  18%. Cards on an AI Server's baseboard take no slot cut. All of it is worked out when the hardware changes, never per
  tick ([Formulas](formulas.md)).
- **The matrix factor is per chip**, not per design (the GTX 1650 is Turing without tensor cores): 0 for VGA to R500
  and Curie (no general compute: the AI stays on the processor); 1 for Tesla, TeraScale, Fermi, Kepler, GCN, Maxwell,
  Pascal, RDNA, RDNA 2 and Turing without tensor cores (compute on the shaders); 3 for the Turing, Ampere, Ada and
  Blackwell consumer chips and RDNA 3 and 4 (consumer matrix units); 5 for the GV100 (the first tensor cores); 12 for
  the GA100, GH100 and CDNA 3 (the A100, H100 and MI300X: datacenter tensor cores at full rate). The new chips' factors
  are in [New parts](new-parts.md).
- **The scale**: about 500 tokens per tick for each dense FP16 TFLOPS of the real card; a neural processor, which has
  no shaders, declares its AI power from its TOPS, about 250 tokens per tick each, with few watts. The A100 and the 4090
  give about the same tokens, but at 250 W against 450 W and with 40 GB pooled on the baseboard: why datacenters use
  compute cards, in the game as in reality. The model's size does not enter the speed (it weighs on video memory,
  offload, loading time and the window); the absolute scale is free, set by the AI's list in the settings.

## The software's names

By real date: **NeuroSim** (Vintage, after SNNS), **Lantern** (Legacy, after Torch), **Theia** (Transition, after
Theano) and **Espresso** (Standard, after Caffe), all from **Stuttgard Lab**, a university lab; **OpenCompute**
(Transition, after OpenCL), the toolkit for every maker's cards, by the **Chronos Group**; **TensorStream** (Standard,
after TensorFlow) and its inference service **TensorServe** by **Doodle**; **PyLantern** (Advanced, after PyTorch,
Lantern's heir) by **Metta**; **vServe** (Advanced, after vLLM, open); and the **Neural Manager**, the AI management
program of every era, by JSC Technologies. The Exa gets extrapolated frameworks.

## The Exa's AI

- **A neural processor in every processor**: a small one in the Advanced's, by their real dates, and one in every
  Exa processor (the servers' at half the desktops'): INFER runs on any PC, its model loaded in the system's memory;
  Frames 12 asks for a strong one ([Operating systems](operating-systems.md)). J's Agents' agents run locally on it.
- **The neural processor cards** of the AI Servers, by house: Doodle's TPX, Amazone's Trainium, Midsoft's Maia (they
  sit on an AI Server's baseboard with its graphics and compute cards, and in computers by their board's rules); and the
  compute cards of the Exa (Rubin, Rubin Ultra and on, the Radiance MI line), their memory in HBM stacks
  ([New parts](new-parts.md)). The AI Rack also comes in the Exa ([Servers and racks](servers-and-racks.md)).
- **The Cerebrum Systems CS-3** (Advanced), a wafer-scale engine as an AI Rack unit three bays tall, water-cooled through
  the rack's CDU: a whole wafer of cores with 44 GB of memory on the wafer, the fastest tokens of all while a model fits
  on the wafer, its weights streamed from memory beyond it. It has no node of its own: it lends its wafer to the rack's
  running AI Servers, split evenly between them (about twice a full Advanced AI Server's tokens, a balancing estimate);
  a model bigger than the wafer runs at the share the wafer holds, never under a tenth; with no CDU in the rack it sits
  idle, and while a server drives it, it draws and sheds 7.5 kW. Its engine, the Cerebrum WSE-3, is a whole wafer the
  Packaging Line seals uncut.
- **The Tallas HX1** (Exa), a PCI Express card with one model cast into its silicon, up to 9 billion parameters: the
  player casts a trained model at the lithography (the lithography program's Models tab writes the mask set from the
  model's file), and the card then serves only that model, very fast and on little power, in Workstation Computers and
  strong computers; it never trains nor changes. The Models tab lists the network's model files with whether a die takes
  each (fits, too big, untrained) and the die and mask set it would make; writing the set needs an Exa station, and the
  mask carries the model to the die and the card. An HX1 does not sit on an AI Server's baseboard. Its computer needs an
  inference service or an AI framework installed, the software that serves the card's model to the network.

## AI Slop

Each item an INFER fails to make comes out as one **AI Slop** into the network's storage (worked out per batch, as
today), a melted, glitching blob, animated: junk the composter takes (as bone meal) and DELETE clears. A dataset SAMPLEd
from slop teaches a model to make slop, and a model trained past half synthetic collapses (above), with its
advancement. A server setting turns it off, and the failures then give nothing.

## The Neural Manager

The AI management program, every era (JSC Technologies): a sidebar of pages (Overview, Models, Datasets, Trainings,
Servers, and This PC on a computer that serves models itself) and a command bar (Generate, Train, Sample, search). The
Overview shows the tokens of the last hour, the synthetic share in storage item by item and the outside balance, the AI
Servers' heat and what needs a look. Every model has the **name and icon the player gives it** (any item of the game or a symbol, on a coloured tile; the file keeps its
name) and shows what it knows, its synthetic share and its lineage generation by generation; Servers shows each card of
each AI Server painted by the model in its memory, the machines rack by rack under each AI Rack's strip: the water its
CDU carries away, its Power Shelf's supply units and the cards its GPU Interconnect Switch joins. A machine opens on a
page of its own: its cards from above, each one's memory filling from the bottom with the weights and the conversations,
the list of what is on them with whose each conversation is and how long it has grown, and its work, tokens a second,
watts and heat. This PC shows the same of one's own computer, its video memory as one bar, with the conversations that
wait. Generate (an INFER) chooses where the items go.

`envya-smi`, the tool Envya's driver brings, says the same at a prompt of Frames, Linux, FreeBSD and Solarix on a machine
with an Envya card: each card's heat, watts, memory and work, and what is on them; `-l 1` keeps saying it.

## J's Agents

Assistants and coding agents come as an add-on, **J's Agents** (`jsagents`, its own repository), which depends only on
J's Computers' public API ([The API](api.md)). Its agents chat, work on a computer's files and at its prompt, stay behind
at work on their own, and write to one another over the networks the game has. J's Computers itself keeps no assistant, but Frames 12's Autopilot, which
an add-on may answer for when it is asked something it has no command for.

**A language model of an add-on's** is a model as the network's own are: a file on a disk, with its parameters, its
window and its weight; loaded by the Neural Manager into the memory of a machine that runs an inference service, onto
its cards and past them into its system memory; and sharing that machine's tokens per tick with the INFERs it serves.
Loading it takes its weights alone. Its window is how long one conversation with it may grow there: its own at most, or
what its weights leave of the video memory, or, where they spill out of it, half of the system memory left, and 4,096
tokens at least. So a model found in a chest with a window few machines hold still loads on a desk, and remembers less of
a conversation there. A
conversation with it holds its part of them while it answers, an amount the model declares, and when a machine has none
left the next conversation waits or goes to another machine. It can't be trained here (it comes trained), and what it
says is the add-on's: J's Computers counts what running it takes, never the words.
