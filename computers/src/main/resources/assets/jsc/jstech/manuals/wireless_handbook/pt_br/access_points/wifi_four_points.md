---
section: wifi_points_kinds
order: 501
icon: jsc:transition_access_point
---
# Os cinco access points

Um access point é o aparelho que coloca a rede no ar: você liga ele na rede por cabo, e quem estiver em volta entra sem cabo nenhum. Cada era tem o seu, da Legacy em diante, e cada um tem a cara dos access points da sua época. O da Legacy, uma caixa azul e preta com duas antenas, e o da Transition, preto brilhante com três, ficam em cima de uma mesa. Já o da Standard, um disco branco com um anel azul, o da Advanced, um quadrado de cantos redondos com uma barra de luz, e o da Exa são presos no teto ou na parede por uma placa de montagem.

```scene
{"balloons": [{"detail": "Fica em cima da mesa, e o cabo entra por trás.", "number": 1, "part": {"box": [2, 0, 3, 14, 4, 13], "x": 0, "y": 1, "z": 0}, "text": "O da Legacy"}, {"detail": "Preto brilhante, com três antenas.", "number": 2, "part": {"box": [2, 0, 3, 14, 4, 13], "x": 1, "y": 1, "z": 0}, "text": "O da Transition"}, {"detail": "Fica preso no teto, pela placa de montagem.", "number": 3, "part": {"box": [3, 13, 3, 13, 16, 13], "x": 2, "y": 1, "z": 0}, "text": "O da Standard"}, {"detail": "Fica preso na parede, pela placa de montagem.", "number": 4, "part": {"box": [2, 2, 0, 14, 14, 3], "x": 3, "y": 1, "z": 1}, "text": "O da Advanced"}], "blocks": [{"state": "minecraft:spruce_planks", "x": 0, "y": 0, "z": 0}, {"state": "jsc:legacy_access_point[facing=south,mount=desk]", "x": 0, "y": 1, "z": 0}, {"state": "minecraft:spruce_planks", "x": 1, "y": 0, "z": 0}, {"state": "jsc:transition_access_point[facing=south,mount=desk]", "x": 1, "y": 1, "z": 0}, {"state": "minecraft:smooth_stone", "x": 2, "y": 2, "z": 0}, {"state": "jsc:standard_access_point[facing=south,mount=ceiling]", "x": 2, "y": 1, "z": 0}, {"state": "minecraft:smooth_stone", "x": 3, "y": 1, "z": 0}, {"state": "jsc:advanced_access_point[facing=south,mount=wall]", "x": 3, "y": 1, "z": 1}], "caption": "Quatro dos cinco access points: o da Legacy e o da Transition em cima da mesa, o da Standard no teto e o da Advanced na parede. Arraste para girar.", "height": 120, "view": {"pitch": -12.0, "yaw": -20.0, "zoom": 1.6}}
```

Um access point só precisa de um cabo, o de acesso, da era dele ou de uma mais antiga, e não gasta energia. As luzes contam como ele está: a de energia fica sempre acesa, e as duas de tráfego piscam enquanto ele está numa rede. O anel do da Standard e a barra de luz do da Advanced ficam sempre acesos. Segurando um na mão, a dica do item diz o alcance e a velocidade dele.

No Gerenciador de Rede, cada access point aparece como um nó ACCESS POINT, no cabo dele ([](jsc:network_manager)). A bancada de cada era faz o seu, e as receitas estão no Guia de Operações ([](jsc:wireless)).

> [!PROBLEM] As luzes de tráfego não piscam.
> Nenhuma rede está chegando nele. Leve até ele o cabo de acesso da era dele ou de uma mais antiga, na face certa ([](jsc:wifi_mounting)), e siga esse cabo até um roteador ([](jsc:routers)).

> [!SEE] jsc:wifi_mounting, jsc:wifi_reach_and_speed
