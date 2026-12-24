---
section: cables
order: 15
icon: jscore:configuration_card
covers: [jscore:configuration_card]
---
# Cartão de Configuração

## O que é

É um cartão que guarda a configuração de uma máquina. Você configura uma só na mão, copia para o cartão e depois cola nas outras.

![Cartão de Configuração](item:jscore:configuration_card)

## Para que serve

Para deixar várias máquinas iguais sem repetir tudo: uma fileira de Fornos Elétricos, uma parede de Maceradores. Ele funciona nas máquinas de todos os mods da série. A {{table}} mostra o que ele leva.

Table: O que ele leva

| Propriedade | Valor |
| --- | --- |
| Lados | O que cada face faz com cada recurso, e o que a máquina empurra e puxa sozinha, por qual filtro |
| Redstone | Como a máquina reage à redstone, e o que um comparador lê dela |
| Travas e receita | As travas dos slots de entrada e a receita escolhida, só entre máquinas do mesmo tipo |

Itens, melhorias e energia ele não leva: são só as configurações.

## Como conseguir

Na crafting table, com uma folha de papel, um pó de redstone e uma pepita de ouro, em qualquer ordem.

```recipes
type: minecraft:crafting
making: jscore:configuration_card
```

## Como usar

1. Agache e use o cartão na máquina que você já configurou. O texto acima da hotbar avisa que ele copiou, e a dica do cartão diz de qual máquina é a configuração.
2. Use o cartão em outra máquina para colar: numa do mesmo tipo vai tudo, em outra vai só o que servir para ela.
3. Para colar em várias de uma vez, use o cartão num bloco que não seja máquina e depois no canto oposto, como se marcasse uma caixa. Todas as máquinas dentro da caixa recebem a configuração, e o texto acima da hotbar diz quantas foram.
4. Para limpar o cartão, agache e use ele no ar ou num bloco que não seja máquina. Copiar outra máquina também troca o que estava guardado.

## O que pode dar errado

> [!PROBLEM] Ele diz que o cartão não guarda configuração.
> O cartão está em branco, e você usou ele sem agachar. Primeiro agache e use na máquina que você quer copiar.

> [!PROBLEM] A máquina não recebe nada.
> Ela é de outra pessoa, ou não tem nenhum dos recursos copiados. Nesse caso, copie de uma máquina do mesmo tipo.

> [!PROBLEM] Colar na caixa não faz nada.
> A caixa tem mais de 4.096 blocos. Marque uma menor.

> [!SEE] jscore:basic_wrench
