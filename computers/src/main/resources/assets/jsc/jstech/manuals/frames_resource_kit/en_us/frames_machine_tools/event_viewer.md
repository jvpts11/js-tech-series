---
section: frames_machine_tools
order: 225
---
# The Event Viewer

Your computer writes down what happens to it: when it started, how it went down, what you installed and who came in over the network. The Event Viewer lets you read that. Open it when you find a computer dark that you left on, since it says why it stopped.

It comes with every Frames from Frames XP on. It is in the Administrative Tools of the Start menu, and eventvwr opens it from the prompt or from the Run box.

> [!DEFINE] Event Viewer
> The program of Frames that shows what the computer wrote down about itself, one line for each thing that happened.

## Finding out why a computer stopped

1. Start the computer again and open the Event Viewer.
2. Click "System" on the left. The latest event is at the top.
3. Click "Show errors only" on the right, so only what went wrong is left.
4. Click the first line. The whole event is written under the list.

{{table}} shows what the lines of a computer that stopped by itself mean.

Table: Why a computer goes dark

| The event says | What to do |
| --- | --- |
| The power was cut | Nothing reached the computer any more. Look at its cable and at what feeds it ([](jsc:turning_on)), or give it a battery ([](jsc:upses)). |
| The line fed the machine less than it draws | Bring it a stronger line, or take machines off the one it has. |
| The power supply failed | Put another one in its case ([](jsc:power_supplies)). |
| The processor passed its safe temperature | It needs a better cooler ([](jsc:cooling)). |
| It ran out of memory | Open fewer programs, or put more memory in ([](jsc:memory)). |
| A part was taken out while it ran | Shut the computer down before you open its case. |

After any of them, the next start adds a line of its own: "The run before this one ended with no shutdown."

## The three logs

Table: What each log keeps

| Log | What is in it |
| --- | --- |
| Application | The programs you installed and the ones you removed. |
| Security | Who came in from another computer. |
| System | Each start and each shutdown, the services, and why the computer went down. |

Each line has its level, which is Information, Warning or Error, the day and the hour of the world, what wrote it, and a number. "Refresh" reads the logs again, and "Show every event" brings back what the errors hid.

The logs stay on the system disk when the computer goes off. They keep the latest lines, and the oldest make room for them. A system installed anew starts with empty logs.

On a Linux, journalctl reads the same things at the prompt ([](jsc:system_log)). On Quince's systems the program is called Console.

## If something goes wrong

> [!PROBLEM] The Event Viewer says "There are no events in this log."
> Nothing of that kind has happened yet, or only errors are being shown. Click "Show every event".

> [!PROBLEM] The computer stopped, and System says nothing about it.
> The system was not up yet: a computer that stops at its firmware has no system to write anything down. Look at what the firmware shows ([](jsc:firmware)).

> [!SEE] jsc:task_manager, jsc:system_log, jsc:services
