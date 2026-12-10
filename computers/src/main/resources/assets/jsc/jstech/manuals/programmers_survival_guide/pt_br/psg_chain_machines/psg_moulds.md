---
section: psg_chain_machines
order: 4
icon: jsc:mould_blank
---
# Moldes e corpos de plástico

Os soquetes, os slots e os conectores de uma placa, as molduras de gabinetes e monitores, as estruturas dos ventiladores e as capas dos cabos são moldados em plástico, cada um no seu próprio molde de aço, pela Injetora.

## Cortar um molde Vintage

1. Faça um Bloco de Molde Virgem na sua bancada.
2. Ponha-o no slot de molde da injetora.
3. Abra a aba Pantógrafo da injetora, escolha a família com as setas e escolha a ferramenta.
4. Aperte Cortar. A injetora o corta em dez segundos, como um pantógrafo copia um modelo.

```recipes
type: jsc:vintage_electronics
making: jsc:mould_blank
```

Um molde nunca se gasta: um molde serve a todo corpo da sua peça. Os gabaritos de placa, nos quais as placas são montadas, e as matrizes de extrusão das capas dos cabos se cortam do mesmo jeito. Da Legacy em diante, um computador ligado à injetora corta os moldes das eras seguintes.

```multiblock
id: jsc:chain/injection_moulder
caption: A Injetora, montada
height: 160
```

> [!SEE] jsc:mould_cutting, jsc:board_machines
