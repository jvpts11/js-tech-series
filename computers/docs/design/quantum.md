# Quantum computing

The Exa's signature: the first useful quantum computer, a QPU the network dispatches Operations to. The Singularity's
simulator keeps the quantum memory and interconnect; the Exa is the first useful quantum computing, the Singularity
quantum at scale ([The cosmological simulator](simulator.md)). Every number on this page is a first estimate.

## The maker and its QPUs

IMB (Intelligent Machine Business, IBM's parody, with its striped mark) makes the QPUs, after IBM's public roadmap with
its real codenames, extrapolated past it:

| QPU | Year | Logical qubits | Gate budget | Choices it weighs | Draw |
| --- | ---: | ---: | ---: | ---: | ---: |
| IMB Kookaburra | 2026 | 24 | 1,000,000 | 7 | 25 kW |
| IMB Cockatoo | 2027 | 48 | 5,000,000 | 10 | 30 kW |
| IMB Starling | 2029 | 200 | 100,000,000 | 21 | 60 kW |
| IMB Kestrel | 2031 | 630 | 316,000,000 | 38 | 90 kW |
| IMB Blue Jay | 2033 | 2,000 | 1,000,000,000 | 69 | 150 kW |
| IMB Peregrine | 2035 | 4,000 | 3,000,000,000 | 92 | 220 kW |
| IMB Albatross | 2037 | 8,000 | 10,000,000,000 | 124 | 320 kW |

A QPU has logical qubits and a gate budget, and every problem asks for some of each; error correction stays hidden in
those numbers. The rest of their figures are in [New parts](new-parts.md). The QPU module is a copper module of qubit
chips on its coax lines, set in the quantum computer's chandelier ([Recipes](recipes.md)).

## The quantum computer

- **A built multiblock**, 3 wide, 4 tall and 3 deep, after IBM's System Two: its terminal, the console, at the foot of
  the front; two QPU Chandeliers in the middle, in a case of any glass; the Dilution Refrigerator under them and over
  them, its compressor and its head; the QPU Control Electronics as its back wall; machine casings for the rest. Once it
  stands it is drawn whole: a black frame with a plinth and its vents, a cap with IMB's mark, a cyan lamp when ready and
  an amber one while it cools, and in the glass the chandelier.
- **The chandelier**, after IBM's own cutaway of its cryostats: a round steel plate at 300 K and five of gold under it,
  each smaller, four collared posts a storey, the lines all round the core, held by a slim ring, with their attenuators
  and their loops of slack, and a core that differs at every storey: two bellows, the still's pot, the copper coil, the
  step exchangers on the mixing chamber. The processor hangs at its foot in a copper can, its window lit violet while it
  works. The console draws the same pieces flat, a pixel each.
- **Its ports are the series' own**, one to a block, all on its back: cold water, energy and hot water along the foot,
  helium and data a block higher. The data port is an entry of the chain's machine kit ([Survival](survival.md)), on the
  backbone's cables, for a machine that is on the network by itself.
- **The module** is set by right-clicking the console with it and taken out with an empty hand while sneaking, only
  while the machine is switched off. Opening the cryostat warms it whole.
- **It is a network node** the Mainframe dispatches Operations to, named after its processor and its number on the
  network (`STARLING-01`); the classical parts of a problem (preparing it, reading the result) are the Mainframe's, as
  quantum-centric supercomputing does.

## The cold

A dry dilution refrigerator takes it to about 10 mK on energy and cooling water (a day or two in reality, minutes in
the game):

- It needs energy, cold water (a millibucket a second for each kilowatt it draws, given back hot), room for the hot
  water, and 60 mB of helium once: its mixture, which stays in it. The Air Separation Unit makes the helium
  ([Survival](survival.md)).
- It cools for 5 minutes, then calibrates its processor for 1. It draws 95% of its processor's watts while it cools, 60%
  to stay cold and all of them while it solves something.
- A second without any of its needs warms it, 10 minutes from cold to the room's temperature, and costs it its
  calibration whole. It cools again by as much as it warmed. What it was handed is held meanwhile.

**The QPU console** draws the cryostat with its stages and their temperatures (50 K, 4 K, 800 mK, 100 mK and 10 mK), the
qubits, the gates, the mixing and the draw, and its Operations (a computer keeps the inventory: the QPU holds no items);
the CALIBRATE switch, and the HELIUM LINE switch, greyed without J's Industrial; the lamps for the cold, the control and
the network. While something is missing everything is amber and it says what; while it cools, COOLING DOWN with its bar
and the Operations held.

## OPTIMIZE

The Mainframe sends a quantum computer the searches too big for its planners, as an Operation of its own
([Operations](operations.md)), which holds none of its queues and goes in no player's way:

| Problem | What it chooses | When |
| --- | --- | --- |
| Craft plan | Which recipe makes each thing a craft goes through, the plan that takes the least out of storage | 5 recipes or more to choose among |
| Bus routes | Which server each raw material is drawn from, the one that gives it soonest | 5 places or more |
| Schedule | The order of the Operations waiting for a queue, the least left to do first within each priority | 5 waiting or more, past the queues there are |

- A choice is a qubit, and the choices that exclude each other take four more for every five pairs of them; the gates
  are 250 for each pair of qubits. A problem holds the processor 2 to 10 seconds, by its gates.
- It is asked by the core's planner and by NextgreIQL's, which weighs the answer as one more plan of its own.
- The search weighs every combination of recipes, up to 512 plans; past that it settles from the network's own choice,
  changing a recipe at a time while the plan gets better. The answer is never worse than the network's own plan.
- **It never stops a craft**: a problem that fits no processor stays with the planner, and one held for 20 seconds is
  given up, the craft going on with the plan the network makes alone.

## CRACK, and the wallets

- **Classical cryptography falls late**: a 256-bit curve's key takes about 2,330 logical qubits by real estimates, and
  2.5 billion gates here, so Blue Jay falls just short and the break comes with the extrapolated QPUs of 2035 and 2037.
- **What it breaks** is a Teracoin or an Ethera wallet whose public key is exposed: an address is a hash of the key, so
  the key is unknown until the first time the wallet signs something, a send, a print or a deposit. From then on the
  CRACK Operation finds the key that spends, in 10 minutes on a Peregrine and 3 on an Albatross; the planners' problems
  go ahead of it, and it goes on from where it was ([Teracoin](teracoin.md)).
- **Quizkit** (Qiskit's parody, by IMB, from the Exa, on every system) is the tool at the prompt: `quizkit backends`
  lists the network's quantum computers, `quizkit jobs` their problems, `quizkit shor <address>` runs the search and
  saves the key as a wallet's file on the computer that asked, which has to stay on.
- **Post-quantum wallets** sign with ML-DSA, NIST's standard, and are never cracked; an Exa computer makes them.
- **The server's `quantum_attacks` setting** turns the searches off ([Implementation](implementation.md)).
- Teracoin's mining stays classical, as Grover's square-root gain on hashing does not pay in practice.

## To build

- **Liquid helium**, the other path to the cold, with J's Industrial (faster cool-down, less energy); how it meets J's
  Industrial's own Dilution Refrigerator and its superconducting qubits is settled with J's Industrial's quantum tier.
- **Chemistry simulation**, with J's Industrial: SIMULATE, research data for the Computational Research Computer's
  discoveries, as the supercomputer's simulated data ([Servers and racks](servers-and-racks.md)).
- **The network security's side** of the break, with its own cycle ([Security](security.md)).
