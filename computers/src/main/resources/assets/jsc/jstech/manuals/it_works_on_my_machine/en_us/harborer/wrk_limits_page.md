---
section: wrk_harborer_parts
order: 758
---
# 137, and other things to say

A container that asks for more memory than its limit is stopped on the spot, with the code 137. No warning, no negotiation. `harborer ps -a` still shows it, with the number, like a coat left on a chair.

The cure is a bigger `-m`. The other cure is finding out why it wanted so much, which nobody has ever done on the first day.

```text
harborer logs shop
harborer stats --no-stream
harborer stop shop
harborer rm shop
```

`logs` prints what it wrote before it died. `stats` shows what each running container takes of the processors, the memory and the network. `stop` stops one, `start` starts it again with what it had, and `rm` removes one that is stopped. You cannot remove one that is running, and for a good reason: somebody did.

A machine that starts again starts with every container stopped. It also keeps 32 containers at most, running or not, so remove the ones you were only trying.

> [!NOTE] Nothing you do inside a container's limits touches the one beside it. That is the point of the box, and the reason this chapter is so short.

> [!PROBLEM] The answer says "Not enough memory".
> The boxes that are running already hold it all. Stop one, or put more memory in the machine.

> [!PROBLEM] It says there is no such container.
> It has another name. harborer ps -a shows them all, the stopped ones too.

> [!SEE] jsc:containers_and_helmsman, jsc:memory
