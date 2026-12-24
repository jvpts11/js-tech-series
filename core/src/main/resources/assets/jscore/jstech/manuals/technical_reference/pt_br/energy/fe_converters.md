---
section: energy
order: 7
icon: jscore:configurable_energy_converter
covers: [jscore:fe_converter_lv, jscore:fe_converter_mv, jscore:fe_converter_hv, jscore:fe_converter_ehv, jscore:fe_converter_uhv, jscore:configurable_energy_converter]
---
# Conversores FE

## O que é

São armários que transformam o FE do jogo em J's Energy, ou J's Energy em FE. Existe um para cada classe de tensão, e também o Conversor de Energia Configurável, em que é você que escolhe a classe.

> [!DEFINE] J's Energy
> A energia própria da série (JE), contada em joules, com linhas de cinco tensões, como numa rede elétrica de verdade. Ela vem desligada, e só o dono do mundo liga: até lá, toda máquina da série usa o FE comum.

![Conversor FE BT](item:jscore:fe_converter_lv)

![Conversor de Energia Configurável](item:jscore:configurable_energy_converter)

## Para que serve

Para ligar as linhas da série às máquinas e aos cabos de qualquer outro mod, nos dois sentidos, num mundo em que a J's Energy está ligada.

> [!NOTE]
> Com a J's Energy desligada, que é como ela vem, você não precisa de conversor nenhum, e ele nem passa nada: todas as máquinas e cabos da série pegam o FE direto da fonte. Quem liga a J's Energy é o dono do mundo, com o "enabled" do arquivo jstech-energy.toml, na pasta config, ou na pasta serverconfig de um mundo, para valer só nele.

Table: O máximo que cada um passa

| Propriedade | Valor |
| --- | --- |
| Conversor FE BT | 100 kW |
| Conversor FE MT | 10 MW |
| Conversor FE AT | 200 MW |
| Conversor FE EAT | 1,5 GW |
| Conversor FE UAT | 12 GW |
| Conversor de Energia Configurável | O da classe dele |

As letras são as classes de tensão: baixa (400 V), média (11 kV), alta (138 kV), extra-alta (500 kV) e ultra-alta (1.100 kV). Use o da mesma classe da linha que você vai ligar. O Cabo de Cobre Isolado é uma linha de baixa tensão, então o dele é o BT.

## Como conseguir

O de baixa tensão é feito de ferro, cobre, redstone e ouro. Cada classe acima leva o conversor de baixo e coisas mais caras, e o configurável sai do de ultra-alta tensão.

```recipes
type: minecraft:crafting
making: jscore:fe_converter_lv
```

```recipes
type: minecraft:crafting
making: jscore:fe_converter_mv
```

```recipes
type: minecraft:crafting
making: jscore:fe_converter_hv
```

```recipes
type: minecraft:crafting
making: jscore:fe_converter_ehv
```

```recipes
type: minecraft:crafting
making: jscore:fe_converter_uhv
```

```recipes
type: minecraft:crafting
making: jscore:configurable_energy_converter
```

## Como usar

1. Coloque o conversor entre os dois lados. Olhando para a frente dele, o FE entra ou sai pela esquerda e a J's Energy pela direita. As outras faces não ligam em nada.
2. Clique nele para abrir o armário, e gire o botão para escolher o sentido: de FE para JE, ou de JE para FE.
3. Ajuste nos tambores o máximo que ele pode passar: clique na metade de cima de um tambor para aumentar, na de baixo para diminuir, e no último para trocar entre quilowatts, megawatts e gigawatts. Ele nunca passa do teto da classe.
4. No configurável, aperte uma das teclas de classe para escolher a dele.
5. A lâmpada ATIVO acende quando tem energia passando, e a chave liga e desliga o conversor.
6. Um joule vale um FE, a não ser que o servidor tenha mudado isso. O conversor sempre arredonda para baixo, então ele nunca cria energia do nada.

```scene
{"balloons": [{"number": 1, "part": {"x": 0, "y": 0, "z": 0}, "text": "Um Banco de Baterias de Chumbo-Ácido"}, {"number": 2, "part": {"x": 1, "y": 0, "z": 0}, "text": "Cabo de Cobre Isolado", "detail": "A linha chega no conversor pelo lado da J's Energy."}, {"number": 3, "part": {"x": 2, "y": 0, "z": 0}, "text": "Conversor FE BT", "detail": "O lado do FE é o oposto: coloque ali a máquina do outro mod."}], "blocks": [{"state": "jscore:lead_acid_battery_bank[charge=3,facing=north]", "x": 0, "y": 0, "z": 0}, {"state": "jscore:cable", "x": 1, "y": 0, "z": 0, "data": "{Wires:[{cable:\"jscore:insulated_copper_cable\"}],Links:[I;0,0,0,0,0,0,0,12336,0]}"}, {"state": "jscore:fe_converter_lv[facing=north,voltage=1]", "x": 2, "y": 0, "z": 0}], "caption": "Um Conversor FE BT entre uma linha de baixa tensão e a máquina de outro mod. Arraste para ver o outro lado.", "height": 120}
```

## O que pode dar errado

> [!PROBLEM] Não passa nada, e nenhuma lâmpada acende.
> A J's Energy pode estar desligada neste mundo, e aí você nem precisa do conversor. Se ela está ligada, veja se a chave está em LIGA, se o botão aponta para o sentido certo e se cada lado está na linha certa.

> [!PROBLEM] A lâmpada FALHA está acesa e não passa nada.
> A linha do lado da J's Energy é de outra classe: ajuste a classe do conversor, ou use uma linha da classe dele. Uma linha uma classe acima queima o conversor, e uma de duas classes acima destrói ele e ainda põe fogo em volta.

> [!PROBLEM] A lâmpada LIMITE fica piscando.
> Está chegando mais do que o limite deixa passar. Aumente nos tambores, ou use um conversor de classe mais alta.
