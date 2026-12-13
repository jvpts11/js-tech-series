---
section: mod_integrations
order: 163
---
# KubeJS: scripts para o J's Computers

Com o KubeJS instalado, os scripts de um modpack alcançam o J's Computers como `JsComputers`. Esta página é para você, que faz o modpack. O KubeJS é opcional: sem ele, nada disto carrega. Para os scripts que alcançam o J's Core, como receitas e eventos, leia a página sobre scripts na Technical Reference ([](jscore:modpack_scripts)).

## Pilhas que só um script sabe nomear

Alguns itens só existem feitos, como um instalador com o software escrito nele. Um script os pede pelo id do que eles guardam. Um id sem namespace é do próprio J's Computers: `'frames_95'` é `'jsc:frames_95'`. Um id sob o qual nada está registrado dá uma pilha vazia, que uma receita recusa com a linha do script no log.

```js
ServerEvents.recipes(event => {
  event.shapeless(JsComputers.installer('frames_95'), ['minecraft:paper', 'jsc:floppy_disk'])
})
```

A {{table}} mostra o que um script pede ao JsComputers.

Table: O que um script pede ao JsComputers

| Chamada | O que dá |
| --- | --- |
| `JsComputers.installer(system)` | O instalador de um sistema: a mídia da era em que ele roda primeiro, com o sistema escrito nela. |
| `JsComputers.programInstaller(program)` | O instalador de um programa que um jogador instala, com o programa nele. |
| `JsComputers.readyDisk(system)` | Um disco da própria era do sistema com o sistema já nele, que levanta uma máquina direto. |
| `JsComputers.systems(era)` | Os ids dos sistemas que rodam primeiro nessa era, como `'legacy'`. |
| `JsComputers.programs(era)` | Os ids dos programas dessa era que um jogador instala a partir de uma mídia. |
| `JsComputers.eras()` | As eras que têm coisas no jogo, da mais antiga à mais nova, pelos nomes que as outras chamadas aceitam. |

## Hardware próprio do modpack

Um script em `kubejs/startup_scripts/` faz de um item uma peça. O item é um que o KubeJS ou outro mod registra. Escreva primeiro o item, depois a ficha dele como um objeto de campos. O J's Computers lê a ficha quando o jogo se prepara, então um campo escrito errado interrompe o carregamento e diz o que está errado e de qual peça.

```js
JsComputers.memory('mypack:scripted_ram', { era: 'advanced', generation: 'ddr5', buffer_items: 4096, tdp_watts: 3 })
```

A {{table}} mostra as peças e os tipos que um script de startup declara.

Table: Peças e tipos que um script de startup declara

| Chamada | Declara | Campos da ficha |
| --- | --- | --- |
| `JsComputers.processor(item, sheet)` | Um processador | `era`, `isa`, `socket`, `cores`, `freq_mhz`, `tdp_watts`, e `alien`, `design` |
| `JsComputers.graphicsCard(item, sheet)` | Uma placa de vídeo | `era`, `bus`, `cores`, `vram_mb`, `tdp_watts`, `clock_mhz`, `arch`, e `chip` |
| `JsComputers.memory(item, sheet)` | Um módulo de memória | `era`, `generation`, `buffer_items`, `tdp_watts` |
| `JsComputers.disk(item, sheet)` | Um disco | `tier` (`hdd`, `ssd` ou `nvme`), `era`, `capacity_items`, `tdp_watts` |
| `JsComputers.motherboard(item, sheet)` | Uma placa-mãe | `form_factor`, `era`, `socket`, `cpu_slots`, `memory`, `ram_slots`, `bus`, `slots`, `disk_slots` |
| `JsComputers.powerSupply(item, sheet, era)` | Uma fonte, mostrada com essa era | `wattage`, `efficiency_percent`, e `auto_scaling`, `life_days`, `units` |
| `JsComputers.expansionCard(item, sheet)` | Uma placa | `kind`, `era`, `bus`, `tdp_watts` |
| `JsComputers.cooler(item, sheet)` | O cooler de um processador | `era`, `kind` (`stock`, `tower` ou `water`), `takes_away_watts` |
| `JsComputers.caseFan(item, sheet)` | Uma ventoinha de gabinete | `era`, `size_mm`, `takes_away_watts` |
| `JsComputers.memoryGeneration(sheet)` | Uma geração de memória | `id`, `label`, `latency_ticks` |
| `JsComputers.slotGeneration(sheet)` | Uma geração de slot de expansão | `id`, `generation`, `label`, `slot_name`, `family` |
| `JsComputers.formFactor(sheet)` | Um formato de placa-mãe | `id`, `label` |
| `JsComputers.cardKind(sheet)` | Um tipo de placa de expansão | `id` |

Um tipo que já foi declarado é nomeado pelo seu id, e um nome simples é do próprio J's Computers: `era: 'legacy'`, `generation: 'ddr4'`, `bus: 'pcie_4_0'`, `form_factor: 'atx'`, `socket: 'lga_1150'`. Os tipos que um script declara vêm antes das peças que os usam, seja qual for a ordem em que o script os escreve. A dica de ferramenta de uma peça é escrita a partir da ficha dela, e a peça encaixa pelas mesmas regras de toda outra peça.

## Se algo der errado

> [!PROBLEM] O jogo para de carregar e nomeia uma peça e um campo.
> Um campo da ficha dessa peça está escrito errado. Corrija o campo que a mensagem nomeia e inicie o jogo de novo.

> [!PROBLEM] Uma receita com `JsComputers.installer` é recusada.
> O id não nomeia nenhum sistema. Confira com `JsComputers.systems(era)`, e procure a linha do script no log.

> [!SEE] jsc:other_mods_intro
