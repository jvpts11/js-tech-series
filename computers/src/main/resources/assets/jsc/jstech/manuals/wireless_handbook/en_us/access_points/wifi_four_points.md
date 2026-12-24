---
section: wifi_points_kinds
order: 501
icon: jsc:transition_access_point
---
# The five access points

An access point is the device that puts the network in the air: you cable it to the network, and what is round it joins without a cable. Each era from the Legacy on makes its own, and each looks as the access points of its years did. The Legacy's, a blue and black box with two antennas, and the Transition's, glossy black with three, stand on a desk. The Standard's, a white disc with a blue ring, the Advanced's, a rounded square with a light bar, and the Exa's are fixed to a ceiling or a wall on their mounting plate.

```scene
{"balloons": [{"detail": "It stands on a desk; its cable comes in from behind.", "number": 1, "part": {"box": [2, 0, 3, 14, 4, 13], "x": 0, "y": 1, "z": 0}, "text": "The Legacy's"}, {"detail": "Glossy black, with three antennas.", "number": 2, "part": {"box": [2, 0, 3, 14, 4, 13], "x": 1, "y": 1, "z": 0}, "text": "The Transition's"}, {"detail": "It hangs from the ceiling on its plate.", "number": 3, "part": {"box": [3, 13, 3, 13, 16, 13], "x": 2, "y": 1, "z": 0}, "text": "The Standard's"}, {"detail": "It sits on a wall on its plate.", "number": 4, "part": {"box": [2, 2, 0, 14, 14, 3], "x": 3, "y": 1, "z": 1}, "text": "The Advanced's"}], "blocks": [{"state": "minecraft:spruce_planks", "x": 0, "y": 0, "z": 0}, {"state": "jsc:legacy_access_point[facing=south,mount=desk]", "x": 0, "y": 1, "z": 0}, {"state": "minecraft:spruce_planks", "x": 1, "y": 0, "z": 0}, {"state": "jsc:transition_access_point[facing=south,mount=desk]", "x": 1, "y": 1, "z": 0}, {"state": "minecraft:smooth_stone", "x": 2, "y": 2, "z": 0}, {"state": "jsc:standard_access_point[facing=south,mount=ceiling]", "x": 2, "y": 1, "z": 0}, {"state": "minecraft:smooth_stone", "x": 3, "y": 1, "z": 0}, {"state": "jsc:advanced_access_point[facing=south,mount=wall]", "x": 3, "y": 1, "z": 1}], "caption": "Four of the five access points: the Legacy's and the Transition's on their desks, the Standard's under a ceiling and the Advanced's on a wall. Drag it to turn them.", "height": 120, "view": {"pitch": -12.0, "yaw": -20.0, "zoom": 1.6}}
```

An access point takes one line, the access cable of its era or an older one, and draws no energy. Its lamps tell you how it stands: the power lamp is always lit, and the two traffic lamps blink while it is on a network. The Standard's ring and the Advanced's light bar are always lit. Hold one in your hand and its tooltip gives its reach and its speed.

The Network Manager lists each access point as an ACCESS POINT node on its cable ([](jsc:network_manager)). The bench of each era makes its own, and its recipes are in the Guide to Operations ([](jsc:wireless)).

> [!PROBLEM] The traffic lamps do not blink.
> No network reaches it. Bring it the access cable of its era or an older one, on the face it takes it on ([](jsc:wifi_mounting)), and follow that cable to a router ([](jsc:routers)).

> [!SEE] jsc:wifi_mounting, jsc:wifi_reach_and_speed
