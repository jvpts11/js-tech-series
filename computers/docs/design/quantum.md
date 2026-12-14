# Quantum computing

The Exa's signature: the first useful quantum computer, a QPU the network dispatches Operations to. The Singularity's
simulator keeps the quantum memory and interconnect; the Exa is the first useful quantum computing, the Singularity
quantum at scale ([The cosmological simulator](simulator.md)). Nothing of it exists yet; all of this page is still to
build. Every number on it is a first estimate.

## To build

### The maker and its QPUs

IMB (Intelligent Machine Business, IBM's parody, with its striped mark) makes the QPUs, after IBM's public roadmap with
its real codenames, extrapolated past it:

| QPU | Year | Logical qubits | Gate budget |
| --- | ---: | ---: | ---: |
| IMB Kookaburra | 2026 | 24 | 1,000,000 |
| IMB Cockatoo | 2027 | 48 | 5,000,000 |
| IMB Starling | 2029 | 200 | 100,000,000 |
| IMB Kestrel | 2031 | 630 | 316,000,000 |
| IMB Blue Jay | 2033 | 2,000 | 1,000,000,000 |
| IMB Peregrine | 2035 | 4,000 | 3,000,000,000 |
| IMB Albatross | 2037 | 8,000 | 10,000,000,000 |

A QPU has logical qubits and a gate budget, and every problem asks for some of each; error correction stays hidden in
those numbers. Their power and the rest of their figures are in [New parts](new-parts.md). The QPU module is a copper module of qubit chips on its coax lines, set in the quantum computer's
chandelier ([Recipes](recipes.md)).

### The quantum computer

- A multiblock, 3 wide, 4 tall and 3 deep, after IBM's System Two: a black frame with a glass case and a plinth with
  vents, its terminal at the front's foot; inside, the gold chandelier, its plates from 300 K down to the mixing
  chamber, four stepped slabs a plate, the rods, eight coax lines with their attenuators and the copper QPU module
  glowing violet at its foot; the control electronics as its back wall; a cap with IMB's mark, a cyan lamp when ready
  and an amber one while it cools; four couplings behind (cold, warm, power, helium), the series' own ports.
- It is a network node the Mainframe dispatches Operations to; the classical parts of a problem (preparing it, reading
  the result) run on servers, as quantum-centric supercomputing does.
- **The cold without J's Industrial**: a dry dilution refrigerator, about 10 mK on electricity and cooling water, with
  heavy power and a cool-down time (a day or two in reality, minutes in the game); a power loss or a thermal event warms
  it, and it cools and recalibrates again, its Operations held meanwhile. Its helium mixture is filled from the Air
  Separation Unit's helium ([Survival](survival.md)). With J's Industrial installed, liquid helium is the other path
  (faster cool-down, less power); how it meets J's Industrial's own Dilution Refrigerator and its superconducting
  qubits is settled with J's Industrial's quantum tier.
- **The QPU console**: the cryostat drawn with its stages and their temperatures (50 K to 10 mK), the qubits, the gates,
  the mixing and the draw; its Operations (a computer keeps the inventory: the QPU holds no items); switches to
  calibrate and, with J's Industrial, for the helium line; after a power loss everything amber, COOLING DOWN with its
  bar, the Operations held.

### What it is for

- **OPTIMIZE**, a new Operation: the autocrafting planners and NextgreIQL's send it their big plan searches (crafts with
  many alternatives, bus routes, the scheduling of Operations) ([Operations](operations.md)).
- **Chemistry simulation**: with J's Industrial, research data for the Computational Research Computer's discoveries,
  as the supercomputer's simulated data ([Servers and racks](servers-and-racks.md)).
- **Classical cryptography falls late**: ECC-256 needs about 2,300 logical qubits by real estimates, so Blue Jay falls
  just short, and the break comes with the extrapolated QPU of 2035: the signatures of Teracoin wallets whose public key
  is exposed can be forged, which brings post-quantum wallets (ML-DSA, NIST's standard); the network security's side
  comes with its own cycle. Teracoin's mining stays classical, as Grover's square-root gain on hashing does not pay in
  practice ([Teracoin](teracoin.md)).
