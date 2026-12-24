---
section: cables
order: 14
icon: jscore:basic_wrench
covers: [jscore:basic_wrench]
---
# Chave Inglesa Básica

## O que é

É a chave inglesa de todos os mods da série, feita de ferro. Uma só serve para os cabos, os canos e as máquinas de todos eles, e ela nunca quebra.

![Chave Inglesa Básica](item:jscore:basic_wrench)

## Para que serve

Para três coisas: ajustar como cada ponta de um cabo ou cano conversa com o bloco em que encosta, escolher o que entra e o que sai por cada face de uma máquina, e tirar uma máquina ou uma peça inteira do lugar.

A {{table}} explica o que cada modo de uma ponta faz.

Table: Os modos de uma ponta

| Propriedade | Valor |
| --- | --- |
| Normal | O bloco decide: a saída de uma máquina entrega, a entrada recebe e um tanque faz os dois |
| Empurrar | A linha só enche o bloco, e nunca tira nada dele |
| Puxar | A linha só tira do bloco, e nunca coloca nada nele |
| Desligada | A ponta não se liga a nada, nem ao cabo do lado |

## Como conseguir

São quatro lingotes de ferro na crafting table: dois nos cantos de cima e dois descendo pelo meio.

```recipes
type: minecraft:crafting
making: jscore:basic_wrench
```

## Como usar

1. Num cabo ou cano, aponte para a ponta que você quer, perto do bloco em que ela encosta, e use a chave. Cada clique passa para o próximo modo, e o texto acima da hotbar diz qual ponta mudou e como ela ficou.
2. Num cano ou numa linha de itens, agache e use a chave para abrir a tela da ponta. Ali você ajusta o modo, a prioridade (de -99 a 99, e a mais alta enche primeiro), a taxa, o canal, o filtro e o que a redstone faz com a ponta. Nas outras linhas, agachar só faz os modos girarem ao contrário.
3. Com a chave na mão, olhe para um cano ou para uma linha de itens: ao lado da mira aparece o que está passando, para que lado e quanto, e também como a ponta que você está olhando foi ajustada. Energia ela não lê, isso é trabalho do Alicate Amperímetro ([](jscore:clamp_meter)).
4. Numa máquina, use a chave numa face para mudar o que aquela face faz com o recurso que a chave está mostrando: entra, sai, os dois ou nada. Enquanto você olha para a máquina, cada face aparece com uma cor: azul entra, âmbar sai, verde faz os dois e cinza não faz nada.
5. Agache e gire a roda do mouse olhando para a máquina para trocar de recurso, para a energia ou os fluidos, por exemplo.
6. Agache e use a chave numa máquina para levar ela inteira: o conteúdo, as melhorias, o fusível, a bateria, as configurações e até o trabalho que estava no meio vão junto no item. Com a picareta não é assim: ela quebra a máquina e tudo o que havia dentro cai no chão.
7. Numa peça presa a um cabo, use a chave para girar a peça, quando ela gira, e agache e use para tirar a peça dali.

A chave de outro mod também ajusta as faces de uma máquina, leva a máquina embora e gira as peças. Já as pontas dos cabos só mudam com esta aqui.

## O que pode dar errado

> [!PROBLEM] Nada muda no cabo.
> Aponte para o fio mesmo, perto da ponta que você quer. Se houver uma peça naquela face, ela fecha a ponta.

> [!PROBLEM] A máquina não muda nem sai do lugar.
> Ela é de outra pessoa: só o dono, ou um operador, pode configurar ou levar a máquina.

> [!PROBLEM] Uma linha parou de funcionar depois que você usou a chave nela.
> A ponta pode ter ficado em Desligada, ou em Empurrar onde ela precisava puxar. Vá clicando com a chave até voltar para Normal.

> [!SEE] jscore:cable_block, jscore:configuration_card
