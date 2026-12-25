---
section: racks
order: 55
shows: [jsc:server, jsc:compute_server]
---
# Tipos de servidor

Cada servidor é um chassi de um tipo. É o chassi que diz a altura dele, quantas baias de disco ele tem e quantos processadores e placas cabem dentro. Já as peças, quem escolhe é você.

Toda era tem três, e você escolhe pelo que o servidor vai fazer:

- O servidor comum, de uma unidade de altura, faz um pouco de tudo: tem alguns discos e um ou dois processadores. É por ele que se começa.
- O Servidor de Armazenamento, de duas unidades, é o que tem mais baias de disco na era dele. Use para guardar itens.
- O Servidor de Computação, de duas unidades, é o que leva mais processadores na era dele. Use para programas e serviços pesados.

O de uma era mais nova tem mais daquilo para que foi feito. A {{table}} mostra todos, junto com os servidores de outros fabricantes e os que vão em racks próprios.

```table
source: jsc:servers
caption: Servidores
heads: Servidor | Altura | Baias de disco | Processadores | Slots de expansão | Era
```

A tabela diz o máximo que cada chassi leva, mas quem dá a palavra final é a placa-mãe: o servidor só usa tantos processadores quantos soquetes ela tiver, e "sem limite" quer dizer tantas placas quantos slots ela tiver.

> [!DEFINE] Chassi
> A caixa de um servidor, que diz a altura dele, o que cabe dentro e em que tipo de rack ele entra.

Um servidor entra num rack da era dele ou de uma mais nova. Então um Servidor Vintage entra num Rack de Servidores da Standard, mas um servidor da Standard nunca entra num rack Vintage. Alguns só entram num rack do tipo deles: os Nós de Supercomputador, num Rack de Supercomputador da era deles ou de uma mais nova ([](jsc:supercomputers)), e os Servidores de IA, num Rack de IA ([](jsc:ai_racks)). E o servidor de um Servidor de Piso nunca sai dele ([](jsc:floor_servers)).

Nos slots de expansão de um servidor vão uma placa de vídeo e as placas de armazenamento: a controladora RAID, que junta os discos num volume só, e o cache de leitura, que faz eles responderem mais rápido ([](jsc:raid_arrays)). Placa de rede ele não precisa, porque quem traz a rede é o rack. E a placa de vídeo só é obrigatória quando a placa-mãe não mostra imagem sozinha: uma EEB mostra, uma EATX não.

Cada unidade de rack tem cinco slots na frente. As baias de disco de uma máquina ocupam os slots das fileiras dela, em ordem, e o resto fica bloqueado. Segure um disco sobre um slot bloqueado, que a tela diz o motivo.

## Como fazer

O servidor é feito em duas etapas, na bancada da era dele ([](jsc:electronics_workbench)): primeiro o gabinete, e depois o servidor a partir do gabinete, com ventoinhas e trilhos. Aqui está o servidor de cada era, da mais antiga à mais nova. Os de armazenamento e os de computação são feitos do mesmo jeito, cada um a partir do próprio gabinete.

```recipes
type: jsc:vintage_electronics
making: jsc:vintage_server
```

```recipes
type: jsc:legacy_electronics
making: jsc:legacy_server
```

```recipes
type: jsc:transition_electronics
making: jsc:transition_server
```

```recipes
type: jsc:standard_electronics
making: jsc:server
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_server
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_server
```

O servidor sai vazio. Coloque as peças com ele na mão, como explica [Racks e servidores](jsc:server_racks).

## Se algo der errado

> [!PROBLEM] Um slot está bloqueado: "Bloqueado - nenhuma unidade nesta fileira fornece cabeamento para estes slots".
> Monte nessa fileira uma máquina que use esses slots, ou escolha um chassi que caiba nela.

> [!PROBLEM] Um slot está bloqueado: "Bloqueado - o chassi não fornece cabeamento para este slot".
> Use um chassi com mais baias de disco.

> [!PROBLEM] O segundo processador não entra.
> A placa-mãe só tem um soquete, ou o chassi só tem lugar para um. Use uma placa-mãe com mais soquetes, da mesma era do servidor, ou um Servidor de Computação.

> [!SEE] jsc:server_racks, jsc:rack_drive_bays, jsc:floor_servers
