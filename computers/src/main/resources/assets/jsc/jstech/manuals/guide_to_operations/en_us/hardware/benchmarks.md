---
section: hardware
order: 30
---
# Benchmarks

A benchmark gives your computer a set of jobs, times them, and turns the times into a score. Use one to compare two computers, to see what a new part gained you, and above all to check an overclock: whether it really made the computer faster, and whether it holds ([](jsc:overclocking)).

There is one for each age of computers.

> [!DEFINE] Morton SysInfo
> The benchmark of MC-DOS's day. It shows what the computer is and how many times an IMB PC XT it is.

> [!DEFINE] 3DMarc 2001
> A benchmark of graphics cards for Frames, from the Legacy on. It plays four games as fast as the card draws them.

> [!DEFINE] Nerdbench 6
> A benchmark of processors and graphics for any desktop, from the Transition on, with a stress test.

Table: The three benchmarks

| Program | Runs on | You open it by |
| --- | --- | --- |
| Morton SysInfo | MC-DOS, and Frames at its prompt, from the Vintage on | typing `si` at the prompt |
| 3DMarc 2001 | Frames, from the Legacy on | its icon |
| Nerdbench 6 | Every desktop, from the Transition on | its icon |

You get them as any program ([](jsc:programs)). Each needs the computer to itself: while it measures, every core works at its hardest, so the computer draws all its watts and gets as hot as it can. A score is what the computer really did in that time. If its heat slowed it down halfway, the score is lower ([](jsc:cooling)).

> [!NOTE]
> A test goes on when you close its window. It stops if the computer is switched off or its system crashes, and the program then says that the system fell in the middle of it.

## Checking an overclock with Nerdbench

1. Open Nerdbench and press Run a test, before you touch the clock. It takes about half a minute.
2. Set the clock in the firmware, start the computer again, and run the test again.
3. Read the Results page. Each score says how much it is over the same computer at its own settings.
4. Open Stress test and press 30 minutes. If it ends with no core wrong, the clock holds.

A minute here is a minute of the game's clock: 30 minutes go by in 25 seconds, and the 8 hours of the longest test in under seven minutes.

### The Results page

The three scores at the top are One core, Every core and Graphics. One core matters for work that does one thing at a time. Every core matters for a computer with much to do at once. Below them, every test has two bars: the orange one is now, the grey one is the same computer at its own settings. Memory and Disk hardly move with the clock, because a processor waits for them however fast it is.

The strip at the foot says whether the heat slowed the computer in any test, and if not, how many degrees and watts are left before it would.

My runs keeps the last 24 runs of this computer. Press one to see it whole, or right-click it to forget it.

### The stress test

It keeps every core at work and draws the clock, the temperature and the watts as they go. The squares are the cores. A processor has one core that is weaker than the others, and that one gives first: when the clock is close to what the processor holds, it gets a sum wrong now and then, long before the system crashes. Nerdbench names it, and says what would settle it, in millivolts more or in clock less.

{{table}} shows what the line at the foot can say.

Table: What a stress test says

| It says | Do this |
| --- | --- |
| It holds, and more clock would hold too. | Go up by that much if you like. |
| A core is the weakest. | Give it the millivolts it names, or take the clock down by that much. |
| Heat held it back. | Cool the computer better, or take the clock down. |
| It does not hold these settings. | The system fell. Do as it says before you work on the computer again. |

## The server's list

Nerdbench and 3DMarc keep a list of the scores of everybody on the server. Nobody is on it by themselves: press Send mine to the list, on the Results page, and your score takes your place. Sending another replaces it. The Server list page shows who is there, with the processor and the cooling each one used. Press a column to sort by it.

## 3DMarc 2001

Press Benchmark. It plays a mine cart's gallery, an airship, a village and an island in the sea, then measures how fast the card fills the screen and how many triangles it draws. The picture moves at the frames a second your card really makes, so a slow card stutters. The score comes from all of them together.

Demo goes round the games and measures nothing. Press a game in the list to look at that one alone. My results keeps the scores of this computer, and sends one to the server's list. In a computer with no graphics card and no graphics in its processor, it has nothing to draw with.

## Morton SysInfo

Type `si` at the prompt. On the left it lists the computer's parts, and on the right its computing index: how many times faster than an IMB PC XT its processor is, beside three other machines of about its day. The graph below is the index of the last hundred runs. It steps up where you raised the clock in the firmware, and sinks where the heat takes the clock back.

Table: The keys of Morton SysInfo

| Key | What it does |
| --- | --- |
| `F1` | Says how the screen is read. |
| `F2` | Measures the index again, ten times. |
| `F3` | Measures it for an hour of the game's clock, 50 seconds. |
| `F5` | Prints the sheet on the computer's printer ([](jsc:printers)). |
| `Esc` | Gives the prompt back. |

## If something goes wrong

> [!PROBLEM] The score is lower than before I raised the clock.
> The heat slowed the computer. The strip on the Results page says in how many tests. Cool it better, or take off some voltage ([](jsc:cooling)).

> [!PROBLEM] The program says the system fell in the middle of the last test.
> The clock is past what the processor holds. Take it down a step, or add 25 mV, and run the stress test again.

> [!PROBLEM] The bars of now and of its own settings are the same.
> The computer runs at its own settings. Set a faster clock in the firmware first ([](jsc:overclocking)).

> [!PROBLEM] 3DMarc says there are no graphics here.
> Put a graphics card in the computer, or a processor that has graphics of its own ([](jsc:graphics_cards)).

> [!PROBLEM] The command `si` is not found.
> Morton SysInfo is not installed on this computer, or the system is neither MC-DOS nor Frames.

> [!SEE] jsc:overclocking, jsc:cooling, jsc:graphics_cards, jsc:processors
