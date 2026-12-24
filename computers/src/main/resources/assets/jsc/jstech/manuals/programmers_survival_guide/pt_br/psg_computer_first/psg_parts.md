---
section: psg_computer_first
order: 1
icon: jsc:vintage_personal_computer
---
# As peças

Todas as peças são feitas na sua bancada Vintage, com o que a cadeia produz. A {{table}} é a lista de compras do computador mais simples que funciona.

Table: Um primeiro computador

| Peça | Feita de, além dos metais da cadeia |
| --- | --- |
| Computador Pessoal Vintage, o gabinete | placas de aço, uma placa gravada, a moldura de plástico dele |
| Placa-mãe MF Baby-AT I | uma placa montada, o Socket 3, os slots SIMM e ISA, o conector IDE, o conector de energia AT; tudo encaixado no Suporte de Placa (Baby-AT) |
| Integra 486SX, o processador | um chip de processador da classe dele, o Socket 3 |
| Stratix Layer SIMM-4, a memória | oito chips de memória da classe dela, uma placa gravada |
| MF PowerBasic 200, a fonte | um transformador, indutores, capacitores, um chip controlador, uma ventoinha de gabinete |
| Vaultis Trench HDD 20M, o disco | um prato, um cabeçote magnético, um motor elétrico, um chip controlador |
| VGA-256, a placa de vídeo | um chip gráfico, um chip de memória, capacitores, indutores, uma placa gravada |
| Monitor Mono I | uma tela de tubo da Linha de Telas, uma placa gravada, a moldura de plástico dele |
| Unidade de Disquete | um motor elétrico, um cabeçote magnético, uma placa gravada, a moldura de plástico dela |

Coloque também um Cooler de Fábrica (Vintage) em cima do processador, para ele não esquentar. A Unidade de Disquete e o monitor se ligam ao gabinete com Cabos Periféricos Vintage, ou basta encostar os dois nele.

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

> [!DEFINE] Placa montada
> Uma placa gravada já com os chips, o oscilador, os capacitores e os indutores soldados: é o coração de uma placa-mãe.

Peças de outras marcas e modelos também cabem no mesmo gabinete. O que tem que bater é o soquete do processador e o tipo da memória com a placa-mãe, e os watts da fonte com o que as peças gastam. As páginas dos processadores e das placas-mãe dizem o que combina com o quê.

> [!SEE] jsc:psg_assemble, jsc:motherboards, jsc:processors
