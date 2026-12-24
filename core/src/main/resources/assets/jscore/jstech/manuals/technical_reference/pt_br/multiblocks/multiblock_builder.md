---
section: multiblocks
order: 11
icon: jscore:multiblock_builder
covers: [jscore:multiblock_builder]
---
# Construtor de Multiblocos

## O que é

É um aparelho de mão que constrói um multibloco para você, bloco a bloco, com os blocos que você tem. Ele mostra o que vai colocar e quanto de cada um você já tem, e pergunta o que vai em cada lugar que aceita mais de um tipo de bloco. Não gasta energia.

![Construtor de Multiblocos](item:jscore:multiblock_builder)

> [!DEFINE] Multibloco
> Uma máquina ou construção feita de vários blocos numa forma certa, que funciona como uma coisa só quando todos estão no lugar. Um deles, o terminal, é quem comanda.

## Para que serve

Para montar um multibloco grande sem ter que colocar cada bloco na mão. Ele não cria nada: os blocos são todos seus, e ele só coloca cada um no lugar certo.

## Como conseguir

Na crafting table, com cobre, vidro, redstone e um lingote de ferro.

```recipes
type: minecraft:crafting
making: jscore:multiblock_builder
```

## Como usar

1. Coloque o terminal do multibloco e use o construtor nele: ele passa a mirar ali, e o visor mostra o que falta e o que você tem. Outro jeito é usar num Projetor de Estruturas que esteja mostrando o multibloco ([](jscore:structure_projector)). Aí ele constrói onde o projetor mostra, com terminal e tudo, e é assim que se faz quando o terminal não fica no chão.
2. Na página ESCOLHAS, use as setas para dizer o que vai em cada lugar que aceita mais de um tipo de bloco.
3. Na página ORIGEM, escolha de onde os blocos saem: do seu inventário ou do armazenamento da sua rede, se você estiver com um tablet ou celular do J's Computers que alcance ela ([os portáteis](jsc:portables)).
4. Na página MONTAR, aperte OK. Primeiro ele tira o que estiver no caminho, de cima para baixo, e devolve os blocos para você. Depois constrói, cinco blocos por segundo, como se você estivesse colocando.
5. Fique a até 32 blocos dele até aparecer PRONTO. HOLD pausa e continua.
6. MOSTRAR mostra os fantasmas do multibloco enquanto você segura o construtor, e LUZ acende o visor.

## O que pode dar errado

> [!PROBLEM] Ele diz que não mira um multibloco que conheça.
> O bloco não é o terminal de um multibloco, ou o projetor não está mostrando nada. Use no terminal mesmo, ou escolha o multibloco no projetor.

> [!PROBLEM] Ele diz que o multibloco ficaria enterrado no chão.
> Esse terminal fica mais alto na estrutura do que onde você colocou. O visor diz o lugar certo: mude o terminal para lá, ou construa a partir de um Projetor de Estruturas.

> [!PROBLEM] Ele para e mostra um motivo.
> Acabou um bloco, você foi longe demais, o lugar é protegido, ou tem no caminho algo que ele não tira, como rocha-matriz. O visor diz qual foi. Resolva e aperte OK de novo.
