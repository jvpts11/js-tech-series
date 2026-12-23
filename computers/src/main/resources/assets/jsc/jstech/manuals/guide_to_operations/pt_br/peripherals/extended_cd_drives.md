---
section: peripherals
order: 70
icon: jsc:legacy_extended_cd_drive
covers_family: jsc:extended_cd_drives
---
# A Unidade de CD Estendida

A Unidade de CD Estendida é uma torre duplicadora, de dois blocos de altura: uma bandeja que lê e sete bandejas que gravam, como as torres de verdade copiavam discos às dúzias. Ela trabalha sozinha, sem computador, pela sua própria tela.

```scene
{"blocks": [{"state": "jsc:legacy_extended_cd_drive[facing=south,half=lower]", "x": 0, "y": 0, "z": 0}, {"state": "jsc:legacy_extended_cd_drive[facing=south,half=upper]", "x": 0, "y": 1, "z": 0}], "caption": "Um Legacy Extended CD Drive. Arraste para girá-lo.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.4}}
```

A {{table}} mostra as torres.

Table: As torres

| Torre | Era | Copia |
| --- | --- | --- |
| Unidade de CD Estendida (Legacy) | Legacy | CDs |
| Unidade de CD Estendida (Transition) | Transition | DVDs e CDs |
| Unidade de CD Estendida (Advanced) | Advanced | Discos Blu-ray, DVDs e CDs |
| Unidade de CD Estendida (Exa) | Exa | Discos Blu-ray, DVDs e CDs |

Coloque a torre onde o bloco acima dela esteja livre, já que ela ocupa os dois blocos. Clique em qualquer um dos blocos dela para abrir a sua tela. Ela não recebe cabo nem energia.

1. Coloque o disco a copiar na bandeja LER da sua tela.
2. Coloque um disco virgem do mesmo formato, ou de um maior, em cada bandeja de gravação em que quiser uma cópia.
3. Aperte COPIAR. A torre lê o disco e depois grava cada virgem, com as luzes piscando enquanto gravam e ficando acesas quando a cópia termina.
4. Tire as cópias das bandejas, ou aperte EJETAR.

Na tela, shift-clique num disco para movê-lo entre a bandeja dele e o seu inventário.

Ela copia na velocidade de gravação da mídia, e copia o que o Easy Disc Creator copia ([](jsc:easy_disc_creator)): discos de instalação também, mas nunca um disco que guarda o armazenamento da rede.

## Se algo der errado

> [!PROBLEM] A tela diz NADA PARA LER.
> Coloque na bandeja LER um disco com algo gravado.

> [!PROBLEM] A tela diz TEM ARMAZENAMENTO.
> O disco guarda o armazenamento da rede, e a torre não copia itens.

> [!PROBLEM] A tela diz SEM VIRGENS.
> Coloque discos virgens de um formato que a torre grava nas suas bandejas de gravação. Um virgem precisa guardar pelo menos tanto quanto o disco que você copia, então um DVD nunca vai para um CD virgem.

> [!SEE] jsc:drives, jsc:easy_disc_creator
