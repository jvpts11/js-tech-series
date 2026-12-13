---
section: machines
order: 1
icon: jscore:brushed_motor
covers: [jscore:brushed_motor, jscore:induction_motor, jscore:brushless_motor, jscore:variable_frequency_drive, jscore:parallel_line, jscore:advanced_parallel_line, jscore:gas_recovery_unit, jscore:solvent_recovery_unit, jscore:precision_tooling, jscore:muffler, jscore:expanded_buffers, jscore:byproduct_separator]
---
# Upgrades de Máquina

## O que é

Peças de verdade postas nos slots de upgrade de uma máquina: motores, um inversor, linhas a mais, unidades de recuperação, ferramental, um abafador, buffers e um separador. Nunca se gastam. Qualquer máquina da série com slots de upgrade os aceita.

A {{table}} mostra o que cada upgrade faz.

Table: O que cada um faz

| Propriedade | Valor |
| --- | --- |
| Motor Escovado, de Indução e Sem Escovas | +50% de velocidade, +75% de energia; até 4 motores numa máquina, de qualquer tipo |
| Inversor de Frequência | -20% de energia; até 4 |
| Linha Paralela | Uma receita a mais de uma vez, a energia na mesma proporção; até 4 |
| Linha Paralela Avançada | Duas receitas a mais de uma vez, a energia na mesma proporção; até 4 |
| Unidade de Recuperação de Gás | -15% dos gases que uma receita gasta; até 4 |
| Unidade de Recuperação de Solvente | -15% dos líquidos que uma receita gasta |
| Ferramental de Precisão | +10% do que a máquina faz; até 2 |
| Abafador | A máquina fica em silêncio |
| Buffers Expandidos | Cada slot e tanque de entrada e saída guarda o dobro |
| Separador de Subprodutos | +50% de subprodutos |

Os ganhos se somam e as economias se multiplicam: quatro motores deixam a máquina três vezes mais rápida, e quatro inversores a deixam em 41% da energia.

![Motor Escovado](item:jscore:brushed_motor)

![Linha Paralela](item:jscore:parallel_line)

## Para que serve

Deixar uma máquina mais rápida, mais econômica, mais silenciosa ou mais produtiva. Os slots são poucos, então uma máquina é rápida ou econômica, dificilmente as duas: quem quer as duas constrói mais máquinas.

## Como conseguir

Fabrique cada um na bancada com barras de ferro, cobre, ouro e bronze e com redstone, quartzo, painéis de vidro e diamante do jogo; a Linha Paralela Avançada com duas Linhas Paralelas.

```recipes
type: minecraft:crafting
making: jscore:brushed_motor
```

```recipes
type: minecraft:crafting
making: jscore:induction_motor
```

```recipes
type: minecraft:crafting
making: jscore:brushless_motor
```

```recipes
type: minecraft:crafting
making: jscore:variable_frequency_drive
```

```recipes
type: minecraft:crafting
making: jscore:parallel_line
```

```recipes
type: minecraft:crafting
making: jscore:advanced_parallel_line
```

```recipes
type: minecraft:crafting
making: jscore:gas_recovery_unit
```

```recipes
type: minecraft:crafting
making: jscore:solvent_recovery_unit
```

```recipes
type: minecraft:crafting
making: jscore:precision_tooling
```

```recipes
type: minecraft:crafting
making: jscore:muffler
```

```recipes
type: minecraft:crafting
making: jscore:expanded_buffers
```

```recipes
type: minecraft:crafting
making: jscore:byproduct_separator
```

## Como usar

1. Abra a máquina e a aba Upgrades.
2. Ponha os upgrades nos slots de upgrade: a dica de cada um diz o que ele faz e quantos cabem numa máquina.
3. A aba mostra o que os upgrades da máquina fazem juntos.

## O que pode dar errado

> [!PROBLEM] Um upgrade não entra no slot.
> Já há tantos dele na máquina quantos cabem, ou a máquina não tem slots de upgrade.

> [!PROBLEM] Nada mais entra num slot ou num tanque depois que os Buffers Expandidos saíram.
> Ele guarda mais do que guarda sem eles: o resto fica até a máquina usar, e então ele volta a receber.

> [!PROBLEM] A máquina gasta muito mais energia.
> Motores e linhas custam energia pelo que ganham. Um Inversor de Frequência devolve parte dela.

> [!PROBLEM] Uma máquina com motores trabalha mais devagar do que a aba Upgrades diz.
> Chega a ela menos energia do que ela consome: quatro motores a fazem consumir quatro vezes mais por tick. Leve até ela uma linha que dê conta disso.
