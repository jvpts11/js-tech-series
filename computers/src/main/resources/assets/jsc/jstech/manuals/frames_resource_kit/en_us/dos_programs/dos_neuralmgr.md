---
section: dos_programs
order: 210
---
# The Neural Manager on MC-DOS

The Neural Manager is the program that shows your network's AI, the models that learn from what you store, and gives them work ([](jsc:neural_manager)). Type `neuralmgr` at the prompt and it takes the whole screen. On Frames it opens as a window.

It does not come with the system. It ships on a floppy disk, found in the abandoned buildings of the Vintage era ([](jsc:abandoned_buildings)) or bought from a Programmer ([](jsc:computer_villagers)), and you install it with `install neuralmgr`. The computer also has to be on a network ([](jsc:first_network)), and some machine of that network needs an AI framework to do the work ([](jsc:ai_frameworks)).

Your network's models stand in a box, each with what it is built on, what it knows, its size and where it is loaded. Under it are the trainings, the machines and the log. {{table}} shows its keys.

Table: The keys of the Neural Manager

| Key | What it does |
| --- | --- |
| `Up and Down` | Move through the models. |
| `F4` | Starts a TRAIN line. |
| `F5` | Starts a SAMPLE line. |
| `F6` | Starts an INFER line. |
| `Enter` | Sends the line to the network. |
| `Esc` | Throws the line away, or leaves the program when there is none. |
| `F10` | Leaves the program. |

F4, F5 and F6 write only the first word of the line. You finish it as a statement of IQL, such as SAMPLE and the item you want the model to learn, and the network answers in the log ([](jsc:ai_statements)).

```command
id: jsc:command/mc_dos/neuralmgr
```

## If something goes wrong

> [!PROBLEM] The prompt says "Bad command or file name" to neuralmgr.
> The program is not installed on this computer. Install it from its floppy disk ([](jsc:programs)).

> [!PROBLEM] The box of models is empty.
> The network has no model yet. Sample some items and train a model on them, as its own page shows ([](jsc:hal_manager_page)).

> [!SEE] jsc:neural_manager, jsc:ai_statements
