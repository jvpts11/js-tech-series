---
section: cryptocurrency
order: 122
icon: jsc:crypto_shop_terminal
covers: [jsc:crypto_shop_terminal, jsc:payment_terminal]
---
# O Terminal de Loja Cripto e o Gerenciador de Loja

O Terminal de Loja Cripto é o quiosque de uma loja, a partir do Standard. Ele vende por TRC o que a sua rede guarda, compra itens dos jogadores se você quiser, e entrega o que os compradores do OpenSouk pagaram ([](jsc:opensouk)). O estoque dele é o armazenamento da rede em que ele está.

```scene
{"blocks": [{"state": "jsc:crypto_shop_terminal[facing=south,half=lower]", "x": 0, "y": 0, "z": 0}, {"state": "jsc:crypto_shop_terminal[facing=south,half=upper]", "x": 0, "y": 1, "z": 0}], "caption": "O Terminal de Loja Cripto. Arraste-o para girá-lo.", "height": 130, "view": {"pitch": 15.0, "yaw": -30.0, "zoom": 1.1}}
```

Ele tem dois blocos de altura e vira a tela para você quando é colocado. Encoste um cabo de dados nas costas do bloco de baixo, vindo da sua rede: o terminal é dessa rede. Coloque quantos quiser; cada um tem um nome, `terminal` no começo, depois `terminal 2` e assim por diante, mostrado na telinha do topo.

## Comprando no terminal

1. Clique no terminal. A aba Comprar lista o que a loja vende, o preço em TRC e quantos restam no armazenamento da rede.
2. Clique num item para pôr um na cesta; clique de novo para mais.
3. Pague com uma carteira: um pen drive com um arquivo de carteira na entrada do pen drive, um Vaultis Coldkey nessa entrada, ou, com ela vazia, um celular na mão com a Carteira Cripto ([](jsc:portables)).
4. Aperte Pagar. Os itens saem do armazenamento da rede para a bandeja; pegue-os nos encaixes dela. Com um Coldkey, aperte o botão direito dele para assinar.

Os TRC vão na hora para a carteira em que a loja recebe. A aba Venda para nós funciona ao contrário: ponha na bandeja o que você vende, e a loja paga a carteira do pen drive com a carteira de compras dela, os itens indo para o armazenamento da rede. A aba Retirar lista os pedidos do OpenSouk que esperam neste terminal pela carteira do pen drive; aperte um para retirá-lo.

## Cuidando da loja

O Gerenciador de Loja, programa da Blockwright, cuida da loja a partir de qualquer computador da rede. Instale-o como você instala qualquer programa ([](jsc:programs)).

Table: As abas do Gerenciador de Loja

| Aba | O que faz |
| --- | --- |
| Anúncios | O que os terminais vendem: cada item, o preço, quantos o armazenamento guarda, quantos vendeu e em quais terminais. Âmbar é abaixo de 16. |
| Compramos | O que os terminais compram, e a que preço. |
| Vendas | Tudo o que os terminais venderam e compraram, o mais recente em cima, com os totais de hoje. |
| Terminais | Cada terminal, onde está, o que vende, os TRC de hoje e se está sem estoque; renomeie-os aqui. |
| Configurações | O nome da loja, a carteira em que as vendas são pagas e aquela com que ela compra. |

As duas carteiras são deste computador. A loja guarda o endereço da primeira e a chave da segunda, para os terminais pagarem os vendedores sozinhos. Um nome é único na rede: os compradores do OpenSouk escolhem um terminal por ele.

```recipes
type: jsc:standard_electronics
making: jsc:payment_terminal
```

```recipes
type: jsc:standard_electronics
making: jsc:crypto_shop_terminal
```

## Se algo der errado

> [!PROBLEM] O terminal diz que não está em nenhuma rede.
> Encoste um cabo de dados nas costas do bloco de baixo, vindo da sua rede.

> [!PROBLEM] O terminal diz que a loja não está configurada.
> Abra as Configurações do Gerenciador de Loja e escolha a carteira em que a loja recebe.

> [!PROBLEM] O terminal diz que não há carteira.
> Ponha um pen drive com um arquivo de carteira, ou um Coldkey, na entrada do pen drive, ou segure um celular com a Carteira Cripto.

> [!PROBLEM] Um item aparece ESGOTADO.
> O armazenamento da rede não tem mais nenhum. Ponha mais, ou tire o anúncio no Gerenciador de Loja.

> [!PROBLEM] O terminal diz que a carteira da loja tem pouco demais.
> A carteira com que a loja compra está curta. Envie TRC para ela.

> [!SEE] jsc:opensouk, jsc:teracoin
