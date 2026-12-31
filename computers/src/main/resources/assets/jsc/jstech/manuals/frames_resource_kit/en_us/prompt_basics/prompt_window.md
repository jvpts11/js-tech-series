---
section: prompt_basics
order: 233
---
# The Command Prompt window and its keys

The Command Prompt is the window where you type a command and read what the machine answers. It does what the windows of the desktop do, and much that they do not: a command can work on the network, on another computer or on a schedule. A command is a word that names a program, followed by the words that say what it works on. You press [[Enter]] to run the line.

> [!DEFINE] Command
> A program that you call by its name, with the words after the name that say what it works on.

> [!DEFINE] Program
> A set of instructions that the computer runs when you call it by name.

On Frames, open it from the Start menu ([](jsc:start_menus)) or from its icon on the desktop. It comes with every edition, so there is nothing to install. On MC-DOS, the disk operating system (DOS), there is no window: the prompt is the whole screen, and it takes the same commands and the same keys ([](jsc:dos_prompt)).

Frames 7 and later have a second prompt beside it, Megashell, with commands of its own. Linux and the other Unix systems have their own terminal, and MC-NET its own prompt.

Try it with two lines. Type dir and press [[Enter]], and you see the files in the folder you are in. Type help, and you see every command the machine has ([](jsc:finding_a_command)).

```drawing jsc:desktop 97 The Command Prompt window on Frames 10.
{"system":"jsc:frames_10","windows":[{"program":"jsc:command_prompt","x":30,"y":20,"w":300,"h":180}],"zoom":1.5,"zoom_x":0,"zoom_y":0}
```

Above the line you type, the window keeps what the machine has answered. That kept output is the scrollback, and the mouse wheel scrolls back through it: 256 lines in the window of Frames, and 512 on the screen of MC-DOS. While you are scrolled back, the window shows "scrolled +" and a number of lines.

> [!DEFINE] Scrollback
> The output that the window keeps above the prompt, so that you can read back what has scrolled off the top.

## The keys

Table: Keys at the prompt

| Key | What it does |
| --- | --- |
| `Enter` | Runs the typed line. |
| `Tab` | Finishes the word you are typing. When several names fit, each press goes to the next one, and Shift with Tab goes back. |
| `Up` | Shows the line you typed before it, one step back. |
| `Down` | Shows the line you typed after it, one step forward. |
| `Esc` | Puts back what you had typed, when Tab has just changed the line. Otherwise it leaves the monitor, and the window stays open for when you come back. |
| `Ctrl+C` | Copies the text you have picked out with the mouse. With nothing picked out, it interrupts a tool that is running. |
| `Ctrl+V` | Pastes text, up to 16 lines. Every line but the last runs as it arrives. |
| `Ctrl+L` | Clears the window, as cls does. What you were typing stays. |
| `Page Up, Page Down` | Go back through the output a page at a time, and on again. |
| Mouse wheel | Scrolls back through the output. |

> [!DEFINE] Tab completion
> Having the prompt finish the word you have begun, so that you need not type the whole of it.

> [!DEFINE] Interrupt
> A signal that asks a running tool to stop.

Some commands are tools that take a while or ask you questions, such as an install or a disk check. While one runs, the prompt is the tool's. Wait for it to finish, or press [[Ctrl]]+[[C]] to interrupt it.

## Finishing a word with Tab

The first word of the line is a command this machine has. After it, [[Tab]] offers what the command takes: a folder after cd, a file or a folder after type, a switch once you have typed its stroke, and the names of drives, packages, services and other computers where a command wants one. A name with a space in it goes in quotes. In the window on the desktop, run goes on to the programs it can open.

When several names fit, the first press writes the letters they share, and the next ones go round the names one at a time. The prompt never lists them. Capitals and small letters are the same here, so cd doc finds Documents. Keep typing and the line goes on from the name you see. When nothing fits, the line stays as it is.

## Limits and history

A line holds at most 256 characters. The machine keeps the lines you type as its history, so that the Up and Down keys bring them back. An empty line is never kept, and a line typed twice in a row is kept once. Opening the window starts an empty scrollback, but the line history stays.

## If something goes wrong

> [!PROBLEM] The line is cut off.
> A line holds at most 256 characters. Split it into two lines, or put the long part in a file.

> [!PROBLEM] What you type does nothing while a tool runs.
> The tool has the prompt. Wait for it to finish, or press [[Ctrl]]+[[C]].

> [!PROBLEM] Ctrl+C does not stop a tool.
> The tool must be running in this window. One left running in the background does not answer Ctrl+C: stop it with taskkill ([](jsc:tasks_and_jobs)).

> [!PROBLEM] Ctrl+C stopped the tool when you wanted to copy.
> Nothing was picked out. Drag the mouse over the text first, then press [[Ctrl]]+[[C]].

> [!PROBLEM] Esc leaves the monitor, but the editor stays open.
> An editor takes the whole prompt until you leave it with its own exit key ([](jsc:editors_overview)).

> [!SEE] jsc:finding_a_command, jsc:help_on_a_computer, jsc:the_systems
