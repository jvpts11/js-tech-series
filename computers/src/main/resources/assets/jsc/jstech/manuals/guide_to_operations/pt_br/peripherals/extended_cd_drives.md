---
section: peripherals
order: 70
icon: jsc:legacy_extended_cd_drive
covers_family: jsc:extended_cd_drives
---
# A Unidade de CD Estendida

A Unidade de CD Estendida é uma torre de copiar discos, com dois blocos de altura: uma bandeja lê o disco original e outras sete gravam as cópias, como as torres de verdade que copiavam disco às dúzias. Ela serve para quando você quer muitas cópias do mesmo disco, por exemplo, um disco de instalação para cada computador que você tem. Ela trabalha sozinha, pela tela dela mesma, então nem precisa de computador.

```scene
{"blocks": [{"state": "jsc:legacy_extended_cd_drive[facing=south,half=lower]", "x": 0, "y": 0, "z": 0}, {"state": "jsc:legacy_extended_cd_drive[facing=south,half=upper]", "x": 0, "y": 1, "z": 0}], "caption": "Uma Unidade de CD Estendida da Legacy. Arraste para girar.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.4}}
```

A {{table}} mostra as torres.

Table: As torres

| Torre | Era | O que copia |
| --- | --- | --- |
| Unidade de CD Estendida (Legacy) | Legacy | CDs |
| Unidade de CD Estendida (Transition) | Transition | DVDs e CDs |
| Unidade de CD Estendida (Advanced) | Advanced | Discos Blu-ray, DVDs e CDs |
| Unidade de CD Estendida (Exa) | Exa | Discos Blu-ray, DVDs e CDs |

A torre ocupa dois blocos, então o bloco de cima precisa estar livre na hora de colocar. Depois é só clicar em qualquer um dos dois para abrir a tela dela. Ela não usa cabo nem energia.

1. Coloque o disco que você quer copiar na bandeja LER.
2. Coloque um disco regravável vazio, do mesmo formato ou de um maior, em cada bandeja de gravação em que você quer uma cópia ([](jsc:drives)).
3. Aperte COPIAR. A torre lê o original uma vez só e depois grava todos os discos ao mesmo tempo. As luzes piscam durante a gravação e ficam acesas quando a cópia está pronta.
4. Tire as cópias das bandejas, e aperte EJETAR para pegar de volta o disco da bandeja LER.

Na tela, shift-clique num disco para mandar ele da bandeja para o seu inventário, ou do inventário para a bandeja.

A torre grava na velocidade da própria mídia, e copia as mesmas coisas que o Easy Disc Creator ([](jsc:easy_disc_creator)). Isso inclui discos de instalação, mas nunca um disco que guarda itens da rede.

## Como fazer

A bancada de cada era monta a torre dela ([](jsc:electronics_workbench)). Aqui está a receita de cada era, da mais antiga à mais nova.

```recipes
type: jsc:legacy_electronics
making: jsc:legacy_extended_cd_drive
```

```recipes
type: jsc:transition_electronics
making: jsc:transition_extended_cd_drive
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_extended_cd_drive
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_extended_cd_drive
```

## Se algo der errado

> [!PROBLEM] A tela diz NADA PARA LER.
> Coloque na bandeja LER um disco que tenha alguma coisa gravada.

> [!PROBLEM] A tela diz TEM ARMAZENAMENTO.
> O disco guarda itens da rede, e itens a torre não copia.

> [!PROBLEM] A tela diz SEM DISCOS VAZIOS.
> Coloque discos vazios, de um formato que a torre grava, nas bandejas de gravação. Cada um precisa ter pelo menos o mesmo tamanho do original, então um DVD nunca vai caber num CD vazio.

> [!SEE] jsc:drives, jsc:easy_disc_creator
