---
section: mod_integrations
order: 163
---
# KubeJS: scripts para o J's Computers

Esta página é para quem faz modpacks. Com o KubeJS instalado, na versão 2101.7.2 ou mais nova, os scripts do modpack falam com o J's Computers pelo nome `JsComputers`. Com isso, eles conseguem usar coisas que um id comum não alcança, como o instalador de um sistema, e criar um hardware só do modpack. O KubeJS é opcional: sem ele, nada disso é carregado. Para os scripts que mexem no J's Core, como os de receitas e eventos, leia a página sobre scripts na Technical Reference ([](jscore:modpack_scripts)).

## Itens que só um script consegue pedir

A maioria dos itens do J's Computers entra em uma receita pelo id, como os de qualquer mod. Mas alguns só existem já preparados, como um instalador com o programa gravado nele. Esses o script pede pelo id do que está gravado. Um id sem namespace é sempre do próprio J's Computers, então `'frames_95'` é o mesmo que `'jsc:frames_95'`. Se não existir nada com aquele id, o resultado é um item vazio, a receita é recusada, e o log mostra a linha do script.

Um script que adiciona uma receita fica em `kubejs/server_scripts/`:

```js
ServerEvents.recipes(event => {
  event.shapeless(JsComputers.installer('frames_95'), ['minecraft:paper', 'jsc:floppy_disk'])
})
```

A {{table}} mostra o que um script pode pedir ao JsComputers.

Table: O que um script pode pedir ao JsComputers

| Chamada | O que ela devolve |
| --- | --- |
| `JsComputers.installer(system)` | O instalador de um sistema: a mídia da primeira era em que ele roda, com o sistema gravado. |
| `JsComputers.programInstaller(program)` | O instalador de um programa que o jogador instala, com o programa gravado. |
| `JsComputers.readyDisk(system)` | Um disco da era do sistema, com ele já instalado, que faz o computador ligar direto. |
| `JsComputers.systems(era)` | Os ids dos sistemas que começam naquela era, como `'legacy'`. |
| `JsComputers.programs(era)` | Os ids dos programas daquela era que o jogador instala por uma mídia. |
| `JsComputers.eras()` | As eras que têm alguma coisa no jogo, da mais antiga à mais nova, com os nomes que as outras chamadas usam. |

Para uma receita aceitar qualquer coisa de uma era, use a tag de itens dela, como em `'#jsc:era/vintage'`.

## Um hardware só do modpack

Um script em `kubejs/startup_scripts/` transforma um item em uma peça. O item é um que o KubeJS ou outro mod registrou. Primeiro vem o item, e depois a ficha dele, que é um objeto com vários campos. O J's Computers lê a ficha enquanto o jogo carrega, então um campo errado para o carregamento, com uma mensagem que diz qual é o erro e em que peça ele está.

```js
JsComputers.memory('mypack:scripted_ram', { era: 'advanced', generation: 'ddr5', buffer_items: 4096, tdp_watts: 3 })
```

Para saber se deu certo, abra o jogo e passe o mouse por cima do item. Se a dica mostrar a ficha de uma peça, ela já existe e encaixa em um computador como qualquer outra.

A {{table}} mostra as peças e os tipos que dá para declarar. Os campos que vêm depois de um "e" são opcionais.

Table: As peças e os tipos que um script de startup declara

| Chamada | O que ela declara | Campos da ficha |
| --- | --- | --- |
| `JsComputers.processor(item, sheet)` | Um processador | `era`, `isa`, `socket`, `cores`, `freq_mhz`, `tdp_watts`, e `alien`, `design` |
| `JsComputers.graphicsCard(item, sheet)` | Uma placa de vídeo | `era`, `bus`, `cores`, `vram_mb`, `tdp_watts`, `clock_mhz`, `arch`, e `chip`, `link`, `matrix`, `outputs` |
| `JsComputers.memory(item, sheet)` | Um módulo de memória | `era`, `generation`, `buffer_items`, `tdp_watts`, e `form` (`dimm`, `so_dimm`, `e3_s`) |
| `JsComputers.disk(item, sheet)` | Um disco | `tier` (`hdd`, `ssd` ou `nvme`), `era`, `capacity_items`, `tdp_watts` |
| `JsComputers.motherboard(item, sheet)` | Uma placa-mãe | `form_factor`, `era`, `socket`, `cpu_slots`, `memory`, `ram_slots`, `bus`, `slots`, `disk_slots`, e `older_bus`, `slot_groups`, `soldered` |
| `JsComputers.powerSupply(item, sheet, era)` | Uma fonte de alimentação, mostrada com aquela era | `wattage`, `efficiency_percent`, e `auto_scaling`, `life_days`, `units` |
| `JsComputers.expansionCard(item, sheet)` | Uma placa de expansão | `kind`, `era`, `bus`, `tdp_watts` |
| `JsComputers.cooler(item, sheet)` | Um cooler de processador | `era`, `kind` (`stock`, `tower` ou `water`), `takes_away_watts` |
| `JsComputers.caseFan(item, sheet)` | Uma ventoinha de gabinete | `era`, `size_mm`, `takes_away_watts` |
| `JsComputers.memoryGeneration(sheet)` | Uma geração de memória | `id`, `label`, `latency_ticks` |
| `JsComputers.slotGeneration(sheet)` | Uma geração de slot de expansão | `id`, `generation`, `label`, `slot_name`, `family` |
| `JsComputers.formFactor(sheet)` | Um formato de placa-mãe | `id`, `label` |
| `JsComputers.cardKind(sheet)` | Um tipo de placa de expansão | `id` |

Um tipo que já existe é chamado pelo id, e um nome sem namespace é do próprio J's Computers: `era: 'legacy'`, `generation: 'ddr4'`, `bus: 'pcie_4_0'`, `form_factor: 'atx'`, `socket: 'lga_1150'`. Não se preocupe com a ordem do script, porque os tipos são sempre declarados antes das peças que usam eles. A dica da peça é montada a partir da ficha, e ela encaixa seguindo as mesmas regras de todas as outras.

Os números querem dizer o mesmo que nas dicas das peças da série, então um bom começo é copiar a ficha de uma peça que você conhece e mudar só o que quiser. E atenção: `buffer_items` e `capacity_items` contam itens, não megabytes.

## Se algo der errado

> [!PROBLEM] O jogo para de carregar e fala de uma peça e de um campo.
> Tem um campo errado na ficha dessa peça. Corrija o que a mensagem diz e abra o jogo de novo.

> [!PROBLEM] Uma receita com `JsComputers.installer` é recusada.
> Não existe nenhum sistema com aquele id. Confira com `JsComputers.systems(era)` e procure a linha do script no log.

> [!PROBLEM] A peça nova não entra no computador em que você tentou.
> Ela segue as regras de qualquer outra: o soquete, o barramento, o formato e a era precisam ser aceitos pela placa-mãe e pelo gabinete. O motivo aparece na tela de montagem ([](jsc:build_refusals)).

> [!SEE] jsc:other_mods_intro
