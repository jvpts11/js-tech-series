# New parts

The parts designed for the mod and not in the code yet, with their figures, from the approved catalogues. The
[Catalogue](catalogue.md) is generated from the code; each part below moves into it when the code declares it, and
leaves this page. The rules the figures come from are in [Hardware](hardware.md) and [Eras](eras.md): the Exa's parts
follow the real roadmaps where they exist (real codenames, leaked figures as estimates) and are extrapolated past them
at each category's real rate; every number is a first estimate, to be tuned in play.

## The Exa

The Exa's parts are in the code and in the [Catalogue](catalogue.md), but for the two CXL memory expanders below;
how their figures were reached stays here.

### How the curves bend past the roadmaps

| Category | Real rate (last decade) | Used here | Why it bends |
| --- | --- | --- | --- |
| Desktop cores | 10%/yr (24 AMD, 52 Intel in 2027) | kept to 2037 | Cores reach 64 (AMD) and 112 (Intel) in 2037. |
| Desktop base clock | 5%/yr real | flat from 2029 | The all-core budget of a 150 W socket sets base clocks, not the boost; boost keeps rising to about 7 GHz and is not in the model. |
| Server cores | 1.35x/yr real (22 to 256) | tapers from 2028: 384, 512, 640, 768, 896 | Growth falls to ~1.12x/yr: socket power (600 to 1,100 W), memory channels (16 to 24) and the area of a chiplet package. |
| Consumer GPU power | 29%/yr real | 29% to 2031, then 15% | Board power caps at 700 W (one 12V-2x6 connector); after that gains come only from the node. |
| Datacenter dense FP16 | ~70%/yr real | x1.7 (2026), 1.5, 1.45, 1.4, 1.35, then 1.3, 1.25, 1.2 a year | Package power and HBM stacking height; the power taper ends near 6 kW a card (immersion-cooled). |
| HBM capacity per card | 30 to 40%/yr real | to 1 TB (2027) then ~1.3x/yr, 1.2x from 2032 | Stack height, not capacity per die. |
| PCIe | doubles every ~3 years | kept: server 6.0 (2026), 7.0 (2029), 8.0 (2032); desktop 5.0 (2027), 6.0 (2029), 7.0 (2033), 8.0 (2037) | Desktop lags servers by three to five years. |
| DRAM per pin | 16%/yr real | kept (DDR6 12.8 GT/s 2028, then +16%/yr) | Not in the formulas: only the generation's wait counts. |
| DIMM capacity | 256 GB (2025) | x1.2/yr: 512 GB (2031), 1 TB (2034), 2 TB (2037) | Older rate was faster; per-die density slows. |
| Enterprise SSD | 35%/yr real | kept to 2031, then ~20% | Layer count and yield. |
| HDD | 14%/yr real | kept | From the 100 TB of 2029. |
| NPU TOPS in a processor | 13 (2024) to 50 (2026) to 74 (2027) | doubles every 2 years to 2031, then 1.3x/yr | NPUs share die area with the GPU and run out of cheaper precision to drop to. |
| Logical qubits | IBM: 200 (2029), 2,000 (2033) | 1.78x/yr to 2033, 1.4x/yr after | Cryostat count and wiring. |

### The new designs' efficiencies

| Design | Efficiency | Step assumed | Why |
| --- | --- | --- | --- |
| Nova Lake (Coyote Cove) | 4300 | +10% over Arrow Lake 3.9 | Intel's step per generation; Panther Lake to Nova Lake is the same order. |
| Arctic Wolf (E) | 3200 | +10% over Skymont 2.9 |  |
| Razor Lake / Hammer Lake / Juniper / Spruce / Larch (P) | 4.6 / 4.9 / 5.2 / 5.45 / 5.7 | +7%, +6.5%, +6%, +5%, +4.5% | Per-generation IPC gains shrink; real gains were ~15% a generation in the 2010s and ~8% now. |
| Way 6 (Zen 6) | 4500 | +10% over Way 5 4.1 | AMD's claim for a Zen generation is 10 to 16%; we take 10. |
| Way 7 to Way 11 | 4.85 / 5.2 / 5.5 / 5.8 / 6.05 | +8%, +7%, +6%, +5%, +4% | Same taper. |
| Diamond Rapids | 4000 | +18% over Emerald Rapids 3.4 (two real generations in between, Granite Rapids not in the catalogue) | Server cores run ~5% under the same year's desktop ones, as Sapphire Rapids 3.4 against Alder Lake 3.6. |
| Coral Rapids to Onyx Rapids | 4.3 / 4.6 / 4.9 / 5.15 / 5.4 | +7%, +7%, +6.5%, +5%, +5% | Coral Rapids brings SMT back (rumour). |
| Darkmont (E server) | 3100 | +7% over Skymont 2.9 | Cedar, Maple, Aspen Forest 3.35 / 3.75 / 4.05. |
| NVIDIA designs, Rubin and after | 1.35 flat | same as Ampere through Blackwell | The mod's table kept 1.35 for four generations; the gain shows in cores, clock and matrix factor instead. |
| RDNA 5 to RDNA 10 | 2.2, 2.3, 2.4, 2.5, 2.6, 2.7 | +0.1 a generation | RDNA 3 2.0, RDNA 4 2.1. |
| Alchemist, Battlemage | 0.8, 1.2 | the real cards against the Vertex of their years | The A770 lands between the RTX 3060 and the RTX 2080 class with twice their shaders; the B580 a little over the RTX 4060. |
| Celestial, Druid, Enchanter, Familiar | 1.35, 1.45, 1.55, 1.65 | +0.1 a generation | The first two are the names Intel has given its next designs; the two after are ours. |
| CDNA 4 and after | 1.35 flat | Hopper-class | CDNA 3 backs out at about 1.33 from the A100/H100 factor 12. |

### Matrix factors for the AI's formula

| Chip | Factor | Justification |
| --- | --- | --- |
| Rubin, Rubin Ultra (GR100, GR300) | 28 | 4,000 TFLOPS dense FP16 over a power of 69,673 gives 27.6; 8,000 over the 4-die card gives the same. |
| Blackwell datacenter (GB100, GB110) | 23 | 2,250 TFLOPS over 46,034; the table's old row stops at Hopper (12). |
| CDNA 4, CDNA 5 (MI355X, MI455X) | 23, 30 | 2,500 and 5,030 TFLOPS over their powers; the tokens per TFLOPS land at 488 and 475. |
| Feynman and every later datacenter chip | computed per chip (see compute table) | Each factor is round(real or extrapolated dense FP16 TFLOPS x 480 / power). The ratio column shows the result; tokens per TFLOPS stays near 480 by construction (the Advanced's cards run 420 to 550). |
| Consumer Rubin (RTX 60) | 3 | Same as Blackwell consumer: NVIDIA's consumer FP16 tensor rate per shader has not moved since Ampere. |
| Consumer Feynman and after | 4 to 6, one step up every other generation | Real consumer tensor throughput grows faster than shaders (4090 330 to 5090 419 TFLOPS against shaders +33%). |
| Alchemist and Battlemage | 3 | The consumer class: an A770's 262 INT8 TOPS and a B580's 233 are an RTX 4060's 242. |
| Celestial to Familiar | 4, 5, 6, 7 | A step a generation, as RDNA's. |
| RDNA 5 and after | 4, then 5, 5, 6, 6, 7 | RDNA 5 is the UDNA merge with CDNA's matrix units; the factor starts above RDNA 3 and 4 (3). |
| NPUs (cards and in-processor) | none: 250 tokens per tick per INT8 TOPS | Approved rule. FP8 TFLOPS of a TPU or Trainium are taken as INT8 TOPS. |

### Memory

| Name | Stands for | Year | Generation | Buffer | Size | W |
| --- | --- | --- | --- | --- | --- | --- |
| Stratix Layer CXL DDR5-262144 (E3.S) | 256 GB CXL memory expander | 2027 | DDR5 | 65,536 items | 256 GB | 25 |
| Stratix Layer CXL DDR6-1048576 (E3.S) | 1 TB CXL expander | 2032 | DDR6 | 262,144 items | 1024 GB | 38 |

## Integra's cheapest and its Arcos

**The Celers** go to the end of the real line: the Celeron 1.3 on Socket 370, the 440 and the E3400 on LGA 775, the
G1101 on LGA 1156, the G1610 on LGA 1155, the G1820 on LGA 1150, the G3930 and the G4900 on LGA 1151, the G5905 on LGA
1200 and the G6900 on LGA 1700, the last (2022). Intel sells the same place in its line since as plain "Processor", so
the Processor 300 closes ours. Their recipes are ranked among the Celers of their socket alone, under an aluminium lid
instead of a copper one: the recipe of no other processor moves, and no chip a player stored changes what it makes.

**The Arcos** are Intel's Arc cards, by their real names:

| Line | Cards | Built with |
| --- | --- | --- |
| Desk | A310, A380, A580, A750, A770 (Alchemist, 2022-23); B570, B580 (Battlemage, 2024-25) | An aluminium heatsink and a fan |
| Workstation | Pro A40, Pro A60, Pro B50, Pro B60, Pro B70 | A copper heatsink |
| Edge | A580E, A750E | Twice the aluminium and no fan |
| Desk, Exa | C580, C770 (2028), D580, D770 (2030), E770 (2033), F770 (2036) | As the desk's |

Their figures are the makers' own (shaders, graphics clock, memory and board power); the Exa's go by the Exa's curves.
Each line is ranked by itself in the recipes, since each is built its own way.

## Sun Mesosystems and Prophet: SPARC

Their processors and boards are in the code and in the [Catalogue](catalogue.md), but for the Sun-4c's and the
SPARKstation 4 and 5's, soldered on their boards, below.

Solarix, Sun's system, one version an era:

| Era | Solarix version |
| --- | --- |
| Vintage | Solaris 2 (OpenWindows, then CDE) |
| Legacy | Solaris 8 and 9 (CDE) |
| Transition | Solaris 10 (ZFS, DTrace, Zones; GNOME 2) |
| Standard | Solaris 11 |
| Advanced | Solaris 11.4 (last; no new version) |

The SPARC designs' efficiencies:

| Design | Efficiency | Justification |
| --- | --- | --- |
| SPARC V8 (SPARKstation 1, 25 MHz) | 0.45 | Same as the 486: SPECint92 of a 25 MHz SS1+ was about that of a 486DX at 25 MHz. |
| microSPARK-II / SuperSPARK / SuperSPARK-II | 0.55 / 0.60 / 0.75 | Against the Pentium's 0.6 and the K6's 0.75 of the same years. |
| UltraSPARK I / II / IIi | 0.95 / 1.00 | Integer work per MHz close to the Pentium Pro and the Pentium II (P6, 1.0); the Ultra's strength was floating point and memory, which the model does not separate. |
| UltraSPARK III / IIIi | 1.25 | Above the K7 (1.1), below the K8 (1.3): SPECint2000 per MHz of a 1.2 GHz Cu was about 20% over an Athlon XP's. |
| Niagara (T1) | 1.00 | A core of four threads, in order, single issue: its value is threads. Placed with the Pentix 4's 0.7 plus the 4-thread gain. |
| Niagara 2 (T2) | 2.00 | Sun's claim of twice a T1's throughput on the same 8 cores; clock the same. |
| S3 (T4) / S3+ (T5) | 1.8 / 2.0 | First out-of-order core; per core about a Westmere (2.0) with 8 threads. |
| S4 (M7) / S5 (M8) | 2.4 / 2.6 | Against Haswell 2.7 and Skylake 2.9 of the same years; SPARC cores ran slower than x86 per thread. |

### Processors

| Name | Stands for | Year | Era | ISA | Socket | Cores | Threads | Clock MHz | SMT factor | Design (efficiency) | Process | Chip | TDP W (est.) | Capacity |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Sun SPARC 25 (Sun-4c) | LSI / Fujitsu SPARC V8, SPARKstation 1+ | 1989 | Vintage | V8 | Soldered (Sun-4c) | 1 | 1 | 25 | no | SPARC V8 0.45 | 1.0 um (approx.) | MB86900 family | ~5 | 1 |
| Sun microSPARK II 110 | microSPARK-II, SPARKstation 4 and 5 | 1994 | Vintage | V8 | Soldered | 1 | 1 | 110 | no | microSPARK-II 0.55 | 0.5 um | microSPARK-II | ~5 | 2 |

### Boards

| Board | Era | Socket | Processors | Memory | Memory slots | Expansion slots | Disks |
| --- | --- | --- | --- | --- | --- | --- | --- |
| Sun Sun-4c Board | vintage | soldered | 1 | SIMM | 8 | 3 SBUS | 2 |

### Machines

| Machine | Era | Class |
| --- | --- | --- |
| Sun SPARKstation 1 | Vintage | Workstation Computer |
| Sun SPARKstation 5 | Vintage | Workstation Computer |
| Sun SPARKstation 20 | Vintage | Workstation Computer |
| Sun Ultra 1 | Vintage | Workstation Computer |
| Sun Ultra 60 | Vintage | Workstation Computer |
| Sun Blade 1000 | Legacy | Workstation Computer |
| Sun Enterprise 450 | Vintage | Floor Server |
| Sun Fire V240 | Legacy | rack server |
| Sun Fire T2000 | Transition | rack server |
| Prophet SPARC T4-1 | Standard | rack server |
| Prophet SPARC M8-8 | Advanced | rack server |
| Sun Netra T1 | Vintage | WAN Gateway Computer |
| Sun Netra 240 | Legacy | WAN Gateway Computer |
| Sun Netra T2000 | Transition | WAN Gateway Computer |
| Prophet Netra SPARC T4-1 | Standard | WAN Gateway Computer |
| Prophet Netra SPARC S7-2 | Advanced | WAN Gateway Computer |
| Starflare Mainframe | Vintage | Mainframe (Sun's Starflare) |

## Pakard and the Integra Itanic

Their processors and boards are in the code and in the [Catalogue](catalogue.md).

PK-UX, Pakard's UNIX, one version an era, and the other systems an Itanic runs:

| Era | PK-UX version |
| --- | --- |
| Legacy | PK-UX 11i v1.5 (2001, the first on IA-64) and 11i v2 (2003); CDE |
| Transition | PK-UX 11i v3 (2007); CDE |
| Standard | PK-UX 11i v3 (its updates); CDE |
| Advanced | PK-UX 11i v3 (the last update, 2017; supported, no new version) |

| System | On IA-64 |
| --- | --- |
| Frames | Its Itanium editions: the 64-bit desktop of 2001-2003 and the servers of 2003 and 2008 (the 2008 one the last) |
| Linux | The distros that had an ia64 build: Debian Circle (to 2018), Red Cap (its 5th release, to 2014) |

The IA-64 designs' efficiencies, and how fast an x86 program runs on them:

| Design | Efficiency | Justification |
| --- | --- | --- |
| Merced (Itanic, 2001) | 0.9 | SPECint2000 of an Itanium at 800 MHz about that of a Pentium III at the same clock or a little under; its strength was floating point, which the formula does not count. |
| McKinley (Itanic 2, 2002) | 1.3 | About a K8 per GHz (SPECint2000 per GHz of an Itanium 2 1.0 GHz against an Athlon 64 FX). |
| Madison, Madison 9M (2003-2004) | 1.8 | Its 6 to 9 MB of cache: SPECint2000 per GHz well above the K8's. |
| Montecito, Montvale (2006-2007) | 2.1 | Two cores with two threads each; per GHz a little above Centro (1.6), under Nehalem (2.0) to Sandy Bridge (2.4). |
| Tukwila (2010) | 2.1 | Four cores, QPI and the memory on the die; per core as Montecito. |
| Poulson, Kittson (2012-2017) | 2.6 | Eight cores, twelve-wide dispatch: per GHz between Sandy Bridge (2.4) and Haswell (2.7). |

| Itanic | Share of its capacity | Why |
| --- | --- | --- |
| Merced, McKinley | 0.15 | x86 decoded in hardware: an Itanium ran 32-bit x86 programs about as a Pentium of 100 to 200 MHz did. |
| Madison on (IA-32 EL in software) | 0.5 | The software layer of 2004: x86 programs at about half the speed of an x86 processor of the same clock. |

### Machines

| Machine | Era | Class |
| --- | --- | --- |
| Pakard zx6000 | Legacy | Workstation Computer |
| Pakard Integrum rx4640 | Legacy | Floor Server |
| Pakard Integrum rx3600 | Transition | Floor Server |
| Pakard Integrum rx2600 | Legacy | rack server |
| Pakard Integrum rx2660 | Transition | rack server |
| Pakard Integrum rx2800 i2 | Transition | rack server |
| Pakard Integrum rx2800 i4 | Standard | rack server |
| Pakard Integrum rx2800 i6 | Advanced | rack server |
| Pakard Integrum cx2600 | Legacy | WAN Gateway Computer |
| Pakard Integrum cx2620 | Transition | WAN Gateway Computer |
| Pakard Integrum cx2800 i2 | Standard | WAN Gateway Computer |
| Pakard Integrum cx2800 i6 | Advanced | WAN Gateway Computer |
| Hyperdome Mainframe | Legacy | Mainframe (Pakard's Hyperdome) |
| Hyperdome 2 Mainframe | Transition | Mainframe (Pakard's Hyperdome) |

## The portables

The mobile processors and graphics of every era, soldered in their notebooks, and the notebooks themselves
([Computers](computers.md)). A notebook keeps its processor's base clock; graphics on the die take the cards' power
formula with an efficiency per design, calibrated on the Haswell's HD 4600.

### Mobile processors

| Year | Part (parody name) | Stands for | ISA | Cores | Base GHz | Designs | W | Capacity | Graphics | NPU TOPS | AI power |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| 1983 | Integra 8088 | Intel 8088, Compaq Portable | IA-16 | 1P | 0 GHz | I8088 | 2 | 1 | - | - | - |
| 1989 | Integra 286 Mobile 12 | Intel 80286 (Compaq LTE 286, 1989) | IA-16 | 1P | 0.01 GHz | I286 | 3 | 1 | - | - | - |
| 1992 | Integra 486SL 25 | Intel 486SL 25 MHz (first low-power 486, 1992) | x86 | 1P | 0.03 GHz | 486 | 4 | 1 | - | - | - |
| 1994 | Integra 486DX4 Mobile 100 | Intel 486DX4-100 3.3 V mobile (1994) | x86 | 1P | 0.1 GHz | 486 | 5 | 2 | - | - | - |
| 1996 | Integra Pentix Mobile 133 | Intel Mobile Pentium 133 (1996) | x86 | 1P | 0.13 GHz | P5 | 8 | 3 | - | - | - |
| 1997 | Integra Pentix MMX Mobile 233 | Intel Mobile Pentium MMX 233 "Tillamook" (1997) | x86 | 1P | 0.23 GHz | P5 | 17 | 6 | - | - | - |
| 1999 | Integra Pentix II Mobile 366 | Intel Mobile Pentium II 366 "Dixon" (1999) | x86 | 1P | 0.37 GHz | P6 | 14 | 15 | - | - | - |
| 1999 | Integra Pentix III Mobile 450 | Intel Mobile Pentium III 450 "Katmai" (1999) | x86 | 1P | 0.45 GHz | P6 | 16 | 18 | - | - | - |
| 1999 | Velocion K6-2 Mobile 366 | AMD K6-2 Mobile 366 (1999) | x86 | 1P | 0.37 GHz | K6 | 14 | 11 | - | - | - |
| 1991 | Motoroller 68000 (16 MHz) | Motorola 68000 in the PowerBook 100 (1991) | 68k | 1P | 0.02 GHz | M68000 | 2 | 1 | - | - | - |
| 1991 | Motoroller 68030 (25 MHz) | Motorola 68030 (PowerBook 140/170 class, 1991-92) | 68k | 1P | 0.03 GHz | M68030 | 3 | 1 | - | - | - |
| 1995 | PowerQ 603e 100 | PowerPC 603e 100 MHz (PowerBook 5300, 1995) | PowerPC | 1P | 0.1 GHz | PPC603 | 6 | 3 | - | - | - |
| 2001 | Integra Pentix III-M 866 | Intel Mobile Pentium III-M 866 "Tualatin" (2001) | x86 | 1P | 0.87 GHz | P6 | 22 | 35 | - | - | - |
| 2002 | Integra Pentix 4-M 2.0 | Intel Pentium 4-M 2.0 "Northwood" (2002) | x86 | 1P | 2 GHz | NETBURST | 35 | 56 | - | - | - |
| 2003 | Integra Pentix M 1.6 (Centrion) | Intel Pentium M 1.6 "Banias" (Centrino, 2003) | x86 | 1P | 1.6 GHz | PM_BANIAS | 24.5 | 80 | - | - | - |
| 2004 | Integra Pentix M 2.1 (Centrion) | Intel Pentium M 765 2.1 "Dothan" (2004) | x86 | 1P | 2.1 GHz | PM_DOTHAN | 27 | 113 | - | - | - |
| 2004 | Integra Celer M 1.4 | Intel Celeron M 340 1.5 "Banias-512" (2004) | x86 | 1P | 1.4 GHz | PM_BANIAS | 21 | 70 | - | - | - |
| 2003 | Velocion Sprint XP-M 2800+ | AMD Mobile Athlon XP-M 2800+ (2003) | x86 | 1P | 2 GHz | K7 | 45 | 88 | - | - | - |
| 2004 | Velocion Sprint 64 Mobile 3000+ | AMD Mobile Athlon 64 3000+ "Clawhammer" (2004) | x86-64 | 1P | 1.8 GHz | K8 | 62 | 94 | - | - | - |
| 1999 | PowerQ G3 Mobile 300 | PowerPC 750 300 MHz (iBook G3, 1999) | PowerPC | 1P | 0.3 GHz | PPC750 | 6 | 13 | - | - | - |
| 2000 | PowerQ G3 Mobile 400 | PowerPC 750 400 MHz (PowerBook G3 "Pismo", 2000) | PowerPC | 1P | 0.4 GHz | PPC750 | 8 | 18 | - | - | - |
| 2003 | PowerQ G4 Mobile 1.25 | PowerPC 7447A 1.25 GHz (PowerBook G4 15", 2003) | PowerPC | 1P | 1.25 GHz | PPC7450 | 17 | 60 | - | - | - |
| 2004 | PowerQ G4 Mobile 1.2 | PowerPC 7447A 1.2 GHz (iBook G4, 2004) | PowerPC | 1P | 1.2 GHz | PPC7450 | 15 | 58 | - | - | - |
| 2006 | Integra Centro Duo T2400 | Intel Core Duo T2400 1.83 "Yonah" (2006) | x86 | 2P | 1.83 GHz | YONAH | 31 | 205 | - | - | - |
| 2006 | Integra Centro 2 Duo T7200 | Intel Core 2 Duo T7200 2.0 "Merom" (2006) | x86-64 | 2P | 2 GHz | CENTRO | 34 | 256 | - | - | - |
| 2008 | Integra Centro 2 Duo L7700 | Intel Core 2 Duo L7700 1.8 "Merom" ULV (MacBook Air, 2008) | x86-64 | 2P | 1.8 GHz | CENTRO | 17 | 230 | - | - | - |
| 2008 | Integra Centro 2 Duo SL9400 | Intel Core 2 Duo SL9400 1.86 "Penryn" ULV (2008) | x86-64 | 2P | 1.86 GHz | CENTRO | 17 | 238 | - | - | - |
| 2008 | Integra Centro 2 Duo T9500 | Intel Core 2 Duo T9500 2.6 "Penryn" (2008) | x86-64 | 2P | 2.6 GHz | CENTRO | 35 | 333 | - | - | - |
| 2008 | Integra Centro 2 Extreme QX9300 | Intel Core 2 Extreme QX9300 2.53 "Penryn" quad (2008) | x86-64 | 4P | 2.53 GHz | CENTRO | 45 | 648 | - | - | - |
| 2009 | Integra Centro c7 720QM | Intel Core i7-720QM 1.6 "Clarksfield" (2009) | x86-64 | 4P (SMT) | 1.6 GHz | NEHALEM | 45 | 614 | - | - | - |
| 2010 | Integra Centro c7 620M | Intel Core i7-620M 2.66 "Arrandale" (2010) | x86-64 | 2P (SMT) | 2.66 GHz | WESTMERE | 35 | 511 | HD Graphics (Arrandale) | - | - |
| 2007 | Integra Celer M ULV 353 | Intel Celeron M 353 900 MHz ULV, run at 630 MHz (Eee PC 701, 2007) | x86 | 1P | 0.63 GHz | PM_DOTHAN | 5.5 | 34 | - | - | - |
| 2008 | Integra Mote N270 | Intel Atom N270 1.6 "Diamondville" (2008) | x86 | 1P (SMT) | 1.6 GHz | BONNELL | 2.5 | 46 | GMA 950 | - | - |
| 2006 | Velocion Torion 64 X2 TL-50 | AMD Turion 64 X2 TL-50 1.6 "Taylor" (2006) | x86-64 | 2P | 1.6 GHz | K8 | 31 | 166 | - | - | - |
| 2008 | Velocion Torion X2 Ultra ZM-86 | AMD Turion X2 Ultra ZM-86 2.4 "Lion" (2008) | x86-64 | 2P | 2.4 GHz | K8 | 35 | 250 | - | - | - |
| 2010 | Velocion Ascent II N930 | AMD Phenom II N930 2.0 quad (2010) | x86-64 | 4P | 2 GHz | K10 | 35 | 480 | - | - | - |
| 2011 | Integra Centro i7-2677M | Intel Core i7-2677M 1.8 "Sandy Bridge" ULV (Ultrabook, 2011) | x86-64 | 2P (SMT) | 1.8 GHz | SANDY | 17 | 415 | HD Graphics 3000 | - | - |
| 2011 | Integra Centro c7 2630QM | Intel Core i7-2630QM 2.0 "Sandy Bridge" (2011) | x86-64 | 4P (SMT) | 2 GHz | SANDY | 45 | 922 | HD Graphics 3000 | - | - |
| 2012 | Integra Centro c5 3317U | Intel Core i5-3317U 1.7 "Ivy Bridge" (2012) | x86-64 | 2P (SMT) | 1.7 GHz | IVY | 17 | 392 | HD Graphics 4000 | - | - |
| 2012 | Integra Centro c7 3720QM | Intel Core i7-3720QM 2.6 "Ivy Bridge" (2012) | x86-64 | 4P (SMT) | 2.6 GHz | IVY | 45 | 1,198 | HD Graphics 4000 | - | - |
| 2014 | Integra Centro c5 4300U | Intel Core i5-4300U 1.9 "Haswell" ULT (2014) | x86-64 | 2P (SMT) | 1.9 GHz | HASWELL | 15 | 492 | HD Graphics 4400 | - | - |
| 2014 | Integra Centro c7 4710HQ | Intel Core i7-4710HQ 2.5 "Haswell" (2014) | x86-64 | 4P (SMT) | 2.5 GHz | HASWELL | 47 | 1,296 | HD Graphics 4600 | - | - |
| 2015 | Integra Centro c5 5200U | Intel Core i5-5200U 2.2 "Broadwell" (2015) | x86-64 | 2P (SMT) | 2.2 GHz | BROADWELL | 15 | 591 | HD Graphics 5500 | - | - |
| 2015 | Integra Centro M 5Y31 | Intel Core M-5Y31 0.9 "Broadwell-Y" (fanless 12-inch notebooks, 2015) | x86-64 | 2P (SMT) | 0.9 GHz | BROADWELL | 4.5 | 242 | HD Graphics 5300 | - | - |
| 2015 | Integra Centro c7 6600U | Intel Core i7-6600U 2.6 "Skylake" (2015) | x86-64 | 2P (SMT) | 2.6 GHz | SKYLAKE | 15 | 724 | HD Graphics 520 | - | - |
| 2015 | Integra Centro c7 6700HQ | Intel Core i7-6700HQ 2.6 "Skylake" (2015) | x86-64 | 4P (SMT) | 2.6 GHz | SKYLAKE | 45 | 1,448 | HD Graphics 530 | - | - |
| 2015 | Integra Mote x7-Z8700 | Intel Atom x7-Z8700 1.6 "Cherry Trail" (2015) | x86-64 | 4P | 1.6 GHz | AIRMONT | 2 | 282 | Gen8 (16 EU) | - | - |
| 2011 | Integra Mote N570 | Intel Atom N570 1.66 "Pineview" (2011) | x86-64 | 2P (SMT) | 1.66 GHz | BONNELL | 8.5 | 96 | GMA 3150 | - | - |
| 2011 | Integra Celer 847 | Intel Celeron 847 1.1 "Sandy Bridge" (2011) | x86-64 | 2P | 1.1 GHz | SANDY | 17 | 211 | HD Graphics (Sandy Bridge) | - | - |
| 2012 | Integra Centro c5 3427U | Intel Core i5-3427U 1.8 "Ivy Bridge" (2012) | x86-64 | 2P (SMT) | 1.8 GHz | IVY | 17 | 415 | HD Graphics 4000 | - | - |
| 2013 | Integra Celer 2955U | Intel Celeron 2955U 1.4 "Haswell" ULT (2013) | x86-64 | 2P | 1.4 GHz | HASWELL | 15 | 302 | HD Graphics (Haswell) | - | - |
| 2016 | Integra Celer N3060 | Intel Celeron N3060 1.6 "Braswell" (2016) | x86-64 | 2P | 1.6 GHz | AIRMONT | 6 | 141 | HD Graphics 400 | - | - |
| 2011 | Velocion Fuse E-350 | AMD E-350 1.6 "Zacate" (2011) | x86-64 | 2P | 1.6 GHz | BOBCAT | 18 | 115 | Radeon HD 6310 | - | - |
| 2011 | Velocion Fuse A8-3500M | AMD A8-3500M 1.5 "Llano" (2011) | x86-64 | 4P | 1.5 GHz | K10 | 35 | 360 | Radeon HD 6620G | - | - |
| 2012 | Velocion Fuse A10-4600M | AMD A10-4600M 2.3 "Trinity" (2012) | x86-64 | 4P | 2.3 GHz | PILEDRIVER | 35 | 497 | Radeon HD 7660G | - | - |
| 2014 | Velocion Fuse FX-7600P | AMD FX-7600P 2.7 "Kaveri" (2014) | x86-64 | 4P | 2.7 GHz | STEAMROLLER | 35 | 648 | Radeon R7 | - | - |
| 2015 | Velocion Fuse FX-8800P | AMD FX-8800P 2.1 "Carrizo" (2015) | x86-64 | 4P | 2.1 GHz | EXCAVATOR | 35 | 571 | Radeon R7 | - | - |
| 2013 | Velocion Fuse A4-5000 | AMD A4-5000 1.5 "Kabini" (2013) | x86-64 | 4P | 1.5 GHz | JAGUAR | 15 | 312 | Radeon HD 8330 | - | - |
| 2017 | Integra Centro c7 7700HQ | Intel Core i7-7700HQ 2.8 "Kaby Lake" (2017) | x86-64 | 4P (SMT) | 2.8 GHz | SKYLAKE | 45 | 1,559 | HD Graphics 630 | - | - |
| 2017 | Integra Centro c7 8550U | Intel Core i7-8550U 1.8 "Kaby Lake Refresh" (2017) | x86-64 | 4P (SMT) | 1.8 GHz | SKYLAKE | 15 | 1,002 | UHD Graphics 620 | - | - |
| 2018 | Integra Centro c7 8750H | Intel Core i7-8750H 2.2 "Coffee Lake" (2018) | x86-64 | 6P (SMT) | 2.2 GHz | SKYLAKE | 45 | 1,837 | UHD Graphics 630 | - | - |
| 2019 | Integra Centro c7 1065G7 | Intel Core i7-1065G7 1.3 "Ice Lake" (2019) | x86-64 | 4P (SMT) | 1.3 GHz | ICE_LAKE | 15 | 774 | Iris Plus G7 | - | - |
| 2020 | Integra Centro c7 1165G7 | Intel Core i7-1165G7 2.8 "Tiger Lake" (2020) | x86-64 | 4P (SMT) | 2.8 GHz | TIGER_LAKE | 28 | 1,720 | Iris Xe 96 EU | - | - |
| 2020 | Integra Centro c7 1185G7 | Intel Core i7-1185G7 3.0 "Tiger Lake" (2020) | x86-64 | 4P (SMT) | 3 GHz | TIGER_LAKE | 28 | 1,843 | Iris Xe 96 EU | - | - |
| 2022 | Integra Centro c7 12700H | Intel Core i7-12700H "Alder Lake-P" (2022) | x86-64 | 6P + 8E (SMT) | 2.3 ; E 1.7 GHz | ALDER ; E GRACEMONT | 45 | 3,636 | Iris Xe 96 EU | - | - |
| 2023 | Integra Centro c9 13900HX | Intel Core i9-13900HX "Raptor Lake-HX" (2023) | x86-64 | 8P + 16E (SMT) | 2.2 ; E 1.6 GHz | RAPTOR ; E GRACEMONT | 55 | 5,396 | UHD Graphics (32 EU) | - | - |
| 2023 | Integra Centro Ultra c7 155H | Intel Core Ultra 7 155H "Meteor Lake" (2023) | x86-64 | 6P + 8E (SMT) | 1.4 ; E 0.9 GHz | REDWOOD ; E CRESTMONT | 28 | 2,241 | Arco 8 Xe | 11 | 2,750 |
| 2024 | Integra Centro Ultra c7 258V | Intel Core Ultra 7 258V "Lunar Lake" (2024) | x86-64 | 4P + 4E | 2.2 ; E 2.2 GHz | ARROW ; E SKYMONT | 17 | 2,394 | Arco 140V (8 Xe2) | 48 | 12,000 |
| 2025 | Integra Centro Ultra c9 285H | Intel Core Ultra 9 285H "Arrow Lake-H" (2025) | x86-64 | 6P + 8E | 2.9 ; E 2.3 GHz | ARROW ; E SKYMONT | 45 | 4,849 | Arco 140T (8 Xe) | 13 | 3,250 |
| 2025 | Integra Centro Ultra c9 275HX | Intel Core Ultra 9 275HX "Arrow Lake-HX" (2025) | x86-64 | 8P + 16E | 2.7 ; E 1.9 GHz | ARROW ; E SKYMONT | 55 | 6,896 | Graphics (4 Xe) | 13 | 3,250 |
| 2026 | Integra Centro Ultra X9 388H | Intel Core Ultra X9 388H "Panther Lake" (CES 2026) | x86-64 | 4P + 8E | 2.5 ; E 2 GHz | COUGAR ; E DARKMONT | 25 | 3,624 | Arco B390 (12 Xe3) | 50 | 12,500 |
| 2017 | Integra Centro c5 7Y57 | Intel Core i5-7Y57 1.2 "Kaby Lake-Y" (fanless notebooks, 2017) | x86-64 | 2P (SMT) | 1.2 GHz | KABY_LAKE | 4.5 | 334 | HD Graphics 615 | - | - |
| 2019 | Integra Celer 5205U | Intel Celeron 5205U 1.9 "Comet Lake" (2019) | x86-64 | 2P | 1.9 GHz | COMET_LAKE | 15 | 441 | UHD Graphics (12 EU) | - | - |
| 2017 | Velocion Awayken 7 2700U | AMD Ryzen 7 2700U 2.2 "Raven Ridge" (2017) | x86-64 | 4P (SMT) | 2.2 GHz | WAY1 | 15 | 1,140 | Radeon Vega 10 | - | - |
| 2020 | Velocion Awayken 7 4800H | AMD Ryzen 7 4800H 2.9 "Renoir" (2020) | x86-64 | 8P (SMT) | 2.9 GHz | WAY2 | 45 | 3,452 | Radeon Vega 7 | - | - |
| 2021 | Velocion Awayken 9 5900HX | AMD Ryzen 9 5900HX 3.3 "Cezanne" (2021) | x86-64 | 8P (SMT) | 3.3 GHz | WAY3 | 45 | 4,435 | Radeon Vega 8 | - | - |
| 2022 | Velocion Awayken 9 6900HS | AMD Ryzen 9 6900HS 3.3 "Rembrandt" (2022) | x86-64 | 8P (SMT) | 3.3 GHz | WAY3 | 35 | 4,435 | Radeon 680M | - | - |
| 2023 | Velocion Awayken 7 7840HS | AMD Ryzen 7 7840HS 3.8 "Phoenix" (2023) | x86-64 | 8P (SMT) | 3.8 GHz | WAY4 | 35 | 5,545 | Radeon 780M | 10 | 2,500 |
| 2023 | Velocion Awayken 9 7945HX | AMD Ryzen 9 7945HX 2.5 "Dragon Range" (2023) | x86-64 | 16P (SMT) | 2.5 GHz | WAY4 | 55 | 7,296 | Radeon (2 CU) | - | - |
| 2024 | Velocion Awayken AI 9 HX 370 | AMD Ryzen AI 9 HX 370 "Strix Point" (2024) | x86-64 | 4P + 8E (SMT) | 2 ; E 2 GHz | WAY5 ; E WAY5 | 28 | 4,198 | Radeon 890M | 50 | 12,500 |
| 2024 | Velocion Awayken AI 9 HX 375 | AMD Ryzen AI 9 HX 375 "Strix Point" (2024) | x86-64 | 4P + 8E (SMT) | 2 ; E 2 GHz | WAY5 ; E WAY5 | 28 | 4,198 | Radeon 890M | 55 | 13,750 |
| 2025 | Velocion Awayken AI Max+ 395 | AMD Ryzen AI Max+ 395 "Strix Halo" (2025) | x86-64 | 16P (SMT) | 3 GHz | WAY5 | 55 | 9,446 | Radeon 8060S (40 CU) | 50 | 12,500 |
| 2020 | Quince Q1 | Apple M1 (2020) | ARMv8 | 4P + 4E | 3.2 ; E 2.06 GHz | FIRESTORM ; E ICESTORM | 20 | 2,657 | Quince Q1 GPU (8 cores) | 11 | 2,750 |
| 2021 | Quince Q1 Pro | Apple M1 Pro (2021) | ARMv8 | 8P + 2E | 3.2 ; E 2.06 GHz | FIRESTORM ; E ICESTORM | 30 | 4,324 | Q1 Pro GPU (16 cores) | 11 | 2,750 |
| 2021 | Quince Q1 Max | Apple M1 Max (2021) | ARMv8 | 8P + 2E | 3.2 ; E 2.06 GHz | FIRESTORM ; E ICESTORM | 40 | 4,324 | Q1 Max GPU (32 cores) | 11 | 2,750 |
| 2022 | Quince Q2 | Apple M2 (2022) | ARMv8 | 4P + 4E | 3.49 ; E 2.42 GHz | AVALANCHE ; E BLIZZARD | 22 | 3,085 | Quince Q2 GPU (10 cores) | 15.8 | 3,950 |
| 2023 | Quince Q3 | Apple M3 (2023) | ARMv8 | 4P + 4E | 4.05 ; E 2.75 GHz | EVEREST ; E SAWTOOTH | 22 | 3,745 | Quince Q3 GPU (10 cores) | 18 | 4,500 |
| 2023 | Quince Q3 Max | Apple M3 Max (2023) | ARMv8 | 12P + 4E | 4.05 ; E 2.75 GHz | EVEREST ; E SAWTOOTH | 45 | 9,124 | Q3 Max GPU (40 cores) | 18 | 4,500 |
| 2024 | Quince Q4 | Apple M4 (2024) | ARMv9 | 4P + 6E | 4.41 ; E 2.9 GHz | Q4P ; E Q4E | 22 | 4,774 | Q4 GPU (10 cores) | 38 | 9,500 |
| 2025 | Quince Q5 | Apple M5 (Oct 2025) | ARMv9 | 4P + 6E | 4.4 ; E 2.9 GHz | Q5P ; E Q5E | 22 | 4,942 | Q5 GPU (10 cores) | 38 | 9,500 |
| 2026 | Quince Q5 Max | Apple M5 Max (2026) | ARMv9 | 6P + 12E | 4.4 ; E 3.3 GHz | Q5P ; E Q5E | 50 | 8,818 | Q5 Max GPU (40 cores) | 38 | 9,500 |
| 2024 | Snapdrake X Plus | Qualcomm Snapdragon X Plus X1P-64-100 (2024) | ARMv8 | 8P | 3.4 GHz | ORYON1 | 23 | 4,134 | Adreno X1-45 | 45 | 11,250 |
| 2024 | Snapdrake X Elite | Qualcomm Snapdragon X Elite X1E-80-100 (2024) | ARMv8 | 12P | 3.4 GHz | ORYON1 | 23 | 6,202 | Adreno X1-85 | 45 | 11,250 |
| 2025 | Snapdrake X2 Elite Extreme | Qualcomm Snapdragon X2 Elite Extreme (late 2025) | ARMv9 | 12P + 6E | 4.4 ; E 3.6 GHz | ORYON2P ; E ORYON2E | 40 | 11,722 | Adreno X2-90 | 80 | 20,000 |
| 2019 | Snapdrake 8cx (SQ1) | Qualcomm Snapdragon 8cx / Microsoft SQ1 (2019) | ARMv8 | 4P + 4E | 3 ; E 1.8 GHz | A76 ; E A55 | 7 | 1,814 | Adreno 685 | - | - |
| 2026 | Envya N1X | NVIDIA N1X (Windows on ARM notebook chip, 2026?) | ARMv9 | 10P + 10E | 3.9 ; E 2.8 GHz | X925 ; E A725 | 45 | 9,600 | Blackwell, 6144 shaders | - | - |
| 2027 | Integra Centro Ultra 400H (Nova Lake) | Intel Nova Lake mobile (2027) | x86-64 | 8P + 16E | 2.4 ; E 1.8 GHz | COYOTE ; E ARCTIC | 45 | 7,104 | Xe3P class (E) | 80 | 20,000 |
| 2029 | Integra Centro Ultra 500H (Razar Lake) | Intel Razar Lake (leak name) | x86-64 | 8P + 20E | 2.6 ; E 2 GHz | INT29 ; E INT29E | 45 | 9,427 | E | 170 | 42,500 |
| 2031 | Integra Centro Ultra 600H (Hammer Lake) | Intel Hammer Lake (leak name) | x86-64 | 10P + 24E | 2.8 ; E 2.1 GHz | INT31 ; E INT31E | 45 | 12,947 | E | 290 | 72,500 |
| 2033 | Integra Centro Ultra 700H (Summit Lake) | invented in the Intel -Lake pattern | x86-64 | 12P + 28E | 2.9 ; E 2.3 GHz | INT33 ; E INT33E | 45 | 17,285 | E | 480 | 120,000 |
| 2035 | Integra Centro Ultra 800H (Harbor Lake) | invented in the Intel -Lake pattern | x86-64 | 12P + 32E | 3.1 ; E 2.4 GHz | INT35 ; E INT35E | 45 | 20,779 | E | 820 | 205,000 |
| 2037 | Integra Centro Ultra 900H (Delta Lake) | invented in the Intel -Lake pattern | x86-64 | 14P + 36E | 3.2 ; E 2.6 GHz | INT37 ; E INT37E | 45 | 26,493 | E | 1380 | 345,000 |
| 2029 | Integra Centro Ultra 500U (Razar Lake) | the 500H's design at a thin notebook's 15 W | x86-64 | 4P + 8E | 2.2 ; E 1.7 GHz | INT29 ; E INT29E | 15 | 3,523 | Arco C390 (12 Xe) | 170 | 42,500 |
| 2033 | Integra Centro 700U (Juniper Lake) | the desk's Juniper Lake cut down for cheap notebooks | x86-64 | 2P + 8E | 2.4 ; E 1.9 GHz | JUNIPER_LAKE ; E JUNIPER_LAKE_E | 15 | 3,339 | Arco E340 (8 Xe) | 480 | 120,000 |
| 2027 | Velocion Awayken AI 500 (Medusa Point) | AMD Zen 6 "Medusa Point" (CES 2027, leaks) | x86-64 | 4P + 6E (SMT) | 2.4 ; E 2.4 GHz | WAY6 ; E WAY6 | 28 | 4,458 | RDNA 3.5+ class (E) | 100 | 25,000 |
| 2028 | Velocion Awayken AI Max 500 (Medusa Halo) | AMD "Medusa Halo" (leak name, 2027-28) | x86-64 | 24P (SMT) | 3 GHz | WAY6 | 60 | 14,861 | RDNA 5 class (E) | 100 | 25,000 |
| 2029 | Velocion Awayken AI 700 (Chimera Point) | invented AMD mobile name (mythical-creature pattern) | x86-64 | 6P + 8E (SMT) | 2.6 ; E 2.6 GHz | WAY7 ; E WAY7 | 28 | 7,114 | E | 170 | 42,500 |
| 2031 | Velocion Awayken AI 800 (Hydra Point) | invented | x86-64 | 8P + 8E (SMT) | 2.7 ; E 2.7 GHz | WAY8 ; E WAY8 | 28 | 8,934 | E | 290 | 72,500 |
| 2033 | Velocion Awayken AI 900 (Sphinx Point) | invented | x86-64 | 8P + 10E (SMT) | 2.9 ; E 2.9 GHz | WAY9 ; E WAY9 | 28 | 11,254 | E | 480 | 120,000 |
| 2035 | Velocion Awayken AI 1000 (Griffin Point) | invented | x86-64 | 10P + 10E (SMT) | 3 ; E 3 GHz | WAY10 ; E WAY10 | 28 | 13,728 | E | 820 | 205,000 |
| 2037 | Velocion Awayken AI 1100 (Minotaur Point) | invented | x86-64 | 10P + 12E (SMT) | 3.2 ; E 3.2 GHz | WAY11 ; E WAY11 | 28 | 16,742 | E | 1380 | 345,000 |
| 2027 | Quince Q6 | Apple M6 (2027, leaks of a 2 nm OLED touch MacBook Pro) | ARMv9 | 4P + 6E | 4.5 ; E 3 GHz | QX6 ; E QXE6 | 22 | 5,256 | E | 100 | 25,000 |
| 2029 | Quince Q8 | Apple M8 class (extrapolated) | ARMv9 | 4P + 8E | 4.7 ; E 3.2 GHz | QX8 ; E QXE8 | 22 | 6,654 | E | 170 | 42,500 |
| 2031 | Quince Q10 | extrapolated | ARMv9 | 6P + 8E | 4.9 ; E 3.4 GHz | QX10 ; E QXE10 | 22 | 9,488 | E | 290 | 72,500 |
| 2033 | Quince Q12 | extrapolated | ARMv9 | 6P + 10E | 5.1 ; E 3.6 GHz | QX12 ; E QXE12 | 22 | 11,484 | E | 480 | 120,000 |
| 2035 | Quince Q14 | extrapolated | ARMv9 | 8P + 10E | 5.3 ; E 3.8 GHz | QX14 ; E QXE14 | 22 | 15,157 | E | 820 | 205,000 |
| 2037 | Quince Q16 | extrapolated | ARMv9 | 8P + 12E | 5.5 ; E 4 GHz | QX16 ; E QXE16 | 22 | 17,840 | E | 1380 | 345,000 |
| 2028 | Snapdrake X3 Elite | Qualcomm X3 (not announced; extrapolated) | ARMv9 | 12P + 6E | 4.6 ; E 3.8 GHz | OR3 ; E OR3E | 40 | 13,128 | E | 130 | 32,500 |
| 2030 | Snapdrake X5 Elite | extrapolated | ARMv9 | 14P + 8E | 4.8 ; E 4 GHz | OR4 ; E OR4E | 40 | 17,638 | E | 220 | 55,000 |
| 2032 | Snapdrake X7 Elite | extrapolated | ARMv9 | 16P + 8E | 5 ; E 4.2 GHz | OR5 ; E OR5E | 40 | 21,562 | E | 370 | 92,500 |
| 2034 | Snapdrake X9 Elite | extrapolated | ARMv9 | 16P + 12E | 5.2 ; E 4.4 GHz | OR6 ; E OR6E | 40 | 26,630 | E | 630 | 157,500 |
| 2036 | Snapdrake X11 Elite | extrapolated | ARMv9 | 18P + 12E | 5.4 ; E 4.6 GHz | OR7 ; E OR7E | 40 | 31,656 | E | 1050 | 262,500 |

### Mobile graphics

| Year | Part (parody name) | Stands for | Kind | Units | MHz | Eff. | Memory | W | Power | AI power |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| 1989 | VGA-256 LCD controller | VGA controller on the notebook board (Compaq LTE class, 1989-92) | integrated | set by rate | 25 | 10 | shared | 1 | 1 | 0 |
| 1998 | Atrion Rave LT Pro | ATI 3D Rage LT Pro (1998) | discrete | set by rate | 75 | 40 | 8 MB | 3 | 3 | 0 |
| 1999 | Atrion Rave Mobility-M | ATI Rage Mobility-M (1999) | discrete | set by rate | 83 | 40 | 8 MB | 3 | 3 | 0 |
| 2000 | Envya Vertex Go 2 Go | NVIDIA GeForce2 Go "NV11M" (2000) | discrete | 2 cores | 143 | 25 | 32 MB | 6 | 7 | 0 |
| 2001 | Atrion Nomad 7500 | ATI Mobility Radeon 7500 (2001) | discrete | 2 cores | 230 | 50 | 32 MB | 10 | 23 | 0 |
| 2002 | Envya Vertex Go 4 440 Go | NVIDIA GeForce4 440 Go "NV17M" (2002) | discrete | 2 cores | 220 | 30 | 64 MB | 12 | 13 | 0 |
| 2002 | Envya Vertex Go 4 4200 Go | NVIDIA GeForce4 4200 Go "NV28M" (2002) | discrete | 4 cores | 200 | 30 | 64 MB | 15 | 24 | 0 |
| 2003 | Atrion Nomad 9600 | ATI Mobility Radeon 9600 "M10" (2003) | discrete | 4 cores | 350 | 25 | 128 MB | 12 | 35 | 0 |
| 2003 | Envya Vertex Go FX 5200 Go | NVIDIA GeForce FX Go5200 (2003) | discrete | 4 cores | 300 | 13 | 64 MB | 10 | 16 | 0 |
| 2004 | Integra GMA 900 | Intel GMA 900 (915GM, 2004) | integrated | 4 pipelines | 333 | 10 | shared | 4 | 13 | x1 = 13 |
| 2004 | Envya Vertex Go 6800 | NVIDIA GeForce Go 6800 "NV41M" (2004) | discrete | 12 cores | 300 | 23.5 | 256 MB | 35 | 85 | 0 |
| 2004 | Atrion Nomad X600 | ATI Mobility Radeon X600 (2004) | discrete | 4 cores | 400 | 25 | 128 MB | 15 | 40 | 0 |
| 2004 | Atrion Nomad X800 | ATI Mobility Radeon X800 XT (2004) | discrete | 12 cores | 400 | 19 | 256 MB | 35 | 91 | 0 |
| 2005 | Integra GMA 950 | Intel GMA 950 (945GM, 2005) | integrated | 4 pipelines | 400 | 10 | shared | 4 | 16 | x1 = 16 |
| 2009 | Integra GMA 3150 | Intel GMA 3150 (Atom N4xx, 2009) | integrated | 2 pipelines | 400 | 10 | shared | 2 | 8 | x1 = 8 |
| 2006 | Atrion Nomad X1400 | ATI Mobility Radeon X1400 (2006) | discrete | 4 cores | 445 | 22 | 128 MB | 12 | 39 | 0 |
| 2006 | Atrion Nomad X1600 | ATI Mobility Radeon X1600 (2006) | discrete | 12 cores | 470 | 22 | 256 MB | 25 | 124 | 0 |
| 2006 | Envya Vertex Go 7600 | NVIDIA GeForce Go 7600 (2006) | discrete | 12 cores | 450 | 23.5 | 256 MB | 25 | 127 | 0 |
| 2006 | Envya Vertex Go 7900 GTX | NVIDIA GeForce Go 7900 GTX (2006) | discrete | 24 cores | 500 | 23.5 | 512 MB | 45 | 282 | 0 |
| 2007 | Integra GMA X3100 | Intel GMA X3100 (GM965, 2007) | integrated | 8 execution units | 500 | 3.8 | shared | 5 | 15 | x1 = 15 |
| 2007 | Envya Vertex M 8600M GT | NVIDIA GeForce 8600M GT "G84M" (2007) | discrete | 32 cores | 950 | 2.4 | 512 MB | 20 | 73 | x1 = 73 |
| 2007 | Envya Vertex M 8800M GTX | NVIDIA GeForce 8800M GTX "G92M" (2007) | discrete | 96 cores | 1250 | 2.4 | 512 MB | 35 | 288 | x1 = 288 |
| 2008 | Atrion Nomad HD 3470 | ATI Mobility Radeon HD 3470 (2008) | discrete | 40 cores | 680 | 6.5 | 256 MB | 13 | 35 | x1 = 35 |
| 2008 | Envya Vertex M 9600M GT | NVIDIA GeForce 9600M GT "G96M" (2008) | discrete | 32 cores | 1250 | 2.4 | 512 MB | 23 | 96 | x1 = 96 |
| 2008 | Integra GMA 4500MHD | Intel GMA 4500MHD (GM45, 2008) | integrated | 10 execution units | 533 | 3.8 | shared | 6 | 20 | x1 = 20 |
| 2008 | Atrion Nomad HD 4850 | ATI Mobility Radeon HD 4850 "M98" (2008) | discrete | 800 cores | 500 | 6.5 | 1,024 MB | 35 | 520 | x1 = 520 |
| 2009 | Envya Vertex M GTX 280M | NVIDIA GeForce GTX 280M "GT200M" (2009) | discrete | 128 cores | 1463 | 2.4 | 1,024 MB | 75 | 449 | x1 = 449 |
| 2010 | Integra HD Graphics (Arrandale) | Intel HD Graphics, Arrandale (2010) | integrated | 12 execution units | 766 | 4.5 | shared | 8 | 41 | x1 = 41 |
| 2010 | Atrion Nomad HD 5870 | ATI Mobility Radeon HD 5870 (2010) | discrete | 800 cores | 700 | 5 | 1,024 MB | 50 | 560 | x1 = 560 |
| 2010 | Envya Vertex M GTX 480M | NVIDIA GeForce GTX 480M "GF100M" (2010) | discrete | 352 cores | 850 | 1.8 | 2,048 MB | 100 | 539 | x1 = 539 |
| 2011 | Integra HD Graphics 3000 | Intel HD Graphics 3000, Sandy Bridge (2011) | integrated | 12 execution units | 1100 | 6.4 | shared | 12 | 84 | x1 = 84 |
| 2011 | Velocion Radiance HD 6310 | AMD Radeon HD 6310 in Zacate (2011) | integrated | 80 cores | 492 | 5 | shared | 6 | 39 | x1 = 39 |
| 2011 | Velocion Radiance HD 6620G | AMD Radeon HD 6620G in Llano (2011) | integrated | 400 cores | 444 | 5 | shared | 17 | 178 | x1 = 178 |
| 2011 | Envya Vertex M GTX 580M | NVIDIA GeForce GTX 580M "GF114M" (2011) | discrete | 384 cores | 1240 | 1.8 | 2,048 MB | 100 | 857 | x1 = 857 |
| 2011 | Velocion Radiance Nomad HD 6970M | AMD Radeon HD 6970M (2011) | discrete | 960 cores | 680 | 5 | 2,048 MB | 75 | 653 | x1 = 653 |
| 2012 | Integra HD Graphics 4000 | Intel HD Graphics 4000, Ivy Bridge (2012) | integrated | 16 execution units | 1250 | 9.9 | shared | 15 | 198 | x1 = 198 |
| 2012 | Velocion Radiance HD 7660G | AMD Radeon HD 7660G in Trinity (2012) | integrated | 384 cores | 497 | 5 | shared | 17 | 189 | x1 = 189 |
| 2012 | Envya Vertex M GT 650M | NVIDIA GeForce GT 650M "GK107M" (2012) | discrete | 384 cores | 900 | 1 | 1,024 MB | 45 | 346 | x1 = 346 |
| 2012 | Envya Vertex M GTX 680M | NVIDIA GeForce GTX 680M "GK104M" (2012) | discrete | 1,344 cores | 720 | 1 | 4,096 MB | 100 | 968 | x1 = 968 |
| 2012 | Velocion Radiance Nomad HD 7970M | AMD Radeon HD 7970M (2012) | discrete | 1,280 cores | 850 | 1 | 2,048 MB | 100 | 1,088 | x1 = 1,088 |
| 2013 | Velocion Radiance HD 8330 | AMD Radeon HD 8330 in Kabini (2013) | integrated | 128 cores | 497 | 1 | shared | 5 | 64 | x1 = 64 |
| 2013 | Envya Vertex M GTX 780M | NVIDIA GeForce GTX 780M "GK104M" (2013) | discrete | 1,536 cores | 823 | 1 | 4,096 MB | 122 | 1,264 | x1 = 1,264 |
| 2013 | Integra HD Graphics 4400 | Intel HD Graphics 4400, Haswell ULT (2013) | integrated | 20 execution units | 1100 | 12.6 | shared | 15 | 277 | x1 = 277 |
| 2013 | Integra HD Graphics 4600 | Intel HD Graphics 4600, Haswell (2013) | integrated | 20 execution units | 1150 | 12.6 | shared | 15 | 290 | x1 = 290 |
| 2014 | Velocion Radiance R7 (Kaveri) | AMD Radeon R7 in Kaveri mobile (2014) | integrated | 512 cores | 686 | 1 | shared | 20 | 351 | x1 = 351 |
| 2014 | Envya Vertex M GTX 880M | NVIDIA GeForce GTX 880M (2014) | discrete | 1,536 cores | 954 | 1 | 8,192 MB | 122 | 1,465 | x1 = 1,465 |
| 2015 | Envya Vertex M 940M | NVIDIA GeForce 940M "GM108" (Surface Book, 2015) | discrete | 384 cores | 1072 | 1.35 | 1,024 MB | 33 | 556 | x1 = 556 |
| 2014 | Envya Vertex M GTX 970M | NVIDIA GeForce GTX 970M (2014) | discrete | 1,280 cores | 924 | 1.35 | 3,072 MB | 75 | 1,597 | x1 = 1,597 |
| 2014 | Envya Vertex M GTX 980M | NVIDIA GeForce GTX 980M "GM204" (2014) | discrete | 1,536 cores | 1038 | 1.35 | 8,192 MB | 100 | 2,152 | x1 = 2,152 |
| 2015 | Integra HD Graphics 5500 | Intel HD Graphics 5500, Broadwell (2015) | integrated | 24 execution units | 950 | 11.4 | shared | 15 | 260 | x1 = 260 |
| 2015 | Integra HD Graphics 530 | Intel HD Graphics 530, Skylake (2015) | integrated | 24 execution units | 1050 | 12 | shared | 15 | 302 | x1 = 302 |
| 2015 | Velocion Radiance R7 (Carrizo) | AMD Radeon R7 in Carrizo (2015) | integrated | 512 cores | 800 | 1 | shared | 20 | 410 | x1 = 410 |
| 2015 | Integra HD Graphics (Cherry Trail) | Intel Gen8 16 EU in Atom x7-Z8700 (2015) | integrated | 16 execution units | 600 | 11.4 | shared | 2 | 109 | x1 = 109 |
| 2016 | Envya Vertex GTX 1060 Laptop | NVIDIA GeForce GTX 1060 (laptop, 2016) | discrete | 1,280 cores | 1404 | 1.35 | 6,144 MB | 80 | 2,426 | x1 = 2,426 |
| 2016 | Velocion Radiance Pro 460 | AMD Radeon Pro 460 "Polaris 11" (MacBook Pro, 2016) | discrete | 1,024 cores | 907 | 1 | 4,096 MB | 35 | 929 | x1 = 929 |
| 2016 | Envya Vertex GTX 1070 Laptop | NVIDIA GeForce GTX 1070 (laptop, 2016) | discrete | 2,048 cores | 1443 | 1.35 | 8,192 MB | 115 | 3,990 | x1 = 3,990 |
| 2016 | Envya Vertex GTX 1080 Laptop | NVIDIA GeForce GTX 1080 (laptop, 2016) | discrete | 2,560 cores | 1556 | 1.35 | 8,192 MB | 150 | 5,378 | x1 = 5,378 |
| 2011 | Integra HD Graphics (Sandy Bridge) | Intel HD Graphics in the Sandy Bridge Celerons (2011) | integrated | 6 execution units | 800 | 6.4 | shared | 6 | 31 | x1 = 31 |
| 2013 | Integra HD Graphics (Haswell) | Intel HD Graphics in the Haswell Celerons (2013) | integrated | 10 execution units | 1000 | 12.6 | shared | 8 | 126 | x1 = 126 |
| 2016 | Integra HD Graphics 400 | Intel HD Graphics 400 in Braswell (2016) | integrated | 12 execution units | 600 | 11.4 | shared | 3 | 82 | x1 = 82 |
| 2017 | Integra HD Graphics 630 | Intel HD Graphics 630, Kaby Lake (2017) | integrated | 24 execution units | 1100 | 12 | shared | 15 | 317 | x1 = 317 |
| 2017 | Integra UHD Graphics 620 | Intel UHD Graphics 620 (2017) | integrated | 24 execution units | 1100 | 12.5 | shared | 15 | 330 | x1 = 330 |
| 2018 | Integra UHD Graphics 630 | Intel UHD Graphics 630 (2018) | integrated | 24 execution units | 1150 | 12.5 | shared | 15 | 345 | x1 = 345 |
| 2017 | Velocion Radiance Vega 10 | AMD Radeon Vega 10 in Raven Ridge (2017) | integrated | 640 cores | 1300 | 1 | shared | 15 | 832 | x1 = 832 |
| 2019 | Envya Vertex GTX 1650 Laptop | NVIDIA GeForce GTX 1650 (laptop, 2019) | discrete | 1,024 cores | 1395 | 1.85 | 4,096 MB | 50 | 2,643 | x1 = 2,643 |
| 2019 | Envya Vertex RTX 2060 Laptop | NVIDIA GeForce RTX 2060 (laptop, 2019) | discrete | 1,920 cores | 960 | 1.85 | 6,144 MB | 80 | 3,410 | x3 = 10,230 |
| 2019 | Integra Iris Plus G7 | Intel Iris Plus G7, Ice Lake (2019) | integrated | 64 execution units | 1100 | 9.6 | shared | 15 | 676 | x1 = 676 |
| 2020 | Velocion Radiance Vega 7 | AMD Radeon Vega 7 in Renoir (2020) | integrated | 448 cores | 1600 | 1 | shared | 15 | 717 | x1 = 717 |
| 2020 | Integra Iris Xe (96 EU) | Intel Iris Xe, Tiger Lake (2020) | integrated | 96 execution units | 1350 | 10.4 | shared | 15 | 1,348 | x1 = 1,348 |
| 2021 | Velocion Radiance Vega 8 | AMD Radeon Vega 8 in Cezanne (2021) | integrated | 512 cores | 2100 | 1 | shared | 15 | 1,075 | x1 = 1,075 |
| 2021 | Envya Vertex RTX 3060 Laptop | NVIDIA GeForce RTX 3060 (laptop, 2021) | discrete | 3,840 cores | 1283 | 1.35 | 6,144 MB | 90 | 6,651 | x3 = 19,953 |
| 2021 | Envya Vertex RTX 3080 Laptop | NVIDIA GeForce RTX 3080 (laptop, 2021) | discrete | 6,144 cores | 1245 | 1.35 | 16,384 MB | 150 | 10,327 | x3 = 30,981 |
| 2021 | Velocion Radiance RX 6800M | AMD Radeon RX 6800M (2021) | discrete | 2,560 cores | 2300 | 2 | 12,288 MB | 145 | 11,776 | x1 = 11,776 |
| 2022 | Velocion Radiance 680M | AMD Radeon 680M in Rembrandt (2022) | integrated | 768 cores | 2400 | 2 | shared | 15 | 3,686 | x1 = 3,686 |
| 2023 | Envya Vertex RTX 4060 Laptop | NVIDIA GeForce RTX 4060 (laptop, 2023) | discrete | 3,072 cores | 1470 | 1.35 | 8,192 MB | 115 | 6,096 | x3 = 18,288 |
| 2023 | Envya Vertex RTX 4070 Laptop | NVIDIA GeForce RTX 4070 (laptop, 2023) | discrete | 4,608 cores | 1230 | 1.35 | 8,192 MB | 115 | 7,652 | x3 = 22,956 |
| 2023 | Envya Vertex RTX 4090 Laptop | NVIDIA GeForce RTX 4090 (laptop, 2023) | discrete | 9,728 cores | 1455 | 1.35 | 16,384 MB | 150 | 19,108 | x3 = 57,324 |
| 2023 | Velocion Radiance RX 7600M XT | AMD Radeon RX 7600M XT (2023) | discrete | 2,048 cores | 1900 | 2 | 8,192 MB | 90 | 7,782 | x3 = 23,346 |
| 2023 | Velocion Radiance 780M | AMD Radeon 780M in Phoenix (2023) | integrated | 768 cores | 2700 | 2 | shared | 15 | 4,147 | x3 = 12,441 |
| 2023 | Velocion Radiance (2 CU) | AMD Radeon Graphics 2 CU in Dragon Range (2023) | integrated | 128 cores | 2200 | 2 | shared | 5 | 563 | x1 = 563 |
| 2023 | Integra Arco Graphics (8 Xe) | Intel Arc Graphics 8 Xe-cores, Meteor Lake (2023) | integrated | 1,024 shader lanes | 2250 | 1.35 | shared | 15 | 3,110 | x1 = 3,110 |
| 2024 | Integra Arco 140V (8 Xe2) | Intel Arc 140V, Lunar Lake (2024) | integrated | 1,024 shader lanes | 1950 | 1.7 | shared | 17 | 3,395 | x3 = 10,185 |
| 2024 | Velocion Radiance 890M | AMD Radeon 890M in Strix Point (2024) | integrated | 1,024 cores | 2900 | 2.05 | shared | 15 | 6,088 | x3 = 18,264 |
| 2025 | Integra Arco 140T (8 Xe) | Intel Arc 140T, Arrow Lake-H (2025) | integrated | 1,024 shader lanes | 2250 | 1.35 | shared | 15 | 3,110 | x1 = 3,110 |
| 2025 | Integra Graphics (4 Xe) | Intel Graphics 4 Xe-cores, Arrow Lake-HX (2025) | integrated | 512 shader lanes | 1900 | 1.35 | shared | 8 | 1,313 | x1 = 1,313 |
| 2025 | Velocion Radiance 8060S | AMD Radeon 8060S (40 CU) in Strix Halo (2025) | integrated | 2,560 cores | 2900 | 2.05 | shared | 45 | 15,219 | x3 = 45,657 |
| 2025 | Envya Vertex RTX 5060 Laptop | NVIDIA GeForce RTX 5060 (laptop, 2025) | discrete | 3,328 cores | 1455 | 1.35 | 8,192 MB | 100 | 6,537 | x3 = 19,611 |
| 2025 | Envya Vertex RTX 5080 Laptop | NVIDIA GeForce RTX 5080 (laptop, 2025) | discrete | 7,680 cores | 1500 | 1.35 | 16,384 MB | 150 | 15,552 | x3 = 46,656 |
| 2025 | Envya Vertex RTX 5090 Laptop | NVIDIA GeForce RTX 5090 (laptop, 2025) | discrete | 10,496 cores | 1500 | 1.35 | 24,576 MB | 150 | 21,254 | x3 = 63,762 |
| 2026 | Integra Arco B390 (12 Xe3) | Intel Arc B390, Panther Lake (CES 2026) | integrated | 1,536 shader lanes | 2400 | 1.8 | shared | 20 | 6,636 | x3 = 19,908 |
| 2020 | Quince Q1 GPU (8 cores) | Apple M1 GPU | integrated | 1,024 shader lanes (128 per core) | 1278 | 1.85 | shared | 10 | 2,421 | x1 = 2,421 |
| 2021 | Quince Q1 Pro GPU (16 cores) | Apple M1 Pro GPU | integrated | 2,048 shader lanes | 1296 | 1.85 | shared | 20 | 4,910 | x1 = 4,910 |
| 2021 | Quince Q1 Max GPU (32 cores) | Apple M1 Max GPU | integrated | 4,096 shader lanes | 1296 | 1.85 | shared | 35 | 9,821 | x1 = 9,821 |
| 2022 | Quince Q2 GPU (10 cores) | Apple M2 GPU | integrated | 1,280 shader lanes | 1398 | 1.9 | shared | 12 | 3,400 | x1 = 3,400 |
| 2023 | Quince Q3 GPU (10 cores) | Apple M3 GPU | integrated | 1,280 shader lanes | 1380 | 2.1 | shared | 12 | 3,709 | x1 = 3,709 |
| 2023 | Quince Q3 Max GPU (40 cores) | Apple M3 Max GPU | integrated | 5,120 shader lanes | 1400 | 2.1 | shared | 45 | 15,053 | x1 = 15,053 |
| 2024 | Quince Q4 GPU (10 cores) | Apple M4 GPU | integrated | 1,280 shader lanes | 1470 | 2.2 | shared | 12 | 4,140 | x1 = 4,140 |
| 2025 | Quince Q5 GPU (10 cores) | Apple M5 GPU (neural accelerators in each core) | integrated | 1,280 shader lanes | 1600 | 2.4 | shared | 12 | 4,915 | x3 = 14,745 |
| 2026 | Quince Q5 Max GPU (40 cores) | Apple M5 Max GPU | integrated | 5,120 shader lanes | 1600 | 2.4 | shared | 45 | 19,661 | x3 = 58,983 |
| 2024 | Quadcomm Adreno X1-45 | Qualcomm Adreno X1-45 (2024) | integrated | 768 shader lanes | 1500 | 1.5 | shared | 8 | 1,728 | x1 = 1,728 |
| 2024 | Quadcomm Adreno X1-85 | Qualcomm Adreno X1-85 (2024) | integrated | 1,536 shader lanes | 1500 | 1.5 | shared | 15 | 3,456 | x1 = 3,456 |
| 2025 | Quadcomm Adreno X2-90 | Qualcomm Adreno X2-90 (2025) | integrated | 1,536 shader lanes | 1850 | 1.7 | shared | 20 | 4,831 | x1 = 4,831 |
| 2019 | Quadcomm Adreno 685 | Qualcomm Adreno 685 in the 8cx Gen 2 (2019) | integrated | 384 shader lanes | 650 | 1.5 | shared | 4 | 374 | x1 = 374 |
| 2026 | Envya N1X Graphics | NVIDIA Blackwell GPU in N1X (2026?) | integrated | 6,144 cores | 2000 | 1.35 | shared | 50 | 16,589 | x3 = 49,767 |
| 2017 | Integra HD Graphics 615 | Intel HD Graphics 615, Kaby Lake-Y (2017) | integrated | 24 execution units | 950 | 12 | shared | 4.5 | 274 | x1 = 274 |
| 2019 | Integra UHD Graphics (12 EU) | Intel UHD Graphics in the Comet Lake Celerons (2019) | integrated | 12 execution units | 900 | 12.5 | shared | 8 | 135 | x1 = 135 |
| 2027 | Envya Vertex RTX 60 (Rubin) Laptop | NVIDIA GeForce RTX 60 laptop (Rubin, rumoured 2H 2027, maybe 2028) | discrete | 12,288 cores | 1600 | 1.4 | 32,768 MB | 160 | 27,525 | x3 = 82,575 |
| 2029 | Envya Vertex RTX 70 (Noether) Laptop | invented in NVIDIA's scientists pattern | discrete | 16,384 cores | 1800 | 1.55 | 49,152 MB | 160 | 45,711 | x3 = 137,133 |
| 2031 | Envya Vertex RTX 80 (Dirac) Laptop | invented | discrete | 24,576 cores | 1950 | 1.6 | 65,536 MB | 170 | 76,677 | x3 = 230,031 |
| 2033 | Envya Vertex RTX 90 (Franklin) Laptop | invented | discrete | 32,768 cores | 2200 | 1.75 | 98,304 MB | 170 | 126,157 | x3 = 378,471 |
| 2035 | Envya Vertex RTX 100 (Bohr) Laptop | invented | discrete | 49,152 cores | 2400 | 1.8 | 131,072 MB | 180 | 212,337 | x3 = 637,011 |
| 2037 | Envya Vertex RTX 110 (Meitner) Laptop | invented | discrete | 73,728 cores | 2600 | 1.85 | 196,608 MB | 180 | 354,632 | x3 = 1,063,896 |
| 2027 | Velocion Radiance RX 10000M (RDNA 5 / UDNA) | AMD RDNA 5 / UDNA laptop (rumoured 2H 2027) | discrete | 5,120 cores | 2400 | 2.2 | 24,576 MB | 120 | 27,034 | x3 = 81,102 |
| 2029 | Velocion Radiance RX 11000M | invented | discrete | 7,168 cores | 2500 | 2.3 | 32,768 MB | 130 | 41,216 | x3 = 123,648 |
| 2031 | Velocion Radiance RX 12000M | invented | discrete | 12,288 cores | 2600 | 2.4 | 49,152 MB | 140 | 76,677 | x3 = 230,031 |
| 2033 | Velocion Radiance RX 13000M | invented | discrete | 16,384 cores | 2800 | 2.6 | 65,536 MB | 150 | 119,276 | x3 = 357,828 |
| 2035 | Velocion Radiance RX 14000M | invented | discrete | 22,528 cores | 3000 | 2.7 | 98,304 MB | 160 | 182,477 | x3 = 547,431 |
| 2037 | Velocion Radiance RX 15000M | invented | discrete | 32,768 cores | 3100 | 2.9 | 131,072 MB | 170 | 294,584 | x3 = 883,752 |
| 2027 | Integra Centro Ultra 400H graphics | extrapolated graphics of nova27 | integrated | by growth rule | 1 | - | shared | 15 | 9,700 | 0 |
| 2029 | Integra Centro Ultra 500H graphics | extrapolated graphics of razar29 | integrated | by growth rule | 1 | - | shared | 15 | 15,156 | 0 |
| 2031 | Integra Centro Ultra 600H graphics | extrapolated graphics of hammer31 | integrated | by growth rule | 1 | - | shared | 15 | 23,682 | 0 |
| 2033 | Integra Centro Ultra 700H graphics | extrapolated graphics of summit33 | integrated | by growth rule | 1 | - | shared | 15 | 37,003 | 0 |
| 2035 | Integra Centro Ultra 800H graphics | extrapolated graphics of harbor35 | integrated | by growth rule | 1 | - | shared | 15 | 57,817 | 0 |
| 2037 | Integra Centro Ultra 900H graphics | extrapolated graphics of delta37 | integrated | by growth rule | 1 | - | shared | 15 | 90,338 | 0 |
| 2027 | Velocion Awayken AI 500 graphics | extrapolated graphics of med27 | integrated | by growth rule | 1 | - | shared | 15 | 8,500 | 0 |
| 2028 | Velocion Awayken AI Max 500 graphics | extrapolated graphics of medh27 | integrated | by growth rule | 1 | - | shared | 15 | 10,625 | 0 |
| 2029 | Velocion Awayken AI 700 graphics | extrapolated graphics of chi29 | integrated | by growth rule | 1 | - | shared | 15 | 13,281 | 0 |
| 2031 | Velocion Awayken AI 800 graphics | extrapolated graphics of hyd31 | integrated | by growth rule | 1 | - | shared | 15 | 20,752 | 0 |
| 2033 | Velocion Awayken AI 900 graphics | extrapolated graphics of sph33 | integrated | by growth rule | 1 | - | shared | 15 | 32,425 | 0 |
| 2035 | Velocion Awayken AI 1000 graphics | extrapolated graphics of gri35 | integrated | by growth rule | 1 | - | shared | 15 | 50,664 | 0 |
| 2037 | Velocion Awayken AI 1100 graphics | extrapolated graphics of min37 | integrated | by growth rule | 1 | - | shared | 15 | 79,162 | 0 |
| 2027 | Quince Q6 graphics | extrapolated graphics of q6 | integrated | by growth rule | 1 | - | shared | 15 | 6,500 | 0 |
| 2029 | Quince Q8 graphics | extrapolated graphics of q8 | integrated | by growth rule | 1 | - | shared | 15 | 10,156 | 0 |
| 2031 | Quince Q10 graphics | extrapolated graphics of q10 | integrated | by growth rule | 1 | - | shared | 15 | 15,869 | 0 |
| 2033 | Quince Q12 graphics | extrapolated graphics of q12 | integrated | by growth rule | 1 | - | shared | 15 | 24,796 | 0 |
| 2035 | Quince Q14 graphics | extrapolated graphics of q14 | integrated | by growth rule | 1 | - | shared | 15 | 38,743 | 0 |
| 2037 | Quince Q16 graphics | extrapolated graphics of q16 | integrated | by growth rule | 1 | - | shared | 15 | 60,536 | 0 |
| 2028 | Snapdrake X3 Elite graphics | extrapolated graphics of x3 | integrated | by growth rule | 1 | - | shared | 15 | 6,875 | 0 |
| 2030 | Snapdrake X5 Elite graphics | extrapolated graphics of x5 | integrated | by growth rule | 1 | - | shared | 15 | 10,742 | 0 |
| 2032 | Snapdrake X7 Elite graphics | extrapolated graphics of x7 | integrated | by growth rule | 1 | - | shared | 15 | 16,785 | 0 |
| 2034 | Snapdrake X9 Elite graphics | extrapolated graphics of x9 | integrated | by growth rule | 1 | - | shared | 15 | 26,226 | 0 |
| 2036 | Snapdrake X11 Elite graphics | extrapolated graphics of x11 | integrated | by growth rule | 1 | - | shared | 15 | 40,978 | 0 |
| 2029 | Integra Arco C390 (12 Xe) | Intel Arc on a processor's die, Celestial (extrapolated) | integrated | 1,536 shader lanes | 2600 | 1.35 | shared | 15 | 5,391 | x4 = 21,564 |
| 2033 | Integra Arco E340 (8 Xe) | invented: the design after Druid on a processor's die | integrated | 1,024 shader lanes | 2800 | 1.55 | shared | 12 | 4,444 | x6 = 26,664 |

### Notebooks

| Year | House | Model | Real one | CPU | Cap. | GPU | Power | RAM | Disk | Screen | Wh | Est. life | kg | Touch | Swaps | Price |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| 1983 | Kompakt | Kompakt Portable | Compaq Portable (1983) | Integra 8088 | 1 | VGA-256 LCD controller | 1 | 128 KB, socketed | 2 floppy drives | 9 in green CRT | none | mains | 13 | no | RAM boards, cards | $$$$ |
| 1985 | Tokiba | Tokiba T1100 | Toshiba T1100 (1985) | Integra 8088 | 1 | VGA-256 LCD controller | 1 | 256 KB, socketed | 1 floppy drive | LCD 640x200 mono | 6 | 0.5 h (11.0 W) | 4.1 | no | RAM board | $$$ |
| 1989 | Kompakt | Kompakt LTE 286 | Compaq LTE/286 (1989) | Integra 286 Mobile 12 | 1 | VGA-256 LCD controller | 1 | 640 KB, socketed | 20 MB hard disk | LCD VGA mono | 15 | 1.3 h (11.5 W) | 2 | no | RAM card, disk | $$$ |
| 1991 | Quince | PowerQ Book 100 | Apple PowerBook 100 (1991) | Motoroller 68000 (16 MHz) | 1 | VGA-256 LCD controller | 1 | 2 MB, socketed | 20 MB hard disk | 9 in LCD 640x400 mono | 20 | 1.8 h (11.0 W) | 2.3 | no | RAM card | $$$ |
| 1992 | IMB | IMB ThinkPack 700C | IBM ThinkPad 700C (1992) | Integra 486SL 25 | 1 | VGA-256 LCD controller | 1 | 4 MB, socketed | 120 MB hard disk | 10.4 in TFT 640x480 | 25 | 2.1 h (12.0 W) | 3.2 | no | RAM, hard disk | $$$$ |
| 1995 | Quince | PowerQ Book 5300 | Apple PowerBook 5300 (1995) | PowerQ 603e 100 | 3 | VGA-256 LCD controller | 1 | 8 MB, socketed | 500 MB hard disk | 10.4 in active matrix | 30 | 2.3 h (13.0 W) | 2.7 | no | RAM, hard disk, expansion bay | $$$ |
| 1997 | Tokiba | Tokiba Libretta 70CT | Toshiba Libretto 70CT (1997) | Integra Pentix Mobile 133 | 3 | Atrion Rave Mobility-M | 3 | 32 MB, soldered | 1 GB hard disk | 6.1 in TFT 640x480 | 10 | 0.6 h (15.5 W) | 0.85 | no | nothing | $$$ |
| 1998 | Dwell | Dwell Latitudo CPi | Dell Latitude CPi (1998) | Integra Pentix MMX Mobile 233 | 6 | Atrion Rave Mobility-M | 3 | 32 MB, socketed | 4 GB hard disk | 12.1 in TFT 800x600 | 45 | 2.2 h (20.0 W) | 3.1 | no | RAM, disk, bay modules | $$$ |
| 1998 | IMB | IMB ThinkPack 600E | IBM ThinkPad 600E (1998) | Integra Pentix II Mobile 366 | 15 | Atrion Rave Mobility-M | 3 | 32 MB, socketed | 6 GB hard disk | 12.1 in TFT 1024x768 | 45 | 2.4 h (18.5 W) | 2 | no | RAM, disk | $$$ |
| 1999 | Kompakt | Kompakt Armado M700 | Compaq Armada M700 (1999) | Integra Pentix III Mobile 450 | 18 | Atrion Rave Mobility-M | 3 | 64 MB, socketed | 6 GB hard disk | 13.3 in TFT | 50 | 2.6 h (19.5 W) | 2.5 | no | RAM, disk, MultiBay | $$$ |
| 1999 | Quince | qBook G3 | Apple iBook G3 "Clamshell" (1999) | PowerQ G3 Mobile 300 | 13 | Atrion Rave Mobility-M | 3 | 32 MB, socketed | 3.2 GB hard disk | 12.1 in TFT 800x600 | 48 | 3.3 h (14.5 W) | 3 | no | RAM, disk (hard) | $$ |
| 2000 | Quince | PowerQ Book G3 "Pismo" | Apple PowerBook G3 "Pismo" (2000) | PowerQ G3 Mobile 400 | 18 | Atrion Rave Mobility-M | 3 | 128 MB, SO-DIMM | 10 GB hard disk | 14.1 in TFT 1024x768 | 50 | 4.7 h (10.8 W) | 2.9 | no | RAM, disk, expansion bay | $$$$ |
| 2001 | Kompakt | Kompakt Evolo N600c | Compaq Evo N600c (2001) | Integra Pentix III-M 866 | 35 | Atrion Nomad 7500 | 23 | 256 MB, SO-DIMM | 20 GB hard disk | 14.1 in TFT 1024x768 | 54 | 3.4 h (16.0 W) | 2.4 | no | RAM, disk, MultiBay | $$$ |
| 2002 | Dwell | Dwell Inspirion 8200 | Dell Inspiron 8200 (2002) | Integra Pentix 4-M 2.0 | 56 | Envya Vertex Go 4 4200 Go | 24 | 256 MB, SO-DIMM | 30 GB hard disk | 15 in UXGA | 66 | 3.2 h (20.5 W) | 3.6 | no | RAM, disk, bay modules | $$$ |
| 2003 | Tokiba | Tokiba Satelight 2410 | Toshiba Satellite 2400 class (2003) | Integra Pentix 4-M 2.0 | 56 | Envya Vertex Go 4 440 Go | 13 | 256 MB, SO-DIMM | 40 GB hard disk | 15 in XGA | 60 | 3.0 h (19.8 W) | 3.3 | no | RAM, disk | $$ |
| 2003 | IMB | IMB ThinkPack T40 | IBM ThinkPad T40 (2003) | Integra Pentix M 1.6 (Centrion) | 80 | Atrion Nomad 7500 | 23 | 256 MB, SO-DIMM | 40 GB hard disk | 14.1 in TFT XGA | 47 | 2.8 h (16.6 W) | 2.2 | no | RAM, disk, UltraBay | $$$$ |
| 2003 | Dwell | Dwell Latitudo D600 | Dell Latitude D600 (2003) | Integra Pentix M 1.6 (Centrion) | 80 | Atrion Nomad 7500 | 23 | 256 MB, SO-DIMM | 40 GB hard disk | 14.1 in TFT XGA | 53 | 3.2 h (16.6 W) | 2.4 | no | RAM, disk, bay modules | $$$ |
| 2003 | Pakard | Pakard Pavillon zt3000 | HP Pavilion zt3000 (2003) | Velocion Sprint XP-M 2800+ | 88 | Atrion Nomad 9600 | 35 | 512 MB, SO-DIMM | 60 GB hard disk | 15.4 in TFT | 66 | 3.0 h (22.2 W) | 3.4 | no | RAM, disk | $$ |
| 2003 | Quince | PowerQ Book G4 15 | Apple PowerBook G4 15-inch (2003) | PowerQ G4 Mobile 1.25 | 60 | Atrion Nomad 9600 | 35 | 512 MB, SO-DIMM | 60 GB hard disk | 15.2 in TFT | 50 | 3.3 h (15.2 W) | 2.5 | no | RAM, disk | $$$$ |
| 2004 | Quince | qBook G4 | Apple iBook G4 (2004) | PowerQ G4 Mobile 1.2 | 58 | Atrion Nomad 7500 | 23 | 256 MB, SO-DIMM | 40 GB hard disk | 12.1 in TFT | 50 | 3.5 h (14.2 W) | 2.2 | no | RAM, disk | $$ |
| 2005 | IMB | IMB ThinkPack T43 | IBM ThinkPad T43 (2005) | Integra Pentix M 2.1 (Centrion) | 113 | Atrion Nomad X600 | 40 | 512 MB, SO-DIMM | 60 GB hard disk | 14.1 in TFT XGA | 47 | 3.2 h (14.9 W) | 2.3 | no | RAM, disk, UltraBay | $$$$ |
| 2006 | Legendo | Legendo ThinkPack T60 | Lenovo ThinkPad T60 (2006) | Integra Centro Duo T2400 | 205 | Atrion Nomad X1400 | 39 | 1 GB, SO-DIMM | 80 GB hard disk | 14.1 in TFT XGA | 56 | 3.7 h (15.1 W) | 2.5 | no | RAM, disk, UltraBay | $$$$ |
| 2006 | Quince | Russet Book Pro 15 | Apple MacBook Pro 15-inch (2006) | Integra Centro Duo T2400 | 205 | Atrion Nomad X1600 | 124 | 1 GB, SO-DIMM | 80 GB hard disk | 15.4 in TFT | 60 | 3.4 h (17.7 W) | 2.5 | no | RAM, disk | $$$$ |
| 2006 | Quince | Russet Book | Apple MacBook (2006) | Integra Centro Duo T2400 | 205 | Integra GMA 950 | 16 | 512 MB, SO-DIMM | 60 GB hard disk | 13.3 in glossy TFT | 55 | 4.3 h (12.7 W) | 2.3 | no | RAM, disk | $$ |
| 2006 | Pakard | Pakard Pavillon dv9000 | HP Pavilion dv9000 (2006) | Velocion Torion 64 X2 TL-50 | 166 | Envya Vertex Go 7600 | 127 | 1 GB, SO-DIMM | 120 GB hard disk | 17 in TFT | 71 | 4.0 h (17.7 W) | 3.7 | no | RAM, disk | $$$ |
| 2007 | MF | MF Eeh PC 701 | ASUS Eee PC 701 (2007) | Integra Celer M ULV 353 | 34 | Integra GMA 950 | 16 | 512 MB, SO-DIMM | 4 GB flash, soldered | 7 in 800x480 | 20 | 2.6 h (7.6 W) | 0.92 | no | RAM | $ |
| 2008 | MF | MF Eeh PC 901 | ASUS Eee PC 901 (2008) | Integra Mote N270 | 46 | Integra GMA 950 | 16 | 1 GB, SO-DIMM | 12 GB flash, soldered | 8.9 in 1024x600 | 48 | 6.9 h (7.0 W) | 1.15 | no | RAM | $ |
| 2008 | Quince | Russet Air | Apple MacBook Air (2008) | Integra Centro 2 Duo L7700 | 230 | Integra GMA X3100 | 15 | 2 GB, soldered | 80 GB 1.8 in disk or SSD | 13.3 in LED 1280x800 | 37 | 3.7 h (9.9 W) | 1.36 | no | nothing the player can swap | $$$$ |
| 2008 | Dwell | Dwell Latitudo E6400 | Dell Latitude E6400 (2008) | Integra Centro 2 Duo T9500 | 333 | Integra GMA 4500MHD | 20 | 2 GB, SO-DIMM | 160 GB hard disk | 14.1 in TFT | 56 | 4.1 h (13.5 W) | 2.2 | no | RAM, disk, bay | $$$ |
| 2008 | Pakard | Pakard EliteTome 2530p | HP EliteBook 2530p (2008) | Integra Centro 2 Duo SL9400 | 238 | Integra GMA 4500MHD | 20 | 2 GB, SO-DIMM | 120 GB 1.8 in disk | 12.1 in TFT | 29 | 2.9 h (9.9 W) | 1.4 | no | RAM, disk | $$$$ |
| 2008 | Tokiba | Tokiba Satelight A300 | Toshiba Satellite A300 (2008) | Integra Centro 2 Duo T7200 | 256 | Atrion Nomad HD 3470 | 35 | 2 GB, SO-DIMM | 250 GB hard disk | 15.4 in TFT | 48 | 3.0 h (15.9 W) | 2.7 | no | RAM, disk | $$ |
| 2009 | Dwell | Alienwarp m17x | Alienware M17x (2009) | Integra Centro 2 Extreme QX9300 | 648 | Envya Vertex M GTX 280M | 449 | 4 GB, SO-DIMM | 500 GB hard disk | 17 in TFT 1920x1200 | 90 | 3.0 h (30.5 W) | 4.5 | no | RAM, disks, graphics module | $$$$ |
| 2011 | Quince | Russet Air 13 | Apple MacBook Air (2011) | Integra Centro i7-2677M | 415 | Integra HD Graphics 3000 | 84 | 4 GB, soldered | 128 GB SSD, proprietary | 13.3 in LED | 50 | 7.1 h (7.0 W) | 1.35 | no | SSD (proprietary) | $$$ |
| 2011 | MF | MF Zenbuk UX31 | ASUS Zenbook UX31 (2011) | Integra Centro i7-2677M | 415 | Integra HD Graphics 3000 | 84 | 4 GB, soldered | 128 GB SSD | 13.3 in 1600x900 | 50 | 7.1 h (7.0 W) | 1.4 | no | SSD (proprietary) | $$$ |
| 2011 | Pakard | Pakard Pavillon dm1 | HP Pavilion dm1 (2011) | Velocion Fuse E-350 | 115 | Velocion Radiance HD 6310 | 39 | 4 GB, SO-DIMM | 320 GB hard disk | 11.6 in | 47 | 6.6 h (7.2 W) | 1.5 | no | RAM, disk | $ |
| 2011 | MF | MF Eeh PC 1015PX | ASUS Eee PC 1015PX (2011) | Integra Mote N570 | 96 | Integra GMA 3150 | 8 | 1 GB, SO-DIMM | 250 GB hard disk | 10.1 in 1024x600 | 47 | 7.8 h (6.0 W) | 1.3 | no | RAM, disk | $ |
| 2012 | Quince | Russet Book Pro Retina 15 | Apple MacBook Pro 15-inch Retina (2012) | Integra Centro c7 3720QM | 1,198 | Envya Vertex M GT 650M | 346 | 16 GB, soldered | 256 GB SSD, proprietary | 15.4 in Retina 2880x1800 | 95 | 6.0 h (15.8 W) | 2 | no | SSD (proprietary) | $$$$ |
| 2012 | Legendo | Legendo Yogi 13 | Lenovo IdeaPad Yoga 13 (2012) | Integra Centro c5 3317U | 392 | Integra HD Graphics 4000 | 198 | 4 GB, soldered | 128 GB SSD | 13.3 in touch 1600x900 | 54 | 7.7 h (7.0 W) | 1.5 | yes | SSD | $$$ |
| 2013 | Legendo | Legendo ThinkPack X1 Carbon | Lenovo ThinkPad X1 Carbon (2013) | Integra Centro c5 3317U | 392 | Integra HD Graphics 4000 | 198 | 4 GB, soldered | 128 GB SSD | 14 in 1600x900 | 45 | 6.4 h (7.0 W) | 1.4 | no | SSD | $$$$ |
| 2013 | Midsoft | Midsoft Surfaze Pro | Microsoft Surface Pro (2013) | Integra Centro c5 3317U | 392 | Integra HD Graphics 4000 | 198 | 4 GB, soldered | 64-128 GB SSD, soldered | 10.6 in touch 1920x1080 | 42 | 6.0 h (7.0 W) | 0.91 | yes | nothing | $$$ |
| 2014 | Midsoft | Midsoft Surfaze Pro 3 | Microsoft Surface Pro 3 (2014) | Integra Centro c5 4300U | 492 | Integra HD Graphics 4400 | 277 | 4-8 GB, soldered | 128 GB SSD | 12 in touch 2160x1440 | 42 | 6.2 h (6.8 W) | 0.8 | yes | nothing | $$$ |
| 2014 | Dwell | Alienwarp 17 | Alienware 17 R2 (2014) | Integra Centro c7 4710HQ | 1,296 | Envya Vertex M GTX 980M | 2,152 | 16 GB, SO-DIMM | 1 TB hard disk + SSD | 17.3 in TFT | 90 | 4.0 h (22.6 W) | 4 | no | RAM, disks, graphics board | $$$$ |
| 2015 | Dwell | Dwell XPZ 13 | Dell XPS 13 (2015) | Integra Centro c5 5200U | 591 | Integra HD Graphics 5500 | 260 | 4-8 GB, soldered | 128 GB SSD | 13.3 in 1920x1080 narrow bezel | 52 | 7.6 h (6.8 W) | 1.26 | no | SSD | $$$ |
| 2015 | Quince | Russet Book 12 | Apple MacBook 12-inch (2015) | Integra Centro M 5Y31 | 242 | Integra HD Graphics 5500 | 260 | 8 GB, soldered | 256 GB SSD, proprietary | 12 in Retina | 39.7 | 7.2 h (5.5 W) | 0.92 | no | nothing | $$$$ |
| 2015 | Midsoft | Midsoft Surfaze Book | Microsoft Surface Book (2015) | Integra Centro c7 6600U | 724 | Envya Vertex M 940M | 556 | 8-16 GB, soldered | 256 GB SSD | 13.5 in touch 3000x2000 | 70 | 6.5 h (10.8 W) | 1.6 | yes | nothing | $$$$ |
| 2015 | Midsoft | Midsoft Surfaze 3 | Microsoft Surface 3 (2015) | Integra Mote x7-Z8700 | 282 | Integra HD Graphics (Cherry Trail) | 109 | 2-4 GB, soldered | 64-128 GB eMMC | 10.8 in touch | 27 | 5.2 h (5.2 W) | 0.62 | yes | microSD | $$ |
| 2016 | Pakard | Pakard Spectro 13 | HP Spectre 13 (2016) | Integra Centro c7 6600U | 724 | Integra HD Graphics 530 | 302 | 8 GB, soldered | 256 GB SSD | 13.3 in 1920x1080 | 38 | 5.6 h (6.8 W) | 1.1 | no | SSD | $$$$ |
| 2016 | Quince | Russet Book Pro 15 (2016) | Apple MacBook Pro 15-inch (late 2016) | Integra Centro c7 6700HQ | 1,448 | Velocion Radiance Pro 460 | 929 | 16 GB, soldered | 256 GB SSD, proprietary | 15.4 in Retina | 76 | 5.2 h (14.6 W) | 1.83 | no | nothing | $$$$ |
| 2016 | MF | MF Realm G752 | ASUS ROG G752VS (2016) | Integra Centro c7 6700HQ | 1,448 | Envya Vertex GTX 1070 Laptop | 3,990 | 16-32 GB, SO-DIMM | SSD + hard disk | 17.3 in | 90 | 3.7 h (24.2 W) | 4.4 | no | RAM, disks | $$$$ |
| 2012 | Tokiba | Tokiba Portage Z930 | Toshiba Portege Z930 (2012) | Integra Centro c5 3317U | 392 | Integra HD Graphics 4000 | 198 | 4-6 GB, soldered | 128 GB SSD | 13.3 in | 47 | 6.7 h (7.0 W) | 1.1 | no | SSD | $$$ |
| 2013 | Doodle | Doodle Chromobook Pixel | Google Chromebook Pixel (2013) | Integra Centro c5 3427U | 415 | Integra HD Graphics 4000 | 198 | 4 GB, soldered | 32 GB eMMC | 12.9 in touch 2560x1700 | 59 | 8.4 h (7.0 W) | 1.52 | yes | nothing | $$$$ |
| 2013 | Pakard | Pakard Chromobook 11 | HP Chromebook 11 (2013) | Integra Celer 847 | 211 | Integra HD Graphics (Sandy Bridge) | 31 | 2 GB, soldered | 16 GB eMMC | 11.6 in 1366x768 | 30 | 4.3 h (7.0 W) | 1.04 | no | nothing | $ |
| 2014 | Tokiba | Tokiba Chromobook 2 | Toshiba Chromebook 2 (2014) | Integra Celer 2955U | 302 | Integra HD Graphics (Haswell) | 126 | 4 GB, soldered | 16 GB eMMC | 13.3 in 1920x1080 | 44 | 6.5 h (6.8 W) | 1.35 | no | nothing | $ |
| 2018 | Tokiba | Tokiba Portage X30 | Toshiba Portege X30 (2018) | Integra Centro c7 8550U | 1,002 | Integra UHD Graphics 620 | 330 | 16 GB, soldered | 512 GB M.2 SSD | 13.3 in | 45 | 10.8 h (4.1 W) | 1.05 | no | M.2 SSD | $$$$ |
| 2019 | Midsoft | Midsoft Surfaze Pro X | Microsoft Surface Pro X (2019) | Snapdrake 8cx (SQ1) | 1,814 | Quadcomm Adreno 685 | 374 | 8-16 GB, soldered | 128-512 GB M.2 SSD | 13 in touch | 38 | 11.1 h (3.4 W) | 0.77 | yes | SSD | $$$$ |
| 2019 | Midsoft | Midsoft Surfaze Laptop 3 | Microsoft Surface Laptop 3 (2019) | Integra Centro c7 1065G7 | 774 | Integra Iris Plus G7 | 676 | 16 GB, soldered | 256 GB removable SSD | 13.5 in touch | 45 | 10.8 h (4.1 W) | 1.27 | yes | SSD | $$$ |
| 2020 | Quince | Russet Air Q1 | Apple MacBook Air M1 (2020) | Quince Q1 | 2,657 | Quince Q1 GPU (8 cores) | 2,421 | 8-16 GB, unified, in the package | 256 GB SSD, soldered | 13.3 in Retina | 49.9 | 12.3 h (4.1 W) | 1.29 | no | nothing | $$$ |
| 2020 | Dwell | Dwell XPZ 13 9310 | Dell XPS 13 9310 (2020) | Integra Centro c7 1185G7 | 1,843 | Integra Iris Xe (96 EU) | 1,348 | 16 GB, soldered | 512 GB M.2 SSD | 13.4 in 16:10 | 52 | 9.8 h (5.3 W) | 1.2 | no | M.2 SSD | $$$$ |
| 2021 | Formwork | Formwork Notebook 13 | Framework Laptop 13 (2021) | Integra Centro c7 1165G7 | 1,720 | Integra Iris Xe (96 EU) | 1,348 | 16 GB, SO-DIMM | 1 TB M.2 SSD | 13.5 in 3:2 | 55 | 10.3 h (5.3 W) | 1.3 | no | EVERYTHING: mainboard, RAM, SSD, battery, screen, ports | $$$$ |
| 2021 | Midsoft | Midsoft Surfaze Pro 8 | Microsoft Surface Pro 8 (2021) | Integra Centro c7 1185G7 | 1,843 | Integra Iris Xe (96 EU) | 1,348 | 8-32 GB, soldered | 128 GB-1 TB removable M.2 | 13 in touch 120 Hz | 51.5 | 9.7 h (5.3 W) | 0.89 | yes | SSD | $$$$ |
| 2021 | Quince | Russet Book Pro 14 | Apple MacBook Pro 14-inch M1 Pro (2021) | Quince Q1 Pro | 4,324 | Quince Q1 Pro GPU (16 cores) | 4,910 | 16-32 GB, unified, in the package | SSD, soldered | 14.2 in mini-LED | 70 | 14.9 h (4.7 W) | 1.6 | no | nothing | $$$$ |
| 2021 | Legendo | Legio 7 | Lenovo Legion 7 (2021) | Velocion Awayken 9 5900HX | 4,435 | Envya Vertex RTX 3080 Laptop | 10,327 | 16-32 GB, SO-DIMM | 1 TB M.2 SSD x2 | 16 in 165 Hz | 80 | 3.9 h (20.4 W) | 2.5 | no | RAM, SSDs | $$$$ |
| 2023 | Dwell | Alienwarp m18 | Alienware m18 (2023) | Integra Centro c9 13900HX | 5,396 | Envya Vertex RTX 4090 Laptop | 19,108 | 32 GB, SO-DIMM | M.2 SSD x3 | 18 in 165 Hz | 97 | 4.6 h (21.2 W) | 4 | no | RAM, SSDs | $$$$ |
| 2023 | Quince | Russet Book Pro 16 | Apple MacBook Pro 16-inch M3 Max (2023) | Quince Q3 Max | 9,124 | Quince Q3 Max GPU (40 cores) | 15,053 | 36-128 GB, unified, in the package | SSD, soldered | 16.2 in mini-LED | 100 | 17.7 h (5.6 W) | 2.15 | no | nothing | $$$$ |
| 2023 | Formwork | Formwork Notebook 16 | Framework Laptop 16 (2023) | Velocion Awayken 7 7840HS | 5,545 | Velocion Radiance RX 7600M XT | 7,782 | 16-64 GB, SO-DIMM | 2 M.2 SSDs | 16 in 165 Hz | 85 | 8.0 h (10.7 W) | 2.1 | no | EVERYTHING, including the graphics module | $$$$ |
| 2024 | MF | MF Zenbuk 14 OLED | ASUS Zenbook 14 OLED (2024) | Integra Centro Ultra c7 155H | 2,241 | Integra Arco Graphics (8 Xe) | 3,110 | 16-32 GB, soldered | 1 TB M.2 SSD | 14 in OLED 2.8K | 75 | 16.4 h (4.6 W) | 1.2 | no | M.2 SSD | $$$ |
| 2024 | Pakard | Pakard Spectro x360 14 | HP Spectre x360 14 (2024) | Integra Centro Ultra c7 155H | 2,241 | Integra Arco Graphics (8 Xe) | 3,110 | 16-32 GB, soldered | 1 TB M.2 SSD | 14 in OLED touch 2-in-1 | 68 | 14.9 h (4.6 W) | 1.4 | yes | M.2 SSD | $$$$ |
| 2024 | Midsoft | Midsoft Surfaze Pro 11 | Microsoft Surface Pro 11 (2024) | Snapdrake X Elite | 6,202 | Quadcomm Adreno X1-85 | 3,456 | 16-32 GB, soldered | 256 GB-1 TB removable M.2 | 13 in OLED touch | 53 | 12.5 h (4.2 W) | 0.9 | yes | SSD | $$$$ |
| 2024 | Midsoft | Midsoft Surfaze Laptop 7 | Microsoft Surface Laptop 7 15-inch (2024) | Snapdrake X Elite | 6,202 | Quadcomm Adreno X1-85 | 3,456 | 16-64 GB, soldered | 256 GB-1 TB M.2 | 15 in touch | 66 | 15.5 h (4.2 W) | 1.66 | yes | SSD | $$$$ |
| 2024 | Dwell | Dwell XPZ 13 (ARM) | Dell XPS 13 9345 (2024) | Snapdrake X Plus | 4,134 | Quadcomm Adreno X1-45 | 1,728 | 16 GB, soldered | 512 GB M.2 SSD | 13.4 in | 55 | 12.9 h (4.2 W) | 1.2 | no | M.2 SSD | $$$ |
| 2024 | MF | MF Zenbuk S 16 | ASUS Zenbook S 16 (2024) | Velocion Awayken AI 9 HX 370 | 4,198 | Velocion Radiance 890M | 6,088 | 32 GB, soldered | 1 TB M.2 SSD | 16 in OLED 3K | 78 | 17.1 h (4.6 W) | 1.5 | no | M.2 SSD | $$$$ |
| 2024 | Pakard | Pakard OmniTome Ultra 14 | HP OmniBook Ultra 14 (2024) | Velocion Awayken AI 9 HX 375 | 4,198 | Velocion Radiance 890M | 6,088 | 32 GB, soldered | 1 TB M.2 SSD | 14 in OLED touch | 59 | 12.9 h (4.6 W) | 1.4 | yes | M.2 SSD | $$$$ |
| 2025 | Legendo | Legendo ThinkPack X1 Carbon | Lenovo ThinkPad X1 Carbon Gen 13 Aura Edition (2025) | Integra Centro Ultra c7 258V | 2,394 | Integra Arco 140V (8 Xe2) | 3,395 | 32 GB, in the package | 1 TB M.2 SSD | 14 in OLED | 57 | 14.7 h (3.9 W) | 0.98 | no | M.2 SSD | $$$$ |
| 2025 | Quince | Russet Air 13 Q4 | Apple MacBook Air M4 (2025) | Quince Q4 | 4,774 | Quince Q4 GPU (10 cores) | 4,140 | 16-32 GB, unified, in the package | SSD, soldered | 13.6 in Liquid Retina | 53.8 | 12.9 h (4.2 W) | 1.24 | no | nothing | $$$ |
| 2025 | MF | MF Realm Flow Z13 | ASUS ROG Flow Z13 (2025) | Velocion Awayken AI Max+ 395 | 9,446 | Velocion Radiance 8060S | 15,219 | 32-128 GB, soldered | M.2 SSD | 13.4 in touch 180 Hz | 70 | 11.2 h (6.3 W) | 1.2 | yes | M.2 SSD | $$$$ |
| 2025 | MF | MF Realm Strix Scar 18 | ASUS ROG Strix Scar 18 (2025) | Integra Centro Ultra c9 275HX | 6,896 | Envya Vertex RTX 5090 Laptop | 21,254 | 32-64 GB, SO-DIMM | M.2 SSD x2 | 18 in 240 Hz | 90 | 5.7 h (15.7 W) | 3.1 | no | RAM, SSDs | $$$$ |
| 2025 | Formwork | Formwork Notebook 13 (AI) | Framework Laptop 13 Ryzen AI 300 (2025) | Velocion Awayken AI 9 HX 370 | 4,198 | Velocion Radiance 890M | 6,088 | up to 96 GB, SO-DIMM | M.2 SSD | 13.5 in 3:2 | 61 | 13.4 h (4.6 W) | 1.3 | no | EVERYTHING | $$$ |
| 2025 | Quince | Russet Book Pro 14 Q5 | Apple MacBook Pro 14-inch M5 (2025) | Quince Q5 | 4,942 | Quince Q5 GPU (10 cores) | 4,915 | 16-32 GB, unified, in the package | SSD, soldered | 14.2 in mini-LED | 70 | 16.7 h (4.2 W) | 1.55 | no | nothing | $$$$ |
| 2026 | Quince | Russet Book Pro 16 Q5 Max | Apple MacBook Pro 16-inch M5 Max (2026) | Quince Q5 Max | 8,818 | Quince Q5 Max GPU (40 cores) | 19,661 | unified, in the package | SSD, soldered | 16.2 in mini-LED | 100 | 16.8 h (5.9 W) | 2.15 | no | nothing | $$$$ |
| 2026 | Dwell | Dwell XPZ 14 (Panther Lake) | A 2026 Panther Lake X9 notebook (several makers; Dell's XPS 14 relaunch was reported) | Integra Centro Ultra X9 388H | 3,624 | Integra Arco B390 (12 Xe3) | 6,636 | 32 GB, in the package | M.2 SSD | 14 in OLED | 70 | 16.0 h (4.4 W) | 1.3 | no | M.2 SSD | $$$$ |
| 2017 | Doodle | Doodle Pixelbook | Google Pixelbook (2017) | Integra Centro c5 7Y57 | 334 | Integra HD Graphics 615 | 274 | 8 GB, soldered | 128 GB eMMC | 12.3 in touch 2400x1600 | 41 | 12.8 h (3.2 W) | 1.11 | yes | nothing | $$$$ |
| 2019 | Dwell | Dwell Chromobook 3100 | Dell Chromebook 3100 (2019) | Integra Celer N3060 | 141 | Integra HD Graphics 400 | 82 | 4 GB, soldered | 32 GB eMMC | 11.6 in 1366x768 | 42 | 12.6 h (3.3 W) | 1.29 | no | nothing | $ |
| 2020 | Legendo | Legendo Flex 5 Chromobook | Lenovo IdeaPad Flex 5 Chromebook (2020) | Integra Celer 5205U | 441 | Integra UHD Graphics (12 EU) | 135 | 4 GB, soldered | 64 GB eMMC | 13.3 in touch 1920x1080 | 51 | 12.3 h (4.1 W) | 1.35 | yes | nothing | $$ |
| 2027 | Quince | Russet Book Pro 14 Q6 | Apple MacBook Pro M6 with OLED and touch (leaks, 2027) | Quince Q6 | 5,256 | Quince Q6 graphics | 6,500 | unified, in the package | SSD, soldered | 14 in OLED touch | 72 | 22.7 h (3.2 W) | 1.5 | yes | nothing | $$$$ |
| 2027 | Legendo | Legendo ThinkPack X1 Nova | A Nova Lake ThinkPad (extrapolated) | Integra Centro Ultra 400H (Nova Lake) | 7,104 | Integra Centro Ultra 400H graphics | 9,700 | 32 GB, soldered | M.2 SSD | 14 in OLED | 60 | 13.9 h (4.3 W) | 1 | no | M.2 SSD | $$$$ |
| 2027 | Formwork | Formwork Notebook 13 (Medusa) | A Framework with a Medusa Point board (extrapolated) | Velocion Awayken AI 500 (Medusa Point) | 4,458 | Velocion Awayken AI 500 graphics | 8,500 | up to 128 GB, SO-DIMM/CAMM | M.2 SSD | 13.5 in 3:2 | 61 | 17.6 h (3.5 W) | 1.3 | no | EVERYTHING | $$$ |
| 2028 | MF | MF Realm Strix Scar 18 (RTX 60) | A Nova Lake-HX with a Rubin laptop GPU (leaks and extrapolation) | Integra Centro Ultra 400H (Nova Lake) | 7,104 | Envya Vertex RTX 60 (Rubin) Laptop | 27,525 | 64 GB, SO-DIMM | M.2 SSD x2 | 18 in 240 Hz | 99 | 8.2 h (12.1 W) | 3.2 | no | RAM, SSDs | $$$$ |
| 2028 | Midsoft | Midsoft Surfaze Pro 12 | A Surface Pro on a Snapdragon X3 (extrapolated) | Snapdrake X3 Elite | 13,128 | Snapdrake X3 Elite graphics | 6,875 | 32 GB, soldered | removable M.2 | 13 in OLED touch | 55 | 13.5 h (4.1 W) | 0.85 | yes | SSD | $$$$ |
| 2029 | Dwell | Alienwarp m18 (Exa) | extrapolated | Integra Centro Ultra 500H (Razar Lake) | 9,427 | Envya Vertex RTX 70 (Noether) Laptop | 45,711 | 64 GB, SO-DIMM | M.2 SSD x3 | 18 in | 99 | 8.2 h (12.1 W) | 3.5 | no | RAM, SSDs | $$$$ |
| 2031 | Quince | Russet Air Q10 | extrapolated | Quince Q10 | 9,488 | Quince Q10 graphics | 15,869 | unified, in the package | SSD, soldered | 13.6 in | 56 | 17.6 h (3.2 W) | 1.1 | no | nothing | $$$ |
| 2032 | Midsoft | Midsoft Surfaze Laptop 8 | extrapolated | Snapdrake X7 Elite | 21,562 | Snapdrake X7 Elite graphics | 16,785 | 32-64 GB, soldered | removable M.2 | 15 in touch | 70 | 17.2 h (4.1 W) | 1.5 | yes | SSD | $$$$ |
| 2035 | Formwork | Formwork Notebook 13 (Exa) | extrapolated | Velocion Awayken AI 1000 (Griffin Point) | 13,728 | Velocion Awayken AI 1000 graphics | 50,664 | up to 256 GB, CAMM | M.2 SSD | 13.5 in | 65 | 18.7 h (3.5 W) | 1.2 | no | EVERYTHING | $$$ |
| 2037 | Legendo | Legio 9 | extrapolated | Integra Centro Ultra 900H (Delta Lake) | 26,493 | Envya Vertex RTX 110 (Meitner) Laptop | 354,632 | 128 GB, SO-DIMM/CAMM | M.2 SSD x3 | 17 in | 99 | 7.5 h (13.1 W) | 3 | no | RAM, SSDs | $$$$ |
| 2029 | Doodle | Doodle Pixelbook Exa | extrapolated | Integra Centro Ultra 500U (Razar Lake) | 3,523 | Integra Arco C390 (12 Xe) | 5,391 | 16 GB, soldered | 256 GB SSD, soldered | 13.5 in OLED touch | 50 | 17.6 h (2.8 W) | 1 | yes | nothing | $$$$ |
| 2033 | Pakard | Pakard Chromobook Exa 14 | extrapolated | Integra Centro 700U (Juniper Lake) | 3,339 | Integra Arco E340 (8 Xe) | 4,444 | 16 GB, soldered | 128 GB SSD, soldered | 14 in | 55 | 19.4 h (2.8 W) | 1.2 | no | nothing | $$ |

**The Chromobooks** are the small notebooks made for Doodle's ChromoOS
([Operating systems](operating-systems.md)): Doodle's own three and the plain ones of Pakard, Tokiba, Dwell and
Legendo. The Pixel and the Exa's Pixelbook have Doodle's light bar across the lid, in four colours; the others have the
system's round mark in the lid's corner. As in the real ones, everything in them is soldered, the memory is small and
the system goes on flash. Each has what its real one had, but for three, which take the nearest processor whose design
has a chip in the chain: the Pakard Chromobook 11 a Celer 847 in the place of a 32-bit ARM chip, the Tokiba Chromobook 2
a Celer 2955U in the place of a Bay Trail Celeron, and the Dwell Chromobook 3100 a Celer N3060 in the place of a Gemini
Lake one. The Exa's two are extrapolated: Integra's 15 W parts of 2029 and 2033, their graphics the Arcos' designs on
the processor's die.
