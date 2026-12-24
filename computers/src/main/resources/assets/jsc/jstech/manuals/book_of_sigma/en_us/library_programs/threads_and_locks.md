---
section: library_programs
order: 444
---
# Threads and lock

A thread is a line of work inside one program. Every program has one, its main thread, and can start more, so it does several things side by side: one thread waits for an answer from the network while another goes on counting. Threads of one program share its memory, and only one of them runs at a time: the machine gives each a turn in turn.

Thread is in System.Threading, and exists only in Sigma#. Sigma has no threads, and it has no lock statement either.

```sgs Tally.sgs
using System.IO.*;
using System.Threading.*;

namespace Garage;

class Tally
{
    int total = 0;

    void Add()
    {
        for (int i = 0; i < 100; i++)
        {
            lock (this)
            {
                total = total + 1;
            }
        }
    }

    static void Main()
    {
        Tally tally = new Tally();
        Thread helper = Thread.Start(tally.Add);
        tally.Add();
        helper.Join();
        Console.PrintLine("" + tally.total);
    }
}
```

Two threads each add one 100 times to the same total, and the program prints "200". Join is what makes Main wait for the helper. Without it, the helper would end with the program.

{{table}} shows the members of Thread.

Table: Thread members

| Member | What it does |
| --- | --- |
| `Thread.Start(action)` | Starts a new thread that runs the method or the lambda you hand it, and gives a Thread. |
| `Thread.Current` | The thread that is running this part of your program. |
| `Thread.Sleep(ticks)` | Stops the thread for that many ticks. |
| `Thread.Yield()` | Gives the turn to the next thread. |
| `Thread.Id` | The number of the thread. The main thread is number 1. |
| `Thread.Running` | Yes while the thread runs. |
| `Thread.Join()` | Waits until the thread ends. |
| `Thread.Join(ticks)` | Waits at most that many ticks. Gives yes when the thread ended in that time. |
| `Thread.Stop()` | Stops the thread. |

Start, Current, Sleep and Yield are written after the word Thread. The others are written after the name of your variable, as helper.Join().

The method a thread runs takes nothing and gives nothing back. Hand it what it needs through the fields of an object, as above, or through a lambda, which can use the variables around it ([](jsc:sigma_delegates_events)).

A thread runs a few instructions at a time, and 64 at most before another thread of the same program has its turn. Starting one costs 49 instructions, and a program has at most 64 threads at once. More threads do not make a program faster: they share the instructions the machine gives it ([](jsc:credits_per_tick)). What they buy you is that one can wait while the others work.

Sleep and Join count ticks, and 20 ticks make one second. A thread that sleeps or waits costs nothing.

The threads of a console program end when its Main returns. Those of a resident program go on from one tick to the next, and come back with the world after a save.

## Lock

Between two turns, another thread can change what yours was working on. Reading total, adding 1 and writing it back takes several instructions, and if another thread adds its own in the middle, one of the two is lost. A lock stops that: while one thread holds the lock of an object, any other thread that asks for it waits.

1. Write lock, then the object in round brackets, as lock (this).
2. After the brackets, write the block of statements the lock covers.
3. Use the same object in every place that touches the same data. A lock on another object protects nothing.

The lock is let go of when the block ends, however it ends: at its last line, or through a return, a break or a continue. Only an object can be locked. A thread that finds the lock held by another thread waits, and costs nothing until the lock is free. A thread that already holds a lock can take it again.

> [!DEFINE] Thread
> A line of work inside one program, sharing its memory with the program's other threads.

> [!DEFINE] Lock
> A claim on an object, so that only one thread at a time runs the steps that hold it.

## If something goes wrong

> [!PROBLEM] The program stops and says there is no body to run on the thread.
> Give Thread.Start a method with a body of steps to run. A variable that holds null is not one.

> [!PROBLEM] The program stops and says there is no thread here.
> The variable holds null, because no thread was started into it. Give it the value Thread.Start gives back.

> [!PROBLEM] The program stops and says that a program has at most 64 threads at once.
> Wait for some of them to end with Join before you start more, or have fewer threads do more work each.

> [!PROBLEM] A thread never finishes its work.
> The program is a console program, and its Main returned first. Call Join on the thread before Main ends.

> [!PROBLEM] The program goes quiet, and two of its threads wait for ever.
> Each holds a lock the other one wants. Take the locks in the same order in every thread, or use a single lock.

> [!PROBLEM] The compiler says only an object can be locked.
> Lock an object, such as a value of a class you write, not a plain number.

> [!PROBLEM] The compiler refuses Thread or lock in Sigma.
> Use Sigma#, or write the program so that its steps run one after another.

> [!SEE] jsc:sigma_delegates_events, jsc:sigma_runtime_stops, jsc:running_programs
