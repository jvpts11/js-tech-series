---
section: psg_chain_machines
order: 4
icon: jsc:mould_blank
---
# Moldes e partes de plástico

Os soquetes, slots e conectores de uma placa, as molduras dos gabinetes e monitores, a armação das ventoinhas e a capa dos cabos são todos de plástico, e cada um sai do seu próprio molde de aço, na Injetora. O seu primeiro computador usa vários deles, então corte os moldes antes de partir para as peças.

## Cortando um molde Vintage

1. Faça um Bloco de Molde Virgem na sua bancada, com placas de aço e uma pepita de cromo.
2. Coloque ele no slot de molde da Injetora.
3. Abra a aba Pantógrafo dela, escolha a família com as setas e depois o molde que você quer.
4. Aperte Cortar. Em dez segundos o molde está pronto, copiado de um modelo como um pantógrafo faz.

```recipes
type: jsc:vintage_electronics
making: jsc:mould_blank
```

Um molde nunca se gasta: basta um de cada para fazer quantas peças daquela você quiser. Com o molde no slot, a Injetora recebe o plástico que a receita pede e devolve a peça moldada. Os gabaritos, em que as placas são montadas, e as matrizes de extrusão, que fazem a capa dos cabos, são cortados do mesmo jeito. Da era Legacy em diante, quem corta os moldes das eras seguintes é um computador ligado à Injetora.

```multiblock
id: jsc:chain/injection_moulder
caption: A Injetora, montada
height: 160
```

> [!SEE] jsc:mould_cutting, jsc:board_machines
