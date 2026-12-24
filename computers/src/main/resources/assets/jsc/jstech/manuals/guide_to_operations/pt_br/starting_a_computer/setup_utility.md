---
section: starting_a_computer
order: 5
icon: jsc:motherboard_atx_standard_lga1150
---
# O Setup

O Setup é a tela de ajustes do firmware. É lá que você instala um sistema, escolhe qual disco inicia primeiro, formata um disco e vê o que tem na máquina e a temperatura dela. Para abrir, aperte [[DEL]] enquanto o autoteste roda ([](jsc:turning_on)); num computador sem sistema ele abre sozinho.

A cara dele depende da era da placa-mãe ([](jsc:firmware)), mas ele faz as mesmas coisas em todas. Nas placas Vintage e Legacy ele abre num menu: ande com as setas e aperte [[Enter]] numa linha para entrar nela. O [[Escape]] volta para o menu e, de lá, sai do Setup. A placa Transition tem abas no alto. As Standard e Advanced abrem no Modo EZ, que mostra a máquina inteira num painel só, e o [[F7]] muda para o Modo Avançado. Já a placa Exa abre direto no que dá para iniciar. Em todas elas o [[Tab]] vai para a próxima página, e também dá para clicar em tudo.

```drawing jsc:firmware 97 O menu do Setup de uma placa Legacy.
{"look":"legacy"}
```

A {{table}} mostra o que dá para fazer no Setup, e o nome que cada placa dá para isso.

Table: O que o Setup faz

| O que faz | Onde fica |
| --- | --- |
| Iniciar por um disco ou por uma unidade | Sequência de Boot, Dispositivos de Boot, a aba Boot, ou os cartões do Modo EZ e da página Início da Exa. |
| Escolher qual disco inicia primeiro | No mesmo lugar. |
| Instalar um sistema | Instalar um Sistema, ou Instalar, em todas as placas. |
| Formatar um disco | Formatar um Disco, ou Formatar, em todas as placas. |
| Iniciar um instalador pela rede | Boot Pela Rede, Rede (PXE) ou HTTP Boot, da Legacy em diante ([](jsc:network_boot)). |
| Ver as peças da máquina | Configuração Padrão, Recursos Padrão da CMOS, Principal, Hardware ou Máquina. |
| Ver a temperatura | Monitor de Hardware, Saúde do PC ou Monitor. |
| Definir o array dos discos de um servidor | Controladora de Discos, Armazenamento (RAID) ou Discos. |
| Ajustar o clock do processador | Frequências, Frequência / Tensão, Ai Tweaker, OC Explorer ou Ajuste ([](jsc:overclocking)). |

## As teclas

A {{table}} mostra as teclas. Elas valem na página que lista os discos e as unidades, seja qual for a placa.

Table: As teclas do Setup

| Tecla | O que faz |
| --- | --- |
| `Setas` | Mudam a escolha. |
| `Enter` | Inicia pelo disco ou pela unidade escolhida. Se for um instalador, instala o sistema dele. |
| `+` | Coloca o disco escolhido em primeiro na ordem, e ele fica lá. |
| `I` | Instala um sistema a partir de um instalador que esteja em alguma unidade. |
| `F` | Formata o disco escolhido. A primeira vez só prepara, a segunda formata. |
| `1 a 9` | Escolhe aquele disco ou unidade. Num menu, já abre a página também. |
| `F10` | Salva o que você mudou e sai. |
| `Escape` | Volta, ou sai do Setup. |

Nas placas com desenhos você também pode arrastar um disco para o começo da fila, e ele passa a iniciar primeiro.

```drawing jsc:firmware 97 O Modo EZ de uma placa Advanced. O primeiro disco da fila inicia primeiro.
{"look":"advanced"}
```

> [!WARNING] Formatar um disco apaga tudo o que tem nele, até os itens que a rede guarda lá, e não há como trazer de volta.

## A página de armazenamento

Esta página só importa num servidor com controladora de armazenamento. Ela mostra quatro modos para o array dos discos ([](jsc:raid_arrays)), e o que está valendo tem uma estrela. O [[Enter]] aplica o modo escolhido, desde que o servidor tenha os discos que ele pede. Se o array já está funcionando, ele pergunta duas vezes. Trocar o modo não apaga o que está guardado ali. O que muda é quanto cabe no array e quantos discos podem morrer sem perda.

A {{table}} mostra os modos RAID.

Table: Os modos RAID na página de armazenamento

| Opção | Discos que ele pede | O que a tela diz |
| --- | --- | --- |
| `NENHUM (independente)` | 1 | Nenhum: cada disco funciona sozinho. |
| `RAID0` | 2 | \+25% de taxa de transferência |
| `RAID1` | 2 | sobrevive com 1 disco |
| `RAID5` | 3 | sobrevive a 1 perda |

## Se algo der errado

> [!PROBLEM] A página de armazenamento diz "Nenhuma controladora de armazenamento instalada."
> Esta máquina não tem uma controladora de armazenamento, então não tem modos RAID ([](jsc:raid_arrays)).

> [!PROBLEM] A página de armazenamento diz "precisa de 3 discos", ou outro número.
> O servidor tem discos de menos para esse modo. Coloque mais nas baias dele, ou escolha outro modo.

> [!PROBLEM] O Instalar não acha nenhum sistema.
> Coloque numa unidade ligada ao computador uma mídia de instalação, de um sistema que ele consiga rodar ([](jsc:installing)).

> [!PROBLEM] A tela diz "Escolha um disco e aperte F."
> Nada é formatado antes de você escolher um disco na página que mostra todos. Escolha e aperte F duas vezes.

> [!SEE] jsc:firmware, jsc:boot_menu, jsc:installing, jsc:overclocking
