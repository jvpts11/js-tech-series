---
section: psg_computer_first
order: 1
icon: jsc:vintage_personal_computer
---
# As peças

Cada peça é feita na sua Bancada de Eletrônica Vintage, a partir do que a cadeia lhe dá. O computador mais simples que funciona:

Table: Um primeiro computador

| Peça | Feita de, além dos metais da cadeia |
| --- | --- |
| Computador Pessoal Vintage, o gabinete | placas de aço, uma placa gravada, a sua moldura moldada |
| Placa-mãe MF Baby-AT I | uma placa populada, o Socket 3, os slots SIMM e ISA, o conector IDE, o conector de energia AT; montada no seu Gabarito de Placa (Baby-AT) |
| Integra 486SX, o processador | um chip de processador da sua classe, o seu Socket 3 |
| Stratix Layer SIMM-4, a memória | oito chips de memória da sua classe, uma placa gravada |
| MF PowerBasic 200, a fonte | um transformador, indutores, capacitores, um chip controlador, um ventilador de gabinete |
| Vaultis Trench HDD 20M, o disco | um prato, uma cabeça magnética, um motor elétrico, um chip controlador |
| VGA-256, a placa de vídeo | um chip gráfico, um chip de memória, capacitores, indutores, uma placa gravada |
| Monitor Mono I | uma tela de tubo da Linha de Telas, uma placa gravada, a sua moldura moldada |
| Unidade de Disquete | um motor elétrico, uma cabeça magnética, uma placa gravada, a sua moldura moldada |

Um Cooler de Fábrica (Vintage) sobre o processador o mantém frio. Ligue a Unidade de Disquete e o monitor ao gabinete com Cabos Periféricos Vintage, ou encoste-os nele.

```recipes
type: jsc:vintage_electronics
making: jsc:vintage_personal_computer
```

```recipes
type: jsc:vintage_electronics
making: jsc:motherboard_babyat_vintage
```

```recipes
type: jsc:vintage_electronics
making: jsc:cpu_integra_486sx
```

> [!DEFINE] Placa populada
> Uma placa gravada com os seus chips, oscilador, capacitores e indutores soldados: o coração de uma placa-mãe.

> [!SEE] jsc:psg_assemble, jsc:motherboards, jsc:processors
