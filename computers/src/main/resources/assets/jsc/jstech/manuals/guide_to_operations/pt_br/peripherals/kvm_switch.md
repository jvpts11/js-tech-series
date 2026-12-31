---
section: peripherals
order: 77
icon: jsc:kvm_switch
shows: [jsc:kvm_switch]
---
# O KVM Switch

Um rack pode ter vários computadores, e ninguém quer um monitor para cada um. O KVM Switch resolve isso: com ele, um monitor só serve para todos os computadores do rack. Ele é uma unidade de rack, que você coloca num Rack de Servidores ([](jsc:server_racks)).

> [!DEFINE] Unidade de rack
> A medida de altura dentro de um rack, contada em U. Um KVM Switch ocupa uma.

Para instalar, clique na frente do rack com ele na mão, como você faz com qualquer unidade de rack. Tanto faz a linha em que ele fica, e ele não precisa de cabo próprio. Só que o rack aceita apenas o KVM Switch da era dele ou de uma mais antiga. Depois, ligue um monitor ao rack com um cabo periférico, em qualquer face do gabinete, ou encoste o monitor nele. O Rack de Supercomputador não aceita cabo periférico, então nele só encostando.

Cada computador do rack é um canal. Se o rack tiver um computador só, nem precisa de KVM Switch, já que o monitor mostra direto esse. Com dois ou mais, o monitor abre primeiro a barra de canais, e nela você escolhe a máquina.

> [!DEFINE] Canal
> Um dos computadores do rack, que você escolhe na barra de um KVM Switch.

A {{table}} mostra o que tem na barra de canais.

Table: A barra de canais

| Parte | O que mostra |
| --- | --- |
| KVM SWITCH | O título da barra. |
| Contagem | Quantas máquinas tem no rack, por exemplo "2 máquinas". |
| 1 a 8 | O número de cada canal, uma linha por computador, e a tecla que o escolhe. |
| Nome | O nome da máquina. Se ela não tiver um, aparece o lugar dela no rack, como "baia 3U". |
| Status | ONLINE se a máquina estiver funcionando, OFF se não estiver. |
| Botão de energia | Fica no fim de cada linha. Liga a máquina que estiver desligada e desliga a que estiver funcionando, igual ao botão que ela tem na frente, lá no rack. |

Escolha o canal clicando na linha dele, ou com as teclas numéricas de 1 a 8, e a tela daquela máquina abre. Cabem até 8 canais na barra. Toda vez que você senta no monitor a barra aparece de novo, então para trocar de máquina é só sair e sentar outra vez.

## Como fazer

A bancada de cada era monta o KVM Switch dela ([](jsc:electronics_workbench)). Aqui está a receita de cada era, da mais antiga à mais nova.

```recipes
type: jsc:vintage_electronics
making: jsc:vintage_kvm_switch
```

```recipes
type: jsc:legacy_electronics
making: jsc:legacy_kvm_switch
```

```recipes
type: jsc:transition_electronics
making: jsc:transition_kvm_switch
```

```recipes
type: jsc:standard_electronics
making: jsc:kvm_switch
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_kvm_switch
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_kvm_switch
```

## Se algo der errado

> [!PROBLEM] Este rack contém vários computadores - instale um KVM Switch para escolher um
> Coloque um KVM Switch numa unidade livre do rack ([](jsc:server_racks)).

> [!PROBLEM] O rack não contém nenhum computador para mostrar
> Coloque um computador no rack.

> [!PROBLEM] O canal diz OFF.
> Essa máquina está desligada. Aperte o botão de energia no fim da linha dela: ela liga, e a linha passa a dizer ONLINE. O botão ao lado da moldura do monitor liga a máquina que estiver escolhida, e o da frente da máquina, lá no rack, faz a mesma coisa ([](jsc:server_racks)).

> [!SEE] jsc:server_racks, jsc:rack_equipment, jsc:monitors
