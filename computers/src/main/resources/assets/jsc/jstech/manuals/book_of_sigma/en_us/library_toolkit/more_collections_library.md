---
section: library_toolkit
order: 465
---
# Queue, Stack, Set, and Find and Sort with a function

Sigma# 3 adds three collections to List and Map, for the times when order or being there once is what matters: a Queue for jobs done in the order they came, a Stack for going back over your steps, and a Set for things you have already seen. They live in System.Collections: write using System.Collections.\*; at the top of the file. It also adds two calls on a list that take a function you write with => ([](jsc:sigma_version_three)).

You make each one with new and the type it holds, as new Queue<string>(). {{table}} shows what they do:

Table: The new collections

| Member | What it does |
| --- | --- |
| `Queue<T>.Enqueue(value), Dequeue(), Peek()` | A queue gives back first what it was given first. Dequeue takes it out; Peek only looks. |
| `Stack<T>.Push(value), Pop(), Peek()` | A stack gives back first what it was given last. Pop takes it out; Peek only looks. |
| `Set<T>.Add(value), Remove(value), Items()` | A set holds each value once. Add gives false when it already held the value, and Remove when it did not hold it. Items gives a List of them, in the order they came. |
| `Count, Contains(value), Clear()` | On all three, as on a list. |

None of the three is walked with foreach. Take from a queue or a stack while its Count is above 0, and walk a set by its Items().

The two calls on a list that take a function you write with => are these:

Table: A list with a function

| Member | What it does |
| --- | --- |
| `List<T>.Find(test)` | The first element the test says true to, or the type's empty value: 0, false or null. |
| `List<T>.Sort(compare)` | Sorts the list by a comparison of two elements, which gives below 0 when the first comes first. Elements it finds equal keep their order. |

Find and Sort call your function again and again, and each call costs what its instructions cost. A long list that is far out of order takes many calls to sort.

These lines sort a list from the smallest number, find the first number above 16, and print the jobs of a queue in the order they came:

```sgs Sorting.sgs
List<int> counts = new List<int>();
counts.Add(64); counts.Add(8); counts.Add(32);
counts.Sort((a, b) => a - b);
int big = counts.Find(n => n > 16);
```

```sgs Jobs.sgs
Queue<string> jobs = new Queue<string>();
jobs.Enqueue("smelt iron");
jobs.Enqueue("craft torches");
while (jobs.Count > 0) {
    Console.PrintLine(jobs.Dequeue());
}
```

> [!DEFINE] Queue
> A collection that gives back first what came in first, as a line of people does.

> [!DEFINE] Stack
> A collection that gives back first what came in last, as a pile of plates does.

## If something goes wrong

> [!PROBLEM] The program stops and says the queue is empty, or the stack is empty.
> Check Count before Dequeue, Pop or Peek.

> [!PROBLEM] The compiler says foreach walks an array or a list, not a Set.
> Walk its Items() instead, as in foreach (string name in seen.Items()).

> [!PROBLEM] Find gives the number 0, and you cannot tell whether it found one.
> 0 is also the empty value of a number. Ask with a loop of your own, or keep objects in the list, whose empty value is null.

> [!SEE] jsc:sigma_list_map
