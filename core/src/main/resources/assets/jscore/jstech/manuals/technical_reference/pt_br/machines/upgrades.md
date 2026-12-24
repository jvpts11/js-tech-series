---
section: machines
order: 1
icon: jscore:brushed_motor
covers: [jscore:brushed_motor, jscore:induction_motor, jscore:brushless_motor, jscore:variable_frequency_drive, jscore:parallel_line, jscore:advanced_parallel_line, jscore:gas_recovery_unit, jscore:solvent_recovery_unit, jscore:precision_tooling, jscore:muffler, jscore:expanded_buffers, jscore:byproduct_separator]
---
# Melhorias de Máquina

## O que é

São peças de verdade que você coloca nos slots de melhoria de uma máquina para mudar o jeito como ela trabalha: motores, inversor, linhas extras, unidades de recuperação, ferramental, abafador, buffers e separador. Elas nunca gastam, e você pode tirar quando quiser. Toda máquina da série que tem slots de melhoria aceita.

A {{table}} mostra o que cada melhoria faz.

Table: O que cada uma faz

| Propriedade | Valor |
| --- | --- |
| Motor Escovado, de Indução e Sem Escovas | +50% de velocidade, +75% de energia; até 4 motores por máquina, de qualquer tipo |
| Inversor de Frequência | -20% de energia; até 4 |
| Linha Paralela | Mais uma receita ao mesmo tempo, com a energia na mesma proporção; até 4 |
| Linha Paralela Avançada | Mais duas receitas ao mesmo tempo, com a energia na mesma proporção; até 4 |
| Unidade de Recuperação de Gás | -15% dos gases que a receita gasta; até 4 |
| Unidade de Recuperação de Solvente | -15% dos líquidos que a receita gasta |
| Ferramental de Precisão | +10% do que a máquina produz; até 2 |
| Abafador | A máquina não faz barulho |
| Buffers Expandidos | Cada slot e tanque de entrada e de saída guarda o dobro |
| Separador de Subprodutos | +50% de subprodutos |

O que aumenta vai somando, e o que economiza vai multiplicando: quatro motores deixam a máquina três vezes mais rápida, e quatro inversores fazem ela gastar só 41% da energia.

![Motor Escovado](item:jscore:brushed_motor)

![Linha Paralela](item:jscore:parallel_line)

## Para que serve

Para deixar uma máquina mais rápida, mais econômica, mais silenciosa ou mais produtiva. Como os slots são poucos, dificilmente dá para ter velocidade e economia na mesma máquina: quem quer as duas coisas constrói mais máquinas.

A quantidade de slots depende da máquina, e a {{table}} mostra quantos cada uma tem.

Table: Os slots de melhoria de uma máquina

| Máquina | Slots |
| --- | --- |
| Macerador, Compressor e Forno Elétrico do J's Industrial | 2 |
| Máquinas do J's Computers da Vintage, e as que servem todas as eras | 2 |
| Máquinas do J's Computers da Legacy e da Transition | 3 |
| Máquinas do J's Computers da Standard em diante | 4 |

Não sabe por onde começar? Se a máquina não está dando conta, coloque um motor. Se falta energia na linha dela, coloque um Inversor de Frequência.

## Como conseguir

Todas são craftadas na crafting table, com lingotes de ferro, cobre, ouro e bronze e coisas do próprio jogo: redstone, quartzo, vidraças e diamante. A Linha Paralela Avançada leva duas Linhas Paralelas. O bronze você também faz na crafting table ([](jscore:shared_materials)). Elas aparecem na aba criativa J's Tech quando você tem instalado um mod com máquinas que usam melhorias.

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

1. Abra a máquina e vá na aba Melhorias.
2. Coloque as peças nos slots de melhoria. A dica de cada uma diz o que ela faz e quantas cabem na mesma máquina.
3. Leia na aba o que todas elas fazem juntas, e veja se a linha da máquina aguenta a energia que ela vai puxar agora ([](jscore:insulated_copper_cable)).
4. Para deixar várias máquinas iguais, o Cartão de Configuração copia as configurações, mas não as melhorias: essas você coloca na mão, em cada uma.

## O que pode dar errado

> [!PROBLEM] A melhoria não entra no slot.
> A máquina já tem o máximo daquela peça, ou não tem slots de melhoria.

> [!PROBLEM] Você tirou os Buffers Expandidos, e agora não entra mais nada num slot ou num tanque.
> Ele está com mais do que cabe sem os buffers. O que sobrou fica lá até a máquina gastar, e aí ele volta a receber.

> [!PROBLEM] A máquina passou a gastar muito mais energia.
> Motores e linhas cobram em energia o que dão em velocidade. Um Inversor de Frequência recupera uma parte.

> [!PROBLEM] Uma máquina com motores está mais lenta do que a aba Melhorias diz.
> Está chegando menos energia do que ela puxa: com quatro motores ela puxa quatro vezes mais por tick. Leve até ela uma linha que aguente isso.
