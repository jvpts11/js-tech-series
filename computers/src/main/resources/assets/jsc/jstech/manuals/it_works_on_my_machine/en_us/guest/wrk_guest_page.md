---
section: wrk_guest_parts
order: 753
---
# A machine that is not there

Every Linux from the Transition era on can run guests, with nothing to install. The part that does it is called KVM, and it is older than most of the arguments about it.

> [!DEFINE] KVM
> The hypervisor inside Linux: what splits the machine among its guests, and keeps them from meeting.

Say you want a machine named shop. This is all of it, typed at the server's prompt:

```text
virt-install --name shop --vcpus 2 --memory 4096 --os-variant debian
virsh start shop
virsh list --all
```

1. The first line makes the guest, with 2 processors, 4,096 MB of memory and Debian on it. Leave the figures out and it gets 1 processor and 2 GB. There is no disc to put in and no installer to sit through, which already puts it ahead of real computers.
2. The second line starts it. Only now does it take its processors and its memory from the host.
3. The third lists your guests, and shop says running.
4. From any other computer of the network, type `ssh shop`. You are inside a machine nobody will ever trip over ([](jsc:remote_access)).

From here on it is a computer like the others: it has its own name and address, and you install programs in it by name from your network's Mirror ([](jsc:programs)).

## How many fit

The host keeps 1 processor core and 1 GB for itself before anybody else sits down. On a server with 8 cores and 16 GB, that leaves 7 cores and 15 GB. Three guests like shop take 6 cores and 12 GB, and the fourth is told there is no room. A host holds 16 guests at most, whatever you had planned.

To change a guest's size, stop it first. You would not swap a real one's memory while it runs either, or you would once.

```text
virsh shutdown shop
virsh setvcpus shop 4 --config
virsh setmem shop 8G --config
virsh start shop
```

> [!WARNING] When the host starts again, its guests stay off until you start each one. Put that on a note beside the power button.

> [!PROBLEM] The guest does not start.
> It asked for more than the host has free, and the answer says what it lacks. Stop another, or make this one smaller.

> [!PROBLEM] ssh finds no such machine.
> The guest is off. A machine that is not there is hard to tell from one that is off, so ask virsh list --all.

> [!SEE] jsc:virtual_machines, jsc:remote_access, jsc:mirror
