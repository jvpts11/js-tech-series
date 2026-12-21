---
section: artificial_intelligence
order: 30
icon: jsc:ai_rack
---
# The Neural Manager

The Neural Manager is the network's AI in one window, on every desktop, and neuralmgr at a prompt. Its pages: Overview (the tokens of the last hour, the models, the trainings, and what needs a look), Models, Datasets, Trainings, Servers, and This PC on a computer with a neural processor or a Tallas HX1.

New creates a model: a name, an icon (an item or a symbol) on a coloured tile, what it is built on and how big. Its weights are written first, which takes a while for a big one; the window shows how far. A trained model can be fine-tuned, or have a next generation made from it, named with -v2 and on.

Train, Sample and Load open their dialogs; a model's card tells you what it learned, how much of that was made by models, and where it is loaded. A machine that switches off lets go of the models it held.

Servers lists your machines rack by rack. Each AI Rack heads its own with a strip: the water its CDU carries away, its Power Shelf's supply units, and how many cards its GPU Interconnect Switch joins into one. Under it each machine shows its heat, its clock, and its cards, each painted by the model in its memory.

At a Mainframe's console, and on any system with no desktop, type `neuralmgr`: it takes the whole screen, your models in a box over the trainings, the machines and the log; [[F4]], [[F5]] and [[F6]] start a TRAIN, a SAMPLE or an INFER line, and [[F10]] gives the terminal back.

```command
id: jsc:command/mc_net/neuralmgr
```
