# New parts

The parts designed for the mod and not in the code yet, with their figures, from the approved catalogues. The
[Catalogue](catalogue.md) is generated from the code; each part below moves into it when the code declares it, and
leaves this page. The rules the figures come from are in [Hardware](hardware.md) and [Eras](eras.md): the Exa's parts
follow the real roadmaps where they exist (real codenames, leaked figures as estimates) and are extrapolated past them
at each category's real rate; every number is a first estimate, to be tuned in play.

## The Exa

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
| RDNA 5 and after | 4, then 5, 5, 6, 6, 7 | RDNA 5 is the UDNA merge with CDNA's matrix units; the factor starts above RDNA 3 and 4 (3). |
| NPUs (cards and in-processor) | none: 250 tokens per tick per INT8 TOPS | Approved rule. FP8 TFLOPS of a TPU or Trainium are taken as INT8 TOPS. |

### Processors: desktop

| Name | Stands for | Year | Socket | Cores (P + E) | Clock MHz (P / E) | SMT | Design (efficiency) | Chip | TDP W | Capacity | NPU TOPS | NPU AI power |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Integra Centro Ultra c5 4650K | Core Ultra 5 4650K (8P+12E+4LP-E) | 2027 | LGA 1954 | 8 + 12E | 3900 / 3100 | no | Nova Lake 4.30 / Arctic Wolf 3.20 | Nova Lake-S | 125 | 10,128 | 52 | 13,000 |
| Integra Centro Ultra c7 4870K | Core Ultra 7 4870K (14P+24E+4LP-E) | 2027 | LGA 1954 | 14 + 24E | 3700 / 3000 | no | Nova Lake 4.30 / Arctic Wolf 3.20 | Nova Lake-S | 150 | 18,126 | 63 | 15,750 |
| Integra Centro Ultra c9 4970K | Core Ultra 9 4970K (16P+32E+4LP-E) | 2027 | LGA 1954 | 16 + 32E | 3600 / 2900 | no | Nova Lake 4.30 / Arctic Wolf 3.20 | Nova Lake-S | 150 | 21,786 | 74 | 18,500 |
| Integra Centro Ultra c9 4990KX bLLC | Nova Lake-S with 288 MB bLLC (leak) | 2027 | LGA 1954 | 16 + 32E | 3500 / 2800 | no | Nova Lake 4.30 / Arctic Wolf 3.20 | Nova Lake-S | 175 | 21,101 | 74 | 18,500 |
| Integra Centro Ultra c7 5870K | Razor Lake-S (Core Ultra 500, extrapolated model) | 2029 | LGA 1954 | 16 + 32E | 3800 / 3000 | no | Razor Lake 4.60 / Razor Lake E 3.40 | Razor Lake-S | 150 | 24,243 | 128 | 32,000 |
| Integra Centro Ultra c9 5970K | Razor Lake-S flagship | 2029 | LGA 1954 | 20 + 44E | 3700 / 2900 | no | Razor Lake 4.60 / Razor Lake E 3.40 | Razor Lake-S | 150 | 30,970 | 150 | 37,500 |
| Integra Centro Ultra c9 5990KX bLLC | Razor Lake-S with big cache | 2029 | LGA 1954 | 20 + 44E | 3600 / 2800 | no | Razor Lake 4.60 / Razor Lake E 3.40 | Razor Lake-S | 175 | 30,003 | 150 | 37,500 |
| Integra Centro Ultra c7 6870K | Hammer Lake-S (Core Ultra 600) | 2031 | LGA 2178 | 20 + 36E | 3900 / 3100 | no | Hammer Lake 4.90 / Hammer Lake E 3.60 | Hammer Lake-S | 150 | 31,358 | 255 | 63,750 |
| Integra Centro Ultra c9 6970K | Hammer Lake-S flagship | 2031 | LGA 2178 | 24 + 48E | 3800 / 3000 | no | Hammer Lake 4.90 / Hammer Lake E 3.60 | Hammer Lake-S | 150 | 38,611 | 300 | 75,000 |
| Integra Centro Ultra c5 7650K | Juniper Lake-S (invented codename) | 2033 | LGA 2400 | 14 + 24E | 4100 / 3300 | no | Juniper Lake 5.20 / Juniper Lake E 3.85 | Juniper Lake-S | 125 | 24,136 | 315 | 78,750 |
| Integra Centro Ultra c9 7970K | Juniper Lake-S flagship | 2033 | LGA 2400 | 28 + 60E | 3900 / 3100 | no | Juniper Lake 5.20 / Juniper Lake E 3.85 | Juniper Lake-S | 150 | 51,358 | 450 | 112,500 |
| Integra Centro Ultra c9 8970K | Spruce Lake-S flagship (invented) | 2035 | LGA 2650 | 32 + 68E | 3950 / 3150 | no | Spruce Lake 5.45 / Spruce Lake E 4.05 | Spruce Lake-S | 150 | 62,256 | 600 | 150,000 |
| Integra Centro Ultra c5 8650K | Spruce Lake-S mid | 2035 | LGA 2650 | 16 + 28E | 4150 / 3350 | no | Spruce Lake 5.45 / Spruce Lake E 4.05 | Spruce Lake-S | 125 | 29,671 | 420 | 105,000 |
| Integra Centro Ultra c9 9970K | Larch Lake-S flagship (invented) | 2037 | LGA 2900 | 36 + 76E | 4000 / 3200 | no | Larch Lake 5.70 / Larch Lake E 4.25 | Larch Lake-S | 150 | 74,176 | 800 | 200,000 |
| Velocion Awayken 5 10600X | Ryzen 5 10600X-class, Zen 6 6-core (model extrapolated) | 2027 | AM5 | 6 | 4600 | yes | Way 6 4.50 | Olympic Ridge | 105 | 5,962 | 52 | 13,000 |
| Velocion Awayken 7 10800X3D | Zen 6 12-core X3D (leak) | 2027 | AM5 | 12 | 4300 | yes | Way 6 4.50 | Olympic Ridge | 120 | 11,146 | 63 | 15,750 |
| Velocion Awayken 9 10900X | Zen 6 12-core | 2027 | AM5 | 12 | 4500 | yes | Way 6 4.50 | Olympic Ridge | 120 | 11,664 | 63 | 15,750 |
| Velocion Awayken 9 10950X | Zen 6 16-core (8+8 per leak) | 2027 | AM5 | 16 | 4400 | yes | Way 6 4.50 | Olympic Ridge | 170 | 15,206 | 74 | 18,500 |
| Velocion Awayken 9 10990X3D | Zen 6 24-core (12+12) | 2027 | AM5 | 24 | 4100 | yes | Way 6 4.50 | Olympic Ridge | 170 | 21,254 | 74 | 18,500 |
| Velocion Awayken 7 11700X | Zen 7 desktop (invented codename Cascade Ridge) | 2029 | AM6 | 12 | 4700 | yes | Way 7 4.85 | Cascade Ridge | 105 | 13,130 | 128 | 32,000 |
| Velocion Awayken 9 11900X | Zen 7 16-core | 2029 | AM6 | 16 | 4600 | yes | Way 7 4.85 | Cascade Ridge | 120 | 17,134 | 150 | 37,500 |
| Velocion Awayken 9 11990X3D | Zen 7 32-core (2 x 16) | 2029 | AM6 | 32 | 4200 | yes | Way 7 4.85 | Cascade Ridge | 170 | 31,288 | 150 | 37,500 |
| Velocion Awayken 7 12700X | Zen 8 desktop (invented, Aurora Ridge) | 2031 | AM6 | 16 | 4800 | yes | Way 8 5.20 | Aurora Ridge | 105 | 19,169 | 255 | 63,750 |
| Velocion Awayken 9 12990X3D | Zen 8 40-core | 2031 | AM6 | 40 | 4200 | yes | Way 8 5.20 | Aurora Ridge | 170 | 41,933 | 300 | 75,000 |
| Velocion Awayken 9 13990X | Zen 9 48-core (Teton Ridge) | 2033 | AM7 | 48 | 4200 | yes | Way 9 5.50 | Teton Ridge | 170 | 53,222 | 450 | 112,500 |
| Velocion Awayken 7 13700X | Zen 9 24-core | 2033 | AM7 | 24 | 4900 | yes | Way 9 5.50 | Teton Ridge | 105 | 31,046 | 382 | 95,500 |
| Velocion Awayken 9 14990X | Zen 10 56-core (Denali Ridge) | 2035 | AM7 | 56 | 4250 | yes | Way 10 5.80 | Denali Ridge | 170 | 66,259 | 600 | 150,000 |
| Velocion Awayken 9 15990X | Zen 11 64-core (Rainier Ridge) | 2037 | AM8 | 64 | 4300 | yes | Way 11 6.05 | Rainier Ridge | 170 | 79,918 | 800 | 200,000 |

### Processors: workstation and high-end desktop

| Name | Stands for | Year | Socket | Cores (P + E) | Clock MHz (P / E) | SMT | Design (efficiency) | Chip | TDP W | Capacity | NPU TOPS | NPU AI power |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Velocion Threadkiller 10970X | Zen 6 workstation, 48-core (invented model) | 2027 | sTR5 | 48 | 3700 | yes | Way 6 4.50 | Zen 6 Threadripper (name not public) | 350 | 38,362 | 63 | 15,750 |
| Velocion Threadkiller 10990X | Zen 6 workstation, 96-core | 2027 | sTR5 | 96 | 3300 | yes | Way 6 4.50 | Zen 6 Threadripper | 350 | 68,429 | 74 | 18,500 |
| Velocion Threadkiller 10995WX | Zen 6 workstation, 144-core | 2027 | sTR5 | 144 | 2700 | yes | Way 6 4.50 | Zen 6 Threadripper | 400 | 83,981 | 74 | 18,500 |
| Velocion Threadkiller 11990X | Zen 7 workstation, 128-core | 2029 | sTR6 | 128 | 3300 | yes | Way 7 4.85 | Zen 7 Threadripper | 400 | 98,335 | 128 | 32,000 |
| Velocion Threadkiller 11995WX | Zen 7 workstation, 192-core | 2029 | sTR6 | 192 | 2800 | yes | Way 7 4.85 | Zen 7 Threadripper | 450 | 125,153 | 150 | 37,500 |
| Velocion Threadkiller 12995WX | Zen 8 workstation, 256-core | 2031 | sTR6 | 256 | 2900 | yes | Way 8 5.20 | Zen 8 Threadripper | 450 | 185,303 | 300 | 75,000 |
| Velocion Threadkiller 13995WX | Zen 9 workstation, 320-core | 2033 | sTR7 | 320 | 3000 | yes | Way 9 5.50 | Zen 9 Threadripper | 500 | 253,440 | 450 | 112,500 |
| Integra Servo w9 5990X (Diamond Rapids-WS) | Xeon W on Diamond Rapids (invented SKU) | 2028 | LGA 9324 | 96 | 2600 | no | Diamond Rapids 4.00 | Diamond Rapids-WS | 400 | 39,936 | 85 | 21,250 |
| Integra Servo w9 5995X (Diamond Rapids-WS) | Xeon W, 128-core | 2028 | LGA 9324 | 128 | 2400 | no | Diamond Rapids 4.00 | Diamond Rapids-WS | 450 | 49,152 | 100 | 25,000 |
| Integra Servo w9 6995X (Coral Rapids-WS) | Xeon W on Coral Rapids, SMT returns (rumour) | 2030 | LGA 9324 | 160 | 2700 | yes | Coral Rapids 4.30 | Coral Rapids-WS | 450 | 89,165 | 210 | 52,500 |
| Integra Servo w9 8995X (Topaz Rapids-WS) | Xeon W, invented | 2034 | LGA 10500 | 256 | 3000 | yes | Topaz Rapids 4.90 | Topaz Rapids-WS | 500 | 180,634 | 520 | 130,000 |

### Processors: servers

| Name | Stands for | Year | Socket | Cores (P + E) | Clock MHz (P / E) | SMT | Design (efficiency) | Chip | TDP W | Capacity | NPU TOPS | NPU AI power |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Integra Servo Plata 6+ 288E | Xeon 6+ Clearwater Forest, 288 E-cores | 2027 | LGA 7529 | 288 | 2000 | no | Darkmont 3.10 | Clearwater Forest | 450 | 71,424 | 18 | 4,500 |
| Integra Servo Plata 6+ 144E | Clearwater Forest, 144 E-cores | 2027 | LGA 7529 | 144 | 2300 | no | Darkmont 3.10 | Clearwater Forest | 300 | 41,069 | 18 | 4,500 |
| Integra Servo Platina 7256 | Diamond Rapids, 256 P-cores (leak) | 2027 | LGA 9324 | 256 | 2300 | no | Diamond Rapids 4.00 | Diamond Rapids | 650 | 94,208 | 18 | 4,500 |
| Integra Servo Platina 7192 | Diamond Rapids, 192 cores (Intel's figure) | 2027 | LGA 9324 | 192 | 2400 | no | Diamond Rapids 4.00 | Diamond Rapids | 500 | 73,728 | 18 | 4,500 |
| Integra Servo Oro 7128 | Diamond Rapids, 128 cores | 2027 | LGA 9324 | 128 | 2800 | no | Diamond Rapids 4.00 | Diamond Rapids | 400 | 57,344 | 18 | 4,500 |
| Integra Servo Plata 7064 | Diamond Rapids, 64 cores | 2027 | LGA 9324 | 64 | 3200 | no | Diamond Rapids 4.00 | Diamond Rapids | 300 | 32,768 | 18 | 4,500 |
| Integra Servo Bronzo 7032F | Diamond Rapids, 32 cores, high clock | 2027 | LGA 9324 | 32 | 3800 | no | Diamond Rapids 4.00 | Diamond Rapids | 270 | 19,456 | 18 | 4,500 |
| Velocion Epic 9996 | EPYC 9996 Venice, 256 Zen 6c cores | 2027 | SP7 | 256 | 2550 | yes | Way 6 4.50 | Venice | 600 | 141,005 | 18 | 4,500 |
| Velocion Epic 9846 | EPYC 9846 Venice, 168 cores | 2027 | SP7 | 168 | 2850 | yes | Way 6 4.50 | Venice | 500 | 103,421 | 18 | 4,500 |
| Velocion Epic 9756 | Venice, 128 Zen 6 cores (invented SKU) | 2027 | SP7 | 128 | 2700 | yes | Way 6 4.50 | Venice | 500 | 74,650 | 18 | 4,500 |
| Velocion Epic 9656 | Venice, 96 cores | 2027 | SP7 | 96 | 3100 | yes | Way 6 4.50 | Venice | 400 | 64,282 | 18 | 4,500 |
| Velocion Epic 9476F | Venice, 48 cores, high clock | 2027 | SP7 | 48 | 3900 | yes | Way 6 4.50 | Venice | 360 | 40,435 | 18 | 4,500 |
| Velocion Epic 9176F | Venice, 16 cores, high clock | 2027 | SP7 | 16 | 4700 | yes | Way 6 4.50 | Venice | 320 | 16,243 | 18 | 4,500 |
| Velocion Epic 9876X | Venice-X, 96 cores with stacked cache | 2027 | SP7 | 96 | 3000 | yes | Way 6 4.50 | Venice-X | 400 | 62,208 | 18 | 4,500 |
| Velocion Epic 9997 | Zen 7 Florence, 384 cores (extrapolated) | 2028 | SP7 | 384 | 2500 | yes | Way 7 4.85 | Florence | 700 | 223,488 | 25 | 6,250 |
| Velocion Epic 9957 | Florence, 192 cores | 2028 | SP7 | 192 | 3000 | yes | Way 7 4.85 | Florence | 500 | 134,093 | 25 | 6,250 |
| Velocion Epic 9737F | Florence, 64 cores, high clock | 2028 | SP7 | 64 | 4100 | yes | Way 7 4.85 | Florence | 400 | 61,087 | 25 | 6,250 |
| Integra Servo Platina 8320 | Coral Rapids, 320 cores with SMT (rumour) | 2028 | LGA 9324 | 320 | 2300 | yes | Coral Rapids 4.30 | Coral Rapids | 700 | 151,910 | 25 | 6,250 |
| Integra Servo Oro 8128 | Coral Rapids, 128 cores | 2028 | LGA 9324 | 128 | 3000 | yes | Coral Rapids 4.30 | Coral Rapids | 400 | 79,258 | 25 | 6,250 |
| Velocion Epic 9998 | Zen 8 Ravenna, 512 cores (extrapolated) | 2030 | SP8 | 512 | 2400 | yes | Way 8 5.20 | Ravenna | 800 | 306,708 | 52 | 13,000 |
| Velocion Epic 9958 | Ravenna, 256 cores | 2030 | SP8 | 256 | 3000 | yes | Way 8 5.20 | Ravenna | 600 | 191,693 | 52 | 13,000 |
| Integra Servo Platina 9400 | Ruby Rapids (invented), 400 cores | 2030 | LGA 10200 | 400 | 2500 | yes | Ruby Rapids 4.60 | Ruby Rapids | 800 | 220,800 | 52 | 13,000 |
| Integra Servo Platina 9576E | Cedar Forest (invented), 576 E-cores | 2029 | LGA 10200 | 576 | 2000 | no | Cedar Forest 3.35 | Cedar Forest | 500 | 154,368 | 38 | 9,500 |
| Velocion Epic 9999 | Zen 9 Verona (invented), 640 cores | 2032 | SP8 | 640 | 2500 | yes | Way 9 5.50 | Verona | 900 | 422,400 | 92 | 23,000 |
| Velocion Epic 10996 | Zen 10 Padua (invented), 768 cores | 2034 | SP9 | 768 | 2600 | yes | Way 10 5.80 | Padua | 1000 | 555,909 | 130 | 32,500 |
| Integra Servo Platina 11640 | Opal Rapids (invented), 640 cores | 2034 | LGA 11000 | 640 | 2800 | yes | Opal Rapids 5.15 | Opal Rapids | 1000 | 442,982 | 130 | 32,500 |
| Velocion Epic 11996 | Zen 11 Bologna (invented), 896 cores | 2036 | SP9 | 896 | 2700 | yes | Way 11 6.05 | Bologna | 1100 | 702,536 | 175 | 43,750 |

### Graphics cards

| Name | Stands for | Year | Slot | Cores | VRAM | W | Design (efficiency) | Chip | Clock MHz | Power | Matrix factor | AI power |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Envya Vertex RTX 6090 | GeForce RTX 6090 (GR202, 192 SM) | 2027 | PCIe 5.0 | 24,576 | 32 GB | 600 | Rubin 1.35 | GR202 | 2200 | 72,991 | 3 | 218,973 |
| Envya Vertex RTX 6080 | RTX 6080 (GR203) | 2027 | PCIe 5.0 | 15,360 | 24 GB | 380 | Rubin 1.35 | GR203 | 2250 | 46,656 | 3 | 139,968 |
| Envya Vertex RTX 6070 | RTX 6070 (GR204) | 2027 | PCIe 5.0 | 7,680 | 18 GB | 250 | Rubin 1.35 | GR204 | 2300 | 23,846 | 3 | 71,538 |
| Envya Vertex RTX 6060 | RTX 6060 (GR206) | 2027 | PCIe 5.0 | 4,608 | 12 GB | 150 | Rubin 1.35 | GR206 | 2400 | 14,930 | 3 | 44,790 |
| Envya Vertex RTX 7090 | Feynman consumer flagship | 2029 | PCIe 6.0 | 39,168 | 48 GB | 600 | Feynman 1.35 | GF202 | 2300 | 121,617 | 4 | 486,468 |
| Envya Vertex RTX 7070 | Feynman consumer upper mid | 2029 | PCIe 6.0 | 10,496 | 24 GB | 275 | Feynman 1.35 | GF204 | 2400 | 34,007 | 4 | 136,028 |
| Envya Vertex RTX 7060 | Feynman consumer mid | 2029 | PCIe 6.0 | 4,992 | 16 GB | 170 | Feynman 1.35 | GF206 | 2500 | 16,848 | 4 | 67,392 |
| Envya Vertex RTX 8090 | Dirac consumer flagship (invented) | 2031 | PCIe 6.0 | 62,336 | 64 GB | 650 | Dirac 1.35 | GD202 | 2400 | 201,969 | 4 | 807,876 |
| Envya Vertex RTX 8070 | Dirac upper mid | 2031 | PCIe 6.0 | 16,768 | 32 GB | 300 | Dirac 1.35 | GD204 | 2500 | 56,592 | 4 | 226,368 |
| Envya Vertex RTX 9090 | Noether consumer flagship (invented) | 2033 | PCIe 7.0 | 80,768 | 96 GB | 700 | Noether 1.35 | GN202 | 2450 | 267,140 | 5 | 1,335,700 |
| Envya Vertex RTX 10090 | Planck consumer flagship (invented) | 2035 | PCIe 7.0 | 104,704 | 96 GB | 700 | Planck 1.35 | GP202 | 2500 | 353,376 | 5 | 1,766,880 |
| Envya Vertex RTX 11090 | Born consumer flagship (invented) | 2037 | PCIe 8.0 | 135,808 | 128 GB | 700 | Born 1.35 | GB202 | 2550 | 467,519 | 6 | 2,805,114 |
| Velocion Radiance RX 10900 XT | RDNA 5 flagship (AT0, 154 CU, 36 GB, 384-bit) | 2027 | PCIe 5.0 | 9,856 | 36 GB | 450 | RDNA 5 2.20 | AT0 | 2400 | 52,040 | 4 | 208,160 |
| Velocion Radiance RX 10700 XT | RDNA 5 mid (AT2) | 2027 | PCIe 5.0 | 6,144 | 24 GB | 320 | RDNA 5 2.20 | AT2 | 2500 | 33,792 | 4 | 135,168 |
| Velocion Radiance RX 10600 XT | RDNA 5 entry (AT3/AT4) | 2027 | PCIe 5.0 | 3,072 | 16 GB | 180 | RDNA 5 2.20 | AT3 | 2700 | 18,248 | 4 | 72,992 |
| Velocion Radiance RX 11900 XT | RDNA 6 flagship | 2029 | PCIe 6.0 | 15,232 | 48 GB | 450 | RDNA 6 2.30 | AT0-6 | 2500 | 87,584 | 5 | 437,920 |
| Velocion Radiance RX 11700 XT | RDNA 6 mid | 2029 | PCIe 6.0 | 4,416 | 24 GB | 320 | RDNA 6 2.30 | AT2-6 | 2600 | 26,408 | 5 | 132,040 |
| Velocion Radiance RX 12900 XT | RDNA 7 flagship | 2031 | PCIe 6.0 | 23,296 | 64 GB | 500 | RDNA 7 2.40 | AT0-7 | 2600 | 145,367 | 5 | 726,835 |
| Velocion Radiance RX 13900 XT | RDNA 8 flagship | 2033 | PCIe 7.0 | 29,056 | 96 GB | 550 | RDNA 8 2.50 | AT0-8 | 2650 | 192,496 | 6 | 1,154,976 |
| Velocion Radiance RX 14900 XT | RDNA 9 flagship | 2035 | PCIe 7.0 | 36,288 | 96 GB | 600 | RDNA 9 2.60 | AT0-9 | 2700 | 254,742 | 6 | 1,528,452 |
| Velocion Radiance RX 15900 XT | RDNA 10 flagship | 2037 | PCIe 8.0 | 45,312 | 128 GB | 650 | RDNA 10 2.70 | AT0-10 | 2750 | 336,442 | 7 | 2,355,094 |

### Compute cards

| Name | Stands for | Year | Slot | Cores | HBM | W | Design (eff.) | Chip | Clock MHz | Power | Dense FP16 TFLOPS | Matrix factor | AI power | Link |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Envya Tessera B200 | NVIDIA B200 (Blackwell, 2024-25) | 2025 | PCIe 5.0 | 20,480 | 192 GB | 1,000 | Blackwell 1.35 | GB100 | 1665 | 46,034 | 2,250 | 23 | 1,058,782 | EVLink 5 |
| Envya Tessera B300 | NVIDIA B300 (Blackwell Ultra, 2025) | 2025 | PCIe 5.0 | 20,480 | 288 GB | 1,100 | Blackwell 1.35 | GB110 | 1665 | 46,034 | 2,250 | 23 | 1,058,782 | EVLink 5 |
| Velocion Radiance MI355X | AMD Instinct MI355X (CDNA 4, 2025) | 2025 | PCIe 5.0 | 16,384 | 288 GB | 1,400 | CDNA 4 1.35 | MI355 | 2400 | 53,084 | 2,500 | 23 | 1,220,932 | Infinity Fabric |
| Envya Tessera R200 | NVIDIA Vera Rubin GPU (two reticle dies, 288 GB HBM4, 22 TB/s) | 2027 | PCIe 6.0 | 28,672 | 288 GB | 1,800 | Rubin 1.35 | GR100 | 1800 | 69,673 | 4,000 | 28 | 1,950,844 | EVLink 6 |
| Envya Tessera R300 | NVIDIA Rubin Ultra (four reticle dies, 1 TB HBM4E) | 2027 | PCIe 6.0 | 57,344 | 1,024 GB | 3,600 | Rubin 1.35 | GR300 | 1800 | 139,346 | 8,000 | 28 | 3,901,688 | EVLink 7 |
| Velocion Radiance MI455X | AMD Instinct MI455X (CDNA 5, 432 GB HBM4) | 2027 | PCIe 6.0 | 24,576 | 432 GB | 2,300 | CDNA 5 1.35 | MI455 | 2400 | 79,626 | 5,030 | 30 | 2,388,780 | UALink / Infinity Fabric |
| Velocion Radiance MI500X | AMD Instinct MI500 (HBM4E, with Verano) | 2027 | PCIe 7.0 | 31,488 | 576 GB | 2,600 | CDNA 6 1.35 | MI500 | 2500 | 106,272 | 8,050 | 36 | 3,825,792 | UALink |
| Envya Tessera F200 | NVIDIA Feynman (3D die stacking, custom HBM, with Rosa CPU) | 2028 | PCIe 7.0 | 72,448 | 1,536 GB | 4,200 | Feynman 1.35 | GF100 | 1850 | 180,939 | 12,000 | 32 | 5,790,048 | EVLink 8 |
| Velocion Radiance MI600X | AMD Instinct MI600 (Helios 600) | 2028 | PCIe 7.0 | 38,272 | 768 GB | 3,000 | CDNA 7 1.35 | MI600 | 2500 | 129,168 | 12,075 | 45 | 5,812,560 | UALink |
| Velocion Radiance MI700X | AMD Instinct MI700 (invented) | 2029 | PCIe 7.0 | 46,592 | 1,024 GB | 3,400 | CDNA 8 1.35 | MI700 | 2550 | 160,393 | 17,500 | 52 | 8,340,436 | UALink |
| Envya Tessera D200 | Dirac (invented scientist name) | 2030 | PCIe 7.0 | 117,888 | 2,304 GB | 4,800 | Dirac 1.35 | GD100 | 1900 | 302,383 | 23,500 | 37 | 11,188,171 | EVLink 9 |
| Velocion Radiance MI800X | AMD Instinct MI800 (invented) | 2030 | PCIe 7.0 | 55,296 | 1,280 GB | 3,600 | CDNA 9 1.35 | MI800 | 2600 | 194,089 | 24,500 | 61 | 11,839,429 | UALink |
| Velocion Radiance MI900X | AMD Instinct MI900 (invented) | 2031 | PCIe 8.0 | 63,488 | 1,536 GB | 3,800 | CDNA 10 1.35 | MI900 | 2600 | 222,843 | 33,000 | 71 | 15,821,853 | UALink |
| Envya Tessera N200 | Noether (invented) | 2032 | PCIe 8.0 | 169,728 | 3,584 GB | 5,200 | Noether 1.35 | GN100 | 2000 | 458,266 | 39,750 | 42 | 19,247,172 | EVLink 10 |
| Velocion Radiance MI1000X | AMD Instinct MI1000 (invented) | 2033 | PCIe 8.0 | 84,992 | 2,048 GB | 4,000 | CDNA 11 1.35 | MI1000 | 2650 | 304,059 | 55,700 | 88 | 26,757,192 | UALink |
| Envya Tessera P200 | Planck (invented) | 2034 | PCIe 8.0 | 252,416 | 6,144 GB | 5,600 | Planck 1.35 | GP100 | 2050 | 698,561 | 62,100 | 43 | 30,038,123 | EVLink 11 |
| Velocion Radiance MI1100X | AMD Instinct MI1100 (invented) | 2035 | PCIe 8.0 | 118,784 | 2,560 GB | 4,200 | CDNA 12 1.35 | MI1100 | 2700 | 432,968 | 86,800 | 96 | 41,564,928 | UALink |
| Envya Tessera BN200 | Born (invented) | 2036 | PCIe 8.0 | 341,760 | 8,192 GB | 6,000 | Born 1.35 | GBN100 | 2100 | 968,890 | 89,400 | 44 | 42,631,160 | EVLink 12 |
| Velocion Radiance MI1200X | AMD Instinct MI1200 (invented) | 2037 | PCIe 8.0 | 146,432 | 3,072 GB | 4,400 | CDNA 13 1.35 | MI1200 | 2750 | 543,629 | 125,000 | 110 | 59,799,190 | UALink |

### Neural processor cards

| Name | Stands for | Year | Slot | INT8-equivalent TOPS | Memory | W | AI power (250 per TOPS) |
| --- | --- | --- | --- | --- | --- | --- | --- |
| Doodle TPX 7 Ironwood | Google TPU v7 Ironwood | 2026 | PCIe 6.0 | 4,614 | 192 GB | 1000 | 1,153,500 |
| Doodle TPX 8t Sunfish | Google TPU 8t (training), late 2027 | 2027 | PCIe 6.0 | 9,200 | 288 GB | 1100 | 2,300,000 |
| Doodle TPX 8i Zebrafish | Google TPU 8i (inference), late 2027 | 2027 | PCIe 6.0 | 6,000 | 288 GB | 800 | 1,500,000 |
| Amazone Trainium 3 | AWS Trainium 3 | 2026 | PCIe 6.0 | 2,520 | 144 GB | 700 | 630,000 |
| Amazone Trainium 4 | AWS Trainium 4, 2H 2027 | 2027 | PCIe 6.0 | 7,500 | 288 GB | 900 | 1,875,000 |
| Midsoft Maia 200 | Microsoft Maia 200 | 2026 | PCIe 6.0 | 5,000 | 216 GB | 900 | 1,250,000 |
| Doodle TPX 9 | Google TPU, invented generation | 2029 | PCIe 7.0 | 21,000 | 576 GB | 1300 | 5,250,000 |
| Amazone Trainium 5 | AWS Trainium 5, invented | 2029 | PCIe 7.0 | 20,000 | 576 GB | 1200 | 5,000,000 |
| Doodle TPX 10 | Google TPU, invented generation | 2031 | PCIe 8.0 | 55,000 | 1152 GB | 1600 | 13,750,000 |

### Memory

| Name | Stands for | Year | Generation | Buffer | Size | W |
| --- | --- | --- | --- | --- | --- | --- |
| Stratix Layer DDR5-49152 | 48 GB DDR5 non-binary module | 2027 | DDR5 | 12,288 items | 48 GB | 14 |
| Stratix Layer DDR5-98304 | 96 GB DDR5 | 2027 | DDR5 | 24,576 items | 96 GB | 16 |
| Stratix Layer DDR5-262144 RDIMM | 256 GB DDR5 RDIMM | 2027 | DDR5 | 65,536 items | 256 GB | 24 |
| Stratix Layer DDR5-MR12800 MRDIMM | 128 GB MRDIMM DDR5-12800 (Venice) | 2027 | DDR5 | 32,768 items | 128 GB | 28 |
| Stratix Layer DDR5-524288 RDIMM | 512 GB 3DS DDR5 RDIMM | 2028 | DDR5 | 131,072 items | 512 GB | 30 |
| Stratix Layer DDR6-65536 | 64 GB DDR6 UDIMM (JEDEC draft, 12.8 GT/s) | 2029 | DDR6 | 16,384 items | 64 GB | 14 |
| Stratix Layer DDR6-131072 | 128 GB DDR6 | 2029 | DDR6 | 32,768 items | 128 GB | 18 |
| Stratix Layer DDR6-262144 RDIMM | 256 GB DDR6 RDIMM | 2029 | DDR6 | 65,536 items | 256 GB | 26 |
| Stratix Layer DDR6-524288 RDIMM | 512 GB DDR6 RDIMM | 2031 | DDR6 | 131,072 items | 512 GB | 32 |
| Stratix Layer DDR6-1048576 RDIMM | 1 TB DDR6 RDIMM | 2034 | DDR6 | 262,144 items | 1024 GB | 40 |
| Stratix Layer DDR6-2097152 RDIMM | 2 TB DDR6 RDIMM | 2037 | DDR6 | 524,288 items | 2048 GB | 48 |
| Stratix Layer DDR6-PIM 131072 | 128 GB DDR6-PIM (processing in memory) | 2030 | DDR6 | 32,768 items | 128 GB | 30 |
| Stratix Layer DDR6-PIM 524288 | 512 GB DDR6-PIM | 2034 | DDR6 | 131,072 items | 512 GB | 44 |
| Stratix Layer CXL DDR5-262144 (E3.S) | 256 GB CXL memory expander | 2027 | DDR5 | 65,536 items | 256 GB | 25 |
| Stratix Layer CXL DDR6-1048576 (E3.S) | 1 TB CXL expander | 2032 | DDR6 | 262,144 items | 1024 GB | 38 |

### Motherboards

| Name | Stands for | Year | Form | Socket | CPUs | Memory | RAM slots | Slots | Disk slots | Slot groups |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| MF ATX Exa Motherboard (LGA 1954) | Z990 / Z970 class for Nova Lake-S | 2027 | ATX | LGA 1954 | 1 | DDR5 | 4 | 4 | 4 | 1x x16 slot, x16 wired, PCIe 5.0 (pair P1)1x x16 slot, x8 wired, PCIe 5.0 (pair P1)1x x16 slot, x4 wired, PCIe 4.01x x1 slot, x1 wired, PCIe 4.0 |
| MF ATX Exa Motherboard (AM5) | X870E, the board AMD's documents say takes Zen 6 | 2027 | ATX | AM5 | 1 | DDR5 | 4 | 4 | 4 | 1x x16 slot, x16 wired, PCIe 5.0 (pair P1)1x x16 slot, x8 wired, PCIe 5.0 (pair P1)1x x16 slot, x4 wired, PCIe 4.01x x1 slot, x1 wired, PCIe 4.0 |
| MF ATX Exa Motherboard (AM6) | extrapolated (X1170E class); first consumer PCIe 6.0 | 2029 | ATX | AM6 | 1 | DDR6 | 4 | 4 | 4 | 1x x16 slot, x16 wired, PCIe 6.0 (pair P1)1x x16 slot, x8 wired, PCIe 6.0 (pair P1)1x x16 slot, x4 wired, PCIe 5.01x x1 slot, x1 wired, PCIe 5.0 |
| MF ATX Exa Motherboard (LGA 2178) | extrapolated | 2031 | ATX | LGA 2178 | 1 | DDR6 | 4 | 4 | 4 | 1x x16 slot, x16 wired, PCIe 6.0 (pair P1)1x x16 slot, x8 wired, PCIe 6.0 (pair P1)1x x16 slot, x4 wired, PCIe 5.01x x1 slot, x1 wired, PCIe 5.0 |
| MF ATX Exa Motherboard (LGA 2400) | extrapolated | 2033 | ATX | LGA 2400 | 1 | DDR6 | 4 | 4 | 4 | 1x x16 slot, x16 wired, PCIe 7.0 (pair P1)1x x16 slot, x8 wired, PCIe 7.0 (pair P1)1x x16 slot, x4 wired, PCIe 6.01x x1 slot, x1 wired, PCIe 6.0 |
| MF ATX Exa Motherboard (AM7) | extrapolated | 2033 | ATX | AM7 | 1 | DDR6 | 4 | 4 | 4 | 1x x16 slot, x16 wired, PCIe 7.0 (pair P1)1x x16 slot, x8 wired, PCIe 7.0 (pair P1)1x x16 slot, x4 wired, PCIe 6.01x x1 slot, x1 wired, PCIe 6.0 |
| MF ATX Exa Motherboard (LGA 2650) | extrapolated | 2035 | ATX | LGA 2650 | 1 | DDR6 | 4 | 4 | 4 | 1x x16 slot, x16 wired, PCIe 7.0 (pair P1)1x x16 slot, x8 wired, PCIe 7.0 (pair P1)1x x16 slot, x4 wired, PCIe 6.01x x1 slot, x1 wired, PCIe 6.0 |
| MF ATX Exa Motherboard (LGA 2900) | extrapolated; first desktop PCIe 8.0 | 2037 | ATX | LGA 2900 | 1 | DDR6 | 4 | 4 | 4 | 1x x16 slot, x16 wired, PCIe 8.0 (pair P1)1x x16 slot, x8 wired, PCIe 8.0 (pair P1)1x x16 slot, x4 wired, PCIe 7.01x x1 slot, x1 wired, PCIe 7.0 |
| MF ATX Exa Motherboard (AM8) | extrapolated | 2037 | ATX | AM8 | 1 | DDR6 | 4 | 4 | 4 | 1x x16 slot, x16 wired, PCIe 8.0 (pair P1)1x x16 slot, x8 wired, PCIe 8.0 (pair P1)1x x16 slot, x4 wired, PCIe 7.01x x1 slot, x1 wired, PCIe 7.0 |
| MF EATX Exa WS Motherboard (sTR5) | TRX50 successor (assumed to keep sTR5) | 2027 | EATX | sTR5 | 1 | DDR5 | 8 | 7 | 6 | 3x x16 slot, x16 wired, PCIe 5.02x x16 slot, x8 wired, PCIe 5.0 (pair P1)1x x8 slot, x8 wired, PCIe 5.01x x4 slot, x4 wired, PCIe 4.0 |
| MF EATX Exa WS Motherboard (LGA 9324) | W-class workstation platform on the Diamond Rapids socket (invented) | 2028 | EATX | LGA 9324 | 1 | DDR5 | 8 | 7 | 6 | 3x x16 slot, x16 wired, PCIe 6.02x x16 slot, x8 wired, PCIe 6.0 (pair P1)1x x8 slot, x8 wired, PCIe 6.01x x4 slot, x4 wired, PCIe 5.0 |
| MF EATX Exa WS Motherboard (sTR6) | extrapolated | 2029 | EATX | sTR6 | 1 | DDR6 | 8 | 7 | 6 | 3x x16 slot, x16 wired, PCIe 7.02x x16 slot, x8 wired, PCIe 7.0 (pair P1)1x x8 slot, x8 wired, PCIe 7.01x x4 slot, x4 wired, PCIe 6.0 |
| MF EATX Exa WS Motherboard (sTR7) | extrapolated | 2033 | EATX | sTR7 | 1 | DDR6 | 8 | 7 | 6 | 3x x16 slot, x16 wired, PCIe 8.02x x16 slot, x8 wired, PCIe 8.0 (pair P1)1x x8 slot, x8 wired, PCIe 8.01x x4 slot, x4 wired, PCIe 7.0 |
| MF EATX Exa WS Motherboard (LGA 10500) | extrapolated | 2034 | EATX | LGA 10500 | 1 | DDR6 | 8 | 7 | 6 | 3x x16 slot, x16 wired, PCIe 8.02x x16 slot, x8 wired, PCIe 8.0 (pair P1)1x x8 slot, x8 wired, PCIe 8.01x x4 slot, x4 wired, PCIe 7.0 |
| MF EATX Exa WS Motherboard (2x SP7) | SP7 in a workstation | 2027 | EATX | SP7 | 2 | DDR5 | 16 | 7 | 6 | 3x x16 slot, x16 wired, PCIe 6.02x x16 slot, x8 wired, PCIe 6.0 (pair P1)1x x8 slot, x8 wired, PCIe 6.01x x4 slot, x4 wired, PCIe 5.0 |
| MF EATX Exa WS Motherboard (2x LGA 9324) | two Diamond Rapids | 2027 | EATX | LGA 9324 | 2 | DDR5 | 16 | 7 | 6 | 3x x16 slot, x16 wired, PCIe 6.02x x16 slot, x8 wired, PCIe 6.0 (pair P1)1x x8 slot, x8 wired, PCIe 6.01x x4 slot, x4 wired, PCIe 5.0 |
| MF EEB-A Exa Server Board (2x SP7) | Venice SP7: 16 DDR5 channels a socket, PCIe 6.0 (128 lanes, 160 in 2P) | 2027 | EEB | SP7 | 2 | DDR5 | 32 | 6 | 8 | 4x x16 slot, x16 wired, PCIe 6.02x x8 slot, x8 wired, PCIe 6.0 |
| MF EEB-A Exa Server Board (2x LGA 9324) | Diamond Rapids: 16 DDR5 channels, 128 PCIe 6.0 lanes | 2027 | EEB | LGA 9324 | 2 | DDR5 | 32 | 6 | 8 | 4x x16 slot, x16 wired, PCIe 6.02x x8 slot, x8 wired, PCIe 6.0 |
| MF EEB-A Exa Server Board (2x LGA 7529) | Clearwater Forest platform | 2027 | EEB | LGA 7529 | 2 | DDR5 | 24 | 6 | 8 | 4x x16 slot, x16 wired, PCIe 5.02x x8 slot, x8 wired, PCIe 5.0 |
| MF EEB-A Exa Server Board (2x SP8) | extrapolated, Ravenna | 2030 | EEB | SP8 | 2 | DDR6 | 32 | 6 | 8 | 4x x16 slot, x16 wired, PCIe 7.02x x8 slot, x8 wired, PCIe 7.0 |
| MF EEB-A Exa Server Board (2x LGA 10200) | extrapolated | 2030 | EEB | LGA 10200 | 2 | DDR6 | 32 | 6 | 8 | 4x x16 slot, x16 wired, PCIe 7.02x x8 slot, x8 wired, PCIe 7.0 |
| MF EEB-A Exa Server Board (2x SP9) | extrapolated | 2034 | EEB | SP9 | 2 | DDR6 | 48 | 6 | 8 | 4x x16 slot, x16 wired, PCIe 8.02x x8 slot, x8 wired, PCIe 8.0 |
| MF EEB-A Exa Server Board (2x LGA 11000) | extrapolated | 2034 | EEB | LGA 11000 | 2 | DDR6 | 48 | 6 | 8 | 4x x16 slot, x16 wired, PCIe 8.02x x8 slot, x8 wired, PCIe 8.0 |
| MF MTX-A Exa Motherboard (4x SP7) | the Mainframe's own design, as in the Advanced | 2027 | MTX | SP7 | 4 | DDR5 | 64 | 8 | 8 | 6x x16 slot, x16 wired, PCIe 6.02x x8 slot, x8 wired, PCIe 6.0 |
| MF MTX-A Exa Motherboard (4x LGA 9324) | four-way Diamond Rapids | 2027 | MTX | LGA 9324 | 4 | DDR5 | 64 | 8 | 8 | 6x x16 slot, x16 wired, PCIe 6.02x x8 slot, x8 wired, PCIe 6.0 |
| MF MTX-A Exa Motherboard (4x SP8) | extrapolated | 2030 | MTX | SP8 | 4 | DDR6 | 96 | 8 | 8 | 6x x16 slot, x16 wired, PCIe 7.02x x8 slot, x8 wired, PCIe 7.0 |

### Disks

| Name | Stands for | Year | Tier | Size | Capacity at 256 MB an item | W |
| --- | --- | --- | --- | --- | --- | --- |
| Vaultis Keep HDD 36T | 36 TB class HDD (shipping) | 2027 | HDD | 36 TB | 147,456 items | 10 |
| Vaultis Keep HDD 44T | 44 TB HAMR, 1H 2027 | 2027 | HDD | 44 TB | 180,224 items | 11 |
| Vaultis Keep HDD 60T | 60 TB HAMR, 2028 | 2028 | HDD | 60 TB | 245,760 items | 12 |
| Vaultis Keep HDD 100T | 100 TB HAMR, 2029 | 2029 | HDD | 100 TB | 409,600 items | 13 |
| Vaultis Keep HDD 192T | extrapolated | 2033 | HDD | 192 TB | 786,432 items | 14 |
| Vaultis Keep HDD 320T | extrapolated | 2037 | HDD | 320 TB | 1,310,720 items | 15 |
| Vaultis Swift SSD 16T | SATA SSD | 2027 | SSD | 16 TB | 65,536 items | 4 |
| Vaultis Bolt NVMe 16T | consumer PCIe 5.0 NVMe | 2027 | NVME | 16 TB | 65,536 items | 8 |
| Vaultis Bolt NVMe 64T | 61.44 TB enterprise | 2027 | NVME | 64 TB | 262,144 items | 14 |
| Vaultis Bolt NVMe 256T | 245 TB class (Micron 6600 ION, Kioxia LC9) | 2027 | NVME | 256 TB | 1,048,576 items | 22 |
| Vaultis Bolt NVMe 512T | 512 TB PCIe 6.0 (reported for 2027) | 2027 | NVME | 512 TB | 2,097,152 items | 28 |
| Vaultis Bolt NVMe 1P | 1 PB | 2029 | NVME | 1 PB | 4,194,304 items | 32 |
| Vaultis Bolt NVMe 2P | 2 PB | 2031 | NVME | 2 PB | 8,388,608 items | 36 |
| Vaultis Bolt NVMe 4P | 4 PB | 2034 | NVME | 4 PB | 16,777,216 items | 40 |
| Vaultis Bolt NVMe 8P | 8 PB | 2037 | NVME | 8 PB | 33,554,432 items | 44 |
| Vaultis Bolt NVMe CS 16T | computational drive (Exa feature 3) | 2027 | NVME-CS | 16 TB | 65,536 items | 14 |
| Vaultis Bolt NVMe CS 64T | computational drive | 2030 | NVME-CS | 64 TB | 262,144 items | 20 |
| Vaultis Bolt NVMe CS 256T | computational drive | 2034 | NVME-CS | 256 TB | 1,048,576 items | 26 |

### Power supplies

| Name | Stands for | Year | Watts | Efficiency | Life days at full load | Units |
| --- | --- | --- | --- | --- | --- | --- |
| MF PowerTitan 1600T | ATX 3.1 12V-2x6, 80 PLUS Titanium | 2027 | 1,600 | 94% | 150 | 1 |
| MF PowerTitan 2200T | 2,200 W ATX 3.1 (exists today) | 2027 | 2,200 | 94% | 150 | 1 |
| MF ServerPSU 5500T (Redundant) | hot-swap 5.5 kW power-shelf modules | 2028 | 5,500 | 96% | 300 | 2 |
| MF ServerPSU 12000T (Redundant) | rack power shelf for Kyber-class racks | 2029 | 12,000 | 96% | 300 | 2 |
| MF ServerPSU 33000T (Redundant) | extrapolated shelf | 2033 | 33,000 | 97% | 300 | 2 |

### QPUs

| Name | Stands for | Year | Logical qubits | Gate budget | Power W (estimate) |
| --- | --- | --- | --- | --- | --- |
| IMB Kookaburra | IBM Kookaburra (first module with a logical processing unit and memory) | 2026 | 24 | 1,000,000 | 25,000 |
| IMB Cockatoo | IBM Cockatoo (two Kookaburra linked with L-couplers) | 2027 | 48 | 5,000,000 | 30,000 |
| IMB Starling | IBM Starling, Poughkeepsie | 2029 | 200 | 100,000,000 | 60,000 |
| IMB Kestrel | extrapolated (invented bird name) | 2031 | 630 | 316,000,000 | 90,000 |
| IMB Blue Jay | IBM Blue Jay | 2033 | 2,000 | 1,000,000,000 | 150,000 |
| IMB Peregrine | extrapolated (invented) | 2035 | 4,000 | 3,000,000,000 | 220,000 |
| IMB Albatross | extrapolated (invented) | 2037 | 8,000 | 10,000,000,000 | 320,000 |

## Sun Mesosystems and Prophet: SPARC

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
| Sun SuperSPARK 60 | SuperSPARK, SPARKstation 10 | 1992 | Vintage | V8 | MBus module | 1 | 1 | 60 | no | SuperSPARK 0.60 | 0.8 um | Viking | ~15 | 1 |
| Sun SuperSPARK-II 85 | SuperSPARK-II, SPARKstation 20 | 1994 | Vintage | V8 | MBus module | 1 | 1 | 85 | no | SuperSPARK-II 0.75 | 0.4 um | Voyager | ~16 | 3 |
| Sun UltraSPARK I 167 | UltraSPARK I, Ultra 1 | 1995 | Vintage | V9 | UPA module | 1 | 1 | 167 | no | UltraSPARK I 0.95 | 0.47 um | Spitfire | ~30 | 6 |
| Sun UltraSPARK II 300 | UltraSPARK II, Ultra 60 | 1997 | Vintage | V9 | UPA module | 1 | 1 | 300 | no | UltraSPARK II 1.00 | 0.29 um | Blackbird | ~25 | 12 |
| Sun UltraSPARK II 400 | UltraSPARK II 400, Enterprise 450 and the Starflare | 1998 | Vintage | V9 | UPA module | 1 | 1 | 400 | no | UltraSPARK II 1.00 | 0.25 um | Sapphire-Black | ~23 | 16 |
| Sun UltraSPARK IIi 440 | UltraSPARK IIi, Ultra 10 (PCI) | 1999 | Vintage | V9 | UPA module (IIi) | 1 | 1 | 440 | no | UltraSPARK II 1.00 | 0.25 um | Sabre | ~20 | 18 |
| Sun UltraSPARK III 750 | UltraSPARK III Cheetah, Sun Blade 1000 | 2001 | Legacy | V9 | Fireplane module | 1 | 1 | 750 | no | UltraSPARK III 1.25 | 0.18 um | Cheetah | ~70 | 38 |
| Sun UltraSPARK III Cu 900 | UltraSPARK III Cu, Sun Fire 280R | 2001 | Legacy | V9 | Fireplane module | 1 | 1 | 900 | no | UltraSPARK III 1.25 | 0.13 um | Cheetah+ | ~65 | 45 |
| Sun UltraSPARK III Cu 1200 | UltraSPARK III Cu 1.2 GHz, Sun Fire V880 | 2002 | Legacy | V9 | Fireplane module | 1 | 1 | 1200 | no | UltraSPARK III 1.25 | 0.13 um | Cheetah+ | ~55 | 60 |
| Sun UltraSPARK IIIi 1593 | UltraSPARK IIIi, Sun Fire V490 class | 2004 | Legacy | V9 | mPGA socket | 1 | 1 | 1593 | no | UltraSPARK IIIi 1.25 | 0.13 um | Jalapeno | ~52 | 80 |
| Sun UltraSPARK T1 1000 | UltraSPARK T1 Niagara, Sun Fire T1000 | 2005 | Transition | V9 | LGA 1933 | 8 | 32 | 1000 | yes | Niagara (T1) 1.00 | 90 nm | Niagara | ~72 | 384 |
| Sun UltraSPARK T1 1400 | UltraSPARK T1 1.4 GHz, Sun Fire T2000 | 2005 | Transition | V9 | LGA 1933 | 8 | 32 | 1400 | yes | Niagara (T1) 1.00 | 90 nm | Niagara | ~72 | 538 |
| Sun UltraSPARK T2 1400 | UltraSPARK T2 Niagara 2, SPARC Enterprise T5220 | 2007 | Transition | V9 | LGA 1831 | 8 | 64 | 1400 | yes | Niagara 2 (T2) 2.00 | 65 nm | Niagara 2 | ~95 | 1,075 |
| Sun SPARC T4 3000 | SPARC T4, SPARC T4-1 | 2011 | Standard | V9 | SPARC T4 socket | 8 | 64 | 3000 | yes | S3 (T4) 1.80 | 40 nm | T4 (S3 core) | ~120 | 2,074 |
| Sun SPARC T5 3600 | SPARC T5, T5-2 and T5-8 | 2013 | Standard | V9 | SPARC T4 socket | 16 | 128 | 3600 | yes | S3+ (T5) 2.00 | 28 nm | T5 (S3 core) | ~140 | 5,530 |
| Sun SPARC M7 4130 | SPARC M7, M7-8 and M7-16 | 2015 | Standard | V9 | SPARC M socket | 32 | 256 | 4130 | yes | S4 (M7) 2.40 | 20 nm | M7 (S4 core) | ~250 | 15,225 |
| Sun SPARC M8 5060 | SPARC M8, M8-8 (the last SPARC) | 2017 | Advanced | V9 | SPARC M socket | 32 | 256 | 5060 | yes | S5 (M8) 2.60 | 20 nm | M8 (S5 core) | ~300 | 20,208 |

### Boards

| Board | Era | Socket | Processors | Memory | Memory slots | Expansion slots | Disks |
| --- | --- | --- | --- | --- | --- | --- | --- |
| Sun Sun-4c Board | vintage | soldered | 1 | SIMM | 8 | 3 SBUS | 2 |
| Sun MBus Board | vintage | MBUS | 4 | SIMM | 8 | 4 SBUS | 2 |
| Sun UPA Board | vintage | UPA | 2 | SIMM | 8 | 4 SBUS | 2 |
| Sun PCI Board | vintage | UPA | 2 | SDRAM | 16 | 4 PCI | 2 |
| Sun Gigaplane Board | vintage | UPA | 4 | SDRAM | 20 | 10 PCI | 8 |
| Sun Starflare System Board | vintage | UPA | 4 | SDRAM | 16 | 2 SBUS | 0 |
| Sun Fireplane Board | legacy | FIREPLANE | 2 | SDRAM | 8 | 4 PCI | 2 |
| Sun Fireplane Board (8-way) | legacy | FIREPLANE | 8 | SDRAM | 32 | 9 PCI | 6 |
| Sun IIIi Board | legacy | MPGA 959 | 2 | DDR | 8 | 3 PCI | 4 |
| Sun Niagara Board | transition | LGA 1933 | 1 | DDR2 | 16 | 3 PCIE + 2 PCI | 4 |
| Sun Niagara 2 Board | transition | LGA 1831 | 1 | DDR2 | 16 | 6 PCIE | 8 |
| Prophet SPARC T Board | standard | SPARC T | 2 | DDR3 | 16 | 6 PCIE | 8 |
| Prophet SPARC M Board | advanced | SPARC M | 8 | DDR4 | 64 | 8 PCIE | 8 |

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

### Processors

| Name | Stands for | Year | Era | ISA | Socket | Cores | Threads | Clock MHz | SMT factor | Design (efficiency) | Process | Cache | TDP W (est.) |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Integra Itanic 733 | Itanium (Merced) 733 MHz | 2001 | Legacy | IA-64 | PAC418 | 1 | 1 | 733 | no | Merced 0.9 | 180 nm | 2 MB L3 (off the die) | ~116 |
| Integra Itanic 800 | Itanium (Merced) 800 MHz | 2001 | Legacy | IA-64 | PAC418 | 1 | 1 | 800 | no | Merced 0.9 | 180 nm | 4 MB L3 (off the die) | ~130 |
| Integra Itanic 2 900 | Itanium 2 (McKinley) 900 MHz | 2002 | Legacy | IA-64 | PAC611 | 1 | 1 | 900 | no | McKinley 1.3 | 180 nm | 1.5 MB L3 | ~130 |
| Integra Itanic 2 1000 | Itanium 2 (McKinley) 1.0 GHz | 2002 | Legacy | IA-64 | PAC611 | 1 | 1 | 1000 | no | McKinley 1.3 | 180 nm | 3 MB L3 | ~130 |
| Integra Itanic 2 1300 | Itanium 2 (Madison) 1.3 GHz | 2003 | Legacy | IA-64 | PAC611 | 1 | 1 | 1300 | no | Madison 1.8 | 130 nm | 3 MB L3 | ~130 |
| Integra Itanic 2 1500 | Itanium 2 (Madison) 1.5 GHz | 2003 | Legacy | IA-64 | PAC611 | 1 | 1 | 1500 | no | Madison 1.8 | 130 nm | 6 MB L3 | ~130 |
| Integra Itanic 2 1600 | Itanium 2 (Madison 9M) 1.6 GHz | 2004 | Legacy | IA-64 | PAC611 | 1 | 1 | 1600 | no | Madison 1.8 | 130 nm | 9 MB L3 | ~130 |
| Integra Itanic 2 9050 | Itanium 2 9050 (Montecito) | 2006 | Transition | IA-64 | PAC611 | 2 | 4 | 1600 | yes (1.2) | Montecito 2.1 | 90 nm | 24 MB L3 | ~104 |
| Integra Itanic 2 9150M | Itanium 2 9150M (Montvale) | 2007 | Transition | IA-64 | PAC611 | 2 | 4 | 1660 | yes (1.2) | Montecito 2.1 | 90 nm | 24 MB L3 | ~104 |
| Integra Itanic 9350 | Itanium 9350 (Tukwila) | 2010 | Transition | IA-64 | LGA 1248 | 4 | 8 | 1730 | yes (1.2) | Tukwila 2.1 | 65 nm | 24 MB L3 | ~185 |
| Integra Itanic 9540 | Itanium 9540 (Poulson) | 2012 | Standard | IA-64 | LGA 1248 | 8 | 16 | 2130 | yes (1.2) | Poulson 2.6 | 32 nm | 24 MB L3 | ~170 |
| Integra Itanic 9560 | Itanium 9560 (Poulson) | 2012 | Standard | IA-64 | LGA 1248 | 8 | 16 | 2530 | yes (1.2) | Poulson 2.6 | 32 nm | 32 MB L3 | ~170 |
| Integra Itanic 9740 | Itanium 9740 (Kittson) | 2017 | Advanced | IA-64 | LGA 1248 | 8 | 16 | 2130 | yes (1.2) | Kittson 2.6 | 32 nm | 24 MB L3 | ~170 |
| Integra Itanic 9760 | Itanium 9760 (Kittson), the last | 2017 | Advanced | IA-64 | LGA 1248 | 8 | 16 | 2660 | yes (1.2) | Kittson 2.6 | 32 nm | 32 MB L3 | ~170 |

### Boards

| Board | Era | Socket | Processors | Memory | Memory slots | Expansion slots | Disks |
| --- | --- | --- | --- | --- | --- | --- | --- |
| Pakard i2000 Board | legacy | PAC418 | 2 | SDRAM | 16 | 6 PCI | 2 |
| Pakard zx1 Board | legacy | PAC611 | 2 | DDR | 12 | 4 PCI | 4 |
| Pakard sx1000 Cell Board | legacy | PAC611 | 4 | DDR | 32 | 4 PCI | 0 |
| Pakard zx2 Board | transition | PAC611 | 2 | DDR2 | 8 | 2 PCIE + 2 PCI | 4 |
| Pakard sx2000 Cell Board | transition | PAC611 | 4 | DDR2 | 32 | 4 PCIE + 2 PCI | 0 |
| Pakard Boxboro Board | transition | LGA 1248 | 2 | DDR3 | 24 | 6 PCIE | 8 |
| Pakard Hyperdome 2 Cell Board | transition | LGA 1248 | 4 | DDR3 | 32 | 4 PCIE | 0 |
| Pakard i4 Board | standard | LGA 1248 | 2 | DDR3 | 24 | 6 PCIE | 8 |
| Pakard Hyperdome 2 i4 Cell Board | standard | LGA 1248 | 4 | DDR3 | 32 | 4 PCIE | 0 |
| Pakard i6 Board | advanced | LGA 1248 | 2 | DDR3 | 24 | 6 PCIE | 8 |
| Pakard Hyperdome 2 i6 Cell Board | advanced | LGA 1248 | 4 | DDR3 | 32 | 4 PCIE | 0 |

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
| 2023 | Integra Centro Ultra c7 155H | Intel Core Ultra 7 155H "Meteor Lake" (2023) | x86-64 | 6P + 8E (SMT) | 1.4 ; E 0.9 GHz | REDWOOD ; E CRESTMONT | 28 | 2,241 | Arc 8 Xe | 11 | 2,750 |
| 2024 | Integra Centro Ultra c7 258V | Intel Core Ultra 7 258V "Lunar Lake" (2024) | x86-64 | 4P + 4E | 2.2 ; E 2.2 GHz | ARROW ; E SKYMONT | 17 | 2,394 | Arc 140V (8 Xe2) | 48 | 12,000 |
| 2025 | Integra Centro Ultra c9 285H | Intel Core Ultra 9 285H "Arrow Lake-H" (2025) | x86-64 | 6P + 8E | 2.9 ; E 2.3 GHz | ARROW ; E SKYMONT | 45 | 4,849 | Arc 140T (8 Xe) | 13 | 3,250 |
| 2025 | Integra Centro Ultra c9 275HX | Intel Core Ultra 9 275HX "Arrow Lake-HX" (2025) | x86-64 | 8P + 16E | 2.7 ; E 1.9 GHz | ARROW ; E SKYMONT | 55 | 6,896 | Graphics (4 Xe) | 13 | 3,250 |
| 2026 | Integra Centro Ultra X9 388H | Intel Core Ultra X9 388H "Panther Lake" (CES 2026) | x86-64 | 4P + 8E | 2.5 ; E 2 GHz | COUGAR ; E DARKMONT | 25 | 3,624 | Arc B390 (12 Xe3) | 50 | 12,500 |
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
| 2023 | Integra Arc Graphics (8 Xe) | Intel Arc Graphics 8 Xe-cores, Meteor Lake (2023) | integrated | 1,024 shader lanes | 2250 | 1.35 | shared | 15 | 3,110 | x1 = 3,110 |
| 2024 | Integra Arc 140V (8 Xe2) | Intel Arc 140V, Lunar Lake (2024) | integrated | 1,024 shader lanes | 1950 | 1.7 | shared | 17 | 3,395 | x3 = 10,185 |
| 2024 | Velocion Radiance 890M | AMD Radeon 890M in Strix Point (2024) | integrated | 1,024 cores | 2900 | 2.05 | shared | 15 | 6,088 | x3 = 18,264 |
| 2025 | Integra Arc 140T (8 Xe) | Intel Arc 140T, Arrow Lake-H (2025) | integrated | 1,024 shader lanes | 2250 | 1.35 | shared | 15 | 3,110 | x1 = 3,110 |
| 2025 | Integra Graphics (4 Xe) | Intel Graphics 4 Xe-cores, Arrow Lake-HX (2025) | integrated | 512 shader lanes | 1900 | 1.35 | shared | 8 | 1,313 | x1 = 1,313 |
| 2025 | Velocion Radiance 8060S | AMD Radeon 8060S (40 CU) in Strix Halo (2025) | integrated | 2,560 cores | 2900 | 2.05 | shared | 45 | 15,219 | x3 = 45,657 |
| 2025 | Envya Vertex RTX 5060 Laptop | NVIDIA GeForce RTX 5060 (laptop, 2025) | discrete | 3,328 cores | 1455 | 1.35 | 8,192 MB | 100 | 6,537 | x3 = 19,611 |
| 2025 | Envya Vertex RTX 5080 Laptop | NVIDIA GeForce RTX 5080 (laptop, 2025) | discrete | 7,680 cores | 1500 | 1.35 | 16,384 MB | 150 | 15,552 | x3 = 46,656 |
| 2025 | Envya Vertex RTX 5090 Laptop | NVIDIA GeForce RTX 5090 (laptop, 2025) | discrete | 10,496 cores | 1500 | 1.35 | 24,576 MB | 150 | 21,254 | x3 = 63,762 |
| 2026 | Integra Arc B390 (12 Xe3) | Intel Arc B390, Panther Lake (CES 2026) | integrated | 1,536 shader lanes | 2400 | 1.8 | shared | 20 | 6,636 | x3 = 19,908 |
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
| 2024 | MF | MF Zenbuk 14 OLED | ASUS Zenbook 14 OLED (2024) | Integra Centro Ultra c7 155H | 2,241 | Integra Arc Graphics (8 Xe) | 3,110 | 16-32 GB, soldered | 1 TB M.2 SSD | 14 in OLED 2.8K | 75 | 16.4 h (4.6 W) | 1.2 | no | M.2 SSD | $$$ |
| 2024 | Pakard | Pakard Spectro x360 14 | HP Spectre x360 14 (2024) | Integra Centro Ultra c7 155H | 2,241 | Integra Arc Graphics (8 Xe) | 3,110 | 16-32 GB, soldered | 1 TB M.2 SSD | 14 in OLED touch 2-in-1 | 68 | 14.9 h (4.6 W) | 1.4 | yes | M.2 SSD | $$$$ |
| 2024 | Midsoft | Midsoft Surfaze Pro 11 | Microsoft Surface Pro 11 (2024) | Snapdrake X Elite | 6,202 | Quadcomm Adreno X1-85 | 3,456 | 16-32 GB, soldered | 256 GB-1 TB removable M.2 | 13 in OLED touch | 53 | 12.5 h (4.2 W) | 0.9 | yes | SSD | $$$$ |
| 2024 | Midsoft | Midsoft Surfaze Laptop 7 | Microsoft Surface Laptop 7 15-inch (2024) | Snapdrake X Elite | 6,202 | Quadcomm Adreno X1-85 | 3,456 | 16-64 GB, soldered | 256 GB-1 TB M.2 | 15 in touch | 66 | 15.5 h (4.2 W) | 1.66 | yes | SSD | $$$$ |
| 2024 | Dwell | Dwell XPZ 13 (ARM) | Dell XPS 13 9345 (2024) | Snapdrake X Plus | 4,134 | Quadcomm Adreno X1-45 | 1,728 | 16 GB, soldered | 512 GB M.2 SSD | 13.4 in | 55 | 12.9 h (4.2 W) | 1.2 | no | M.2 SSD | $$$ |
| 2024 | MF | MF Zenbuk S 16 | ASUS Zenbook S 16 (2024) | Velocion Awayken AI 9 HX 370 | 4,198 | Velocion Radiance 890M | 6,088 | 32 GB, soldered | 1 TB M.2 SSD | 16 in OLED 3K | 78 | 17.1 h (4.6 W) | 1.5 | no | M.2 SSD | $$$$ |
| 2024 | Pakard | Pakard OmniTome Ultra 14 | HP OmniBook Ultra 14 (2024) | Velocion Awayken AI 9 HX 375 | 4,198 | Velocion Radiance 890M | 6,088 | 32 GB, soldered | 1 TB M.2 SSD | 14 in OLED touch | 59 | 12.9 h (4.6 W) | 1.4 | yes | M.2 SSD | $$$$ |
| 2025 | Legendo | Legendo ThinkPack X1 Carbon | Lenovo ThinkPad X1 Carbon Gen 13 Aura Edition (2025) | Integra Centro Ultra c7 258V | 2,394 | Integra Arc 140V (8 Xe2) | 3,395 | 32 GB, in the package | 1 TB M.2 SSD | 14 in OLED | 57 | 14.7 h (3.9 W) | 0.98 | no | M.2 SSD | $$$$ |
| 2025 | Quince | Russet Air 13 Q4 | Apple MacBook Air M4 (2025) | Quince Q4 | 4,774 | Quince Q4 GPU (10 cores) | 4,140 | 16-32 GB, unified, in the package | SSD, soldered | 13.6 in Liquid Retina | 53.8 | 12.9 h (4.2 W) | 1.24 | no | nothing | $$$ |
| 2025 | MF | MF Realm Flow Z13 | ASUS ROG Flow Z13 (2025) | Velocion Awayken AI Max+ 395 | 9,446 | Velocion Radiance 8060S | 15,219 | 32-128 GB, soldered | M.2 SSD | 13.4 in touch 180 Hz | 70 | 11.2 h (6.3 W) | 1.2 | yes | M.2 SSD | $$$$ |
| 2025 | MF | MF Realm Strix Scar 18 | ASUS ROG Strix Scar 18 (2025) | Integra Centro Ultra c9 275HX | 6,896 | Envya Vertex RTX 5090 Laptop | 21,254 | 32-64 GB, SO-DIMM | M.2 SSD x2 | 18 in 240 Hz | 90 | 5.7 h (15.7 W) | 3.1 | no | RAM, SSDs | $$$$ |
| 2025 | Formwork | Formwork Notebook 13 (AI) | Framework Laptop 13 Ryzen AI 300 (2025) | Velocion Awayken AI 9 HX 370 | 4,198 | Velocion Radiance 890M | 6,088 | up to 96 GB, SO-DIMM | M.2 SSD | 13.5 in 3:2 | 61 | 13.4 h (4.6 W) | 1.3 | no | EVERYTHING | $$$ |
| 2025 | Quince | Russet Book Pro 14 Q5 | Apple MacBook Pro 14-inch M5 (2025) | Quince Q5 | 4,942 | Quince Q5 GPU (10 cores) | 4,915 | 16-32 GB, unified, in the package | SSD, soldered | 14.2 in mini-LED | 70 | 16.7 h (4.2 W) | 1.55 | no | nothing | $$$$ |
| 2026 | Quince | Russet Book Pro 16 Q5 Max | Apple MacBook Pro 16-inch M5 Max (2026) | Quince Q5 Max | 8,818 | Quince Q5 Max GPU (40 cores) | 19,661 | unified, in the package | SSD, soldered | 16.2 in mini-LED | 100 | 16.8 h (5.9 W) | 2.15 | no | nothing | $$$$ |
| 2026 | Dwell | Dwell XPZ 14 (Panther Lake) | A 2026 Panther Lake X9 notebook (several makers; Dell's XPS 14 relaunch was reported) | Integra Centro Ultra X9 388H | 3,624 | Integra Arc B390 (12 Xe3) | 6,636 | 32 GB, in the package | M.2 SSD | 14 in OLED | 70 | 16.0 h (4.4 W) | 1.3 | no | M.2 SSD | $$$$ |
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
