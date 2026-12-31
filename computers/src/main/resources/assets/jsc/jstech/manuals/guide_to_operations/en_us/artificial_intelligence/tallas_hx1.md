---
section: artificial_intelligence
order: 80
icon: jsc:tallas_hx1
---
# The Tallas HX1

The Tallas HX1 is an Exa PCI Express card with one model cast into its silicon, up to nine billion parameters. It serves that model, and only that model, very fast and on little power, in Workstation Computers and strong computers; it never trains nor changes. For any other model it is no neural processor at all. Use it for a model you are done with, since the card can never learn anything new.

> [!DEFINE] Parameters
> The numbers a model keeps what it learned in. A bigger model has more: 9 B is nine billion.

## Casting a model

A model is cast at the lithography, the program that writes the masks chips are made with ([](jsc:mask_writing)). You need a trained model, an Exa Lithography Station linked to the computer, and a Mask Blank in it. The lithography program's Models tab lists the network's model files. It says whether a Tallas die takes each one (fits, too big at more than 9 B, or untrained), and how big its die and its mask set would be. Write mask set then writes the trained model's weights as the die's masks, on the Mask Blank. The mask carries the model, and so do the die made through it and the card that die goes on. The Exa's bench makes the card from that die ([](jsc:electronics_workbench)). Seat it in a PCI Express slot, and the Neural Manager's This PC page shows it with its model. The computer also needs an inference service, such as vServe, or an AI framework installed: that is the software that serves the card's model to the network ([](jsc:ai_frameworks)).

## A model found in the world

A model on a USB flash drive is found now and then in a university lab or a datacenter of the Standard on: its tooltip says what the model is. Copy its file onto your network to load it.

## If something goes wrong

> [!PROBLEM] The Models tab says a model is too big.
> A Tallas die holds nine billion parameters at most. Make a smaller model in the Neural Manager, and train that one.

> [!PROBLEM] The Models tab says a model is untrained.
> Train it first: only a trained model is cast ([](jsc:neural_manager)).

> [!PROBLEM] INFER says the computer has nothing to serve the card's model.
> Install an inference service or an AI framework on it. INFER goes on by itself.

> [!SEE] jsc:neural_manager, jsc:mask_writing
