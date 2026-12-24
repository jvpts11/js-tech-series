---
section: launch_operations
order: 8
icon: jsspace:flame_deflector
covers: [jsspace:flame_deflector, jsspace:pad_service_port, jsspace:trench_lining]
---
# Base de Lançamento

## O que é

É o lugar de onde o foguete parte, e onde o [transportador](jsspace:crawler) deixa a plataforma dele. Bem embaixo da abertura da plataforma fica a vala de chamas, que é uma fileira de Defletores de Chamas dentro do chão, entre duas paredes de Revestimento da Vala. Do lado da base fica a Porta de Serviço da Base, que é onde você liga os canos e o cabo de energia.

## Para que serve

Ela faz duas coisas: impede que o lançamento destrua tudo, e abastece o foguete. Os defletores jogam o fogo para os dois lados da vala, e na hora da ignição a porta de serviço despeja um dilúvio de água em cima da base. A porta também enche os tanques do foguete que está na plataforma, e as bombas dela gastam 20 J para cada quilo.

## Como conseguir

No menu criativo, aba J's Space. O resto da base é concreto cinza-claro e cascalho, do próprio jogo.

## Como usar

```multiblock
id: jsspace:launch_pad
caption: A Base de Lançamento, pronta, com a vala cavada no chão
height: 120
```

1. Monte a base seguindo o fantasma de um [Projetor de Estruturas](jscore:structure_projector), ou use um [Construtor de Multiblocos](jscore:multiblock_builder) no projetor. Ela é um quadrado de concreto cinza-claro com os cantos cortados. No meio passa a vala de chamas, com cinco blocos de profundidade e paredes de Revestimento da Vala, e no fundo dela, bem no centro, uma faixa de Defletores de Chamas. As duas faixas de cascalho do transportador vão da borda até três blocos depois do meio, e a Porta de Serviço da Base fica do lado.
2. Leve o caminho do transportador em linha reta, da porta do hangar até as faixas da base. Ele para onde elas terminam, e a abertura da plataforma cai certinho em cima dos defletores, seja qual for o foguete. Se quiser, dá para pôr ali uma coluna de três Pedestais da Plataforma embaixo de cada um dos seis apoios, como no hangar.
3. Ligue canos na porta de serviço, em qualquer face: um de água, e os de oxigênio líquido e metano líquido vindo de dois [depósitos de propelente](jsspace:propellant_depot). Esses dois são frios demais para o Cano de Cobre, que racha, então use o Cano com Camisa de Vácuo ([canos básicos](jscore:basic_pipes)), uma linha para cada, pintadas de cores diferentes para não se juntarem.
4. Leve energia até a porta com um cabo ([](jscore:insulated_copper_cable)).
5. Espere os tanques encherem. As bombas passam 10 kg de cada líquido por tick para cada tanque, então um tanque de 14 camadas, com três blocos de largura, leva mais de cinco minutos. Dá para acompanhar na linha PROPELENTE do [painel de lançamento](jsspace:launch_panel).

Você também pode fazer uma base do seu jeito, que funciona igual, se seguir estas regras: os defletores atravessam a vala e apontam no sentido dela, ficam no máximo oito blocos abaixo do chão, só com ar entre eles e a abertura, e as pontas da fileira encostam em Revestimento da Vala. Já a porta de serviço fica no chão, a até dezesseis blocos do centro do foguete.

Table: O que cabe na Porta de Serviço da Base

| Linha | Cabe |
| --- | --- |
| Água para um dilúvio inteiro, em mB | 64.000 |
| Oxigênio líquido, em mB | 32.000 |
| Metano líquido, em mB | 32.000 |
| Energia das bombas para um dilúvio inteiro, em J | 400.000 |

## O que pode dar errado

> [!WARNING]
> Sem vala de chamas e sem dilúvio, o lançamento explode a base e o que estiver em volta, a não ser que o servidor desligue esse dano. Ter um dos dois já basta.

> [!PROBLEM] O DILÚVIO do painel de lançamento mostra NO-GO.
> A porta de serviço não tem um dilúvio inteiro. Complete a água e a energia dela.

> [!PROBLEM] O foguete não enche.
> Ou a porta não achou nenhuma plataforma a até dezesseis blocos em volta e doce acima, ou os canos estão vazios, ou falta energia nas bombas. E o que entra nela não volta mais pelos canos.

> [!PROBLEM] Usar um balde na porta não faz nada.
> Ela só recebe líquido por cano. Esvazie o balde num tanque e puxe de lá.
