---
section: hal_iql_parts
order: 630
---
# The statements

The network's query language, IQL, speaks AI too, at any IQL prompt and from Sigma ([](jsc:what_iql_is)). {{table}} shows a line of each sort, as you would type it.

Table: The AI's statements, with an example of each

| Statement | What it does |
| --- | --- |
| `SAMPLE 64 diamond FROM srv-2 INTO 'C:/data/diamonds.ds'` | Takes 64 diamonds from the server srv-2 into a dataset. |
| `SAMPLE STOCK OF iron_ingot INTO 'iron.ds'` | Reads how the stock of iron went. |
| `SAMPLE PLANS OF sales INTO 'plans.ds'` | Reads the plans the database sales timed. |
| `TRAIN MODEL 'diamond-forge' ON 'diamonds.ds' AT ai-1 CHECKPOINT EVERY 10m` | Teaches a model on the machine ai-1, or on the fastest when you name none. |
| `LOAD MODEL 'diamond-forge' ON ai-1` | Puts the model in a machine's memory. |
| `INFER 16 diamond INTO srv-3 USING MODEL 'diamond-forge'` | Generates 16 diamonds, with a model already loaded. |
| `UNLOAD MODEL 'diamond-forge' FROM ai-1` | Takes the model out of the memory again. |

WINDOW 600000 after the machine loads the model with a shorter context window, which takes less memory and still makes what fits in it. You may end each line with PRIORITY LOW, MEDIUM or HIGH.

> [!DEFINE] Context window
> How many tokens a model works on at once. An item that costs more tokens than the window holds is not made.

You may leave the ending out of a file's name. SAMPLE writes its dataset with .ds at the end, and TRAIN looks for one with .ds, so INTO 'iron' and ON 'iron' name the same iron.ds. A model you make in the Neural Manager gets .mdl the same way. No file with another ending is read as a dataset or a model.

TRAIN, INFER and LOAD are Operations of their own, in the Mainframe's log and its terminal, but they hold no place in its queues: the work is the machines'. From Sigma, Operations.Sample, Train, Infer, Load and Unload do the same for your programs.

> [!PROBLEM] INFER says the item takes more tokens than the model's window.
> Take the model out with UNLOAD and load it again with a longer WINDOW, or on a machine with more memory.

> [!SEE] jsc:ai_statements
