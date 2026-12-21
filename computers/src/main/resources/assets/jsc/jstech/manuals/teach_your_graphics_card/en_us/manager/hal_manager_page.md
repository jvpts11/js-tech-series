---
section: hal_manager_parts
order: 610
---
# The Neural Manager

The Neural Manager (neuralmgr at a prompt) shows the network's AI. Overview has the tokens of the last hour, the models, the trainings and what needs a look. Models lists every model file on the network with its icon and its tile, what it is built on, how big it is, how much of what it learned was made by models, and where it is loaded. Datasets lists what SAMPLE took; Trainings what is training and how far it got; Servers each AI Server with its cards and its heat; This PC, on a computer with a neural processor or a Tallas HX1, what runs on that computer itself.

New creates a model: its name, its icon and colour, what it is built on (from a small MLP to a Transformer, a mixture of experts or a diffusion model) and how big. A new model is not ready at once: its weights are written first, which takes longer the bigger it is, and the window shows how far that is. Train teaches a model a dataset; Sample takes a dataset from a server's items; Load puts a model in a machine's memory, video memory first.

A training writes checkpoints as it goes. If its machine goes off, it goes back to the last checkpoint when the machine comes back; you can pause it, and stopping writes a checkpoint first.
