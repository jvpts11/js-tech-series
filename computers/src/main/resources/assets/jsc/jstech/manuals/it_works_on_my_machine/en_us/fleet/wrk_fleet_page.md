---
section: wrk_fleet_parts
order: 761
---
# Handing over the wheel

One machine with ten containers is a hobby. Five machines with fifty is a job, and Helmsman is the one who does it. You stop saying run this here, and start saying there shall be three of these. Where, and what happens when a machine dies, is no longer your evening.

> [!DEFINE] Deployment
> What you asked for: an image, and how many copies of it there should be.

> [!DEFINE] Pod
> One of those copies, on whatever machine Helmsman put it.

> [!DEFINE] Control plane
> The machine you typed helmsman init on. It keeps the list of what you asked for, and holds you to it.

1. Install `helmsman` on one Linux machine of the Transition era or later. Only that one needs it.
2. Type `helmsman init` there. It is now the control plane, and also the first of its own crew.
3. Type `helmsman join vault`, with the hostname of each other machine you want, up to 16 machines in all.
4. Ask for something:

```text
helmsman create deployment shop --image=webshop:2.1 --replicas=3
helmsman get pods -o wide
```

Each pod says Running, and the machine it runs on. Now do what everybody does the first time, and switch one of those machines off. Its pods move to the next one that answers. Switch it on again, and they go home.

`helmsman scale deployment shop --replicas=5` changes your mind for you, `top nodes` shows who is working and who is watching, and `delete deployment shop` ends it. Helmsman Dashboard has all of it in a window, with every move it made while you were asleep.

> [!WARNING] The control plane is one machine. If that one goes, nobody is holding the wheel, so do not run it on the server you like to restart.

> [!PROBLEM] helmsman says the connection was refused.
> You are on a machine that is no control plane. Run helmsman init here, or go to the one where you did.

> [!PROBLEM] The pods wait and do not run.
> No machine of the crew answers. Look at helmsman get nodes, then at the energy.

> [!SEE] jsc:containers_and_helmsman, jsc:courier_and_beacon
