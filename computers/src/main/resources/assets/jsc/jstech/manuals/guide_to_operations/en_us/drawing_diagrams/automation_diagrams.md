---
section: drawing_diagrams
order: 702
---
# Diagrams of automation

A diagram of automation says when the network should do something, and what. You draw it as boxes joined by arrows, and Visual Paradox ([](jsc:visual_paradox)) writes the jobs in IQL for you.

> [!DEFINE] Job
> A task the network starts by itself, when something happens or every so often ([](jsc:iql_jobs)).

```drawing jsc:desktop 97 Five jobs in one drawing. The green path is the one that would run now.
{"system":"jsc:frames_11","windows":[{"program":"jsc:visual_paradox","x":4,"y":3,"w":504,"h":311,"example":"night,try"}]}
```

## What it needs

Jobs run on a network whose Mainframe has an IQL engine and the Automation Engine ([](jsc:automation_engine)). To draw, you need neither.

## Drawing a job

1. On the first page, press Automation.
2. Press When, and choose in the panel what sets it going.
3. With that box picked, press If to ask a question, or Do to say what is done. The new box is joined to the picked one.
4. Pick the box and fill in the panel.
5. Press Try it. What would run now, with what your network holds, lights up in green.
6. Press Send. Each box at the end of a path becomes a job.

{{table}} lists the boxes.

Table: The boxes of a diagram of automation

| Box | What it can say |
| --- | --- |
| When | The network's stock of a thing falls below a number or rises to it, it is a certain time or day, something happens in the world, or every so often. |
| If | There is that much of a thing or more, there is less, or it is a certain day. Its yes goes out at the right and its no at the foot. |
| Do | Craft, bring from another network, switch a bus or a redstone line, back up, or any statement of IQL. |
| Tell | Words the network says in its Messenger ([](jsc:messenger)). |

The panel shows every job the drawing becomes, whether it would run now, and its IQL. Save as IQL keeps them in a file, to run later or on another network.

What happens in the world and every so often cannot wait for a question, because the network does not ask anything between them and the job. Put the question in another path.

## If something goes wrong

> [!PROBLEM] The foot says a shape does not say all it has to.
> The box with the orange mark has an empty field. Pick it and fill it in.

> [!PROBLEM] The foot says nothing leads to a shape.
> Press Link, then the box before it, then the box itself.

> [!PROBLEM] It says jobs need the Automation Engine.
> Install the Automation Engine on the Mainframe ([](jsc:automation_engine)).

> [!SEE] jsc:visual_paradox, jsc:iql_jobs, jsc:automation_engine
