---
section: psg_start_here
order: 2
icon: jscore:insulated_copper_cable
---
# Energia primeiro

A sua bancada e cada máquina da cadeia funcionam com energia, e o J's Computers não faz nenhuma. Ela vem dos geradores de outro mod: os do Mekanism, os do Create, ou de qualquer mod que faça FE, a energia que a maioria dos mods compartilha.

## Como levá-la

1. Construa um gerador de outro mod perto de onde você vai trabalhar.
2. Passe um cabo a partir dele: o cabo de qualquer mod que leve FE, ou o Cabo de Cobre Isolado do J's Core.
3. Ligue o cabo ao soquete atrás da sua bancada, e à Entrada de Energia de cada máquina que você construir.

```recipes
type: minecraft:crafting
making: jscore:insulated_copper_cable
```

Um Banco de Baterias de Chumbo-Ácido na linha guarda energia para quando o gerador para.

```recipes
type: minecraft:crafting
making: jscore:lead_acid_battery_bank
```

> [!DEFINE] FE
> A energia que a maioria dos mods compartilha. Os blocos da série a recebem direto num mundo novo; um servidor pode ligar a J's Energy, em watts e volts, e então os Conversores de FE do J's Core ficam entre as duas.

## Se algo der errado

> [!PROBLEM] Nenhum mod do meu pack faz energia.
> Então nada da cadeia pode funcionar. Um servidor pode deixar os computadores, as bancadas e as máquinas funcionarem sem energia nenhuma: `power.draw_energy` em `jscomputers-server.toml`, posto em false.

> [!PROBLEM] A faixa de energia da bancada fica apagada.
> O cabo chega no lado da bancada, não atrás. Ligue-o ao soquete de trás.

> [!SEE] jscore:insulated_copper_cable, jscore:lead_acid_battery_bank
