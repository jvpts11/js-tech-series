---
section: psg_start_here
order: 2
icon: jscore:insulated_copper_cable
---
# Primeiro, a energia

A sua bancada e todas as máquinas da cadeia precisam de energia, só que o J's Computers não produz nenhuma. Ela vem dos geradores de outro mod: os do Mekanism ou os de qualquer mod que faça FE, a energia que quase todos os mods usam.

## Como levar a energia

1. Construa um gerador de outro mod perto de onde você vai trabalhar.
2. Puxe um cabo a partir dele: serve o de qualquer mod que leve FE, ou o Cabo de Cobre Isolado do J's Core.
3. Ligue o cabo no soquete atrás da sua bancada, e na Entrada de Energia de cada máquina que você montar.

```recipes
type: minecraft:crafting
making: jscore:insulated_copper_cable
```

Um Banco de Baterias de Chumbo-Ácido no meio da linha guarda energia para quando o gerador parar.

```recipes
type: minecraft:crafting
making: jscore:lead_acid_battery_bank
```

> [!DEFINE] FE
> A energia que quase todos os mods usam. Num mundo novo, os blocos da série aceitam FE direto. Já um servidor pode ligar a J's Energy, que é medida em watts e volts, e aí os Conversores FE do J's Core ficam entre as duas.

## Quanto você precisa

A série conta a energia em watts, e 20 W dão 1 FE por tick. A {{table}} mostra o que você precisa planejar.

Table: Quanto uma bancada e algumas máquinas gastam trabalhando

| Máquina | Consumo | Em FE |
| --- | --- | --- |
| Bancada de Eletrônica Vintage | 40 W | 2 FE por tick |
| Britador | 2.000 W | 100 FE por tick |
| Forno de Indução | 4.000 W | 200 FE por tick |
| Implantador de Íons | 8.000 W | 400 FE por tick |

Uma máquina só gasta energia enquanto trabalha. Como nenhuma máquina da era Vintage gasta mais do que o Implantador de Íons, 400 FE por tick levam você até o fim, desde que você use uma de cada vez. Para começar, 100 FE por tick já dão conta.

## Se algo der errado

> [!PROBLEM] Nenhum mod do meu modpack faz energia.
> Então nada da cadeia funciona. A saída é o servidor deixar os computadores, as bancadas e as máquinas rodarem sem energia: é a opção `power.draw_energy`, em `jscomputers-server.toml`, com o valor false.

> [!PROBLEM] A régua de energia da bancada continua apagada.
> O cabo está chegando pelo lado da bancada, e não por trás. Ligue ele no soquete de trás.

> [!SEE] jscore:insulated_copper_cable, jscore:lead_acid_battery_bank
