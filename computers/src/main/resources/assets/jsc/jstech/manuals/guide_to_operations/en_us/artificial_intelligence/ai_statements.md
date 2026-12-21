---
section: artificial_intelligence
order: 50
icon: jsc:ai_rack
---
# SAMPLE, TRAIN, INFER and LOAD

The AI's statements run at any IQL prompt, in a script or a job, and from Sigma.

Table: The AI's statements

| Statement | What it does |
| --- | --- |
| SAMPLE n item [FROM server] INTO 'path' | Takes n of an item from the network, or one server, into a dataset. |
| SAMPLE STOCK OF item INTO 'path' | Reads the item's stock, day by day, from the Mainframe's log. |
| SAMPLE PLANS OF database INTO 'path' | Reads the plans a database timed. |
| TRAIN [MODEL] 'model' ON 'dataset' [AT machine] [CHECKPOINT EVERY 10m] | Teaches a model a dataset, on the machine named or the fastest. |
| INFER n item [INTO server] [USING [MODEL] 'model'] | Generates items with a loaded model. |
| LOAD [MODEL] 'model' ON machine | Puts a model in a machine's memory. |
| UNLOAD [MODEL] 'model' FROM machine | Takes it out again. |

You can end each with PRIORITY LOW, MEDIUM or HIGH. TRAIN, INFER and LOAD are Operations in the Mainframe's log, but they hold no place in its queues. From Sigma, Operations.Sample, Train, Infer, Load and Unload.

## If something goes wrong

> [!PROBLEM] INFER says no model can make the item.
> Load a model that learned the item on a machine of the network, or name one with USING.
