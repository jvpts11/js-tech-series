---
section: wifi_points_kinds
order: 501
icon: jsc:transition_access_point
---
# Os quatro pontos de acesso

Cada era faz o seu próprio ponto de acesso, e cada um se parece com os pontos de acesso dos seus anos. O da Legacy, uma caixa azul e preta com duas antenas, e o da Transition, preto brilhante com três, ficam numa mesa. O da Standard, um disco branco com um anel azul, e o da Advanced, um quadrado arredondado com uma barra de luz, ficam presos num teto ou numa parede, na sua placa de montagem.

```scene
{"balloons": [{"detail": "Fica numa mesa; o seu cabo entra por trás.", "number": 1, "part": {"box": [2, 0, 3, 14, 4, 13], "x": 0, "y": 1, "z": 0}, "text": "O da Legacy"}, {"detail": "Preto brilhante, com três antenas.", "number": 2, "part": {"box": [2, 0, 3, 14, 4, 13], "x": 1, "y": 1, "z": 0}, "text": "O da Transition"}, {"detail": "Fica pendurado no teto, na sua placa.", "number": 3, "part": {"box": [3, 13, 3, 13, 16, 13], "x": 2, "y": 1, "z": 0}, "text": "O da Standard"}, {"detail": "Fica numa parede, na sua placa.", "number": 4, "part": {"box": [2, 2, 0, 14, 14, 3], "x": 3, "y": 1, "z": 1}, "text": "O da Advanced"}], "blocks": [{"state": "minecraft:spruce_planks", "x": 0, "y": 0, "z": 0}, {"state": "jsc:legacy_access_point[facing=south,mount=desk]", "x": 0, "y": 1, "z": 0}, {"state": "minecraft:spruce_planks", "x": 1, "y": 0, "z": 0}, {"state": "jsc:transition_access_point[facing=south,mount=desk]", "x": 1, "y": 1, "z": 0}, {"state": "minecraft:smooth_stone", "x": 2, "y": 2, "z": 0}, {"state": "jsc:standard_access_point[facing=south,mount=ceiling]", "x": 2, "y": 1, "z": 0}, {"state": "minecraft:smooth_stone", "x": 3, "y": 1, "z": 0}, {"state": "jsc:advanced_access_point[facing=south,mount=wall]", "x": 3, "y": 1, "z": 1}], "caption": "Os quatro pontos de acesso: o da Legacy e o da Transition nas suas mesas, o da Standard sob um teto e o da Advanced numa parede. Arraste para girá-los.", "height": 120, "view": {"pitch": -12.0, "yaw": -20.0, "zoom": 1.6}}
```

Um ponto de acesso usa uma linha, o cabo de acesso da sua era ou um mais antigo, e não gasta energia. As suas luzes dizem como ele está: a luz de energia fica sempre acesa, e as duas luzes de tráfego piscam enquanto ele está numa rede. O anel do da Standard e a barra de luz do da Advanced ficam sempre acesos. Segure um na mão e a sua dica diz o seu alcance e a sua velocidade.

O Network Manager lista cada ponto de acesso como um nó ACCESS POINT no seu cabo ([](jsc:network_manager)). A bancada de cada era faz o seu ([](jsc:wireless)).

> [!SEE] jsc:wifi_mounting, jsc:wifi_reach_and_speed
